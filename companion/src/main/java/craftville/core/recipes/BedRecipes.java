package craftville.core.recipes;

import betterwithmods.common.items.ItemMaterial;
import betterwithmods.module.gameplay.miniblocks.MiniBlockIngredient;
import craftville.core.Tags;
import net.minecraft.init.Items;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.NonNullList;
import net.minecraftforge.oredict.OreIngredient;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryModifiable;

import java.util.ArrayList;

/**
 * With Better With Mods a bed is joinery: hemp cloth between two boards from the saw takes the place of the three planks.
 * The siding of any wood will do, which only that mod's own ingredient can say.
 */
public final class BedRecipes {

    private static final int SIZE = 3;

    private BedRecipes() {
    }

    public static void register(IForgeRegistry<IRecipe> registry) {
        Ingredient siding = new MiniBlockIngredient("siding", new OreIngredient("plankWood"));
        Ingredient cloth = Ingredient.fromStacks(ItemMaterial.getMaterial(ItemMaterial.EnumMaterial.HEMP_CLOTH));
        for (IRecipe old : new ArrayList<>(registry.getValuesCollection())) {
            if (old.getRecipeOutput().getItem() != Items.BED || old.getIngredients().size() != 2 * SIZE) {
                continue;
            }
            NonNullList<Ingredient> parts = NonNullList.create();
            parts.addAll(old.getIngredients().subList(0, SIZE));
            parts.add(siding);
            parts.add(cloth);
            parts.add(siding);
            ((IForgeRegistryModifiable<IRecipe>) registry).remove(old.getRegistryName());
            registry.register(new ShapedRecipes(old.getGroup(), SIZE, 2, parts, old.getRecipeOutput())
                    .setRegistryName(Tags.MOD_ID, old.getRegistryName().getPath()));
        }
    }
}
