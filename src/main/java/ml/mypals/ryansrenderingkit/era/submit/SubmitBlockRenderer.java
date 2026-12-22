package ml.mypals.ryansrenderingkit.era.submit;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Minecraft;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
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

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

import net.minecraft.client.renderer.state.level.CameraRenderState;

import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;

public final class SubmitBlockRenderer implements BlockShapeRenderer {
    private final PoseStack poseStack = new PoseStack();
    private final Map<BlockShape, BlockEntity> blockEntities = new WeakHashMap<>();

    @Override
    public void draw(BlockShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        poseStack.pushPose();
            poseStack.last().mulPose(builder.getPositionMatrix());

        BlockStateModel model = mc.getModelManager().getBlockStateModelSet().get(shape.blockState);
        List<BlockStateModelPart> parts = new ObjectArrayList<>();
        model.collectParts(mc.level.getRandom(), parts);
        //? if <26.2 {
        /*SubmitNodeCollector submitNodeCollector = mc.gameRenderer.getSubmitNodeStorage();
        *///?} else {
        SubmitNodeStorage own = SubmitFrame.collector() == null ? new SubmitNodeStorage() : null;
        SubmitNodeCollector submitNodeCollector = own != null ? own : SubmitFrame.collector();
        //?}

        CameraRenderState cameraRenderState = mc.gameRenderer./*? if <26.2 {*//*getGameRenderState()*//*?} else {*/gameRenderState()/*?}*/.levelRenderState.cameraRenderState;

        submitNodeCollector.submitBlockModel(poseStack, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), parts, new int[0], shape.light, OverlayTexture.NO_OVERLAY, 0);
        if (shape.blockState.getBlock() instanceof EntityBlock) {
            BlockEntityRenderDispatcher blockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher();
            BlockEntity blockEntity = blockEntityFor(shape);

            BlockEntityRenderState blockEntityRenderState = blockEntity == null ? null : extractState(blockEntityRenderDispatcher, blockEntity, shape);
            if (blockEntityRenderState != null) {
                blockEntityRenderDispatcher.submit(blockEntityRenderState,poseStack,submitNodeCollector,cameraRenderState);
            }
        }

        //? if >=26.2 {
        if (own != null) {
            Helpers.renderFeatures(mc, own);
        }
        //?}

        poseStack.popPose();

    }

    private static <E extends BlockEntity, S extends BlockEntityRenderState> S extractState(BlockEntityRenderDispatcher dispatcher, E blockEntity, BlockShape shape) {
        BlockEntityRenderer<E, S> renderer = dispatcher.getRenderer(blockEntity);
        if (renderer == null) return null;
        // not tryExtractRenderState: it culls by the block entity's own position, which is not where the shape is
        S state = renderer.createRenderState();
        renderer.extractRenderState(blockEntity, state, shape.getTransformer().getTickDelta(), Vec3.ZERO, null);
        state.lightCoords = shape.light;
        return state;
    }

    private BlockEntity blockEntityFor(BlockShape shape) {
        Level level = Minecraft.getInstance().level;
        BlockEntity cached = blockEntities.get(shape);
        if (cached == null || cached.getBlockState() != shape.blockState || cached.getLevel() != level) {
            cached = ((EntityBlock) shape.blockState.getBlock()).newBlockEntity(BlockPos.ZERO, shape.blockState);
            if (cached != null) cached.setLevel(level);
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
        BlockStateModelSet dispatcher = mc.getModelManager().getBlockStateModelSet();

        BlockStateModel bakedModel = dispatcher.get(shape.blockState);
        List<BlockStateModelPart> parts = new ObjectArrayList<>();
        bakedModel.collectParts(mc.level.getRandom(), parts);
        for (BlockStateModelPart bakedQuads : parts) {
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
        for (int i = 0;i<4;i++){
            float x = quad.position(i).x();
            float y = quad.position(i).y();
            float z = quad.position(i).z();
            result.add(new Vec3(x, y, z));
        }
        return result;
    }
}
