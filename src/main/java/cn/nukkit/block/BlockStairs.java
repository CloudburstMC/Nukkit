package cn.nukkit.block;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBlock;
import cn.nukkit.level.Level;
import cn.nukkit.level.format.anvil.Anvil;
import cn.nukkit.math.AxisAlignedBB;
import cn.nukkit.math.BlockFace;
import cn.nukkit.math.SimpleAxisAlignedBB;
import cn.nukkit.utils.Faceable;

import java.util.function.Function;

/**
 * @author MagicDroidX
 * Nukkit Project
 */
public abstract class BlockStairs extends BlockSolidMeta implements Faceable {

    private static final short[] FACES = {2, 1, 3, 0};
    /**
     * weirdo_direction to the face of the full-height half
     */
    private static final BlockFace[] FACING = {BlockFace.EAST, BlockFace.WEST, BlockFace.SOUTH, BlockFace.NORTH};

    public static final int CORNER_SHIFT = 3;
    public static final int CORNER_MASK = 0x07 << CORNER_SHIFT;

    /**
     * Values of the minecraft:corner state in vanilla order, the ordinal is stored in bits 3-5 of the block data.
     */
    public enum StairCorner {
        NONE("none"),
        INNER_LEFT("inner_left"),
        INNER_RIGHT("inner_right"),
        OUTER_LEFT("outer_left"),
        OUTER_RIGHT("outer_right");

        private static final StairCorner[] VALUES = values();

        private final String name;

        StairCorner(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public static StairCorner fromMeta(int meta) {
            int index = (meta & CORNER_MASK) >> CORNER_SHIFT;
            return index < VALUES.length ? VALUES[index] : NONE;
        }
    }

    protected BlockStairs(int meta) {
        super(meta);
    }

    @Override
    public double getMinY() {
        return this.y + ((this.getDamage() & 0x04) != 0 ? 0.5 : 0);
    }

    @Override
    public double getMaxY() {
        return this.y + ((this.getDamage() & 0x04) != 0 ? 1 : 0.5);
    }


    @Override
    public boolean place(Item item, Block block, Block target, BlockFace face, double fx, double fy, double fz, Player player) {
        this.setDamage(FACES[player != null ? player.getDirection().getHorizontalIndex() : 0]);
        if ((fy > 0.5 && face != BlockFace.UP) || face == BlockFace.DOWN) {
            this.setDamage(this.getDamage() | 0x04); //Upside-down stairs
        }
        this.autoConfigureCorner();
        this.getLevel().setBlock(this, this, true, true);
        return true;
    }

    @Override
    public int onUpdate(int type) {
        if (type == Level.BLOCK_UPDATE_NORMAL) {
            if (this.autoConfigureCorner()) {
                this.level.setBlock(this, this, true, true);
            }
            return type;
        }
        return 0;
    }

    /**
     * Updates the {@code minecraft:corner} state from the horizontal neighbours.
     *
     * @return whether the corner changed
     */
    public boolean autoConfigureCorner() {
        if (!this.canStoreCorner()) {
            return false;
        }

        StairCorner previous = this.getCorner();
        StairCorner corner = calculateCorner(this, this::getSide);
        this.setCorner(corner);
        return previous != corner;
    }

    /**
     * Anvil only keeps 4 bits of block data, the corner bits would be truncated into a wrong state.
     */
    protected boolean canStoreCorner() {
        return this.level == null || !(this.level.getProvider() instanceof Anvil);
    }

    public StairCorner getCorner() {
        return StairCorner.fromMeta(this.getDamage());
    }

    public void setCorner(StairCorner corner) {
        this.setDamage((this.getDamage() & ~CORNER_MASK) | (corner.ordinal() << CORNER_SHIFT));
    }

    public boolean isUpsideDown() {
        return (this.getDamage() & 0x04) != 0;
    }

    /**
     * @return the horizontal face the full-height half of the stair points to
     */
    public BlockFace getFacing() {
        return FACING[this.getDamage() & 0x03];
    }

    /**
     * Same rules as the vanilla stair shape: a perpendicular stair in front of the full-height half forms an outer
     * corner, one behind it forms an inner corner, unless a stair on the matching side already continues this one.
     *
     * @param stair stair to calculate the corner for
     * @param sides lookup of the neighbouring block on a horizontal face
     */
    public static StairCorner calculateCorner(BlockStairs stair, Function<BlockFace, Block> sides) {
        BlockFace facing = stair.getFacing();

        Block front = sides.apply(facing);
        if (isSameHalfStair(stair, front)) {
            BlockFace frontFacing = ((BlockStairs) front).getFacing();
            if (frontFacing.getAxis() != facing.getAxis() && canTakeShape(stair, sides.apply(frontFacing.getOpposite()))) {
                return frontFacing == facing.rotateYCCW() ? StairCorner.OUTER_LEFT : StairCorner.OUTER_RIGHT;
            }
        }

        Block back = sides.apply(facing.getOpposite());
        if (isSameHalfStair(stair, back)) {
            BlockFace backFacing = ((BlockStairs) back).getFacing();
            if (backFacing.getAxis() != facing.getAxis() && canTakeShape(stair, sides.apply(backFacing))) {
                return backFacing == facing.rotateYCCW() ? StairCorner.INNER_LEFT : StairCorner.INNER_RIGHT;
            }
        }

        return StairCorner.NONE;
    }

    private static boolean isSameHalfStair(BlockStairs stair, Block other) {
        return other instanceof BlockStairs && ((BlockStairs) other).isUpsideDown() == stair.isUpsideDown();
    }

    private static boolean canTakeShape(BlockStairs stair, Block side) {
        return !(side instanceof BlockStairs)
                || ((BlockStairs) side).getFacing() != stair.getFacing()
                || ((BlockStairs) side).isUpsideDown() != stair.isUpsideDown();
    }

    @Override
    public Item[] getDrops(Item item) {
        if (item.isPickaxe()) {
            return new Item[]{
                  toItem()
            };
        } else {
            return new Item[0];
        }
    }

    @Override
    public Item toItem() {
        return new ItemBlock(Block.get(this.getId(), 0), 0);
    }

    @Override
    public boolean collidesWithBB(AxisAlignedBB bb) {
        int damage = this.getDamage();
        int side = damage & 0x03;
        double f = 0;
        double f1 = 0.5;
        double f2 = 0.5;
        double f3 = 1;
        if ((damage & 0x04) > 0) {
            f = 0.5;
            f1 = 1;
            f2 = 0;
            f3 = 0.5;
        }

        if (bb.intersectsWith(new SimpleAxisAlignedBB(
                this.x,
                this.y + f,
                this.z,
                this.x + 1,
                this.y + f1,
                this.z + 1
        ))) {
            return true;
        }


        if (side == 0) {
            return bb.intersectsWith(new SimpleAxisAlignedBB(
                    this.x + 0.5,
                    this.y + f2,
                    this.z,
                    this.x + 1,
                    this.y + f3,
                    this.z + 1
            ));
        } else if (side == 1) {
            return bb.intersectsWith(new SimpleAxisAlignedBB(
                    this.x,
                    this.y + f2,
                    this.z,
                    this.x + 0.5,
                    this.y + f3,
                    this.z + 1
            ));
        } else if (side == 2) {
            return bb.intersectsWith(new SimpleAxisAlignedBB(
                    this.x,
                    this.y + f2,
                    this.z + 0.5,
                    this.x + 1,
                    this.y + f3,
                    this.z + 1
            ));
        } else if (side == 3) {
            return bb.intersectsWith(new SimpleAxisAlignedBB(
                    this.x,
                    this.y + f2,
                    this.z,
                    this.x + 1,
                    this.y + f3,
                    this.z + 0.5
            ));
        }

        return false;
    }

    @Override
    public BlockFace getBlockFace() {
        return BlockFace.fromHorizontalIndex(this.getDamage() & 0x7);
    }

    @Override
    public WaterloggingType getWaterloggingType() {
        return WaterloggingType.WHEN_PLACED_IN_WATER;
    }
}
