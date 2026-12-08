package ml.mypals.ryansrenderingkit.era.glstate;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class GlStateBlockRenderer implements BlockShapeRenderer {

    // renderSingleBlock also draws chests and other animated block entities through their item renderer.
    @Override
    public void draw(BlockShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();
        GlStateVanillaDraw.begin(builder, shape, shape.light, true);
        mc.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        mc.getBlockRenderer().renderSingleBlock(shape.blockState, 1.0F);
        GlStateVanillaDraw.end();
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

    // 1.14 packs fewer ints per vertex than later versions, so the stride comes from the quad's length.
    private static List<Vec3> decodeQuad(BakedQuad quad) {
        List<Vec3> result = new ArrayList<>(4);
        int[] v = quad.getVertices();
        int stride = v.length / 4;
        for (int i = 0; i < 4; i++) {
            int base = i * stride;
            result.add(new Vec3(Float.intBitsToFloat(v[base]), Float.intBitsToFloat(v[base + 1]), Float.intBitsToFloat(v[base + 2])));
        }
        return result;
    }
}
