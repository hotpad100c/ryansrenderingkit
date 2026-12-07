package ml.mypals.ryansrenderingkit.era.submit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ml.mypals.ryansrenderingkit.render.backend.ShapeDebugDrawer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;

import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.List;

import static ml.mypals.ryansrenderingkit.utils.Helpers.*;

public final class SubmitShapeDebugDrawer implements ShapeDebugDrawer {
    @Override
    public boolean hitboxesShown(Minecraft mc) {
        return
                        mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES)
                ;
    }

    @Override
    public void draw(PoseStack matrixStack, Vec3[] pivots, List<Vec3> modelWorld) {
        // Positions are worked out in world space with the same layers draw() applies, then each version
        // draws them in its own space: Gizmos take world coordinates, the older pose stack camera-relative ones.
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.mainCamera().position();
        float[][] pivotColors = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
        float[] pivotSizes = {0.15f, 0.1f, 0.05f};
        for (int i = 0; i < pivots.length; i++) {
            float[] c = pivotColors[i];
            renderLineBox(pivots[i], pivotSizes[i], c[0], c[1], c[2], 1);
        }

        for (Vec3 v : modelWorld) {
            double distanceTo = v.distanceTo(cameraPos);
            if (distanceTo < 30)
                Gizmos.point(v, Color.MAGENTA.getRGB(), 10);
        }
    }
}
