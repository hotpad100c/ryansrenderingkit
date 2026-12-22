package ml.mypals.ryansrenderingkit.era.submit;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.awt.*;
import java.util.function.Consumer;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;

import net.minecraft.client.renderer.state.level.CameraRenderState;

import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;

public final class SubmitEntityRenderer implements EntityShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(EntityShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        poseStack.pushPose();
            poseStack.last().mulPose(builder.getPositionMatrix());

        EntityRenderState entityRenderState = dispatcher.extractEntity(shape.entity, shape.getTransformer().getTickDelta());
        entityRenderState.lightCoords = shape.light;
        //? if <26.2 {
        /*SubmitNodeCollector submitNodeCollector = mc.gameRenderer.getSubmitNodeStorage();
        *///?} else {
        SubmitNodeStorage own = SubmitFrame.collector() == null ? new SubmitNodeStorage() : null;
        SubmitNodeCollector submitNodeCollector = own != null ? own : SubmitFrame.collector();
        //?}
        //? if <26.2 {
        /*CameraRenderState cameraRenderState = mc.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
        *///?} else {
        CameraRenderState cameraRenderState = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        //?}
        dispatcher.submit(entityRenderState,cameraRenderState,0,0,0,poseStack,submitNodeCollector);
        //? if >=26.2 {
        if (own != null) {
            Helpers.renderFeatures(mc, own);
        }
        //?}
        poseStack.popPose();
    }
}
