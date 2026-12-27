package craftville.core.mixin;

import craftville.core.recipes.PinaColada;
import net.minecraft.entity.player.EntityPlayerMP;
import net.tropicraft.core.common.dimension.TropicraftWorldUtils;
import net.tropicraft.core.common.event.MiscEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Only a piña colada takes a player on a beach chair to the Tropics, not everything that makes dizzy. */
@Mixin(value = MiscEvents.class, remap = false)
abstract class SunsetMixin {

    @Redirect(method = "tickServer(Lnet/minecraftforge/fml/common/gameevent/TickEvent$ServerTickEvent;)V", at = @At(value = "INVOKE",
            target = "Lnet/tropicraft/core/common/dimension/TropicraftWorldUtils;teleportPlayer(Lnet/minecraft/entity/player/EntityPlayerMP;)V"))
    private void travel(EntityPlayerMP player) {
        if (PinaColada.hasJustDrunk(player)) {
            TropicraftWorldUtils.teleportPlayer(player);
        }
    }
}
