package cn.nukkit.test;

import cn.nukkit.block.BlockStairsWood;
import cn.nukkit.math.AxisAlignedBB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StairBoundsTest {
    @Test
    void lowerStairBoundsStartAtTheBlockHeight() {
        assertBounds(0, 64, 64, 64.5);
        assertBounds(0, -32, -32, -31.5);
    }

    @Test
    void upsideDownStairBoundsStartInTheUpperHalf() {
        assertBounds(4, 64, 64.5, 65);
        assertBounds(4, -32, -31.5, -31);
    }

    private static void assertBounds(int metadata, int y, double minY, double maxY) {
        BlockStairsWood stair = new BlockStairsWood(metadata);
        stair.y = y;
        AxisAlignedBB box = stair.getBoundingBox();

        assertEquals(minY, box.getMinY());
        assertEquals(maxY, box.getMaxY());
    }
}
