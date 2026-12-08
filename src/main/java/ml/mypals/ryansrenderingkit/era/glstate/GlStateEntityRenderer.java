package ml.mypals.ryansrenderingkit.era.glstate;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.EntityShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;

// Entity shapes are not drawn on 1.14 yet (user's decision, 2026-12-08).
public final class GlStateEntityRenderer implements EntityShapeRenderer {
    @Override
    public void draw(EntityShape shape, VertexBuilder builder) {
    }
}
