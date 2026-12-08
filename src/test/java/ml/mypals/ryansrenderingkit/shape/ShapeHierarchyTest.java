package ml.mypals.ryansrenderingkit.shape;

import java.util.Arrays;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeHierarchyTest {
    static final class Node extends LineShape {
        Node() {
            super((RenderHint) null, t -> { }, Vec3.ZERO, Vec3.ZERO, Color.WHITE, 1, false);
        }
    }

    @Test
    void setParentKeepsBothSidesInStep() {
        Node a = new Node(), b = new Node(), child = new Node();
        child.setParent(a);
        assertEquals(Arrays.asList(child), a.getChildren());
        child.setParent(b);
        assertTrue(a.getChildren().isEmpty());
        assertEquals(Arrays.asList(child), b.getChildren());
        assertSame(b, child.getParent());
        child.setParent(null);
        assertTrue(b.getChildren().isEmpty());
        assertNull(child.getParent());
    }

    @Test
    void addChildTwiceListsTheChildOnce() {
        Node parent = new Node(), child = new Node();
        parent.addChild(child);
        parent.addChild(child);
        assertEquals(Arrays.asList(child), parent.getChildren());
    }

    @Test
    void cyclesAreRefused() {
        Node a = new Node(), b = new Node(), c = new Node();
        a.addChild(b);
        b.addChild(c);
        assertThrows(IllegalArgumentException.class, () -> c.addChild(a));
        assertThrows(IllegalArgumentException.class, () -> a.setParent(a));
        assertEquals(Arrays.asList(c, b, a), c.getHierarchy());
    }
}
