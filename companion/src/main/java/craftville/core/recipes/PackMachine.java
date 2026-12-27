package craftville.core.recipes;

import craftville.core.water.HotSpring;
import ic2.api.classic.recipe.machine.IMachineRecipeList;
import ic2.api.classic.recipe.machine.MachineOutput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Machines of other mods that Craftville Core gives recipes. */
public enum PackMachine implements Machine {

    STONE_MACERATOR("ic2", "IC2 Classic", "ic2:blockmachinelv", 15, PackMachine::grinding),
    HOT_SPRING("betterwithaddons", "Better With Addons", "betterwithaddons:cherrybox", 0, PackMachine::bathing);

    private static final int GRINDING_TIME = 400;

    private final String modId, modName, item;
    private final int meta;
    private final Supplier<List<MachineRecipe>> reader;

    PackMachine(String modId, String modName, String item, int meta, Supplier<List<MachineRecipe>> reader) {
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

    private static List<MachineRecipe> grinding() {
        List<MachineRecipe> pages = new ArrayList<>();
        for (IMachineRecipeList.RecipeEntry recipe : StoneMacerator.RECIPES.getRecipeMap()) {
            MachineOutput output = recipe.getOutput();
            MachineRecipe page = new MachineRecipe().in(recipe.getInput().getInputs()).out(output.getAllOutputs().get(0)).time(GRINDING_TIME);
            pages.add(StoneMacerator.isMaybeSecond(output) ? page.note("maybe_second") : page);
        }
        return pages;
    }

    private static List<MachineRecipe> bathing() {
        List<MachineRecipe> pages = new ArrayList<>();
        HotSpring.baths().forEach((in, out) -> pages.add(new MachineRecipe().in(in).out(out).note("hot_water").note("hot_aqueduct")));
        return pages;
    }
}
