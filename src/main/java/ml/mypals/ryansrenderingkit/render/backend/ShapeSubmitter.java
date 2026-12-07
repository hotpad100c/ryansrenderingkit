package ml.mypals.ryansrenderingkit.render.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.shape.Shape;

import java.util.function.Consumer;

public interface ShapeSubmitter {
    void drawBatch(BatchVertexBuilder builder, PoseStack poseStack, RenderMethod renderMethod, boolean seeThrough,
                   Consumer<BatchVertexBuilder> vertices);

    void drawImmediate(ImmediateVertexBuilder builder, Shape shape, RenderMethod renderMethod, Consumer<VertexBuilder> vertices);

    void flush();

    void endFrame();
}
