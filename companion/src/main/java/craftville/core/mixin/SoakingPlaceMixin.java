package craftville.core.mixin;

import betterwithaddons.tileentity.TileEntityCherryBox;
import betterwithaddons.tileentity.TileEntitySoakingBox;
import craftville.core.water.HotSpring;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A hot bath needs no ice on top of the soaking unit and no water below it, only aqueducts with hot water on all four sides. */
@Mixin(value = TileEntitySoakingBox.class, remap = false)
abstract class SoakingPlaceMixin extends TileEntityCherryBox {

    @Inject(method = "isValidStructure", at = @At("RETURN"), cancellable = true)
    private void orHotBath(CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValue() && !HotSpring.bathe(inventory.getStackInSlot(0)).isEmpty()) {
            callback.setReturnValue(HotSpring.heats(world, pos));
        }
    }
}
