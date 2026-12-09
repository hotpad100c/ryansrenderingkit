package ml.mypals.ryansrenderingkit.shapeManagers;

import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.utils.Compat;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaticRefreshTest {
    @BeforeAll
    static void init() {
        BuilderManagers.init();
        ShapeManagers.init();
        ShapeRegistry.registerDefaults();
    }

    @BeforeEach
    void clear() {
        ShapeRegistry.removeAll(Compat.id("test", ""));
        regions().applyRefreshes();
    }

    private static BufferedRegions regions() {
        return ShapeManagers.LINES_SHAPE_MANAGER.bufferedRegions();
    }

    private static LineShape staticLine(Vec3 at) {
        return new LineShape(RenderHint.STATIC, t -> { }, at, at.add(1, 0, 0), Color.WHITE, 1, false);
    }

    private static Identifier add(String path, LineShape shape) {
        return ShapeRegistry.add(Compat.id("test", path), shape).id();
    }

    @Test
    void movedShapeLandsInItsNewRegionAndTheEmptyOldRegionIsDropped() {
        LineShape shape = staticLine(Vec3.ZERO);
        Identifier id = add("moved", shape);
        regions().applyRefreshes();
        assertTrue(regions().isInRegionAt(id, Vec3.ZERO));
        assertEquals(1, regions().regionCount());

        shape.setWorldPosition(new Vec3(200, 0, 0));
        regions().applyRefreshes();

        assertTrue(regions().isInRegionAt(id, new Vec3(200, 0, 0)));
        assertEquals(1, regions().regionCount());
    }

    @Test
    void oldRegionStaysWhileAnotherShapeIsStillInIt() {
        LineShape moved = staticLine(Vec3.ZERO);
        add("moved", moved);
        add("stays", staticLine(new Vec3(2, 0, 0)));
        regions().applyRefreshes();

        moved.setWorldPosition(new Vec3(0, 0, -100));
        regions().applyRefreshes();

        assertEquals(2, regions().regionCount());
        assertEquals(2, regions().dirtyRegionCount());
    }

    @Test
    void manyChangesInOneFrameAddUpToOneRefresh() {
        LineShape shape = staticLine(Vec3.ZERO);
        ShapeHandle handle = ShapeRegistry.add(Compat.id("test", "many"), shape);
        shape.setWorldPosition(new Vec3(10, 0, 0));
        shape.forceSetWorldPosition(new Vec3(300, 0, 0));
        shape.setBaseColor(Color.RED);
        handle.refresh();
        assertEquals(1, regions().pendingRefreshCount());

        regions().applyRefreshes();
        assertEquals(0, regions().pendingRefreshCount());
        assertTrue(regions().isInRegionAt(handle.id(), new Vec3(300, 0, 0)));
    }

    @Test
    void refreshingAParentRefreshesItsStaticChildren() {
        LineShape parent = staticLine(Vec3.ZERO);
        LineShape child = staticLine(Vec3.ZERO);
        parent.addChild(child);
        add("parent", parent);
        add("parent/child", child);
        regions().applyRefreshes();

        parent.refresh();
        assertEquals(2, regions().pendingRefreshCount());
    }

    @Test
    void removingAShapeDropsItsPendingRefresh() {
        LineShape shape = staticLine(Vec3.ZERO);
        ShapeHandle handle = ShapeRegistry.add(Compat.id("test", "removed"), shape);
        shape.setWorldPosition(new Vec3(500, 0, 0));
        handle.remove();
        assertEquals(0, regions().pendingRefreshCount());
        regions().applyRefreshes();
        assertEquals(0, regions().regionCount());
    }

    @Test
    void changingAShapeBeforeItIsAddedRefreshesNothing() {
        LineShape shape = staticLine(Vec3.ZERO);
        shape.setWorldPosition(new Vec3(5, 0, 0));
        shape.refresh();
        assertEquals(0, regions().pendingRefreshCount());
    }
}
