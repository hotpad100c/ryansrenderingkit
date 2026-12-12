package ml.mypals.ryansrenderingkit.era.submit;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.era.submit.MeshDataExt;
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
import ml.mypals.ryansrenderingkit.RyansRenderingKit;
import ml.mypals.ryansrenderingkit.render.MainRender;
//? >= 26.2 {
import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
//?}
//? >= 1.21.5 && < 26.2 {
/*import org.lwjgl.opengl.GL11;
*///?}

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import static ml.mypals.ryansrenderingkit.test.Debug.registerDebugCommands;

import net.minecraft.util.profiling.Profiler;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import java.util.function.Consumer;

public final class SubmitBackend implements Backend {
    private final ShapeDebugDrawer shapeDebugDrawer = new SubmitShapeDebugDrawer();

    @Override
    public ShapeDebugDrawer shapeDebugDrawer() {
        return shapeDebugDrawer;
    }

    private final BlockShapeRenderer blockRenderer = new SubmitBlockRenderer();

    @Override
    public BlockShapeRenderer blockRenderer() {
        return blockRenderer;
    }

    private final ItemShapeRenderer itemRenderer = new SubmitItemRenderer();

    @Override
    public ItemShapeRenderer itemRenderer() {
        return itemRenderer;
    }

    private final EntityShapeRenderer entityRenderer = new SubmitEntityRenderer();

    @Override
    public EntityShapeRenderer entityRenderer() {
        return entityRenderer;
    }

    private final TextShapeRenderer textRenderer = new SubmitTextRenderer();

    @Override
    public TextShapeRenderer textRenderer() {
        return textRenderer;
    }

    @Override
    public ConsumerVertexSink newVertexSink() {
        return new SubmitVertexSink();
    }

    @Override
    public BufferSlot newBufferSlot() {
        return new SubmitBufferSlot();
    }

    @Override
    public void setUpRenderSystem(boolean seeThrough) {
        //?if<26.2{
        /*if (seeThrough) {
            //?if >=1.21.5{
            GlStateManager._disableDepthTest();
            //?} else {
            /^RenderSystem.disableDepthTest();
            ^///?}
        } else {
            //?if >=1.21.5{
            GlStateManager._enableDepthTest();
            //?} else {
            /^RenderSystem.enableDepthTest();
            ^///?}
        }
        //?if >=1.21.5{
        GlStateManager._disableCull();
        GlStateManager._enablePolygonOffset();
        GlStateManager._polygonOffset(-1.0f, -1.0f);
        //?} else {
        /^RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0f, -1.0f);
        ^///?}

        //?if < 1.21.6 {
        /^RenderSystem.setShaderColor(1,1,1,1);
        ^///?}
        *///?}
    }

    @Override
    public void restoreRenderSystem() {
        //?if<26.2{
        /*//? if <1.21.11 {
        /^RenderSystem.lineWidth(1.0f);
        ^///?}

        //?if >=1.21.5{
        GlStateManager._enableDepthTest();
        GlStateManager._disablePolygonOffset();
        GlStateManager._enableCull();
        //?} else {
        /^RenderSystem.enableDepthTest();
        RenderSystem.disablePolygonOffset();
        RenderSystem.enableCull();
        ^///?}

        //?if < 1.21.6 {
        /^RenderSystem.setShaderColor(1,1,1,1);
        ^///?}
        *///?}
    }

    @Override
    public void prepareBatch(RenderMethod renderMethod) {
    }

    @Override
    public boolean flushBatch(BatchVertexBuilder builder, RenderMethod renderMethod) {
        //? if <26.2 {
        /*if (!builder.isBuilding() || builder.getBufferBuilder().vertices == 0) {
            //? if <=1.20.6 && >1.18.2 {
            /^builder.getBufferBuilder().endOrDiscardIfEmpty();
            builder.clearBufferBuilder();
            ^///?}
            //? if <=1.18.2 {
            /^builder.getBufferBuilder().endVertex();
            builder.clearBufferBuilder();
            ^///?}
            return false;
        }

        //? if > 1.20.6 {
        MeshData builtBuffer = builder.getBufferBuilder().build();
        //?} else if > 1.18.2 {
        /^BufferBuilder.RenderedBuffer builtBuffer = builder.getBufferBuilder().end();
        ^///?}
        //? if >1.18.2 {
        if (builtBuffer != null) {
        //?} else {
        /^if (builder.getBufferBuilder().vertices != 0) {
        ^///?}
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
            /^ByteBufferBuilder byteBufferBuilder = null;
            if (renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
                int vertexCount = builtBuffer.drawState().vertexCount();
                int bufferSize = vertexCount * Integer.BYTES;
                byteBufferBuilder = new ByteBufferBuilder(bufferSize);
                ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                        byteBufferBuilder,
                        RenderSystem.getVertexSorting()
                );
            }
            ^///?}
            builder.setUpRendererSystem(null);

            //? if >= 1.21.5 {
            if(builder.isSeeThrough()){
                renderMethod.seeThroughType().draw(builtBuffer);
            }else {
                renderMethod.normalRenderType().draw(builtBuffer);
            }
            //?} else if > 1.18.2 {
            /^BufferUploader.drawWithShader(builtBuffer);
            ^///?} else {
            /^Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
            builder.getBufferBuilder().setQuadSortOrigin((float) camera.getPosition().x(), (float) camera.getPosition().y(), (float) camera.getPosition().z());
            builder.getBufferBuilder().end();
            BufferUploader.end(builder.getBufferBuilder());
            ^///?}

            //? if > 1.20.6 && < 1.21.5 {
            /^builtBuffer.close();
            ^///?}
            //? if > 1.20.6 {
            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            //?}
            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }

            return true;
        *///?} else {
        builder.clearBufferBuilder();
        builder.releaseBufferSlot();
        return true;
        //?}
    }

    @Override
    public void drawImmediate(ImmediateVertexBuilder builder, Shape shape, Consumer<VertexBuilder> vertexBuilderConsumer, RenderMethod renderMethod) {
        //? if <26.2 {
        /*builder.beginBuffer(renderMethod);

        //? if < 1.21.5 {
        /^RenderSystem.setShader(renderMethod.shader());
        ^///?}
        vertexBuilderConsumer.accept(builder);

        if (builder.getBufferBuilder().vertices == 0) {
            //? if <=1.20.6 && >1.18.2 {
            /^builder.getBufferBuilder().endOrDiscardIfEmpty();
            builder.clearBufferBuilder();
            ^///?}
            //? if <=1.18.2 {
            /^builder.getBufferBuilder().endVertex();
            builder.clearBufferBuilder();
            ^///?}
            return;
        }
        //? if > 1.20.6 {
        MeshData builtBuffer = builder.getBufferBuilder().build();
        //?} else if > 1.18.2 {
        /^BufferBuilder.RenderedBuffer builtBuffer = builder.getBufferBuilder().end();
        ^///?}
        //? if >1.18.2 {
        if (builtBuffer != null) {
        //?} else {
        /^if (builder.getBufferBuilder().vertices != 0) {
        ^///?}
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
            /^ByteBufferBuilder byteBufferBuilder = null;

            if (shape.getBaseColor().getAlpha() < 255 && renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
                int vertexCount = builtBuffer.drawState().vertexCount();
                int bufferSize = vertexCount * Integer.BYTES;
                byteBufferBuilder = new ByteBufferBuilder(bufferSize);
                ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                        byteBufferBuilder,
                        RenderSystem.getVertexSorting()
                );
            }
            ^///?}
            builder.setUpRendererSystem(shape);

            //? if >= 1.21.5 {
            if(builder.isSeeThrough()){
                renderMethod.seeThroughType().draw(builtBuffer);
            }else {
                renderMethod.normalRenderType().draw(builtBuffer);
            }
            //?} else if > 1.18.2 {
            /^BufferUploader.drawWithShader(builtBuffer);
            ^///?} else {
            /^Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
            builder.getBufferBuilder().setQuadSortOrigin((float) camera.getPosition().x(), (float) camera.getPosition().y(), (float) camera.getPosition().z());
            builder.getBufferBuilder().end();
            BufferUploader.end(builder.getBufferBuilder());
            ^///?}

            //? if > 1.20.6 && < 1.21.5 {
            /^builtBuffer.close();
            ^///?}
            //? if > 1.20.6 {
            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            //?}
            builder.restoreRendererSystem();
            builder.clearBufferBuilder();
        }
            *///?}
    }

    @Override
    public BufferedDrawer newBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        return new SubmitBufferedDrawer(owner, renderMethod);
    }

    @Override
    public ShapeSubmitter newShapeSubmitter(String id) {
        //? if >=26.2 {
        return new SubmitShapeSubmitter(id);
        //?} else {
        /*return new DirectShapeSubmitter();
        *///?}
    }

    @Override
    public Vec3 cameraForward(Camera camera) {
        return Vec3.directionFromRotation(camera.xRot(), camera.yRot());
    }

    @Override
    public Vec3 cameraPosition(Camera camera) {
        return camera .position();
    }

    @Override
    public void registerHooks() {
        //? if >=26.2 {
        LevelRenderEvents.COLLECT_SUBMITS.register(this::collectSubmits);
        LevelRenderEvents./*? if >=26.4 {*//*AFTER_RENDER_PASS*//*?} else {*/END_MAIN/*?}*/.register(context -> SubmitFrame.drawPendingBuffered());
        //?} else {
        /*LevelRenderEvents.END_MAIN.register(this::renderFromEvent);
        *///?}

        ClientTickEvents.END_LEVEL_TICK.register(c -> RyansRenderingKit.onLevelTickEnd(c.getGameTime()));
        ClientTickEvents.START_LEVEL_TICK.register(c -> RyansRenderingKit.onLevelTickStart());

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) ->
                        registerDebugCommands(dispatcher)
        );
    }

    //? if >=26.2 {
    private void collectSubmits(LevelRenderContext context) {
        SubmitFrame.begin(context.submitNodeCollector());
        try {
            renderFromEvent(context);
        } finally {
            SubmitFrame.end();
        }
    }
    //?}

    @Override
    public void renderFromEvent(Object context) {
        LevelRenderContext ctx = (LevelRenderContext) context;
        MainRender.render(
                ctx.poseStack(), ctx.gameRenderer().mainCamera(),
                Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true)
        );
    }

    @Override
    public void beginShapeRendering() {
    }

    @Override
    public void endShapeRendering() {
    }

    @Override
    public void endFrame() {
        //? >= 26.2 {
        BuilderManagers.flushEndFrame();
        //? if >= 26.3 {
        ml.mypals.ryansrenderingkit.utils.Helpers.endFrame();
        //?}
        //?}
    }

    @Override
    public void applyLineWidth(float width) {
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
        return mc.getCameraEntity();
    }

    @Override
    public void rotate(com.mojang.blaze3d.vertex.PoseStack stack, org.joml.Quaternionf rotation) {
        ml.mypals.ryansrenderingkit.utils.Compat.rotate(stack, rotation);
    }
}
