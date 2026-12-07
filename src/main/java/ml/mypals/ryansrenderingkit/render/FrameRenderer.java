package ml.mypals.ryansrenderingkit.render;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.test.Debug;
import net.minecraft.client.Minecraft;
import ml.mypals.ryansrenderingkit.shapeManagers.EmptyShapeManager;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManager;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;

/**
 * One frame: each layer's shapes are drawn in turn (dynamic batch, dynamic single, then cached),
 * then the shapes that draw themselves, farthest first; transient shapes are then removed, drawn or not. Each shape skips itself when disabled and
 * builds its camera-relative matrix in {@link ml.mypals.ryansrenderingkit.shape.Shape#draw}.
 */
public final class FrameRenderer {
    private FrameRenderer() {
    }

    private static boolean debugInfoShown;

    /** Whether shapes draw their debug pivots and vertices this frame; worked out once per frame. */
    public static boolean debugInfoShown() {
        return debugInfoShown;
    }

    public static void render(PoseStack poseStack, float tickDelta) {
        debugInfoShown = Debug.ENABLE_DEBUG && Era.BACKEND.shapeDebugDrawer().hitboxesShown(Minecraft.getInstance());
        for (ShapeManager layer : ShapeManagers.managers) {
            RENDER_PROFILER.push("renderNormalShape");
            layer.draw(poseStack, tickDelta);
            RENDER_PROFILER.pop();
        }
        for (EmptyShapeManager layer : ShapeManagers.emptyManagers) {
            RENDER_PROFILER.push("renderSpecialShape");
            layer.draw(poseStack, tickDelta);
            RENDER_PROFILER.pop();
        }
        for (ShapeManager layer : ShapeManagers.managers) {
            layer.clearTempAfterRender();
        }
        for (EmptyShapeManager layer : ShapeManagers.emptyManagers) {
            layer.clearTempAfterRender();
        }
    }
}
