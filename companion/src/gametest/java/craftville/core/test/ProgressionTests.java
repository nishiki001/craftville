package craftville.core.test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import forestry.api.core.ForestryAPI;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        machines();

        Map<String, Way> all = reach();
        gate(all, "betterwithmods:material:9", ROLLING_MACHINE, "railcraft:plate:0", "railcraft:plate:1", "railcraft:plate:6",
                "buildcraftcore:gear_iron:0", "railcraft:engine_steam_low:0", "railcraft:engine_steam_high:0", "forestry:sturdy_machine:0", "ic2:blockmachinelv:0", "libvulpes:structuremachine:0");
        gate(all, "betterwithmods:material:17", BLAST_FURNACE, "railcraft:ingot:0", "ic2:blockmachinelv:0");
        gate(all, "betterwithaddons:aqueduct:3", "betterwithaddons:aqueduct:3");
        gate(all, "betterwithaddons:bolt:0", "growthcraft_cellar:fruit_press:0");
        gate(all, "betterwithmods:material:45", LASER, "buildcraftsilicon:redstone_chipset:0", "ic2:itemmisc:451");
        gate(all, "betterwithmods:lens:0", LASER);
        gate(all, "atum:khnumite:0", ASSEMBLY_TABLE, "ic2:itemmisc:451");
        gate(all, "betterwithaddons:block_matcher:0", "buildcraftbuilders:architect:0");
        gate(all, "buildcraftsilicon:redstone_chipset:0", "ic2:itemmisc:451", "ic2:blockmachinelv:3");
        gate(all, "betterwithaddons:japanmat:11", "ic2:blockelectric:0");
        gate(all, "aether_legacy:zanite_gemstone:0", "ic2:blockmachinemv:0", "libvulpes:structuremachine:0");
        gate(all, "tropicraft:zirconium:0", "ic2:blockchambers:0");
        gate(all, "ic2:itembatcrystal:0", "arsmagica2:crafting_altar:0");
        gate(all, "theaurorian:moonstoneingot:0", "advancedsolars:advancedsolarpanel:0");
        gate(all, "ic2:blockmachinemv:0", "libvulpes:structuremachine:0", "advancedrocketry:rocketbuilder:0");
        for (String part : new String[]{"tropicraft:zirconium:0", "betterwithaddons:japanmat:24", "atum:khnumite:0", "buildcraftsilicon:redstone_chipset:4",
                "ic2:itemmisc:452", "aether_legacy:enchanted_gravitite:0", "arsmagica2:greater_focus:0", "theaurorian:moonstoneingot:0"}) {
            gate(all, part, "advancedrocketry:guidancecomputer:0");
        }
        for (String fertilizer : new String[]{"forestry:fertilizer_compound", "betterwithmods:fertilizer", "ic2:itemmisc:151", "tropicraft:fertilizer"}) {
            check(ForestryAPI.farmRegistry.getFertilizeValue(TestFarm.stack(fertilizer, 1)) > 0, "farms refuse " + fertilizer);
        }
        questItems(all.keySet());
        FarmTests.LOGGER.info("Progression: {} of {} passed", passed, passed + failed);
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
                            String item = stack.get("id:8").getAsString() + ":" + stack.get("Damage:2").getAsInt();
                            check(reachable.contains(item), "a quest asks for " + item + ", which cannot be had: " + missing(reachable, item));
                        });
                    }
                }
            }
        } catch (IOException e) {
            check(false, "cannot read the quest book: " + e);
        }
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
            for (Ingredient ingredient : recipe.getIngredients()) {
                Set<String> choices = new HashSet<>();
                for (ItemStack stack : ingredient.getMatchingStacks()) {
                    choices.add(name(stack));
                }
                if (!choices.isEmpty()) {
                    needs.add(choices);
                }
            }
            if (!needs.isEmpty() && !recipe.getRecipeOutput().isEmpty()) {
                way(name(recipe.getRecipeOutput()), needs);
            }
        }
        for (Map.Entry<ItemStack, ItemStack> smelting : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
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
        // Advanced Rocketry's own metal parts, and the blocks a chisel makes out of others, are not lying around either.
        for (String item : items) {
            if (item.matches("libvulpes:(product(plate|sheet|rod|dust|ingot|nugget|gear|fan)|metal0|coil0):.*") && !made.contains(item)) {
                machine(item, "libvulpes:structuremachine:0");
            } else if (item.matches("chisel:block(copper|tin|silver|bronze|steel|iron|gold|.*lead|nickel|invar).*") && !made.contains(item)) {
                unavailable.add(item);
            }
        }
        machine("betterwithaddons:japanmat:11", "betterwithaddons:japanmat:10");
        for (String item : new String[]{"cherrybox:0", "cherrybox:1", "nabe:0", "tatara:0"}) {
            machine("betterwithaddons:" + item, "betterwithaddons:ancestry_infuser:0");
        }
        machine("betterwithaddons:thorn_rose:0", "betterwithmods:cooking_pot:1", "minecraft:cactus:0", "minecraft:double_plant:4");
    }

    private void machine(String result, String... needs) {
        List<Set<String>> list = new ArrayList<>();
        for (String need : needs) {
            check(items.contains(need), "there is no item " + need);
            list.add(Collections.singleton(need));
        }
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
        Set<String> without = new HashSet<>(unavailable);
        without.addAll(Arrays.asList(banned));
        Map<String, Way> have = new HashMap<>();
        FOUND.forEach(item -> have.put(item, null));
        for (Way way : ways) {
            for (Set<String> need : way.needs) {
                for (String choice : need) {
                    if (!made.contains(choice)) {
                        have.put(choice, null);
                    }
                }
            }
        }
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
                if (way.result.equals(next) && !why.containsKey(next)) {
                    for (Set<String> need : way.needs) {
                        if (Collections.disjoint(have, need)) {
                            String lacking = need.iterator().next();
                            why.put(next, next + " <- " + lacking);
                            open.add(lacking);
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
        while (!open.isEmpty() && seen.size() < 25) {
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

    /** Drops, world finds and Better With Mods machine products that also have a recipe, such as unpacking a block of them. */
    private static final Collection<String> FOUND = Arrays.asList("minecraft:leather:0", "minecraft:string:0", "minecraft:soul_sand:0",
            "minecraft:wheat:0", "aether_legacy:zanite_gemstone:0", "betterwithmods:material:3", "betterwithmods:material:6", "betterwithmods:material:17", "minecraft:gravel:0");
}
