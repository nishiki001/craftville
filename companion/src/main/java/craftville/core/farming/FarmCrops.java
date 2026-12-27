package craftville.core.farming;

import craftville.core.CraftvilleCore;
import forestry.api.circuits.ChipsetManager;
import forestry.api.circuits.ICircuitRegistry;
import forestry.api.farming.IFarmProperties;
import forestry.api.farming.IFarmRegistry;
import forestry.api.farming.IFarmable;
import forestry.api.recipes.RecipeManagers;
import forestry.farming.circuits.CircuitFarmLogic;
import forestry.farming.logic.ForestryFarmIdentifier;
import forestry.farming.logic.farmables.FarmableStacked;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Every plant this mod teaches the multi-farm. Blocks and items are looked up by name, so no other mod is needed to
 * compile or run; a name that is missing although its mod is present is reported, since it means that mod changed.
 */
public final class FarmCrops {

    private static final ItemStack COARSE_DIRT_ITEM = new ItemStack(Blocks.DIRT, 1, BlockDirt.DirtType.COARSE_DIRT.getMetadata());
    private static final IBlockState COARSE_DIRT = Blocks.DIRT.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT);
    /** What Forestry's own tubes take, in millibuckets. */
    private static final int GLASS_PER_TUBES = 500;

    private final IFarmRegistry registry;
    private int registered;

    private FarmCrops(IFarmRegistry registry) {
        this.registry = registry;
    }

    public static void register(IFarmRegistry registry) {
        FarmCrops crops = new FarmCrops(registry);
        crops.fieldCrops();
        crops.perennials();
        crops.saplings();
        crops.specialFarms();
        CraftvilleCore.LOGGER.info("Added {} plants to the multi-farm", crops.registered);
    }

    private void fieldCrops() {
        crop("atum:emmer_wheat", "atum:emmer_seeds", 7);
        crop("atum:flax_block", "atum:flax_seeds", 7);
        crop("theaurorian:lavendercrop", "theaurorian:lavenderseeds", 7);
        crop("theaurorian:silkberrycrop", "theaurorian:silkberry", 7);
        crop("betterwithaddons:crop_rice", "betterwithaddons:crop_rice", 7);
        crop("betterwithaddons:crop_rush", "betterwithaddons:crop_rush", 2);
        // Tea only gets its flavour in the step from 7 to 8.
        crop("betterwithaddons:crop_tea", "betterwithaddons:crop_tea", 8);
        crop("silentgems:fluffyplant", "silentgems:fluffypuffseeds", 7);
        crop("millenaire:crop_rice", "millenaire:rice", 7);
        crop("millenaire:crop_turmeric", "millenaire:turmeric", 7);
        crop("millenaire:crop_maize", "millenaire:maize", 7);
        crop("millenaire:crop_cotton", "millenaire:cotton", 7);

        // Rice only stands on a paddy. That block has no item, so the farm lays its paddies out of clay.
        crop("growthcraft_rice:ricecrop", "growthcraft_rice:rice", 7);
        Block paddy = block("growthcraft_rice:ricepaddy");
        if (paddy != null) {
            registry.getProperties(ForestryFarmIdentifier.CROPS).registerSoil(new ItemStack(Blocks.CLAY), paddy.getDefaultState());
        }

        // Tropicraft's bamboo is a reed.
        Block bamboo = block("tropicraft:bamboo_shoot");
        if (bamboo != null) {
            add(ForestryFarmIdentifier.POALES, new FarmableStacked(new ItemStack(bamboo), bamboo, 3));
        }

        tallCrop("millenaire:crop_vine", "millenaire:grapes");
        tallCrop("extratrees:hops", "extratrees:hops");
        Block pineapple = block("tropicraft:pineapple");
        if (pineapple != null) {
            add(ForestryFarmIdentifier.CROPS, new FarmablePineapple(pineapple));
        }
    }

    /** Plants that keep standing and only give up their fruit. They are planted by hand and picked by an orchard farm. */
    private void perennials() {
        perennial("growthcraft_grapes:native_grape_fruit", -1, FarmableFruit.Yield.NATURAL, "minecraft:air", -1,
                "growthcraft_grapes:native_grape_vine1", "growthcraft_grapes:native_grape_vine_leaves");
        perennial("growthcraft_apples:apple_crop", 7, FarmableFruit.Yield.NATURAL, "minecraft:air", -1,
                "growthcraft_apples:apple_leaves");
        perennial("atum:date_block", 7, FarmableFruit.Yield.NATURAL, "atum:date_block", 0);

        fruitLeaves("millenaire:leaves_appletree", "millenaire:ciderapple");
        fruitLeaves("millenaire:leaves_olivetree", "millenaire:olives");
        fruitLeaves("millenaire:leaves_pistachio", "millenaire:pistachios");
        fruitLeaves("millenaire:cherry_leaves", "millenaire:cherries");
        fruitLeaves("millenaire:sakura_leaves", "millenaire:cherry_blossom");

        // Breaking hops also returns their rope, and they keep standing on it: only the hops may be taken.
        Item hops = item("growthcraft_hops:hops");
        if (hops != null) {
            perennial("growthcraft_hops:hops", 3, FarmableFruit.Yield.only(hops), "growthcraft_hops:hops", 2);
        }
        // The bush itself only drops its stem; berries come from the player's harvest, one to three at a time.
        Item berries = item("aether_legacy:blue_berry");
        if (berries != null) {
            perennial("aether_legacy:berry_bush", -1, FarmableFruit.Yield.between(berries, 1, 3), "aether_legacy:berry_bush_stem", -1,
                    "aether_legacy:berry_bush_stem");
        }
    }

    private void saplings() {
        // Several of these refuse Forestry's humus. Coarse dirt suits them and is not used by any other farm.
        Block coarseDirt = Blocks.DIRT;
        soil(COARSE_DIRT_ITEM, COARSE_DIRT);
        for (String name : new String[]{
                "atum:palm_sapling", "theaurorian:silentwoodsapling",
                "betterwithaddons:sapling_sakura", "betterwithaddons:sapling_mulberry",
                "growthcraft_apples:apple_sapling", "growthcraft_cellar:cork_sapling",
                "millenaire:sapling_appletree", "millenaire:sapling_olivetree", "millenaire:sapling_pistachio",
                "millenaire:sapling_cherry", "millenaire:sapling_sakura"}) {
            sapling(name, 0, null);
        }

        Block shoot = block("growthcraft_bamboo:bamboo_shoot");
        Block stalk = block("growthcraft_bamboo:bamboo_stalk");
        if (shoot != null && stalk != null) {
            add(ForestryFarmIdentifier.ARBOREAL, new FarmableTree(new ItemStack(shoot), null, stalk));
        }

        Block aetherDirt = ownSoil("aether_legacy:aether_dirt");
        sapling("aether_legacy:skyroot_sapling", 0, aetherDirt);
        sapling("aether_legacy:golden_oak_sapling", 0, aetherDirt);
        sapling("theaurorian:weepingwillowsapling", 0, ownSoil("theaurorian:auroriangrasslight"));

        // Bloodwood only grows in the Nether; anywhere else its sapling would take up the tile forever.
        Block bloodwood = block("betterwithmods:blood_sapling");
        if (bloodwood != null) {
            add(ForestryFarmIdentifier.ARBOREAL, new FarmableTree(new ItemStack(bloodwood), ownSoil("minecraft:soul_sand"), null) {
                @Override
                public boolean plantSaplingAt(EntityPlayer player, ItemStack sapling, World world, BlockPos pos) {
                    return world.provider.isNether() && super.plantSaplingAt(player, sapling, world, pos);
                }
            });
        }

        // Tropicraft's palm wants sand; its mahogany and four fruit trees want dirt.
        sapling("tropicraft:sapling", 0, ownSoil("minecraft:sand"));
        for (int variant = 1; variant <= 5; variant++) {
            sapling("tropicraft:sapling", variant, coarseDirt);
        }
    }

    private void specialFarms() {
        for (SpecialFarm farm : SpecialFarm.values()) {
            List<IFarmable> trees = farm.isAvailable() ? trees(farm) : Collections.emptyList();
            if (!trees.isEmpty()) {
                specialFarm(farm, trees);
            }
        }
    }

    private static List<IFarmable> trees(SpecialFarm farm) {
        List<IFarmable> trees = new ArrayList<>();
        switch (farm) {
            case ARCANE:
                addTree(trees, "arsmagica2:witchwood_sapling");
                break;
            case ALIEN:
                addTree(trees, "advancedrocketry:aliensapling");
                break;
            case SPIRIT:
                Block ecksie = block("betterwithaddons:ecksie_sapling");
                if (ecksie != null) {
                    NonNullList<ItemStack> kinds = NonNullList.create();
                    ecksie.getSubBlocks(CreativeTabs.SEARCH, kinds);
                    kinds.forEach(kind -> trees.add(new FarmableEcksie(kind, Blocks.DIRT)));
                }
                break;
        }
        return trees;
    }

    private static void addTree(List<IFarmable> trees, String name) {
        Block sapling = block(name);
        if (sapling != null) {
            trees.add(new FarmableTree(new ItemStack(sapling), Blocks.DIRT, null));
        }
    }

    /** The farm itself, the circuits that select it and the recipe of its tube. */
    private void specialFarm(SpecialFarm farm, List<IFarmable> trees) {
        ItemStack food = farm.food == null ? ItemStack.EMPTY : stack(farm.food);
        ItemStack icon = ((FarmableTree) trees.get(0)).getSapling();
        String id = "craftville_" + farm.id;
        IFarmProperties properties = registry.registerLogic(id, (farmProperties, manual) ->
                new FarmLogicTended(farmProperties, manual, farm, icon, food));
        properties.registerSoil(COARSE_DIRT_ITEM, COARSE_DIRT, true);
        trees.forEach(tree -> add(id, tree));

        ItemStack tube = CraftvilleCore.TUBE.get(farm, 1);
        ICircuitRegistry circuits = ChipsetManager.circuitRegistry;
        ChipsetManager.solderManager.addRecipe(circuits.getLayout("forestry.farms.managed"), tube, new CircuitFarmLogic(id + "_managed", properties, false));
        ChipsetManager.solderManager.addRecipe(circuits.getLayout("forestry.farms.manual"), tube, new CircuitFarmLogic(id + "_manual", properties, true));

        FluidStack glass = FluidRegistry.getFluidStack("glass", GLASS_PER_TUBES);
        if (glass != null && RecipeManagers.fabricatorManager != null) {
            Object material = farm.material.contains(":") ? stack(farm.material) : farm.material;
            RecipeManagers.fabricatorManager.addRecipe(ItemStack.EMPTY, glass, CraftvilleCore.TUBE.get(farm, 4),
                    new Object[]{" X ", "#X#", "XXX", '#', "dustRedstone", 'X', material});
        }
    }

    private static ItemStack stack(String name) {
        String[] parts = name.split(":");
        Item item = item(parts[0] + ":" + parts[1]);
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1, parts.length > 2 ? Integer.parseInt(parts[2]) : 0);
    }

    private Block ownSoil(String name) {
        Block soil = block(name);
        if (soil != null) {
            soil(new ItemStack(soil), soil.getDefaultState());
        }
        return soil;
    }

    private void soil(ItemStack resource, IBlockState state) {
        registry.getProperties(ForestryFarmIdentifier.ARBOREAL).registerSoil(resource, state, resource.getHasSubtypes());
    }

    private void sapling(String name, int variant, Block onlySoil) {
        Block sapling = block(name);
        if (sapling != null) {
            add(ForestryFarmIdentifier.ARBOREAL, new FarmableTree(new ItemStack(sapling, 1, variant), onlySoil, null));
        }
    }

    private void crop(String blockName, String seedName, int ripeAge) {
        Block block = block(blockName);
        Item seed = item(seedName);
        if (block != null && seed != null) {
            add(ForestryFarmIdentifier.CROPS, new FarmableCrop(new ItemStack(seed), (BlockBush) block, ripeAge));
        }
    }

    private void tallCrop(String blockName, String seedName) {
        Block block = block(blockName);
        Item seed = item(seedName);
        if (block != null && seed != null) {
            add(ForestryFarmIdentifier.CROPS, new FarmableTallCrop(new ItemStack(seed), (BlockBush) block, 7));
        }
    }

    /** Leaves that bear a fruit each. */
    private void fruitLeaves(String leavesName, String fruitName) {
        Item fruit = item(fruitName);
        if (fruit != null) {
            perennial(leavesName, 3, FarmableFruit.Yield.between(fruit, 1, 1), leavesName, 0);
        }
    }

    private void perennial(String fruitName, int ripeAge, FarmableFruit.Yield yield, String afterName, int afterAge, String... standNames) {
        Block fruit = block(fruitName);
        if (fruit == null) {
            return;
        }
        Block[] stand = new Block[standNames.length];
        for (int i = 0; i < stand.length; i++) {
            stand[i] = block(standNames[i]);
        }
        add(ForestryFarmIdentifier.ORCHARD, new FarmableFruit(fruit, ripeAge, yield, block(afterName), afterAge, stand));
    }

    private void add(String farm, IFarmable farmable) {
        registry.registerFarmables(farm, farmable);
        registered++;
    }

    private static Block block(String name) {
        ResourceLocation id = new ResourceLocation(name);
        if (ForgeRegistries.BLOCKS.containsKey(id)) {
            return ForgeRegistries.BLOCKS.getValue(id);
        }
        reportMissing(id);
        return null;
    }

    private static Item item(String name) {
        ResourceLocation id = new ResourceLocation(name);
        if (ForgeRegistries.ITEMS.containsKey(id)) {
            return ForgeRegistries.ITEMS.getValue(id);
        }
        reportMissing(id);
        return null;
    }

    private static void reportMissing(ResourceLocation id) {
        if (Loader.isModLoaded(id.getNamespace())) {
            CraftvilleCore.LOGGER.warn("{} no longer exists, its plant is left out of the multi-farm", id);
        }
    }
}
