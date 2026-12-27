package craftville.core.mixin;

import betterwithaddons.tileentity.TileEntityAqueductWater;
import betterwithaddons.tileentity.TileEntityBase;
import craftville.core.water.HotSpring;
import craftville.core.water.SpringCarrier;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Water in an aqueduct remembers whether it is hot, and tells the players near it when that changes. */
@Mixin(value = TileEntityAqueductWater.class, remap = false)
abstract class AqueductWaterMixin extends TileEntityBase implements SpringCarrier {

    @Unique
    private static final String HOT = "craftvilleHot";

    @Unique
    private boolean craftville$hot;

    @Override
    public boolean craftville$isHot() {
        return craftville$hot;
    }

    /** Better With Addons calls this whenever it looks where the water comes from. */
    @Inject(method = "setDistanceFromSource", at = @At("TAIL"))
    private void findHeat(int distance, CallbackInfo callback) {
        if (world != null && !world.isRemote) {
            boolean hot = HotSpring.comesHot(world, pos, distance, craftville$hot);
            if (hot != craftville$hot) {
                craftville$hot = hot;
                syncTE();
            }
        }
    }

    /** The colour of the water changes with the data. */
    @Override
    public boolean renderAfterData() {
        return true;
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
