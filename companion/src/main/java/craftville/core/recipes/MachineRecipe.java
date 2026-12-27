package craftville.core.recipes;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** What a machine takes, what it gives and what the player has to know about it. Each input lists its alternatives. */
public class MachineRecipe {

    public final List<List<ItemStack>> itemsIn = new ArrayList<>();
    public final List<List<FluidStack>> fluidsIn = new ArrayList<>();
    public final List<ItemStack> itemsOut = new ArrayList<>();
    public final List<FluidStack> fluidsOut = new ArrayList<>();
    /** What has to be in the machine as well, such as fuel or a lid. */
    public final List<List<ItemStack>> tools = new ArrayList<>();
    /** Translation keys, each with its arguments. */
    public final List<Object[]> notes = new ArrayList<>();
    private boolean heated;

    MachineRecipe in(List<ItemStack> alternatives) {
        itemsIn.add(alternatives);
        return this;
    }

    MachineRecipe in(ItemStack stack) {
        return in(Collections.singletonList(stack));
    }

    MachineRecipe inFluid(List<FluidStack> alternatives) {
        fluidsIn.add(alternatives);
        return this;
    }

    MachineRecipe in(FluidStack stack) {
        return inFluid(Collections.singletonList(stack));
    }

    MachineRecipe out(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            itemsOut.add(stack);
        }
        return this;
    }

    MachineRecipe out(FluidStack stack) {
        if (stack != null) {
            fluidsOut.add(stack);
        }
        return this;
    }

    MachineRecipe time(int ticks) {
        int seconds = ticks / 20;
        return note("time", String.format("%d:%02d", seconds / 60, seconds % 60));
    }

    MachineRecipe note(String key, Object... args) {
        Object[] note = new Object[args.length + 1];
        note[0] = "craftvillecore.recipe." + key;
        System.arraycopy(args, 0, note, 1, args.length);
        notes.add(note);
        return this;
    }

    /** Needs a fire below, which the note tells more about. */
    MachineRecipe heated(String key) {
        heated = true;
        return note(key);
    }

    MachineRecipe with(ItemStack... alternatives) {
        tools.add(Arrays.asList(alternatives));
        return this;
    }

    public boolean isHeated() {
        return heated;
    }

    boolean hasIngredients() {
        return itemsIn.stream().noneMatch(List::isEmpty) && fluidsIn.stream().noneMatch(List::isEmpty);
    }

    /** Everything the page shows, so recipes that look the same read the same. */
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        itemsIn.forEach(items -> text.append(items).append(' '));
        fluidsIn.forEach(fluids -> text.append(names(fluids)).append(' '));
        text.append("-> ").append(itemsOut).append(' ').append(names(fluidsOut));
        notes.forEach(note -> text.append(' ').append(Arrays.toString(note)));
        return text.toString();
    }

    private static List<String> names(List<FluidStack> fluids) {
        return fluids.stream().map(fluid -> fluid.amount + "x" + fluid.getFluid().getName()).collect(Collectors.toList());
    }
}
