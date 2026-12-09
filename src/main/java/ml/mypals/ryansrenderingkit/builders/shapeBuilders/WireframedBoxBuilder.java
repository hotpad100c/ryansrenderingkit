package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.BoxLikeShape;
import ml.mypals.ryansrenderingkit.shape.box.BoxShape;
import ml.mypals.ryansrenderingkit.shape.box.WireframedBoxShape;
import net.minecraft.world.phys.Vec3;

import java.awt.*;

public class WireframedBoxBuilder extends BaseBuilder<WireframedBoxBuilder, BoxLikeShape.BoxTransformer>
        implements BoxBuilder<WireframedBoxBuilder> {

    private Vec3 min = Vec3.ZERO;
    private Vec3 max = new Vec3(1, 1, 1);
    private Color edgeColor = Color.WHITE;
    private float edgeWidth = 1.0f;
    private boolean lineSeeThrough = false;
    private BoxShape.BoxConstructionType constructionType = BoxShape.BoxConstructionType.CORNERS;

    @Override
    public WireframedBoxBuilder min(Vec3 min) {
        this.min = min;
        return this;
    }

    @Override
    public WireframedBoxBuilder max(Vec3 max) {
        this.max = max;
        return this;
    }

    @Override
    public WireframedBoxBuilder aabb(Vec3 min, Vec3 max) {
        this.min = min;
        this.max = max;
        return this;
    }

    @Override
    public WireframedBoxBuilder size(Vec3 size) {
        this.max = this.min.add(size);
        return this;
    }

    @Override
    public WireframedBoxBuilder construction(BoxShape.BoxConstructionType type) {
        this.constructionType = type;
        return this;
    }

    public WireframedBoxBuilder edgeColor(Color edgeColor) {
        this.edgeColor = edgeColor;
        return this;
    }

    public WireframedBoxBuilder edgeWidth(float edgeWidth) {
        this.edgeWidth = edgeWidth;
        return this;
    }

    public WireframedBoxBuilder lineSeeThrough(boolean lineSeeThrough) {
        this.lineSeeThrough = lineSeeThrough;
        return this;
    }

    @Override
    public WireframedBoxShape build(RenderHint hint) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return withTicker(new WireframedBoxShape(
                hint, t, min, max,
                color,
                edgeColor,
                edgeWidth,
                seeThrough,
                lineSeeThrough,
                constructionType
        ));
    }

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Override
    @Deprecated
    public WireframedBoxShape build(Shape.RenderingType type) {
        WireframedBoxShape shape = build(type.hint());
        shape.type = type;
        return shape;
    }
}