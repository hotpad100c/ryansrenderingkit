package ml.mypals.ryansrenderingkit.shape;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SuppressWarnings("deprecation")
class RenderHintTest {
    @Test
    void legacyTypesMapToDynamicOrStatic() {
        assertEquals(RenderHint.DYNAMIC, Shape.RenderingType.IMMEDIATE.hint());
        assertEquals(RenderHint.DYNAMIC, Shape.RenderingType.BATCH.hint());
        assertEquals(RenderHint.STATIC, Shape.RenderingType.BUFFERED.hint());
    }

    @Test
    void hintsRoundTripThroughLegacyTypes() {
        for (RenderHint hint : RenderHint.values()) {
            assertEquals(hint, hint.toRenderingType().hint());
        }
    }
}
