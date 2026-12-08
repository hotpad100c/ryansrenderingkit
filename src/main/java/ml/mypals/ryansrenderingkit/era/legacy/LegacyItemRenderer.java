package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;

public final class LegacyItemRenderer implements ItemShapeRenderer {
    private static final float ITEM_ENTITY_HEIGHT = 0.25F;
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(ItemShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();
        RenderSystem.color4f((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        poseStack.pushPose();
        poseStack.last().pose().multiply(convertToMojangIfNeeded(builder.getPositionMatrix()));
        poseStack.translate(0, -(ITEM_ENTITY_HEIGHT / 16), 0);
        mc.getItemRenderer().renderStatic(shape.item, shape.itemDisplayContext, shape.light, OverlayTexture.NO_OVERLAY,
                poseStack, mc.renderBuffers().bufferSource());
        poseStack.popPose();
        RenderSystem.color4f(1, 1, 1, 1);
    }
}
