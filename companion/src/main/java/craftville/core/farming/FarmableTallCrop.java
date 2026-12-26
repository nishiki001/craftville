package craftville.core.farming;

import forestry.api.farming.ICrop;
import forestry.farming.logic.crops.CropDestroy;
import net.minecraft.block.BlockBush;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

/** A crop of two blocks that only stands as a pair and gives its harvest once, from the lower one. */
class FarmableTallCrop extends FarmableCrop {

    private final IBlockState plantedTop;

    FarmableTallCrop(ItemStack seed, BlockBush block, int ripeAge) {
        super(seed, block, ripeAge);
        plantedTop = block.getDefaultState().cycleProperty(block.getBlockState().getProperty("half"));
    }

    /** The lower half only stays under an upper one, which planting the seed adds, so it needs the room for it. */
    @Override
    protected boolean canStand(World world, BlockPos pos) {
        return world.isAirBlock(pos.up());
    }

    @Override
    public ICrop getCropAt(World world, BlockPos pos, IBlockState state) {
        if (state.getBlock() != cropBlock || state.getValue(ageProperty) < minHarvestAge || world.getBlockState(pos.down()).getBlock() == cropBlock) {
            return null;
        }
        return new CropDestroy(world, state, pos, getReplantState(state), germling) {
            @Override
            protected NonNullList<ItemStack> harvestBlock(World world, BlockPos pos) {
                NonNullList<ItemStack> harvest = super.harvestBlock(world, pos);
                world.setBlockState(pos.up(), plantedTop, Constants.BlockFlags.SEND_TO_CLIENTS);
                return harvest;
            }
        };
    }
}
