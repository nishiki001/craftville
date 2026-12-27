package craftville.core.recipes;

import ic2.api.classic.recipe.ClassicRecipes;
import ic2.api.classic.recipe.machine.IMachineRecipeList;
import ic2.api.classic.recipe.machine.MachineOutput;
import ic2.api.recipe.IRecipeInput;
import ic2.core.block.machine.recipes.managers.BasicMachineRecipeList;
import ic2.core.inventory.filters.IFilter;
import ic2.core.item.recipe.entry.RecipeInputItemStack;
import ic2.core.item.recipe.entry.RecipeInputOreDict;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * The recipes of IC2's stone macerator, which would otherwise do all the electric one does. It is a rough mill: an ore gives
 * one dust and sometimes a second. Clay dust, the fireclay of furnaces, is the one thing only it can grind. Needs IC2 Classic.
 */
public final class StoneMacerator {

    public static final IMachineRecipeList RECIPES = new BasicMachineRecipeList("stoneMacerator");
    public static final IFilter INPUTS = stack -> RECIPES.getRecipeInAndOutput(stack, true) != null;

    private static final String[] ORES = {"oreIron", "oreGold", "oreCopper", "oreTin", "oreSilver"};

    private StoneMacerator() {
    }

    /** Takes the dust of each ore from the electric macerator, so it must run after IC2 has filled that. */
    public static void register() {
        for (String ore : ORES) {
            RecipeInputOreDict input = new RecipeInputOreDict(ore);
            input.getInputs().stream().map(stack -> ClassicRecipes.macerator.getRecipeInAndOutput(stack, true)).filter(Objects::nonNull).findFirst()
                    .ifPresent(recipe -> add(input, new MaybeSecond(single(recipe.getOutput().getAllOutputs().get(0)))));
        }
        copy(new ItemStack(Items.COAL));
        copy(new ItemStack(Items.COAL, 1, 1));
        copy(new ItemStack(Blocks.CLAY));
        ClassicRecipes.macerator.removeRecipe(new ItemStack(Blocks.CLAY));
    }

    private static void copy(ItemStack input) {
        IMachineRecipeList.RecipeEntry recipe = ClassicRecipes.macerator.getRecipeInAndOutput(input, true);
        if (recipe != null) {
            add(new RecipeInputItemStack(input), recipe.getOutput().copy());
        }
    }

    private static void add(IRecipeInput input, MachineOutput output) {
        RECIPES.addRecipe(input, output, "craftvillecore:" + output.getAllOutputs().get(0).getTranslationKey());
    }

    private static ItemStack single(ItemStack stack) {
        ItemStack one = stack.copy();
        one.setCount(1);
        return one;
    }

    static boolean isMaybeSecond(MachineOutput output) {
        return output instanceof MaybeSecond;
    }

    /** One item, and every other time one more. */
    private static final class MaybeSecond extends MachineOutput {

        MaybeSecond(ItemStack item) {
            super((NBTTagCompound) null, item);
        }

        @Override
        public List<ItemStack> getRecipeOutput(Random random, NBTTagCompound machine) {
            ItemStack result = items.get(0).copy();
            result.grow(random.nextInt(2));
            return Collections.singletonList(result);
        }

        @Override
        public MachineOutput copy() {
            return new MaybeSecond(items.get(0).copy());
        }

        @Override
        public boolean canOverride() {
            return false;
        }
    }
}
