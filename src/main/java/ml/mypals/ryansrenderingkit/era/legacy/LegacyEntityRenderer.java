package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;

public final class LegacyEntityRenderer implements EntityShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(EntityShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();
        RenderSystem.color4f((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        poseStack.pushPose();
        poseStack.last().pose().multiply(convertToMojangIfNeeded(builder.getPositionMatrix()));
        dispatcher.render(shape.entity, 0, 0, 0,
                shape.entity.getPose().ordinal(),
                shape.getTransformer().getTickDelta(),
                poseStack, multiBufferSource, shape.light);
        poseStack.popPose();
        RenderSystem.color4f(1, 1, 1, 1);
    }
}
