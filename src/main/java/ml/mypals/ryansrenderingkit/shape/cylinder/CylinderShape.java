package ml.mypals.ryansrenderingkit.shape.cylinder;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.DrawableTriangle;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.shapeModelInfoTransformer.CircleModelInfo;
import ml.mypals.ryansrenderingkit.transform.valueTransformers.FloatTransformer;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CylinderShape extends Shape implements CircleLikeShape, DrawableTriangle {

    public CircleAxis axis = CircleAxis.X;
    public Color color = Color.WHITE;

    public CylinderShape(RenderHint hint, Consumer<CylinderTransformer> transform,
                         CircleAxis circleAxis, Vec3 center, int segments,
                         float radius, float height, Color color, boolean seeThrough) {
        super(hint, shape -> {
        }, color, center, seeThrough);

        setTransformer(new CylinderTransformer(this, segments, radius, height, center));
        setTransformFunction(t -> transform.accept((CylinderTransformer) getTransformer()));
        this.axis = circleAxis;
        generateRawGeometry(false);
        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public CylinderShape(RenderingType type, Consumer<CylinderTransformer> transform,
                         CircleAxis circleAxis, Vec3 center, int segments,
                         float radius, float height, Color color, boolean seeThrough) {
        this(type.hint(), transform, circleAxis, center, segments, radius, height, color, seeThrough);
        this.type = type;
    }

    public CylinderShape(RenderHint hint, boolean seeThrough) {
        super(hint, Color.WHITE, seeThrough);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public CylinderShape(RenderingType type, boolean seeThrough) {
        this(type.hint(), seeThrough);
        this.type = type;
    }

    void generateCylinderVertices(boolean lerp) {
        getModelVertexes().clear();

        float height = getHeight(lerp);
        float radius = getRadius(lerp);
        int segments = getSegments(lerp);
        double halfH = height / 2.0;

        for (int i = 0; i < segments; i++) {
            double theta = 2 * Math.PI * i / segments;
            double c = Math.cos(theta);
            double s = Math.sin(theta);

            Vec3 bottom = switch (axis) {
                case X -> new Vec3(-halfH, radius * c, radius * s);
                case Y -> new Vec3(radius * c, -halfH, radius * s);
                case Z -> new Vec3(radius * c, radius * s, -halfH);
            };
            getModelVertexes().add(bottom);
        }

        for (int i = 0; i < segments; i++) {
            double theta = 2 * Math.PI * i / segments;
            double c = Math.cos(theta);
            double s = Math.sin(theta);

            Vec3 top = switch (axis) {
                case X -> new Vec3(halfH, radius * c, radius * s);
                case Y -> new Vec3(radius * c, halfH, radius * s);
                case Z -> new Vec3(radius * c, radius * s, halfH);
            };
            getModelVertexes().add(top);
        }

        getModelVertexes().add(switch (axis) {
            case X -> new Vec3(-halfH, 0, 0);
            case Y -> new Vec3(0, -halfH, 0);
            case Z -> new Vec3(0, 0, -halfH);
        });

        getModelVertexes().add(switch (axis) {
            case X -> new Vec3(halfH, 0, 0);
            case Y -> new Vec3(0, halfH, 0);
            case Z -> new Vec3(0, 0, halfH);
        });
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        generateCylinderVertices(lerp);

        List<Integer> indices = new ArrayList<>();
        int segments = getSegments(lerp);

        int bottomStart = 0;
        int topStart = segments;
        int bottomCenter = 2 * segments;
        int topCenter = 2 * segments + 1;

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            int b0 = bottomStart + i;
            int b1 = bottomStart + next;
            int t0 = topStart + i;
            int t1 = topStart + next;

            indices.add(b0);
            indices.add(t0);
            indices.add(t1);
            indices.add(b0);
            indices.add(t1);
            indices.add(b1);
        }

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            indices.add(bottomCenter);
            indices.add(bottomStart + next);
            indices.add(bottomStart + i);
        }

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            indices.add(topCenter);
            indices.add(topStart + i);
            indices.add(topStart + next);
        }

        setIndexBuffer(indices.stream().mapToInt(Integer::intValue).toArray());
    }

    public void setAxis(CircleAxis circleAxis) {
        this.axis = circleAxis;
        generateRawGeometry(true);
        refresh();
    }

    public static class CylinderTransformer extends DefaultTransformer {

        public CircleModelInfo circleModelInfo;
        public FloatTransformer heightTransformer;

        public CylinderTransformer(Shape managedShape, int seg, float rad, float height, Vec3 vec3) {
            super(managedShape, vec3);
            circleModelInfo = new CircleModelInfo(seg, rad);
            heightTransformer = new FloatTransformer(height);
        }

        public void setSegment(int segment) {
            this.circleModelInfo.setSegment(segment);
        }

        public void setRadius(float radius) {
            this.circleModelInfo.setRadius(radius);
        }

        public void setHeight(float height) {
            this.heightTransformer.setTargetValue(height);
        }

        public float getRadius(boolean lerp) {
            return circleModelInfo.getRadius(lerp);
        }

        public int getSegments(boolean lerp) {
            return circleModelInfo.getSegment(lerp);
        }

        public float getHeight(boolean lerp) {
            return heightTransformer.getValue(lerp);
        }

        @Override
        public void syncLastToTarget() {
            this.circleModelInfo.syncLastToTarget();
            this.heightTransformer.syncLastToTarget();
            super.syncLastToTarget();
        }

        @Override
        public boolean asyncModelInfo() {
            return circleModelInfo.async() || heightTransformer.async();
        }
    }

    @Override
    public void setRadius(float radius) {
        ((CylinderTransformer) getTransformer()).setRadius(radius);
        refresh();
    }

    public void setHeight(float height) {
        ((CylinderTransformer) getTransformer()).setHeight(height);
        refresh();
    }

    @Override
    public void setSegments(int segments) {
        ((CylinderTransformer) getTransformer()).setSegment(segments);
        refresh();
    }

    @Override
    public float getRadius(boolean lerp) {
        return ((CylinderTransformer) getTransformer()).getRadius(lerp);
    }

    @Override
    public int getSegments(boolean lerp) {
        return ((CylinderTransformer) getTransformer()).getSegments(lerp);
    }

    public float getHeight(boolean lerp) {
        return ((CylinderTransformer) getTransformer()).getHeight(lerp);
    }

    public void forceSetRadius(float radius) {
        setRadius(radius);
        ((CylinderTransformer) getTransformer()).circleModelInfo.radiusTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetSegments(float segments) {
        setSegments((int) segments);
        ((CylinderTransformer) getTransformer()).circleModelInfo.segmentTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetHeight(float height) {
        setHeight(height);
        ((CylinderTransformer) getTransformer()).heightTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }
}

