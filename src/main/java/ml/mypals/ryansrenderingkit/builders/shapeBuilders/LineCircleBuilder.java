package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.round.LineCircleShape;

public class LineCircleBuilder extends BaseBuilder<LineCircleBuilder, LineCircleShape.LineCircleTransformer> {
    private CircleLikeShape.CircleAxis circleAxis = CircleLikeShape.CircleAxis.Y;
    private int segments = 32;
    private float radius = 1.0f;
    private float lineWidth = 1.0f;

    public LineCircleBuilder axis(CircleLikeShape.CircleAxis circleAxis) {
        this.circleAxis = circleAxis;
        return this;
    }

    public LineCircleBuilder segments(int segments) {
        this.segments = segments;
        return this;
    }

    public LineCircleBuilder radius(float radius) {
        this.radius = radius;
        return this;
    }

    public LineCircleBuilder lineWidth(float lineWidth) {
        this.lineWidth = lineWidth;
        return this;
    }

    @Override
    public LineCircleShape build(RenderHint hint) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return withTicker(new LineCircleShape(hint, t, circleAxis, center, segments, radius, lineWidth, color, seeThrough));
    }

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Override
    @Deprecated
    public LineCircleShape build(Shape.RenderingType type) {
        LineCircleShape shape = build(type.hint());
        shape.type = type;
        return shape;
    }
}
