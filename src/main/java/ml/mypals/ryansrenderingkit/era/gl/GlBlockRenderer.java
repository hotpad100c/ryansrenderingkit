package ml.mypals.ryansrenderingkit.era.gl;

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

import com.mojang.blaze3d.systems.RenderSystem;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;

import net.minecraft.client.resources.model.BakedModel;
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

import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;

public final class GlBlockRenderer implements BlockShapeRenderer {
    private final PoseStack poseStack = new PoseStack();
    private final Map<BlockShape, BlockEntity> blockEntities = new WeakHashMap<>();

    @Override
    public void draw(BlockShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();

        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
        MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();

        RenderSystem.setShaderColor((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        poseStack.pushPose();
        poseStack.mulPoseMatrix(convertToMojangIfNeeded(builder.getPositionMatrix()));

        dispatcher.renderSingleBlock(shape.blockState, poseStack, multiBufferSource, shape.light, OverlayTexture.NO_OVERLAY);
        if (shape.blockState.getBlock() instanceof EntityBlock) {
            BlockEntityRenderDispatcher blockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher();
            BlockEntity blockEntity = blockEntityFor(shape);

            blockEntityRenderDispatcher.render(blockEntity, shape.getTransformer().getTickDelta(), poseStack, multiBufferSource);
        }

        poseStack.popPose();

        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    private BlockEntity blockEntityFor(BlockShape shape) {
        BlockEntity cached = blockEntities.get(shape);
        if (cached == null || cached.getBlockState() != shape.blockState) {
            cached = ((EntityBlock) shape.blockState.getBlock()).newBlockEntity(BlockPos.ZERO, shape.blockState);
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

        BakedModel bakedModel = dispatcher.getBlockModel(shape.blockState);

        for (Direction direction : Direction.values()) {
            for (BakedQuad bakedQuad : bakedModel.getQuads(shape.blockState, direction, mc.level.getRandom())) {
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

        shape.setIndexBuffer(indices.stream().mapToInt(i -> i).toArray());

    }

    public static List<Vec3> decodeQuad(BakedQuad quad) {
        List<Vec3> result = new ArrayList<>(4);

            int[] v = quad.getVertices();
            int stride = 8;
            int count = v.length / stride;
            for (int i = 0; i < count; i++) {
                int base = i * stride;
                float x = Float.intBitsToFloat(v[base]);
                float y = Float.intBitsToFloat(v[base + 1]);
                float z = Float.intBitsToFloat(v[base + 2]);
                result.add(new Vec3(x, y, z));
            }
        return result;
    }
}
