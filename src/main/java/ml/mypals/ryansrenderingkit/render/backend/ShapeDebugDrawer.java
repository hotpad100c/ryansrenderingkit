package ml.mypals.ryansrenderingkit.render.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public interface ShapeDebugDrawer {
    boolean hitboxesShown(Minecraft mc);

    /** Draws a shape's world, local and matrix pivots and its world-space vertices. */
    void draw(PoseStack matrixStack, Vec3[] pivots, List<Vec3> modelWorld);
}
