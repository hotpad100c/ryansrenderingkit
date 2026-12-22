package ml.mypals.ryansrenderingkit.era.submit;

import ml.mypals.ryansrenderingkit.utils.Compat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if >=26.2 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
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
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.utils.Helpers.convertToMojangIfNeeded;
import ml.mypals.ryansrenderingkit.render.backend.TextShapeRenderer;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import static ml.mypals.ryansrenderingkit.utils.Helpers.multiplyRGB;

public final class SubmitTextRenderer implements TextShapeRenderer {
    @Override
    public MutableComponent literal(String text) {
        return Component.literal(text);
    }

    @Override
    public void draw(TextShape shape, VertexBuilder builder) {

        Minecraft mc = Minecraft.getInstance();
        //? if <26.2 {
        /*MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        *///?} else {
        SubmitNodeStorage own = SubmitFrame.collector() == null ? new SubmitNodeStorage() : null;
        SubmitNodeCollector submitNodeStorage = own != null ? own : SubmitFrame.collector();
        PoseStack textPoseStack = new PoseStack();
        textPoseStack.mulPose(builder.getPositionMatrix());
        //?}
        Font font = mc.font;
        float totalHeight = 0f;
        float[] lineHeights = new float[shape.contents.size()];

        for (int i = 0; i < shape.contents.size(); i++) {
            String line = shape.contents.get(i);
            int wrappedHeight = font.wordWrapHeight(
                    FormattedText.of(line)
                    , Integer.MAX_VALUE);
            lineHeights[i] = wrappedHeight * 1.25f;
            totalHeight += lineHeights[i];
        }

        float yOffset = -totalHeight / 2f;

        FormattedCharSequence[] renderMessages = shape.getRenderMessages();
        for (int i = 0; i < shape.contents.size(); i++) {
            Color color = i < shape.colors.size() ? shape.colors.get(i) : shape.getBaseColor();

            float x = -font.width(renderMessages[i]) / 2f;
            float y = yOffset;
            if (shape.outline) {
                //? if >=26.2 {
                submitNodeStorage.submitText(textPoseStack, x, y, renderMessages[i], false,
                        Font.DisplayMode.POLYGON_OFFSET,
                        LightCoordsUtil.FULL_BRIGHT,
                        color.getRGB(),
                        0,
                        multiplyRGB(color.getRGB(), 0.8f)
                );
                //?} else {
                /*font.drawInBatch8xOutline(renderMessages[i], x, y,
                        color.getRGB(),
                        multiplyRGB(color.getRGB(), 0.8f),
                        convertToMojangIfNeeded(builder.getPositionMatrix()),
                        bufferSource, LightCoordsUtil.FULL_BRIGHT);
                *///?}
            } else {
                //? if >=26.2 {
                // 26.2 draws translucent fills after the texts of the same order.
                submitNodeStorage/*? if <26.3 {*//*.order(shape.isSeeThrough() ? 1 : 0)*//*?}*/.submitText(textPoseStack, x, y, renderMessages[i], shape.shadow,
                        shape.isSeeThrough() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET,
                        LightCoordsUtil.FULL_BRIGHT,
                        color.getRGB(),
                        shape.backgroundColor.getRGB(),
                        0
                );
                //? if <26.3 {
                /*if (shape.isSeeThrough() && color.getAlpha() == 255) {
                    // Again with depth, like name tags, so water and clouds drawn later stay behind it.
                    submitNodeStorage.order(1).submitText(textPoseStack, x, y, renderMessages[i], false,
                            Font.DisplayMode.POLYGON_OFFSET, LightCoordsUtil.FULL_BRIGHT, color.getRGB(), 0, 0);
                }
                *///?}
                //?} else if >1.18.2 {
                /*if (!shape.isSeeThrough() && (shape.shadow || shape.backgroundColor.getAlpha() > 0)) {
                    drawLayers(font, renderMessages[i], x, y, color.getRGB(), shape.shadow, shape.backgroundColor.getRGB(),
                            convertToMojangIfNeeded(builder.getPositionMatrix()), bufferSource);
                    yOffset += lineHeights[i];
                    continue;
                }
                font.drawInBatch(
                        renderMessages[i],
                        x, y,
                        color.getRGB(),
                        shape.shadow,
                        convertToMojangIfNeeded(builder.getPositionMatrix()),
                        bufferSource,
                        shape.isSeeThrough() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET,
                        shape.backgroundColor.getRGB(),
                        LightCoordsUtil.FULL_BRIGHT
                );
                if (shape.isSeeThrough() && color.getAlpha() == 255) {
                    // Again with depth, like name tags, so water and clouds drawn later stay behind it.
                    font.drawInBatch(renderMessages[i], x, y, color.getRGB(), false,
                            convertToMojangIfNeeded(builder.getPositionMatrix()), bufferSource,
                            Font.DisplayMode.POLYGON_OFFSET, 0, LightCoordsUtil.FULL_BRIGHT);
                }
                *///?}
            }

            yOffset += lineHeights[i];
        }
        //? if >=26.2 {
        if (own != null) {
            Helpers.renderFeatures(mc, own);
        }
        //?}
    }

    //? if <26.2 {
    /*// Font's own depth gaps are too small for world text far away: layer the text here.
    private static void drawLayers(Font font, FormattedCharSequence text, float x, float y, int rgb, boolean shadow, int background,
                                   Matrix4f matrix, MultiBufferSource bufferSource) {
        if (background >>> 24 != 0) {
            // only the background: the text shader discards glyphs this transparent, and Font would make alpha 0 opaque
            font.drawInBatch(text, x, y, 0x04000000, false, matrix, bufferSource,
                    Font.DisplayMode.POLYGON_OFFSET, background, LightCoordsUtil.FULL_BRIGHT);
        }
        if (shadow) {
            font.drawInBatch(text, x, y, rgb, true, towardCamera(matrix, 1), bufferSource,
                    Font.DisplayMode.POLYGON_OFFSET, 0, LightCoordsUtil.FULL_BRIGHT);
            if (rgb >>> 24 != 255) {
                return;
            }
        }
        font.drawInBatch(text, x, y, rgb, false, towardCamera(matrix, 2), bufferSource,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightCoordsUtil.FULL_BRIGHT);
    }

    // The camera is the origin, so scaling moves text closer without changing where it is on screen.
    private static Matrix4f towardCamera(Matrix4f matrix, int layers) {
        return new Matrix4f().scaling(1 - 0.002f * layers).mul(matrix);
    }
    *///?}

    @Override
    public void orient(TextShape shape, PoseStack poseStack) {

        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();

        float yaw = (float) Math.toRadians(camera .yRot());
        float pitch = (float) Math.toRadians(camera .xRot());
        switch (shape.billBoardMode) {
            case ALL -> Compat.rotate(poseStack, camera.rotation());
            case FIXED -> rotateBillboard(poseStack, 0, 0);
            case VERTICAL -> rotateBillboard(poseStack, (float) Math.PI - yaw, 0);
            case HORIZONTAL -> rotateBillboard(poseStack, 0, -pitch);
        }
        poseStack.scale(0.015625F, -0.015625F, 0.015625F);
    }

    // Angles follow the 1.21+ camera, rotationYXZ(PI - yaw, -pitch, 0). Before 1.21 the camera used
    // rotationYXZ(-yaw, pitch, 0) and text is mirrored on X, so the same view needs these converted.
    private static void rotateBillboard(PoseStack poseStack, float yRadians, float xRadians) {
        Compat.rotate(poseStack, new Quaternionf().rotationYXZ(yRadians, xRadians, 0));
    }}
