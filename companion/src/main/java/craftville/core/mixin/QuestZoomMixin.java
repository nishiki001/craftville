package craftville.core.mixin;

import betterquesting.api2.client.gui.panels.lists.CanvasQuestLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A chapter opens a quarter larger than it is at most. The quest book would blow a small one up until it fills the window. */
@Mixin(value = CanvasQuestLine.class, remap = false)
abstract class QuestZoomMixin {

    private static final float LARGEST = 1.25F;

    @ModifyArg(method = "fitToWindow", at = @At(value = "INVOKE",
            target = "Lbetterquesting/api2/client/gui/panels/lists/CanvasQuestLine;setZoom(F)V"))
    private float notHuge(float zoom) {
        return Math.min(zoom, LARGEST);
    }
}
