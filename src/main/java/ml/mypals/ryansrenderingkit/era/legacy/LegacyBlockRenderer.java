package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.legacy.mixin.BlockEntityAccessor;
import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;

public final class LegacyBlockRenderer implements BlockShapeRenderer {
    private final PoseStack poseStack = new PoseStack();
    private final Map<BlockShape, BlockEntity> blockEntities = new WeakHashMap<>();

    @Override
    public void draw(BlockShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();
        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
        MultiBufferSource multiBufferSource = mc.renderBuffers().bufferSource();

        RenderSystem.color4f((float) shape.getBaseColor().getRed() / 255,
                (float) shape.getBaseColor().getGreen() / 255,
                (float) shape.getBaseColor().getBlue() / 255,
                (float) shape.getBaseColor().getAlpha() / 255);
        poseStack.pushPose();
        poseStack.last().pose().multiply(convertToMojangIfNeeded(builder.getPositionMatrix()));

        dispatcher.renderSingleBlock(shape.blockState, poseStack, multiBufferSource, shape.light, OverlayTexture.NO_OVERLAY);
        if (shape.blockState.getBlock() instanceof EntityBlock) {
            BlockEntity blockEntity = blockEntityFor(shape, mc);
            if (blockEntity != null) {
                // renderItem, not render: render culls by distance from the block entity's (unset) position.
                BlockEntityRenderDispatcher.instance.renderItem(blockEntity, poseStack, multiBufferSource, shape.light, OverlayTexture.NO_OVERLAY);
            }
        }

        poseStack.popPose();
        RenderSystem.color4f(1, 1, 1, 1);
    }

    private BlockEntity blockEntityFor(BlockShape shape, Minecraft mc) {
        BlockEntity cached = blockEntities.get(shape);
        if (cached == null || cached.getBlockState() != shape.blockState) {
            cached = ((EntityBlock) shape.blockState.getBlock()).newBlockEntity(mc.level);
            if (cached == null) {
                return null;
            }
            ((BlockEntityAccessor) cached).ryansrenderingkit$setBlockState(shape.blockState);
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
        BakedModel bakedModel = mc.getBlockRenderer().getBlockModel(shape.blockState);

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
            result.add(new Vec3(Float.intBitsToFloat(v[base]), Float.intBitsToFloat(v[base + 1]), Float.intBitsToFloat(v[base + 2])));
        }
        return result;
    }
}
