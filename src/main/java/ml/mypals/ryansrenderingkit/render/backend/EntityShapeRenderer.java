package ml.mypals.ryansrenderingkit.render.backend;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;

public interface EntityShapeRenderer {
    void draw(EntityShape shape, VertexBuilder builder);
}
