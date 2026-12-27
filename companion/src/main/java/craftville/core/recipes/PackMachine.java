package craftville.core.recipes;

import craftville.core.water.HotSpring;
import ic2.api.classic.recipe.ClassicRecipes;
import ic2.api.classic.recipe.custom.ILiquidFuelGeneratorRegistry;
import ic2.api.classic.recipe.machine.IMachineRecipeList;
import ic2.api.classic.recipe.machine.MachineOutput;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreIngredient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Machines of other mods that Craftville Core gives recipes. */
public enum PackMachine implements Machine {

    STONE_MACERATOR("ic2", "IC2 Classic", "ic2:blockmachinelv", 15, PackMachine::grinding,
            Screen.of("ic2:textures/guisprites/guistonemacerator.png", 52, 14, 92, 58).itemIn(56, 17).tool(56, 53).itemOut(116, 35)
                    .moving(79, 34, 24, 17, 176, 14, Screen.From.LEFT).moving(57, 37, 14, 14, 176, 0, Screen.From.BOTTOM)),
    WOOD_GASIFIER("ic2", "IC2 Classic", "ic2:blockmachinelv2", 0, () -> gasifying(160, 1000, new ItemStack(Items.COAL), new ItemStack(Items.COAL, 1, 1)),
            Screen.of("ic2:textures/guisprites/guiwoodgasser.png", 52, 14, 118, 58).itemIn(56, 17).tool(56, 53).itemOut(116, 49).fluidOut(151, 19, 14, 47)
                    .moving(79, 34, 24, 17, 176, 14, Screen.From.LEFT).moving(57, 37, 14, 14, 176, 0, Screen.From.BOTTOM)),
    ELECTRIC_WOOD_GASIFIER("ic2", "IC2 Classic", "ic2:blockmachinelv2", 1, () -> gasifying(130, 810),
            Screen.of("ic2:textures/guisprites/guielectricwoodgasser.png", 42, 14, 106, 58).itemIn(46, 17).itemOut(106, 35).fluidOut(131, 19, 14, 47)
                    .moving(69, 34, 24, 17, 176, 14, Screen.From.LEFT).moving(46, 36, 14, 14, 176, 0, Screen.From.BOTTOM)),
    HOT_SPRING("betterwithaddons", "Better With Addons", "betterwithaddons:cherrybox", 0, PackMachine::bathing,
            Screen.of("betterwithaddons:textures/gui/soakingbox.png", 51, 14, 90, 48).itemIn(56, 36).itemOut(116, 35)
                    .moving(79, 34, 24, 17, 176, 14, Screen.From.LEFT).moving(84, 18, 14, 14, 176, 0, Screen.From.TOP));

    private static final int GRINDING_TIME = 400, BATH_TIME = 500;

    private final String modId, modName, item;
    private final int meta;
    private final Supplier<List<MachineRecipe>> reader;
    private final Screen window;

    PackMachine(String modId, String modName, String item, int meta, Supplier<List<MachineRecipe>> reader, Screen window) {
        this.window = window;
        this.modId = modId;
        this.modName = modName;
        this.item = item;
        this.meta = meta;
        this.reader = reader;
    }

    @Override
    public String id() {
        return name().toLowerCase();
    }

    @Override
    public String modName() {
        return modName;
    }

    @Override
    public boolean isLoaded() {
        return Loader.isModLoaded(modId);
    }

    @Override
    public ItemStack stack() {
        return new ItemStack(Item.getByNameOrId(item), 1, meta);
    }

    @Override
    public List<MachineRecipe> recipes() {
        return reader.get();
    }

    @Override
    public Screen screen(MachineRecipe recipe) {
        return window;
    }

    private static List<MachineRecipe> grinding() {
        List<MachineRecipe> pages = new ArrayList<>();
        for (IMachineRecipeList.RecipeEntry recipe : StoneMacerator.RECIPES.getRecipeMap()) {
            MachineOutput output = recipe.getOutput();
            MachineRecipe page = new MachineRecipe().in(recipe.getInput().getInputs()).out(output.getAllOutputs().get(0)).time(GRINDING_TIME)
                    .with(new ItemStack(Items.COAL), new ItemStack(Items.COAL, 1, 1));
            pages.add(StoneMacerator.isMaybeSecond(output) ? page.note("maybe_second") : page);
        }
        return pages;
    }

    /** Neither gasifier has a list of recipes to read: a log makes charcoal and always the same amount of gas. */
    private static List<MachineRecipe> gasifying(int ticks, int gas, ItemStack... fuels) {
        Fluid fluid = FluidRegistry.getFluid("woodgas");
        ILiquidFuelGeneratorRegistry.BurnEntry burning = ClassicRecipes.fluidGenerator.getBurnEntry(fluid);
        MachineRecipe page = new MachineRecipe().in(Arrays.asList(new OreIngredient("logWood").getMatchingStacks())).out(new ItemStack(Items.COAL, 1, 1)).out(new FluidStack(fluid, gas)).time(ticks)
                .note("gas_power", (int) (burning.getProduction() * burning.getTicksLast() * gas / Fluid.BUCKET_VOLUME));
        return Collections.singletonList(fuels.length == 0 ? page : page.with(fuels));
    }

    private static List<MachineRecipe> bathing() {
        List<MachineRecipe> pages = new ArrayList<>();
        HotSpring.baths().forEach((in, out) -> pages.add(new MachineRecipe().in(in).out(out).time(BATH_TIME).note("hot_water").note("hot_aqueduct")));
        return pages;
    }
}
