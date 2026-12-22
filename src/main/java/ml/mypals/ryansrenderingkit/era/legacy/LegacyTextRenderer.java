package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.legacy.mixin.FontInvoker;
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

import org.lwjgl.opengl.GL11;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;
import static ml.mypals.ryansrenderingkit.utils.Helpers.multiplyRGB;

public final class LegacyTextRenderer implements TextShapeRenderer {
    private static final float TEXT_OVER_SHADOW = 0.002F;
    private MultiBufferSource.BufferSource seeThroughBuffer;

    @Override
    public /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/ literal(String text) {
        return new TextComponent(text);
    }

    @Override
    public void draw(TextShape shape, VertexBuilder builder) {
        boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        try {
            drawLines(shape, builder);
        } finally {
            if (depthTest) {
                RenderSystem.enableDepthTest();
            } else {
                RenderSystem.disableDepthTest();
            }
        }
    }

    private void drawLines(TextShape shape, VertexBuilder builder) {
        Minecraft mc = Minecraft.getInstance();
        boolean seeThrough = shape.isSeeThrough();
        // Vanilla's see-through text type keeps whatever depth test is on and writes no depth: flush it here with
        // the test off, shadow first, then draw again with depth like name tags so later clouds stay behind it.
        if (seeThrough && seeThroughBuffer == null) {
            seeThroughBuffer = MultiBufferSource.immediate(new BufferBuilder(256));
        }
        MultiBufferSource.BufferSource bufferSource = seeThrough ? seeThroughBuffer : mc.renderBuffers().bufferSource();
        Font font = mc.font;
        Matrix4f matrix = convertToMojangIfNeeded(builder.getPositionMatrix());
        Matrix4f front = towardCamera(matrix, 1);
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
            int rgb = color.getRGB();
            float x = -font.width(renderMessages[i]) / 2f;
            float y = yOffset;
            yOffset += lineHeights[i];
            if (shape.outline) {
                drawOutlined(font, renderMessages[i], x, y, rgb, multiplyRGB(rgb, 0.8f), matrix, bufferSource);
                continue;
            }
            int background = shape.backgroundColor.getRGB();
            if (seeThrough) {
                // Off before drawing too: a change of glyph page flushes the earlier glyphs.
                RenderSystem.disableDepthTest();
                if (shape.shadow) {
                    drawShadow(font, renderMessages[i], x, y, rgb, matrix, bufferSource, true);
                    bufferSource.endBatch();
                }
                font.drawInBatch(renderMessages[i], x, y, rgb, false, front, bufferSource, true, background, Compat.FULL_BRIGHT);
                bufferSource.endBatch();
                RenderSystem.enableDepthTest();
                background = 0;
            }
            boolean layered = background >>> 24 != 0;
            if (layered) {
                // only the background: glyphs this transparent are discarded, and Font would make alpha 0 opaque
                font.drawInBatch(renderMessages[i], x, y, 0x04000000, false, matrix, bufferSource, false, background, Compat.FULL_BRIGHT);
            }
            if (shape.shadow) {
                drawShadow(font, renderMessages[i], x, y, rgb, layered ? front : matrix, bufferSource, false);
            }
            font.drawInBatch(renderMessages[i], x, y, rgb, false, layered ? towardCamera(matrix, 2) : front, bufferSource, false, 0, Compat.FULL_BRIGHT);
            if (seeThrough) {
                bufferSource.endBatch();
            }
        }
    }

    // Font's own shadow offset assumes GUI depth and ends up in front of world text: draw the shadow ourselves
    // and move the text toward the camera, which is +z here since Matrix4f.translate works in camera space.
    private static Matrix4f towardCamera(Matrix4f matrix, int layers) {
        Vector4f origin = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
        origin.transform(matrix);
        Matrix4f front = matrix.copy();
        front.translate(new Vector3f(0.0F, 0.0F, Math.max(0.01F, Math.abs(origin.z())) * TEXT_OVER_SHADOW * layers));
        return front;
    }

    private static void drawShadow(Font font, /*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/ text, float x, float y, int rgb,
                                   Matrix4f matrix, MultiBufferSource bufferSource, boolean seeThrough) {
        ((FontInvoker) font).ryansrenderingkit$renderText(text, x, y, (rgb & 0xFC000000) == 0 ? rgb | 0xFF000000 : rgb,
                true, matrix, bufferSource, seeThrough, 0, Compat.FULL_BRIGHT);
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
