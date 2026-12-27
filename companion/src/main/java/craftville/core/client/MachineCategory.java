package craftville.core.client;

import craftville.core.Tags;
import craftville.core.recipes.Machine;
import craftville.core.recipes.Screen;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

/** The tab of one machine in the recipe viewer, marked with the machine itself. */
public class MachineCategory implements IRecipeCategory<MachinePage> {

    private static final int HEIGHT = MachinePage.TEXT_Y + 3 * MachinePage.LINE;

    private final Machine machine;
    private final IDrawable background, icon;

    MachineCategory(Machine machine, IGuiHelper gui) {
        this.machine = machine;
        this.background = gui.createBlankDrawable(Screen.MAX_WIDTH, HEIGHT);
        this.icon = gui.createDrawableIngredient(machine.stack());
    }

    @Override
    public String getUid() {
        return machine.uid();
    }

    @Override
    public String getTitle() {
        String title = Tags.MOD_ID + ".machine." + machine.id();
        return I18n.hasKey(title) ? I18n.format(title) : machine.stack().getDisplayName();
    }

    @Override
    public String getModName() {
        return machine.modName();
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayout layout, MachinePage page, IIngredients ingredients) {
        Screen screen = page.screen;
        int left = page.left();
        IGuiFluidStackGroup fluids = layout.getFluidStacks();
        fluids(fluids, 0, true, left, screen.fluidsIn, ingredients.getInputs(VanillaTypes.FLUID));
        fluids(fluids, page.recipe.fluidsIn.size(), false, left, screen.fluidsOut, ingredients.getOutputs(VanillaTypes.FLUID));

        IGuiItemStackGroup items = layout.getItemStacks();
        int in = page.recipe.itemsIn.size(), out = page.recipe.itemsOut.size();
        slots(items, 0, in, true, left, screen.itemsIn);
        slots(items, in, out, false, left, screen.itemsOut);
        items.set(ingredients);
        slots(items, in + out, page.recipe.tools.size(), true, left, screen.tools);
        for (int i = 0; i < page.recipe.tools.size(); i++) {
            items.set(in + out + i, page.recipe.tools.get(i));
        }
    }

    /** The viewer counts a slot's border in. */
    private static void slots(IGuiItemStackGroup group, int first, int count, boolean input, int left, List<Screen.Area> areas) {
        for (int i = 0; i < count; i++) {
            group.init(first + i, input, left + areas.get(i).x - 1, areas.get(i).y - 1);
        }
    }

    private static void fluids(IGuiFluidStackGroup group, int first, boolean input, int left, List<Screen.Area> areas, List<List<FluidStack>> stacks) {
        for (int i = 0; i < stacks.size(); i++) {
            Screen.Area area = areas.get(i);
            int amount = stacks.get(i).isEmpty() ? 1 : stacks.get(i).get(0).amount;
            group.init(first + i, input, left + area.x, area.y, area.width, area.height, amount, false, null);
            group.set(first + i, stacks.get(i));
        }
    }
}
