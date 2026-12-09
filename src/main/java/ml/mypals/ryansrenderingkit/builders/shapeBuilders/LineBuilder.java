package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.core.TwoPointsLineShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import net.minecraft.world.phys.Vec3;

public class LineBuilder extends BaseBuilder<LineBuilder, TwoPointsLineShape.TwoPointsLineTransformer> {
    private Vec3 start = Vec3.ZERO;
    private Vec3 end = Vec3.ZERO;
    private float lineWidth = 1.0f;

    public LineBuilder start(Vec3 start) {
        this.start = start;
        return this;
    }

    public LineBuilder end(Vec3 end) {
        this.end = end;
        return this;
    }

    public LineBuilder lineWidth(float lineWidth) {
        this.lineWidth = lineWidth;
        return this;
    }

    @Override
    public LineShape build(RenderHint hint) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return withTicker(new LineShape(hint, t, start, end, color, lineWidth, seeThrough));
    }

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Override
    @Deprecated
    public LineShape build(Shape.RenderingType type) {
        LineShape shape = build(type.hint());
        shape.type = type;
        return shape;
    }
}