package craftville.core.client;

import craftville.core.recipes.MachineRecipe;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import java.util.Arrays;

/** One recipe of a machine as a page: inputs on the left, outputs on the right, notes below. */
public class MachinePage implements IRecipeWrapper {

    static final int SLOT = 18, IN_COLUMNS = 3, OUT_COLUMNS = 2, OUT_X = 90, TEXT_Y = 2 * SLOT + 4, LINE = 10, TEXT_COLOR = 0x505050;

    final MachineRecipe recipe;
    private final IDrawable slot;

    MachinePage(MachineRecipe recipe, IDrawable slot) {
        this.recipe = recipe;
        this.slot = slot;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputLists(VanillaTypes.ITEM, recipe.itemsIn);
        ingredients.setInputLists(VanillaTypes.FLUID, recipe.fluidsIn);
        ingredients.setOutputs(VanillaTypes.ITEM, recipe.itemsOut);
        ingredients.setOutputs(VanillaTypes.FLUID, recipe.fluidsOut);
    }

    @Override
    public void drawInfo(Minecraft minecraft, int width, int height, int mouseX, int mouseY) {
        for (int i = 0; i < recipe.fluidsIn.size() + recipe.itemsIn.size(); i++) {
            slot.draw(minecraft, inX(i), inY(i));
        }
        for (int i = 0; i < recipe.fluidsOut.size() + recipe.itemsOut.size(); i++) {
            slot.draw(minecraft, outX(i), outY(i));
        }
        int y = TEXT_Y;
        for (Object[] note : recipe.notes) {
            String text = I18n.format((String) note[0], Arrays.copyOfRange(note, 1, note.length));
            minecraft.fontRenderer.drawString(text, 0, y, TEXT_COLOR);
            y += LINE;
        }
    }

    static int inX(int index) {
        return index % IN_COLUMNS * SLOT;
    }

    static int inY(int index) {
        return index / IN_COLUMNS * SLOT;
    }

    static int outX(int index) {
        return OUT_X + index % OUT_COLUMNS * SLOT;
    }

    static int outY(int index) {
        return index / OUT_COLUMNS * SLOT;
    }
}
