package cn.nukkit.test;

import cn.nukkit.math.Vector3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Vector3Test {
    @Test
    void absoluteValuePreservesFractionalAndLargeComponents() {
        Vector3 input = new Vector3(-0.25, 1.5, -3_000_000_000.75);
        Vector3 absolute = input.abs();

        assertEquals(0.25, absolute.x);
        assertEquals(1.5, absolute.y);
        assertEquals(3_000_000_000.75, absolute.z);
        assertEquals(-0.25, input.x);
    }
}
