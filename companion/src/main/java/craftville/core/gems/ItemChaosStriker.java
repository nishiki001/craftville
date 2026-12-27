package craftville.core.gems;

import craftville.core.CraftvilleTab;
import craftville.core.Tags;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Strikes chaos instead of sparks. It lights fires like a flint and steel, and nothing else opens the way to the Nether. */
public class ItemChaosStriker extends ItemFlintAndSteel {

    /** Set while a striker is at work on the server's thread; the fire looks for its frame as soon as it burns. */
    private static boolean striking;

    ItemChaosStriker() {
        setRegistryName(Tags.MOD_ID, "chaos_striker");
        setTranslationKey(Tags.MOD_ID + ".chaos_striker");
        setCreativeTab(CraftvilleTab.TAB);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (world.isRemote) {
            return super.onItemUse(player, world, pos, hand, side, x, y, z);
        }
        striking = true;
        try {
            return super.onItemUse(player, world, pos, hand, side, x, y, z);
        } finally {
            striking = false;
        }
    }

    @SubscribeEvent
    public static void onPortal(BlockEvent.PortalSpawnEvent event) {
        if (!event.getWorld().isRemote && !striking) {
            event.setCanceled(true);
        }
    }
}
