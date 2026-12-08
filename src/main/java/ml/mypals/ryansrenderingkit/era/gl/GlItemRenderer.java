package ml.mypals.ryansrenderingkit.era.gl;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.entity.ItemRenderer;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.item.ItemEntity;
//? if > 1.18.2 {
import net.minecraft.world.item.ItemDisplayContext;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransforms;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;
import java.awt.*;
import java.util.function.Consumer;

import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;

public final class GlItemRenderer implements ItemShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(ItemShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        RenderSystem.setShaderColor((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        poseStack.pushPose();
        poseStack.mulPoseMatrix(convertToMojangIfNeeded(builder.getPositionMatrix()));
        poseStack.translate(0, -(ItemEntity.DEFAULT_BB_HEIGHT / 16), -0);

        MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        itemRenderer.renderStatic(shape.item, shape.itemDisplayContext, shape.light, OverlayTexture.NO_OVERLAY, poseStack,
                multiBufferSource, /*? if >1.18.2 {*/mc.level,/*?}*/ mc.level.random.nextInt());

        poseStack.popPose();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }
}
