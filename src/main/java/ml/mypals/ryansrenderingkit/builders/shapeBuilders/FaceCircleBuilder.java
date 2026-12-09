package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.round.FaceCircleShape;

public class FaceCircleBuilder extends BaseBuilder<FaceCircleBuilder, FaceCircleShape.FaceCircleTransformer> {
    private CircleLikeShape.CircleAxis circleAxis = CircleLikeShape.CircleAxis.Y;
    private int segments = 32;
    private float radius = 1.0f;

    public FaceCircleBuilder axis(CircleLikeShape.CircleAxis circleAxis) {
        this.circleAxis = circleAxis;
        return this;
    }

    public FaceCircleBuilder segments(int segments) {
        this.segments = segments;
        return this;
    }

    public FaceCircleBuilder radius(float radius) {
        this.radius = radius;
        return this;
    }

    @Override
    public FaceCircleShape build(RenderHint hint) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return withTicker(new FaceCircleShape(hint, t, circleAxis, center, segments, radius, color, seeThrough));
    }

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Override
    @Deprecated
    public FaceCircleShape build(Shape.RenderingType type) {
        FaceCircleShape shape = build(type.hint());
        shape.type = type;
        return shape;
    }
}