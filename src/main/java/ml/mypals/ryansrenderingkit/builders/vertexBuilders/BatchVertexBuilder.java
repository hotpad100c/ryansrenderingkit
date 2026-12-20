package ml.mypals.ryansrenderingkit.builders.vertexBuilders;

import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import org.joml.Matrix4f;
//? >= 26.2 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;
//?}

import java.util.function.Consumer;

public class BatchVertexBuilder extends VertexBuilder {
    //? if <1.21.11 {
    /*private static final boolean GLOBAL_LINE_WIDTH = true;
    *///?} else {
    private static final boolean GLOBAL_LINE_WIDTH = false;
    //?}
    private boolean isBuilding = false;
    private RenderMethod batchMethod;
    private float batchLineWidth = Float.NaN;
    private int batchLineVertices = 0;

    public BatchVertexBuilder(Matrix4f modelViewMatrix, boolean seeThrough) {
        super(modelViewMatrix, seeThrough);
    }

    public void beginBatch(RenderMethod renderMethod) {
        begin(renderMethod);
        Era.BACKEND.prepareBatch(renderMethod);
        isBuilding = true;
        batchMethod = renderMethod;
        batchLineWidth = Float.NaN;
        batchLineVertices = 0;
    }

    @Override
    protected void beforeLineVertex(float width) {
        if (!GLOBAL_LINE_WIDTH || !isBuilding || width == batchLineWidth) {
            batchLineVertices++;
            return;
        }
        if (batchLineVertices > 0) {
            RenderMethod method = batchMethod;
            drawBatch(method);
            beginBatch(method);
        }
        batchLineWidth = width;
        batchLineVertices++;
    }

    public void push(Consumer<BatchVertexBuilder> builder) {
        if (isBuilding) {
            builder.accept(this);
        } else {
            throw new IllegalStateException("BatchShapeBuilder is not building. Call beginBatch() before pushing shapes.");
        }
    }

    public void draw(Consumer<BatchVertexBuilder> builder, RenderMethod renderMethod) {
        beginBatch(renderMethod);
        push(builder);
        drawBatch(renderMethod);
    }

    public boolean isBuilding() {
        return isBuilding;
    }

    public void drawBatch(RenderMethod renderMethod) {
        if (GLOBAL_LINE_WIDTH && !Float.isNaN(batchLineWidth)) {
            Era.BACKEND.applyLineWidth(batchLineWidth);
        }
        if (Era.BACKEND.flushBatch(this, renderMethod)) {
            isBuilding = false;
        }
    }

    //? >= 26.2 {
    /** @deprecated Use {@link ml.mypals.ryansrenderingkit.builderManager.BuilderManager#drawBatch}. */
    @Deprecated
    public void submitCustom(PoseStack poseStack, RenderMethod renderMethod, boolean seeThrough,
                             SubmitNodeStorage storage, Consumer<BatchVertexBuilder> builder) {
        RenderType renderType = seeThrough ? renderMethod.seeThroughType() : renderMethod.normalRenderType();
        storage.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            setVertexConsumer(vertexConsumer);
            builder.accept(this);
            setVertexConsumer(null);
        });
    }
    //?}
}
