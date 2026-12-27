package craftville.core.gems;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import java.util.Random;

/** The gems of one world in its own rock. The rock is one picture and the gems lie on top of it. */
public class BlockWorldGemOre extends BlockWorldGem {

    BlockWorldGemOre(Realm realm) {
        super(GemKind.ORE, realm);
        setHarvestLevel("pickaxe", realm.harvestLevel);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return WorldGems.GEM;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return getGem(state).ordinal();
    }

    /** As with vanilla's diamonds. */
    @Override
    public int quantityDroppedWithBonus(int fortune, Random random) {
        return fortune > 0 ? Math.max(1, random.nextInt(fortune + 2)) : 1;
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        return 3 + realm.ordinal() + RANDOM.nextInt(4);
    }
}
