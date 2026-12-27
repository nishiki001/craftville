package craftville.core.mixin;

import craftville.core.recipes.PackMachine;
import ic2.core.platform.registry.Ic2Items;
import ic2.jeiIntigration.core.JeiPlugin;
import mezz.jei.api.IModRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Shows the stone macerator beside its own recipes, not beside the electric one's. The two share a screen, so its arrow opens both. */
@Mixin(value = JeiPlugin.class, remap = false)
abstract class Ic2PagesMixin {

    private static final String ELECTRIC = "macerator";

    @Redirect(method = "register", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/IModRegistry;addRecipeCatalyst(Ljava/lang/Object;[Ljava/lang/String;)V"))
    private void catalyst(IModRegistry registry, Object machine, String... pages) {
        if (machine != Ic2Items.stoneMacerator || !pages[0].equals(ELECTRIC)) {
            registry.addRecipeCatalyst(machine, pages);
        }
    }

    @Redirect(method = "register", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/IModRegistry;addRecipeClickArea(Ljava/lang/Class;IIII[Ljava/lang/String;)V"))
    private void clickArea(IModRegistry registry, Class<?> screen, int x, int y, int width, int height, String... pages) {
        registry.addRecipeClickArea((Class) screen, x, y, width, height,
                pages[0].equals(ELECTRIC) ? new String[]{ELECTRIC, PackMachine.STONE_MACERATOR.uid()} : pages);
    }
}
