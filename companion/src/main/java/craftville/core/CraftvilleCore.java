package craftville.core;

import craftville.core.farming.FarmCrops;
import craftville.core.farming.ItemFarmTube;
import craftville.core.gems.GemGenerator;
import craftville.core.gems.ItemChaosStriker;
import craftville.core.gems.WorldGems;
import craftville.core.recipes.MoaDown;
import craftville.core.recipes.OreCrushing;
import craftville.core.recipes.OreHardness;
import craftville.core.recipes.PinaColada;
import craftville.core.recipes.RocketFuel;
import craftville.core.recipes.StoneMacerator;
import craftville.core.recipes.WorldBosses;
import craftville.core.water.BlockHotSpring;
import craftville.core.water.BlockSpringVent;
import craftville.core.water.SpringGenerator;
import forestry.api.core.ForestryAPI;
import forestry.api.modules.IModuleManager;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import craftville.core.recipes.BedRecipes;
import craftville.core.recipes.ChestFinds;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, 
        dependencies = "required-after:forestry@[5.8.2.387,);after:ic2;after:railcraft;after:betterwithaddons;after:advancedrocketry;after:extratrees;after:tropicraft;after:silentgems;after:atum;after:aether_legacy;after:theaurorian")
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class CraftvilleCore {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);
    public static final ItemFarmTube TUBE = new ItemFarmTube();
    public static final Item SPRING_SALT = named(new Item(), "spring_salt");
    public static final Item SPRING_EGG = named(new ItemFood(5, 0.8F, false), "spring_egg");
    /** Parts of the treasures, from bosses and an incubator. */
    public static final Item SUN_DISC = named(new Item(), "sun_disc");
    public static final Item SLIDER_HEART = named(new Item(), "slider_heart");
    public static final Item QUEEN_FEATHER = named(new Item(), "queen_feather");
    public static final Item SUN_EMBER = named(new Item(), "sun_ember");
    public static final Item MOA_DOWN = named(new Item(), "moa_down");
    /** One treasure for each world, a tool for the machines of the next tier. */
    public static final Item EYE_OF_RA = named(new Item(), "eye_of_ra").setMaxStackSize(1);
    public static final Item GYROSCOPE = named(new Item(), "gyroscope").setMaxStackSize(1);
    public static final Item TIDAL_PEARL = named(new Item(), "tidal_pearl").setMaxStackSize(1);
    public static final Item MOON_CORE = named(new Item(), "moon_core").setMaxStackSize(1);
    public static final BlockHotSpring HOT_SPRING = new BlockHotSpring();
    public static final BlockSpringVent SPRING_VENT = new BlockSpringVent();

    private static Item named(Item item, String name) {
        return item.setRegistryName(Tags.MOD_ID, name).setTranslationKey(Tags.MOD_ID + "." + name).setCreativeTab(CraftvilleTab.TAB);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(HOT_SPRING, SPRING_VENT);
        if (Loader.isModLoaded("silentgems")) {
            WorldGems.registerBlocks(event.getRegistry());
        }
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(TUBE, SPRING_SALT, SPRING_EGG, SUN_DISC, SLIDER_HEART, QUEEN_FEATHER, SUN_EMBER, MOA_DOWN, EYE_OF_RA, GYROSCOPE, TIDAL_PEARL, MOON_CORE);
        // What a spring leaves behind is mostly saltpeter.
        OreDictionary.registerOre("dustSaltpeter", SPRING_SALT);
        if (Loader.isModLoaded("silentgems")) {
            WorldGems.registerItems(event.getRegistry());
        }
    }

    /** Last of all, so that the recipes of the other mods are there. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        if (Loader.isModLoaded("betterwithmods")) {
            BedRecipes.register(event.getRegistry());
        }
        if (Loader.isModLoaded("silentgems")) {
            WorldGems.registerRecipes(event.getRegistry());
        }
    }

    /** Its sister is called Better With Mods, and lists of mods sort by the letter. */
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModContainer addons = Loader.instance().getIndexedModList().get("betterwithaddons");
        if (addons != null) {
            addons.getMetadata().name = "Better With Addons";
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (Loader.isModLoaded("betterwithaddons")) {
            GameRegistry.registerWorldGenerator(new SpringGenerator(), 0);
        }
        if (Loader.isModLoaded("silentgems")) {
            GameRegistry.registerWorldGenerator(new GemGenerator(), 0);
            MinecraftForge.EVENT_BUS.register(ItemChaosStriker.class);
        }
        MinecraftForge.EVENT_BUS.register(WorldBosses.class);
        if (Loader.isModLoaded("railcraft")) {
            MinecraftForge.EVENT_BUS.register(ChestFinds.class);
        }
        if (Loader.isModLoaded("aether_legacy")) {
            MinecraftForge.EVENT_BUS.register(MoaDown.class);
        }
    }

    /** The other mods have their recipes by post-init, and the recipe viewer has not read them yet. */
    private static void registerMachines() {
        if (Loader.isModLoaded("ic2")) {
            StoneMacerator.register();
            if (Loader.isModLoaded("railcraft")) {
                OreCrushing.register();
            }
        }
        if (Loader.isModLoaded("tropicraft")) {
            MinecraftForge.EVENT_BUS.register(PinaColada.class);
            PinaColada.registerDrink();
            if (Loader.isModLoaded("ic2")) {
                PinaColada.registerMug();
            }
        }
        if (Loader.isModLoaded("advancedrocketry")) {
            if (Loader.isModLoaded("silentgems")) {
                WorldGems.registerAltar();
            }
            RocketFuel.register();
            OreHardness.register();
        }
    }

    /** Forestry creates its farms in init, so by post-init they exist and nothing has read their crop lists yet. */
    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        registerMachines();
        IModuleManager modules = ForestryAPI.moduleManager;
        if (modules.isModuleEnabled("forestry", "farming")) {
            FarmCrops.register(ForestryAPI.farmRegistry);
        } else {
            LOGGER.info("Forestry's farming module is disabled, nothing to do");
        }
    }
}
