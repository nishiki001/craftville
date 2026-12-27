package craftville.core.water;

import craftville.core.Tags;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** The water of a hot spring. No pump or tank takes it: it cools down on the way, unless it runs in an aqueduct. */
public class BlockHotSpring extends BlockFluidClassic {

    private static final int KELVIN = 340, BATH_TIME = 100, BATH_CHECK = 40;

    public BlockHotSpring() {
        super(fluid(), Material.WATER);
        setRegistryName(Tags.MOD_ID, "hot_spring");
        setTranslationKey(Tags.MOD_ID + ".hot_spring");
    }

    private static Fluid fluid() {
        Fluid fluid = new Fluid("hot_spring_water", new ResourceLocation(Tags.MOD_ID, "blocks/spring_still"), new ResourceLocation(Tags.MOD_ID, "blocks/spring_flow"));
        FluidRegistry.registerFluid(fluid.setTemperature(KELVIN));
        return fluid;
    }

    @Override
    public boolean canDrain(World world, BlockPos pos) {
        return false;
    }

    @Override
    public FluidStack drain(World world, BlockPos pos, boolean doDrain) {
        return null;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        super.onEntityCollision(world, pos, state, entity);
        if (!world.isRemote && entity instanceof EntityPlayer && entity.ticksExisted % BATH_CHECK == 0) {
            ((EntityPlayer) entity).addPotionEffect(new PotionEffect(MobEffects.REGENERATION, BATH_TIME, 0, true, false));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        steam(world, pos, random);
    }

    @SideOnly(Side.CLIENT)
    public static void steam(World world, BlockPos pos, Random random) {
        if (world.isAirBlock(pos.up())) {
            world.spawnParticle(EnumParticleTypes.CLOUD, pos.getX() + random.nextDouble(), pos.getY() + 1, pos.getZ() + random.nextDouble(), 0, 0.08, 0);
        }
    }
}
