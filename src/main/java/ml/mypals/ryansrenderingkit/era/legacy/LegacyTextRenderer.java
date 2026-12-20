package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.utils.Compat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.TextComponent;
//? if >=1.16 {
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
//?} else {
/*import net.minecraft.network.chat.Component;
*///?}

import java.awt.Color;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;
import static ml.mypals.ryansrenderingkit.utils.Helpers.multiplyRGB;

public final class LegacyTextRenderer implements TextShapeRenderer {
    @Override
    public /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/ literal(String text) {
        return new TextComponent(text);
    }

    @Override
    public void draw(TextShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        Font font = mc.font;
        Matrix4f matrix = convertToMojangIfNeeded(builder.getPositionMatrix());
        float totalHeight = 0f;
        float[] lineHeights = new float[shape.contents.size()];

        for (int i = 0; i < shape.contents.size(); i++) {
            lineHeights[i] = font.wordWrapHeight(shape.contents.get(i), Integer.MAX_VALUE) * 1.25f;
            totalHeight += lineHeights[i];
        }

        float yOffset = -totalHeight / 2f;
        /*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/[] renderMessages = shape.getRenderMessages();
        for (int i = 0; i < shape.contents.size(); i++) {
            Color color = i < shape.colors.size() ? shape.colors.get(i) : shape.getBaseColor();
            float x = -font.width(renderMessages[i]) / 2f;
            float y = yOffset;
            if (shape.outline) {
                drawOutlined(font, renderMessages[i], x, y, color.getRGB(), multiplyRGB(color.getRGB(), 0.8f), matrix, bufferSource);
            } else {
                font.drawInBatch(renderMessages[i], x, y, color.getRGB(), shape.shadow, matrix, bufferSource,
                        shape.isSeeThrough(), shape.backgroundColor.getRGB(), Compat.FULL_BRIGHT);
            }
            yOffset += lineHeights[i];
        }
    }

    // Font.drawInBatch8xOutline arrived in 1.17; this draws the same eight offset copies under the text.
    private static void drawOutlined(Font font, /*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/ text, float x, float y, int color, int outlineColor,
                                     Matrix4f matrix, MultiBufferSource bufferSource) {
        //? if >=1.16 {
        TextColor styleColor = TextColor.fromRgb(outlineColor & 0xFFFFFF);
        FormattedCharSequence outlineText = sink -> text.accept((index, style, codePoint) ->
                sink.accept(index, style.withColor(styleColor), codePoint));
        //?} else {
        /*String outlineText = text.replaceAll("\u00a7[0-9a-fA-F]", "\u00a7r");
        *///?}
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                font.drawInBatch(outlineText, x + dx, y + dy, outlineColor, false, matrix, bufferSource, false, 0, Compat.FULL_BRIGHT);
            }
        }
        Matrix4f front = matrix.copy();
        front.translate(new Vector3f(0.0F, 0.0F, 0.001F));
        font.drawInBatch(text, x, y, color, false, front, bufferSource, false, 0, Compat.FULL_BRIGHT);
    }

    @Override
    public void orient(TextShape shape, PoseStack poseStack) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        float yaw = (float) Math.toRadians(camera.getYRot());
        float pitch = (float) Math.toRadians(camera.getXRot());
        switch (shape.billBoardMode) {
            case ALL -> Compat.rotate(poseStack, camera.rotation());
            case FIXED -> rotateBillboard(poseStack, 0, 0);
            case VERTICAL -> rotateBillboard(poseStack, (float) Math.PI - yaw, 0);
            case HORIZONTAL -> rotateBillboard(poseStack, 0, -pitch);
        }
        poseStack.scale(-0.015625F, -0.015625F, 0.015625F);
    }

    // Angles follow the 1.21+ camera, rotationYXZ(PI - yaw, -pitch, 0). Before 1.21 the camera used
    // rotationYXZ(-yaw, pitch, 0) and text is mirrored on X, so the same view needs these converted.
    private static void rotateBillboard(PoseStack poseStack, float yRadians, float xRadians) {
        yRadians -= (float) Math.PI;
        xRadians = -xRadians;
        Quaternion rotation = Vector3f.YP.rotation(yRadians);
        rotation.mul(Vector3f.XP.rotation(xRadians));
        Compat.rotate(poseStack, rotation);
    }
}
