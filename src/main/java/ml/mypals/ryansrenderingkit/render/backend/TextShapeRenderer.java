package ml.mypals.ryansrenderingkit.render.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
//? if >=1.16 {
import net.minecraft.network.chat.MutableComponent;
//?} else {
/*import net.minecraft.network.chat.Component;
*///?}

public interface TextShapeRenderer {
    /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/ literal(String text);

    void draw(TextShape shape, VertexBuilder builder);

    void orient(TextShape shape, PoseStack poseStack);
}
