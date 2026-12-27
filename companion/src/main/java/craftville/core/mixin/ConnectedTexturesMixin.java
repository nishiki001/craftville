package craftville.core.mixin;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraftforge.client.model.IModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Connected Textures wraps every model that uses one of its textures. The barrels of YABBA can look like any block, so they always
 * do, and a wrapped barrel no longer knows which look it has: it is invisible, placed and in the hand.
 */
@Pseudo
@Mixin(targets = "team.chisel.ctm.client.util.TextureMetadataHandler", remap = false)
abstract class ConnectedTexturesMixin {

    @Inject(method = "wrap", at = @At("HEAD"), cancellable = true)
    private void leaveBarrels(IModel model, IBakedModel baked, CallbackInfoReturnable<IBakedModel> result) {
        if (baked.getClass().getName().equals("com.latmod.yabba.client.BakedBarrelBlockModel")) {
            result.setReturnValue(baked);
        }
    }
}
