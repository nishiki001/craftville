package craftville.core.test;

import craftville.core.CraftvilleCore;
import craftville.core.recipes.MoaDown;
import craftville.core.recipes.PinaColada;
import craftville.core.recipes.StoneMacerator;
import craftville.core.recipes.WorldBosses;
import craftville.core.water.HotSpring;
import craftville.core.water.SpringGenerator;
import forestry.api.recipes.RecipeManagers;
import ic2.api.classic.recipe.ClassicRecipes;
import ic2.api.classic.recipe.machine.IMachineRecipeList;
import ic2.core.block.machine.low.TileEntityStoneMacerator;
import mods.railcraft.api.charge.Charge;
import mods.railcraft.api.crafting.Crafters;
import mods.railcraft.common.blocks.structures.TileTankWater;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.oredict.OreDictionary;
import net.tropicraft.core.common.drinks.Drink;
import net.tropicraft.core.common.drinks.MixerRecipes;
import zmaster587.advancedRocketry.tile.multiblock.machine.TileChemicalReactor;
import zmaster587.libVulpes.interfaces.IRecipe;
import zmaster587.libVulpes.recipe.RecipesMachine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Hot springs, what aqueducts do with their water and with a river's, and the machines whose recipes the pack changed.
 * The channels are built high above the ground and filled by the game itself.
 */
@Mod(modid = "craftvillewatertest", name = "Craftville Water Tests", version = "1", dependencies = "required-after:craftvillecore;after:*")
public class WaterTests {

    private static final int CHANNEL = 4, WATER_ARRIVES = 175, LAST_TICK = 185, BATH_TIME = 700, GRINDING_TIME = 400, HATCH_TIME = 6000, ORES = 40, TANK_TIME = 40;
    private static final double CRUSHER_DRAW = 160, CRUSHER_TIME = 100;

    private WorldServer world;
    private int tick, failed;
    private BlockPos hot, cold, cut, tank, dryTank;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (Loader.isModLoaded("betterwithaddons") && Loader.isModLoaded("railcraft") && Loader.isModLoaded("ic2")
                && Loader.isModLoaded("advancedrocketry") && Loader.isModLoaded("buildcraftenergy") && Loader.isModLoaded("extratrees") && Loader.isModLoaded("tropicraft")
                && Loader.isModLoaded("aether_legacy") && Loader.isModLoaded("atum")) {
            MinecraftForge.EVENT_BUS.register(this);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (tick == 0) {
            world = DimensionManager.getWorld(0);
            BlockPos spawn = world.getSpawnPoint();
            BlockPos start = new BlockPos(spawn.getX(), 220, spawn.getZ() - 60);
            hot = bath(start, true);
            cold = bath(start.south(12), false);
            cut = bath(start.south(24), true);
            tank = tank(start.south(36), true);
            dryTank = tank(start.south(48), false);
            stoneMacerator();
            rockCrusher();
            rocketFuel();
            batteries();
            pinaColada();
            bosses();
            moa();
            generator();
        } else if (tick == WATER_ARRIVES) {
            baths();
        }
        if (++tick == LAST_TICK) {
            MinecraftForge.EVENT_BUS.unregister(this);
            run(tank.west(), TANK_TIME);
            run(dryTank.west(), TANK_TIME);
            check(water(tank) >= 200, "the aqueduct brings the tank no water: " + water(tank));
            check(water(dryTank) < 200, "the tank fills without an aqueduct: " + water(dryTank));
            FarmTests.LOGGER.info("Water: {} problems", failed);
        }
    }

    /** A source, a channel with a step down in the middle, and a ring of channel around the place it leads to, which is returned. */
    private BlockPos channel(BlockPos start, boolean spring, boolean ring) {
        BlockPos end = start.add(CHANNEL + 2, -1, 0);
        for (BlockPos pos : BlockPos.getAllInBox(start.add(-1, -2, -2), end.add(4, 0, 2))) {
            set(pos, Blocks.STONE);
        }
        for (BlockPos pos : BlockPos.getAllInBox(start.add(-1, 0, -2), start.add(CHANNEL / 2 + 1, 0, 2))) {
            set(pos, Blocks.STONE);
        }
        set(start.down(), spring ? CraftvilleCore.SPRING_VENT : Blocks.STONE);
        set(start, spring ? Blocks.AIR : Blocks.WATER);
        for (int x = 1; x <= CHANNEL; x++) {
            aqueduct(start.add(x, x <= CHANNEL / 2 ? -1 : -2, 0));
        }
        if (ring) {
            for (BlockPos pos : BlockPos.getAllInBox(end.add(-1, -1, -1), end.add(1, -1, 1))) {
                aqueduct(pos.toImmutable());
            }
        }
        return end;
    }

    private BlockPos bath(BlockPos start, boolean spring) {
        BlockPos unit = channel(start, spring, true);
        world.setBlockState(unit, FarmTests.state("betterwithaddons:cherrybox"));
        if (!spring) {
            set(unit.down(), Blocks.WATER);
            set(unit.up(), Blocks.ICE);
        }
        return unit;
    }

    private BlockPos tank(BlockPos start, boolean connected) {
        BlockPos end = channel(start, false, false);
        // Without a connection stone stays between the channel and the tank.
        BlockPos center = end.add(connected ? 0 : 2, 0, 0);
        for (BlockPos pos : BlockPos.getAllInBox(center.add(-1, -1, -2), center.add(2, 3, 2))) {
            world.setBlockToAir(pos);
        }
        TileTankWater.placeWaterTank(world, center, 0);
        return center;
    }

    private void aqueduct(BlockPos pos) {
        world.setBlockState(pos, FarmTests.state("betterwithaddons:aqueduct"));
        world.setBlockToAir(pos.up());
        world.setBlockToAir(pos.up(2));
    }

    private void set(BlockPos pos, Block block) {
        world.setBlockState(pos, block.getDefaultState());
    }

    private void baths() {
        BlockPos spring = hot.add(-CHANNEL - 2, 1, 0);
        check(world.getBlockState(spring).getBlock() == CraftvilleCore.HOT_SPRING, "the vent makes no spring");
        check(world.getBlockState(spring.add(CHANNEL, -1, 0)).getBlock().getRegistryName().getPath().equals("aqueduct_water"), "hot water does not run in an aqueduct");
        check(HotSpring.heats(world, hot), "the spring does not reach the soaking unit");
        check(!HotSpring.heats(world, cold), "river water is taken for hot");
        for (BlockPos unit : new BlockPos[]{hot, cold, cut}) {
            check(items(unit).insertItem(0, new ItemStack(Items.CLAY_BALL, 4), false).isEmpty(), "the soaking unit takes no clay");
        }
        set(cut.add(1 - CHANNEL, 0, 0), Blocks.STONE);
        // What is left behind the stone dries up, one block after the other.
        for (int x = 2 - CHANNEL; x < 0; x++) {
            BlockPos water = cut.add(x, 0, 0);
            world.getBlockState(water).getBlock().updateTick(world, water, world.getBlockState(water), world.rand);
        }
        run(hot, BATH_TIME);
        run(cold, BATH_TIME);
        run(cut, BATH_TIME);
        check(made(hot).getItem() == CraftvilleCore.SPRING_SALT, "no salt from hot water: " + made(hot));
        check(made(cold).isEmpty(), "cold water makes " + made(cold));
        check(made(cut).isEmpty(), "a cut aqueduct makes " + made(cut));

        TileEntity unit = world.getTileEntity(spring.add(CHANNEL, -1, 0));
        NBTTagCompound saved = unit.writeToNBT(new NBTTagCompound());
        check(saved.getBoolean("craftvilleHot"), "the aqueduct forgets that its water is hot");
        items(hot).extractItem(0, 64, false);
        items(hot).extractItem(1, 64, false);
        items(hot).insertItem(0, new ItemStack(Blocks.SPONGE), false);
        run(hot, BATH_TIME);
        check(made(hot).isEmpty(), "a unit without a pool and ice soaks " + made(hot));
        // An ordinary recipe still works in either.
        items(cold).extractItem(0, 64, false);
        items(cold).insertItem(0, new ItemStack(Blocks.SPONGE), false);
        run(cold, BATH_TIME);
        check(!made(cold).isEmpty(), "cold water soaks nothing any more");
        set(hot.east(), Blocks.STONE);
        check(HotSpring.isHot(world, hot.west()) && HotSpring.isHot(world, hot.north()) && HotSpring.isHot(world, hot.south()), "a stone at one side cools the others");
        check(!HotSpring.heats(world, hot), "hot water on three sides is enough");
        // Nobody can take the spring away.
        check(CraftvilleCore.HOT_SPRING.drain(world, spring, true) == null && !CraftvilleCore.HOT_SPRING.canDrain(world, spring), "a pump takes the spring");
        world.setBlockToAir(spring);
        CraftvilleCore.SPRING_VENT.updateTick(world, spring.down(), world.getBlockState(spring.down()), world.rand);
        check(world.getBlockState(spring) == CraftvilleCore.HOT_SPRING.getDefaultState(), "the spring does not come back");
    }

    private void run(BlockPos machine, int ticks) {
        for (int n = 0; n < ticks; n++) {
            ((ITickable) world.getTileEntity(machine)).update();
        }
    }

    private IItemHandler items(BlockPos machine) {
        return world.getTileEntity(machine).getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
    }

    private ItemStack made(BlockPos machine) {
        return items(machine).getStackInSlot(1);
    }

    private int water(BlockPos center) {
        IFluidHandler fluids = world.getTileEntity(center).getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, EnumFacing.UP);
        return fluids == null || fluids.getTankProperties()[0].getContents() == null ? 0 : fluids.getTankProperties()[0].getContents().amount;
    }

    /** Ore becomes one dust and sometimes two, clay becomes dust here and nowhere else, and what it has no recipe for stays out. */
    private void stoneMacerator() {
        BlockPos pos = world.getSpawnPoint().up(120);
        world.setBlockState(pos, Block.getBlockFromName("ic2:blockmachinelv").getStateFromMeta(15));
        TileEntityStoneMacerator machine = (TileEntityStoneMacerator) world.getTileEntity(pos);
        check(machine.getRecipeList() == StoneMacerator.RECIPES, "the stone macerator shows other recipes");
        IItemHandler input = machine.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.WEST);
        check(!ItemHandlerHelper.insertItem(input, new ItemStack(Blocks.OBSIDIAN), true).isEmpty(), "the stone macerator takes obsidian");
        check(ItemHandlerHelper.insertItem(input, new ItemStack(Blocks.IRON_ORE), true).isEmpty(), "the stone macerator takes no ore");
        machine.setStackInSlot(0, new ItemStack(Items.COAL, 64));
        machine.setStackInSlot(1, new ItemStack(Blocks.IRON_ORE, ORES));
        run(pos, GRINDING_TIME * ORES + 1);
        int dust = machine.getStackInSlot(2).getCount();
        check(machine.getStackInSlot(1).isEmpty() && dust > ORES * 5 / 4 && dust < ORES * 7 / 4, ORES + " ores became " + machine.getStackInSlot(2));
        machine.setStackInSlot(2, ItemStack.EMPTY);
        machine.setStackInSlot(1, new ItemStack(Blocks.CLAY));
        run(pos, GRINDING_TIME + 1);
        check(machine.getStackInSlot(2).getCount() == 2, "clay became " + machine.getStackInSlot(2));
        check(ClassicRecipes.macerator.getRecipeInAndOutput(new ItemStack(Blocks.CLAY), true) == null, "the electric macerator grinds clay");
        IMachineRecipeList.RecipeEntry clean = ClassicRecipes.macerator.getRecipeInAndOutput(new ItemStack(Blocks.IRON_ORE), true);
        check(clean != null && clean.getOutput().getAllOutputs().get(0).getCount() == 2, "the electric macerator no longer doubles ore");
    }

    /** One recipe for every ore, with more than one kind of product. */
    private void rockCrusher() {
        for (String ore : new String[]{"oreIron", "oreGold", "oreCopper", "oreTin", "oreSilver", "oreLead", "oreNickel", "oreZinc"}) {
            ItemStack input = OreDictionary.getOres(ore).get(0);
            long recipes = Crafters.rockCrusher().getRecipes().stream().filter(recipe -> recipe.getInput().apply(input)).count();
            check(recipes == 1, "the rock crusher has " + recipes + " recipes for " + ore);
            Crafters.rockCrusher().getRecipe(input).ifPresent(recipe -> check(recipe.getOutputs().size() == 3
                    && recipe.getOutputs().stream().noneMatch(output -> output.getOutput().isEmpty()), ore + " gives " + recipe.getOutputs().size() + " products"));
        }
    }

    /** One of them alone keeps a rock crusher at full pace for a stack of ores, and an empty one gives nothing. */
    private void batteries() {
        BlockPos pos = world.getSpawnPoint().up(130);
        for (String name : new String[]{"battery_nickel_iron", "battery_zinc_silver"}) {
            pos = pos.up(2);
            world.setBlockState(pos, FarmTests.state("railcraft:" + name));
            Charge.IAccess battery = Charge.distribution.network(world).access(pos);
            battery.getBattery().ifPresent(store -> store.setCharge(store.getCapacity()));
            double drawn = battery.removeCharge(CRUSHER_DRAW);
            check(drawn == CRUSHER_DRAW, name + " gives a crusher only " + drawn);
            check(battery.getBattery().map(store -> store.getCapacity() / CRUSHER_DRAW / CRUSHER_TIME).orElse(0D) > 60, name + " does not last for 60 ores");
            battery.getBattery().ifPresent(store -> store.setCharge(0));
            check(battery.removeCharge(CRUSHER_DRAW) == 0, name + " gives power when it is empty");
        }
    }

    /** Oil and oxygen make rocket fuel, and hydrogen does not. */
    private void rocketFuel() {
        List<IRecipe> recipes = RecipesMachine.getInstance().getRecipes(TileChemicalReactor.class);
        List<String> ways = new ArrayList<>();
        for (IRecipe recipe : recipes) {
            if (recipe.getFluidOutputs().stream().anyMatch(fluid -> fluid.getFluid().getName().equals("rocketfuel"))) {
                recipe.getFluidIngredients().forEach(fluid -> ways.add(fluid.getFluid().getName()));
            }
        }
        check(ways.equals(Arrays.asList("oxygen", "fuel_light")), "rocket fuel is made of " + ways);
        check(recipes.size() > 100, "the chemical reactor lost its other recipes: " + recipes.size());
    }

    /** Only the right drink takes a player along, and only for as long as it makes dizzy. */
    private void pinaColada() {
        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        check(!PinaColada.hasJustDrunk(player), "a sober player goes to the Tropics");
        drink(player, new ItemStack(Items.FISH, 1, 3));
        drink(player, MixerRecipes.getItemStack(Drink.lemonade));
        check(!PinaColada.hasJustDrunk(player), "any food or drink leads to the Tropics");
        drink(player, MixerRecipes.getItemStack(Drink.pinaColada));
        check(PinaColada.hasJustDrunk(player), "a piña colada does not lead to the Tropics");
        long now = world.getTotalWorldTime();
        world.getWorldInfo().setWorldTotalTime(now + 300);
        check(!PinaColada.hasJustDrunk(player), "a piña colada works for ever");
        world.getWorldInfo().setWorldTotalTime(now);
        ItemStack bamboo = new ItemStack(Item.getByNameOrId("tropicraft:bundle"), 1, 1);
        check(ClassicRecipes.sawMill.getRecipeInAndOutput(bamboo, true) != null, "the sawmill cuts no mugs");
        long mixes = RecipeManagers.carpenterManager.recipes().stream().filter(recipe -> ItemStack.areItemStacksEqual(recipe.getCraftingGridRecipe().getOutput(), MixerRecipes.getItemStack(Drink.pinaColada))).count();
        check(mixes == 1, "the carpenter has " + mixes + " recipes for a piña colada");
    }

    /** Each boss leaves its part, once, and nothing else does. */
    private void bosses() {
        List<EntityItem> drops = new ArrayList<>();
        WorldBosses.parts().forEach((name, part) -> {
            check(EntityList.isRegistered(name), "there is no boss " + name);
            MinecraftForge.EVENT_BUS.post(new LivingDropsEvent((EntityLivingBase) EntityList.createEntityByIDFromName(name, world), DamageSource.GENERIC, drops, 0, true));
            check(drops.size() == 1 && drops.get(0).getItem().getItem() == part, name + " leaves " + drops);
            drops.clear();
        });
        check(WorldBosses.parts().size() == 4, "not all bosses leave something: " + WorldBosses.parts());
        MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(new EntityCow(world), DamageSource.GENERIC, drops, 0, true));
        check(drops.stream().noneMatch(drop -> WorldBosses.parts().containsValue(drop.getItem().getItem())), "a cow leaves " + drops);
    }

    /** An egg in a warm incubator becomes a moa and some down. */
    private void moa() {
        BlockPos nest = world.getSpawnPoint().up(140);
        world.setBlockState(nest, FarmTests.state("aether_legacy:incubator"));
        IInventory incubator = (IInventory) world.getTileEntity(nest);
        incubator.setInventorySlotContents(0, new ItemStack(Item.getByNameOrId("aether_legacy:ambrosium_torch"), 64));
        incubator.setInventorySlotContents(1, new ItemStack(Item.getByNameOrId("aether_legacy:moa_egg")));
        run(nest, HATCH_TIME);
        int down = world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(nest).grow(3)).stream().map(EntityItem::getItem)
                .filter(stack -> stack.getItem() == CraftvilleCore.MOA_DOWN).mapToInt(ItemStack::getCount).sum();
        check(down == MoaDown.PER_MOA, "a moa leaves " + down + " down");
        world.setBlockToAir(nest);
    }

    private static void drink(EntityPlayer player, ItemStack stack) {
        MinecraftForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Finish(player, stack, 0, ItemStack.EMPTY));
    }

    /** Springs stand on level ground only, and the land around the spawn has some. */
    private void generator() {
        BlockPos site = world.getSpawnPoint().add(-60, 0, -60);
        site = new BlockPos(site.getX(), 200, site.getZ());
        for (BlockPos pos : BlockPos.getAllInBox(site.add(-6, 0, -6), site.add(6, 0, 6))) {
            set(pos, Blocks.GRASS);
        }
        check(SpringGenerator.build(world, site.getX(), site.getZ(), new Random(1)), "no spring on level ground");
        check(world.getBlockState(site).getBlock() == CraftvilleCore.SPRING_VENT && world.getBlockState(site.up()).getBlock() == CraftvilleCore.HOT_SPRING, "the spring has no water");
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            int edge = 1;
            while (world.getBlockState(site.up().offset(side, edge)).getBlock() == CraftvilleCore.HOT_SPRING) {
                edge++;
            }
            check(world.getBlockState(site.up().offset(side, edge)).isFullCube(), "the pool is open to the " + side);
        }
        set(site.add(20, 5, 0), Blocks.GRASS);
        check(!SpringGenerator.build(world, site.getX() + 20, site.getZ(), new Random(1)), "a spring on a cliff");

        int springs = 0, chunks = 0;
        for (Chunk chunk : world.getChunkProvider().getLoadedChunks()) {
            chunks++;
            for (BlockPos pos : BlockPos.getAllInBox(new BlockPos(0, 50, 0), new BlockPos(15, 140, 15))) {
                if (chunk.getBlockState(pos).getBlock() == CraftvilleCore.SPRING_VENT) {
                    springs++;
                }
            }
        }
        FarmTests.LOGGER.info("Water: {} vents in {} chunks", springs, chunks);
    }

    private void check(boolean good, String problem) {
        if (!good) {
            failed++;
            FarmTests.LOGGER.error("Water FAILED: {}", problem);
        }
    }
}
