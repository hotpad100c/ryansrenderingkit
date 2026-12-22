package ml.mypals.ryansrenderingkit.era.gl;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.era.gl.MeshDataExt;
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
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import java.util.function.Consumer;

public final class GlBackend implements Backend {
    private final ShapeDebugDrawer shapeDebugDrawer = new GlShapeDebugDrawer();

    @Override
    public ShapeDebugDrawer shapeDebugDrawer() {
        return shapeDebugDrawer;
    }

    private final BlockShapeRenderer blockRenderer = new GlBlockRenderer();

    @Override
    public BlockShapeRenderer blockRenderer() {
        return blockRenderer;
    }

    private final ItemShapeRenderer itemRenderer = new GlItemRenderer();

    @Override
    public ItemShapeRenderer itemRenderer() {
        return itemRenderer;
    }

    private final EntityShapeRenderer entityRenderer = new GlEntityRenderer();

    @Override
    public EntityShapeRenderer entityRenderer() {
        return entityRenderer;
    }

    private final TextShapeRenderer textRenderer = new GlTextRenderer();

    @Override
    public TextShapeRenderer textRenderer() {
        return textRenderer;
    }

    @Override
    public ConsumerVertexSink newVertexSink() {
        return new GlVertexSink();
    }

    @Override
    public BufferSlot newBufferSlot() {
        return new GlBufferSlot();
    }

    private boolean depthTest;
    private boolean cull;
    private boolean polygonOffset;
    private float polygonOffsetFactor;
    private float polygonOffsetUnits;
    private float[] shaderColor = {1, 1, 1, 1};
    private boolean blend;
    private int blendSrcRgb;
    private int blendDstRgb;
    private int blendSrcAlpha;
    private int blendDstAlpha;
    private float lineWidth = 1.0f;

    @Override
    public void setUpRenderSystem(boolean seeThrough) {
        depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        polygonOffset = GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL);
        polygonOffsetFactor = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_FACTOR);
        polygonOffsetUnits = GL11.glGetFloat(GL11.GL_POLYGON_OFFSET_UNITS);

        if (seeThrough) {
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0f, -1.0f);

        RenderSystem.setShaderColor(1,1,1,1);
    }

    @Override
    public void restoreRenderSystem() {
        // Not when set up: a batch's own width is already applied by then.
        RenderSystem.lineWidth(lineWidth);

        if (depthTest) {
            RenderSystem.enableDepthTest();
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.polygonOffset(polygonOffsetFactor, polygonOffsetUnits);
        if (!polygonOffset) {
            RenderSystem.disablePolygonOffset();
        }
        if (cull) {
            RenderSystem.enableCull();
        }

        RenderSystem.setShaderColor(1,1,1,1);
    }

    @Override
    public void prepareBatch(RenderMethod renderMethod) {
        RenderSystem.setShader(renderMethod.shader());
    }

    @Override
    public boolean flushBatch(BatchVertexBuilder builder, RenderMethod renderMethod) {
        if (!builder.isBuilding() || builder.getBufferBuilder().vertices == 0) {
            //? if <=1.20.6 && >1.18.2 {
            /*builder.getBufferBuilder().endOrDiscardIfEmpty();
            builder.clearBufferBuilder();
            *///?}
            //? if <=1.18.2 {
            /*builder.getBufferBuilder().endVertex();
            builder.clearBufferBuilder();
            *///?}
            return false;
        }

        //? if > 1.18.2 {
        /*BufferBuilder.RenderedBuffer builtBuffer = builder.getBufferBuilder().end();
        *///?}
        //? if >1.18.2 {
        if (builtBuffer != null) {
        //?} else {
        /*if (builder.getBufferBuilder().vertices != 0) {
        *///?}
            builder.setUpRendererSystem(null);

            //? if > 1.18.2 {
            /*BufferUploader.drawWithShader(builtBuffer);
            *///?} else {
            /*// vertices are camera-relative, so sort from the origin
            builder.getBufferBuilder().setQuadSortOrigin(0, 0, 0);
            builder.getBufferBuilder().end();
            BufferUploader.end(builder.getBufferBuilder());
            *///?}

            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }

            return true;
    }

    @Override
    public void drawImmediate(ImmediateVertexBuilder builder, Shape shape, Consumer<VertexBuilder> vertexBuilderConsumer, RenderMethod renderMethod) {
        builder.beginBuffer(renderMethod);

        RenderSystem.setShader(renderMethod.shader());
        vertexBuilderConsumer.accept(builder);

        if (builder.getBufferBuilder().vertices == 0) {
            //? if <=1.20.6 && >1.18.2 {
            /*builder.getBufferBuilder().endOrDiscardIfEmpty();
            builder.clearBufferBuilder();
            *///?}
            //? if <=1.18.2 {
            /*builder.getBufferBuilder().endVertex();
            builder.clearBufferBuilder();
            *///?}
            return;
        }
        //? if > 1.18.2 {
        /*BufferBuilder.RenderedBuffer builtBuffer = builder.getBufferBuilder().end();
        *///?}
        //? if >1.18.2 {
        if (builtBuffer != null) {
        //?} else {
        /*if (builder.getBufferBuilder().vertices != 0) {
        *///?}
            builder.setUpRendererSystem(shape);

            //? if > 1.18.2 {
            /*BufferUploader.drawWithShader(builtBuffer);
            *///?} else {
            /*// vertices are camera-relative, so sort from the origin
            builder.getBufferBuilder().setQuadSortOrigin(0, 0, 0);
            builder.getBufferBuilder().end();
            BufferUploader.end(builder.getBufferBuilder());
            *///?}

            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }
    }

    @Override
    public BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        return new GlBufferedDrawer(owner, renderMethod);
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
        return camera .getPosition();
    }

    @Override
    public void beginShapeRendering() {
            lineWidth = RenderSystem.getShaderLineWidth();
            shaderColor = RenderSystem.getShaderColor().clone();
            blend = GL11.glIsEnabled(GL11.GL_BLEND);
            blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
            blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
            blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
            blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
    }

    @Override
    public void endShapeRendering() {
            RenderSystem.lineWidth(lineWidth);
            RenderSystem.setShaderColor(shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]);
            RenderSystem.blendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
            if (blend) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }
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
        if(Minecraft.getInstance() != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.getProfiler().push(name);
        }
    }

    @Override
    public void profilerPop() {
        if(Minecraft.getInstance() != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.getProfiler().pop();
        }
    }

    @Override
    public Identifier id(String namespace, String path) {
        //? if >=1.21.1 {
        return Identifier.fromNamespaceAndPath(namespace, path);
        //?} else if >=1.19.4 {
        /*return Identifier.tryBuild(namespace, path);
        *///?} else
        //return new Identifier(namespace, path);
    }

    @Override
    public Optional<InputStream> openResource(ResourceManager manager, Identifier location) throws IOException {
        //? if >1.18.2 {
        Optional<Resource> optional = manager.getResource(location);
        //?} else {
        /*Optional<Resource> optional = Optional.of(manager.getResource(location));
        *///?}
        if (!optional.isPresent()) return Optional.empty();
        //? if >1.18.2 {
        return Optional.of(optional.get().open());
        //?} else {
        /*return Optional.of(optional.get().getInputStream());
        *///?}
    }

    @Override
    public org.joml.Vector3f transformPosition(org.joml.Vector3f vec, org.joml.Matrix4f matrix) {
        //? if >1.18.2 {
        return vec.mulPosition(matrix);
        //?} else {
        /*float x = vec.x(), y = vec.y(), z = vec.z();
        float newX = org.joml.Math.fma(matrix.m00(), x, org.joml.Math.fma(matrix.m10(), y, org.joml.Math.fma(matrix.m20(), z, matrix.m30())));
        float newY = org.joml.Math.fma(matrix.m01(), x, org.joml.Math.fma(matrix.m11(), y, org.joml.Math.fma(matrix.m21(), z, matrix.m31())));
        float newZ = org.joml.Math.fma(matrix.m02(), x, org.joml.Math.fma(matrix.m12(), y, org.joml.Math.fma(matrix.m22(), z, matrix.m32())));
        return vec.set(newX, newY, newZ);
        *///?}
    }

    @Override
    public net.minecraft.world.entity.Entity cameraEntity(Minecraft mc) {
        return mc.cameraEntity;
    }

    @Override
    public void rotate(com.mojang.blaze3d.vertex.PoseStack stack, org.joml.Quaternionf rotation) {
        //? if >1.18.2 {
        ml.mypals.ryansrenderingkit.utils.Compat.rotate(stack, rotation);
        //?} else {
        /*ml.mypals.ryansrenderingkit.utils.Compat.rotate(stack, new com.mojang.math.Quaternion(rotation.x, rotation.y, rotation.z, rotation.w));
         *///?}
    }
}
