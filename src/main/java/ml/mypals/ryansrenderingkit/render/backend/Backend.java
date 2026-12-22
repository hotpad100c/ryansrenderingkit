package ml.mypals.ryansrenderingkit.render.backend;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.client.Camera;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.function.Consumer;

public interface Backend {
    ShapeDebugDrawer shapeDebugDrawer();

    BlockShapeRenderer blockRenderer();

    ItemShapeRenderer itemRenderer();

    EntityShapeRenderer entityRenderer();

    TextShapeRenderer textRenderer();

    ConsumerVertexSink newVertexSink();

    BufferSlot newBufferSlot();

    void setUpRenderSystem(boolean seeThrough);

    void restoreRenderSystem();

    void prepareBatch(RenderMethod renderMethod);

    /** Returns false when the batch was left open, as the empty-buffer path always has. */
    boolean flushBatch(BatchVertexBuilder builder, RenderMethod renderMethod);

    void drawImmediate(ImmediateVertexBuilder builder, Shape shape, Consumer<VertexBuilder> vertices, RenderMethod renderMethod);

    BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod);

    ShapeSubmitter newShapeSubmitter(String id);

    Vec3 cameraPosition(Camera camera);

    Vec3 cameraForward(Camera camera);

    void beginShapeRendering();

    void endShapeRendering();

    void endFrame();

    /** Draws now whatever vanilla and text, block, item and entity shapes have queued in shared buffers. */
    void flushObjects();

    /** Hands {@code scope} a runnable that draws one such shape and flushes it, with nothing older left in the buffers. */
    default void drawAlone(VertexBuilder builder, Runnable draw, Consumer<Runnable> scope) {
        flushObjects();
        scope.accept(() -> {
            try {
                draw.run();
            } finally {
                flushObjects();
            }
        });
    }

    /** Transforms a position by a matrix in place, as Vector3f.mulPosition does. */
    org.joml.Vector3f transformPosition(org.joml.Vector3f vec, org.joml.Matrix4f matrix);

    void rotate(com.mojang.blaze3d.vertex.PoseStack stack, org.joml.Quaternionf rotation);

    net.minecraft.world.entity.Entity cameraEntity(net.minecraft.client.Minecraft mc);

    void applyLineWidth(float width);

    void profilerPush(String name);

    void profilerPop();

    Identifier id(String namespace, String path);

    Optional<InputStream> openResource(ResourceManager manager, Identifier location) throws IOException;
}
