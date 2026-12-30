package cn.nukkit.test;

import cn.nukkit.block.Block;
import cn.nukkit.block.BlockID;
import cn.nukkit.level.Level;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class LeavesDecayTest {

    /** Either flag protects a leaf: 0x04 is what older versions stored for hand placed leaves. */
    @Test
    void onlyUnflaggedLeavesAreCheckedForDecay() {
        Block.init();
        assertScheduled(BlockID.LEAVES, 0, 1);
        assertScheduled(BlockID.LEAVES, 4, 0);
        assertScheduled(BlockID.LEAVES, 8, 0);
        assertScheduled(BlockID.AZALEA_LEAVES, 0, 1);
        assertScheduled(BlockID.AZALEA_LEAVES, 1, 0);
        assertScheduled(BlockID.AZALEA_LEAVES, 2, 0);
    }

    private static void assertScheduled(int id, int meta, int expected) {
        Level level = mock(Level.class);
        Block leaves = Block.get(id, meta);
        leaves.level = level;
        leaves.onUpdate(Level.BLOCK_UPDATE_NORMAL);
        verify(level, times(expected)).scheduleUpdate(any(Block.class), anyInt());
    }
}
