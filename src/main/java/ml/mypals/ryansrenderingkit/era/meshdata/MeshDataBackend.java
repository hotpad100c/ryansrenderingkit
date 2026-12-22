package ml.mypals.ryansrenderingkit.era.meshdata;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.era.meshdata.MeshDataExt;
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

//?if>1.21.1{
import net.minecraft.util.profiling.Profiler;
//?}
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import java.util.function.Consumer;

public final class MeshDataBackend implements Backend {
    private final ShapeDebugDrawer shapeDebugDrawer = new MeshDataShapeDebugDrawer();

    @Override
    public ShapeDebugDrawer shapeDebugDrawer() {
        return shapeDebugDrawer;
    }

    private final BlockShapeRenderer blockRenderer = new MeshDataBlockRenderer();

    @Override
    public BlockShapeRenderer blockRenderer() {
        return blockRenderer;
    }

    private final ItemShapeRenderer itemRenderer = new MeshDataItemRenderer();

    @Override
    public ItemShapeRenderer itemRenderer() {
        return itemRenderer;
    }

    private final EntityShapeRenderer entityRenderer = new MeshDataEntityRenderer();

    @Override
    public EntityShapeRenderer entityRenderer() {
        return entityRenderer;
    }

    private final TextShapeRenderer textRenderer = new MeshDataTextRenderer();

    @Override
    public TextShapeRenderer textRenderer() {
        return textRenderer;
    }

    @Override
    public ConsumerVertexSink newVertexSink() {
        return new MeshDataVertexSink();
    }

    @Override
    public BufferSlot newBufferSlot() {
        return new MeshDataBufferSlot();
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
            return false;
        }

        //? if > 1.20.6 {
        MeshData builtBuffer = builder.getBufferBuilder().build();
        //?} else if > 1.18.2 {
        /*BufferBuilder.RenderedBuffer builtBuffer = builder.getBufferBuilder().end();
        *///?}
        if (builtBuffer != null) {
            //? if >1.21.1 {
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
            //?}
            //? if >1.20.6 && <=1.21.1 {
            /*ByteBufferBuilder byteBufferBuilder = null;
            if (renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
                int vertexCount = builtBuffer.drawState().vertexCount();
                int bufferSize = vertexCount * Integer.BYTES;
                byteBufferBuilder = new ByteBufferBuilder(bufferSize);
                ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                        byteBufferBuilder,
                        RenderSystem.getVertexSorting()
                );
            }
            *///?}
            builder.setUpRendererSystem(null);

            BufferUploader.drawWithShader(builtBuffer);

            //? if > 1.20.6 && < 1.21.5 {
            /*builtBuffer.close();
            *///?}
            //? if > 1.20.6 {
            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            //?}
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
            return;
        }
        //? if > 1.20.6 {
        MeshData builtBuffer = builder.getBufferBuilder().build();
        //?} else if > 1.18.2 {
        /*BufferBuilder.RenderedBuffer builtBuffer = builder.getBufferBuilder().end();
        *///?}
        if (builtBuffer != null) {
            //? if >1.21.1 {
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
            //?}
            //? if >1.20.6 && <=1.21.1 {
            /*ByteBufferBuilder byteBufferBuilder = null;

            if (shape.getBaseColor().getAlpha() < 255 && renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
                int vertexCount = builtBuffer.drawState().vertexCount();
                int bufferSize = vertexCount * Integer.BYTES;
                byteBufferBuilder = new ByteBufferBuilder(bufferSize);
                ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                        byteBufferBuilder,
                        RenderSystem.getVertexSorting()
                );
            }
            *///?}
            builder.setUpRendererSystem(shape);

            BufferUploader.drawWithShader(builtBuffer);

            //? if > 1.20.6 && < 1.21.5 {
            /*builtBuffer.close();
            *///?}
            //? if > 1.20.6 {
            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            //?}
            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }
    }

    @Override
    public BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        return new MeshDataBufferedDrawer(owner, renderMethod);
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
        //? if >1.21.1 && <1.21.4 {
        /*// Shapes are drawn after the last time vanilla flushes this buffer with the world's view matrix.
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
        *///?}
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
        //?if>1.21.1{
        Profiler.get().push(name);
        //?}else{
        /*if(Minecraft.getInstance() != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.getProfiler().push(name);
        }
        *///?}
    }

    @Override
    public void profilerPop() {
        //?if>1.21.1{
        Profiler.get().pop();
        //?}else{
        /*if(Minecraft.getInstance() != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.getProfiler().pop();
        }
        *///?}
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
        return mc.cameraEntity;
    }

    @Override
    public void rotate(com.mojang.blaze3d.vertex.PoseStack stack, org.joml.Quaternionf rotation) {
        ml.mypals.ryansrenderingkit.utils.Compat.rotate(stack, rotation);
    }
}
