package ml.mypals.ryansrenderingkit.compat;

import org.joml.Matrix4f;

public interface VertexSink {
    VertexSink vertex(Matrix4f pose, float x, float y, float z);

    VertexSink color(float r, float g, float b, float a);

    VertexSink normal(float x, float y, float z);

    VertexSink lineWidth(float width);

    void endVertex();
}
