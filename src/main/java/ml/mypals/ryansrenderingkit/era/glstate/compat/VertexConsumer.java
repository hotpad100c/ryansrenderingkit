package ml.mypals.ryansrenderingkit.era.glstate.compat;

import com.mojang.blaze3d.vertex.BufferBuilder;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

// 1.14's BufferBuilder takes vertices directly and implements no VertexConsumer; Stonecutter swaps this in on 1.14.
public interface VertexConsumer {
    VertexConsumer vertex(double x, double y, double z);

    VertexConsumer color(float r, float g, float b, float a);

    VertexConsumer normal(float x, float y, float z);

    void endVertex();

    default VertexConsumer vertex(Matrix4f pose, float x, float y, float z) {
        Vector3f v = pose.transformPosition(x, y, z, new Vector3f());
        return vertex(v.x, v.y, v.z);
    }

    default VertexConsumer normal(Matrix3f normal, float x, float y, float z) {
        Vector3f n = normal.transform(x, y, z, new Vector3f());
        return normal(n.x, n.y, n.z);
    }

    // 1.14's BufferBuilder writes each call into the next element, so elements the format lacks are skipped.
    static VertexConsumer of(BufferBuilder builder) {
        return new VertexConsumer() {
            @Override
            public VertexConsumer vertex(double x, double y, double z) {
                builder.vertex(x, y, z);
                return this;
            }

            @Override
            public VertexConsumer color(float r, float g, float b, float a) {
                if (builder.getVertexFormat().hasColor()) {
                    builder.color(r, g, b, a);
                }
                return this;
            }

            @Override
            public VertexConsumer normal(float x, float y, float z) {
                if (builder.getVertexFormat().hasNormal()) {
                    builder.normal(x, y, z);
                }
                return this;
            }

            @Override
            public void endVertex() {
                builder.endVertex();
            }
        };
    }
}
