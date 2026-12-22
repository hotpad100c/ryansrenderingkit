package ml.mypals.ryansrenderingkit.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;


//? if >1.21.1  && < 1.21.11{
/*import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShapeRenderer;
*///?} else if <=1.21.1{
/*import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
*///?}

//? if >=1.21.11 {
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
//?}
//? if >=26.2 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
//? if >=26.4 {
/*import net.minecraft.client.renderer.RenderPassLayouts;
*///?}
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import java.util.Optional;
import java.util.OptionalDouble;
//?}
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.MOD_ID;

public class Helpers {
    private static final AtomicLong ID_COUNTER = new AtomicLong();

    public static Identifier generateUniqueId(String prefix) {
        long timestamp = System.currentTimeMillis();
        return Compat.id(MOD_ID, prefix.toLowerCase() + "_" + timestamp + "_" + ID_COUNTER.incrementAndGet());
    }

    public static Vec3 max(Vec3 a, Vec3 b) {
        return new Vec3(
                Math.max(a.x, b.x),
                Math.max(a.y, b.y),
                Math.max(a.z, b.z)
        );
    }

    public static Vec3 min(Vec3 a, Vec3 b) {
        return new Vec3(
                Math.min(a.x, b.x),
                Math.min(a.y, b.y),
                Math.min(a.z, b.z)
        );
    }

    public static Vec3 calculateCentroid(List<Vec3> vertices) {
        double sumX = 0, sumY = 0, sumZ = 0;
        for (Vec3 v : vertices) {
            sumX += v.x;
            sumY += v.y;
            sumZ += v.z;
        }
        double n = vertices.size();
        return new Vec3(sumX / n, sumY / n, sumZ / n);
    }


    public static int multiplyRGB(int color, float shade) {
        int alpha = color >>> 24 & 255;
        int red = (int) ((float) (color >>> 16 & 255) * shade);
        int green = (int) ((float) (color >>> 8 & 255) * shade);
        int blue = (int) ((float) (color & 255) * shade);
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    public static void renderLineBox(/*? if <1.21.11 {*//*PoseStack poseStack, VertexConsumer consumer,*//*?}*/
                                     Vec3 center, float size,
                                     float red, float green, float blue, float alpha) {

        double half = size / 2.0;

        //? if >=1.21.11 {
        Gizmos.cuboid(new AABB( center.x - half, center.y - half, center.z - half,
                        center.x + half, center.y + half, center.z + half
                        ), GizmoStyle.stroke(new Color(red,green,blue,alpha).getRGB()));
        //?} else if >=1.15 {
            /*//? if >1.21.1 {
            ShapeRenderer
            //?} else {
            /^LevelRenderer
            ^///?}
                    .renderLineBox(
                    poseStack/^? if >=1.21.9 {^/.last()/^?}^/, consumer,
                    center.x - half, center.y - half, center.z - half,
                    center.x + half, center.y + half, center.z + half,
                    red, green, blue,
                    alpha, red, green,
                    blue
            );
        *///?} else {
        /*ml.mypals.ryansrenderingkit.era.glstate.GlStateShapes.lineBox(poseStack, consumer,
                center.x - half, center.y - half, center.z - half,
                center.x + half, center.y + half, center.z + half, red, green, blue, alpha);
        *///?}
    }

    public static void renderBillboardFrame(
            PoseStack poseStack,
            VertexConsumer vc,
            Vec3 vec3,
            float size,
            float r, float g, float b, float a
    ) {
        poseStack.pushPose();
        poseStack.translate(
            //? if >1.21.1 {
            vec3
            //?} else
            //vec3.x,vec3.y,vec3.z
        );

        // camera.rotation() follows each version's own camera convention, which changed in 1.21.
        //? if >=1.15 {
        Compat.rotate(poseStack, Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        //?} else {
        /*poseStack.mulPose(ml.mypals.ryansrenderingkit.era.glstate.GlStateShapes.cameraRotation());
        *///?}

        PoseStack.Pose pose = poseStack.last();

        float s = size / 2f;

        Vec3 v1 = new Vec3(-s, -s, 0);
        Vec3 v2 = new Vec3(s, -s, 0);
        Vec3 v3 = new Vec3(s, s, 0);
        Vec3 v4 = new Vec3(-s, s, 0);

        Vec3 n = new Vec3(0, 0, -1);

        addLine(pose, vc, v1, v2, r, g, b, a, n);
        addLine(pose, vc, v2, v3, r, g, b, a, n);
        addLine(pose, vc, v3, v4, r, g, b, a, n);
        addLine(pose, vc, v4, v1, r, g, b, a, n);
        poseStack.popPose();
    }
    private static void addLine(PoseStack.Pose pose, VertexConsumer vc, Vec3 a, Vec3 b, float r, float g, float b2, float a2, Vec3 normal) {
        //? if > 1.20.6 {
        vc.addVertex(pose, (float) a.x, (float) a.y, (float) a.z).setColor(r, g, b2, a2).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        vc.addVertex(pose, (float) b.x, (float) b.y, (float) b.z).setColor(r, g, b2, a2).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        //?} else {
        /*vc.vertex(pose.pose(), (float) a.x, (float) a.y, (float) a.z).color(r, g, b2, a2).normal(pose
                /^? if < 1.20.6 {^//^.normal()^//^?}^/, (float) normal.x, (float) normal.y, (float) normal.z).endVertex();
        vc.vertex(pose.pose(), (float) b.x, (float) b.y, (float) b.z).color(r, g, b2, a2).normal(pose
                /^? if < 1.20.6 {^//^.normal()^//^?}^/, (float) normal.x, (float) normal.y, (float) normal.z).endVertex();
        *///?}
    }
    //? if >1.18.2 || <1.15 {

    public static Matrix4f convertToMojangIfNeeded(Matrix4f matrix4f2){
    return matrix4f2;
    }

    public static org.joml.Matrix4f convertToJomlIfNeeded(org.joml.Matrix4f  matrix4f){
        return matrix4f;
    }
    //?} else {

    /*public static org.joml.Matrix4f convertToJomlIfNeeded(com.mojang.math.Matrix4f matrix4f){
            // Mojang fields are mRowCol, JOML's constructor takes columns
            return  new Matrix4f(matrix4f.m00, matrix4f.m10, matrix4f.m20, matrix4f.m30,
                    matrix4f.m01, matrix4f.m11, matrix4f.m21, matrix4f.m31,
                    matrix4f.m02, matrix4f.m12, matrix4f.m22, matrix4f.m32,
                    matrix4f.m03, matrix4f.m13, matrix4f.m23, matrix4f.m33);
    }
    public static com.mojang.math.Matrix4f convertToMojangIfNeeded(Matrix4f matrix4f2){
        com.mojang.math.Matrix4f matrix4f = new com.mojang.math.Matrix4f();

        matrix4f.m00 = matrix4f2.m00();
        matrix4f.m01 = matrix4f2.m10();
        matrix4f.m02 = matrix4f2.m20();
        matrix4f.m03 = matrix4f2.m30();
        matrix4f.m10 = matrix4f2.m01();
        matrix4f.m11 = matrix4f2.m11();
        matrix4f.m12 = matrix4f2.m21();
        matrix4f.m13 = matrix4f2.m31();
        matrix4f.m20 = matrix4f2.m02();
        matrix4f.m21 = matrix4f2.m12();
        matrix4f.m22 = matrix4f2.m22();
        matrix4f.m23 = matrix4f2.m32();
        matrix4f.m30 = matrix4f2.m03();
        matrix4f.m31 = matrix4f2.m13();
        matrix4f.m32 = matrix4f2.m23();
        matrix4f.m33 = matrix4f2.m33();

        return matrix4f;
    }
    *///?}

    //? if >=26.2 {
    // Vanilla's dispatcher is still busy with its own frame while shapes are drawn on their own.
    private static FeatureRenderDispatcher kitFeatureRenderDispatcher;
    private static net.minecraft.client.renderer.RenderBuffers kitRenderBuffers;

    private static FeatureRenderDispatcher getFeatureRenderDispatcher(Minecraft mc) {
        if (kitFeatureRenderDispatcher == null) {
            kitRenderBuffers = new net.minecraft.client.renderer.RenderBuffers(1);
            kitFeatureRenderDispatcher = new FeatureRenderDispatcher(
                    kitRenderBuffers,
                    mc.getModelManager(),
                    mc.getAtlasManager(),
                    mc.font,
                    mc.gameRenderer.gameRenderState()
            );
        }
        return kitFeatureRenderDispatcher;
    }

    public static void endFrame() {
        if (kitRenderBuffers != null) {
            kitRenderBuffers.endFrame();
        }
    }
    //?}

    //? if >=1.21.9 && <26.2 {
    /*// Only while the world's view matrix, projection and depth are still set.
    public static void flushFeatures(Minecraft mc) {
        mc.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
        mc.renderBuffers().bufferSource().endBatch();
    }
    *///?}

    //? if >=26.2 {
    public static void renderFeatures(Minecraft mc, SubmitNodeStorage submitNodeStorage) {
        FeatureRenderDispatcher featureRenderDispatcher = getFeatureRenderDispatcher(mc);
        //? if >=26.3 {
        try (FeatureRenderDispatcher.PreparedFrame preparedFrame = featureRenderDispatcher.prepareFrame(submitNodeStorage)) {
            if (!preparedFrame.isEmpty()) {
                com.mojang.blaze3d.pipeline.RenderTarget renderTarget = mc.gameRenderer.mainRenderTarget();
                assert renderTarget.getColorTextureView() != null;
                try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "RyansRenderingKit_Features",
                        /*? if >=26.4 {*//*RenderPassLayouts.COLOR_DEPTH,*//*?}*/
                        renderTarget.getColorTextureView(),
                        Optional.empty(),
                        renderTarget.hasDepth() ? renderTarget.getDepthTextureView() : null,
                        OptionalDouble.empty()
                )) {
                    RenderSystem.bindDefaultUniforms(renderPass);
                    FeatureRenderDispatcher.renderAllFeatures(renderPass, preparedFrame);
                }
            }
        }
        //?} else {
        /*featureRenderDispatcher.renderAllFeatures(submitNodeStorage);
        *///?}
    }
    //?}
}
