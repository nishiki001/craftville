package craftville.core.recipes;

import craftville.core.Tags;
import forestry.api.recipes.RecipeManagers;
import ic2.api.classic.recipe.ClassicRecipes;
import ic2.core.item.recipe.entry.RecipeInputItemStack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.tropicraft.core.common.drinks.Drink;
import net.tropicraft.core.common.drinks.MixerRecipes;
import net.tropicraft.core.common.item.ItemCocktail;
import net.tropicraft.core.registry.BlockRegistry;
import net.tropicraft.core.registry.ItemRegistry;

/**
 * The way to the Tropics. The first piña colada is mixed with spirit in Forestry's carpenter, in a mug that IC2's sawmill
 * cuts from a bundle of bamboo. Tropicraft takes any dizzy player on a beach chair at sunset along; here it has to be the
 * drink that made them dizzy, and not a pufferfish.
 */
public final class PinaColada {

    private static final String SPIRIT = "binnie.spirit.neutral", DRUNK = "craftvilleColada";
    private static final int SHOT = 100, MIXING_TIME = 40, MUGS = 2;
    /** Tropicraft's dizziness lasts ten seconds. */
    private static final int DIZZY = 200;

    private PinaColada() {
    }

    public static void registerMug() {
        ClassicRecipes.sawMill.addRecipe(new RecipeInputItemStack(new ItemStack(BlockRegistry.bundles, 1, 1)), new ItemStack(ItemRegistry.bambooMug, MUGS), Tags.MOD_ID + ":bamboo_mug");
    }

    public static void registerDrink() {
        if (FluidRegistry.isFluidRegistered(SPIRIT) && RecipeManagers.carpenterManager != null) {
            RecipeManagers.carpenterManager.addRecipe(MIXING_TIME, new FluidStack(FluidRegistry.getFluid(SPIRIT), SHOT), ItemStack.EMPTY, MixerRecipes.getItemStack(Drink.pinaColada),
                    "C", "P", "M", 'C', BlockRegistry.coconut, 'P', BlockRegistry.pineapple, 'M', ItemRegistry.bambooMug);
        }
    }

    @SubscribeEvent
    public static void onDrunk(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntityLiving() instanceof EntityPlayer && event.getItem().getItem() == ItemRegistry.cocktail && ItemCocktail.getDrink(event.getItem()) == Drink.pinaColada) {
            event.getEntityLiving().getEntityData().setLong(DRUNK, event.getEntityLiving().world.getTotalWorldTime());
        }
    }

    public static boolean hasJustDrunk(EntityPlayer player) {
        long since = player.world.getTotalWorldTime() - player.getEntityData().getLong(DRUNK);
        return player.getEntityData().hasKey(DRUNK) && since >= 0 && since <= DIZZY;
    }
}
