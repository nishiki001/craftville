package craftville.core.farming;

import forestry.api.farming.FarmDirection;
import forestry.api.farming.IFarmHousing;
import forestry.api.farming.IFarmProperties;
import forestry.api.farming.IFarmable;
import forestry.farming.logic.FarmLogicArboreal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A tree farm that also feeds its saplings from the farm's resource slots. */
class FarmLogicTended extends FarmLogicArboreal {

    private final SpecialFarm farm;
    private final ItemStack icon;
    /** Empty if these saplings need no feeding. */
    private final ItemStack food;

    FarmLogicTended(IFarmProperties properties, boolean manual, SpecialFarm farm, ItemStack icon, ItemStack food) {
        super(properties, manual);
        this.farm = farm;
        this.icon = icon;
        this.food = food;
    }

    @Override
    public String getUnlocalizedName() {
        return farm.getTranslationKey();
    }

    @Override
    public ItemStack getIconItemStack() {
        return icon;
    }

    @Override
    public boolean isAcceptedResource(ItemStack stack) {
        return super.isAcceptedResource(stack) || !food.isEmpty() && ItemStack.areItemsEqual(food, stack);
    }

    @Override
    public boolean cultivate(World world, IFarmHousing housing, BlockPos pos, FarmDirection direction, int extent) {
        return super.cultivate(world, housing, pos, direction, extent) || feed(world, housing, pos.up(), direction, extent);
    }

    private boolean feed(World world, IFarmHousing housing, BlockPos start, FarmDirection direction, int extent) {
        if (food.isEmpty()) {
            return false;
        }
        NonNullList<ItemStack> portion = NonNullList.withSize(1, food);
        if (!housing.getFarmInventory().hasResources(portion)) {
            return false;
        }
        for (int i = 0; i < extent; i++) {
            BlockPos pos = translateWithOffset(start, direction, i);
            if (!world.isBlockLoaded(pos)) {
                return false;
            }
            IBlockState state = world.getBlockState(pos);
            if (isSapling(world, pos, state) && farm.feeding.feed(world, pos, state)) {
                housing.getFarmInventory().removeResources(portion);
                return true;
            }
        }
        return false;
    }

    private boolean isSapling(World world, BlockPos pos, IBlockState state) {
        for (IFarmable plant : getFarmables()) {
            if (plant.isSaplingAt(world, pos, state)) {
                return true;
            }
        }
        return false;
    }
}
