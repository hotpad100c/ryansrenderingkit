package ml.mypals.ryansrenderingkit.shape.cylinder;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.core.LineLikeShape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.DrawableLine;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.shapeModelInfoTransformer.LineModelInfo;
import net.minecraft.world.phys.Vec3;
import ml.mypals.ryansrenderingkit.era.Era;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CylinderWireframeShape extends CylinderShape implements DrawableLine, LineLikeShape {

    public CylinderWireframeShape(RenderHint hint, Consumer<CylinderWireframeTransformer> transform,
                                  CircleAxis circleAxis, Vec3 center, int segments,
                                  float radius, float height, float lineWidth, Color color, boolean seeThrough) {
        super(hint, seeThrough);
        setBaseColor(color);
        setTransformer(new CylinderWireframeTransformer(this, segments, radius, height, lineWidth, center));
        setTransformFunction(t -> transform.accept((CylinderWireframeTransformer) getTransformer()));

        this.setAxis(circleAxis);
        this.setWorldPosition(center);

        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public CylinderWireframeShape(RenderingType type, Consumer<CylinderWireframeTransformer> transform,
                                  CircleAxis circleAxis, Vec3 center, int segments,
                                  float radius, float height, float lineWidth, Color color, boolean seeThrough) {
        this(type.hint(), transform, circleAxis, center, segments, radius, height, lineWidth, color, seeThrough);
        this.type = type;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        generateCylinderVertices(lerp);

        List<Integer> indices = new ArrayList<>();
        int segments = getSegments(lerp);

        int bottomStart = 0;
        int topStart = segments;

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            indices.add(bottomStart + i);
            indices.add(bottomStart + next);
        }

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            indices.add(topStart + i);
            indices.add(topStart + next);
        }

        for (int i = 0; i < segments; i++) {
            indices.add(bottomStart + i);
            indices.add(topStart + i);
        }

        setIndexBuffer(indices.stream().mapToInt(Integer::intValue).toArray());
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        Era.BACKEND.applyLineWidth(getLineWidth(true));

        builder.putColor(this.color);

        for (int i = 0; i < getIndexBuffer().length; i += 2) {
            Vec3 a = getModelVertexes().get(getIndexBuffer()[i]);
            Vec3 b = getModelVertexes().get(getIndexBuffer()[i + 1]);
            addLineSegment(builder, a, b, getLineWidth(true));
        }
    }

    public void forceSetLineWidth(float width) {
        setLineWidth(width);
        ((CylinderWireframeTransformer) getTransformer()).lineModelInfo.widthTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public void setLineWidth(float width) {
        ((CylinderWireframeTransformer) getTransformer()).setWidth(width);
        refresh();
    }

    @Override
    public float getLineWidth(boolean lerp) {
        return ((CylinderWireframeTransformer) getTransformer()).getWidth(lerp);
    }

    public static class CylinderWireframeTransformer extends CylinderTransformer {
        public LineModelInfo lineModelInfo;

        public CylinderWireframeTransformer(Shape managedShape, int seg, float rad, float height, float lineWidth, Vec3 vec3) {
            super(managedShape, seg, rad, height, vec3);
            lineModelInfo = new LineModelInfo(lineWidth);
        }

        public void setWidth(float width) {
            lineModelInfo.setWidth(width);
        }

        public float getWidth(boolean lerp) {
            return lineModelInfo.getWidth(lerp);
        }

        @Override
        public void syncLastToTarget() {
            lineModelInfo.syncLastToTarget();
            super.syncLastToTarget();
        }

        @Override
        public boolean asyncModelInfo() {
            return super.asyncModelInfo() || lineModelInfo.async();
        }
    }
}

