package craftville.core.water;

import craftville.core.CraftvilleCore;
import craftville.core.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;

import java.util.Random;

/** The rock a hot spring rises from. It cannot be moved, and it fills the space above again whenever the water is taken. */
public class BlockSpringVent extends Block {

    private static final int REFILL_TIME = 40;

    public BlockSpringVent() {
        super(Material.ROCK);
        setRegistryName(Tags.MOD_ID, "spring_vent");
        setTranslationKey(Tags.MOD_ID + ".spring_vent");
        setSoundType(SoundType.STONE);
        setBlockUnbreakable();
        setResistance(6000000);
    }

    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
        world.scheduleUpdate(pos, this, REFILL_TIME);
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (from.equals(pos.up()) && isEmpty(world, from)) {
            world.scheduleUpdate(pos, this, REFILL_TIME);
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (isEmpty(world, pos.up())) {
            world.setBlockState(pos.up(), CraftvilleCore.HOT_SPRING.getDefaultState());
        }
    }

    private static boolean isEmpty(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return state.getMaterial() == Material.AIR
                || state.getMaterial() == Material.WATER && !(state.getBlock() == CraftvilleCore.HOT_SPRING && state.getValue(BlockFluidBase.LEVEL) == 0);
    }
}
