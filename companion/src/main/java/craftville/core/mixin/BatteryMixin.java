package craftville.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Crushing one ore takes 16000 charge at 160 a tick. Railcraft's battery blocks held enough for a handful and gave out a
 * fraction of that pace, so nobody had a use for them. Now one or two run a rock crusher for a stack of ores.
 */
@Mixin(targets = {
        "mods.railcraft.common.blocks.charge.BlockBatteryNickelIron",
        "mods.railcraft.common.blocks.charge.BlockBatteryNickelZinc",
        "mods.railcraft.common.blocks.charge.BlockBatteryZincCarbon",
        "mods.railcraft.common.blocks.charge.BlockBatteryZincSilver"
}, remap = false)
abstract class BatteryMixin {

    private static final String SPEC = "Lmods/railcraft/api/charge/IBatteryBlock$Spec;<init>(Lmods/railcraft/api/charge/IBatteryBlock$State;DDD)V";

    @ModifyArg(method = "<clinit>", at = @At(value = "INVOKE", target = SPEC), index = 1)
    private static double holdMore(double capacity) {
        return capacity * 10;
    }

    @ModifyArg(method = "<clinit>", at = @At(value = "INVOKE", target = SPEC), index = 2)
    private static double giveFaster(double draw) {
        return draw * 5;
    }
}
