package craftville.core.recipes;

import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import zmaster587.advancedRocketry.tile.multiblock.machine.TileChemicalReactor;
import zmaster587.libVulpes.recipe.RecipesMachine;

/**
 * Rocket fuel is made of light fuel from BuildCraft's distiller and oxygen, no longer of hydrogen, which leads the way to
 * space through an oil refinery. Needs Advanced Rocketry; its recipe stays where there is no such fuel.
 */
public final class RocketFuel {

    private static final String FUEL = "rocketfuel", OXYGEN = "oxygen", HYDROGEN = "hydrogen", LIGHT_FUEL = "fuel_light";
    private static final int PART = 10, TIME = 100, POWER = 10;

    private RocketFuel() {
    }

    public static void register() {
        if (FluidRegistry.isFluidRegistered(LIGHT_FUEL)) {
            RecipesMachine machines = RecipesMachine.getInstance();
            machines.getRecipes(TileChemicalReactor.class).removeIf(recipe -> isAbout(FUEL, recipe.getFluidOutputs()) && isAbout(HYDROGEN, recipe.getFluidIngredients()));
            machines.addRecipe(TileChemicalReactor.class, (Object) fluid(FUEL, 2 * PART), TIME, POWER, fluid(OXYGEN, PART), fluid(LIGHT_FUEL, PART));
        }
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
