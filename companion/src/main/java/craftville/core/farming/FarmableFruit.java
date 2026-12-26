package craftville.core.farming;

import forestry.api.farming.ICrop;
import forestry.api.farming.IFarmable;
import forestry.farming.logic.crops.CropDestroy;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Fruit on a plant that stays. Forestry's orchard walks from block to block along everything that counts as part of
 * such a plant, so the blocks between the ground and the fruit are listed too.
 */
class FarmableFruit implements IFarmable {

    private final Block fruit;
    private final IProperty<Integer> age;
    private final int ripeAge;
    private final Yield yield;
    private final Block after;
    private final int afterAge;
    private final Block[] stand;

    /**
     * A ripe age of -1 means the block has no age: it is ripe as soon as it is there. The after age only counts where the
     * fruit block itself stays; it then keeps the rest of its state.
     */
    FarmableFruit(Block fruit, int ripeAge, Yield yield, Block after, int afterAge, Block... stand) {
        this.fruit = fruit;
        this.age = ripeAge < 0 ? null : FarmableCrop.ageOf(fruit);
        this.ripeAge = ripeAge;
        this.yield = yield;
        this.after = after;
        this.afterAge = afterAge;
        this.stand = stand;
    }

    @Override
    public boolean isSaplingAt(World world, BlockPos pos, IBlockState state) {
        Block block = state.getBlock();
        if (block == fruit) {
            return true;
        }
        for (Block part : stand) {
            if (block == part) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ICrop getCropAt(World world, BlockPos pos, IBlockState state) {
        if (state.getBlock() != fruit || age != null && state.getValue(age) < ripeAge) {
            return null;
        }
        IBlockState picked = after == fruit ? state.withProperty(age, afterAge) : after.getDefaultState();
        return new CropDestroy(world, state, pos, picked) {
            @Override
            protected NonNullList<ItemStack> harvestBlock(World world, BlockPos pos) {
                return yield.of(super.harvestBlock(world, pos), world);
            }
        };
    }

    @Override
    public boolean isGermling(ItemStack stack) {
        return false;
    }

    @Override
    public boolean plantSaplingAt(EntityPlayer player, ItemStack germling, World world, BlockPos pos) {
        return false;
    }

    /** What picking the fruit gives, worked out from what breaking its block would drop. */
    interface Yield {

        Yield NATURAL = (drops, world) -> drops;

        NonNullList<ItemStack> of(NonNullList<ItemStack> drops, World world);

        static Yield only(Item product) {
            return (drops, world) -> {
                NonNullList<ItemStack> kept = NonNullList.create();
                for (ItemStack drop : drops) {
                    if (drop.getItem() == product) {
                        kept.add(drop);
                    }
                }
                return kept;
            };
        }

        static Yield between(Item product, int min, int max) {
            return (drops, world) -> NonNullList.from(ItemStack.EMPTY,
                    new ItemStack(product, min + world.rand.nextInt(max - min + 1)));
        }
    }
}
