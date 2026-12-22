package ml.mypals.ryansrenderingkit.era.pipeline;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeStorage;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
//? < 1.21.6 {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}
import java.awt.*;
import java.util.function.Consumer;
//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
//?if < 26.1{
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}else{
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?}
//?}

import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;

public final class PipelineEntityRenderer implements EntityShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(EntityShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        //? if <1.21.9 {
        /*MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();
        *///?}
        //? <1.21.6 {
        /*RenderSystem.setShaderColor((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        *///?}
        poseStack.pushPose();
            poseStack.last().mulPose(builder.getPositionMatrix());

        //? if <1.21.9 {
        /*dispatcher.render(shape.entity, 0, 0, 0,
                //? <= 1.20.4 {
                /^shape.entity.getPose().ordinal(),
                ^///?} else if <=1.21.1 {
                /^shape.entity.getPose().id(),
                ^///?}
                shape.getTransformer().getTickDelta(),
                poseStack, multiBufferSource, shape.light);
        *///?} else {
        EntityRenderState entityRenderState = dispatcher.extractEntity(shape.entity, shape.getTransformer().getTickDelta());
        entityRenderState.lightCoords = shape.light;
        //? if <26.2 {
        /*SubmitNodeCollector submitNodeCollector = mc.gameRenderer.getSubmitNodeStorage();
        *///?} else {
        SubmitNodeStorage submitNodeCollector = new SubmitNodeStorage();
        //?}
        //?if<26.1{
        /*CameraRenderState cameraRenderState = mc.gameRenderer.getLevelRenderState().cameraRenderState;
        *///?} else if <26.2 {
        /*CameraRenderState cameraRenderState = mc.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
        *///?} else {
        CameraRenderState cameraRenderState = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        //?}
        dispatcher.submit(entityRenderState,cameraRenderState,0,0,0,poseStack,submitNodeCollector);
        //? if >=26.2 {
        Helpers.renderFeatures(mc, submitNodeCollector);
        //?}
        //?}
        poseStack.popPose();
        //? <1.21.6 {
        /*RenderSystem.setShaderColor(1, 1, 1, 1);
         *///?}
    }
}
