package craftville.core.mixin;

import com.mojang.authlib.GameProfile;
import forestry.core.utils.PlayerUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forge keeps one fake player per owner, in the dimension it was first used in, and Forestry plants wherever that player
 * is. Without this, a second farm in another dimension puts its plants into the first one.
 */
@Mixin(value = PlayerUtil.class, remap = false)
abstract class PlayerUtilMixin {

    @Inject(method = "getFakePlayer", at = @At("RETURN"))
    private static void moveToRequestedWorld(World world, GameProfile profile, CallbackInfoReturnable<EntityPlayer> callback) {
        EntityPlayer player = callback.getReturnValue();
        if (player != null && player.world != world) {
            player.setWorld(world);
            player.dimension = world.provider.getDimension();
            ((EntityPlayerMP) player).interactionManager.setWorld((WorldServer) world);
        }
    }
}
