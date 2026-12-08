package ml.mypals.ryansrenderingkit.era.pipeline;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.entity.ItemRenderer;
//? < 1.21.6 {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeStorage;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.item.ItemEntity;

import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.9 {
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?}
import java.awt.*;
import java.util.function.Consumer;

import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;

public final class PipelineItemRenderer implements ItemShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(ItemShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        //? < 1.21.6 {
        /*RenderSystem.setShaderColor((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        *///?}
        poseStack.pushPose();
            poseStack.last().mulPose(builder.getPositionMatrix());

        //poseStack.mulPoseMatrix(convertToMojangIfNeeded(builder.getPositionMatrix()));
        poseStack.translate(0, -(ItemEntity.DEFAULT_BB_HEIGHT / 16), -0);

        //? if <1.21.9 {
        /*MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        itemRenderer.renderStatic(shape.item, shape.itemDisplayContext, shape.light, OverlayTexture.NO_OVERLAY, poseStack,
                multiBufferSource, /^? if >1.18.2 {^/mc.level,/^?}^/ mc.level.random.nextInt());
        *///?} else {

        ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
        ItemModelResolver itemModelResolver = mc.getItemModelResolver();
        itemModelResolver.appendItemLayers(itemStackRenderState,shape.item,shape.itemDisplayContext,null,null,0);

        //? if <26.2 {
        /*itemStackRenderState.submit(poseStack, mc.gameRenderer.getSubmitNodeStorage(),shape.light,OverlayTexture.NO_OVERLAY, 0);
        *///?} else {
        SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
        itemStackRenderState.submit(poseStack, submitNodeStorage,shape.light,OverlayTexture.NO_OVERLAY, 0);
        Helpers.renderFeatures(mc, submitNodeStorage);
        //?}
        //?}

        poseStack.popPose();
        //? <1.21.6 {
        /*RenderSystem.setShaderColor(1, 1, 1, 1);
        *///?}
    }
}
