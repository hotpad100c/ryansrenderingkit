package ml.mypals.ryansrenderingkit.shape;

/**
 * Wraps the drawing of one shape that draws through Minecraft's own renderers (text, items, blocks, entities and
 * custom shapes in {@link ml.mypals.ryansrenderingkit.render.RenderLayer#OBJECTS}). Such a shape is drawn and flushed
 * on its own, so state set before {@code draw.run()} covers this shape only; put it back afterwards.
 * <ul>
 * <li>Runs on the render thread, once per frame the shape is drawn in. Not running {@code draw} skips the shape;
 * {@code draw} must not be kept for later.</li>
 * <li>If it throws a {@link RuntimeException} the shape is skipped for that frame and the first failure is logged.</li>
 * <li>The shape is not sorted with vanilla's translucent objects. When exactly it is drawn differs between Minecraft
 * versions; only "after opaque terrain" is certain.</li>
 * <li>Every shape costs a flush of its own, so many of them are slow.</li>
 * <li>Since 1.21.5 the render pipeline decides blending, depth and the like, so changing GL state here mostly does
 * nothing; on 26.2 and newer GL must not be called at all. Use it to switch passes or output targets.</li>
 * </ul>
 */
@FunctionalInterface
public interface DrawScope {
    /** Draws the shape on its own without adding any state. */
    DrawScope DIRECT = (shape, draw) -> draw.run();

    void around(Shape shape, Runnable draw);
}
