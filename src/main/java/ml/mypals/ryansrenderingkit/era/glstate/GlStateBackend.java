package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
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
        set(depthTest, GlStateManager::enableDepthTest, GlStateManager::disableDepthTest);
        GlStateManager.polygonOffset(polygonOffsetFactor, polygonOffsetUnits);
        set(polygonOffset, GlStateManager::enablePolygonOffset, GlStateManager::disablePolygonOffset);
        set(cull, GlStateManager::enableCull, GlStateManager::disableCull);
        set(texture, GlStateManager::enableTexture, GlStateManager::disableTexture);
        set(lighting, GlStateManager::enableLighting, GlStateManager::disableLighting);
        set(alphaTest, GlStateManager::enableAlphaTest, GlStateManager::disableAlphaTest);
        GlStateManager.shadeModel(shadeModel);
        GlStateManager.color4f(1, 1, 1, 1);
    }

    private static void set(boolean on, Runnable enable, Runnable disable) {
        (on ? enable : disable).run();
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
    public void beginShapeRendering() {
        lineWidth = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
        GL11.glGetFloatv(GL11.GL_CURRENT_COLOR, color);
        blend = GL11.glIsEnabled(GL11.GL_BLEND);
        blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);

        // Shapes start from these; what was there before comes back in endShapeRendering.
        GlStateManager.lineWidth(1.0f);
        GlStateManager.color4f(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
    }

    @Override
    public void endShapeRendering() {
        GlStateManager.lineWidth(lineWidth);
        GlStateManager.color4f(color[0], color[1], color[2], color[3]);
        GlStateManager.blendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
        set(blend, GlStateManager::enableBlend, GlStateManager::disableBlend);
    }

    @Override
    public void endFrame() {
    }

    @Override
    public void flushObjects() {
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
