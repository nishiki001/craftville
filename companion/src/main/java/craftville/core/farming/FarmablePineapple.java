package craftville.core.farming;

import forestry.api.farming.ICrop;
import forestry.api.farming.IFarmable;
import forestry.api.farming.IFarmableInfo;
import forestry.farming.logic.crops.CropDestroy;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

/** Tropicraft's pineapple: the plant grows its fruit as a second block on top, and a new one once that is taken. */
class FarmablePineapple implements IFarmable {

    private final Block block;

    FarmablePineapple(Block block) {
        this.block = block;
    }

    @Override
    public boolean isSaplingAt(World world, BlockPos pos, IBlockState state) {
        return state.getBlock() == block;
    }

    @Override
    public ICrop getCropAt(World world, BlockPos pos, IBlockState state) {
        if (state.getBlock() != block) {
            return null;
        }
        BlockPos top = pos.up();
        IBlockState fruit = world.getBlockState(top);
        return fruit.getBlock() == block ? new CropDestroy(world, fruit, top, Blocks.AIR.getDefaultState()) : null;
    }

    @Override
    public boolean isGermling(ItemStack stack) {
        return stack.getItem() == Item.getItemFromBlock(block);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(new ItemStack(block));
        info.addProducts(new ItemStack(block));
    }

    @Override
    public boolean plantSaplingAt(EntityPlayer player, ItemStack germling, World world, BlockPos pos) {
        return block.canPlaceBlockAt(world, pos)
                && world.setBlockState(pos, block.getDefaultState(), Constants.BlockFlags.DEFAULT);
    }
}
