package ml.mypals.ryansrenderingkit.render;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import ml.mypals.ryansrenderingkit.era.Era;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;
import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;

public class MainRender {

    public static void render(PoseStack matrixStack, Camera camera, float tickDelta) {
        RENDER_PROFILER.reset();

        RENDER_PROFILER.push("ryansRenderingKit");

        if (Minecraft.getInstance().player == null || !camera.isInitialized()) {
            RENDER_PROFILER.pop();
            return;
        }

        matrixStack.pushPose();
        RENDER_PROFILER.push("renderShapes");
        try {

            Era.BACKEND.beginShapeRendering();

            FrameRenderer.render(matrixStack, tickDelta);
            Era.BACKEND.endFrame();
        } catch (Exception e) {
            LOGGER.error("Error rendering shapes", e);
        } finally {
            Era.BACKEND.endShapeRendering();

            RENDER_PROFILER.pop();
            matrixStack.popPose();
        }
        RENDER_PROFILER.pop();
    }

}
