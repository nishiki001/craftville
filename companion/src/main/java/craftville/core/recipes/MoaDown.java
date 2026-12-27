package craftville.core.recipes;

import com.gildedgames.the_aether.api.events.moas.MoaHatchEvent;
import craftville.core.CraftvilleCore;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** A moa that hatches in an incubator leaves some of its down behind. Needs the Aether. */
public final class MoaDown {

    public static final int PER_MOA = 2;

    private MoaDown() {
    }

    @SubscribeEvent
    public static void onHatch(MoaHatchEvent event) {
        TileEntity incubator = event.getTileEntity();
        if (!incubator.getWorld().isRemote) {
            InventoryHelper.spawnItemStack(incubator.getWorld(), incubator.getPos().getX(), incubator.getPos().getY() + 1, incubator.getPos().getZ(), new ItemStack(CraftvilleCore.MOA_DOWN, PER_MOA));
        }
    }
}
