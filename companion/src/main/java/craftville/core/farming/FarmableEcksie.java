package craftville.core.farming;

import forestry.api.farming.ICrop;
import forestry.farming.logic.crops.Crop;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.Deque;

/** A sapling that never becomes a tree but keeps growing a carpet of leaves, which is trimmed while the sapling stays. */
class FarmableEcksie extends FarmableTree {

    /** How far a sapling spreads its leaves. */
    private static final int REACH = 7;
    private static final int EFFECT_BLOCK_BREAK = 2001;

    FarmableEcksie(ItemStack sapling, Block soil) {
        super(sapling, soil, null);
    }

    @Override
    public ICrop getCropAt(World world, BlockPos pos, IBlockState state) {
        return state.getBlock() == saplingBlock && isOvergrown(world, pos.up()) ? new Leaves(world, pos) : null;
    }

    /** Leaves right above the sapling and no gap left next to them. */
    private static boolean isOvergrown(World world, BlockPos centre) {
        IBlockState leaves = world.getBlockState(centre);
        if (!leaves.getBlock().isLeaves(leaves, world, centre)) {
            return false;
        }
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            BlockPos next = centre.offset(side);
            if (!world.isBlockLoaded(next) || world.isAirBlock(next)) {
                return false;
            }
        }
        return true;
    }

    private static class Leaves extends Crop {

        Leaves(World world, BlockPos sapling) {
            super(world, sapling);
        }

        @Override
        protected boolean isCrop(World world, BlockPos sapling) {
            return isOvergrown(world, sapling.up());
        }

        @Override
        protected NonNullList<ItemStack> harvestBlock(World world, BlockPos sapling) {
            BlockPos centre = sapling.up();
            IBlockState leaves = world.getBlockState(centre);
            ItemStack item = leaves.getBlock().getItem(world, centre, leaves);
            NonNullList<ItemStack> harvested = NonNullList.create();
            Deque<BlockPos> open = new ArrayDeque<>();
            open.add(centre);
            while (!open.isEmpty()) {
                BlockPos pos = open.remove();
                if (Math.abs(pos.getX() - centre.getX()) > REACH || Math.abs(pos.getZ() - centre.getZ()) > REACH || !world.isBlockLoaded(pos)) {
                    continue;
                }
                IBlockState state = world.getBlockState(pos);
                if (state.getBlock() == leaves.getBlock() && ItemStack.areItemsEqual(item, state.getBlock().getItem(world, pos, state))) {
                    world.setBlockToAir(pos);
                    harvested.add(item.copy());
                    for (EnumFacing side : EnumFacing.HORIZONTALS) {
                        open.add(pos.offset(side));
                    }
                }
            }
            world.playEvent(EFFECT_BLOCK_BREAK, centre, Block.getStateId(leaves));
            return harvested;
        }
    }
}
