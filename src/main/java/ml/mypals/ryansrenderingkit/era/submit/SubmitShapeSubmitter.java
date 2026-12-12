package ml.mypals.ryansrenderingkit.era.submit;
//? if >=26.2 {

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.commands.RenderPass;
//? if >=26.4 {
/*import net.minecraft.client.renderer.RenderPassLayouts;
*///?}
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BatchVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.ImmediateVertexBuilder;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.ShapeSubmitter;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;

public final class SubmitShapeSubmitter implements ShapeSubmitter {
    private final String id;
    private StagedVertexBuffer stagedBuffer;
    private SubmitNodeStorage submitNodeStorage;

    public SubmitShapeSubmitter(String id) {
        this.id = id;
    }

    private SubmitNodeCollector target() {
        SubmitNodeCollector frame = SubmitFrame.collector();
        if (frame != null) {
            return frame;
        }
        if (submitNodeStorage == null) {
            submitNodeStorage = new SubmitNodeStorage();
        }
        return submitNodeStorage;
    }

    @Override
    public void drawBatch(BatchVertexBuilder builder, PoseStack poseStack, RenderMethod renderMethod, boolean seeThrough,
                          Consumer<BatchVertexBuilder> vertices) {
        RenderType renderType = seeThrough ? renderMethod.seeThroughType() : renderMethod.normalRenderType();
        target().submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            builder.setVertexConsumer(vertexConsumer);
            vertices.accept(builder);
            builder.setVertexConsumer(null);
        });
    }

    @Override
    public void drawImmediate(ImmediateVertexBuilder builder, Shape shape, RenderMethod renderMethod, Consumer<VertexBuilder> vertices) {
        RenderType renderType = shape.isSeeThrough() ? renderMethod.seeThroughType() : renderMethod.normalRenderType();
        PoseStack dummyStack = new PoseStack();
        target().submitCustomGeometry(dummyStack, renderType, (pose, vertexConsumer) -> {
            builder.setVertexConsumer(vertexConsumer);
            vertices.accept(builder);
            builder.setVertexConsumer(null);
        });
    }

    @Override
    public void flush() {
        if (submitNodeStorage == null) return;

        if (stagedBuffer == null) {
            stagedBuffer = new StagedVertexBuffer(() -> "RyanRenderKit_" + id, 1536);
        }

        List<StagedVertexBuffer.Draw> draws = new ArrayList<>();
        List<RenderType> renderTypes = new ArrayList<>();

        submitNodeStorage.drainPhases(phase -> {
            phase.sortInto((submit, strictlyOrdered) -> {
                if (submit instanceof CustomFeatureRenderer.Submit(
                        PoseStack.Pose pose, RenderType rt,
                        net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer
                )) {
                    StagedVertexBuffer.Draw draw = stagedBuffer.appendDraw(
                            rt.format(), rt.primitiveTopology(), null);
                    VertexConsumer vc = stagedBuffer.getVertexBuilder(draw);
                    customGeometryRenderer.render(pose, vc);
                    draws.add(draw);
                    renderTypes.add(rt);
                }
            });
        });

        if (!draws.isEmpty()) {
            stagedBuffer.upload();
            //? if >=26.3 {
            RenderTarget renderTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    () -> "RyansRenderingKit_BuilderManager",
                    /*? if >=26.4 {*//*RenderPassLayouts.COLOR_DEPTH,*//*?}*/
                    renderTarget.getColorTextureView(),
                    Optional.empty(),
                    renderTarget.hasDepth() ? renderTarget.getDepthTextureView() : null,
                    OptionalDouble.empty()
            )) {
                RenderSystem.bindDefaultUniforms(renderPass);
                for (int i = 0; i < draws.size(); i++) {
                    StagedVertexBuffer.ExecuteInfo info = stagedBuffer.getExecuteInfo(draws.get(i));
                    if (info != null) {
                        renderTypes.get(i).prepare().drawFromBuffer(info, renderPass);
                    }
                }
            }
            //?} else {
            /*for (int i = 0; i < draws.size(); i++) {
                StagedVertexBuffer.ExecuteInfo info = stagedBuffer.getExecuteInfo(draws.get(i));
                if (info != null) {
                    renderTypes.get(i).prepare().drawFromBuffer(info);
                }
            }
            *///?}
            stagedBuffer.endDraw();
        }

        submitNodeStorage = null;
    }

    @Override
    public void endFrame() {
        if (stagedBuffer != null) {
            stagedBuffer.endFrame();
        }
    }
}
//?}
