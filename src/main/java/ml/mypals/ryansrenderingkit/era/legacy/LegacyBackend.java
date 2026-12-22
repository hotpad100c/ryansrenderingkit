package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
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
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.function.Consumer;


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

    private boolean depthTest;
    private boolean cull;
    private boolean polygonOffset;
    private float polygonOffsetFactor;
    private float polygonOffsetUnits;
    private boolean texture;
    private boolean lighting;
    private boolean alphaTest;
    private int shadeModel;

    private final float[] color = new float[4];
    private float lineWidth;
    private boolean blend;
    private int blendSrcRgb;
    private int blendDstRgb;
    private int blendSrcAlpha;
    private int blendDstAlpha;

    @Override
    public void setUpRenderSystem(boolean seeThrough) {
        depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        polygonOffset = GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL);
        polygonOffsetFactor = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_FACTOR);
        polygonOffsetUnits = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_UNITS);
        texture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        alphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        shadeModel = GL11.glGetInteger(GL11.GL_SHADE_MODEL);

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
        set(depthTest, RenderSystem::enableDepthTest, RenderSystem::disableDepthTest);
        RenderSystem.polygonOffset(polygonOffsetFactor, polygonOffsetUnits);
        set(polygonOffset, RenderSystem::enablePolygonOffset, RenderSystem::disablePolygonOffset);
        set(cull, RenderSystem::enableCull, RenderSystem::disableCull);
        set(texture, RenderSystem::enableTexture, RenderSystem::disableTexture);
        set(lighting, RenderSystem::enableLighting, RenderSystem::disableLighting);
        set(alphaTest, RenderSystem::enableAlphaTest, RenderSystem::disableAlphaTest);
        RenderSystem.shadeModel(shadeModel);
        RenderSystem.color4f(1, 1, 1, 1);
    }

    private static void set(boolean on, Runnable enable, Runnable disable) {
        (on ? enable : disable).run();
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
    public void beginShapeRendering() {
        lineWidth = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
        GL11.glGetFloatv(GL11.GL_CURRENT_COLOR, color);
        blend = GL11.glIsEnabled(GL11.GL_BLEND);
        blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);

        // Shapes start from these; what was there before comes back in endShapeRendering.
        RenderSystem.lineWidth(1.0f);
        RenderSystem.color4f(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    @Override
    public void endShapeRendering() {
        RenderSystem.lineWidth(lineWidth);
        RenderSystem.color4f(color[0], color[1], color[2], color[3]);
        RenderSystem.blendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
        set(blend, RenderSystem::enableBlend, RenderSystem::disableBlend);
    }

    @Override
    public void endFrame() {
    }

    @Override
    public void flushObjects() {
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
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
