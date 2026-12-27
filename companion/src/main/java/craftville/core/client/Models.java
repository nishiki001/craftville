package craftville.core.client;

import craftville.core.CraftvilleCore;
import craftville.core.Tags;
import craftville.core.farming.ItemFarmTube;
import craftville.core.farming.SpecialFarm;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** The models of our items and blocks. The tubes use Forestry's own, tinted in the colour of their farm. */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class Models {

    private static final int WHITE = 0xFFFFFFFF;

    private Models() {
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelResourceLocation model = new ModelResourceLocation(CraftvilleCore.TUBE.getRegistryName(), "inventory");
        for (SpecialFarm farm : SpecialFarm.values()) {
            ModelLoader.setCustomModelResourceLocation(CraftvilleCore.TUBE, farm.ordinal(), model);
        }
        for (Item item : new Item[]{CraftvilleCore.SPRING_SALT, CraftvilleCore.SPRING_EGG}) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
        ModelResourceLocation water = new ModelResourceLocation(CraftvilleCore.HOT_SPRING.getRegistryName(), "normal");
        ModelLoader.setCustomStateMapper(CraftvilleCore.HOT_SPRING, new StateMapperBase() {
            @Override
            protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                return water;
            }
        });
    }

    @SubscribeEvent
    public static void registerColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, layer) -> {
            SpecialFarm farm = ItemFarmTube.getFarm(stack);
            return layer == 0 || farm == null ? WHITE : farm.color;
        }, CraftvilleCore.TUBE);
    }
}
