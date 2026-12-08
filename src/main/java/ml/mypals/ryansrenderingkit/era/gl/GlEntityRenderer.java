package ml.mypals.ryansrenderingkit.era.gl;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.*;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;

import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;

public final class GlEntityRenderer implements EntityShapeRenderer {
    private final PoseStack poseStack = new PoseStack();

    @Override
    public void draw(EntityShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();
        RenderSystem.setShaderColor((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        poseStack.pushPose();
        poseStack.mulPoseMatrix(convertToMojangIfNeeded(builder.getPositionMatrix()));
        dispatcher.render(shape.entity, 0, 0, 0,
                shape.entity.getPose().ordinal(),
                shape.getTransformer().getTickDelta(),
                poseStack, multiBufferSource, shape.light);
        poseStack.popPose();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }
}
