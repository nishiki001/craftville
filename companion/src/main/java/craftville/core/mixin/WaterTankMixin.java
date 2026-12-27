package craftville.core.mixin;

import betterwithaddons.block.BlockAqueductWater;
import mods.railcraft.common.blocks.logic.Logic;
import mods.railcraft.common.blocks.logic.WaterGeneratorLogic;
import mods.railcraft.common.fluids.Fluids;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An aqueduct that ends at the wall of Railcraft's water tank fills it. The tank itself only collects rain. */
@Mixin(value = WaterGeneratorLogic.class, remap = false)
abstract class WaterTankMixin extends Logic {

    /** One end carries what a steam turbine boils away, four times over. */
    private static final int INTERVAL = 20, WATER = 200;

    WaterTankMixin(Logic.Adapter adapter) {
        super(adapter);
    }

    @Inject(method = "updateServer", at = @At("TAIL"))
    private void fromAqueducts(CallbackInfo callback) {
        clock().onInterval(INTERVAL, () -> {
            World world = theWorld();
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                BlockPos water = getPos().offset(side);
                if (world.isBlockLoaded(water) && world.getBlockState(water).getBlock() instanceof BlockAqueductWater) {
                    getLogic(IFluidHandler.class).ifPresent(tank -> tank.fill(Fluids.WATER.get(WATER), true));
                }
            }
        });
    }
}
