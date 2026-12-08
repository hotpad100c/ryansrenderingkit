package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GlStateManager;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.ItemShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;
import net.minecraft.client.Minecraft;

public final class GlStateItemRenderer implements ItemShapeRenderer {
    private static final float ITEM_ENTITY_HEIGHT = 0.25F;

    @Override
    public void draw(ItemShape shape, VertexBuilder builder) {
        GlStateVanillaDraw.begin(builder, shape, shape.light, true);
        GlStateManager.translatef(0, -(ITEM_ENTITY_HEIGHT / 16), 0);
        Minecraft.getInstance().getItemRenderer().renderStatic(shape.item, shape.itemDisplayContext);
        GlStateVanillaDraw.end();
    }
}
