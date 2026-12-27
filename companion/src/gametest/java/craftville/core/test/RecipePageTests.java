package craftville.core.test;

import craftville.core.recipes.GrowthcraftMachine;
import craftville.core.recipes.Machine;
import craftville.core.recipes.MachineRecipe;
import craftville.core.recipes.PackMachine;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Checks that every machine page has something to show: a machine, inputs, outputs and texts that exist, and that every product can be made. */
@Mod(modid = "craftvillerecipetest", name = "Craftville Recipe Page Tests", version = "1", dependencies = "required-after:craftvillecore;after:*")
public class RecipePageTests {

    /** What the two rows of slots and the text below them can hold. */
    private static final int MOST_IN = 6, MOST_OUT = 4, MOST_NOTES = 3;

    /** Any wrong ingredient spoils a drink, so these need no recipe. */
    private static final String SPOILED = "_poisoned";

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        List<Machine> machines = new ArrayList<>();
        Collections.addAll(machines, PackMachine.values());
        if (Loader.isModLoaded("growthcraft")) {
            Collections.addAll(machines, GrowthcraftMachine.values());
        }
        machines.removeIf(machine -> !machine.isLoaded());
        int pages = 0, failed = 0;
        for (Machine machine : machines) {
            List<MachineRecipe> recipes = machine.recipes();
            List<String> problems = new ArrayList<>();
            if (machine.stack().isEmpty()) {
                problems.add("no such machine");
            }
            if (recipes.isEmpty()) {
                problems.add("no recipes");
            }
            Set<String> products = new HashSet<>();
            for (MachineRecipe recipe : recipes) {
                check(recipe, problems);
                products.addAll(products(recipe));
            }
            List<MachineRecipe> unfiltered = machine instanceof GrowthcraftMachine ? ((GrowthcraftMachine) machine).allRecipes() : recipes;
            for (MachineRecipe recipe : unfiltered) {
                for (String product : products(recipe)) {
                    if (products.add(product) && !product.endsWith(SPOILED)) {
                        problems.add("no way to make " + product + ": " + recipe);
                    }
                }
            }
            for (String problem : problems) {
                FarmTests.LOGGER.error("Recipe page FAILED: {}: {}", machine, problem);
            }
            FarmTests.LOGGER.info("Recipe pages of {}: {}", machine, recipes.size());
            pages += recipes.size();
            failed += problems.size();
        }
        FarmTests.LOGGER.info("Recipe pages: {} pages, {} problems", pages, failed);
    }

    private static List<String> products(MachineRecipe recipe) {
        List<String> products = new ArrayList<>();
        recipe.fluidsOut.forEach(fluid -> products.add(fluid.getFluid().getName()));
        recipe.itemsOut.forEach(item -> products.add(item.getItem().getRegistryName() + ":" + item.getMetadata()));
        return products;
    }

    private static void check(MachineRecipe recipe, List<String> problems) {
        int in = recipe.itemsIn.size() + recipe.fluidsIn.size(), out = recipe.itemsOut.size() + recipe.fluidsOut.size();
        if (in == 0 || in > MOST_IN || out == 0 || out > MOST_OUT || recipe.notes.isEmpty() || recipe.notes.size() > MOST_NOTES) {
            problems.add("does not fit the page: " + recipe);
        }
        for (List<ItemStack> items : recipe.itemsIn) {
            if (items.isEmpty() || items.stream().anyMatch(ItemStack::isEmpty)) {
                problems.add("missing item: " + recipe);
            }
        }
        for (List<FluidStack> fluids : recipe.fluidsIn) {
            if (fluids.isEmpty() || fluids.stream().anyMatch(fluid -> fluid.amount <= 0)) {
                problems.add("missing fluid: " + recipe);
            }
        }
        if (recipe.fluidsOut.stream().anyMatch(fluid -> fluid.amount <= 0)) {
            problems.add("empty output: " + recipe);
        }
        for (Object[] note : recipe.notes) {
            if (!I18n.canTranslate((String) note[0])) {
                problems.add("no text for " + note[0]);
            }
        }
    }
}
