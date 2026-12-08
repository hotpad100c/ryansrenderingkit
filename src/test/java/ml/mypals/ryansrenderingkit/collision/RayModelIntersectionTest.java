package ml.mypals.ryansrenderingkit.collision;

import java.util.Arrays;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RayModelIntersectionTest {
    private static final List<Vec3> TRIANGLE = Arrays.asList(new Vec3(-1, -1, 5), new Vec3(1, -1, 5), new Vec3(0, 1, 5));

    @Test
    void aRayThroughTheTriangleHitsAtItsDistance() {
        RayModelIntersection.HitResult hit = RayModelIntersection.rayIntersectsModel(
                new RayModelIntersection.Ray(Vec3.ZERO, new Vec3(0, 0, 1)), TRIANGLE, new int[]{0, 1, 2});
        assertTrue(hit.hit);
        assertEquals(5, hit.distance, 1e-6);
        assertEquals(5, hit.pos.z, 1e-6);
    }

    @Test
    void aMissAlwaysLooksTheSame() {
        RayModelIntersection.HitResult miss = RayModelIntersection.rayIntersectsModel(
                new RayModelIntersection.Ray(Vec3.ZERO, new Vec3(0, 0, -1)), TRIANGLE, new int[]{0, 1, 2});
        assertFalse(miss.hit);
        assertNull(miss.pos);
        assertEquals(-1, miss.distance);
    }
}
