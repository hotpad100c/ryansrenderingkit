package ml.mypals.ryansrenderingkit.builderManager;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.render.DepthOrder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.ShapeSubmitter;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class BuilderManager {
    public String id;
    public BuilderGroup seeThroughBuilderGroup;
    public BuilderGroup normalBuilderGroup;
    public RenderMethod renderMethod = null;
    private final ShapeSubmitter submitter;

    public BuilderManager(Matrix4f matrix4f, RenderMethod renderMethod, String id) {
        this.id = id;
        seeThroughBuilderGroup = new BuilderGroup(matrix4f, true, renderMethod);
        normalBuilderGroup = new BuilderGroup(matrix4f, false, renderMethod);
        this.renderMethod = renderMethod;
        this.submitter = Era.BACKEND.newShapeSubmitter(id);
    }

    public static class BuilderGroup {
        public ImmediateVertexBuilder immediateShapeBuilder;
        public BatchVertexBuilder batchVertexBuilder;
        public BufferedVertexBuilder bufferedVertexBuilder;

        public BuilderGroup(Matrix4f matrix, boolean seeThrough, RenderMethod renderMethodForBufferedShapeBuilder) {
            this.immediateShapeBuilder = new ImmediateVertexBuilder(matrix, seeThrough);
            this.batchVertexBuilder = new BatchVertexBuilder(matrix, seeThrough);
            this.bufferedVertexBuilder = new BufferedVertexBuilder(matrix, seeThrough, renderMethodForBufferedShapeBuilder);
        }

        public void drawBatch(Consumer<BatchVertexBuilder> builder, RenderMethod renderMethod) {
            batchVertexBuilder.draw(builder, renderMethod);
        }

        public void drawImmediate(Shape shape, Consumer<VertexBuilder> builder, RenderMethod renderMethod) {
            immediateShapeBuilder.draw(shape, builder, renderMethod);
        }

        public void drawVBO(Vec3 cameraPos) {
            bufferedVertexBuilder.draw(cameraPos);
        }

        public void updateMatrix(Matrix4f positionMatrix) {
            immediateShapeBuilder.setPositionMatrix(positionMatrix);
            batchVertexBuilder.setPositionMatrix(positionMatrix);
            bufferedVertexBuilder.setPositionMatrix(positionMatrix);
        }
    }

    public void drawBatch(PoseStack poseStack, Consumer<BatchVertexBuilder> builder, boolean seeThrough) {
        BuilderGroup group = seeThrough ? seeThroughBuilderGroup : normalBuilderGroup;
        submitter.drawBatch(group.batchVertexBuilder, poseStack, renderMethod, seeThrough, builder);
    }

    public void drawImmediate(Shape shape, Consumer<VertexBuilder> builder) {
        BuilderGroup group = shape.isSeeThrough() ? seeThroughBuilderGroup : normalBuilderGroup;
        submitter.drawImmediate(group.immediateShapeBuilder, shape, renderMethod, builder);
    }

    public void drawVBO() {
        Camera camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
        Vec3 cameraPos = Era.BACKEND.cameraPosition(camera);
        seeThroughBuilderGroup.drawVBO(cameraPos);
        normalBuilderGroup.drawVBO(cameraPos);
    }

    public void rebuildVBO(Collection<Shape> shapeList, boolean seeThrough) {
        Vec3 camera = DepthOrder.cameraPosition();
        List<Shape> sortedShapes = DepthOrder.farthestFirst(shapeList, camera);
        Vec3 origin = new Vec3(Math.floor(camera.x), Math.floor(camera.y), Math.floor(camera.z));
        BufferedVertexBuilder target = (seeThrough ? seeThroughBuilderGroup : normalBuilderGroup).bufferedVertexBuilder;
        DefaultTransformer.withRenderOrigin(origin, () -> target.rebuild(renderMethod, origin, builder -> {
            for (Shape shape : sortedShapes) {
                shape.draw(true, builder, new PoseStack(), 1);
            }
        }));
    }


    public void flushDraws() {
        submitter.flush();
    }

    public void endFrame() {
        submitter.endFrame();
    }

    public void updateMatrix(Matrix4f modelViewMatrix) {
        seeThroughBuilderGroup.updateMatrix(modelViewMatrix);
        normalBuilderGroup.updateMatrix(modelViewMatrix);
    }
}

