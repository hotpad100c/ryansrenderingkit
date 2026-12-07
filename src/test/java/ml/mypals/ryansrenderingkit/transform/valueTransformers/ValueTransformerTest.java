package ml.mypals.ryansrenderingkit.transform.valueTransformers;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValueTransformerTest {

    @Test
    void vec3CurrentReturnsWhenTargetIsSetBack() {
        Vec3Transformer transformer = new Vec3Transformer(new Vec3(1, 2, 3));
        transformer.setTargetVector(new Vec3(5, 6, 7));
        transformer.update(0.5f);
        assertEquals(new Vector3d(3, 4, 5), transformer.getValue(true));

        transformer.setTargetVector(new Vec3(1, 2, 3));
        transformer.update(0.5f);
        assertEquals(new Vector3d(1, 2, 3), transformer.getValue(true));
    }

    @Test
    void floatCurrentReturnsWhenTargetIsSetBack() {
        FloatTransformer transformer = new FloatTransformer(2f);
        transformer.setTargetValue(4f);
        transformer.update(0.5f);
        assertEquals(3f, transformer.getCurrentValue());

        transformer.setTargetValue(2f);
        transformer.update(0.25f);
        assertEquals(2f, transformer.getCurrentValue());
    }

    @Test
    void vec3KeepsItsOwnCopyOfTheInitialVector() {
        Vector3d initial = new Vector3d(1, 2, 3);
        Vec3Transformer transformer = new Vec3Transformer(initial);

        initial.set(9, 9, 9);

        assertEquals(new Vector3d(1, 2, 3), transformer.getValue(false));
        assertEquals(new Vector3d(1, 2, 3), transformer.getValue(true));
    }

    @Test
    void vec3InterpolatesTowardTheNewTargetAfterSync() {
        Vec3Transformer transformer = new Vec3Transformer(Vec3.ZERO);
        transformer.setTargetVector(new Vec3(4, 0, 0));
        transformer.update(0.25f);
        transformer.syncLastToTarget();
        assertEquals(new Vector3d(4, 0, 0), transformer.getValue(true));
        assertEquals(false, transformer.async());
    }
}
