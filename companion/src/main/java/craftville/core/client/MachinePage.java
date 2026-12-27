package craftville.core.client;

import craftville.core.recipes.Machine;
import craftville.core.recipes.MachineRecipe;
import craftville.core.recipes.Screen;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import java.util.Arrays;

/** One recipe of a machine as a page: the machine's screen, and notes below it. */
public class MachinePage implements IRecipeWrapper {

    static final int TEXT_Y = Screen.HEIGHT + 4, LINE = 10;
    private static final int TEXT_COLOR = 0x505050;

    final MachineRecipe recipe;
    final Screen screen;
    private final ScreenPicture picture;

    MachinePage(Machine machine, MachineRecipe recipe, IDrawable machineIcon, IGuiHelper gui) {
        this.recipe = recipe;
        this.screen = machine.screen(recipe);
        this.picture = new ScreenPicture(screen, machineIcon, gui);
    }

    /** Screens stand in the middle of the page. */
    int left() {
        return (Screen.MAX_WIDTH - screen.width()) / 2;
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
        picture.draw(minecraft, left(), recipe.isHeated());
        int y = TEXT_Y;
        for (Object[] note : recipe.notes) {
            String text = I18n.format((String) note[0], Arrays.copyOfRange(note, 1, note.length));
            minecraft.fontRenderer.drawString(text, (width - minecraft.fontRenderer.getStringWidth(text)) / 2, y, TEXT_COLOR);
            y += LINE;
        }
    }
}
