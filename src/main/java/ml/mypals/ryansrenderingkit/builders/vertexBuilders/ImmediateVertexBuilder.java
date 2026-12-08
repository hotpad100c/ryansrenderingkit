package ml.mypals.ryansrenderingkit.builders.vertexBuilders;

import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.shape.Shape;
import org.joml.Matrix4f;
//? >= 26.2 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;
//?}

import java.util.function.Consumer;

public class ImmediateVertexBuilder extends VertexBuilder {

    public ImmediateVertexBuilder(Matrix4f modelViewMatrix, boolean seeThrough) {
        super(modelViewMatrix, seeThrough);
    }

    @Override
    public void draw(Shape shape, Consumer<VertexBuilder> vertexBuilderConsumer, RenderMethod renderMethod) {
        Era.BACKEND.drawImmediate(this, shape, vertexBuilderConsumer, renderMethod);
    }

    //? >= 26.2 {
    /** @deprecated Use {@link ml.mypals.ryansrenderingkit.builderManager.BuilderManager#drawImmediate}. */
    @Deprecated
    public void submitCustom(Shape shape, RenderMethod renderMethod,
                             SubmitNodeStorage storage, Consumer<VertexBuilder> builder) {
        RenderType renderType = shape.isSeeThrough() ? renderMethod.seeThroughType() : renderMethod.normalRenderType();
        PoseStack dummyStack = new PoseStack();
        storage.submitCustomGeometry(dummyStack, renderType, (pose, vertexConsumer) -> {
            setVertexConsumer(vertexConsumer);
            builder.accept(this);
            setVertexConsumer(null);
        });
    }
    //?}
}
