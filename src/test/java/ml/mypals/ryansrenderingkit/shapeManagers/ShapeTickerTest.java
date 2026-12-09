package ml.mypals.ryansrenderingkit.shapeManagers;

import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.utils.Compat;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeTickerTest {
    private final List<String> calls = new ArrayList<>();

    @BeforeAll
    static void init() {
        BuilderManagers.init();
        ShapeManagers.init();
        ShapeRegistry.registerDefaults();
    }

    @BeforeEach
    void clear() {
        ShapeRegistry.removeAll(Compat.id("test", ""));
        ShapeManagers.LINES_SHAPE_MANAGER.bufferedRegions().applyRefreshes();
        calls.clear();
    }

    private static LineShape line(RenderHint hint) {
        return new LineShape(hint, t -> { }, Vec3.ZERO, new Vec3(1, 0, 0), Color.WHITE, 1, false);
    }

    private LineShape ticking(String name) {
        LineShape shape = line(RenderHint.DYNAMIC);
        shape.setTicker(s -> calls.add(name));
        return shape;
    }

    private static ShapeHandle add(String path, Shape shape) {
        return ShapeRegistry.add(Compat.id("test", path), shape);
    }

    @Test
    void onlyShapesWithATickerAreTickedInTheOrderTheyWereAdded() {
        add("b", ticking("b"));
        add("plain", line(RenderHint.DYNAMIC));
        add("a", ticking("a"));
        add("c", ticking("c"));
        ShapeRegistry.tickShapes();
        assertEquals(Arrays.asList("b", "a", "c"), calls);
    }

    @Test
    void settingTheTickerToNullStopsIt() {
        LineShape shape = ticking("x");
        add("x", shape);
        shape.setTicker(null);
        ShapeRegistry.tickShapes();
        assertTrue(calls.isEmpty());
    }

    @Test
    void aTickerSetAfterAddingStartsTicking() {
        LineShape shape = line(RenderHint.DYNAMIC);
        add("late", shape);
        shape.setTicker(s -> calls.add("late"));
        ShapeRegistry.tickShapes();
        assertEquals(Arrays.asList("late"), calls);
    }

    @Test
    void removedShapesAreNoLongerTicked() {
        ShapeHandle handle = add("removed", ticking("removed"));
        add("group/child", ticking("child"));
        add("kept", ticking("kept"));
        handle.remove();
        ShapeRegistry.removeAll(Compat.id("test", "group"));
        ShapeRegistry.tickShapes();
        assertEquals(Arrays.asList("kept"), calls);
    }

    @Test
    void aShapeRemovedByAnEarlierTickerIsSkipped() {
        LineShape first = line(RenderHint.DYNAMIC);
        first.setTicker(s -> {
            calls.add("first");
            ShapeRegistry.remove(Compat.id("test", "second"));
        });
        add("first", first);
        add("second", ticking("second"));
        ShapeRegistry.tickShapes();
        assertEquals(Arrays.asList("first"), calls);
    }

    @Test
    void aFailingTickerDoesNotStopTheOthers() {
        LineShape failing = line(RenderHint.DYNAMIC);
        failing.setTicker(s -> {
            throw new IllegalStateException("boom");
        });
        add("failing", failing);
        add("after", ticking("after"));
        ShapeRegistry.tickShapes();
        ShapeRegistry.tickShapes();
        assertEquals(Arrays.asList("after", "after"), calls);
    }

    @Test
    void theBuilderSetsTheTicker() {
        LineShape shape = ShapeGenerator.generateLine().end(new Vec3(1, 0, 0))
                .ticker(s -> calls.add("built")).build(RenderHint.DYNAMIC);
        add("built", shape);
        ShapeRegistry.tickShapes();
        assertEquals(Arrays.asList("built"), calls);
    }

    @Test
    void aStaticShapeMovedByItsTickerIsRedrawn() {
        LineShape shape = line(RenderHint.STATIC);
        shape.setTicker(s -> s.setWorldPosition(new Vec3(200, 0, 0)));
        add("static", shape);
        BufferedRegions regions = ShapeManagers.LINES_SHAPE_MANAGER.bufferedRegions();
        regions.applyRefreshes();
        ShapeRegistry.tickShapes();
        assertEquals(1, regions.pendingRefreshCount());
        regions.applyRefreshes();
        assertTrue(regions.isInRegionAt(shape.getId(), new Vec3(200, 0, 0)));
    }
}
