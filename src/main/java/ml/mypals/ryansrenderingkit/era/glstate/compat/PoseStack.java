package ml.mypals.ryansrenderingkit.era.glstate.compat;

import com.mojang.math.Quaternion;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayDeque;
import java.util.Deque;

// 1.14 has no PoseStack; Stonecutter swaps this in for com.mojang.blaze3d.vertex.PoseStack on 1.14.
public final class PoseStack {
    private final Deque<Pose> poses = new ArrayDeque<>();

    public PoseStack() {
        poses.add(new Pose(new Matrix4f(), new Matrix3f()));
    }

    public void pushPose() {
        Pose last = poses.getLast();
        poses.addLast(new Pose(new Matrix4f(last.pose), new Matrix3f(last.normal)));
    }

    public void popPose() {
        poses.removeLast();
    }

    public Pose last() {
        return poses.getLast();
    }

    public void translate(double x, double y, double z) {
        poses.getLast().pose.translate((float) x, (float) y, (float) z);
    }

    public void scale(float x, float y, float z) {
        Pose pose = poses.getLast();
        pose.pose.scale(x, y, z);
        if (x == y && y == z) {
            if (x < 0) {
                pose.normal.scale(-1);
            }
        } else {
            float inverse = 1.0F / Math.abs(x * y * z);
            pose.normal.scale(inverse * x, inverse * y, inverse * z);
        }
    }

    public void mulPose(Quaternion rotation) {
        mulPose(new Quaternionf(rotation.i(), rotation.j(), rotation.k(), rotation.r()));
    }

    public void mulPose(Quaternionf rotation) {
        Pose pose = poses.getLast();
        pose.pose.rotate(rotation);
        pose.normal.rotate(rotation);
    }

    public void mulPoseMatrix(Matrix4f matrix) {
        Pose pose = poses.getLast();
        pose.pose.mul(matrix);
        pose.normal.mul(new Matrix3f(matrix).invert().transpose());
    }

    public static final class Pose {
        private final Matrix4f pose;
        private final Matrix3f normal;

        Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        public Matrix4f pose() {
            return pose;
        }

        public Matrix3f normal() {
            return normal;
        }
    }
}
