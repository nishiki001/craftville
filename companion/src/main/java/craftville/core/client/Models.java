package craftville.core.client;

import betterwithaddons.block.ModBlocks;
import craftville.core.CraftvilleCore;
import craftville.core.Tags;
import craftville.core.farming.ItemFarmTube;
import craftville.core.farming.SpecialFarm;
import craftville.core.gems.BlockWorldGem;
import craftville.core.gems.BlockWorldGemLamp;
import craftville.core.gems.BlockWorldGemOre;
import craftville.core.gems.GemKind;
import craftville.core.gems.WorldGem;
import craftville.core.gems.WorldGems;
import craftville.core.water.HotSpring;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.biome.BiomeColorHelper;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;

/** The models of our items and blocks. The tubes use Forestry's own, tinted in the colour of their farm. */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class Models {

    private static final int WHITE = 0xFFFFFFFF, HOT_WATER = 0x3FD9B4;
    /** What vanilla paints into its water, by colour. Ours is painted white. */
    private static final int RED = 50, GREEN = 72, BLUE = 255;

    private Models() {
    }

    /** After Better With Addons has chosen its own. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void registerModels(ModelRegistryEvent event) {
        ModelResourceLocation model = new ModelResourceLocation(CraftvilleCore.TUBE.getRegistryName(), "inventory");
        for (SpecialFarm farm : SpecialFarm.values()) {
            ModelLoader.setCustomModelResourceLocation(CraftvilleCore.TUBE, farm.ordinal(), model);
        }
        for (Item item : new Item[]{CraftvilleCore.SPRING_SALT, CraftvilleCore.SPRING_EGG, CraftvilleCore.SUN_DISC, CraftvilleCore.SLIDER_HEART, CraftvilleCore.QUEEN_FEATHER, CraftvilleCore.SUN_EMBER,
                CraftvilleCore.MOA_DOWN, CraftvilleCore.EYE_OF_RA, CraftvilleCore.GYROSCOPE, CraftvilleCore.TIDAL_PEARL, CraftvilleCore.MOON_CORE}) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
        if (Loader.isModLoaded("silentgems")) {
            registerGems();
        }
        ModelResourceLocation water = new ModelResourceLocation(CraftvilleCore.HOT_SPRING.getRegistryName(), "normal");
        StateMapperBase asWater = new StateMapperBase() {
            @Override
            protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                return water;
            }
        };
        ModelLoader.setCustomStateMapper(CraftvilleCore.HOT_SPRING, asWater);
        if (Loader.isModLoaded("betterwithaddons")) {
            ModelLoader.setCustomStateMapper(ModBlocks.AQUEDUCT_WATER, asWater);
        }
    }

    private static void registerGems() {
        for (WorldGem gem : WorldGems.gems()) {
            for (Item item : new Item[]{WorldGems.GEM, WorldGems.SUPER_GEM, WorldGems.SHARD}) {
                ModelLoader.setCustomModelResourceLocation(item, gem.ordinal(), new ModelResourceLocation(item.getRegistryName(), "gem=" + gem.getName()));
            }
        }
        // An ore has a file for each world, because of its rock. Of anything else there is one file with all the gems.
        StateMapperBase byGem = new StateMapperBase() {
            @Override
            protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                BlockWorldGem block = (BlockWorldGem) state.getBlock();
                boolean lit = block instanceof BlockWorldGemLamp && state.getValue(BlockWorldGemLamp.LIT);
                return block instanceof BlockWorldGemOre ? new ModelResourceLocation(block.getRegistryName(), getPropertyString(state.getProperties()))
                        : new ModelResourceLocation(Tags.MOD_ID + ":" + (lit ? "gem_lamp_lit" : block instanceof BlockWorldGemLamp ? "gem_lamp" : block.getKind().getName()), "gem=" + block.getGem(state).getName());
            }
        };
        WorldGems.BLOCKS.values().forEach(blocks -> blocks.values().forEach(block -> {
            ModelLoader.setCustomStateMapper(block, byGem);
            Map<IBlockState, ModelResourceLocation> models = byGem.putStateModelLocations(block);
            NonNullList<ItemStack> items = NonNullList.create();
            block.getSubBlocks(CreativeTabs.SEARCH, items);
            for (ItemStack stack : items) {
                IBlockState state = block.getStateFromMeta(stack.getItemDamage());
                // An inverted lamp shines in the hand.
                ModelLoader.setCustomModelResourceLocation(stack.getItem(), stack.getItemDamage(), models.get(block.getKind() == GemKind.INVERTED_LAMP ? state.withProperty(BlockWorldGemLamp.LIT, true) : state));
            }
        }));
        for (Item item : new Item[]{WorldGems.STRIKER, WorldGems.CHARGED_DILITHIUM}) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    /** Water in an aqueduct shows whether it is hot. */
    @SubscribeEvent
    public static void registerWaterColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler((state, world, pos, layer) -> HOT_WATER, CraftvilleCore.HOT_SPRING);
        if (Loader.isModLoaded("betterwithaddons")) {
            event.getBlockColors().registerBlockColorHandler((state, world, pos, layer) -> {
                if (world == null || pos == null) {
                    return coldWater(WHITE);
                }
                return HotSpring.isHot(world, pos) ? HOT_WATER : coldWater(BiomeColorHelper.getWaterColorAtPos(world, pos));
            }, ModBlocks.AQUEDUCT_WATER);
        }
    }

    private static int coldWater(int biome) {
        return (biome >> 16 & 255) * RED / 255 << 16 | (biome >> 8 & 255) * GREEN / 255 << 8 | (biome & 255) * BLUE / 255;
    }

    @SubscribeEvent
    public static void registerColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler((stack, layer) -> {
            SpecialFarm farm = ItemFarmTube.getFarm(stack);
            return layer == 0 || farm == null ? WHITE : farm.color;
        }, CraftvilleCore.TUBE);
    }
}
