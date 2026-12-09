package ml.mypals.ryansrenderingkit.shape.line;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.collision.RayModelIntersection;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.core.StripLineLikeShape;
import net.minecraft.world.phys.Vec3;
import ml.mypals.ryansrenderingkit.era.Era;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class StripLineShape extends Shape implements StripLineLikeShape {

    private List<Vec3> vertexes = new ArrayList<>();
    private List<Color> vertexColors = new ArrayList<>();

    public StripLineShape(RenderHint hint,
                          Consumer<SimpleLineTransformer> transform,
                          List<Vec3> vertexes,
                          float lineWidth,
                          Color color,
                          boolean seeThrough) {
        super(hint, color, seeThrough);
        this.vertexes = new ArrayList<>(vertexes);
        setTransformer(new SimpleLineTransformer(this, lineWidth, this.calculateShapeCenterPos()));
        setTransformFunction((defaultTransformer) ->
                transform.accept((SimpleLineTransformer) getTransformer()));

        syncLastToTarget();
        generateRawGeometry(false);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public StripLineShape(RenderingType type,
                          Consumer<SimpleLineTransformer> transform,
                          List<Vec3> vertexes,
                          float lineWidth,
                          Color color,
                          boolean seeThrough) {
        this(type.hint(), transform, vertexes, lineWidth, color, seeThrough);
        this.type = type;
    }


    public Vec3 calculateShapeCenterPos() {
        if (vertexes.isEmpty()) return Vec3.ZERO;

        double sumX = 0, sumY = 0, sumZ = 0;
        for (Vec3 v : vertexes) {
            sumX += v.x;
            sumY += v.y;
            sumZ += v.z;
        }

        double n = vertexes.size();
        return new Vec3(sumX / n, sumY / n, sumZ / n);
    }

    @Override
    public RayModelIntersection.HitResult isPlayerLookingAt() {
        return new RayModelIntersection.HitResult(false, null, -1);
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();
        if (vertexes.size() < 2) return;
        Vec3 localCenter = calculateShapeCenterPos();
        getTransformer().setShapeWorldPivot(localCenter);
        for (Vec3 v : vertexes) {
            getModelVertexes().add(v.subtract(localCenter));
        }

        int n = getModelVertexes().size();
        setIndexBuffer(new int[n]);
        for (int i = 0; i < n; i++) getIndexBuffer()[i] = i;
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        float width = getLineWidth(true);
        Era.BACKEND.applyLineWidth(getLineWidth(true));

        for (int i = 0; i + 1 < getModelVertexes().size(); i++) {
            Vec3 start = getModelVertexes().get(i);
            Vec3 end = getModelVertexes().get(i + 1);
            builder.putLineSegment(start, end, width,
                    i < vertexColors.size() ? vertexColors.get(i) : getBaseColor(),
                    i + 1 < vertexColors.size() ? vertexColors.get(i + 1) : getBaseColor());
        }
    }

    @Override
    public void setVertexes(List<Vec3> vertexes) {
        this.vertexes = new ArrayList<>(vertexes);
        generateRawGeometry(false);
        refresh();
    }

    @Override
    public List<Vec3> getVertexes() {
        return vertexes;
    }

    public void setVertexColors(List<Color> colors) {
        this.vertexColors = new ArrayList<>(colors);
        refresh();
    }
    public List<Color> getVertexColors() {return vertexColors;}

    public void forceSetLineWidth(float width) {
        setLineWidth(width);
        ((SimpleLineTransformer) getTransformer()).lineModelInfo.widthTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public void setLineWidth(float width) {
        ((SimpleLineTransformer) getTransformer()).setWidth(width);
        refresh();
    }

    @Override
    public float getLineWidth(boolean lerp) {
        return ((SimpleLineTransformer) getTransformer()).getWidth(lerp);
    }
}

