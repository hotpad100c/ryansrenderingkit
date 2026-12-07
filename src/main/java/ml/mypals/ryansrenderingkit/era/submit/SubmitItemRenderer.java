package ml.mypals.ryansrenderingkit.era.submit;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.item.ItemEntity;

import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import java.awt.*;
import java.util.function.Consumer;

import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;

public final class SubmitItemRenderer implements ItemShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(ItemShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        poseStack.pushPose();
            poseStack.last().mulPose(builder.getPositionMatrix());

        //poseStack.mulPoseMatrix(convertToMojangIfNeeded(builder.getPositionMatrix()));
        poseStack.translate(0, -(ItemEntity.DEFAULT_BB_HEIGHT / 16), -0);

        ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
        ItemModelResolver itemModelResolver = mc.getItemModelResolver();
        itemModelResolver.appendItemLayers(itemStackRenderState,shape.item,shape.itemDisplayContext,null,null,0);

        //? if <26.2 {
        /*itemStackRenderState.submit(poseStack, mc.gameRenderer.getSubmitNodeStorage(),shape.light,OverlayTexture.NO_OVERLAY, 0);
        *///?} else {
        SubmitNodeStorage own = SubmitFrame.collector() == null ? new SubmitNodeStorage() : null;
        SubmitNodeCollector submitNodeStorage = own != null ? own : SubmitFrame.collector();
        itemStackRenderState.submit(poseStack, submitNodeStorage,shape.light,OverlayTexture.NO_OVERLAY, 0);
        if (own != null) {
            Helpers.renderFeatures(mc, own);
        }
        //?}

        poseStack.popPose();
    }
}
