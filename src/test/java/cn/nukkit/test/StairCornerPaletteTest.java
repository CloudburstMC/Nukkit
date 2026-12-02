package cn.nukkit.test;

import cn.nukkit.block.Block;
import cn.nukkit.block.BlockID;
import cn.nukkit.block.BlockStairs;
import cn.nukkit.block.BlockStairs.StairCorner;
import cn.nukkit.level.BlockPalette;
import cn.nukkit.level.GlobalBlockPalette;
import cn.nukkit.level.format.leveldb.BlockStateMapping;
import cn.nukkit.level.format.leveldb.structure.BlockStateSnapshot;
import org.cloudburstmc.nbt.NbtMap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StairCornerPaletteTest {

    private static final int STATES_PER_CORNER = 8;

    @BeforeAll
    static void init() {
        Block.init();
        GlobalBlockPalette.init();
    }

    @Test
    void networkPaletteUsesVanillaCornerLayout() {
        BlockPalette palette = GlobalBlockPalette.getCurrentBlockPalette();

        // oak_stairs: corner=none occupies 1858-1865, the other corners follow up to 1897
        assertEquals(1858, palette.getExactRuntimeId(BlockID.OAK_WOOD_STAIRS, 0));
        assertEquals(1866, palette.getExactRuntimeId(BlockID.OAK_WOOD_STAIRS, cornerMeta(0, StairCorner.INNER_LEFT)));
        assertEquals(1897, palette.getExactRuntimeId(BlockID.OAK_WOOD_STAIRS, cornerMeta(7, StairCorner.OUTER_RIGHT)));
    }

    @Test
    void everyStairCornerStateHasItsOwnNetworkRuntimeId() {
        BlockPalette palette = GlobalBlockPalette.getCurrentBlockPalette();
        int stairs = 0;

        for (int id = 0; id < Block.MAX_BLOCK_ID; id++) {
            if (!(Block.getPrototype(id, 0) instanceof BlockStairs) || palette.getExactRuntimeId(id, 0) == -1) {
                continue;
            }
            stairs++;

            Set<Integer> runtimeIds = new HashSet<>();
            for (StairCorner corner : StairCorner.values()) {
                for (int data = 0; data < STATES_PER_CORNER; data++) {
                    int meta = cornerMeta(data, corner);
                    int runtimeId = palette.getExactRuntimeId(id, meta);

                    assertEquals(palette.getExactRuntimeId(id, data) + corner.ordinal() * STATES_PER_CORNER, runtimeId,
                            "block " + id + " meta " + meta);
                    assertEquals(id << Block.DATA_BITS | meta, palette.getLegacyFullId(runtimeId), "block " + id + " meta " + meta);
                    assertTrue(runtimeIds.add(runtimeId));
                }
            }
        }

        assertTrue(stairs > 50, "only " + stairs + " stairs found");
    }

    @Test
    void levelDbStoresCornerAsVanillaState() {
        int meta = cornerMeta(2 | 0x04, StairCorner.INNER_LEFT);
        BlockStateSnapshot state = BlockStateMapping.get().getState(BlockID.OAK_WOOD_STAIRS, meta);
        NbtMap states = state.getVanillaState().getCompound("states");

        assertEquals("minecraft:oak_stairs", state.getVanillaState().getString("name"));
        assertEquals("inner_left", states.getString("minecraft:corner"));
        assertEquals(2, states.getInt("weirdo_direction"));
        assertEquals(1, states.getByte("upside_down_bit"));

        // reading the stored state back restores the same block data
        BlockStateSnapshot loaded = BlockStateMapping.get().getStateUnsafe(state.getVanillaState());
        assertNotNull(loaded);
        assertEquals(BlockID.OAK_WOOD_STAIRS, loaded.getLegacyId());
        assertEquals(meta, loaded.getLegacyData());
    }

    @Test
    void levelDbKeepsStraightStairsUnchanged() {
        BlockStateSnapshot state = BlockStateMapping.get().getState(BlockID.OAK_WOOD_STAIRS, 3);
        assertFalse(state.getVanillaState().getCompound("states").containsKey("minecraft:corner"));
        assertEquals(3, state.getLegacyData());
    }

    private static int cornerMeta(int data, StairCorner corner) {
        return data | corner.ordinal() << BlockStairs.CORNER_SHIFT;
    }
}
