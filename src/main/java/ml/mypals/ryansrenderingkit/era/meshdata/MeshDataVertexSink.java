package ml.mypals.ryansrenderingkit.era.meshdata;

import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.compat.VertexSink;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;


public final class MeshDataVertexSink implements ConsumerVertexSink {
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
        //? if > 1.20.6 {
        current = current.addVertex(scratch.x, scratch.y, scratch.z);
        //?} else {
        /*current = current.vertex(scratch.x, scratch.y, scratch.z);
        *///?}
        return this;
    }

    @Override
    public VertexSink color(float r, float g, float b, float a) {
        //? if > 1.20.6 {
        current = current.setColor(r, g, b, a);
        //?} else {
        /*current = current.color(r, g, b, a);
        *///?}
        return this;
    }

    @Override
    public VertexSink normal(float x, float y, float z) {
        //? if > 1.20.6 {
        current = current.setNormal(x, y, z);
        //?} else {
        /*current = current.normal(x, y, z);
        *///?}
        return this;
    }

    @Override
    public VertexSink lineWidth(float width) {
        return this;
    }

    @Override
    public void endVertex() {
        //? if <= 1.20.6 {
        /*current.endVertex();
        *///?}
        current = null;
    }
}
