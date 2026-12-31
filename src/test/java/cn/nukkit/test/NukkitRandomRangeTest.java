package cn.nukkit.test;

import cn.nukkit.math.NukkitMath;
import cn.nukkit.math.NukkitRandom;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NukkitRandomRangeTest {
    @Test
    void fullIntRangeCanReachBothEnds() {
        assertEquals(Integer.MIN_VALUE, fixedDraw(0).nextRange(Integer.MIN_VALUE, Integer.MAX_VALUE));
        assertEquals(Integer.MAX_VALUE,
                NukkitMath.randomRange(fixedDraw(Integer.MAX_VALUE), Integer.MIN_VALUE, Integer.MAX_VALUE));
    }

    @Test
    void ordinaryRangesPreserveSeededResults() {
        NukkitRandom expected = new NukkitRandom(42);
        NukkitRandom actual = new NukkitRandom(42);
        for (int i = 0; i < 20; i++) {
            assertEquals(-16 + expected.nextInt() % 16, actual.nextRange(-16, -1));
        }
    }

    @Test
    void invertedBoundsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> fixedDraw(0).nextRange(2, 0));
    }

    private static NukkitRandom fixedDraw(int value) {
        return new NukkitRandom(0) {
            @Override
            public int nextInt() {
                return value;
            }
        };
    }
}
