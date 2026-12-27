package craftville.core.recipes;

import craftville.core.Tags;
import mods.railcraft.api.crafting.Crafters;
import mods.railcraft.api.crafting.IRockCrusherCrafter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreIngredient;

/**
 * Ores in Railcraft's rock crusher. A macerator gives two clean dusts; the crusher gives fewer, but it also breaks out what
 * else was in the stone. The pack turns Railcraft's own doubling off in its config. Needs Railcraft and IC2 Classic.
 */
public final class OreCrushing {

    private static final String DUST = "ic2:itemmisc", NUGGET = "railcraft:nugget";
    private static final int IRON = 0, GOLD = 1, COPPER = 2, TIN = 3, SILVER = 5;
    private static final int LEAD_NUGGET = 3, SILVER_NUGGET = 4, NICKEL_NUGGET = 6, ZINC_NUGGET = 8;
    private static final float SECOND = 0.5F, TRACE = 0.5F;

    private OreCrushing() {
    }

    public static void register() {
        metal("Iron", IRON, NICKEL_NUGGET);
        metal("Gold", GOLD, SILVER_NUGGET);
        metal("Copper", COPPER, ZINC_NUGGET);
        metal("Tin", TIN, ZINC_NUGGET);
        metal("Silver", SILVER, LEAD_NUGGET);
        // Nothing else gets more than one ingot out of these.
        heavy("Lead", LEAD_NUGGET, SILVER_NUGGET);
        heavy("Nickel", NICKEL_NUGGET, NICKEL_NUGGET);
        heavy("Zinc", ZINC_NUGGET, LEAD_NUGGET);
    }

    private static void metal(String ore, int dust, int trace) {
        recipe(ore).addOutput(stack(DUST, 1, dust)).addOutput(stack(DUST, 1, dust), SECOND).addOutput(stack(NUGGET, 3, trace), TRACE).register();
    }

    private static void heavy(String ore, int nugget, int trace) {
        recipe(ore).addOutput(stack(NUGGET, 9, nugget)).addOutput(stack(NUGGET, 6, nugget), SECOND).addOutput(stack(NUGGET, 3, trace), TRACE).register();
    }

    private static IRockCrusherCrafter.IRockCrusherRecipeBuilder recipe(String ore) {
        return Crafters.rockCrusher().makeRecipe(new OreIngredient("ore" + ore)).name(new ResourceLocation(Tags.MOD_ID, ore.toLowerCase()));
    }

    private static ItemStack stack(String item, int count, int meta) {
        return new ItemStack(Item.getByNameOrId(item), count, meta);
    }
}
