package ml.mypals.ryansrenderingkit.render.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.shape.Shape;

import java.util.function.Consumer;

public final class DirectShapeSubmitter implements ShapeSubmitter {
    @Override
    public void drawBatch(BatchVertexBuilder builder, PoseStack poseStack, RenderMethod renderMethod, boolean seeThrough,
                          Consumer<BatchVertexBuilder> vertices) {
        builder.draw(vertices, renderMethod);
    }

    @Override
    public void drawImmediate(ImmediateVertexBuilder builder, Shape shape, RenderMethod renderMethod, Consumer<VertexBuilder> vertices) {
        builder.draw(shape, vertices, renderMethod);
    }

    @Override
    public void flush() {
    }

    @Override
    public void endFrame() {
    }
}
