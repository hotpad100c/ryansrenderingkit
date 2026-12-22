package ml.mypals.ryansrenderingkit.era.pipeline;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.era.pipeline.MeshDataExt;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.Backend;
import ml.mypals.ryansrenderingkit.render.backend.ShapeDebugDrawer;
import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import ml.mypals.ryansrenderingkit.render.backend.DirectShapeSubmitter;
import ml.mypals.ryansrenderingkit.render.backend.ShapeSubmitter;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;


import net.minecraft.util.profiling.Profiler;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import java.util.function.Consumer;

public final class PipelineBackend implements Backend {
    private final ShapeDebugDrawer shapeDebugDrawer = new PipelineShapeDebugDrawer();

    @Override
    public ShapeDebugDrawer shapeDebugDrawer() {
        return shapeDebugDrawer;
    }

    private final BlockShapeRenderer blockRenderer = new PipelineBlockRenderer();

    @Override
    public BlockShapeRenderer blockRenderer() {
        return blockRenderer;
    }

    private final ItemShapeRenderer itemRenderer = new PipelineItemRenderer();

    @Override
    public ItemShapeRenderer itemRenderer() {
        return itemRenderer;
    }

    private final EntityShapeRenderer entityRenderer = new PipelineEntityRenderer();

    @Override
    public EntityShapeRenderer entityRenderer() {
        return entityRenderer;
    }

    private final TextShapeRenderer textRenderer = new PipelineTextRenderer();

    @Override
    public TextShapeRenderer textRenderer() {
        return textRenderer;
    }

    @Override
    public ConsumerVertexSink newVertexSink() {
        return new PipelineVertexSink();
    }

    @Override
    public BufferSlot newBufferSlot() {
        return new PipelineBufferSlot();
    }

    //? if <1.21.11 {
    /*private float lineWidth = 1.0f;
    *///?}
    //? if <1.21.6 {
    /*private float[] shaderColor = {1, 1, 1, 1};
    *///?}
    private boolean depthTest;
    private boolean cull;
    private boolean polygonOffset;
    private float polygonOffsetFactor;
    private float polygonOffsetUnits;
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

        if (seeThrough) {
            GlStateManager._disableDepthTest();
        } else {
            GlStateManager._enableDepthTest();
        }
        GlStateManager._disableCull();
        GlStateManager._enablePolygonOffset();
        GlStateManager._polygonOffset(-1.0f, -1.0f);

        //?if < 1.21.6 {
        /*RenderSystem.setShaderColor(1,1,1,1);
        *///?}
    }

    @Override
    public void restoreRenderSystem() {
        //? if <1.21.11 {
        /*RenderSystem.lineWidth(lineWidth);
        *///?}

        set(depthTest, GlStateManager::_enableDepthTest, GlStateManager::_disableDepthTest);
        GlStateManager._polygonOffset(polygonOffsetFactor, polygonOffsetUnits);
        set(polygonOffset, GlStateManager::_enablePolygonOffset, GlStateManager::_disablePolygonOffset);
        set(cull, GlStateManager::_enableCull, GlStateManager::_disableCull);

        //?if < 1.21.6 {
        /*RenderSystem.setShaderColor(1,1,1,1);
        *///?}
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
            return false;
        }

        MeshData builtBuffer = builder.getBufferBuilder().build();
        if (builtBuffer != null) {
            ByteBufferBuilder byteBufferBuilder = null;
            if (renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
                int vertexCount = builtBuffer.drawState().vertexCount();
                int bufferSize = vertexCount * Integer.BYTES;
                byteBufferBuilder = new ByteBufferBuilder(bufferSize);
                ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                        byteBufferBuilder,
                        RenderSystem.getProjectionType().vertexSorting()
                );
            }
            builder.setUpRendererSystem(null);

            if(builder.isSeeThrough()){
                renderMethod.seeThroughType().draw(builtBuffer);
            }else {
                renderMethod.normalRenderType().draw(builtBuffer);
            }

            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }

            return true;
    }

    @Override
    public void drawImmediate(ImmediateVertexBuilder builder, Shape shape, Consumer<VertexBuilder> vertexBuilderConsumer, RenderMethod renderMethod) {
        builder.beginBuffer(renderMethod);

        vertexBuilderConsumer.accept(builder);

        if (builder.getBufferBuilder().vertices == 0) {
            return;
        }
        MeshData builtBuffer = builder.getBufferBuilder().build();
        if (builtBuffer != null) {
            ByteBufferBuilder byteBufferBuilder = null;

            if (shape.getBaseColor().getAlpha() < 255 && renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
                int vertexCount = builtBuffer.drawState().vertexCount();
                int bufferSize = vertexCount * Integer.BYTES;
                byteBufferBuilder = new ByteBufferBuilder(bufferSize);
                ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                        byteBufferBuilder,
                        RenderSystem.getProjectionType().vertexSorting()
                );
            }
            builder.setUpRendererSystem(shape);

            if(builder.isSeeThrough()){
                renderMethod.seeThroughType().draw(builtBuffer);
            }else {
                renderMethod.normalRenderType().draw(builtBuffer);
            }

            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }
    }

    @Override
    public BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        return new PipelineBufferedDrawer(owner, renderMethod);
    }

    @Override
    public ShapeSubmitter newShapeSubmitter(String id) {
        return new DirectShapeSubmitter();
    }

    @Override
    public Vec3 cameraForward(Camera camera) {
        return Vec3.directionFromRotation(/*? if >=1.21.11 {*/camera.xRot(), camera.yRot()/*?} else {*//*camera.getXRot(), camera.getYRot()*//*?}*/);
    }

    @Override
    public Vec3 cameraPosition(Camera camera) {
        return camera/*? if >=1.21.11 {*/.position()/*?} else {*//*.getPosition()*//*?}*/;
    }

    @Override
    public void beginShapeRendering() {
            //? if <1.21.11 {
            /*lineWidth = RenderSystem.getShaderLineWidth();
            *///?}
            //? if <1.21.6 {
            /*shaderColor = RenderSystem.getShaderColor().clone();
            *///?}
            blend = GL11.glIsEnabled(GL11.GL_BLEND);
            blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
            blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
            blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
            blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(
                    GL11.GL_SRC_ALPHA,
                    GL11.GL_ONE_MINUS_SRC_ALPHA,
                    GL11.GL_ONE,
                    GL11.GL_ZERO
            );
    }

    @Override
    public void endShapeRendering() {
            //? if <1.21.11 {
            /*RenderSystem.lineWidth(lineWidth);
            *///?}
            //? if <1.21.6 {
            /*RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
            *///?}
            GlStateManager._blendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
            set(blend, GlStateManager::_enableBlend, GlStateManager::_disableBlend);
    }

    @Override
    public void endFrame() {
    }

    @Override
    public void flushObjects() {
        //? if >=1.21.9 {
        ml.mypals.ryansrenderingkit.utils.Helpers.flushFeatures(Minecraft.getInstance());
        //?} else
        //Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
    }

    @Override
    public void applyLineWidth(float width) {
        //? if <1.21.11 {
        /*RenderSystem.lineWidth(width);
        *///?}
    }

    @Override
    public void profilerPush(String name) {
        Profiler.get().push(name);
    }

    @Override
    public void profilerPop() {
        Profiler.get().pop();
    }

    @Override
    public Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);

    }

    @Override
    public Optional<InputStream> openResource(ResourceManager manager, Identifier location) throws IOException {
        Optional<Resource> optional = manager.getResource(location);
        if (optional.isEmpty()) return Optional.empty();
        return Optional.of(optional.get().open());
    }

    @Override
    public org.joml.Vector3f transformPosition(org.joml.Vector3f vec, org.joml.Matrix4f matrix) {
        return vec.mulPosition(matrix);
    }

    @Override
    public net.minecraft.world.entity.Entity cameraEntity(Minecraft mc) {
        //? if <1.21.9 {
        /*return mc.cameraEntity;
        *///?} else {
        return mc.getCameraEntity();
        //?}
    }

    @Override
    public void rotate(com.mojang.blaze3d.vertex.PoseStack stack, org.joml.Quaternionf rotation) {
        ml.mypals.ryansrenderingkit.utils.Compat.rotate(stack, rotation);
    }
}
