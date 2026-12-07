package ml.mypals.ryansrenderingkit.render;

import org.jetbrains.annotations.Nullable;

/** A group of shapes drawn together: one topology, culling and blend setup, or shapes that draw themselves. */
public final class RenderLayer {
    public static final RenderLayer LINES = new RenderLayer("lines", RenderMethod.LINES);
    public static final RenderLayer TRIANGLES = new RenderLayer("triangles", RenderMethod.TRIANGLES);
    /** Text, blocks, items and entities, which draw through Minecraft's own renderers. */
    public static final RenderLayer OBJECTS = new RenderLayer("objects", null);

    private final String name;
    @Nullable
    private final RenderMethod renderMethod;

    private RenderLayer(String name, @Nullable RenderMethod renderMethod) {
        this.name = name;
        this.renderMethod = renderMethod;
    }

    public String name() {
        return name;
    }

    @Nullable
    public RenderMethod renderMethod() {
        return renderMethod;
    }

    public boolean drawsOwnGeometry() {
        return renderMethod == null;
    }

    public boolean culls() {
        return renderMethod != null && renderMethod.cullFace();
    }

    @Override
    public String toString() {
        return name;
    }
}
