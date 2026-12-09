package ml.mypals.ryansrenderingkit.shape.line;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.collision.RayModelIntersection;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.core.TwoPointsLineShape;
import net.minecraft.world.phys.Vec3;
import ml.mypals.ryansrenderingkit.era.Era;
import java.awt.*;
import java.util.function.Consumer;

public class LineShape extends Shape implements TwoPointsLineShape {

    public LineShape(RenderHint hint,
                     Consumer<TwoPointsLineTransformer> transform,
                     Vec3 start, Vec3 end,
                     Color color, float lineWidth,
                     boolean seeThrough) {

        super(hint, color, seeThrough);

        setTransformer(new TwoPointsLineTransformer(this, start, end, lineWidth, Vec3.ZERO));
        setTransformFunction((defaultTransformer) ->
                transform.accept((TwoPointsLineTransformer) getTransformer()));

        syncLastToTarget();
        generateRawGeometry(false);
        getTransformer().setShapeWorldPivot(calculateShapeCenterPos());
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public LineShape(RenderingType type,
                     Consumer<TwoPointsLineTransformer> transform,
                     Vec3 start, Vec3 end,
                     Color color, float lineWidth,
                     boolean seeThrough) {
        this(type.hint(), transform, start, end, color, lineWidth, seeThrough);
        this.type = type;
    }

    public Vec3 calculateShapeCenterPos() {
        double centerX = (getStart(false).x + getEnd(false).x) / 2.0;
        double centerY = (getStart(false).y + getEnd(false).y) / 2.0;
        double centerZ = (getStart(false).z + getEnd(false).z) / 2.0;
        return new Vec3(centerX, centerY, centerZ);
    }

    public void forceSetStart(Vec3 start) {
        setStart(start);
        ((TwoPointsLineTransformer) getTransformer()).lineModelInfo.startPointTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetEnd(Vec3 end) {
        setEnd(end);
        ((TwoPointsLineTransformer) getTransformer()).lineModelInfo.endPointTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetLineWidth(float width) {
        setLineWidth(width);
        ((TwoPointsLineTransformer) getTransformer()).lineModelInfo.widthTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public void setStart(Vec3 start) {
        ((TwoPointsLineTransformer) getTransformer()).setStart(start);
        refresh();
    }

    @Override
    public void setEnd(Vec3 end) {
        ((TwoPointsLineTransformer) getTransformer()).setEnd(end);
        refresh();
    }

    @Override
    public void setLineWidth(float width) {
        ((TwoPointsLineTransformer) getTransformer()).setWidth(width);
        refresh();
    }

    @Override
    public float getLineWidth(boolean lerp) {
        return ((TwoPointsLineTransformer) getTransformer()).getWidth(lerp);
    }

    @Override
    public Vec3 getStart(boolean lerp) {
        return ((TwoPointsLineTransformer) getTransformer()).getStart(lerp);
    }

    @Override
    public Vec3 getEnd(boolean lerp) {
        return ((TwoPointsLineTransformer) getTransformer()).getEnd(lerp);
    }

    public float getWidth(boolean lerp) {
        return ((TwoPointsLineTransformer) getTransformer()).getWidth(lerp);
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();

        Vec3 start = getStart(lerp);
        Vec3 end = getEnd(lerp);
        Vec3 center = calculateShapeCenterPos();

        getTransformer().setShapeWorldPivot(center);
        getTransformer().world.position.syncLastToTarget();

        Vec3 localA = start.subtract(center);
        Vec3 localB = end.subtract(center);

        getModelVertexes().add(localA);
        getModelVertexes().add(localB);

        setIndexBuffer(new int[]{0, 1});
    }

    @Override
    public void syncLastToTarget() {
        super.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public RayModelIntersection.HitResult isPlayerLookingAt() {
        return new RayModelIntersection.HitResult(false, null, -1);
    }

    protected void drawInternal(VertexBuilder builder) {
        Era.BACKEND.applyLineWidth(getLineWidth(true));
        builder.putColor(getBaseColor());
        addLineSegment(builder, getModelVertexes().get(0), getModelVertexes().get(getModelVertexes().size() - 1),getLineWidth(true));
    }
}

