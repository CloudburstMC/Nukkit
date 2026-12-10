package cn.nukkit.test;

import cn.nukkit.math.NukkitRandom;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NukkitRandomTest {
    @Test
    void signedFloatMatchesSignedDoubleForTheSameDraw() {
        int[] draws = {-1_073_741_824, 0, 1_073_741_824};
        for (int draw : draws) {
            NukkitRandom random = new NukkitRandom(0) {
                @Override
                public int nextSignedInt() {
                    return draw;
                }
            };
            assertEquals((float) random.nextSignedDouble(), random.nextSignedFloat());
        }
    }
}
