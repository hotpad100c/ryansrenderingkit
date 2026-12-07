package ml.mypals.ryansrenderingkit.render.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import net.minecraft.network.chat.MutableComponent;

public interface TextShapeRenderer {
    MutableComponent literal(String text);

    void draw(TextShape shape, VertexBuilder builder);

    void orient(TextShape shape, PoseStack poseStack);
}
