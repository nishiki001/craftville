package craftville.core.gems;

import craftville.core.CraftvilleTab;
import craftville.core.Tags;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import net.silentchaos512.gems.api.SilentGemsAPI;
import net.silentchaos512.gems.api.recipe.altar.RecipeChaosAltar;
import net.silentchaos512.gems.api.tool.part.ToolPartRegistry;
import net.silentchaos512.gems.item.CraftingItems;

import java.util.EnumMap;
import java.util.Map;

/** More gems for Silent's Gems, from the worlds it does not know. Only for use when that mod is there. */
public final class WorldGems {

    public static final ItemWorldGem GEM = new ItemWorldGem("gem"), SUPER_GEM = new ItemWorldGem("gem_super");
    public static final ItemChaosStriker STRIKER = new ItemChaosStriker();
    /** Dilithium the chaos altar has charged, with a gem from space for a lens. */
    public static final Item CHARGED_DILITHIUM = new Item().setRegistryName(Tags.MOD_ID, "charged_dilithium").setTranslationKey(Tags.MOD_ID + ".charged_dilithium").setCreativeTab(CraftvilleTab.TAB);
    private static final int CHARGE = 400000;
    /** One kind of ore for each world that is installed. */
    public static final Map<Realm, BlockWorldGemOre> ORES = new EnumMap<>(Realm.class);

    private WorldGems() {
    }

    public static void registerBlocks(IForgeRegistry<Block> registry) {
        for (Realm realm : Realm.values()) {
            if (realm.isLoaded()) {
                BlockWorldGemOre ore = new BlockWorldGemOre(realm);
                ORES.put(realm, ore);
                registry.register(ore);
            }
        }
    }

    public static void registerItems(IForgeRegistry<Item> registry) {
        registry.registerAll(GEM, SUPER_GEM, STRIKER, CHARGED_DILITHIUM);
        ORES.values().forEach(ore -> registry.register(ore.createItem()));
        for (WorldGem gem : WorldGem.values()) {
            BlockWorldGemOre ore = ORES.get(gem.getRealm());
            if (ore != null) {
                OreDictionary.registerOre(gem.getOreName("ore"), new ItemStack(ore, 1, gem.getNumber()));
                OreDictionary.registerOre(gem.getOreName("gem"), GEM.stack(gem, 1));
                OreDictionary.registerOre(gem.getOreName("gem") + "Super", SUPER_GEM.stack(gem, 1));
                // The recipes for tools, which come next, are made for the parts that are known by then.
                ToolPartRegistry.putPart(new WorldGemPart(gem, GEM.stack(gem, 1), false));
                ToolPartRegistry.putPart(new WorldGemPart(gem, SUPER_GEM.stack(gem, 1), true));
            }
        }
    }

    /** Supercharged like any other gem. */
    public static void registerRecipes(IForgeRegistry<IRecipe> registry) {
        ItemStack chaos = CraftingItems.CHAOS_ESSENCE.getStack();
        for (WorldGem gem : WorldGem.values()) {
            BlockWorldGemOre ore = ORES.get(gem.getRealm());
            if (ore != null) {
                register(registry, "gem_super_" + gem.getName(), SUPER_GEM.stack(gem, 1), "CGC", "CDC", "CGC", 'C', chaos, 'G', gem.getOreName("gem"), 'D', "dustGlowstone");
                GameRegistry.addSmelting(new ItemStack(ore, 1, gem.getNumber()), GEM.stack(gem, 1), 1);
            }
        }
        register(registry, "chaos_striker", new ItemStack(STRIKER), "C C", " F ", "C C", 'C', chaos, 'F', new ItemStack(Items.FLINT_AND_STEEL, 1, OreDictionary.WILDCARD_VALUE));
    }

    /** The altar keeps its catalyst, so one gem is enough. */
    public static void registerAltar() {
        for (ItemStack dilithium : OreDictionary.getOres("gemDilithium", false)) {
            SilentGemsAPI.addAltarRecipe(new RecipeChaosAltar(new ItemStack(CHARGED_DILITHIUM), dilithium.copy(), CHARGE, SUPER_GEM.stack(WorldGem.HIBONITE, 1)));
        }
    }

    private static void register(IForgeRegistry<IRecipe> registry, String name, ItemStack result, Object... shape) {
        ResourceLocation id = new ResourceLocation(Tags.MOD_ID, name);
        registry.register(new ShapedOreRecipe(id, result, shape).setRegistryName(id));
    }
}
