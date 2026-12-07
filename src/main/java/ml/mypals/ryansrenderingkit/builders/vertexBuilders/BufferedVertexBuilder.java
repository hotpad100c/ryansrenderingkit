package ml.mypals.ryansrenderingkit.builders.vertexBuilders;

import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.function.Consumer;

public class BufferedVertexBuilder extends VertexBuilder {
    private final BufferedDrawer drawer;
    private Vec3 origin = Vec3.ZERO;

    public BufferedVertexBuilder(Matrix4f modelViewMatrix, boolean seeThrough, RenderMethod renderMethod) {
        super(modelViewMatrix, seeThrough);
        this.drawer = Era.BACKEND.newBufferedDrawer(this, renderMethod);
    }

    /** Vertices are stored relative to {@code origin}, so that floats keep their precision far from the world origin. */
    public void rebuild(RenderMethod renderMethod, Vec3 origin, Consumer<BufferedVertexBuilder> builder) {
        this.origin = origin;
        rebuild(renderMethod, builder);
    }

    public Vec3 origin() {
        return origin;
    }

    public void rebuild(RenderMethod renderMethod, Consumer<BufferedVertexBuilder> builder) {
        start(renderMethod);
        push(builder);
        end(renderMethod);
    }

    public void start(RenderMethod renderMethod) {
        drawer.start(renderMethod);
    }

    public void push(Consumer<BufferedVertexBuilder> builder) {
        if (drawer.isBuilding()) {
            builder.accept(this);
        }
    }

    public void end(RenderMethod renderMethod) {
        drawer.end(renderMethod);
    }

    public void close() {
        drawer.close();
    }

    public void draw(Vec3 cameraPos) {
        drawer.draw(cameraPos.subtract(origin));
    }
}
