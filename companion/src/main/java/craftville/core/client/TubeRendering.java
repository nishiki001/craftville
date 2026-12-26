package craftville.core.client;

import craftville.core.CraftvilleCore;
import craftville.core.Tags;
import craftville.core.farming.ItemFarmTube;
import craftville.core.farming.SpecialFarm;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Draws the tubes with Forestry's own model, tinted in the colour of their farm. */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class TubeRendering {

    private static final int WHITE = 0xFFFFFFFF;

    private TubeRendering() {
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelResourceLocation model = new ModelResourceLocation(CraftvilleCore.TUBE.getRegistryName(), "inventory");
        for (SpecialFarm farm : SpecialFarm.values()) {
            ModelLoader.setCustomModelResourceLocation(CraftvilleCore.TUBE, farm.ordinal(), model);
        }
    }

    @SubscribeEvent
    public static void registerColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, layer) -> {
            SpecialFarm farm = ItemFarmTube.getFarm(stack);
            return layer == 0 || farm == null ? WHITE : farm.color;
        }, CraftvilleCore.TUBE);
    }
}
