package ml.mypals.ryansrenderingkit.render.backend;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;

public interface ItemShapeRenderer {
    void draw(ItemShape shape, VertexBuilder builder);
}
