package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

// What 1.15+ get from Camera.rotation() and LevelRenderer.renderLineBox, which 1.14 lacks.
public final class GlStateShapes {
    private GlStateShapes() {
    }

    public static Quaternionf cameraRotation() {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        return new Quaternionf()
                .rotateY((float) Math.toRadians(-camera.getYRot()))
                .rotateX((float) Math.toRadians(camera.getXRot()));
    }

    public static void lineBox(PoseStack poseStack, VertexConsumer consumer,
                               double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
                               float r, float g, float b, float a) {
        Matrix4f pose = poseStack.last().pose();
        float x0 = (float) minX, y0 = (float) minY, z0 = (float) minZ;
        float x1 = (float) maxX, y1 = (float) maxY, z1 = (float) maxZ;
        float[][] edges = {
                {x0, y0, z0, x1, y0, z0}, {x0, y0, z0, x0, y1, z0}, {x0, y0, z0, x0, y0, z1},
                {x1, y0, z0, x1, y1, z0}, {x1, y0, z0, x1, y0, z1}, {x0, y1, z0, x1, y1, z0},
                {x0, y1, z0, x0, y1, z1}, {x0, y0, z1, x1, y0, z1}, {x0, y0, z1, x0, y1, z1},
                {x1, y1, z0, x1, y1, z1}, {x1, y0, z1, x1, y1, z1}, {x0, y1, z1, x1, y1, z1}};
        for (float[] e : edges) {
            consumer.vertex(pose, e[0], e[1], e[2]).color(r, g, b, a).normal(1, 0, 0).endVertex();
            consumer.vertex(pose, e[3], e[4], e[5]).color(r, g, b, a).normal(1, 0, 0).endVertex();
        }
    }
}
