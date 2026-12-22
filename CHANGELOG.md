# 2.2.0

New API.

- `Shape.setDrawScope(DrawScope)` draws a text, item, block or entity shape (or a custom shape in the `OBJECTS` layer) on its own, flushes it right away and runs your code around that draw. Shapes without one are drawn as before. Limits:
  - It is not sorted with vanilla's translucent objects.
  - When exactly it is drawn differs between Minecraft versions; only "after opaque terrain" is certain.
  - Each shape is flushed separately, so using it on many shapes is slow.
  - Since 1.21.5 the render pipeline decides blending, depth and so on, so changing GL state in it mostly does nothing, and on 26.2 and newer GL must not be called. Use it to switch passes or output targets.

Fixes.

- Block shapes of block entities, such as chests, are drawn on 1.21.9 and newer.
- Item, block and entity shapes on 26.1 are in the right place at any viewing angle and are hidden by walls.
- The 26.4 build also lists Minecraft 26.4.1.

# 2.1.2

Rendering fixes, no API changes since 2.1.1.

- See-through text shows through walls in every scene, is no longer covered by water or clouds behind it, and its shadow no longer cuts into it. Translucent see-through text can still be covered.
- Normal text is no longer hidden by its own shadow or background, near or far.
- Text shapes on 26.1 follow the camera correctly.
- Lines keep the width they were given on 1.21.5 to 1.21.10.
- Entity shapes use the light set on them on 1.21.9 and newer instead of turning black.
- A single block or item shape is visible on 1.21.3.
- Block shapes no longer get an outline on 26.x.
- The render state found before drawing is put back on 1.14 to 26.1, so vanilla and other mods draw as usual.