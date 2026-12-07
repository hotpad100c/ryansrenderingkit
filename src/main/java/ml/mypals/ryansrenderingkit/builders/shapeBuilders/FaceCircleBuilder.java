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
        return build(hint.toRenderingType());
    }

    public FaceCircleShape build(Shape.RenderingType type) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return new FaceCircleShape(type, t, circleAxis, center, segments, radius, color, seeThrough);
    }
}