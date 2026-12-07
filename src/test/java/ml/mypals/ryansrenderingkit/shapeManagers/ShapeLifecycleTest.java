package ml.mypals.ryansrenderingkit.shapeManagers;

import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.box.BoxShape;
import ml.mypals.ryansrenderingkit.shape.box.WireframedBoxShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.utils.Compat;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeLifecycleTest {
    @BeforeAll
    static void init() {
        BuilderManagers.init();
        ShapeManagers.init();
        ShapeRegistry.registerDefaults();
    }

    @BeforeEach
    void clear() {
        ShapeRegistry.removeAll(Compat.id("test", ""));
    }

    private static LineShape line(boolean seeThrough) {
        return new LineShape(Shape.RenderingType.BATCH, t -> { }, Vec3.ZERO, new Vec3(1, 0, 0), Color.WHITE, 1, seeThrough);
    }

    private static int count(Identifier id) {
        int n = 0;
        for (ShapeManager manager : ShapeManagers.managers) {
            for (ShapeManager.ShapeGroup group : new ShapeManager.ShapeGroup[]{manager.immediateShapeGroup, manager.batchShapeGroup, manager.bufferedShapeGroup}) {
                if (group.normalShapeMap.containsKey(id)) n++;
                if (group.seeThroughShapeMap.containsKey(id)) n++;
            }
        }
        return n;
    }

    private static void endFrame() {
        ShapeManagers.managers.forEach(ShapeManager::clearTempAfterRender);
        ShapeManagers.emptyManagers.forEach(EmptyShapeManager::clearTempAfterRender);
    }

    @Test
    void addingAgainUnderTheSameIdReplacesTheOldShape() {
        Identifier id = Compat.id("test", "same");
        ShapeRegistry.add(id, line(false));
        LineShape second = line(true);
        ShapeRegistry.add(id, second);
        assertEquals(1, count(id));
        assertSame(second, ShapeManagers.LINES_SHAPE_MANAGER.batchShapeGroup.seeThroughShapeMap.get(id));
    }

    @Test
    void disabledTransientShapesAreRemovedAfterTheFrame() {
        LineShape shape = line(false);
        shape.disable();
        Identifier id = ShapeRegistry.addTransient(shape).id();
        assertEquals(1, count(id));
        endFrame();
        assertEquals(0, count(id));
    }

    @Test
    void transientWireframedBoxPartsGetIdsAndAreRemovedAfterTheFrame() {
        WireframedBoxShape box = new WireframedBoxShape(Shape.RenderingType.BATCH, t -> { }, Vec3.ZERO, new Vec3(1, 1, 1),
                Color.WHITE, Color.BLACK, 1, false, false, BoxShape.BoxConstructionType.CORNERS);
        Identifier id = ShapeRegistry.addTransient(box).id();
        Identifier face = Compat.id(id.getNamespace(), id.getPath() + "/face");
        Identifier wireframe = Compat.id(id.getNamespace(), id.getPath() + "/wireframe");
        assertEquals(1, count(face));
        assertEquals(1, count(wireframe));
        endFrame();
        assertEquals(0, count(face));
        assertEquals(0, count(wireframe));
    }

    @Test
    void removingByRootKeepsSiblingsThatOnlyShareAPrefix() {
        ShapeRegistry.add(Compat.id("test", "foo/a"), line(false));
        ShapeRegistry.add(Compat.id("test", "foobar"), line(false));
        ShapeRegistry.removeAll(Compat.id("test", "foo"));
        assertEquals(0, count(Compat.id("test", "foo/a")));
        assertEquals(1, count(Compat.id("test", "foobar")));
    }

    @Test
    void discardingAShapeWithAnIdDoesNotThrow() {
        LineShape shape = line(false);
        ShapeRegistry.add(Compat.id("test", "discard"), shape);
        assertDoesNotThrow(shape::discard);
        assertFalse(count(Compat.id("test", "discard")) > 0);
        assertTrue(shape.getChildren().isEmpty());
    }
}
