package ml.mypals.ryansrenderingkit.shape.round;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.shapeModelInfoTransformer.CircleModelInfo;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

public class FaceCircleShape extends Shape implements CircleLikeShape {

    public CircleAxis axis = CircleAxis.X;

    public FaceCircleShape(RenderHint hint,
                           Consumer<FaceCircleTransformer> transform,
                           CircleAxis axis,
                           Vec3 center,
                           int segments,
                           float radius,
                           Color color,
                           boolean seeThrough) {
        super(hint, color, seeThrough);
        this.axis = axis;

        setTransformer(new FaceCircleTransformer(this, segments, radius, center));
        setTransformFunction((t) -> transform.accept((FaceCircleTransformer) getTransformer()));

        generateRawGeometry(true);
        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public FaceCircleShape(RenderingType type,
                           Consumer<FaceCircleTransformer> transform,
                           CircleAxis axis,
                           Vec3 center,
                           int segments,
                           float radius,
                           Color color,
                           boolean seeThrough) {
        this(type.hint(), transform, axis, center, segments, radius, color, seeThrough);
        this.type = type;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();
        if (this.getSegments(lerp) < 3) return;

        int segments = getSegments(lerp);
        float radius = getRadius(lerp);

        getModelVertexes().add(Vec3.ZERO);

        for (int i = 0; i < segments; i++) {
            double theta = 2 * Math.PI * i / segments;
            double x = 0, y = 0, z = 0;

            switch (axis) {
                case X -> {
                    y = radius * Math.cos(theta);
                    z = radius * Math.sin(theta);
                    x = 0;
                }
                case Y -> {
                    x = radius * Math.cos(theta);
                    z = radius * Math.sin(theta);
                    y = 0;
                }
                case Z -> {
                    x = radius * Math.cos(theta);
                    y = radius * Math.sin(theta);
                    z = 0;
                }
            }
            getModelVertexes().add(new Vec3(x, y, z));
        }

        setIndexBuffer(new int[segments * 3]);
        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            getIndexBuffer()[i * 3] = 0;      // center
            getIndexBuffer()[i * 3 + 1] = i + 1;
            getIndexBuffer()[i * 3 + 2] = next + 1;
        }
    }

    @Override
    public void setRadius(float radius) {
        ((FaceCircleTransformer) getTransformer()).setRadius(radius);
        refresh();
    }

    @Override
    public void setSegments(int segments) {
        ((FaceCircleTransformer) getTransformer()).setSegment(segments);
        refresh();
    }

    public void forceSetRadius(float radius) {
        setRadius(radius);
        ((FaceCircleTransformer) getTransformer()).circleModelInfo.radiusTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    public void forceSetSegments(float segments) {
        setSegments((int) segments);
        ((FaceCircleTransformer) getTransformer()).circleModelInfo.segmentTransformer.syncLastToTarget();
        generateRawGeometry(false);
    }

    @Override
    public float getRadius(boolean lerp) {
        return ((FaceCircleTransformer) getTransformer()).getRadius(lerp);
    }

    @Override
    public int getSegments(boolean lerp) {
        return ((FaceCircleTransformer) getTransformer()).getSegment(lerp);
    }

    public static class FaceCircleTransformer extends DefaultTransformer {
        public CircleModelInfo circleModelInfo;

        public FaceCircleTransformer(Shape managedShape, int seg, float rad, Vec3 center) {
            super(managedShape, center);
            circleModelInfo = new CircleModelInfo(seg, rad);
        }

        public void setSegment(int segment) {
            this.circleModelInfo.setSegment(segment);
        }

        public void setRadius(float radius) {
            this.circleModelInfo.setRadius(radius);
        }

        public int getSegment(boolean lerp) {
            return this.circleModelInfo.getSegment(lerp);
        }

        public float getRadius(boolean lerp) {
            return this.circleModelInfo.getRadius(lerp);
        }

        @Override
        public void updateTickDelta(float delta) {
            this.circleModelInfo.update(delta);
            super.updateTickDelta(delta);
        }

        @Override
        public void syncLastToTarget() {
            this.circleModelInfo.syncLastToTarget();
            super.syncLastToTarget();
        }

        public boolean asyncModelInfo() {
            return circleModelInfo.async();
        }
    }
}
