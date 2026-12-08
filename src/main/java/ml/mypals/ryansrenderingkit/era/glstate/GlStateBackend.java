package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferUploader;
import ml.mypals.ryansrenderingkit.RyansRenderingKit;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.era.glstate.command.LegacyCommands;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.Backend;
import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import ml.mypals.ryansrenderingkit.render.backend.DirectShapeSubmitter;
import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.ShapeDebugDrawer;
import ml.mypals.ryansrenderingkit.render.backend.ShapeSubmitter;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.test.Debug.registerDebugCommands;

// 1.14: no PoseStack or RenderSystem; the camera rotation lives in the GL model-view matrix and state goes through GlStateManager.
public final class GlStateBackend implements Backend {
    private final ShapeDebugDrawer shapeDebugDrawer = new GlStateShapeDebugDrawer();
    private final BlockShapeRenderer blockRenderer = new GlStateBlockRenderer();
    private final ItemShapeRenderer itemRenderer = new GlStateItemRenderer();
    private final EntityShapeRenderer entityRenderer = new GlStateEntityRenderer();
    private final TextShapeRenderer textRenderer = new GlStateTextRenderer();
    private static final BufferUploader UPLOADER = new BufferUploader();

    @Override
    public ShapeDebugDrawer shapeDebugDrawer() {
        return shapeDebugDrawer;
    }

    @Override
    public BlockShapeRenderer blockRenderer() {
        return blockRenderer;
    }

    @Override
    public ItemShapeRenderer itemRenderer() {
        return itemRenderer;
    }

    @Override
    public EntityShapeRenderer entityRenderer() {
        return entityRenderer;
    }

    @Override
    public TextShapeRenderer textRenderer() {
        return textRenderer;
    }

    @Override
    public ConsumerVertexSink newVertexSink() {
        return new GlStateVertexSink();
    }

    @Override
    public BufferSlot newBufferSlot() {
        return new GlStateBufferSlot();
    }

    @Override
    public void setUpRenderSystem(boolean seeThrough) {
        if (seeThrough) {
            GlStateManager.disableDepthTest();
        } else {
            GlStateManager.enableDepthTest();
        }
        GlStateManager.disableCull();
        GlStateManager.enablePolygonOffset();
        GlStateManager.polygonOffset(-1.0f, -1.0f);
        GlStateManager.disableTexture();
        GlStateManager.disableLighting();
        GlStateManager.disableAlphaTest();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.color4f(1, 1, 1, 1);
    }

    @Override
    public void restoreRenderSystem() {
        GlStateManager.lineWidth(1.0f);
        GlStateManager.enableDepthTest();
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableCull();
        GlStateManager.enableTexture();
        GlStateManager.enableAlphaTest();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.color4f(1, 1, 1, 1);
    }

    @Override
    public void prepareBatch(RenderMethod renderMethod) {
    }

    @Override
    public boolean flushBatch(BatchVertexBuilder builder, RenderMethod renderMethod) {
        if (!builder.isBuilding() || builder.getBufferBuilder().getVertexCount() == 0) {
            discard(builder);
            return false;
        }
        draw(builder, null, renderMethod);
        return true;
    }

    @Override
    public void drawImmediate(ImmediateVertexBuilder builder, Shape shape, Consumer<VertexBuilder> vertexBuilderConsumer, RenderMethod renderMethod) {
        builder.beginBuffer(renderMethod);
        vertexBuilderConsumer.accept(builder);
        if (builder.getBufferBuilder().getVertexCount() == 0) {
            discard(builder);
            return;
        }
        draw(builder, shape, renderMethod);
    }

    private static void draw(VertexBuilder builder, Shape shape, RenderMethod renderMethod) {
        builder.setUpRendererSystem(shape);
        BufferBuilder bufferBuilder = builder.getBufferBuilder();
        if (renderMethod.mode() == GL11.GL_TRIANGLES) {
            // vertices are camera-relative, so sort from the origin
            GlStateTriangleSorter.sortBackToFront(bufferBuilder, renderMethod.format(), 0, 0, 0);
        }
        bufferBuilder.end();
        UPLOADER.end(bufferBuilder);
        builder.restoreRendererSystem();
        builder.clearBufferBuilder();
    }

    static void discard(VertexBuilder builder) {
        BufferBuilder bufferBuilder = builder.getBufferBuilder();
        if (bufferBuilder != null && bufferBuilder.building) {
            bufferBuilder.end();
            bufferBuilder.clear();
        }
        builder.clearBufferBuilder();
    }

    @Override
    public BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        return new GlStateBufferedDrawer(owner, renderMethod);
    }

    @Override
    public ShapeSubmitter newShapeSubmitter(String id) {
        return new DirectShapeSubmitter();
    }

    @Override
    public Vec3 cameraForward(Camera camera) {
        return Vec3.directionFromRotation(camera.getXRot(), camera.getYRot());
    }

    @Override
    public Vec3 cameraPosition(Camera camera) {
        return camera.getPosition();
    }

    @Override
    public void registerHooks() {
        ClientTickEvents.END_WORLD_TICK.register(c -> RyansRenderingKit.onLevelTickEnd(c.getGameTime()));
        ClientTickEvents.START_WORLD_TICK.register(c -> RyansRenderingKit.onLevelTickStart());
        registerDebugCommands(LegacyCommands.DISPATCHER);
    }

    @Override
    public void renderFromEvent(Object context) {
        throw new UnsupportedOperationException("1.14 renders from LevelRendererMixin");
    }

    @Override
    public void beginShapeRendering() {
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
    }

    @Override
    public void endShapeRendering() {
        GlStateManager.disableBlend();
    }

    @Override
    public void endFrame() {
    }

    @Override
    public void applyLineWidth(float width) {
        GlStateManager.lineWidth(width);
    }

    @Override
    public void profilerPush(String name) {
        if (Minecraft.getInstance() != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.getProfiler().push(name);
        }
    }

    @Override
    public void profilerPop() {
        if (Minecraft.getInstance() != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.getProfiler().pop();
        }
    }

    @Override
    public Identifier id(String namespace, String path) {
        return new Identifier(namespace, path);
    }

    @Override
    public Optional<InputStream> openResource(ResourceManager manager, Identifier location) throws IOException {
        return Optional.of(manager.getResource(location).getInputStream());
    }

    @Override
    public org.joml.Vector3f transformPosition(org.joml.Vector3f vec, org.joml.Matrix4f matrix) {
        return matrix.transformPosition(vec);
    }

    @Override
    public net.minecraft.world.entity.Entity cameraEntity(Minecraft mc) {
        return mc.cameraEntity;
    }

    @Override
    public void rotate(PoseStack stack, org.joml.Quaternionf rotation) {
        stack.mulPose(rotation);
    }
}
