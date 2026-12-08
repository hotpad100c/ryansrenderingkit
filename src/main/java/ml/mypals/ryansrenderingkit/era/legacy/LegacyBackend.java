package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import ml.mypals.ryansrenderingkit.RyansRenderingKit;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.render.MainRender;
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
//? if >=1.16 {
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
//?} else {
/*import ml.mypals.ryansrenderingkit.era.legacy.command.LegacyCommands;
*///?}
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

public final class LegacyBackend implements Backend {
    private final ShapeDebugDrawer shapeDebugDrawer = new LegacyShapeDebugDrawer();
    private final BlockShapeRenderer blockRenderer = new LegacyBlockRenderer();
    private final ItemShapeRenderer itemRenderer = new LegacyItemRenderer();
    private final EntityShapeRenderer entityRenderer = new LegacyEntityRenderer();
    private final TextShapeRenderer textRenderer = new LegacyTextRenderer();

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
        return new LegacyVertexSink();
    }

    @Override
    public BufferSlot newBufferSlot() {
        return new LegacyBufferSlot();
    }

    @Override
    public void setUpRenderSystem(boolean seeThrough) {
        if (seeThrough) {
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0f, -1.0f);
        RenderSystem.disableTexture();
        RenderSystem.disableLighting();
        RenderSystem.disableAlphaTest();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        RenderSystem.color4f(1, 1, 1, 1);
    }

    @Override
    public void restoreRenderSystem() {
        RenderSystem.lineWidth(1.0f);
        RenderSystem.enableDepthTest();
        RenderSystem.disablePolygonOffset();
        RenderSystem.enableCull();
        RenderSystem.enableTexture();
        RenderSystem.enableAlphaTest();
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.color4f(1, 1, 1, 1);
    }

    @Override
    public void prepareBatch(RenderMethod renderMethod) {
    }

    @Override
    public boolean flushBatch(BatchVertexBuilder builder, RenderMethod renderMethod) {
        if (!builder.isBuilding() || builder.getBufferBuilder().vertices == 0) {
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
        if (builder.getBufferBuilder().vertices == 0) {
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
            LegacyTriangleSorter.sortBackToFront(bufferBuilder, renderMethod.format(), 0, 0, 0);
        }
        bufferBuilder.end();
        BufferUploader.end(bufferBuilder);
        builder.restoreRendererSystem();
        builder.clearBufferBuilder();
    }

    static void discard(VertexBuilder builder) {
        BufferBuilder bufferBuilder = builder.getBufferBuilder();
        if (bufferBuilder != null && bufferBuilder.building()) {
            bufferBuilder.end();
            bufferBuilder.popNextBuffer();
        }
        builder.clearBufferBuilder();
    }

    @Override
    public BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        return new LegacyBufferedDrawer(owner, renderMethod);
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
        //? if >=1.16 {
        WorldRenderEvents.AFTER_ENTITIES.register(this::renderFromEvent);
        registerDebugCommands(ClientCommandManager.DISPATCHER);
        //?} else {
        /*registerDebugCommands(LegacyCommands.DISPATCHER);
        *///?}
    }

    @Override
    public void renderFromEvent(Object context) {
        //? if >=1.16 {
        WorldRenderContext ctx = (WorldRenderContext) context;
        MainRender.render(ctx.matrixStack(), ctx.camera(), ctx.tickDelta());
        //?} else {
        /*throw new UnsupportedOperationException("1.15 renders from LevelRendererMixin");
        *///?}
    }

    @Override
    public void beginShapeRendering() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    @Override
    public void endShapeRendering() {
        RenderSystem.disableBlend();
    }

    @Override
    public void endFrame() {
    }

    @Override
    public void applyLineWidth(float width) {
        RenderSystem.lineWidth(width);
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
        float x = vec.x(), y = vec.y(), z = vec.z();
        float newX = org.joml.Math.fma(matrix.m00(), x, org.joml.Math.fma(matrix.m10(), y, org.joml.Math.fma(matrix.m20(), z, matrix.m30())));
        float newY = org.joml.Math.fma(matrix.m01(), x, org.joml.Math.fma(matrix.m11(), y, org.joml.Math.fma(matrix.m21(), z, matrix.m31())));
        float newZ = org.joml.Math.fma(matrix.m02(), x, org.joml.Math.fma(matrix.m12(), y, org.joml.Math.fma(matrix.m22(), z, matrix.m32())));
        return vec.set(newX, newY, newZ);
    }

    @Override
    public net.minecraft.world.entity.Entity cameraEntity(Minecraft mc) {
        return mc.cameraEntity;
    }

    @Override
    public void rotate(com.mojang.blaze3d.vertex.PoseStack stack, org.joml.Quaternionf rotation) {
        ml.mypals.ryansrenderingkit.utils.Compat.rotate(stack, new com.mojang.math.Quaternion(rotation.x, rotation.y, rotation.z, rotation.w));
    }
}
