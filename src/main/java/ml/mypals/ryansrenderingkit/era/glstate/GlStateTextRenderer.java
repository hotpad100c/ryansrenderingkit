package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

import static ml.mypals.ryansrenderingkit.utils.Helpers.multiplyRGB;

public final class GlStateTextRenderer implements TextShapeRenderer {
    @Override
    public Component literal(String text) {
        return new TextComponent(text);
    }

    @Override
    public void draw(TextShape shape, VertexBuilder builder) {
        Font font = Minecraft.getInstance().font;
        float totalHeight = 0f;
        float[] lineHeights = new float[shape.contents.size()];
        for (int i = 0; i < shape.contents.size(); i++) {
            lineHeights[i] = font.wordWrapHeight(shape.contents.get(i), Integer.MAX_VALUE) * 1.25f;
            totalHeight += lineHeights[i];
        }

        GlStateVanillaDraw.begin(builder, shape, ml.mypals.ryansrenderingkit.utils.Compat.FULL_BRIGHT, false);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        float yOffset = -totalHeight / 2f;
        String[] renderMessages = shape.getRenderMessages();
        for (int i = 0; i < shape.contents.size(); i++) {
            String text = renderMessages[i];
            Color color = i < shape.colors.size() ? shape.colors.get(i) : shape.getBaseColor();
            float x = -font.width(text) / 2f;
            float top = yOffset;
            // Again with depth, like name tags, so water and clouds drawn later stay behind it.
            boolean again = shape.isSeeThrough() && color.getAlpha() == 255;
            if (shape.backgroundColor.getAlpha() > 0) {
                drawBackground(x - 1, yOffset - 1, x + font.width(text), yOffset + font.lineHeight - 1, shape.backgroundColor);
            }
            if (shape.outline) {
                drawOutlined(font, text, x, yOffset, color.getRGB(), multiplyRGB(color.getRGB(), 0.8f));
                if (again) {
                    GlStateManager.enableDepthTest();
                    drawOutlined(font, text, x, yOffset, color.getRGB(), multiplyRGB(color.getRGB(), 0.8f));
                    GlStateManager.disableDepthTest();
                }
            } else if (!shape.isSeeThrough() && (shape.shadow || shape.backgroundColor.getAlpha() > 0)) {
                if (shape.shadow) {
                    drawTowardCamera(1, () -> font.drawShadow(text, x, top, color.getRGB()));
                }
                if (!shape.shadow || color.getAlpha() == 255) {
                    drawTowardCamera(2, () -> font.draw(text, x, top, color.getRGB()));
                }
            } else {
                GlStateManager.translatef(0, 0, -0.001F);
                if (shape.shadow) {
                    font.drawShadow(text, x, yOffset, color.getRGB());
                } else {
                    font.draw(text, x, yOffset, color.getRGB());
                }
                if (again) {
                    GlStateManager.enableDepthTest();
                    font.draw(text, x, yOffset, color.getRGB());
                    GlStateManager.disableDepthTest();
                }
                GlStateManager.translatef(0, 0, 0.001F);
            }
            yOffset += lineHeights[i];
        }
        GlStateVanillaDraw.end();
    }

    // The camera is the origin, so scaling moves text closer without changing where it is on screen.
    private static void drawTowardCamera(int layers, Runnable draw) {
        float[] matrix = new float[16];
        GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, matrix);
        GlStateManager.pushMatrix();
        GL11.glLoadMatrixf(new Matrix4f().scaling(1 - 0.002F * layers).mul(new Matrix4f().set(matrix)).get(matrix));
        draw.run();
        GlStateManager.popMatrix();
    }

    // Font in 1.14 has no outline drawing; this draws the eight offset copies under the text, like 1.16.
    private static void drawOutlined(Font font, String text, float x, float y, int color, int outlineColor) {
        String outlineText = text.replaceAll("\u00a7[0-9a-fA-F]", "\u00a7r");
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                font.draw(outlineText, x + dx, y + dy, outlineColor);
            }
        }
        GlStateManager.translatef(0, 0, -0.001F);
        font.draw(text, x, y, color);
        GlStateManager.translatef(0, 0, 0.001F);
    }

    private static void drawBackground(float x0, float y0, float x1, float y1, Color color) {
        GlStateManager.disableTexture();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR);
        float r = color.getRed() / 255f, g = color.getGreen() / 255f, b = color.getBlue() / 255f, a = color.getAlpha() / 255f;
        buffer.vertex(x0, y0, 0).color(r, g, b, a).endVertex();
        buffer.vertex(x0, y1, 0).color(r, g, b, a).endVertex();
        buffer.vertex(x1, y1, 0).color(r, g, b, a).endVertex();
        buffer.vertex(x1, y0, 0).color(r, g, b, a).endVertex();
        Tesselator.getInstance().end();
        GlStateManager.enableTexture();
    }

    @Override
    public void orient(TextShape shape, PoseStack poseStack) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        float yaw = (float) Math.toRadians(camera.getYRot());
        float pitch = (float) Math.toRadians(camera.getXRot());
        switch (shape.billBoardMode) {
            case ALL -> poseStack.mulPose(GlStateShapes.cameraRotation());
            case FIXED -> rotateBillboard(poseStack, 0, 0);
            case VERTICAL -> rotateBillboard(poseStack, (float) Math.PI - yaw, 0);
            case HORIZONTAL -> rotateBillboard(poseStack, 0, -pitch);
        }
        poseStack.scale(-0.015625F, -0.015625F, 0.015625F);
    }

    // Same conversion as the legacy era: angles follow the 1.21+ camera, text is mirrored on X before 1.21.
    private static void rotateBillboard(PoseStack poseStack, float yRadians, float xRadians) {
        poseStack.mulPose(new Quaternionf().rotateY(yRadians - (float) Math.PI).rotateX(-xRadians));
    }
}
