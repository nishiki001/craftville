package craftville.core.recipes;

import craftville.core.CraftvilleCore;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.LinkedHashMap;
import java.util.Map;

/** What the bosses of other worlds leave behind for that world's treasure, besides their own loot. */
public final class WorldBosses {

    private static final Map<ResourceLocation, Item> PARTS = new LinkedHashMap<>();

    static {
        PARTS.put(new ResourceLocation("atum", "pharaoh"), CraftvilleCore.SUN_DISC);
        PARTS.put(new ResourceLocation("aether_legacy", "slider"), CraftvilleCore.SLIDER_HEART);
        PARTS.put(new ResourceLocation("aether_legacy", "valkyrie_queen"), CraftvilleCore.QUEEN_FEATHER);
        PARTS.put(new ResourceLocation("aether_legacy", "sun_spirit"), CraftvilleCore.SUN_EMBER);
    }

    private WorldBosses() {
    }

    /** Only of the bosses that are there. */
    public static Map<ResourceLocation, Item> parts() {
        Map<ResourceLocation, Item> parts = new LinkedHashMap<>(PARTS);
        parts.keySet().removeIf(boss -> !EntityList.isRegistered(boss));
        return parts;
    }

    /** Like the boss's key, a part neither burns nor blows up. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        Entity boss = event.getEntity();
        Item part = PARTS.get(EntityList.getKey(boss));
        if (part != null) {
            EntityItem drop = new EntityItem(boss.world, boss.posX, boss.posY + 0.5, boss.posZ, new ItemStack(part));
            drop.setEntityInvulnerable(true);
            drop.setDefaultPickupDelay();
            event.getDrops().add(drop);
        }
    }
}
