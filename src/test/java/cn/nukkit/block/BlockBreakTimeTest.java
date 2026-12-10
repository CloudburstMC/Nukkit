package cn.nukkit.block;

import cn.nukkit.item.ItemTool;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockBreakTimeTest {
    @Test
    void miningFatigueReducesMiningSpeedAtEachLevel() {
        double base = stoneBreakTime(0, 0);

        assertEquals(0.375, base, 1e-9);
        assertEquals(base / 0.21, stoneBreakTime(0, 1), 1e-9);
        assertEquals(base / 0.0441, stoneBreakTime(0, 2), 1e-9);
        assertEquals(base / 0.00194481, stoneBreakTime(0, 4), 1e-9);
    }

    @Test
    void miningFatigueAlsoSlowsAnEfficiencyTool() {
        double efficientBreakTime = stoneBreakTime(5, 0);

        assertEquals(3.0 / 86.0, efficientBreakTime, 1e-9);
        assertEquals(efficientBreakTime / 0.21, stoneBreakTime(5, 1), 1e-9);
    }

    private static double stoneBreakTime(int efficiencyLevel, int fatigueLevel) {
        return Block.breakTime0(1.5, true, false, Block.STONE, ItemTool.TYPE_PICKAXE,
                ItemTool.TIER_IRON, efficiencyLevel, 0, fatigueLevel, false, false);
    }
}
