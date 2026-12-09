package ml.mypals.ryansrenderingkit.shape.box;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.BoxLikeShape;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

public class BoxShape extends Shape implements BoxLikeShape {

    public enum BoxConstructionType {CENTER_AND_DIMENSIONS, CORNERS}

    public BoxShape(RenderHint hint,
                    Consumer<BoxTransformer> transform,
                    Vec3 vec1,
                    Vec3 vec2,
                    Color color,
                    boolean seeThrough,
                    BoxConstructionType constructionType) {
        super(hint, color, seeThrough);

        setTransformFunction((t) -> {
            transform.accept((BoxTransformer) getTransformer());
        });

        if (constructionType == BoxConstructionType.CENTER_AND_DIMENSIONS) {
            setTransformer(new BoxTransformer(this, new Vec3(Math.abs(vec2.x), Math.abs(vec2.y), Math.abs(vec2.z)), vec1));
        } else {
            Vec3 min = Helpers.min(vec1, vec2);
            Vec3 max = Helpers.max(vec1, vec2);
            Vec3 dims = max.subtract(min);
            Vec3 center = min.add(dims.scale(0.5));
            setTransformer(new BoxTransformer(this, dims, center));
        }


        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public BoxShape(RenderingType type,
                    Consumer<BoxTransformer> transform,
                    Vec3 vec1,
                    Vec3 vec2,
                    Color color,
                    boolean seeThrough,
                    BoxConstructionType constructionType) {
        this(type.hint(), transform, vec1, vec2, color, seeThrough, constructionType);
        this.type = type;
    }


    @Override
    protected void generateRawGeometry(boolean lerp) {

    }

    @Override
    public Vec3 getMin() {
        BoxTransformer bt = (BoxTransformer) getTransformer();
        Vec3 half = bt.getDimension(false).scale(0.5);
        return bt.getWorldPivot().subtract(half);
    }

    @Override
    public Vec3 getMax() {
        BoxTransformer bt = (BoxTransformer) getTransformer();
        Vec3 half = bt.getDimension(false).scale(0.5);
        return bt.getWorldPivot().add(half);
    }

    @Override
    public void setMin(Vec3 min) {
        Vec3 max = getMax();
        Vec3 center = min.add(max).scale(0.5);
        Vec3 dims = max.subtract(min);
        BoxTransformer bt = (BoxTransformer) getTransformer();
        bt.setShapeWorldPivot(center);
        bt.setDimension(dims);
        refresh();
    }

    @Override
    public void setMax(Vec3 max) {
        Vec3 min = getMin();
        Vec3 center = min.add(max).scale(0.5);
        Vec3 dims = max.subtract(min);
        BoxTransformer bt = (BoxTransformer) getTransformer();
        bt.setShapeWorldPivot(center);
        bt.setDimension(dims);
        refresh();
    }


    public void setDimension(Vec3 dimensions) {
        ((BoxTransformer) getTransformer()).setDimension(
                new Vec3(Math.abs(dimensions.x), Math.abs(dimensions.y), Math.abs(dimensions.z))
        );
        refresh();
    }

    public void setCorners(Vec3 corner1, Vec3 corner2) {
        Vec3 min = Helpers.min(corner1, corner2);
        Vec3 max = Helpers.max(corner1, corner2);
        Vec3 center = min.add(max).scale(0.5);
        Vec3 dims = max.subtract(min);
        BoxTransformer bt = (BoxTransformer) getTransformer();
        bt.setShapeWorldPivot(center);
        bt.setDimension(dims);
        refresh();
    }

    public void forceSetMax(Vec3 max) {
        setMax(max);
        getTransformer().world.position.syncLastToTarget();
        ((BoxTransformer) getTransformer()).boxModelInfo.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetMin(Vec3 min) {
        setMin(min);
        getTransformer().world.position.syncLastToTarget();
        ((BoxTransformer) getTransformer()).boxModelInfo.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetDimensions(Vec3 dim) {
        setDimension(dim);
        ((BoxTransformer) getTransformer()).boxModelInfo.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetCorners(Vec3 c1, Vec3 c2) {
        setCorners(c1, c2);
        getTransformer().world.position.syncLastToTarget();
        ((BoxTransformer) getTransformer()).boxModelInfo.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public void normalizeBounds() {

        Vec3 min = Helpers.min(getMin(), getMax());
        Vec3 max = Helpers.max(getMin(), getMax());
        setCorners(min, max);
    }


}
