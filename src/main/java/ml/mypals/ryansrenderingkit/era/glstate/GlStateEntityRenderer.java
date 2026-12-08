package ml.mypals.ryansrenderingkit.era.glstate;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;
import net.minecraft.client.Minecraft;

public final class GlStateEntityRenderer implements EntityShapeRenderer {
    @Override
    public void draw(EntityShape shape, VertexBuilder builder) {
        GlStateVanillaDraw.begin(builder, shape, shape.light, true);
        Minecraft.getInstance().getEntityRenderDispatcher().render(shape.entity, 0, 0, 0,
                shape.entity.getPose().ordinal(), shape.getTransformer().getTickDelta(), false);
        GlStateVanillaDraw.end();
    }
}
