package craftville.core.test;

import forestry.api.circuits.ChipsetManager;
import forestry.api.circuits.ICircuit;
import forestry.api.circuits.ICircuitLayout;
import forestry.api.recipes.IFabricatorRecipe;
import forestry.api.recipes.RecipeManagers;
import forestry.core.circuits.EnumCircuitBoardType;
import forestry.core.circuits.ItemCircuitBoard;
import forestry.core.circuits.SolderManager;
import net.minecraft.nbt.NBTTagCompound;
import java.util.Arrays;
import com.mojang.authlib.GameProfile;
import forestry.api.core.ForestryAPI;
import forestry.api.farming.FarmDirection;
import forestry.core.utils.PlayerUtil;
import forestry.farming.multiblock.IFarmControllerInternal;
import forestry.farming.multiblock.InventoryFarm;
import forestry.farming.tiles.TileFarm;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

/** One assembled 3x4x3 multi-farm on its own platform, run with endless water and fertilizer. */
class TestFarm {

    static final String WOOD = "any wood";
    static final String LEAVES = "any leaves";
    private static final int RADIUS = 9;
    /** While it is being laid out, Forestry's farm may still turn a planted tile into water, which frees that seed. */
    private static final int WATER_TILES = 16;
    private static final int UNTOUCHED_ROUNDS = 1500;
    private static final int TUBE_INGREDIENTS = 7;

    interface Planter {
        void plant(World world, BlockPos soil);
    }

    private final String logic;
    private final String seed;
    private final String soil;
    private final String product;
    private final Planter planter;
    private final Set<String> collected = new TreeSet<>();
    private BlockPos centre;
    private IFarmControllerInternal farm;
    private int harvested;
    private int rounds;
    private final Map<UUID, String> loose = new HashMap<>();
    private int seedsLeft = -1;
    private String error;
    private boolean taught = true;
    private String food;
    private boolean starved;
    private int enough = 40;
    private int dimension;

    /** Without a product the farm is expected to leave its seeds alone; without a seed the planter sets up the plants. */
    TestFarm(String logic, String seed, String soil, String product, Planter planter) {
        this.logic = logic;
        this.seed = seed;
        this.soil = soil;
        this.product = product;
        this.planter = planter;
    }

    /** Millénaire only lets a player plant what a village taught them; this farm's owner has learned nothing. */
    TestFarm ownedByStranger() {
        taught = false;
        return this;
    }

    /** The farm is set up by soldering this tube onto a circuit board. The tube's farm feeds its plants, if it needs to. */
    TestFarm fedWith(String food) {
        this.food = food;
        return this;
    }

    /** Nothing to feed the plants with: they are expected to be planted and never to grow. */
    TestFarm starved() {
        starved = true;
        return this;
    }

    TestFarm enough(int products) {
        enough = products;
        return this;
    }

    TestFarm inDimension(int dimension) {
        this.dimension = dimension;
        return this;
    }

    int getDimension() {
        return dimension;
    }

    private boolean growsTrees() {
        return !logic.equals("farmCrops") && !logic.equals("farmOrchard");
    }

    private void setOwner(World world) {
        String name = taught ? "Farmer" : "Stranger";
        farm.getOwnerHandler().setOwner(new GameProfile(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)), name));
        if (!taught || seed == null || !seed.startsWith("millenaire:")) {
            return;
        }
        try {
            Item item = stack(seed, 1).getItem();
            Object cropKey = item.getClass().getField("cropKey").get(item);
            Object village = Class.forName("org.millenaire.common.forge.Mill").getMethod("getMillWorld", World.class).invoke(null, world);
            EntityPlayer owner = PlayerUtil.getFakePlayer(world, farm.getOwnerHandler().getOwner());
            Object profile = village.getClass().getMethod("getProfile", EntityPlayer.class).invoke(village, owner);
            profile.getClass().getMethod("setTag", String.class).invoke(profile, "cropplanting_" + cropKey);
        } catch (ReflectiveOperationException e) {
            error = "could not teach the owner: " + e;
        }
    }

    void build(World world, BlockPos centre) {
        this.centre = centre;
        for (BlockPos pos : BlockPos.getAllInBox(centre.add(-RADIUS, 0, -RADIUS), centre.add(RADIUS, 0, RADIUS))) {
            world.setBlockState(pos, Blocks.STONEBRICK.getDefaultState(), 2);
        }
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("forestry", "ffarm"));
        for (BlockPos pos : BlockPos.getAllInBox(centre.add(-1, 0, -1), centre.add(1, 3, 1))) {
            boolean gearbox = pos.equals(centre.add(1, 0, 0));
            world.setBlockState(pos, block.getStateFromMeta(gearbox ? 2 : 0), 3);
        }
        if (planter != null) {
            try {
                for (int side : new int[]{-4, 4}) {
                    planter.plant(world, centre.add(side, 1, 0));
                    planter.plant(world, centre.add(0, 1, side));
                }
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            }
        }
    }

    void run(World world) {
        if (farm == null && !assemble(world)) {
            return;
        }
        rounds++;
        IInventory inventory = farm.getInternalInventory();
        farm.getTankManager().fill(new FluidStack(FluidRegistry.WATER, 10000), true);
        inventory.setInventorySlotContents(InventoryFarm.SLOT_FERTILIZER, stack("forestry:fertilizer_compound", 64));
        if (soil != null) {
            inventory.setInventorySlotContents(InventoryFarm.SLOT_RESOURCES_1, stack(soil, 64));
        }
        if (food != null) {
            inventory.setInventorySlotContents(InventoryFarm.SLOT_RESOURCES_1 + 1, stack(food, 64));
        }
        if (seed != null && (product != null && !starved || rounds == 1)) {
            inventory.setInventorySlotContents(InventoryFarm.SLOT_GERMLINGS_1, stack(seed, 64));
        }
        farm.doWork();
        for (int i = 0; i < InventoryFarm.SLOT_PRODUCTION_COUNT; i++) {
            ItemStack stack = inventory.removeStackFromSlot(InventoryFarm.SLOT_PRODUCTION_1 + i);
            if (!stack.isEmpty()) {
                collected.add(stack.getItem().getRegistryName() + ":" + stack.getMetadata());
                harvested += isProduct(stack) ? stack.getCount() : 0;
            }
        }
        seedsLeft = inventory.getStackInSlot(InventoryFarm.SLOT_GERMLINGS_1).getCount();
        growPlants(world);
        if (!growsTrees()) {
            for (EntityItem item : world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(centre).grow(RADIUS + 1, 8, RADIUS + 1))) {
                loose.putIfAbsent(item.getUniqueID(), item.getItem() + " at " + new BlockPos(item).subtract(centre) + " in round " + rounds);
            }
        }
    }

    private boolean assemble(World world) {
        if (error == null) {
            TileFarm tile = (TileFarm) world.getTileEntity(centre.add(1, 0, 0));
            farm = tile.getMultiblockLogic().getController();
            if (!farm.isAssembled()) {
                error = "farm did not assemble: " + farm.getLastValidationError();
            } else if (seed != null && stack(seed, 1).isEmpty()) {
                error = "no item " + seed;
            } else if (soil != null && stack(soil, 1).isEmpty()) {
                error = "no item " + soil;
            } else {
                setOwner(world);
                if (logic.startsWith("tube ")) {
                    error = solder();
                } else {
                    for (FarmDirection direction : FarmDirection.values()) {
                        farm.setFarmLogic(direction, ForestryAPI.farmRegistry.getProperties(logic).getLogic(false));
                    }
                }
            }
        }
        return error == null;
    }

    /** Puts a board with four of the tubes into the farm, the way a player's soldering iron makes one. */
    private String solder() {
        ItemStack tube = stack(logic.substring(5), 1);
        ICircuitLayout layout = ChipsetManager.circuitRegistry.getLayout(planter == null ? "forestry.farms.managed" : "forestry.farms.manual");
        ICircuit circuit = SolderManager.getCircuit(layout, tube);
        if (circuit == null) {
            return "no circuit for " + tube;
        }
        ICircuit[] circuits = new ICircuit[FarmDirection.values().length];
        Arrays.fill(circuits, circuit);
        ItemStack board = ItemCircuitBoard.createCircuitboard(EnumCircuitBoardType.INTRICATE, layout, circuits);
        // Through NBT, as after a restart.
        farm.setSocket(0, new ItemStack(board.writeToNBT(new NBTTagCompound())));
        boolean craftable = RecipeManagers.fabricatorManager.recipes().stream()
                .anyMatch(recipe -> ItemStack.areItemsEqual(recipe.getRecipeOutput(), tube) && hasIngredients(recipe));
        return craftable ? null : "no recipe for " + tube;
    }

    private static boolean hasIngredients(IFabricatorRecipe recipe) {
        long filled = recipe.getIngredients().stream()
                .filter(choices -> choices.stream().anyMatch(stack -> !stack.isEmpty())).count();
        return recipe.getLiquid() != null && filled == TUBE_INGREDIENTS;
    }

    /** The plants' own random growth, only more often. */
    private void growPlants(World world) {
        int height = growsTrees() && planter == null ? 2 : 5;
        for (BlockPos pos : BlockPos.getAllInBox(centre.add(-RADIUS, 1, -RADIUS), centre.add(RADIUS, height, RADIUS))) {
            IBlockState state = world.getBlockState(pos);
            // Bare farmland is left alone: sped up, it would turn back to dirt before the farm gets to water it.
            boolean bareSoil = pos.getY() == centre.getY() + 1 && world.isAirBlock(pos.up());
            if (state.getBlock().getTickRandomly() && !state.getMaterial().isLiquid() && !bareSoil) {
                state.getBlock().updateTick(world, pos, state, world.rand);
            }
        }
    }

    private boolean isProduct(ItemStack stack) {
        if (LEAVES.equals(product)) {
            Block block = Block.getBlockFromItem(stack.getItem());
            return block.getDefaultState().getMaterial() == Material.LEAVES;
        }
        if (WOOD.equals(product)) {
            Item item = stack.getItem();
            return item instanceof ItemBlock && ((ItemBlock) item).getBlock().getDefaultState().getMaterial() == Material.WOOD;
        }
        return stack.getItem().getRegistryName().toString().equals(product);
    }

    /** What stands in the soil and plant layers, to show why a farm got stuck. */
    String layers(World world) {
        StringBuilder text = new StringBuilder();
        for (int y = 1; y <= 4; y++) {
            Map<String, Integer> counts = new TreeMap<>();
            for (BlockPos pos : BlockPos.getAllInBox(centre.add(-RADIUS, y, -RADIUS), centre.add(RADIUS, y, RADIUS))) {
                IBlockState state = world.getBlockState(pos);
                if (state.getMaterial() != Material.AIR && !state.getBlock().getRegistryName().getNamespace().equals("forestry")) {
                    counts.merge(state.toString(), 1, Integer::sum);
                }
            }
            text.append(" y").append(y).append(counts);
        }
        return text.append(" errors ").append(farm == null ? "none" : farm.getErrorLogic().getErrorStates()).toString();
    }

    boolean isDone() {
        return error != null || (product == null || starved ? rounds >= UNTOUCHED_ROUNDS : harvested >= enough);
    }

    String problem() {
        if (error != null) {
            return error;
        }
        if (loose.size() > WATER_TILES) {
            return "plants popped off as items: " + loose.values() + ", collected " + collected;
        }
        if (product == null) {
            return seedsLeft == 64 && collected.isEmpty() ? null : seedsLeft + " of 64 seeds left, collected " + collected;
        }
        if (starved) {
            return seedsLeft < 64 && collected.isEmpty() ? null : seedsLeft + " of 64 seeds left, collected " + collected;
        }
        if (collected.contains("growthcraft:rope:0")) {
            return "took the rope as well";
        }
        return harvested >= enough ? null : "only " + harvested + " products after " + rounds + " rounds, collected " + collected;
    }

    @Override
    public String toString() {
        return logic + " " + (seed == null ? product : seed + " on " + soil) + (taught ? "" : " (not taught)") + (starved ? " (starved)" : "") + (dimension == 0 ? "" : " (dimension " + dimension + ")") + " -> " + collected;
    }

    static ItemStack stack(String name, int count) {
        String[] parts = name.split(":");
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(parts[0], parts[1]));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count, parts.length > 2 ? Integer.parseInt(parts[2]) : 0);
    }
}
