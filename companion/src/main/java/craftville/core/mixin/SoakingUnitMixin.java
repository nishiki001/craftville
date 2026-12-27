package craftville.core.mixin;

import betterwithaddons.crafting.manager.CraftingManagerCherryBox;
import betterwithaddons.tileentity.TileEntityBase;
import betterwithaddons.tileentity.TileEntityCherryBox;
import betterwithaddons.tileentity.TileEntitySoakingBox;
import craftville.core.water.HotSpring;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets a soaking unit make what only hot spring water can, while an aqueduct brings it some. */
@Mixin(value = TileEntityCherryBox.class, remap = false)
abstract class SoakingUnitMixin extends TileEntityBase {

    @Unique
    private static final String HOT = "craftvilleHot";
    @Unique
    private static final int CHECK_TIME = 100;

    @Unique
    private boolean craftville$hot;
    @Unique
    private long craftville$nextCheck;

    @Redirect(method = {"canWork", "finishItem"}, at = @At(value = "INVOKE",
            target = "Lbetterwithaddons/crafting/manager/CraftingManagerCherryBox;getWorkResult(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack orHotBath(CraftingManagerCherryBox recipes, ItemStack input) {
        ItemStack result = recipes.getWorkResult(input);
        if (!result.isEmpty() || !((Object) this instanceof TileEntitySoakingBox)) {
            return result;
        }
        ItemStack bathed = HotSpring.bathe(input);
        return bathed.isEmpty() || !craftville$isHot() ? ItemStack.EMPTY : bathed;
    }

    /** Looks now and then, and keeps the last answer while part of the aqueduct is not loaded. */
    @Unique
    private boolean craftville$isHot() {
        long now = world.getTotalWorldTime();
        if (now >= craftville$nextCheck) {
            craftville$nextCheck = now + CHECK_TIME;
            Boolean hot = HotSpring.reaches(world, pos);
            if (hot != null && hot != craftville$hot) {
                craftville$hot = hot;
                markDirty();
            }
        }
        return craftville$hot;
    }

    @Inject(method = "writeDataToNBT", at = @At("TAIL"))
    private void writeHot(NBTTagCompound data, CallbackInfo callback) {
        data.setBoolean(HOT, craftville$hot);
    }

    @Inject(method = "readDataFromNBT", at = @At("TAIL"))
    private void readHot(NBTTagCompound data, CallbackInfo callback) {
        craftville$hot = data.getBoolean(HOT);
    }
}
