package ml.mypals.ryansrenderingkit.shape;

import ml.mypals.ryansrenderingkit.builders.shapeBuilders.LineBuilder;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("deprecation")
class LegacyRenderingTypeTest {
    private static LineShape line(Shape.RenderingType type) {
        return new LineShape(type, t -> { }, Vec3.ZERO, new Vec3(1, 0, 0), Color.WHITE, 1, false);
    }

    @Test
    void deprecatedConstructorKeepsTheExactType() {
        for (Shape.RenderingType type : Shape.RenderingType.values()) {
            LineShape shape = line(type);
            assertEquals(type, shape.type);
            assertEquals(type.hint(), shape.renderHint());
        }
        assertTrue(line(Shape.RenderingType.IMMEDIATE).drawnAlone());
        assertFalse(line(Shape.RenderingType.BATCH).drawnAlone());
    }

    @Test
    void hintConstructorMapsToBatchOrBuffered() {
        LineShape dynamic = new LineShape(RenderHint.DYNAMIC, t -> { }, Vec3.ZERO, new Vec3(1, 0, 0), Color.WHITE, 1, false);
        LineShape stat = new LineShape(RenderHint.STATIC, t -> { }, Vec3.ZERO, new Vec3(1, 0, 0), Color.WHITE, 1, false);
        assertEquals(Shape.RenderingType.BATCH, dynamic.type);
        assertEquals(Shape.RenderingType.BUFFERED, stat.type);
        assertFalse(dynamic.drawnAlone());
    }

    @Test
    void deprecatedBuilderMethodKeepsTheExactType() {
        LineShape shape = new LineBuilder().start(Vec3.ZERO).end(new Vec3(1, 0, 0)).build(Shape.RenderingType.IMMEDIATE);
        assertEquals(Shape.RenderingType.IMMEDIATE, shape.type);
        assertEquals(Shape.RenderingType.BUFFERED, new LineBuilder().build(RenderHint.STATIC).type);
    }
}
