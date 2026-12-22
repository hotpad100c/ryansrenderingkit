package ml.mypals.ryansrenderingkit.era.pipeline;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
    import net.minecraft.client.renderer.block.model.BlockModelPart;
    import net.minecraft.client.renderer.block.model.BlockStateModel;

//? < 1.21.6 {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
//?if < 26.1{
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}else{
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?}
//?}

import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;

public final class PipelineBlockRenderer implements BlockShapeRenderer {
    private final PoseStack poseStack = new PoseStack();
    private final Map<BlockShape, BlockEntity> blockEntities = new WeakHashMap<>();

    @Override
    public void draw(BlockShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
        MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();

        //? < 1.21.6 {
        /*RenderSystem.setShaderColor((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        *///?}
        poseStack.pushPose();
            poseStack.last().mulPose(builder.getPositionMatrix());

        dispatcher.renderSingleBlock(shape.blockState, poseStack, multiBufferSource, shape.light, OverlayTexture.NO_OVERLAY);
        //? if >=1.21.9 {
        SubmitNodeCollector submitNodeCollector = mc.gameRenderer.getSubmitNodeStorage();
        CameraRenderState cameraRenderState = mc.gameRenderer.getLevelRenderState().cameraRenderState;
        //?}
        if (shape.blockState.getBlock() instanceof EntityBlock) {
            BlockEntityRenderDispatcher blockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher();
            BlockEntity blockEntity = blockEntityFor(shape);

            //? if <1.21.9 {
            /*blockEntityRenderDispatcher.render(blockEntity, shape.getTransformer().getTickDelta(), poseStack, multiBufferSource);
            *///?} else {
            BlockEntityRenderState blockEntityRenderState = blockEntity == null ? null : extractState(blockEntityRenderDispatcher, blockEntity, shape);
            if (blockEntityRenderState != null) {
                blockEntityRenderDispatcher.submit(blockEntityRenderState,poseStack,submitNodeCollector,cameraRenderState);
            }
            //?}
        }

        poseStack.popPose();

        //? < 1.21.6 {
        /*RenderSystem.setShaderColor(1, 1, 1, 1);
        *///?}
    }

    //? if >=1.21.9 {
    private static <E extends BlockEntity, S extends BlockEntityRenderState> S extractState(BlockEntityRenderDispatcher dispatcher, E blockEntity, BlockShape shape) {
        BlockEntityRenderer<E, S> renderer = dispatcher.getRenderer(blockEntity);
        if (renderer == null) return null;
        // not tryExtractRenderState: it culls by the block entity's own position, which is not where the shape is
        S state = renderer.createRenderState();
        renderer.extractRenderState(blockEntity, state, shape.getTransformer().getTickDelta(), Vec3.ZERO, null);
        state.lightCoords = shape.light;
        return state;
    }
    //?}

    private BlockEntity blockEntityFor(BlockShape shape) {
        BlockEntity cached = blockEntities.get(shape);
        if (cached == null || cached.getBlockState() != shape.blockState/*? if >=1.21.9 {*/ || cached.getLevel() != Minecraft.getInstance().level/*?}*/) {
            cached = ((EntityBlock) shape.blockState.getBlock()).newBlockEntity(BlockPos.ZERO, shape.blockState);
            //? if >=1.21.9 {
            if (cached != null) cached.setLevel(Minecraft.getInstance().level);
            //?}
            blockEntities.put(shape, cached);
        }
        return cached;
    }

    @Override
    public void buildGeometry(BlockShape shape) {
        shape.getModelVertexes().clear();
        Minecraft mc = Minecraft.getInstance();
        List<Integer> indices = new ArrayList<>();
        if (mc.level == null) return;
        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();

        BlockStateModel bakedModel = dispatcher.getBlockModel(shape.blockState);
        for (BlockModelPart bakedQuads : bakedModel.collectParts(mc.level.getRandom())) {
            for(Direction direction : Direction.values()) {
                for(BakedQuad bakedQuad : bakedQuads.getQuads(direction)) {
                    int base = shape.getModelVertexes().size();
                    shape.getModelVertexes().addAll(decodeQuad(bakedQuad));
                    indices.add(base);
                    indices.add(base + 1);
                    indices.add(base + 2);

                    indices.add(base + 2);
                    indices.add(base + 3);
                    indices.add(base);
                }
            }
        }

        shape.setIndexBuffer(indices.stream().mapToInt(i -> i).toArray());

    }

    public static List<Vec3> decodeQuad(BakedQuad quad) {
        List<Vec3> result = new ArrayList<>(4);
        //? if <1.21.11 {

            /*//? if >=1.21.5 {
            int[] v = quad.vertices();
            //?} else {
            /^int[] v = quad.getVertices();
            ^///?}
            int stride = 8;
            int count = v.length / stride;
            for (int i = 0; i < count; i++) {
                int base = i * stride;
                float x = Float.intBitsToFloat(v[base]);
                float y = Float.intBitsToFloat(v[base + 1]);
                float z = Float.intBitsToFloat(v[base + 2]);
                result.add(new Vec3(x, y, z));
            }
        *///?} else {
        for (int i = 0;i<4;i++){
            float x = quad.position(i).x();
            float y = quad.position(i).y();
            float z = quad.position(i).z();
            result.add(new Vec3(x, y, z));
        }
        //?}
        return result;
    }
}
