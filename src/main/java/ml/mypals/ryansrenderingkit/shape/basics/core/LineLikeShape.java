package ml.mypals.ryansrenderingkit.shape.basics.core;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.DrawableLine;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.shapeModelInfoTransformer.LineModelInfo;
import net.minecraft.world.phys.Vec3;


public interface LineLikeShape extends DrawableLine {
    void setLineWidth(float width);

    float getLineWidth(boolean lerp);

    default void addLineSegment(VertexBuilder vertexBuilder, Vec3 start, Vec3 end,float width) {
        vertexBuilder.putLineSegment(start, end, width);
    }

    class SimpleLineTransformer extends DefaultTransformer {
        public LineModelInfo lineModelInfo;

        public SimpleLineTransformer(Shape s, float width, Vec3 center) {
            super(s, center);
            lineModelInfo = new LineModelInfo(width);
        }

        public void setWidth(float width) {
            lineModelInfo.setWidth(width);
        }

        public float getWidth(boolean lerp) {
            return lineModelInfo.getWidth(lerp);
        }

        public void syncLastToTarget() {
            lineModelInfo.syncLastToTarget();
            super.syncLastToTarget();
        }

        public boolean asyncModelInfo() {
            return lineModelInfo.async();
        }

        @Override
        public void updateTickDelta(float delta) {
            this.lineModelInfo.update(delta);
            super.updateTickDelta(delta);
        }
    }
}
