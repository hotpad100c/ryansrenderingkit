package ml.mypals.ryansrenderingkit.shape.box;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxShapeTest {
    private static BoxFaceShape box(Vec3 min, Vec3 max) {
        return new BoxFaceShape(Shape.RenderingType.BATCH, t -> { }, min, max, Color.WHITE, false,
                BoxShape.BoxConstructionType.CORNERS);
    }

    @Test
    void forceSetMinMovesTheMinimumCornerAndKeepsTheMaximum() {
        BoxFaceShape box = box(new Vec3(0, 0, 0), new Vec3(4, 4, 4));
        box.forceSetMin(new Vec3(-2, 1, 0));
        assertEquals(new Vec3(-2, 1, 0), box.getMin());
        assertEquals(new Vec3(4, 4, 4), box.getMax());
    }

    @Test
    void faceVerticesSurroundTheLocalOriginNotThePivot() {
        BoxFaceShape box = box(new Vec3(10, 20, 30), new Vec3(12, 24, 36));
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (Vec3 v : box.getModelVertexes()) {
            minX = Math.min(minX, v.x);
            maxX = Math.max(maxX, v.x);
            minY = Math.min(minY, v.y);
            maxY = Math.max(maxY, v.y);
        }
        assertEquals(-1, minX, 1e-9);
        assertEquals(1, maxX, 1e-9);
        assertEquals(-2, minY, 1e-9);
        assertEquals(2, maxY, 1e-9);
    }

    @Test
    void geometryReachesTheTargetSizeOnceASizeAnimationSettles() {
        BoxFaceShape box = box(new Vec3(-1, -1, -1), new Vec3(1, 1, 1));
        box.setMax(new Vec3(3, 3, 3));
        box.beforeDraw(new PoseStack(), 0.5f, false);
        box.syncLastToTarget();
        box.beforeDraw(new PoseStack(), 0.5f, false);

        double maxX = -Double.MAX_VALUE;
        for (Vec3 v : box.getModelVertexes()) {
            maxX = Math.max(maxX, v.x);
        }
        assertEquals(2, maxX, 1e-9);
    }
}
