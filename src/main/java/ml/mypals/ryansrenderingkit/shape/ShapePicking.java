package ml.mypals.ryansrenderingkit.shape;

import ml.mypals.ryansrenderingkit.collision.RayModelIntersection;
import ml.mypals.ryansrenderingkit.era.Era;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;

/** Ray picking against a shape's world-space model. */
public final class ShapePicking {
    private ShapePicking() {
    }

    /** Casts a ray from the camera along its view direction against the shape as drawn; never null. */
    public static RayModelIntersection.HitResult isPlayerLookingAt(Shape shape) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || Era.BACKEND.cameraEntity(minecraft) == null) {
            return new RayModelIntersection.HitResult(false, null, -1);
        }

        Camera camera = minecraft.gameRenderer.mainCamera();
        RayModelIntersection.Ray r = new RayModelIntersection.Ray(Era.BACKEND.cameraPosition(camera), Era.BACKEND.cameraForward(camera));

        return RayModelIntersection.rayIntersectsModel(r, shape.getModel(true), shape.getIndexBuffer());
    }
}
