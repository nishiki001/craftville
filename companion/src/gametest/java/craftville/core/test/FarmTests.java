package craftville.core.test;

import forestry.api.core.ForestryAPI;
import forestry.api.farming.IFarmable;
import forestry.farming.logic.ForestryFarmIdentifier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Gives every plant its own working multi-farm, then stops the server once each has passed or run out of time. */
@Mod(modid = "craftvillecoretest", name = "Craftville Core Tests", version = "1", dependencies = "required-after:craftvillecore")
public class FarmTests {

    static final Logger LOGGER = LogManager.getLogger("CraftvilleTests");
    private static final int ROUNDS_PER_TICK = 8;
    private static final int LAST_TICK = 260;
    private static final int SPACING = 24;
    private static final int COLUMNS = 8;
    private static final int ECKSIE_KINDS = 9;
    private static final long[] DAY = {4000, 5500, 7000, 7000, 7000, 12000};
    private static final int TICKS_PER_PHASE = 12;

    private final List<TestFarm> farms = new ArrayList<>();
    private int tick;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        String dirt = "minecraft:dirt", coarse = "minecraft:dirt:1", clay = "minecraft:clay";
        crop("minecraft:wheat_seeds", dirt, "minecraft:wheat");
        crop("minecraft:wheat_seeds", clay, "minecraft:wheat");
        crop("betterwithmods:hemp:0", dirt, "betterwithmods:material");
        crop("atum:emmer_seeds", dirt, "atum:emmer");
        crop("atum:flax_seeds", dirt, "atum:flax");
        crop("theaurorian:lavenderseeds", dirt, "theaurorian:lavender");
        crop("theaurorian:silkberry", dirt, "theaurorian:silkberry");
        crop("betterwithaddons:crop_rice", dirt, "betterwithaddons:japanmat");
        crop("betterwithaddons:crop_rush", dirt, "betterwithaddons:japanmat");
        crop("betterwithaddons:crop_tea", dirt, "betterwithaddons:tea_leaves");
        crop("millenaire:rice", dirt, "millenaire:rice");
        crop("millenaire:turmeric", dirt, "millenaire:turmeric");
        crop("millenaire:maize", dirt, "millenaire:maize");
        crop("millenaire:cotton", dirt, "millenaire:cotton");
        crop("millenaire:grapes", dirt, "millenaire:grapes");
        crop("extratrees:hops", dirt, "extratrees:hops");
        crop("tropicraft:pineapple", dirt, "tropicraft:pineapple");
        // Reeds are planted by hand; the farm cuts them.
        add(new TestFarm(ForestryFarmIdentifier.POALES, null, null, "tropicraft:bamboo_shoot", (world, soil) -> {
            world.setBlockState(soil, Blocks.DIRT.getDefaultState());
            world.setBlockState(soil.up(), state("tropicraft:bamboo_shoot"));
        }));
        crop("growthcraft_rice:rice", clay, "growthcraft_rice:rice");
        untouched("farmCrops", "growthcraft_rice:rice", dirt);

        fruit("growthcraft_hops:hops", (world, soil) -> {
            world.setBlockState(soil, Blocks.FARMLAND.getDefaultState().withProperty(BlockFarmland.MOISTURE, 7));
            world.setBlockState(soil.up(), state("growthcraft_hops:hops"));
        });
        fruit("growthcraft_grapes:grape", (world, soil) -> {
            world.setBlockState(soil, Blocks.FARMLAND.getDefaultState().withProperty(BlockFarmland.MOISTURE, 7));
            world.setBlockState(soil.up(1), state("growthcraft_grapes:native_grape_vine1"));
            world.setBlockState(soil.up(2), state("growthcraft_grapes:native_grape_vine1"));
            for (int x = -1; x <= 1; x++) {
                world.setBlockState(soil.add(x, 3, 0), state("growthcraft:rope_fence"));
            }
        });
        fruit("minecraft:apple", (world, soil) -> tree(world, soil, "growthcraft_apples:apple_log", "growthcraft_apples:apple_leaves"));
        fruit("atum:date", (world, soil) -> {
            tree(world, soil, "atum:palm_log", "atum:palm_leaves");
            world.setBlockState(soil.add(1, 2, 0), state("atum:date_block"));
        });
        fruit("aether_legacy:blue_berry", (world, soil) -> {
            world.setBlockState(soil, state("aether_legacy:aether_grass"));
            world.setBlockState(soil.up(), state("aether_legacy:berry_bush_stem"));
        });

        for (String[] tree : new String[][]{{"leaves_appletree", "ciderapple"}, {"leaves_olivetree", "olives"},
                {"leaves_pistachio", "pistachios"}, {"cherry_leaves", "cherries"}, {"sakura_leaves", "cherry_blossom"}}) {
            fruit("millenaire:" + tree[1], (world, soil) -> tree(world, soil, "minecraft:log", "millenaire:" + tree[0]));
        }
        add(new TestFarm("farmArboreal", "growthcraft_bamboo:bamboo_shoot", coarse, "growthcraft_bamboo:bamboo_stalk", null));
        add(new TestFarm("farmArboreal", "growthcraft_bamboo:bamboo_shoot", dirt, "growthcraft_bamboo:bamboo_stalk", null));

        for (String sapling : new String[]{"theaurorian:silentwoodsapling", "betterwithaddons:sapling_sakura",
                "betterwithaddons:sapling_mulberry", "growthcraft_apples:apple_sapling", "growthcraft_cellar:cork_sapling",
                "millenaire:sapling_appletree", "millenaire:sapling_olivetree", "millenaire:sapling_pistachio",
                "millenaire:sapling_cherry", "millenaire:sapling_sakura"}) {
            tree(sapling, coarse);
            tree(sapling, dirt);
        }
        tree("minecraft:sapling", dirt);
        tree("atum:palm_sapling", coarse);
        untouched("farmArboreal", "atum:palm_sapling", dirt);
        tree("aether_legacy:skyroot_sapling", "aether_legacy:aether_dirt");
        tree("aether_legacy:golden_oak_sapling", "aether_legacy:aether_dirt");
        untouched("farmArboreal", "aether_legacy:skyroot_sapling", coarse);
        tree("theaurorian:weepingwillowsapling", "theaurorian:auroriangrasslight");
        untouched("farmArboreal", "theaurorian:weepingwillowsapling", dirt);
        tree("tropicraft:sapling:0", "minecraft:sand");
        untouched("farmArboreal", "tropicraft:sapling:0", coarse);
        for (int variant = 1; variant <= 5; variant++) {
            tree("tropicraft:sapling:" + variant, coarse);
        }
        for (String untaught : new String[]{"millenaire:rice", "millenaire:grapes"}) {
            add(new TestFarm("farmCrops", untaught, dirt, null, null).ownedByStranger());
        }
        add(new TestFarm("farmArboreal", "millenaire:sapling_cherry", dirt, null, null).ownedByStranger());

        tube(0, "arsmagica2:witchwood_sapling", TestFarm.WOOD).fedWith("arsmagica2:vinteum_dust");
        tube(0, "arsmagica2:witchwood_sapling", TestFarm.WOOD).starved();
        tube(1, "advancedrocketry:aliensapling", TestFarm.WOOD).fedWith("minecraft:dye:15");
        tube(1, "advancedrocketry:aliensapling", TestFarm.WOOD).starved();
        for (int kind = 0; kind < ECKSIE_KINDS; kind++) {
            tube(2, "betterwithaddons:ecksie_sapling:" + kind, TestFarm.LEAVES);
        }
        String soulSand = "minecraft:soul_sand";
        add(new TestFarm("farmArboreal", "betterwithmods:blood_sapling", soulSand, TestFarm.WOOD, null).inDimension(-1));
        untouched("farmArboreal", "betterwithmods:blood_sapling", soulSand);

        tree("ic2:blockrubsapling", dirt);
        add(new TestFarm("tube forestry:thermionic_tubes:8", null, null, "ic2:itemharz", (world, soil) -> {
            world.setBlockState(soil, Blocks.DIRT.getDefaultState());
            for (int y = 1; y <= 4; y++) {
                world.setBlockState(soil.up(y), state("ic2:blockrubwood").withProperty(PropertyBool.create("resin"), true));
            }
        }).enough(8));
        add(new TestFarm("farmOrchard", null, null, "minecraft:wheat", FarmTests::ic2Crop).enough(4));

        DimensionManager.keepDimensionLoaded(-1, true);
        if (DimensionManager.getWorld(-1) == null) {
            DimensionManager.initDimension(-1);
        }
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void crop(String seed, String soil, String product) {
        add(new TestFarm("farmCrops", seed, soil, product, null));
    }

    private void tree(String sapling, String soil) {
        add(new TestFarm("farmArboreal", sapling, soil, TestFarm.WOOD, null));
    }

    private void fruit(String product, TestFarm.Planter planter) {
        add(new TestFarm("farmOrchard", null, null, product, planter));
    }

    private void untouched(String logic, String seed, String soil) {
        add(new TestFarm(logic, seed, soil, null, null));
    }

    private TestFarm tube(int damage, String sapling, String product) {
        TestFarm farm = new TestFarm("tube craftvillecore:electron_tube:" + damage, sapling, "minecraft:dirt:1", product, null);
        add(farm);
        return farm;
    }

    private void add(TestFarm farm) {
        farms.add(farm);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        WorldServer world = DimensionManager.getWorld(0);
        if (tick == 0) {
            BlockPos corner = new BlockPos(world.getSpawnPoint()).add(-SPACING * COLUMNS / 2, 0, -SPACING * 3);
            for (int i = 0; i < farms.size(); i++) {
                farms.get(i).build(world(farms.get(i)), new BlockPos(corner.getX() + i % COLUMNS * SPACING, 170, corner.getZ() + i / COLUMNS * SPACING));
            }
        } else if (tick > 5) {
            // Millénaire's fruit ripens by the time of day.
            world.setWorldTime(DAY[tick / TICKS_PER_PHASE % DAY.length]);
            boolean busy = false;
            for (TestFarm farm : farms) {
                for (int round = 0; round < ROUNDS_PER_TICK && !farm.isDone(); round++) {
                    farm.run(world(farm));
                }
                busy |= !farm.isDone();
            }
            if (!busy || tick >= LAST_TICK) {
                finish();
            }
        }
        tick++;
    }

    /** Ripe wheat on crop sticks. IC2's classes are not on the compile path. */
    private static void ic2Crop(World world, BlockPos soil) {
        world.setBlockState(soil, Blocks.FARMLAND.getDefaultState().withProperty(BlockFarmland.MOISTURE, 7));
        world.setBlockState(soil.up(), state("ic2:blockcrop"));
        TileEntity sticks = world.getTileEntity(soil.up());
        try {
            Class<?> card = Class.forName("ic2.api.crops.CropCard");
            Class<?> crops = Class.forName("ic2.api.crops.Crops");
            Object wheat = ((Collection<?>) crops.getMethod("getCrops").invoke(crops.getField("instance").get(null))).stream()
                    .filter(crop -> crop.getClass().getSimpleName().equals("CropWheat")).findAny()
                    .orElseThrow(() -> new IllegalArgumentException("IC2 has no wheat"));
            sticks.getClass().getMethod("setCrop", card).invoke(sticks, wheat);
            sticks.getClass().getMethod("setCurrentSize", int.class).invoke(sticks, card.getMethod("getMaxSize").invoke(wheat));
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("IC2 crops changed: " + e, e);
        }
    }

    private static World world(TestFarm farm) {
        return DimensionManager.getWorld(farm.getDimension());
    }

    /** Names growing blocks that no farm knows, so that a plant missing from the table is noticed. */
    private static void listUnknownPlants(World world) {
        Set<IFarmable> known = new HashSet<>();
        for (String farm : new String[]{ForestryFarmIdentifier.ARBOREAL, ForestryFarmIdentifier.CROPS, ForestryFarmIdentifier.ORCHARD,
                ForestryFarmIdentifier.GOURD, ForestryFarmIdentifier.SHROOM, ForestryFarmIdentifier.INFERNAL, ForestryFarmIdentifier.POALES,
                ForestryFarmIdentifier.SUCCULENTES, ForestryFarmIdentifier.ENDER, ForestryFarmIdentifier.COCOA}) {
            known.addAll(ForestryAPI.farmRegistry.getProperties(farm).getFarmables());
        }
        for (Block block : ForgeRegistries.BLOCKS) {
            boolean grows = block instanceof IGrowable || block instanceof BlockBush && block.getTickRandomly();
            if (grows && known.stream().noneMatch(plant -> plant.isSaplingAt(world, BlockPos.ORIGIN, block.getDefaultState()))) {
                LOGGER.info("UNKNOWN {}", block.getRegistryName());
            }
        }
    }

    private void finish() {
        MinecraftForge.EVENT_BUS.unregister(this);
        listUnknownPlants(DimensionManager.getWorld(0));
        int failed = 0;
        for (TestFarm farm : farms) {
            String problem = farm.problem();
            LOGGER.info("{} {}{}", problem == null ? "PASS" : "FAIL", farm, problem == null ? "" : ": " + problem + farm.layers(world(farm)));
            failed += problem == null ? 0 : 1;
        }
        LOGGER.info("RESULT {} of {} passed after {} ticks", farms.size() - failed, farms.size(), tick);
        FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
    }

    private static void tree(World world, BlockPos soil, String log, String leaves) {
        world.setBlockState(soil, Blocks.DIRT.getDefaultState());
        for (int y = 1; y <= 3; y++) {
            world.setBlockState(soil.up(y), state(log));
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x != 0 || z != 0) {
                    world.setBlockState(soil.add(x, 3, z), state(leaves));
                }
            }
        }
    }

    static IBlockState state(String name) {
        ResourceLocation id = new ResourceLocation(name);
        Block block = ForgeRegistries.BLOCKS.getValue(id);
        if (!ForgeRegistries.BLOCKS.containsKey(id)) {
            throw new IllegalArgumentException("No block " + name);
        }
        return block.getDefaultState();
    }
}
