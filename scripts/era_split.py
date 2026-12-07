"""Partially evaluate Stonecutter conditions for one rendering era.

Usage: python scripts/era_split.py <era> <in.java> <out.java> [--package <new package>] [--rename Old=New ...]

Blocks whose outcome is the same for every version of the era are resolved (the chosen branch is
uncommented one level, the rest dropped); blocks that differ inside the era are kept as they are.
The source must be in the active-version (vcsVersion) comment state.
"""
import re
import sys

ERAS = {
    "gl": ["1.17.1", "1.18.2", "1.19.4", "1.20.1"],
    "meshdata": ["1.20.6", "1.21.1", "1.21.3", "1.21.4"],
    "pipeline": ["1.21.5", "1.21.6", "1.21.9", "1.21.10", "1.21.11"],
    "submit": ["26.1", "26.2", "26.3"],
}

MARKER = re.compile(r"//\?[^\n]*|/\*\?.*?\*/|/\^\?.*?\^/", re.S)


def vkey(v):
    parts = [int(p) for p in v.split(".")]
    return parts + [0] * (4 - len(parts))


def eval_atom(atom, version):
    m = re.fullmatch(r"\s*(>=|<=|!=|>|<|=)?\s*([0-9][0-9.]*)\s*", atom)
    if not m:
        raise ValueError("cannot read condition: %r" % atom)
    op, target = m.group(1) or "=", m.group(2)
    a, b = vkey(version), vkey(target)
    return {">=": a >= b, "<=": a <= b, "!=": a != b, ">": a > b, "<": a < b, "=": a == b}[op]


def eval_cond(cond, version):
    return any(all(eval_atom(atom, version) for atom in conj.split("&&")) for conj in cond.split("||"))


class Marker:
    def __init__(self, m):
        self.start, self.end = m.start(), m.end()
        raw = m.group(0)
        if raw.startswith("//?"):
            self.kind, body = "line", raw[3:]
        elif raw.startswith("/*?"):
            self.kind, body = "inline", raw[3:-2]
        else:
            self.kind, body = "nested", raw[3:-2]
        body = body.strip()
        self.closes = body.startswith("}")
        if self.closes:
            body = body[1:].strip()
        self.opens = body.endswith("{")
        if self.opens:
            body = body[:-1].strip()
        if body.startswith("else"):
            body = body[4:].strip()
            self.is_else = True
        else:
            self.is_else = False
        if body.startswith("if"):
            body = body[2:].strip()
        self.cond = body or None


def parse_blocks(text):
    """Top-level blocks: list of (start, end, branches); a branch is (cond, content_start, content_end)."""
    markers = [Marker(m) for m in MARKER.finditer(text)]
    blocks, depth, current = [], 0, None
    i = 0
    while i < len(markers):
        mk = markers[i]
        if mk.kind == "nested":
            i += 1
            continue
        if depth == 0:
            if mk.closes:
                raise ValueError("unexpected close at %d" % mk.start)
            if not mk.opens:
                # a swap/constant marker or single-line condition: leave alone
                i += 1
                continue
            current = {"start": mk.start, "branches": [[mk.cond, mk.end, None]], "kind": mk.kind}
            depth = 1
        else:
            if mk.closes and depth == 1:
                current["branches"][-1][2] = mk.start
                if mk.opens:
                    current["branches"].append([mk.cond if not mk.is_else or mk.cond else None, mk.end, None])
                    if mk.is_else and mk.cond is None:
                        current["branches"][-1][0] = None
                elif mk.is_else:
                    # brace-less else: the next line only
                    nl = text.index("\n", mk.end) if "\n" in text[mk.end:] else len(text)
                    line_end = text.index("\n", nl + 1) if "\n" in text[nl + 1:] else len(text)
                    current["branches"].append([None, mk.end, line_end])
                    current["end"] = line_end
                    current["closer_end"] = line_end
                    current["braceless"] = True
                    blocks.append(current)
                    depth, current = 0, None
                    i += 1
                    continue
                else:
                    current["end"] = mk.start
                    current["closer_end"] = mk.end
                    blocks.append(current)
                    depth, current = 0, None
            else:
                if mk.closes:
                    depth -= 1
                if mk.opens:
                    depth += 1
                if mk.closes and not mk.opens and mk.is_else and depth >= 1:
                    pass
        i += 1
    if depth:
        raise ValueError("unclosed block starting at %d" % current["start"])
    return blocks


def activate(content):
    stripped = content.strip()
    if stripped.startswith("/*") and stripped.endswith("*/"):
        lead = content.index("/*")
        tail = content.rindex("*/")
        content = content[:lead] + content[lead + 2:tail] + content[tail + 2:]
        content = content.replace("/^", "/*").replace("^/", "*/")
    elif stripped.startswith("//") and "\n" not in stripped:
        content = content.replace("//", "", 1)
    return content


def line_bounds(text, start, end):
    """Widen [start, end) to whole lines when only whitespace surrounds it on its lines."""
    ls = text.rfind("\n", 0, start) + 1
    le = text.find("\n", end)
    le = len(text) if le < 0 else le
    if text[ls:start].strip() == "" and text[end:le].strip() == "":
        return ls, min(le + 1, len(text))
    return start, end


def prune(text, block, used, some_pick_nothing):
    branches = block["branches"]
    if branches[used[0]][0] is None:
        return None
    out = []
    for j, idx in enumerate(used):
        cond, cs, ce = branches[idx]
        if j == 0:
            out.append("//? if %s {" % cond)
        elif cond is None:
            out.append("//?} else {")
        else:
            out.append("//?} else if %s {" % cond)
        out.append(text[cs:ce])
    out.append("//?}")
    return text[:block["start"]] + "".join(out) + text[block["closer_end"]:]


SINGLE = re.compile(r"^[ \t]*//\?[ \t]*(?:if[ \t]+)?([<>=][^{}\n]*?)[ \t]*\n([^\n]*\n?)", re.M)


def resolve_single_lines(text, versions):
    def repl(m):
        results = {eval_cond(m.group(1), v) for v in versions}
        if len(results) != 1:
            return m.group(0)
        if results == {True}:
            return re.sub(r"^([ \t]*)//", r"\1", m.group(2), count=1)
        return ""
    return SINGLE.sub(repl, text)


def resolve_once(text, versions):
    text2 = resolve_single_lines(text, versions)
    if text2 != text:
        return text2, True
    for block in reversed(parse_blocks(text)):
        branches = block["branches"]
        picks = set()
        for v in versions:
            chosen = None
            for idx, (cond, _, _) in enumerate(branches):
                if cond is None or eval_cond(cond, v):
                    chosen = idx
                    break
            picks.add(chosen)
        if len(picks) != 1:
            used = sorted(p for p in picks if p is not None)
            if block["kind"] != "line" or block.get("braceless") or len(used) == len(branches):
                continue
            pruned = prune(text, block, used, None in picks)
            if pruned is None:
                continue
            return pruned, True
        (pick,) = picks
        start, end = block["start"], block["closer_end"]
        if pick is None:
            replacement = ""
        else:
            _, cs, ce = branches[pick]
            replacement = activate(text[cs:ce])
        if block["kind"] == "line":
            # drop the marker lines themselves
            s, e = line_bounds(text, start, end)
            if s == start:
                s = start
            body = replacement
            if body.startswith("\n") and s != start:
                body = body[1:]
            # trailing whitespace before the closing marker belongs to the marker line
            if not block.get("braceless"):
                body = re.sub(r"\n[ \t]*$", "\n", body)
            if body and not body.endswith("\n") and e > 0 and text[e - 1] == "\n":
                body = body.rstrip(" \t") + "\n"
            if body.strip() == "":
                body = ""
            return text[:s] + body + text[e:], True
        before, after = text[:start], text[end:]
        if replacement.strip():
            if before and (before[-1].isalnum() or before[-1] == "_") and not replacement[0].isspace():
                replacement = " " + replacement
            if after and (after[0].isalnum() or after[0] == "_") and not replacement[-1].isspace():
                replacement = replacement + " "
        elif before and after and (before[-1].isalnum() or before[-1] == "_") and (after[0].isalnum() or after[0] == "_"):
            replacement = " "
        return before + replacement + after, True
    return text, False


def resolve(text, versions):
    changed = True
    while changed:
        text, changed = resolve_once(text, versions)
    return text


def main(argv):
    era, src, dst = argv[0], argv[1], argv[2]
    rest = argv[3:]
    text = open(src, encoding="utf-8").read().replace("\r\n", "\n")
    text = resolve(text, ERAS[era])
    i = 0
    while i < len(rest):
        if rest[i] == "--package":
            text = re.sub(r"^package [\w.]+;", "package %s;" % rest[i + 1], text, count=1, flags=re.M)
            i += 2
        elif rest[i] == "--rename":
            old, new = rest[i + 1].split("=")
            text = re.sub(r"\b%s\b" % re.escape(old), new, text)
            i += 2
        else:
            raise SystemExit("unknown option " + rest[i])
    text = re.sub(r"\n{3,}", "\n\n", text)
    with open(dst, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)


if __name__ == "__main__":
    main(sys.argv[1:])
