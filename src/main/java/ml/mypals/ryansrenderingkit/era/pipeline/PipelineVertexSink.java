package ml.mypals.ryansrenderingkit.era.pipeline;

import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.compat.VertexSink;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;

public final class PipelineVertexSink implements ConsumerVertexSink {
    private final Vector3f scratch = new Vector3f();
    private VertexConsumer current;

    @Override
    public ConsumerVertexSink target(VertexConsumer target) {
        this.current = target;
        return this;
    }

    @Override
    public VertexSink vertex(Matrix4f pose, float x, float y, float z) {
        pose.transformPosition(x, y, z, scratch);
        current = current.addVertex(scratch.x, scratch.y, scratch.z);
        return this;
    }

    @Override
    public VertexSink color(float r, float g, float b, float a) {
        current = current.setColor(r, g, b, a);
        return this;
    }

    @Override
    public VertexSink normal(float x, float y, float z) {
        current = current.setNormal(x, y, z);
        return this;
    }

    @Override
    public VertexSink lineWidth(float width) {
        //? if >= 1.21.11 {
        current = current.setLineWidth(width);
        //?}
        return this;
    }

    @Override
    public void endVertex() {
        current = null;
    }
}
