package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.nio.FloatBuffer;

// 1.14's item, block and entity renderers draw straight into the current GL state: the shape's matrix
// goes onto the GL matrix stack and lighting, light map and colour are set around the call.
final class GlStateVanillaDraw {
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private GlStateVanillaDraw() {
    }

    static void begin(VertexBuilder builder, Shape shape, int light, boolean litModel) {
        GlStateManager.pushMatrix();
        MATRIX.clear();
        builder.getPositionMatrix().get(MATRIX);
        GL11.glMultMatrixf(MATRIX);

        Color color = shape.getBaseColor();
        GlStateManager.color4f(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        GlStateManager.enableTexture();
        GlStateManager.enableAlphaTest();
        GlStateManager.enableRescaleNormal();
        if (shape.isSeeThrough()) {
            GlStateManager.disableDepthTest();
        } else {
            GlStateManager.enableDepthTest();
        }
        if (litModel) {
            Lighting.turnOn();
        }
        Minecraft.getInstance().gameRenderer.turnOnLightLayer();
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, light & 0xFFFF, light >>> 16);
    }

    static void end() {
        Minecraft.getInstance().gameRenderer.turnOffLightLayer();
        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableDepthTest();
        GlStateManager.color4f(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}
