package ml.mypals.ryansrenderingkit.utils;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HelpersIdTest {
    @Test
    void generatedIdsNeverRepeat() {
        Set<Identifier> ids = new HashSet<>();
        for (int i = 0; i < 100000; i++) {
            assertTrue(ids.add(Helpers.generateUniqueId("shape")));
        }
    }
}
