package craftville.core.recipes;

import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import zmaster587.advancedRocketry.tile.multiblock.machine.TileChemicalReactor;
import zmaster587.libVulpes.recipe.RecipesMachine;

/**
 * Rocket fuel is made of oxygen and either light fuel from BuildCraft's distiller or neutral spirit from Extra Trees', no
 * longer of hydrogen, which leads the way to space through a refinery or an orchard. Needs Advanced Rocketry; its recipe
 * stays where there is neither.
 */
public final class RocketFuel {

    private static final String FUEL = "rocketfuel", OXYGEN = "oxygen", HYDROGEN = "hydrogen", LIGHT_FUEL = "fuel_light", SPIRIT = "binnie.spirit.neutral";
    private static final int PART = 10, TIME = 100, POWER = 10;

    private RocketFuel() {
    }

    public static void register() {
        boolean kerosene = add(LIGHT_FUEL), alcohol = add(SPIRIT);
        if (kerosene || alcohol) {
            RecipesMachine.getInstance().getRecipes(TileChemicalReactor.class)
                    .removeIf(recipe -> isAbout(FUEL, recipe.getFluidOutputs()) && isAbout(HYDROGEN, recipe.getFluidIngredients()));
        }
    }

    private static boolean add(String burns) {
        if (!FluidRegistry.isFluidRegistered(burns)) {
            return false;
        }
        RecipesMachine.getInstance().addRecipe(TileChemicalReactor.class, (Object) fluid(FUEL, 2 * PART), TIME, POWER, fluid(OXYGEN, PART), fluid(burns, PART));
        return true;
    }

    private static boolean isAbout(String name, Iterable<FluidStack> fluids) {
        for (FluidStack fluid : fluids) {
            if (fluid.getFluid().getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static FluidStack fluid(String name, int amount) {
        return new FluidStack(FluidRegistry.getFluid(name), amount);
    }
}
