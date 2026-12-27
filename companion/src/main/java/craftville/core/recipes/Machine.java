package craftville.core.recipes;

import craftville.core.Tags;
import net.minecraft.item.ItemStack;

import java.util.List;

/** A machine whose recipes get pages of ours in the recipe viewer. */
public interface Machine {

    String id();

    /** The name of the mod the machine comes from, as the viewer shows it. */
    String modName();

    boolean isLoaded();

    ItemStack stack();

    List<MachineRecipe> recipes();

    /** How the page of this recipe looks. */
    default Screen screen(MachineRecipe recipe) {
        return Screen.around(recipe);
    }

    default String uid() {
        return Tags.MOD_ID + "." + id();
    }
}
