package craftville.core.test;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.lang.reflect.Field;

/**
 * BuildCraft ships its builder and filler without recipes and the pack's scripts give them one, so this checks that they
 * work: a building is copied with the architect table and built again, and a box is filled. BuildCraft is not on the compile path.
 */
@Mod(modid = "craftvillebuildertest", name = "Craftville Builder Tests", version = "1", dependencies = "required-after:craftvillecore;after:*")
public class BuilderTests {

    private static final int SIZE = 3, LAST_TICK = 150, ROUNDS_PER_TICK = 10;
    private static final long FULL_BATTERY = 16_000_000_000L;

    private int tick;
    private int failed;
    private BlockPos model, copy, unpowered, unstocked, filled;
    private TileEntity architect;
    private TileEntity[] machines;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (Loader.isModLoaded("buildcraftbuilders")) {
            MinecraftForge.EVENT_BUS.register(this);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) throws ReflectiveOperationException {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        WorldServer world = DimensionManager.getWorld(0);
        if (tick == 0) {
            model = world.getSpawnPoint().add(0, 0, 40);
            model = new BlockPos(model.getX(), 200, model.getZ());
            copy = model.east(12);
            unpowered = model.east(24);
            unstocked = model.east(36);
            filled = model.east(48);
            buildModel(world);
            architect = place(world, "buildcraftbuilders:architect", model);
            insert(architect, item("buildcraftbuilders:snapshot", 2, 1));
        } else if (machines == null) {
            ItemStack blueprint = takeBlueprint();
            if (!blueprint.isEmpty()) {
                machines = new TileEntity[]{builder(world, copy, blueprint, true, true), builder(world, unpowered, blueprint, true, false),
                        builder(world, unstocked, blueprint, false, true), filler(world)};
            }
        } else {
            for (int round = 0; round < ROUNDS_PER_TICK; round++) {
                for (TileEntity machine : machines) {
                    ((ITickable) machine).update();
                }
            }
        }
        if (++tick == LAST_TICK) {
            MinecraftForge.EVENT_BUS.unregister(this);
            finish(world);
        }
    }

    private void finish(World world) {
        check(machines != null, "the architect table draws no blueprint");
        for (BlockPos offset : BlockPos.getAllInBox(0, 0, 0, SIZE - 1, SIZE - 1, SIZE - 1)) {
            IBlockState wanted = world.getBlockState(model.add(offset)), built = world.getBlockState(copy.add(offset));
            check(wanted == built, "the builder made " + built + " of " + wanted);
            check(world.isAirBlock(unpowered.add(offset)), "the builder needs no power");
            check(world.isAirBlock(unstocked.add(offset)), "the builder needs no blocks");
            check(world.getBlockState(filled.add(offset)).getBlock() == Blocks.COBBLESTONE, "the filler left a hole");
        }
        FarmTests.LOGGER.info("Builders: {} problems", failed);
    }

    private void check(boolean good, String problem) {
        if (!good) {
            failed++;
            FarmTests.LOGGER.error("Builders FAILED: {}", problem);
        }
    }

    private void buildModel(World world) {
        for (BlockPos floor : BlockPos.getAllInBox(model, model.add(SIZE - 1, 0, SIZE - 1))) {
            world.setBlockState(floor, Blocks.STONEBRICK.getDefaultState());
        }
        world.setBlockState(model.add(0, 1, 0), Blocks.OAK_STAIRS.getDefaultState().withProperty(BlockStairs.FACING, EnumFacing.EAST));
        world.setBlockState(model.add(1, 1, 1), Blocks.GLASS.getDefaultState());
        world.setBlockState(model.add(1, 2, 1), Blocks.GLASS.getDefaultState());
    }

    /** Puts a machine in front of the corner of its box, the way a player would. */
    private static TileEntity place(WorldServer world, String name, BlockPos corner) {
        BlockPos pos = corner.offset(EnumFacing.NORTH);
        IBlockState state = FarmTests.state(name).withProperty(BlockHorizontal.FACING, EnumFacing.NORTH);
        world.setBlockState(pos, state);
        state.getBlock().onBlockPlacedBy(world, pos, state, FakePlayerFactory.getMinecraft(world), ItemStack.EMPTY);
        TileEntity tile = world.getTileEntity(pos);
        if (!name.endsWith("builder")) {
            NBTTagCompound nbt = tile.writeToNBT(new NBTTagCompound()), box = new NBTTagCompound(), pattern = new NBTTagCompound(), kind = new NBTTagCompound();
            BlockPos far = corner.add(SIZE - 1, SIZE - 1, SIZE - 1);
            box.setInteger("xMin", corner.getX());
            box.setInteger("yMin", corner.getY());
            box.setInteger("zMin", corner.getZ());
            box.setInteger("xMax", far.getX());
            box.setInteger("yMax", far.getY());
            box.setInteger("zMax", far.getZ());
            nbt.setTag("box", box);
            nbt.setBoolean("isValid", true);
            kind.setString("kind", "buildcraft:fill");
            pattern.setTag("s", kind);
            nbt.setTag("patternStatement", pattern);
            tile.readFromNBT(nbt);
        }
        return tile;
    }

    private static TileEntity builder(WorldServer world, BlockPos corner, ItemStack blueprint, boolean stocked, boolean powered) throws ReflectiveOperationException {
        TileEntity builder = place(world, "buildcraftbuilders:builder", corner);
        if (stocked) {
            insert(builder, new ItemStack(Blocks.STONEBRICK, SIZE * SIZE));
            insert(builder, new ItemStack(Blocks.OAK_STAIRS));
            insert(builder, new ItemStack(Blocks.GLASS, 2));
        }
        if (powered) {
            power(builder);
        }
        insert(builder, blueprint.copy());
        return builder;
    }

    private TileEntity filler(WorldServer world) throws ReflectiveOperationException {
        TileEntity filler = place(world, "buildcraftbuilders:filler", filled);
        insert(filler, new ItemStack(Blocks.COBBLESTONE, SIZE * SIZE * SIZE));
        power(filler);
        return filler;
    }

    private static void power(TileEntity machine) throws ReflectiveOperationException {
        Field field = machine.getClass().getDeclaredField("battery");
        field.setAccessible(true);
        Object battery = field.get(machine);
        battery.getClass().getMethod("addPower", long.class, boolean.class).invoke(battery, FULL_BATTERY, false);
    }

    private ItemStack takeBlueprint() {
        IItemHandler items = architect.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack taken = items.extractItem(slot, 1, false);
            if (!taken.isEmpty()) {
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void insert(TileEntity machine, ItemStack stack) {
        IItemHandler items = machine.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
        if (!ItemHandlerHelper.insertItem(items, stack, false).isEmpty()) {
            throw new IllegalStateException(machine + " does not take " + stack);
        }
    }

    private static ItemStack item(String name, int meta, int count) {
        return new ItemStack(Item.getByNameOrId(name), count, meta);
    }
}
