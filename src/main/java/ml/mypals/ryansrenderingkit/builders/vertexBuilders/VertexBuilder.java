package ml.mypals.ryansrenderingkit.builders.vertexBuilders;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.compat.Compat;
import ml.mypals.ryansrenderingkit.compat.ConsumerVertexSink;
import ml.mypals.ryansrenderingkit.compat.VertexSink;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.*;

import java.awt.*;
import java.util.function.Consumer;

public abstract class VertexBuilder {
    protected Matrix4f positionMatrix;
    protected BufferBuilder bufferBuilder;
    protected final BufferSlot bufferSlot = Compat.bufferSlot();
    protected VertexConsumer vertexConsumer;
    private final ConsumerVertexSink sink = Compat.vertexSink();
    protected float a = 1f, r = 1f, g = 1f, b = 1f;
    protected boolean seeThrough = false;

    public void setVertexConsumer(VertexConsumer consumer) {
        this.vertexConsumer = consumer;
    }

    public VertexBuilder(Matrix4f modelViewMatrix) {
        this.positionMatrix = modelViewMatrix;
    }

    public VertexBuilder(Matrix4f modelViewMatrix, boolean seeThrough) {
        this.positionMatrix = modelViewMatrix;
        this.seeThrough = seeThrough;
    }

    public Matrix4f getPositionMatrix() {
        return positionMatrix;
    }

    public void setPositionMatrix(Matrix4f modelViewMatrix) {
        this.positionMatrix = modelViewMatrix;
    }

    protected void begin(RenderMethod renderMethod) {
        if (bufferBuilder != null) {
            return;
        }
        this.bufferBuilder = bufferSlot.begin(renderMethod);
    }

    protected VertexSink sink() {
        //? if >=1.15 {
        return sink.target(vertexConsumer != null ? vertexConsumer : bufferBuilder);
        //?} else {
        /*return sink.target(vertexConsumer != null ? vertexConsumer : VertexConsumer.of(bufferBuilder));
        *///?}
    }

    public BufferBuilder getBufferBuilder() {
        return this.bufferBuilder;
    }

    public void beginBuffer(RenderMethod renderMethod) {
        begin(renderMethod);
    }

    public void clearBufferBuilder() {
        this.bufferBuilder = null;
    }

    public void releaseBufferSlot() {
        bufferSlot.close();
    }

    public boolean isSeeThrough() {
        return seeThrough;
    }

    public void putColor(int argb) {
        this.a = ((argb >> 24) & 0xFF) / 255f;
        this.r = ((argb >> 16) & 0xFF) / 255f;
        this.g = ((argb >> 8) & 0xFF) / 255f;
        this.b = (argb & 0xFF) / 255f;
    }

    public void putColor(Color color) {
        int argb = color.getRGB();
        this.putColor(argb);
    }

    public float[] toARGB(Color color) {
        int argb = color.getRGB();
        float[] colors = new float[4];
        colors[0] = ((argb >> 24) & 0xFF) / 255f;
        colors[1] = ((argb >> 16) & 0xFF) / 255f;
        colors[2] = ((argb >> 8) & 0xFF) / 255f;
        colors[3] = (argb & 0xFF) / 255f;
        return colors;
    }

    private void emit(float x, float y, float z, float r, float g, float b, float a) {
        sink().vertex(positionMatrix, x, y, z).color(r, g, b, a).endVertex();
    }

    private void emit(float x, float y, float z, float r, float g, float b, float a,
                      float nx, float ny, float nz, float width) {
        beforeLineVertex(width);
        sink().vertex(positionMatrix, x, y, z)
                .color(r, g, b, a)
                .normal(nx, ny, nz)
                .lineWidth(width)
                .endVertex();
    }

    protected void beforeLineVertex(float width) {
    }

    private static float alpha(int argb) { return ((argb >> 24) & 0xFF) / 255f; }
    private static float red(int argb)   { return ((argb >> 16) & 0xFF) / 255f; }
    private static float green(int argb) { return ((argb >> 8) & 0xFF) / 255f; }
    private static float blue(int argb)  { return (argb & 0xFF) / 255f; }

    public void putVertex(Vector3f v, float r, float g, float b, float a) {
        emit(v.x, v.y, v.z, r, g, b, a);
    }

    public void putVertex(Vector3f v, float r, float g, float b, float a, Vector3f normal,float width) {
        emit(v.x, v.y, v.z, r, g, b, a, normal.x, normal.y, normal.z, width);
    }

    public void putVertex(Vector3f v, Color color) {
        int c = color.getRGB();
        emit(v.x, v.y, v.z, red(c), green(c), blue(c), alpha(c));
    }

    public void putVertex(Vector3f v, Color color, Vector3f normal,float width) {
        int c = color.getRGB();
        emit(v.x, v.y, v.z, red(c), green(c), blue(c), alpha(c), normal.x, normal.y, normal.z, width);
    }

    public void putVertex(Vec3 v, Color color) {
        int c = color.getRGB();
        emit((float) v.x, (float) v.y, (float) v.z, red(c), green(c), blue(c), alpha(c));
    }

    public void putVertex(Vec3 v, Color color, Vec3 normal,float width) {
        int c = color.getRGB();
        emit((float) v.x, (float) v.y, (float) v.z, red(c), green(c), blue(c), alpha(c),
                (float) normal.x, (float) normal.y, (float) normal.z, width);
    }

    public void putVertex(Vec3 v) {
        emit((float) v.x, (float) v.y, (float) v.z, r, g, b, a);
    }

    public void putVertex(Vec3 v, Vec3 normal,float width) {
        emit((float) v.x, (float) v.y, (float) v.z, r, g, b, a,
                (float) normal.x, (float) normal.y, (float) normal.z, width);
    }

    public void putVertex(Vector3f v) {
        emit(v.x, v.y, v.z, r, g, b, a);
    }

    public void putVertex(Vector3f v, Vector3f normal,float width) {
        emit(v.x, v.y, v.z, r, g, b, a, normal.x, normal.y, normal.z, width);
    }

    public void putVertex(float x, float y, float z) {
        emit(x, y, z, r, g, b, a);
    }

    public void putVertex(float x, float y, float z, float nx, float ny, float nz,float width) {
        emit(x, y, z, r, g, b, a, nx, ny, nz, width);
    }

    /** One line segment in the current color, its normal along the segment; nothing for a zero-length one. */
    public void putLineSegment(Vec3 start, Vec3 end, float width) {
        putLineSegment(start, end, width, r, g, b, a, r, g, b, a);
    }

    public void putLineSegment(Vec3 start, Vec3 end, float width, Color startColor, Color endColor) {
        int s = startColor.getRGB();
        int e = endColor.getRGB();
        putLineSegment(start, end, width, red(s), green(s), blue(s), alpha(s), red(e), green(e), blue(e), alpha(e));
    }

    private void putLineSegment(Vec3 start, Vec3 end, float width,
                                float r0, float g0, float b0, float a0, float r1, float g1, float b1, float a1) {
        double dx = end.x - start.x;
        double dy = end.y - start.y;
        double dz = end.z - start.z;
        double lengthSq = dx * dx + dy * dy + dz * dz;
        if (lengthSq < 1.0e-12) {
            return;
        }
        double inv = 1.0 / java.lang.Math.sqrt(lengthSq);
        float nx = (float) (dx * inv), ny = (float) (dy * inv), nz = (float) (dz * inv);
        emit((float) start.x, (float) start.y, (float) start.z, r0, g0, b0, a0, nx, ny, nz, width);
        emit((float) end.x, (float) end.y, (float) end.z, r1, g1, b1, a1, nx, ny, nz, width);
    }

    public void draw(Shape shape, Consumer<VertexBuilder> builder, RenderMethod renderMethod) {
    }

    public void setUpRendererSystem(@Nullable Shape shape) {
        Compat.setUpRenderSystem((shape != null && shape.isSeeThrough()) || seeThrough);
    }

    public void restoreRendererSystem() {
        Compat.restoreRenderSystem();
    }
}
