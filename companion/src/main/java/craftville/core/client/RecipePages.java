package craftville.core.client;

import craftville.core.CraftvilleCore;
import craftville.core.Tags;
import craftville.core.gems.GemKind;
import craftville.core.gems.WorldGem;
import craftville.core.gems.WorldGems;
import craftville.core.recipes.GrowthcraftMachine;
import craftville.core.recipes.Machine;
import craftville.core.recipes.PackMachine;
import craftville.core.recipes.WorldBosses;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** Found by the recipe viewer. Adds the pages that Growthcraft does not bring itself, and those of our own recipes. */
@JEIPlugin
public class RecipePages implements IModPlugin {

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        IGuiHelper gui = registry.getJeiHelpers().getGuiHelper();
        machines().forEach(machine -> registry.addRecipeCategories(new MachineCategory(machine, gui)));
    }

    @Override
    public void register(IModRegistry registry) {
        IGuiHelper gui = registry.getJeiHelpers().getGuiHelper();
        for (Machine machine : machines()) {
            IDrawable icon = gui.createDrawableIngredient(machine.stack());
            registry.addRecipes(machine.recipes().stream().map(recipe -> new MachinePage(machine, recipe, icon, gui)).collect(Collectors.toList()), machine.uid());
            registry.addRecipeCatalyst(machine.stack(), machine.uid());
        }
        WorldBosses.parts().values().forEach(part -> describe(registry, part));
        if (Loader.isModLoaded("aether_legacy")) {
            describe(registry, CraftvilleCore.MOA_DOWN);
        }
        if (Loader.isModLoaded("silentgems")) {
            describe(registry, WorldGems.STRIKER);
            WorldGems.BLOCKS.get(GemKind.ORE).keySet().forEach(realm -> {
                List<ItemStack> found = new ArrayList<>();
                for (WorldGem gem : WorldGems.gems()) {
                    if (gem.getRealm() == realm) {
                        found.add(WorldGems.GEM.stack(gem, 1));
                        found.add(WorldGems.stack(GemKind.ORE, gem, 1));
                    }
                }
                registry.addIngredientInfo(found, VanillaTypes.ITEM, Tags.MOD_ID + ".realm." + realm.getName());
            });
        }
    }

    /** What no machine makes says itself where it comes from. */
    private static void describe(IModRegistry registry, Item item) {
        registry.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM, item.getTranslationKey() + ".info");
    }

    private static List<Machine> machines() {
        List<Machine> machines = new ArrayList<>();
        Collections.addAll(machines, PackMachine.values());
        if (Loader.isModLoaded("growthcraft")) {
            Collections.addAll(machines, GrowthcraftMachine.values());
        }
        machines.removeIf(machine -> !machine.isLoaded());
        return machines;
    }
}
