package craftville.core.recipes;

import craftville.core.water.HotSpring;
import ic2.api.classic.recipe.machine.IMachineRecipeList;
import ic2.api.classic.recipe.machine.MachineOutput;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Machines of other mods that Craftville Core gives recipes. */
public enum PackMachine implements Machine {

    STONE_MACERATOR("ic2", "IC2 Classic", "ic2:blockmachinelv", 15, PackMachine::grinding,
            Screen.of("ic2:textures/guisprites/guistonemacerator.png", 52, 14, 92, 58).itemIn(56, 17).tool(56, 53).itemOut(116, 35)
                    .moving(79, 34, 24, 17, 176, 14, Screen.From.LEFT).moving(57, 37, 14, 14, 176, 0, Screen.From.BOTTOM)),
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

    private static List<MachineRecipe> bathing() {
        List<MachineRecipe> pages = new ArrayList<>();
        HotSpring.baths().forEach((in, out) -> pages.add(new MachineRecipe().in(in).out(out).time(BATH_TIME).note("hot_water").note("hot_aqueduct")));
        return pages;
    }
}
