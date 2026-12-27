package craftville.core.test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import craftville.core.gems.WorldGem;
import craftville.core.recipes.WorldBosses;
import forestry.api.core.ForestryAPI;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.DamageSource;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryTable;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.VillagerRegistry;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.oredict.OreDictionary;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Walks every recipe in the running pack to check the way through it: each stage can be reached, and cannot be reached
 * around its gate. It needs the pack's scripts, so without CraftTweaker it does nothing.
 */
@Mod(modid = "craftvilleprogressiontest", name = "Craftville Progression Tests", version = "1", dependencies = "required-after:craftvillecore;after:*")
public class ProgressionTests {

    /** One way to get something: all of the needs, each of which can be any of its items. */
    private static final class Way {
        final String result;
        final List<Set<String>> needs;

        Way(String result, List<Set<String>> needs) {
            this.result = result;
            this.needs = needs;
        }
    }

    private static final String ROLLING_MACHINE = "railcraft:equipment:0", BLAST_FURNACE = "railcraft:blast_furnace:0";
    private static final String LASER = "buildcraftsilicon:laser:0", ASSEMBLY_TABLE = "buildcraftsilicon:assembly_table:0";
    private static final String ARC_FURNACE = "advancedrocketry:arcfurnace:0", ASSEMBLER = "advancedrocketry:precisionassemblingmachine:0";

    private static final String IRON_TIP = "silentgems:tipupgrade:0", DIAMOND_TIP = "silentgems:tipupgrade:2", RUBY = "silentgems:gemsuper:0", UU_MATTER = "ic2:itemmisc:202";
    private static final String IRIDIUM_ORE = "ic2:itemmisc:181", IRIDIUM = "ic2:itemmisc:258", REACTOR = "ic2:blockgenerator:5";
    private static final String ELECTRIC_BLOCK = "eln:shared_item:7684", MOTOR = "libvulpes:motor:0";
    private static final String STRIKER = "craftvillecore:chaos_striker:0";

    private final List<Way> ways = new ArrayList<>();
    private final Set<String> made = new HashSet<>();
    private final Set<String> items = new HashSet<>();
    private final Set<String> unavailable = new HashSet<>();
    private int passed;
    private int failed;

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (!Loader.isModLoaded("crafttweaker")) {
            return;
        }
        readRecipes();
        // Before the machines are added: Advanced Rocketry can still press its own plates and gears in its own machines.
        retired("projectred-core:resource_item:100", "projectred-core:resource_item:101", "projectred-core:resource_item:102",
                "ic2:itemmisc:50", "ic2:itemmisc:51", "ic2:itemmisc:52", "ic2:itemmisc:54",
                "forestry:ingot_copper:0", "forestry:ingot_tin:0", "forestry:ingot_bronze:0", "forestry:gear_bronze:0",
                "libvulpes:productingot:4", "libvulpes:productingot:5", "libvulpes:productingot:6", "libvulpes:productgear:6",
                "libvulpes:productnugget:4", "libvulpes:productnugget:5", "libvulpes:productnugget:6",
                "projectred-exploration:stone:8", "projectred-exploration:stone:9", "projectred-exploration:stone:10",
                "ic2:blockmetal:7", "ic2:blockmetal:8", "ic2:blockmetal:9", "ic2:blockmetal:11",
                "forestry:resource_storage:1", "forestry:resource_storage:2", "forestry:resource_storage:3",
                "libvulpes:metal0:4", "libvulpes:metal0:5", "libvulpes:metal0:6", "railcraft:gear:1", "buildcraftcore:gear_wood:0");
        unavailable.addAll(Arrays.asList("projectred-exploration:ore:0", "projectred-exploration:ore:1", "projectred-exploration:ore:2"));
        retired("projectred-core:resource_item:200", "projectred-core:resource_item:201", "projectred-core:resource_item:202");
        machines();

        Map<String, Way> all = reach();
        // Every tool digs what the next one is made of, and the first big step is the Nether.
        gate(all, "betterwithmods:material:45", DIAMOND_TIP);
        gate(all, DIAMOND_TIP, "minecraft:obsidian:0", "silentgems:craftingmaterial:0", STRIKER);
        gate(all, "silentgems:craftingmaterial:0", STRIKER);
        gate(all, STRIKER, "betterwithmods:material:14", "minecraft:netherrack:0", "minecraft:glowstone_dust:0", "betterwithmods:material:17", BLAST_FURNACE, RUBY);
        gate(all, "silentgems:craftingmaterial:0", RUBY);
        gate(all, RUBY, LASER);
        gate(all, "betterwithmods:material:9", ROLLING_MACHINE, "railcraft:plate:0", "railcraft:plate:1", "railcraft:plate:6",
                "libvulpes:productplate:1", "ic2:blockmachinelv:15", "railcraft:boiler_firebox_solid:0", "atum:scarab:0",
                "buildcraftcore:gear_iron:0", "railcraft:engine_steam_low:0", "railcraft:engine_steam_high:0", "forestry:sturdy_machine:0", "ic2:blockmachinelv:0", "libvulpes:structuremachine:0");
        gate(all, "betterwithmods:material:17", BLAST_FURNACE, "railcraft:ingot:0", "libvulpes:productplate:6", "buildcraftfactory:mining_well:0", "ic2:blockmachinelv:0");
        gate(all, "betterwithmods:material:21", "railcraft:coke_oven:0", "railcraft:coke_oven_red:0");
        gate(all, "betterwithmods:steel_pickaxe:0", "buildcraftbuilders:quarry:0");
        gate(all, "betterwithaddons:aqueduct:3", "betterwithaddons:aqueduct:3");
        gate(all, "betterwithaddons:bolt:0", "growthcraft_cellar:fruit_press:0");
        gate(all, "betterwithmods:saw:0", "minecraft:bed:0", "minecraft:bed:14");
        gate(all, "betterwithmods:material:4", "minecraft:bed:0", "minecraft:bed:14");
        ItemStack wool = TestFarm.stack("minecraft:wool:14", 1), board = TestFarm.stack("betterwithmods:siding_wood", 1);
        // The saw writes on every board what wood it is of.
        NBTTagCompound wood = new NBTTagCompound();
        wood.setTag("texture", NBTUtil.writeBlockState(new NBTTagCompound(), Blocks.PLANKS.getStateFromMeta(1)));
        board.setTagCompound(wood);
        ItemStack bed = GemTests.craft(wool, wool, wool, board, TestFarm.stack("betterwithmods:material:4", 1), board);
        check(name(bed).equals("minecraft:bed:14"), "wool, siding and hemp cloth make " + name(bed));
        gate(all, "atum:linen_cloth:0", "openblocks:sleeping_bag:0");
        gate(all, "betterwithmods:material:6", "openblocks:sleeping_bag:0");
        gate(all, "betterwithmods:material:45", "buildcraftsilicon:redstone_chipset:0", "ic2:itemmisc:451");
        gate(all, "betterwithmods:lens:0", LASER);
        gate(all, "atum:khnumite:0", ASSEMBLY_TABLE, "ic2:itemmisc:451");
        gate(all, "betterwithaddons:block_matcher:0", "buildcraftbuilders:architect:0");
        for (Way way : ways) {
            check(!way.result.equals("buildcraftbuilders:builder:0") || way.needs.stream().anyMatch(need -> need.contains("millenaire:ulu:0")), "the builder does without a tool of the villages: " + way.needs);
        }
        gate(all, "buildcraftsilicon:redstone_chipset:0", "ic2:itemmisc:451", "ic2:blockmachinelv:3", "ic2:itembatcrystal:0");
        gate(all, "buildcraftsilicon:redstone_chipset:2", "ic2:itemmisc:452", "logisticspipes:pipe_basic:0");
        gate(all, "ic2:blockmachinelv:0", "ic2:blockgenerator:0", "ic2:blockmachinelv:2", "ic2:blockmachinelv:3");
        gate(all, "railcraft:boiler_firebox_solid:0", "ic2:blockgenerator:0");
        gate(all, "betterwithmods:material:45", "ic2:blockmachinelv:15", "ic2:blockmachinelv:3");
        gate(all, "ic2:blockmachinelv:15", BLAST_FURNACE, "railcraft:ingot:0", "advancedrocketry:blastbrick:0");
        gate(all, "buildcraftcore:gear_iron:0", "buildcraftcore:engine:1");
        gate(all, "betterwithaddons:aqueduct:0", "craftvillecore:spring_salt:0", "ic2:itembatre:0", "ic2:blockgenerator:0");
        gate(all, "railcraft:steam_turbine:0", "railcraft:generic:7", "advancedrocketry:concrete:0");
        // The rock crusher has its time before the macerator.
        gate(all, "railcraft:rock_crusher:0", LASER, "buildcraftsilicon:redstone_chipset:0", "ic2:blockmachinelv:3", "advancedrocketry:concrete:0");
        gate(all, "railcraft:battery_zinc_silver:0", "advancedrocketry:spacechestplate:0");
        gate(all, "betterwithaddons:japanmat:11", "ic2:blockelectric:0");
        gate(all, "aether_legacy:zanite_gemstone:0", "ic2:blockmachinemv:0", "libvulpes:structuremachine:0");
        gate(all, "forestry:oak_stick:0", "aether_legacy:skyroot_bucket:0", "aether_legacy:zanite_gemstone:0", "aether_legacy:gravitite_sword:0");
        gate(all, "forestry:sturdy_machine:0", "aether_legacy:zanite_gemstone:0", "tropicraft:zirconium:0");
        gate(all, "ic2:blockmachinelv:0", "tropicraft:bamboo_mug:0", "tropicraft:zirconium:0", "tropicraft:portal_enchanter:0");
        gate(all, "extratrees:machine:6", "tropicraft:cocktail:0", "tropicraft:zirconium:0");
        gate(all, "atum:scarab:0", "atum:khnumite:0");
        gate(all, "arsmagica2:essence_arcane:0", "theaurorian:moonstoneingot:0");
        gate(all, "railcraft:engine_steam_hobby:0", "railcraft:engine_steam_low:0", "railcraft:engine_steam_high:0", "railcraft:steam_turbine:0");
        gate(all, "railcraft:engine_steam_high:0", "railcraft:steam_turbine:0", "railcraft:generic:7");
        gate(all, "buildcraftsilicon:redstone_chipset:1", "buildcraftfactory:pump:0");
        gate(all, "buildcraftsilicon:redstone_chipset:2", "buildcraftfactory:distiller:0");
        gate(all, BLAST_FURNACE, "buildcraftfactory:pump:0", "buildcraftfactory:distiller:0", "railcraft:steam_turbine:0");
        gate(all, "tropicraft:zirconium:0", "ic2:blockchambers:0");
        gate(all, "ic2:itembatcrystal:0", "arsmagica2:crafting_altar:0", "arsmagica2:essence_refiner:0", "arsmagica2:greater_focus:0", "theaurorian:aurorianportalframebricks:0");
        gate(all, "theaurorian:moonstoneingot:0", "advancedsolars:advancedsolarpanel:0");
        gate(all, "ic2:blockmachinemv:0", "arsmagica2:essence_refiner:0", "libvulpes:structuremachine:0");
        gate(all, "libvulpes:structuremachine:0", "advancedrocketry:platepress:0", ARC_FURNACE, "libvulpes:coalgenerator:0", ASSEMBLER, "advancedrocketry:crystallizer:0",
                "advancedrocketry:cuttingmachine:0", "advancedrocketry:rocketbuilder:0", "advancedrocketry:rocketmotor:0");
        gate(all, "tropicraft:zirconium:0", "advancedrocketry:rocketmotor:0");
        gate(all, "atum:khnumite:0", "advancedrocketry:rocketbuilder:0");
        gate(all, "buildcraftbuilders:builder:0", "advancedrocketry:stationbuilder:0");
        gate(all, "silentgems:chaosaltar:0", "craftvillecore:charged_dilithium:0", "advancedrocketry:warpcore:0");
        gate(all, "craftvillecore:gem_super:29", "advancedrocketry:warpcore:0");
        gate(all, "betterwithmods:planter:0", "advancedrocketry:terraformer:0");
        gate(all, ROLLING_MACHINE, "yabba:upgrade_iron_tier:0");
        gate(all, LASER, "yabba:upgrade_gold_tier:0");
        gate(all, "ic2:itemmisc:452", "yabba:upgrade_diamond_tier:0");
        gate(all, "advancedrocketry:rocketmotor:0", "yabba:upgrade_star_tier:0");
        // Every world's machines and bosses lead to its treasure, and that to the next tier.
        treasure(all, "craftvillecore:eye_of_ra:0", ASSEMBLY_TABLE, "atum:kiln:0", "atum:spinning_wheel:0", "atum:khnumite:0", "craftvillecore:sun_disc:0");
        treasure(all, "craftvillecore:gyroscope:0", "ic2:blockmachinelv:5", "aether_legacy:enchanter:0", "aether_legacy:freezer:0", "aether_legacy:incubator:0",
                "craftvillecore:slider_heart:0", "craftvillecore:queen_feather:0", "craftvillecore:sun_ember:0");
        treasure(all, "craftvillecore:tidal_pearl:0", "arsmagica2:crafting_altar:0", "tropicraft:sifter:0", "tropicraft:cocktail:0", "tropicraft:eudialyte:0");
        treasure(all, "craftvillecore:moon_core:0", ARC_FURNACE, "theaurorian:moonlightforge:0", "theaurorian:trophymoonqueen:0", "theaurorian:keeperamulet:0", "theaurorian:darkamulet:0");
        gate(all, "ic2:blockmachinelv:5", "ic2:blockmachinemv:0");
        // Volts come after EU, and what turns in the machines of the space age is wound here.
        for (String part : new String[]{UU_MATTER, IRIDIUM_ORE, IRIDIUM, REACTOR, "tropicraft:zirconium:0", "ic2:blockmachinemv:0"}) {
            gate(all, part, ELECTRIC_BLOCK, "eln:energy_converter_lv:0", MOTOR);
        }
        gate(all, "ic2:blockmachinelv:0", ELECTRIC_BLOCK, "eln:transparentnode:512", "eln:transparentnode:2112", "eln:transparentnode:3136", "eln:shared_item:7680");
        gate(all, ELECTRIC_BLOCK, "eln:shared_item:641", "eln:energy_converter_lv:0", MOTOR);
        gate(all, "theaurorian:aurorianportalframebricks:0", "eln:shared_item:641", "eln:shared_item:7685", "eln:energy_converter_mv:0", MOTOR);
        gate(all, "eln:cinnabar_ore:0", "eln:energy_converter_lv:0", "eln:energy_converter_hv:0");
        gate(all, "eln:transparentnode:2304", MOTOR);
        for (String part : new String[]{"ic2:blockmachinelv2:2", "ic2:blockmachinelv:8", "ic2:blockmachinelv:7", "ic2:itemmisc:263"}) {
            gate(all, part, MOTOR);
        }
        gate(all, MOTOR, "libvulpes:advancedmotor:0", "libvulpes:enhancedmotor:0", "libvulpes:elitemotor:0", "advancedrocketry:ic:0");
        gate(all, "minecraft:ice:0", "betterwithaddons:japanmat:11");
        gate(all, "ic2:itemmisc:452", ASSEMBLER, "advancedrocketry:ic:0");
        for (String part : new String[]{"betterwithaddons:japanmat:24", "buildcraftsilicon:redstone_chipset:4", "aether_legacy:enchanted_gravitite:0", "arsmagica2:greater_focus:0", "theaurorian:moonstoneingot:0"}) {
            gate(all, part, "advancedrocketry:guidancecomputer:0");
        }
        for (String fertilizer : new String[]{"forestry:fertilizer_compound", "betterwithmods:fertilizer", "ic2:itemmisc:151", "tropicraft:fertilizer"}) {
            check(ForestryAPI.farmRegistry.getFertilizeValue(TestFarm.stack(fertilizer, 1)) > 0, "farms refuse " + fertilizer);
        }
        found(all);
        digging();
        questItems(all.keySet());
        mirrored();
        FarmTests.LOGGER.info("Progression: {} of {} passed", passed, passed + failed);
    }

    /** Everything that lies in a chest, falls from a mob or is for sale, and where. */
    private static Map<String, Set<String>> finds() {
        Map<String, Set<String>> finds = new TreeMap<>();
        WorldServer world = DimensionManager.getWorld(0);
        FakePlayer player = FakePlayerFactory.getMinecraft(world);
        Random random = new Random(1);
        for (ResourceLocation place : LootTableList.getAll()) {
            LootContext context = new LootContext(5, world, world.getLootTableManager(), new EntityZombie(world), player, DamageSource.causePlayerDamage(player));
            for (LootPool pool : ObfuscationReflectionHelper.<List<LootPool>, LootTable>getPrivateValue(LootTable.class, world.getLootTableManager().getLootTableFromLocation(place), "field_186466_c")) {
                for (LootEntry entry : ObfuscationReflectionHelper.<List<LootEntry>, LootPool>getPrivateValue(LootPool.class, pool, "field_186453_a")) {
                    List<ItemStack> stacks = new ArrayList<>();
                    // A table inside another one is in the list itself.
                    for (int i = 0; i < 40 && !(entry instanceof LootEntryTable); i++) {
                        entry.addLoot(stacks, random, context);
                    }
                    stacks.forEach(stack -> finds.computeIfAbsent(name(stack), k -> new TreeSet<>()).add(place.toString()));
                }
            }
        }
        for (VillagerRegistry.VillagerProfession profession : ForgeRegistries.VILLAGER_PROFESSIONS) {
            EntityVillager villager = new EntityVillager(world);
            villager.setProfession(profession);
            List<VillagerRegistry.VillagerCareer> careers = ObfuscationReflectionHelper.getPrivateValue(VillagerRegistry.VillagerProfession.class, profession, "careers");
            for (VillagerRegistry.VillagerCareer career : careers) {
                for (int level = 0; career.getTrades(level) != null; level++) {
                    MerchantRecipeList offers = new MerchantRecipeList();
                    for (EntityVillager.ITradeList trade : career.getTrades(level)) {
                        for (int i = 0; i < 20; i++) {
                            trade.addMerchantRecipe(villager, offers, random);
                        }
                    }
                    offers.forEach(offer -> finds.computeIfAbsent(name(offer.getItemToSell()), k -> new TreeSet<>()).add("villager " + profession.getRegistryName() + " " + career.getName()));
                }
            }
        }
        return finds;
    }

    /** What the villages of Millénaire sell, from the lists they come with. */
    private static Set<String> villages() {
        Map<String, String> names = new HashMap<>();
        lines("itemlist.txt").forEach(line -> names.put(line[0].toLowerCase(Locale.ROOT), line[1] + ":" + line[2].trim()));
        Set<String> goods = new TreeSet<>();
        for (String culture : new String[]{"byzantines", "indian", "inuits", "japanese", "mayan", "norman", "seljuk"}) {
            for (String[] line : lines("cultures/" + culture + "/traded_goods.txt")) {
                String item = names.get(line[0].toLowerCase(Locale.ROOT));
                if (!line[1].trim().equals("0") && item != null) {
                    goods.add(item);
                }
            }
        }
        return goods;
    }

    private static List<String[]> lines(String file) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(ProgressionTests.class.getResourceAsStream("/todeploy/millenaire/" + file), StandardCharsets.UTF_8))) {
            return in.lines().filter(line -> !line.startsWith("//")).map(line -> line.split("[;,]")).filter(line -> line.length > 2).collect(Collectors.toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Nothing in a chest, on a mob or for sale at home opens a gate. What another world holds is behind the key to it. */
    private void found(Map<String, Way> all) {
        Map<String, Set<String>> finds = finds();
        villages().forEach(item -> finds.computeIfAbsent(item, k -> new TreeSet<>()).add("villages"));
        finds.values().forEach(places -> places.removeIf(place -> !place.matches("(villager |villages|(minecraft:chests/(?!nether|end_)|minecraft:entities/(?!blaze|wither|ghast|magma|ender|shulker)|minecraft:gameplay|railcraft|forestry|ic2|openblocks)).*")));
        finds.values().removeIf(Set::isEmpty);
        check(finds.size() > 300, "the chests are nearly empty: " + finds.size());
        String[] stages = {STRIKER, "betterwithaddons:japanmat:11", ROLLING_MACHINE, BLAST_FURNACE, "craftvillecore:eye_of_ra:0", LASER, "buildcraftsilicon:redstone_chipset:0", "forestry:sturdy_machine:0",
                "craftvillecore:gyroscope:0", "ic2:blockmachinelv:0", "ic2:itemmisc:451", "craftvillecore:tidal_pearl:0", "ic2:blockmachinemv:0", "theaurorian:aurorianportalframebricks:0",
                "craftvillecore:moon_core:0", ELECTRIC_BLOCK, MOTOR, "libvulpes:structuremachine:0", ASSEMBLER, "advancedrocketry:rocketmotor:0"};
        for (String key : stages) {
            Set<String> without = reach(key).keySet();
            Map<String, Way> lucky = reach(finds.keySet(), key);
            // Vanilla's things have sources that no recipe tells of, and a gem in a dungeon is a treasure. Below they still have to open nothing.
            finds.forEach((item, places) -> check(item.matches("(minecraft|silentgems:gem):.*") || !all.containsKey(item) || without.contains(item), item + " is found without " + key + " in " + places));
            for (String stage : stages) {
                check(without.contains(stage) || !lucky.containsKey(stage), stage + " needs no " + key + " with what is found: " + (lucky.containsKey(stage) ? route(lucky, stage) : ""));
            }
        }
    }

    /** The tools really dig what the way through the pack says, and nothing else gets there first. */
    private void digging() {
        ItemStack flint = GemTests.pickaxe(TestFarm.stack("minecraft:flint", 1), "minecraft:stick"), gem = GemTests.pickaxe(TestFarm.stack("silentgems:gem:0", 1), "minecraft:stick");
        ItemStack charged = GemTests.pickaxe(TestFarm.stack(RUBY, 1), "silentgems:craftingmaterial:8");
        digs("flint", flint, 1);
        digs("flint with an iron tip", GemTests.craft(flint, TestFarm.stack(IRON_TIP, 1)), 2);
        digs("gems", gem, 2);
        digs("gems with a diamond tip", GemTests.craft(gem, TestFarm.stack(DIAMOND_TIP, 1)), 3);
        digs("supercharged gems", charged, 4);
        String[] blocks = {"minecraft:iron_ore", "minecraft:diamond_ore", "silentgems:gemore", "minecraft:obsidian", "silentgems:essenceore"};
        int[] levels = {1, 2, 2, 3, 3};
        for (int i = 0; i < blocks.length; i++) {
            Block block = Block.getBlockFromName(blocks[i]);
            check(block != null && block != Blocks.AIR && block.getHarvestLevel(block.getDefaultState()) == levels[i], blocks[i] + " does not take a pickaxe of level " + levels[i]);
        }
        for (String late : new String[]{"oreRutile", "oreAluminum", "oreIridium", "oreUranium", "oreTungsten", "oreCinnabar", "oreDilithium"}) {
            for (ItemStack ore : OreDictionary.getOres(late)) {
                Block block = Block.getBlockFromItem(ore.getItem());
                check(block.getHarvestLevel(block.getStateFromMeta(ore.getItem().getMetadata(ore))) >= 2, "a pickaxe of flint digs " + name(ore));
            }
        }
        Map<String, Way> withoutDiamond = reach(DIAMOND_TIP);
        for (String material : new String[]{"stone", "iron", "golden", "diamond"}) {
            for (String tool : new String[]{"pickaxe", "shovel", "axe", "sword", "hoe"}) {
                ItemStack stack = TestFarm.stack("minecraft:" + material + "_" + tool, 1);
                check(stack.getMaxDamage() == 1, "a " + material + " " + tool + " lasts for " + stack.getMaxDamage());
            }
        }
        for (Item item : ForgeRegistries.ITEMS) {
            ItemStack stack = new ItemStack(item);
            int level = item.getHarvestLevel(stack, "pickaxe", null, null);
            // Atum's artifacts are the prize for a boss, and a prize may be good.
            check(level < 3 || item.getRegistryName().getNamespace().equals("atum") || !withoutDiamond.containsKey(name(stack)), name(stack) + " digs obsidian before the diamond tip: " + route(withoutDiamond, name(stack)));
        }
    }

    private void digs(String what, ItemStack pickaxe, int level) {
        int real = pickaxe.isEmpty() ? -1 : pickaxe.getItem().getHarvestLevel(pickaxe, "pickaxe", null, null);
        check(real == level, "a pickaxe of " + what + " digs level " + real + ", not " + level);
    }

    /** Whatever the quest book asks for exists and can be had. */
    private void questItems(Set<String> reachable) {
        File book = new File(Loader.instance().getConfigDir(), "betterquesting/DefaultQuests.json");
        if (!book.exists()) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(book.toPath())) {
            for (Map.Entry<String, JsonElement> quest : new JsonParser().parse(reader).getAsJsonObject().getAsJsonObject("questDatabase:9").entrySet()) {
                for (Map.Entry<String, JsonElement> task : quest.getValue().getAsJsonObject().getAsJsonObject("tasks:9").entrySet()) {
                    JsonObject wanted = task.getValue().getAsJsonObject().getAsJsonObject("requiredItems:9");
                    if (wanted != null) {
                        wanted.entrySet().forEach(entry -> {
                            JsonObject stack = entry.getValue().getAsJsonObject();
                            int meta = stack.get("Damage:2").getAsInt();
                            String item = stack.get("id:8").getAsString() + ":" + (meta == OreDictionary.WILDCARD_VALUE ? 0 : meta);
                            check(reachable.contains(item), "a quest asks for " + item + ", which cannot be had: " + missing(reachable, item));
                        });
                    }
                }
            }
        } catch (IOException e) {
            check(false, "cannot read the quest book: " + e);
        }
    }

    /** The pack's own shaped recipes look the same from both sides, either left to right or top to bottom. Other mods' recipes that it only modifies keep their shape. */
    private void mirrored() {
        for (IRecipe recipe : ForgeRegistries.RECIPES) {
            if (recipe instanceof IShapedRecipe && recipe.getRegistryName().getNamespace().equals("crafttweaker") && !recipe.getRegistryName().getPath().endsWith("_modified")) {
                int width = ((IShapedRecipe) recipe).getRecipeWidth(), height = ((IShapedRecipe) recipe).getRecipeHeight();
                boolean sides = true, ends = true;
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        Set<String> here = choices(recipe, x + y * width);
                        sides &= here.equals(choices(recipe, width - 1 - x + y * width));
                        ends &= here.equals(choices(recipe, x + (height - 1 - y) * width));
                    }
                }
                check(sides || ends, recipe.getRegistryName() + " is lopsided");
            }
        }
    }

    private static Set<String> choices(IRecipe recipe, int slot) {
        Set<String> choices = new HashSet<>();
        for (ItemStack stack : recipe.getIngredients().get(slot).getMatchingStacks()) {
            choices.add(name(stack));
        }
        return choices;
    }

    /** Every goal can be reached, but not without the part. */
    private void gate(Map<String, Way> all, String part, String... goals) {
        check(items.contains(part), "there is no item " + part);
        Map<String, Way> without = reach(part);
        for (String goal : goals) {
            check(items.contains(goal), "there is no item " + goal);
            check(all.containsKey(goal), goal + " cannot be made: " + missing(all.keySet(), goal));
            if (!goal.equals(part)) {
                check(!without.containsKey(goal), goal + " can be made without " + part + ": " + route(without, goal));
            }
        }
    }

    /** Nothing makes these any more, and nothing asks for them where the pack's own kind will not do. */
    private void retired(String... names) {
        Set<String> gone = new HashSet<>(Arrays.asList(names));
        unavailable.addAll(gone);
        for (String name : names) {
            check(items.contains(name), "there is no item " + name);
            check(!made.contains(name), name + " is still made");
        }
        for (Way way : ways) {
            for (Set<String> need : way.needs) {
                check(!gone.containsAll(need), way.result + " needs the retired " + need);
            }
        }
    }

    private void check(boolean good, String problem) {
        if (good) {
            passed++;
        } else {
            failed++;
            FarmTests.LOGGER.error("Progression FAILED: {}", problem);
        }
    }

    private void readRecipes() {
        for (Item item : ForgeRegistries.ITEMS) {
            NonNullList<ItemStack> stacks = NonNullList.create();
            item.getSubItems(CreativeTabs.SEARCH, stacks);
            stacks.forEach(stack -> items.add(name(stack)));
        }
        for (IRecipe recipe : ForgeRegistries.RECIPES) {
            List<Set<String>> needs = new ArrayList<>();
            for (int slot = 0; slot < recipe.getIngredients().size(); slot++) {
                Set<String> choices = choices(recipe, slot);
                if (!choices.isEmpty()) {
                    needs.add(choices);
                }
            }
            // UU matter makes bones and cobblestone as well, but nobody starts with that.
            boolean matter = needs.contains(Collections.singleton(UU_MATTER)) && !name(recipe.getRecipeOutput()).equals(IRIDIUM_ORE);
            if (!needs.isEmpty() && !matter && !recipe.getRecipeOutput().isEmpty()) {
                way(name(recipe.getRecipeOutput()), needs);
            }
        }
        for (Map.Entry<ItemStack, ItemStack> smelting : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
            check(!name(smelting.getValue()).equals("minecraft:coal:1"), "a furnace makes charcoal of " + name(smelting.getKey()));
            way(name(smelting.getValue()), Collections.singletonList(Collections.singleton(name(smelting.getKey()))));
        }
        for (Way way : ways) {
            items.add(way.result);
            way.needs.forEach(items::addAll);
        }
    }

    /** What the gates rely on that is made in a machine rather than on a crafting table. */
    private void machines() {
        String[][] plates = {{"0", "minecraft:iron_ingot:0"}, {"1", "railcraft:ingot:0"}, {"2", "railcraft:ingot:2"}, {"3", "railcraft:ingot:1"},
                {"5", "railcraft:ingot:4"}, {"6", "railcraft:ingot:5"}, {"7", "minecraft:gold_ingot:0"}, {"9", "railcraft:ingot:7"}, {"11", "railcraft:ingot:9"}};
        for (String[] plate : plates) {
            machine("railcraft:plate:" + plate[0], ROLLING_MACHINE, plate[1]);
        }
        machine("railcraft:ingot:0", BLAST_FURNACE, "minecraft:iron_ingot:0");
        machine("buildcraftsilicon:redstone_chipset:0", LASER, ASSEMBLY_TABLE, "minecraft:redstone:0");
        machine("buildcraftsilicon:redstone_chipset:4", LASER, ASSEMBLY_TABLE, "minecraft:redstone:0", "minecraft:diamond:0");
        machine("buildcraftsilicon:redstone_chipset:1", LASER, ASSEMBLY_TABLE, "minecraft:redstone:0", "minecraft:iron_ingot:0");
        machine("buildcraftsilicon:redstone_chipset:2", LASER, ASSEMBLY_TABLE, "minecraft:redstone:0", "minecraft:gold_ingot:0");
        // The ways Advanced Rocketry has of its own to plates, steel and titanium, and its road to the first circuit.
        machine("libvulpes:productplate:1", "advancedrocketry:platepress:0", "minecraft:iron_block:0");
        machine("libvulpes:productplate:6", "advancedrocketry:platepress:0", "railcraft:metal:3");
        machine("libvulpes:productplate:7", "advancedrocketry:platepress:0", "libvulpes:metal0:7");
        machine("railcraft:ingot:0", ARC_FURNACE, "minecraft:coal:1", "minecraft:iron_ingot:0");
        machine("libvulpes:productingot:7", ARC_FURNACE, "libvulpes:ore0:8");
        machine("libvulpes:productingot:3", ARC_FURNACE, "minecraft:sand:0");
        machine("libvulpes:productboule:3", "advancedrocketry:crystallizer:0", "libvulpes:productingot:3");
        machine("advancedrocketry:wafer:0", "advancedrocketry:cuttingmachine:0", MOTOR, "libvulpes:productboule:3");
        machine("advancedrocketry:itemcircuitplate:0", ASSEMBLER, MOTOR, "minecraft:gold_ingot:0", "advancedrocketry:wafer:0");
        machine("advancedrocketry:ic:0", "advancedrocketry:cuttingmachine:0", MOTOR, "advancedrocketry:itemcircuitplate:0");
        machine("ic2:itemmisc:256", "ic2:blockmachinelv:5", "ic2:itemmisc:255");
        machine("ic2:itemmisc:257", "ic2:blockmachinelv:5", "ic2:itemmisc:56");
        machine("ic2:itemmisc:8", "ic2:blockmachinelv:15", "minecraft:clay:0");
        machine("ic2:itemmisc:14", "ic2:blockmachinelv2:2", "minecraft:cobblestone:0");
        machine("ic2:itemmisc:262", "ic2:blockmachinelv:5", "ic2:itemmisc:261");
        machine("ic2:itemmisc:263", "ic2:blockmachinelv:8", "ic2:itemmisc:262");
        machine("craftvillecore:spring_salt:0", "betterwithaddons:aqueduct:0", "betterwithaddons:cherrybox:0", "minecraft:clay_ball:0");
        machine("craftvillecore:spring_egg:0", "betterwithaddons:aqueduct:0", "betterwithaddons:cherrybox:0", "minecraft:egg:0");
        // The turbine is the first thing that makes enough charge for the crusher.
        machine("railcraft:generic:7", "railcraft:rock_crusher:0", "railcraft:steam_turbine:0", "minecraft:obsidian:0");
        machine("forestry:oak_stick:0", "forestry:carpenter:0", "forestry:squeezer:0", "minecraft:log:0");
        machine("tropicraft:bamboo_mug:0", "ic2:blockmachinelv2:7", "tropicraft:bundle:1");
        machine("tropicraft:cocktail:0", "forestry:carpenter:0", "extratrees:machine:6", "extratrees:machine:5", "extratrees:machine:4", "tropicraft:bamboo_mug:0",
                "tropicraft:pineapple:0", "tropicraft:coconut:0");
        realms();
        electricalAge();
        machine("arsmagica2:essence_arcane:0", "arsmagica2:essence_refiner:0", "arsmagica2:arcane_ash:0");
        // Advanced Rocketry's other metal parts, and the blocks a chisel makes out of others, are not lying around either.
        for (String item : items) {
            if (item.matches("libvulpes:(product(plate|sheet|rod|dust|ingot|nugget|gear|fan)|metal0|coil0):.*") && !made.contains(item)) {
                machine(item, "libvulpes:structuremachine:0");
            } else if (item.matches("chisel:block(copper|tin|silver|bronze|steel|iron|gold|.*lead|nickel|invar).*") && !made.contains(item)) {
                unavailable.add(item);
            }
        }
        // These only lie around in Atum, and the scarab is the way there.
        unavailable.addAll(Arrays.asList("atum:crunchy_golden_scarab:0", "atum:crunchy_scarab:0"));
        machine("betterwithmods:urn:8", "betterwithmods:urn:0", "betterwithmods:single_machine:2", "minecraft:netherrack:0", "minecraft:soul_sand:0");
        machine("betterwithmods:material:14", "betterwithmods:cooking_pot:0", "betterwithmods:urn:8", "minecraft:iron_ingot:0");
        machine("betterwithmods:material:30", "betterwithmods:material:14");
        machine("betterwithmods:steel_block:0", "betterwithmods:material:14");
        machine("betterwithmods:steel_pickaxe:0", "betterwithmods:steel_anvil:0", "betterwithmods:material:14");
        machine("betterwithaddons:japanmat:11", "betterwithaddons:japanmat:10", "betterwithaddons:cherrybox:0", "minecraft:ice:0");
        for (String item : new String[]{"cherrybox:0", "cherrybox:1", "nabe:0", "tatara:0", "netted_screen:0", "crop_rice:0", "crop_rush:0", "crop_tea:0",
                "yumi:0", "ya:0"}) {
            machine("betterwithaddons:" + item, "betterwithaddons:ancestry_infuser:0");
        }
        machine("betterwithaddons:iron_sand:0", "betterwithaddons:netted_screen:0", "minecraft:iron_ingot:0", "minecraft:sand:0");
        machine("betterwithaddons:japanmat:20", "betterwithaddons:tatara:0", "betterwithaddons:iron_sand:0");
        machine("betterwithaddons:japanmat:26", "betterwithaddons:tatara:0", "betterwithaddons:iron_sand:0");
        machine("betterwithaddons:katana:0", "betterwithaddons:ancestry_infuser:0", "betterwithaddons:japanmat:20", "betterwithaddons:japanmat:26");
        String cauldron = "betterwithmods:cooking_pot:1", turntable = "betterwithmods:single_machine:3", anvil = "betterwithmods:steel_anvil:0";
        machine("betterwithmods:siding_wood:0", "betterwithmods:saw:0", "minecraft:planks:0");
        machine("betterwithmods:urn:0", turntable, "minecraft:clay:0");
        machine("betterwithmods:planter:0", turntable, "minecraft:clay:0");
        machine("betterwithmods:material:16", "betterwithmods:single_machine:2", "betterwithmods:material:15");
        machine("betterwithmods:material:1", cauldron, "betterwithmods:material:16", "betterwithmods:material:18");
        machine("betterwithmods:material:50", cauldron, "betterwithmods:material:13", "betterwithmods:material:21");
        machine("betterwithmods:steel_chest:0", anvil, "betterwithmods:material:14", "betterwithmods:material:42");
        machine("betterwithmods:block_dispenser:0", anvil, "betterwithmods:urn:8", "minecraft:mossy_cobblestone:0");
        machine("betterwithmods:buddy_block:0", anvil, "betterwithmods:material:20");
        machine("betterwithmods:detector:0", anvil, "betterwithmods:material:20");
        machine("railcraft:wire:0", ROLLING_MACHINE, "railcraft:charge:4", "railcraft:ingot:3");
        machine("forestry:soldering_iron:0", "forestry:carpenter:0", "minecraft:iron_ingot:0", "railcraft:ingot:5");
        machine("forestry:portable_alyzer:0", "forestry:carpenter:0", "minecraft:diamond:0", "railcraft:ingot:2");
        machine("betterwithaddons:thorn_rose:0", "betterwithmods:cooking_pot:1", "minecraft:cactus:0", "minecraft:double_plant:4");
    }

    /** The treasure takes all of the parts, and the machine takes the treasure and leaves it whole. */
    private void treasure(Map<String, Way> all, String treasure, String machine, String... parts) {
        for (String part : parts) {
            gate(all, part, treasure, machine);
        }
        gate(all, treasure, machine);
        for (IRecipe recipe : ForgeRegistries.RECIPES) {
            if (name(recipe.getRecipeOutput()).equals(machine)) {
                InventoryCrafting grid = GemTests.grid();
                for (int slot = 0; slot < recipe.getIngredients().size(); slot++) {
                    ItemStack[] choices = recipe.getIngredients().get(slot).getMatchingStacks();
                    grid.setInventorySlotContents(slot, choices.length == 0 ? ItemStack.EMPTY : choices[0].copy());
                }
                check(recipe.getRemainingItems(grid).stream().anyMatch(left -> name(left).equals(treasure)), machine + " uses up " + treasure);
            }
        }
    }

    /** Electrical Age's own machines, all of which need a source of power. */
    private void electricalAge() {
        machine("eln:cinnabar_ore:0", STRIKER, IRON_TIP);
        machine("eln:tungsten_ore:0", "theaurorian:aurorianportalframebricks:0", IRON_TIP);
        String macerator = "eln:transparentnode:2112", compressor = "eln:transparentnode:2240", magnetizer = "eln:transparentnode:2304", plates = "eln:transparentnode:2368";
        machine("eln:shared_item:582", macerator, "eln:tungsten_ore:0");
        machine("eln:shared_item:588", macerator, "eln:cinnabar_ore:0");
        machine("eln:shared_item:586", macerator, "minecraft:sand:0");
        machine("eln:shared_item:774", compressor, "minecraft:coal:0");
        machine("eln:shared_item:1284", compressor, "eln:shared_item:774");
        machine("eln:shared_item:7682", compressor, "minecraft:sand:0");
        machine("eln:shared_item:772", plates, "eln:shared_item:519");
        machine("eln:shared_item:773", plates, "eln:shared_item:520");
        machine("eln:shared_item:832", magnetizer, "minecraft:iron_ingot:0");
        machine("eln:shared_item:833", magnetizer, "eln:shared_item:520");
    }

    /** What comes from another dimension needs the key to it. */
    private void realms() {
        for (String ore : new String[]{"minecraft:diamond_ore:0", "railcraft:ore:2"}) {
            machine(ore, IRON_TIP);
        }
        for (int gem = 0; gem < 16; gem++) {
            machine("silentgems:gemore:" + gem, IRON_TIP);
            machine("silentgems:gem:" + gem, "silentgems:gemore:" + gem);
            machine("silentgems:gemoredark:" + gem, "minecraft:obsidian:0", STRIKER);
            machine("silentgems:gem:" + (gem + 16), "silentgems:gemoredark:" + gem);
        }
        String[] keys = {"atum:scarab:0", "aether_legacy:skyroot_bucket:0", "tropicraft:cocktail:0", "theaurorian:aurorianportalframebricks:0", "advancedrocketry:rocketmotor:0"};
        String[] pickaxes = {DIAMOND_TIP, DIAMOND_TIP, DIAMOND_TIP, RUBY, RUBY};
        for (WorldGem gem : WorldGem.values()) {
            String ore = "craftvillecore:gem_ore_" + gem.getRealm().getName() + ":" + gem.getNumber();
            machine(ore, keys[gem.getRealm().ordinal()], pickaxes[gem.getRealm().ordinal()]);
            machine("craftvillecore:gem:" + gem.ordinal(), ore);
        }
        for (int gem = 32; gem < 48; gem++) {
            machine("silentgems:gem:" + gem, "minecraft:ender_pearl:0", "minecraft:blaze_rod:0");
        }
        machine("craftvillecore:charged_dilithium:0", "silentgems:chaosaltar:0", "craftvillecore:gem_super:29", "libvulpes:productgem:0");
        machine("minecraft:diamond:0", "minecraft:diamond_ore:0");
        machine("minecraft:obsidian:0", DIAMOND_TIP);
        machine("silentgems:essenceore:0", DIAMOND_TIP);
        machine("silentgems:craftingmaterial:0", "silentgems:essenceore:0");
        machine("atum:diamond_ore:0", "atum:scarab:0");
        for (String tool : new String[]{"pickaxe", "sickle", "machete", "katana"}) {
            // Silent's Gems keeps to itself what its tools are made of.
            machine("silentgems:" + tool + ":0", "minecraft:flint:0", "minecraft:stick:0");
        }
        machine("silentgems:fluffypuff:0", "silentgems:fluffypuffseeds:0");
        machine("minecraft:coal:1", "forestry:wood_pile:0", "minecraft:dirt:0");
        machine("extrabees:misc:1", "forestry:centrifuge:0");
        machine(UU_MATTER, "ic2:blockmachinehv:1");
        for (int cell = 0; cell < 6; cell++) {
            machine("ic2:itemmisc:" + (550 + cell), REACTOR, "ic2:itemreactorrods:0", "ic2:itemdepletedrods:" + cell);
        }
        machine("ic2:itemmisc:253", "ic2:blockmachinelv:5");
        machine("ic2:itemmisc:55", "ic2:blockmachinelv:5", "ic2:itemmisc:180");
        for (String good : new String[]{"netherrack", "soul_sand", "glowstone_dust", "quartz", "blaze_rod", "nether_wart"}) {
            machine("minecraft:" + good + ":0", "minecraft:obsidian:0", STRIKER);
        }
        machine("betterwithmods:material:17", "betterwithmods:cooking_pot:1", "betterwithmods:single_machine:2", "minecraft:netherrack:0", "minecraft:soul_sand:0");
        machine("atum:ceramic_white:0", "atum:kiln:0", "atum:marl:0");
        machine("atum:linen_thread:0", "atum:spinning_wheel:0", "atum:flax:0");
        machine("aether_legacy:ice_ring:0", "aether_legacy:freezer:0", "aether_legacy:iron_ring:0");
        machine("aether_legacy:enchanted_gravitite:0", "aether_legacy:enchanter:0", "aether_legacy:gravitite_ore:0");
        machine("craftvillecore:moa_down:0", "aether_legacy:incubator:0", "aether_legacy:moa_egg:0");
        machine("tropicraft:white_pearl:0", "tropicraft:sifter:0", "minecraft:sand:0");
        machine("tropicraft:black_pearl:0", "tropicraft:sifter:0", "minecraft:sand:0");
        machine("theaurorian:trophymoonqueen:0", "theaurorian:keeperamulet:0", "theaurorian:darkamulet:0");
        machine("craftvillecore:moon_core:0", "theaurorian:moonlightforge:0", "theaurorian:trophymoonqueen:0", "theaurorian:aurorianiteingot:0");
        realm("aether_legacy", "aether_legacy:skyroot_bucket:0");
        realm("atum", "atum:scarab:0");
        realm("theaurorian", "theaurorian:aurorianportalframebricks:0");
        realm("tropicraft", "tropicraft:cocktail:0");
        WorldBosses.parts().forEach((boss, part) -> machine(name(new ItemStack(part)), boss.getNamespace().equals("atum") ? "atum:scarab:0" : "aether_legacy:skyroot_bucket:0"));
        // Dug up or dropped there, but also unpacked from a block of it.
        machine("aether_legacy:zanite_gemstone:0", "aether_legacy:skyroot_bucket:0");
        machine("atum:khnumite:0", "atum:scarab:0");
        machine("tropicraft:azurite:0", "tropicraft:cocktail:0");
        machine("tropicraft:zircon:0", "tropicraft:cocktail:0");
    }

    private void realm(String mod, String... key) {
        for (String item : new ArrayList<>(items)) {
            if (item.startsWith(mod + ":") && !made.contains(item) && !AT_HOME.contains(item)) {
                machine(item, key);
            }
        }
    }

    private void machine(String result, String... needs) {
        List<Set<String>> list = new ArrayList<>();
        for (String need : needs) {
            check(items.contains(need), "there is no item " + need);
            list.add(Collections.singleton(need));
        }
        items.add(result);
        way(result, list);
    }

    private void way(String result, List<Set<String>> needs) {
        ways.add(new Way(result, needs));
        made.add(result);
    }

    /**
     * Everything that can be had without the given items, with the first way to it that was open. What no recipe makes
     * counts as found in the world and has no way.
     */
    private Map<String, Way> reach(String... banned) {
        return reach(Collections.emptySet(), banned);
    }

    private Map<String, Way> reach(Set<String> given, String... banned) {
        Set<String> without = new HashSet<>(unavailable);
        without.addAll(Arrays.asList(banned));
        Map<String, Way> have = new HashMap<>();
        FOUND.forEach(item -> have.put(item, null));
        given.forEach(item -> have.put(item, null));
        for (Way way : ways) {
            for (Set<String> need : way.needs) {
                for (String choice : need) {
                    if (!made.contains(choice)) {
                        have.put(choice, null);
                    }
                }
            }
        }
        // A chiselled or sawn block starts as the plain one, which is always among the choices as well.
        have.keySet().removeIf(item -> item.startsWith("chisel:") || item.startsWith("microblockcbe:"));
        have.keySet().removeAll(without);
        boolean grew = true;
        while (grew) {
            grew = false;
            for (Way way : ways) {
                if (!have.containsKey(way.result) && !without.contains(way.result) && has(have.keySet(), way)) {
                    have.put(way.result, way);
                    grew = true;
                }
            }
        }
        return have;
    }

    private static boolean has(Set<String> have, Way way) {
        for (Set<String> need : way.needs) {
            if (Collections.disjoint(have, need)) {
                return false;
            }
        }
        return true;
    }

    /** Follows what is lacking down to the first things nobody can get, for the failure message. */
    private Collection<String> missing(Set<String> have, String goal) {
        Map<String, String> why = new HashMap<>();
        List<String> open = new ArrayList<>(Collections.singletonList(goal));
        while (!open.isEmpty() && why.size() < 12) {
            String next = open.remove(0);
            for (Way way : ways) {
                if (way.result.equals(next)) {
                    for (Set<String> need : way.needs) {
                        if (Collections.disjoint(have, need)) {
                            String lacking = need.iterator().next();
                            if (why.merge(next, next + " <- " + lacking, (known, other) -> known.contains(lacking) ? known : known + " or " + lacking).endsWith(lacking) && !why.containsKey(lacking)) {
                                open.add(lacking);
                            }
                            break;
                        }
                    }
                }
            }
            why.putIfAbsent(next, next + " has no source");
        }
        return why.values();
    }

    /** How the goal was reached, for the failure message. */
    private static String route(Map<String, Way> have, String goal) {
        StringBuilder route = new StringBuilder();
        Set<String> seen = new HashSet<>(Collections.singleton(goal));
        List<String> open = new ArrayList<>(seen);
        while (!open.isEmpty() && seen.size() < 60) {
            String next = open.remove(0);
            Way way = have.get(next);
            route.append(next).append(way == null ? " is found; " : " <-");
            if (way != null) {
                for (Set<String> need : way.needs) {
                    String used = need.stream().filter(have::containsKey).findFirst().orElse("?");
                    route.append(' ').append(used);
                    if (seen.add(used)) {
                        open.add(used);
                    }
                }
                route.append("; ");
            }
        }
        return route.toString();
    }

    private static String name(ItemStack stack) {
        int meta = stack.getMetadata() == OreDictionary.WILDCARD_VALUE || stack.isItemStackDamageable() ? 0 : stack.getMetadata();
        return stack.getItem().getRegistryName() + ":" + meta;
    }

    /** Grows in the Overworld as well. */
    private static final Collection<String> AT_HOME = Arrays.asList("tropicraft:bamboo_shoot:0", "tropicraft:pineapple:0", "tropicraft:coconut:0", "tropicraft:flower:0");

    /** Drops, world finds and Better With Mods machine products that also have a recipe, such as unpacking a block of them. */
    private static final Collection<String> FOUND = Arrays.asList("minecraft:leather:0", "minecraft:bone:0", "minecraft:string:0", "minecraft:nether_star:0",
            "minecraft:wheat:0", "betterwithmods:material:3", "betterwithmods:material:6", "betterwithmods:material:21", "minecraft:gravel:0", "minecraft:sand:1",
            "minecraft:milk_bucket:0", "minecraft:egg:0", "betterwithmods:material:2", "minecraft:dirt:0", "minecraft:reeds:0", "minecraft:cactus:0",
            "minecraft:ender_pearl:0", "minecraft:feather:0", "silentgems:fluffypuffseeds:0");
}
