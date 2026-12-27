package craftville.core.gems;

import craftville.core.CraftvilleTab;
import craftville.core.Tags;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import net.silentchaos512.gems.api.SilentGemsAPI;
import net.silentchaos512.gems.api.recipe.altar.RecipeChaosAltar;
import net.silentchaos512.gems.api.tool.part.ToolPartRegistry;
import net.silentchaos512.gems.init.ModItems;
import net.silentchaos512.gems.item.CraftingItems;
import net.silentchaos512.gems.lib.EnumGem;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** More gems for Silent's Gems, from the worlds it does not know. Only for use when that mod is there. */
public final class WorldGems {

    public static final ItemWorldGem GEM = new ItemWorldGem("gem"), SUPER_GEM = new ItemWorldGem("gem_super"), SHARD = new ItemWorldGem("gem_shard");
    public static final ItemChaosStriker STRIKER = new ItemChaosStriker();
    /** Dilithium the chaos altar has charged, with a gem from space for a lens. */
    public static final Item CHARGED_DILITHIUM = new Item().setRegistryName(Tags.MOD_ID, "charged_dilithium").setTranslationKey(Tags.MOD_ID + ".charged_dilithium").setCreativeTab(CraftvilleTab.TAB);
    private static final int CHARGE = 400000;
    /** The blocks of each kind, for each world that is installed. */
    public static final Map<GemKind, Map<Realm, BlockWorldGem>> BLOCKS = new EnumMap<>(GemKind.class);

    private WorldGems() {
    }

    public static ItemStack stack(GemKind kind, WorldGem gem, int count) {
        return new ItemStack(BLOCKS.get(kind).get(gem.getRealm()), count, gem.getNumber());
    }

    /** The gems of the worlds that are installed. */
    public static List<WorldGem> gems() {
        return Arrays.stream(WorldGem.values()).filter(gem -> gem.getRealm().isLoaded()).collect(Collectors.toList());
    }

    public static void registerBlocks(IForgeRegistry<Block> registry) {
        for (GemKind kind : GemKind.values()) {
            Map<Realm, BlockWorldGem> blocks = new EnumMap<>(Realm.class);
            for (Realm realm : Realm.values()) {
                if (realm.isLoaded()) {
                    blocks.put(realm, kind.create(realm));
                }
            }
            blocks.values().forEach(registry::register);
            BLOCKS.put(kind, blocks);
        }
    }

    public static void registerItems(IForgeRegistry<Item> registry) {
        registry.registerAll(GEM, SUPER_GEM, SHARD, STRIKER, CHARGED_DILITHIUM);
        BLOCKS.values().forEach(blocks -> blocks.values().forEach(block -> registry.register(block.createItem())));
        for (WorldGem gem : gems()) {
            OreDictionary.registerOre(gem.getOreName("ore"), stack(GemKind.ORE, gem, 1));
            OreDictionary.registerOre(gem.getOreName("block"), stack(GemKind.BLOCK, gem, 1));
            OreDictionary.registerOre(gem.getOreName("block") + "Super", stack(GemKind.SUPER_BLOCK, gem, 1));
            OreDictionary.registerOre("blockGlass", stack(GemKind.GLASS, gem, 1));
            OreDictionary.registerOre(gem.getOreName("gem"), GEM.stack(gem, 1));
            OreDictionary.registerOre(gem.getOreName("gem") + "Super", SUPER_GEM.stack(gem, 1));
            OreDictionary.registerOre(gem.getOreName("nugget"), SHARD.stack(gem, 1));
            // The recipes for tools, which come next, are made for the parts that are known by then.
            ToolPartRegistry.putPart(new WorldGemPart(gem, GEM.stack(gem, 1), false));
            ToolPartRegistry.putPart(new WorldGemPart(gem, SUPER_GEM.stack(gem, 1), true));
        }
    }

    /** What Silent's Gems makes of its own gems, by the same recipes. */
    public static void registerRecipes(IForgeRegistry<IRecipe> registry) {
        ItemStack chaos = CraftingItems.CHAOS_ESSENCE.getStack(), enriched = CraftingItems.ENRICHED_CHAOS_ESSENCE.getStack();
        ItemStack bricks = new ItemStack(Blocks.STONEBRICK, 1, OreDictionary.WILDCARD_VALUE);
        for (WorldGem gem : gems()) {
            String name = "_" + gem.getName(), stone = gem.getOreName("gem"), block = gem.getOreName("block"), shard = gem.getOreName("nugget");
            register(registry, "gem_super" + name, SUPER_GEM.stack(gem, 1), "CGC", "CDC", "CGC", 'C', chaos, 'G', stone, 'D', "dustGlowstone");
            register(registry, "gem_block" + name, stack(GemKind.BLOCK, gem, 1), "GGG", "GGG", "GGG", 'G', stone);
            register(registry, "gem_from_block" + name, GEM.stack(gem, 9), "B", 'B', block);
            register(registry, "gem_shard" + name, SHARD.stack(gem, 9), "G", 'G', stone);
            register(registry, "gem_from_shards" + name, GEM.stack(gem, 1), "SSS", "SSS", "SSS", 'S', shard);
            register(registry, "gem_block_super" + name, stack(GemKind.SUPER_BLOCK, gem, 1), " G ", "GOG", " G ", 'G', stone + "Super", 'O', "obsidian");
            register(registry, "gem_glass" + name, stack(GemKind.GLASS, gem, 8), "BBB", "BSB", "BBB", 'B', "blockGlass", 'S', shard);
            register(registry, "gem_brick_coated" + name, stack(GemKind.COATED_BRICK, gem, 8), "BBB", "BGB", "BBB", 'B', bricks, 'G', stone);
            register(registry, "gem_brick_speckled" + name, stack(GemKind.SPECKLED_BRICK, gem, 8), "BBB", "BSB", "BBB", 'B', bricks, 'S', shard);
            register(registry, "gem_lamp" + name, stack(GemKind.LAMP, gem, 1), "RLR", "LGL", "RLR", 'R', "dustRedstone", 'L', "dustGlowstone", 'G', stone);
            ResourceLocation inverted = new ResourceLocation(Tags.MOD_ID, "gem_lamp_inverted" + name);
            registry.register(new ShapelessOreRecipe(inverted, stack(GemKind.INVERTED_LAMP, gem, 1), stack(GemKind.LAMP, gem, 1), Blocks.REDSTONE_TORCH).setRegistryName(inverted));
            GameRegistry.addSmelting(stack(GemKind.ORE, gem, 1), GEM.stack(gem, 1), 1);

            EnumGem lookalike = gem.getLookalike();
            register(registry, "chaos_gem" + name, of("chaosgem", lookalike.ordinal(), 1), "EEE", "EBE", "EEE", 'E', enriched, 'B', block);
            register(registry, "return_home" + name, of("returnhomecharm", lookalike.ordinal(), 1), " S ", "SGS", "IOI", 'S', CraftingItems.GILDED_STRING.getStack(), 'G', stone, 'I', "ingotGold", 'O', of("chaosorb", 1, 1));
            register(registry, "holding_gem" + name, ModItems.holdingGem.construct(lookalike), "ICI", "G G", "ICI", 'I', "ingotGold", 'C', enriched, 'G', stone);
            String set = lookalike.getSet() == EnumGem.Set.CLASSIC ? "" : lookalike.getSet().name().toLowerCase(Locale.ROOT);
            register(registry, "teleporter" + name, of("teleporter" + set, lookalike.ordinal() & 15, 2), "CEC", " B ", "CEC", 'C', enriched, 'E', CraftingItems.ENDER_ESSENCE.getStack(), 'B', block);
        }
        register(registry, "chaos_striker", new ItemStack(STRIKER), "C C", " F ", "C C", 'C', chaos, 'F', new ItemStack(Items.FLINT_AND_STEEL, 1, OreDictionary.WILDCARD_VALUE));
    }

    private static ItemStack of(String name, int damage, int count) {
        return GameRegistry.makeItemStack("silentgems:" + name, damage, count, null);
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
