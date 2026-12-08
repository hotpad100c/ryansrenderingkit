package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

// Text shapes are not drawn on 1.14 yet (user's decision, 2026-12-08); chat messages still use literal().
public final class GlStateTextRenderer implements TextShapeRenderer {
    @Override
    public Component literal(String text) {
        return new TextComponent(text);
    }

    @Override
    public void draw(TextShape shape, VertexBuilder builder) {
    }

    @Override
    public void orient(TextShape shape, PoseStack poseStack) {
    }
}
