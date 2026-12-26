package craftville.core.farming;

import forestry.api.farming.IFarmable;
import forestry.farming.logic.farmables.FarmableAgingCrop;
import forestry.farming.logic.farmables.FarmableSapling;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.properties.IProperty;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A crop on soil. Forestry's own version just sets the block; this one uses the seed the way the farm's owner would, so
 * the crop's own rules hold: the right soil, and for Millénaire that a village has taught the owner to grow it.
 */
class FarmableCrop extends FarmableAgingCrop {

    /** Forestry already plants its saplings by using the item, which works for any seed. */
    private final IFarmable planter;

    FarmableCrop(ItemStack seed, BlockBush block, int ripeAge) {
        super(seed, block, ageOf(block), ripeAge, 0);
        planter = new FarmableSapling(seed, new ItemStack[0]);
    }

    @SuppressWarnings("unchecked")
    static IProperty<Integer> ageOf(Block block) {
        return (IProperty<Integer>) block.getBlockState().getProperty("age");
    }

    @Override
    public boolean plantSaplingAt(EntityPlayer player, ItemStack seed, World world, BlockPos pos) {
        return canStand(world, pos) && planter.plantSaplingAt(player, seed, world, pos);
    }

    protected boolean canStand(World world, BlockPos pos) {
        return ((BlockBush) cropBlock).canBlockStay(world, pos, cropBlock.getDefaultState());
    }
}
