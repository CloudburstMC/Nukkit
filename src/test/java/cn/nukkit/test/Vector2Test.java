package cn.nukkit.test;

import cn.nukkit.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Vector2Test {
    @Test
    void ceilingPreservesIntegersAndRoundsNegativeFractionsUp() {
        Vector2 result = new Vector2(16, -16.25).ceil();

        assertEquals(16, result.getX());
        assertEquals(-16, result.getY());
    }

    @Test
    void ceilingHandlesPositiveFractionsAndValuesAboveTheIntRange() {
        Vector2 result = new Vector2(0.25, 3_000_000_000.25).ceil();

        assertEquals(1, result.getX());
        assertEquals(3_000_000_001.0, result.getY());
    }
}
