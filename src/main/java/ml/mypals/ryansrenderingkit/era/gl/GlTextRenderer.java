package ml.mypals.ryansrenderingkit.era.gl;

import ml.mypals.ryansrenderingkit.utils.Compat;
import ml.mypals.ryansrenderingkit.era.gl.mixin.FontInvoker;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.FormattedText;
import org.joml.*;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import ml.mypals.ryansrenderingkit.utils.Helpers;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import static ml.mypals.ryansrenderingkit.utils.Helpers.multiplyRGB;

public final class GlTextRenderer implements TextShapeRenderer {
    @Override
    public MutableComponent literal(String text) {
        return /*? if >1.18.2 {*/Component.literal/*?} else {*//*(MutableComponent)Component.nullToEmpty*//*?}*/(text);
    }

    @Override
    public void draw(TextShape shape, VertexBuilder builder) {

        Minecraft mc = Minecraft.getInstance();
        if (!shape.isSeeThrough() || shape.outline) {
            drawLines(shape, builder, mc.font, mc.renderBuffers().bufferSource(), false, shape.shadow, shape.backgroundColor.getRGB());
            return;
        }
        // Vanilla's see-through text type keeps whatever depth test is on, so it is drawn here with the test off.
        boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        RenderSystem.disableDepthTest();
        try {
            // Borrowed: a BufferBuilder of our own could never be freed before 1.20.5.
            BufferBuilder tesselator = Tesselator.getInstance().getBuilder();
            //? if <=1.18.2 {
            /*if (tesselator.building()) {
                tesselator.end();
                tesselator.popNextBuffer();
            }
            *///?}
            MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(tesselator);
            boolean shadow = shape.shadow;
            int background = shape.backgroundColor.getRGB();
            //? if >1.18.2 && <=1.21.1 {
            /*// These versions sort see-through glyphs by distance, which can put a shadow over its text.
            if (shadow) {
                drawShadows(shape, builder, mc.font, bufferSource, background);
                bufferSource.endBatch();
                shadow = false;
                background = 0;
            }
            *///?}
            drawLines(shape, builder, mc.font, bufferSource, true, shadow, background);
            bufferSource.endBatch();
            // Again with depth, like name tags, so water and clouds drawn later stay behind it.
            drawLines(shape, builder, mc.font, bufferSource, false, false, 0);
            bufferSource.endBatch();
        } finally {
            if (depthTest) {
                RenderSystem.enableDepthTest();
            }
        }
    }

    private static void drawLines(TextShape shape, VertexBuilder builder, Font font, MultiBufferSource.BufferSource bufferSource,
                                  boolean seeThrough, boolean shadow, int background) {
        float[] lineTops = lineTops(shape, font);
        FormattedCharSequence[] renderMessages = shape.getRenderMessages();
        for (int i = 0; i < shape.contents.size(); i++) {
            Color color = i < shape.colors.size() ? shape.colors.get(i) : shape.getBaseColor();

            float x = -font.width(renderMessages[i]) / 2f;
            float y = lineTops[i];
            boolean secondPass = shape.isSeeThrough() && !shape.outline && !seeThrough;
            if (secondPass && color.getAlpha() < 255) {
                continue;
            }
            if (!shape.isSeeThrough() && !shape.outline && (shadow || background >>> 24 != 0)) {
                drawLayers(font, renderMessages[i], x, y, color.getRGB(), shadow, background,
                        builder.getPositionMatrix(), bufferSource);
                continue;
            }
            if (shape.outline) {
                font.drawInBatch8xOutline(renderMessages[i], x, y,
                        color.getRGB(),
                        multiplyRGB(color.getRGB(), 0.8f),
                        convertToMojangIfNeeded(builder.getPositionMatrix()),
                        bufferSource, Compat.FULL_BRIGHT);
            } else {
                //? if >1.18.2 {
                /*font.drawInBatch(
                        renderMessages[i],
                        x, y,
                        color.getRGB(),
                        shadow,
                        convertToMojangIfNeeded(builder.getPositionMatrix()),
                        bufferSource,
                        seeThrough ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET,
                        background,
                        Compat.FULL_BRIGHT
                );
                *///?} else {
                /*font.drawInBatch(
                        renderMessages[i],
                        x, y,
                        color.getRGB(),
                        shadow,
                        convertToMojangIfNeeded(builder.getPositionMatrix()),
                        bufferSource,
                        seeThrough,
                        background,
                        Compat.FULL_BRIGHT
                );
                *///?}
            }
        }
    }

    //? if >1.18.2 && <=1.21.1 {
    /*private static void drawShadows(TextShape shape, VertexBuilder builder, Font font, MultiBufferSource.BufferSource bufferSource, int background) {
        float[] lineTops = lineTops(shape, font);
        FormattedCharSequence[] renderMessages = shape.getRenderMessages();
        for (int i = 0; i < shape.contents.size(); i++) {
            int rgb = (i < shape.colors.size() ? shape.colors.get(i) : shape.getBaseColor()).getRGB();
            // as Font does: an alpha this low counts as opaque
            ((FontInvoker) font).ryansrenderingkit$renderText(renderMessages[i], -font.width(renderMessages[i]) / 2f, lineTops[i],
                    (rgb & 0xFC000000) == 0 ? rgb | 0xFF000000 : rgb, true, convertToMojangIfNeeded(builder.getPositionMatrix()),
                    bufferSource, Font.DisplayMode.SEE_THROUGH, background, Compat.FULL_BRIGHT);
        }
    }
    *///?}

    //? if >1.18.2 && <=1.21.1 {
    /*// Font's own depth offsets suit the GUI and can put the shadow or background over world text.
    private static void drawLayers(Font font, FormattedCharSequence text, float x, float y, int rgb, boolean shadow, int background,
                                   Matrix4f matrix, MultiBufferSource bufferSource) {
        FontInvoker invoker = (FontInvoker) font;
        // as Font does: an alpha this low counts as opaque
        int color = (rgb & 0xFC000000) == 0 ? rgb | 0xFF000000 : rgb;
        if (background >>> 24 != 0) {
            // only the background: the text shader discards fully transparent glyphs
            invoker.ryansrenderingkit$renderText(text, x, y, 0, false, matrix,
                    bufferSource, Font.DisplayMode.POLYGON_OFFSET, background, Compat.FULL_BRIGHT);
        }
        if (shadow) {
            invoker.ryansrenderingkit$renderText(text, x, y, color, true, towardCamera(matrix, 1),
                    bufferSource, Font.DisplayMode.POLYGON_OFFSET, 0, Compat.FULL_BRIGHT);
        }
        invoker.ryansrenderingkit$renderText(text, x, y, color, false, towardCamera(matrix, 2),
                bufferSource, Font.DisplayMode.POLYGON_OFFSET, 0, Compat.FULL_BRIGHT);
    }
    *///?} else {
    /*// Font's own depth gaps are too small for world text far away: layer the text here.
    private static void drawLayers(Font font, FormattedCharSequence text, float x, float y, int rgb, boolean shadow, int background,
                                   Matrix4f matrix, MultiBufferSource bufferSource) {
        if (background >>> 24 != 0) {
            // only the background: the text shader discards glyphs this transparent, and Font would make alpha 0 opaque
            font.drawInBatch(text, x, y, 0x04000000, false, convertToMojangIfNeeded(matrix), bufferSource,
                    false, background, Compat.FULL_BRIGHT);
        }
        if (shadow) {
            font.drawInBatch(text, x, y, rgb, true, convertToMojangIfNeeded(towardCamera(matrix, 1)), bufferSource,
                    false, 0, Compat.FULL_BRIGHT);
            if (rgb >>> 24 != 255) {
                return;
            }
        }
        font.drawInBatch(text, x, y, rgb, false, convertToMojangIfNeeded(towardCamera(matrix, 2)), bufferSource,
                false, 0, Compat.FULL_BRIGHT);
    }
    *///?}

    // The camera is the origin, so scaling moves text closer without changing where it is on screen.
    private static Matrix4f towardCamera(Matrix4f matrix, int layers) {
        return new Matrix4f().scaling(1 - 0.002f * layers).mul(matrix);
    }

    private static float[] lineTops(TextShape shape, Font font) {
        float[] tops = new float[shape.contents.size()];
        float height = 0f;
        for (int i = 0; i < tops.length; i++) {
            tops[i] = height;
            height += font.wordWrapHeight(shape.contents.get(i), Integer.MAX_VALUE) * 1.25f;
        }
        for (int i = 0; i < tops.length; i++) {
            tops[i] -= height / 2f;
        }
        return tops;
    }

    @Override
    public void orient(TextShape shape, PoseStack poseStack) {

        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();

        float yaw = (float) Math.toRadians(camera .getYRot());
        float pitch = (float) Math.toRadians(camera .getXRot());
        switch (shape.billBoardMode) {
            case ALL -> Compat.rotate(poseStack, camera.rotation());
            case FIXED -> rotateBillboard(poseStack, 0, 0);
            case VERTICAL -> rotateBillboard(poseStack, (float) Math.PI - yaw, 0);
            case HORIZONTAL -> rotateBillboard(poseStack, 0, -pitch);
        }
        poseStack.scale(- 0.015625F, -0.015625F, 0.015625F);
    }

    // Angles follow the 1.21+ camera, rotationYXZ(PI - yaw, -pitch, 0). Before 1.21 the camera used
    // rotationYXZ(-yaw, pitch, 0) and text is mirrored on X, so the same view needs these converted.
    private static void rotateBillboard(PoseStack poseStack, float yRadians, float xRadians) {
        yRadians -= (float) Math.PI;
        xRadians = -xRadians;
        //? if >1.18.2 {
        Compat.rotate(poseStack, new Quaternionf().rotationYXZ(yRadians, xRadians, 0));
        //?} else {
        /*com.mojang.math.Quaternion rotation = com.mojang.math.Vector3f.YP.rotation(yRadians);
        rotation.mul(com.mojang.math.Vector3f.XP.rotation(xRadians));
        Compat.rotate(poseStack, rotation);
        *///?}
    }}
