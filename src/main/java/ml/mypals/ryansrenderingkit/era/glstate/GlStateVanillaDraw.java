package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.Color;
import java.nio.FloatBuffer;

// 1.14's item, block and entity renderers draw straight into the current GL state: the shape's matrix
// goes onto the GL matrix stack and lighting, light map and colour are set around the call.
final class GlStateVanillaDraw {
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private static final float[] LIGHTMAP_COORDS = new float[4];
    private static boolean depthTest;
    private static boolean texture;
    private static boolean alphaTest;
    private static boolean rescaleNormal;
    private static boolean lighting;
    private static boolean light0;
    private static boolean light1;
    private static boolean colorMaterial;
    private static boolean lightmap;
    private static int shadeModel;

    private GlStateVanillaDraw() {
    }

    static void begin(VertexBuilder builder, Shape shape, int light, boolean litModel) {
        depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        texture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        alphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        rescaleNormal = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
        lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        light0 = GL11.glIsEnabled(GL11.GL_LIGHT0);
        light1 = GL11.glIsEnabled(GL11.GL_LIGHT1);
        colorMaterial = GL11.glIsEnabled(GL11.GL_COLOR_MATERIAL);
        shadeModel = GL11.glGetInteger(GL11.GL_SHADE_MODEL);
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        lightmap = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        GL11.glGetFloatv(GL11.GL_CURRENT_TEXTURE_COORDS, LIGHTMAP_COORDS);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);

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
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        set(lightmap, GlStateManager::enableTexture, GlStateManager::disableTexture);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, LIGHTMAP_COORDS[0], LIGHTMAP_COORDS[1]);
        set(lighting, GlStateManager::enableLighting, GlStateManager::disableLighting);
        set(light0, () -> GlStateManager.enableLight(0), () -> GlStateManager.disableLight(0));
        set(light1, () -> GlStateManager.enableLight(1), () -> GlStateManager.disableLight(1));
        set(colorMaterial, GlStateManager::enableColorMaterial, GlStateManager::disableColorMaterial);
        set(rescaleNormal, GlStateManager::enableRescaleNormal, GlStateManager::disableRescaleNormal);
        set(texture, GlStateManager::enableTexture, GlStateManager::disableTexture);
        set(alphaTest, GlStateManager::enableAlphaTest, GlStateManager::disableAlphaTest);
        set(depthTest, GlStateManager::enableDepthTest, GlStateManager::disableDepthTest);
        GlStateManager.shadeModel(shadeModel);
        GlStateManager.color4f(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    private static void set(boolean on, Runnable enable, Runnable disable) {
        (on ? enable : disable).run();
    }
}
