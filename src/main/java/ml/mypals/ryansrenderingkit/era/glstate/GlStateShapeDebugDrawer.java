package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ml.mypals.ryansrenderingkit.render.backend.ShapeDebugDrawer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.List;

import static ml.mypals.ryansrenderingkit.utils.Helpers.renderBillboardFrame;
import static ml.mypals.ryansrenderingkit.utils.Helpers.renderLineBox;

public final class GlStateShapeDebugDrawer implements ShapeDebugDrawer {
    // Debug info is drawn while a batch may still be building on the Tesselator's builder.
    private final BufferBuilder builder = new BufferBuilder(2048);
    private final BufferUploader uploader = new BufferUploader();

    @Override
    public boolean hitboxesShown(Minecraft mc) {
        return mc.getEntityRenderDispatcher().shouldRenderHitBoxes();
    }

    @Override
    public void draw(PoseStack matrixStack, Vec3[] pivots, List<Vec3> modelWorld) {
        builder.begin(GL11.GL_LINES, DefaultVertexFormat.POSITION_COLOR);
        VertexConsumer vertexConsumer = VertexConsumer.of(builder);
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float[][] pivotColors = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
        float[] pivotSizes = {0.15f, 0.1f, 0.05f};
        for (int i = 0; i < pivots.length; i++) {
            float[] c = pivotColors[i];
            renderLineBox(matrixStack, vertexConsumer, pivots[i].subtract(cameraPos), pivotSizes[i], c[0], c[1], c[2], 1);
        }

        for (Vec3 v : modelWorld) {
            double distanceTo = v.distanceTo(cameraPos);
            if (distanceTo < 30)
                renderBillboardFrame(matrixStack, vertexConsumer, v.subtract(cameraPos), (float) (distanceTo * 0.03), 1, 0, 1, 1);
        }
        boolean texture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        float lineWidth = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
        GlStateManager.disableTexture();
        GlStateManager.lineWidth(1.0F);
        builder.end();
        uploader.end(builder);
        GlStateManager.lineWidth(lineWidth);
        if (texture) {
            GlStateManager.enableTexture();
        }
    }
}
