#!/usr/bin/env bash
# Usage: scripts/jitpack_tags.sh [Minecraft version...]   (default: every version)
set -euo pipefail
cd "$(dirname "$0")/.."

mod_version=$(sed -n 's/^mod\.version=//p' gradle.properties | tr -d '\r')
if [ $# -eq 0 ]; then
    set -- $(git ls-tree --name-only HEAD versions/ | sed 's|^versions/||' | sort -V)
fi

tags=()
for mc in "$@"; do
    tag="$mod_version-mc$mc"
    if ! git cat-file -e "HEAD:versions/$mc/gradle.properties" 2>/dev/null; then
        echo "Unknown Minecraft version: $mc" >&2
        exit 1
    fi
    if git rev-parse -q --verify "refs/tags/$tag" >/dev/null; then
        echo "Tag already exists: $tag" >&2
        exit 1
    fi
    tags+=("$tag")
done

for tag in "${tags[@]}"; do git tag -a "$tag" -m "$tag"; done

echo "Created ${#tags[@]} tags on $(git rev-parse --short HEAD). To push them:"
echo "git push origin ${tags[*]}"
