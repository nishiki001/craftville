package craftville.core;

import craftville.core.farming.FarmCrops;
import craftville.core.farming.ItemFarmTube;
import forestry.api.core.ForestryAPI;
import forestry.api.modules.IModuleManager;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, dependencies = "required-after:forestry@[5.8.2.387,)")
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class CraftvilleCore {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);
    public static final ItemFarmTube TUBE = new ItemFarmTube();

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(TUBE);
    }

    /** Forestry creates its farms in init, so by post-init they exist and nothing has read their crop lists yet. */
    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        IModuleManager modules = ForestryAPI.moduleManager;
        if (modules.isModuleEnabled("forestry", "farming")) {
            FarmCrops.register(ForestryAPI.farmRegistry);
        } else {
            LOGGER.info("Forestry's farming module is disabled, nothing to do");
        }
    }
}
