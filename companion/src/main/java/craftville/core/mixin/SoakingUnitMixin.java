package craftville.core.mixin;

import betterwithaddons.crafting.manager.CraftingManagerCherryBox;
import betterwithaddons.tileentity.TileEntityBase;
import betterwithaddons.tileentity.TileEntityCherryBox;
import betterwithaddons.tileentity.TileEntitySoakingBox;
import craftville.core.water.HotSpring;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets a soaking unit make what only hot spring water can, while an aqueduct brings it some. */
@Mixin(value = TileEntityCherryBox.class, remap = false)
abstract class SoakingUnitMixin extends TileEntityBase {

    @Redirect(method = {"canWork", "finishItem"}, at = @At(value = "INVOKE",
            target = "Lbetterwithaddons/crafting/manager/CraftingManagerCherryBox;getWorkResult(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack orHotBath(CraftingManagerCherryBox recipes, ItemStack input) {
        ItemStack bathed = (Object) this instanceof TileEntitySoakingBox ? HotSpring.bathe(input) : ItemStack.EMPTY;
        if (bathed.isEmpty()) {
            return recipes.getWorkResult(input);
        }
        return HotSpring.heats(world, pos) ? bathed : ItemStack.EMPTY;
    }
}
