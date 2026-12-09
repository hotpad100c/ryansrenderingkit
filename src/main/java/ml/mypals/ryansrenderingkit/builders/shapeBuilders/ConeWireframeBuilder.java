package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.cylinder.ConeWireframeShape;

public class ConeWireframeBuilder extends CylinderWireframeBuilder {
    @Override
    public ConeWireframeShape build(RenderHint hint) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return withTicker(new ConeWireframeShape(hint, t, circleAxis, center, segments, radius, height, width, color, seeThrough));
    }

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Override
    @Deprecated
    public ConeWireframeShape build(Shape.RenderingType type) {
        ConeWireframeShape shape = build(type.hint());
        shape.type = type;
        return shape;
    }
}