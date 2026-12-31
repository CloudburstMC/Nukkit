package cn.nukkit.test;

import cn.nukkit.block.Block;
import cn.nukkit.block.BlockAir;
import cn.nukkit.block.BlockStairs;
import cn.nukkit.block.BlockStairs.StairCorner;
import cn.nukkit.block.BlockStairsWood;
import cn.nukkit.math.BlockFace;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StairCornerTest {

    // weirdo_direction values
    private static final int EAST = 0;
    private static final int WEST = 1;
    private static final int SOUTH = 2;
    private static final int NORTH = 3;
    private static final int UPSIDE_DOWN = 0x04;

    @Test
    void singleStairIsStraight() {
        assertEquals(StairCorner.NONE, corner(EAST, new EnumMap<>(BlockFace.class)));
    }

    @Test
    void perpendicularStairInFrontFormsOuterCorner() {
        assertEquals(StairCorner.OUTER_LEFT, corner(EAST, sides(BlockFace.EAST, NORTH)));
        assertEquals(StairCorner.OUTER_RIGHT, corner(EAST, sides(BlockFace.EAST, SOUTH)));
        assertEquals(StairCorner.OUTER_LEFT, corner(NORTH, sides(BlockFace.NORTH, WEST)));
        assertEquals(StairCorner.OUTER_RIGHT, corner(NORTH, sides(BlockFace.NORTH, EAST)));
    }

    @Test
    void perpendicularStairBehindFormsInnerCorner() {
        assertEquals(StairCorner.INNER_LEFT, corner(EAST, sides(BlockFace.WEST, NORTH)));
        assertEquals(StairCorner.INNER_RIGHT, corner(EAST, sides(BlockFace.WEST, SOUTH)));
        assertEquals(StairCorner.INNER_LEFT, corner(SOUTH, sides(BlockFace.NORTH, EAST)));
        assertEquals(StairCorner.INNER_RIGHT, corner(SOUTH, sides(BlockFace.NORTH, WEST)));
    }

    @Test
    void upsideDownStairsOnlyConnectToUpsideDownStairs() {
        assertEquals(StairCorner.NONE, corner(EAST, sides(BlockFace.EAST, NORTH | UPSIDE_DOWN)));
        assertEquals(StairCorner.NONE, corner(EAST | UPSIDE_DOWN, sides(BlockFace.WEST, NORTH)));
        assertEquals(StairCorner.OUTER_LEFT, corner(EAST | UPSIDE_DOWN, sides(BlockFace.EAST, NORTH | UPSIDE_DOWN)));
        assertEquals(StairCorner.INNER_RIGHT, corner(EAST | UPSIDE_DOWN, sides(BlockFace.WEST, SOUTH | UPSIDE_DOWN)));
    }

    @Test
    void parallelStairsStayStraight() {
        assertEquals(StairCorner.NONE, corner(EAST, sides(BlockFace.EAST, WEST)));
        assertEquals(StairCorner.NONE, corner(EAST, sides(BlockFace.WEST, EAST)));
    }

    @Test
    void stairContinuingTheRowPreventsCorner() {
        // the outer corner would turn towards the south, where a stair already continues this one
        Map<BlockFace, Block> sides = sides(BlockFace.EAST, NORTH);
        sides.put(BlockFace.SOUTH, new BlockStairsWood(EAST));
        assertEquals(StairCorner.NONE, corner(EAST, sides));

        // same for the inner corner towards the north
        sides = sides(BlockFace.WEST, NORTH);
        sides.put(BlockFace.NORTH, new BlockStairsWood(EAST));
        assertEquals(StairCorner.NONE, corner(EAST, sides));

        // a stair with another facing does not continue the row
        sides = sides(BlockFace.EAST, NORTH);
        sides.put(BlockFace.SOUTH, new BlockStairsWood(WEST));
        assertEquals(StairCorner.OUTER_LEFT, corner(EAST, sides));
    }

    @Test
    void neighbourCornerDoesNotChangeTheResult() {
        assertEquals(StairCorner.OUTER_LEFT, corner(EAST,
                sides(BlockFace.EAST, NORTH | StairCorner.INNER_RIGHT.ordinal() << BlockStairs.CORNER_SHIFT)));
    }

    @Test
    void cornerIsStoredAboveDirectionAndHalf() {
        BlockStairsWood stair = new BlockStairsWood(NORTH | UPSIDE_DOWN);
        stair.setCorner(StairCorner.OUTER_RIGHT);

        assertEquals(NORTH | UPSIDE_DOWN | 4 << 3, stair.getDamage());
        assertEquals(StairCorner.OUTER_RIGHT, stair.getCorner());
        assertEquals(BlockFace.NORTH, stair.getFacing());

        stair.setCorner(StairCorner.NONE);
        assertEquals(NORTH | UPSIDE_DOWN, stair.getDamage());
    }

    @Test
    void autoConfigureWithoutLevelUsesTheGivenSides() {
        BlockStairsWood stair = new BlockStairsWood(SOUTH);
        Map<BlockFace, Block> sides = sides(BlockFace.SOUTH, EAST);
        stair.setCorner(BlockStairs.calculateCorner(stair, face -> sides.getOrDefault(face, new BlockAir())));
        assertEquals(StairCorner.OUTER_LEFT, stair.getCorner());
    }

    private static Map<BlockFace, Block> sides(BlockFace face, int stairMeta) {
        Map<BlockFace, Block> sides = new EnumMap<>(BlockFace.class);
        sides.put(face, new BlockStairsWood(stairMeta));
        return sides;
    }

    private static StairCorner corner(int meta, Map<BlockFace, Block> sides) {
        return BlockStairs.calculateCorner(new BlockStairsWood(meta), face -> sides.getOrDefault(face, new BlockAir()));
    }
}
