package ml.mypals.ryansrenderingkit.render.backend;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;

public interface BlockShapeRenderer {
    void draw(BlockShape shape, VertexBuilder builder);

    /** Fills the shape's modelVertexes and indexBuffer from its block model. */
    void buildGeometry(BlockShape shape);
}
