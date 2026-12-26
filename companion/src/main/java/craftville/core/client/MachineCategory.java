package craftville.core.client;

import craftville.core.Tags;
import craftville.core.recipes.GrowthcraftMachine;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

/** The tab of one machine in the recipe viewer, titled and marked with the machine itself. */
public class MachineCategory implements IRecipeCategory<MachinePage> {

    private static final int WIDTH = 160, HEIGHT = MachinePage.TEXT_Y + 3 * MachinePage.LINE, ARROW_X = 60;
    private static final ResourceLocation FURNACE = new ResourceLocation("textures/gui/container/furnace.png");

    private final String uid;
    private final ItemStack machine;
    private final IDrawable background, icon, arrow;

    MachineCategory(String uid, ItemStack machine, IGuiHelper gui) {
        this.uid = uid;
        this.machine = machine;
        this.background = gui.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = gui.createDrawableIngredient(machine);
        this.arrow = gui.createDrawable(FURNACE, 79, 35, 24, 17);
    }

    static String uid(GrowthcraftMachine machine) {
        return Tags.MOD_ID + "." + machine.block;
    }

    @Override
    public String getUid() {
        return uid;
    }

    @Override
    public String getTitle() {
        return machine.getDisplayName();
    }

    @Override
    public String getModName() {
        return "Growthcraft";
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
    public void drawExtras(Minecraft minecraft) {
        arrow.draw(minecraft, ARROW_X, 0);
    }

    @Override
    public void setRecipe(IRecipeLayout layout, MachinePage page, IIngredients ingredients) {
        IGuiFluidStackGroup fluids = layout.getFluidStacks();
        IGuiItemStackGroup items = layout.getItemStacks();
        List<List<FluidStack>> fluidsIn = ingredients.getInputs(VanillaTypes.FLUID), fluidsOut = ingredients.getOutputs(VanillaTypes.FLUID);
        int in = fluidsIn.size(), out = fluidsOut.size();
        for (int i = 0; i < in; i++) {
            fluid(fluids, i, true, MachinePage.inX(i), MachinePage.inY(i), fluidsIn.get(i));
        }
        for (int i = 0; i < out; i++) {
            fluid(fluids, in + i, false, MachinePage.outX(i), MachinePage.outY(i), fluidsOut.get(i));
        }
        int itemsIn = page.recipe.itemsIn.size();
        for (int i = 0; i < itemsIn; i++) {
            items.init(i, true, MachinePage.inX(in + i), MachinePage.inY(in + i));
        }
        for (int i = 0; i < page.recipe.itemsOut.size(); i++) {
            items.init(itemsIn + i, false, MachinePage.outX(out + i), MachinePage.outY(out + i));
        }
        items.set(ingredients);
    }

    private static void fluid(IGuiFluidStackGroup group, int index, boolean input, int x, int y, List<FluidStack> stacks) {
        int amount = stacks.isEmpty() ? 1 : stacks.get(0).amount;
        group.init(index, input, x + 1, y + 1, 16, 16, amount, false, null);
        group.set(index, stacks);
    }
}
