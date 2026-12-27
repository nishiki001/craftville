package craftville.core.recipes;

import net.minecraft.world.storage.loot.LootPool;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Railcraft puts steel, plates and a locomotive into chests all over the world, long before anybody can make them. */
public final class ChestFinds {
    private static final String[] TOO_EARLY = {"railcraft:ingot", "railcraft:plate", "railcraft:gear", "railcraft:locomotive_steam_solid", "railcraft:cart_tank",
            "railcraft:armor_goggles", "railcraft:tool_charge_meter", "railcraft:tool_magnifying_glass", "railcraft:tool_signal_surveyor", "railcraft:tool_signal_tuner"};

    private ChestFinds() {
    }

    /** Railcraft takes what it adds to other chests out of tables of its own, so those are the only place to change. */
    @SubscribeEvent
    public static void load(LootTableLoadEvent event) {
        if (!event.getName().getNamespace().equals("railcraft") || event.getTable().isFrozen()) {
            return;
        }
        // Steel armour, steel tools and ingots, and nothing else.
        event.getTable().removePool("railcraft_general");
        for (String name : new String[]{"railcraft_tools", "railcraft_carts", "railcraft_resources"}) {
            LootPool pool = event.getTable().getPool(name);
            if (pool != null) {
                for (String item : TOO_EARLY) {
                    pool.removeEntry(item);
                }
            }
        }
    }
}
