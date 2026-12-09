package ml.mypals.ryansrenderingkit.shape.round;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.basics.core.LineLikeShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.shapeModelInfoTransformer.CircleModelInfo;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.shapeModelInfoTransformer.LineModelInfo;
import net.minecraft.world.phys.Vec3;
import ml.mypals.ryansrenderingkit.era.Era;
import java.awt.*;
import java.util.function.Consumer;

public class LineCircleShape extends Shape implements CircleLikeShape, LineLikeShape {

    public CircleAxis axis = CircleAxis.X;

    public LineCircleShape(RenderHint hint,
                           Consumer<LineCircleTransformer> transform,
                           CircleAxis axis,
                           Vec3 center,
                           int segments,
                           float radius,
                           float width,
                           Color color,
                           boolean seeThrough) {
        super(hint, color, seeThrough);
        this.axis = axis;

        setTransformer(new LineCircleTransformer(this, segments, radius, width, center));
        setTransformFunction(t -> transform.accept((LineCircleTransformer) getTransformer()));

        generateRawGeometry(true);
        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public LineCircleShape(RenderingType type,
                           Consumer<LineCircleTransformer> transform,
                           CircleAxis axis,
                           Vec3 center,
                           int segments,
                           float radius,
                           float width,
                           Color color,
                           boolean seeThrough) {
        this(type.hint(), transform, axis, center, segments, radius, width, color, seeThrough);
        this.type = type;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();
        int segments = getSegments(lerp);
        float radius = getRadius(lerp);
        if (segments < 3) return;

        for (int i = 0; i < segments; i++) {
            double theta = 2 * Math.PI * i / segments;
            double x = 0, y = 0, z = 0;

            switch (axis) {
                case X -> {
                    y = radius * Math.cos(theta);
                    z = radius * Math.sin(theta);
                    x = 0;
                }
                case Y -> {
                    x = radius * Math.cos(theta);
                    z = radius * Math.sin(theta);
                    y = 0;
                }
                case Z -> {
                    x = radius * Math.cos(theta);
                    y = radius * Math.sin(theta);
                    z = 0;
                }
            }
            getModelVertexes().add(new Vec3(x, y, z));
        }

        setIndexBuffer(new int[segments * 2]);
        for (int i = 0; i < segments; i++) {
            getIndexBuffer()[i * 2] = i;
            getIndexBuffer()[i * 2 + 1] = (i + 1) % segments;
        }
    }

    @Override
    public void setRadius(float radius) {
        ((LineCircleTransformer) getTransformer()).setRadius(radius);
        refresh();
    }

    public void forceSetRadius(float radius) {
        setRadius(radius);
        ((LineCircleTransformer) getTransformer()).circleModelInfo.radiusTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetSegments(float segments) {
        setSegments((int) segments);
        ((LineCircleTransformer) getTransformer()).circleModelInfo.segmentTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetLineWidth(float width) {
        setLineWidth(width);
        ((LineCircleTransformer) getTransformer()).lineModelInfo.widthTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public void setSegments(int segments) {
        ((LineCircleTransformer) getTransformer()).setSegment(segments);
        refresh();
    }

    @Override
    public float getRadius(boolean lerp) {
        return ((LineCircleTransformer) getTransformer()).getRadius(lerp);
    }

    @Override
    public int getSegments(boolean lerp) {
        return ((LineCircleTransformer) getTransformer()).getSegment(lerp);
    }

    @Override
    public void setLineWidth(float width) {
        ((LineCircleTransformer) getTransformer()).setWidth(width);
        refresh();
    }

    @Override
    public float getLineWidth(boolean lerp) {
        return ((LineCircleTransformer) getTransformer()).getWidth(lerp);
    }

    public static class LineCircleTransformer extends DefaultTransformer {
        private final CircleModelInfo circleModelInfo;
        private final LineModelInfo lineModelInfo;

        public LineCircleTransformer(Shape managedShape, int segments, float radius, float width, Vec3 center) {
            super(managedShape, center);
            circleModelInfo = new CircleModelInfo(segments, radius);
            lineModelInfo = new LineModelInfo(width);
        }

        public void setSegment(int segments) {
            circleModelInfo.setSegment(segments);
        }

        public void setRadius(float radius) {
            circleModelInfo.setRadius(radius);
        }

        public void setWidth(float radius) {
            lineModelInfo.setWidth(radius);
        }

        public float getWidth(boolean lerp) {
            return lineModelInfo.getWidth(lerp);
        }

        public int getSegment(boolean lerp) {
            return circleModelInfo.getSegment(lerp);
        }

        public float getRadius(boolean lerp) {
            return circleModelInfo.getRadius(lerp);
        }

        @Override
        public void updateTickDelta(float delta) {
            circleModelInfo.update(delta);
            lineModelInfo.update(delta);
            super.updateTickDelta(delta);
        }

        @Override
        public void syncLastToTarget() {
            circleModelInfo.syncLastToTarget();
            lineModelInfo.syncLastToTarget();
            super.syncLastToTarget();
        }

        public boolean asyncModelInfo() {
            return circleModelInfo.async() || lineModelInfo.async();
        }
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        float width = getLineWidth(true);
        Era.BACKEND.applyLineWidth(width);
        int n = getModelVertexes().size();
        if (n < 2) return;

        // Drawn as separate segments, closing back to the first point; see StripLineShape.
        builder.putColor(getBaseColor());
        for (int i = 0; i < n; i++) {
            Vec3 start = getModelVertexes().get(i);
            Vec3 end = getModelVertexes().get((i + 1) % n);
            addLineSegment(builder, start, end, width);
        }
    }
}

