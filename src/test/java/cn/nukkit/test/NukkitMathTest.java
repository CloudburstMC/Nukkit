package cn.nukkit.test;

import cn.nukkit.math.NukkitMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NukkitMathTest {
    @Test
    void roundsFractionsUpOnBothSidesOfZero() {
        assertCeiling(17, 16.25f);
        assertCeiling(0, -0.5f);
        assertCeiling(-16, -16.25f);
    }

    @Test
    void leavesIntegersUnchanged() {
        assertCeiling(0, 0);
        assertCeiling(16, 16);
        assertCeiling(-16, -16);
    }

    private static void assertCeiling(int expected, float value) {
        assertEquals(expected, NukkitMath.ceilFloat(value));
        assertEquals(expected, NukkitMath.ceilDouble(value));
    }
}
