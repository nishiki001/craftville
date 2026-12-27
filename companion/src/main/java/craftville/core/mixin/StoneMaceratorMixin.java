package craftville.core.mixin;

import craftville.core.recipes.StoneMacerator;
import ic2.api.classic.recipe.machine.IMachineRecipeList;
import ic2.core.block.machine.low.TileEntityStoneMacerator;
import ic2.core.inventory.filters.IFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Gives the stone macerator its own recipes in place of the electric one's. */
@Mixin(value = TileEntityStoneMacerator.class, remap = false)
abstract class StoneMaceratorMixin {

    @Redirect(method = {"getRecipe", "getRecipeList"}, at = @At(value = "FIELD",
            target = "Lic2/api/classic/recipe/ClassicRecipes;macerator:Lic2/api/classic/recipe/machine/IMachineRecipeList;"))
    private IMachineRecipeList ownRecipes() {
        return StoneMacerator.RECIPES;
    }

    @Redirect(method = "addSlots", at = @At(value = "FIELD",
            target = "Lic2/core/inventory/filters/CommonFilters;Macerator:Lic2/core/inventory/filters/IFilter;"))
    private IFilter ownInputs() {
        return StoneMacerator.INPUTS;
    }
}
