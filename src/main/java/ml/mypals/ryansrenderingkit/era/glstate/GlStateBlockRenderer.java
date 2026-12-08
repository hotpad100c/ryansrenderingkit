package ml.mypals.ryansrenderingkit.era.glstate;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.BlockShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;

// Block shapes are not drawn on 1.14 yet (user's decision, 2026-12-08).
public final class GlStateBlockRenderer implements BlockShapeRenderer {
    @Override
    public void draw(BlockShape shape, VertexBuilder builder) {
    }

    @Override
    public void buildGeometry(BlockShape shape) {
    }
}
