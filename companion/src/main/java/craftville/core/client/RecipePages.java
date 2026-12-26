package craftville.core.client;

import craftville.core.recipes.GrowthcraftMachine;
import craftville.core.recipes.MachineRecipe;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;
import java.util.List;

/** Found by the recipe viewer. Adds the pages Growthcraft does not bring itself. */
@JEIPlugin
public class RecipePages implements IModPlugin {

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        if (Loader.isModLoaded("growthcraft")) {
            IGuiHelper gui = registry.getJeiHelpers().getGuiHelper();
            for (GrowthcraftMachine machine : GrowthcraftMachine.values()) {
                if (machine.isLoaded()) {
                    registry.addRecipeCategories(new MachineCategory(MachineCategory.uid(machine), stack(machine), gui));
                }
            }
        }
    }

    @Override
    public void register(IModRegistry registry) {
        if (Loader.isModLoaded("growthcraft")) {
            IDrawable slot = registry.getJeiHelpers().getGuiHelper().getSlotDrawable();
            for (GrowthcraftMachine machine : GrowthcraftMachine.values()) {
                if (machine.isLoaded()) {
                    String uid = MachineCategory.uid(machine);
                    List<MachinePage> pages = new ArrayList<>();
                    for (MachineRecipe recipe : machine.recipes()) {
                        pages.add(new MachinePage(recipe, slot));
                    }
                    registry.addRecipes(pages, uid);
                    registry.addRecipeCatalyst(stack(machine), uid);
                }
            }
        }
    }

    private static ItemStack stack(GrowthcraftMachine machine) {
        return new ItemStack(Item.getByNameOrId(machine.modId + ":" + machine.block));
    }
}
