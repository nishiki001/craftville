package craftville.core.mixin;

import betterwithaddons.block.BlockAqueductWater;
import craftville.core.water.BlockHotSpring;
import craftville.core.water.HotSpring;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

/** Hot water in an aqueduct steams like the spring. */
@Mixin(value = BlockAqueductWater.class, remap = false)
abstract class AqueductLookMixin extends BlockFluidClassic {

    AqueductLookMixin(Fluid fluid, Material material) {
        super(fluid, material);
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        super.randomDisplayTick(state, world, pos, random);
        if (HotSpring.isHot(world, pos)) {
            BlockHotSpring.steam(world, pos, random);
        }
    }
}
