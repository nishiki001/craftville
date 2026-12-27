package craftville.core.test;

import craftville.core.recipes.MachineRecipe;
import craftville.core.recipes.PackMachine;
import ic2.core.inventory.base.IHasInventory;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Forestry's bio generator really charges IC2 Classic's batteries, and does nothing without fuel. IC2's gasifiers give what their pages say. */
@Mod(modid = "craftvillepowertest", name = "Craftville Power Tests", version = "1", dependencies = "required-after:craftvillecore;after:*")
public class PowerTests {

    private static final String[] FUELS = {"bio.ethanol", "biomass", null};
    private static final int TICKS = 185;
    private final TileEntity[] batteries = new TileEntity[FUELS.length];
    private static final PackMachine[] GASIFIERS = {PackMachine.WOOD_GASIFIER, PackMachine.ELECTRIC_WOOD_GASIFIER};
    private final TileEntity[] gasifiers = new TileEntity[GASIFIERS.length];
    private int tick, failed;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (Loader.isModLoaded("ic2")) {
            MinecraftForge.EVENT_BUS.register(this);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (tick == 0) {
            for (int i = 0; i < FUELS.length; i++) {
                build(i);
            }
            for (int i = 0; i < GASIFIERS.length; i++) {
                gasifiers[i] = gasify(i);
            }
        }
        if (++tick == TICKS) {
            MinecraftForge.EVENT_BUS.unregister(this);
            for (int i = 0; i < FUELS.length; i++) {
                int stored = batteries[i].writeToNBT(new NBTTagCompound()).getInteger("energy");
                FarmTests.LOGGER.info("Power: {} EU from {} in {} ticks", stored, FUELS[i], TICKS);
                check(FUELS[i] == null ? stored == 0 : stored > 100, "a bio generator with " + FUELS[i] + " gave " + stored + " EU");
            }
            for (int i = 0; i < GASIFIERS.length; i++) {
                MachineRecipe page = GASIFIERS[i].recipes().get(0);
                FluidStack gas = gasifiers[i].getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP).drain(100000, true);
                check(gas != null && gas.isFluidStackIdentical(page.fluidsOut.get(0)), GASIFIERS[i] + " made " + (gas == null ? 0 : gas.amount) + " mB of gas");
                check(ItemStack.areItemStacksEqual(((IHasInventory) gasifiers[i]).getStackInSlot(2), page.itemsOut.get(0)), GASIFIERS[i] + " left " + ((IHasInventory) gasifiers[i]).getStackInSlot(2));
            }
            FarmTests.LOGGER.info("Power: {} problems", failed);
        }
    }

    private void build(int number) {
        WorldServer world = DimensionManager.getWorld(0);
        BlockPos pos = world.getSpawnPoint().add(number * 6, 0, -40);
        pos = new BlockPos(pos.getX(), 200, pos.getZ());
        TileEntity generator = place(world, pos, "forestry:engine_generator:0");
        batteries[number] = place(world, pos.east(), "ic2:blockelectric:0");
        if (FUELS[number] != null) {
            int filled = generator.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP).fill(new FluidStack(FluidRegistry.getFluid(FUELS[number]), 5000), true);
            check(filled == 5000, "the generator takes " + filled + " of " + FUELS[number]);
        }
    }

    /** One log, and coal or power to heat it. */
    private static TileEntity gasify(int number) {
        WorldServer world = DimensionManager.getWorld(0);
        BlockPos spawn = world.getSpawnPoint(), pos = new BlockPos(spawn.getX() + number * 6, 200, spawn.getZ() - 50);
        ItemStack machine = GASIFIERS[number].stack();
        TileEntity tile = place(world, pos, machine.getItem().getRegistryName() + ":" + machine.getMetadata());
        IHasInventory slots = (IHasInventory) tile;
        slots.setStackInSlot(0, new ItemStack(number == 0 ? Items.COAL : Items.REDSTONE, 1));
        slots.setStackInSlot(1, new ItemStack(Blocks.LOG));
        return tile;
    }

    private static TileEntity place(WorldServer world, BlockPos pos, String name) {
        ItemStack stack = TestFarm.stack(name, 1);
        IBlockState state = Block.getBlockFromItem(stack.getItem()).getStateFromMeta(stack.getItem().getMetadata(stack.getMetadata()));
        world.setBlockState(pos, state);
        state.getBlock().onBlockPlacedBy(world, pos, state, FakePlayerFactory.getMinecraft(world), stack);
        return world.getTileEntity(pos);
    }

    private void check(boolean right, String problem) {
        if (!right) {
            failed++;
            FarmTests.LOGGER.error("Power FAILED: {}", problem);
        }
    }
}
