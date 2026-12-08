package ml.mypals.ryansrenderingkit.render;

import java.util.Arrays;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DepthOrderTest {
    private static LineShape at(double x) {
        return new LineShape(RenderHint.DYNAMIC, t -> { }, new Vec3(x, 0, 0), new Vec3(x, 1, 0), Color.WHITE, 1, false);
    }

    @Test
    void shapesAreOrderedFarthestFromTheCameraFirstNotFromTheWorldOrigin() {
        LineShape nearOrigin = at(1);
        LineShape nearCamera = at(99);
        LineShape middle = at(50);
        List<Shape> ordered = DepthOrder.farthestFirst(Arrays.asList(nearCamera, nearOrigin, middle), new Vec3(100, 0, 0));
        assertEquals(Arrays.asList(nearOrigin, middle, nearCamera), ordered);
    }
}
