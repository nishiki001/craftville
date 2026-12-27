package craftville.core.water;

import betterwithaddons.block.BlockAqueduct;
import betterwithaddons.block.BlockAqueductWater;
import betterwithaddons.tileentity.TileEntityAqueductWater;
import betterwithmods.common.BWMBlocks;
import betterwithmods.util.DirUtils;
import craftville.core.CraftvilleCore;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Hot spring water in Better With Addons' aqueducts, and what a soaking unit makes with it. Water in an aqueduct knows how
 * far its source is, and here also whether that is a hot spring: it takes after the water one step nearer to the source.
 * Needs Better With Addons.
 */
public final class HotSpring {

    private static final Map<ItemStack, ItemStack> BATHS = new LinkedHashMap<>();

    static {
        BATHS.put(new ItemStack(Items.CLAY_BALL), new ItemStack(CraftvilleCore.SPRING_SALT));
        BATHS.put(new ItemStack(Items.EGG), new ItemStack(CraftvilleCore.SPRING_EGG));
    }

    private HotSpring() {
    }

    /** What goes into a soaking unit in hot spring water, and what comes out. */
    public static Map<ItemStack, ItemStack> baths() {
        return Collections.unmodifiableMap(BATHS);
    }

    public static ItemStack bathe(ItemStack input) {
        for (Map.Entry<ItemStack, ItemStack> bath : BATHS.entrySet()) {
            if (bath.getKey().isItemEqual(input)) {
                return bath.getValue().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    /** Whether an aqueduct with hot water ends at a side of the block. */
    public static boolean heats(World world, BlockPos block) {
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            BlockPos water = block.offset(side);
            if (world.isBlockLoaded(water) && isHot(world, water)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isHot(IBlockAccess world, BlockPos pos) {
        if (!(world.getBlockState(pos).getBlock() instanceof BlockAqueductWater)) {
            return false;
        }
        TileEntity water = world.getTileEntity(pos);
        return water instanceof SpringCarrier && ((SpringCarrier) water).craftville$isHot();
    }

    /** Whether water this many steps from its source comes from a hot spring. Without a loaded neighbour to tell, it stays as it was. */
    public static boolean comesHot(World world, BlockPos pos, int distance, boolean before) {
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            BlockPos next = pos.offset(side);
            // Water also runs around corners.
            for (BlockPos place : new BlockPos[]{next, next.offset(side.rotateY())}) {
                if (!world.isBlockLoaded(place)) {
                    continue;
                }
                BlockPos water = upstream(world, place);
                if (world.isBlockLoaded(water) && distance(world, water) == distance - 1) {
                    return world.getBlockState(water).getBlock() == CraftvilleCore.HOT_SPRING || isHot(world, water);
                }
            }
        }
        return before;
    }

    private static int distance(World world, BlockPos pos) {
        return TileEntityAqueductWater.getBlockDistanceFromSource(world, pos, world.getBlockState(pos), true);
    }

    /** Where the water at this place comes from: a step up in the channel, the far side of a screw pump, or the place itself. */
    private static BlockPos upstream(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        if (block instanceof BlockAqueduct) {
            return pos.up();
        }
        IBlockState pump = world.getBlockState(pos.down());
        return block == BWMBlocks.TEMP_LIQUID_SOURCE && pump.getBlock() == BWMBlocks.PUMP ? pos.down().offset(pump.getValue(DirUtils.HORIZONTAL)) : pos;
    }
}
