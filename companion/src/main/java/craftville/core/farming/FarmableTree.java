package craftville.core.farming;

import forestry.api.farming.ICrop;
import forestry.farming.logic.crops.CropDestroy;
import forestry.farming.logic.farmables.FarmableSapling;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A sapling that is only planted on ground it can grow on, instead of popping off or standing there forever. */
class FarmableTree extends FarmableSapling {

    @Nullable
    private final Block onlySoil;
    @Nullable
    private final Block trunk;

    /** Without a soil of its own the sapling goes wherever its block can stay. A trunk is only named if it is no wood. */
    FarmableTree(ItemStack sapling, @Nullable Block onlySoil, @Nullable Block trunk) {
        super(sapling, new ItemStack[0], false);
        this.onlySoil = onlySoil;
        this.trunk = trunk;
    }

    ItemStack getSapling() {
        return germling;
    }

    @Override
    public ICrop getCropAt(World world, BlockPos pos, IBlockState state) {
        if (trunk == null) {
            return super.getCropAt(world, pos, state);
        }
        return state.getBlock() == trunk ? new CropDestroy(world, state, pos) : null;
    }

    @Override
    public boolean plantSaplingAt(EntityPlayer player, ItemStack sapling, World world, BlockPos pos) {
        boolean suitable = onlySoil == null
                ? ((BlockBush) saplingBlock).canBlockStay(world, pos, saplingBlock.getDefaultState())
                : world.getBlockState(pos.down()).getBlock() == onlySoil;
        return suitable && super.plantSaplingAt(player, sapling, world, pos);
    }
}
