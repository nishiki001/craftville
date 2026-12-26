// Several mods bring their own copper, tin, silver, bronze and steel. The pack keeps Railcraft's, and every
// other mod's machines take it, because they all ask for "any copper ingot". Existing items of the other kinds stay usable.
import crafttweaker.item.IItemStack;
import crafttweaker.oredict.IOreDictEntry;

val copper = <railcraft:ingot:1>;
val tin = <railcraft:ingot:2>;
val silver = <railcraft:ingot:4>;
val bronze = <railcraft:ingot:5>;
val steel = <railcraft:ingot:0>;

// What is no longer made. Railcraft's own recipes already pack and unpack its metals.
val retired = [
    <projectred-core:resource_item:100>, <projectred-core:resource_item:101>, <projectred-core:resource_item:102>,
    <ic2:itemmisc:50>, <ic2:itemmisc:51>, <ic2:itemmisc:52>, <ic2:itemmisc:54>,
    <forestry:ingot_copper>, <forestry:ingot_tin>, <forestry:ingot_bronze>,
    <libvulpes:productingot:4>, <libvulpes:productingot:5>, <libvulpes:productingot:6>,
    <libvulpes:productnugget:4>, <libvulpes:productnugget:5>, <libvulpes:productnugget:6>,
    <projectred-exploration:stone:8>, <projectred-exploration:stone:9>, <projectred-exploration:stone:10>,
    <ic2:blockmetal:7>, <ic2:blockmetal:8>, <ic2:blockmetal:9>, <ic2:blockmetal:11>,
    <forestry:resource_storage:1>, <forestry:resource_storage:2>, <forestry:resource_storage:3>,
    <libvulpes:metal0:4>, <libvulpes:metal0:5>, <libvulpes:metal0:6>,
    <forestry:gear_bronze>, <railcraft:gear:1>, <libvulpes:productgear:6>, <buildcraftcore:gear_wood>,
    <ic2:blockmetal:0>, <ic2:blockmetal:1>, <ic2:blockmetal:3>
] as IItemStack[];

for item in retired {
    recipes.remove(item);
    mods.jei.JEI.hide(item);
}

// Ore blocks that no longer generate, but may lie in older worlds.
val unusedOres = [
    <projectred-exploration:ore:3>, <projectred-exploration:ore:4>, <projectred-exploration:ore:5>,
    <forestry:resources:1>, <forestry:resources:2>, <libvulpes:ore0:4>, <libvulpes:ore0:5>
] as IItemStack[];

for item in unusedOres {
    mods.jei.JEI.hide(item);
}

// Everything that smelts to one of these metals gives Railcraft's.
val smelted = {
    <projectred-exploration:ore:3>: copper, <projectred-exploration:ore:4>: tin, <projectred-exploration:ore:5>: silver,
    <forestry:resources:1>: copper, <forestry:resources:2>: tin,
    <libvulpes:ore0:4>: copper, <libvulpes:ore0:5>: tin,
    <ic2:blockmetal:0>: copper, <ic2:blockmetal:1>: tin, <ic2:blockmetal:3>: silver,
    <ic2:itemmisc:2>: copper, <ic2:itemmisc:3>: tin, <ic2:itemmisc:4>: bronze, <ic2:itemmisc:5>: silver,
    <libvulpes:productdust:4>: copper, <libvulpes:productdust:5>: tin, <libvulpes:productdust:6>: steel
} as IItemStack[IItemStack];

for input, output in smelted {
    furnace.remove(<*>, input);
    furnace.addRecipe(output, input, 0.7);
}

// Recipes that went with the retired items and have no other source.
val uu = <ic2:itemmisc:202>;
recipes.addShapeless("bronze_ingot", bronze * 4, [<ore:ingotTin>, <ore:ingotCopper>, <ore:ingotCopper>, <ore:ingotCopper>]);
recipes.addShaped("uu_copper_ore", <railcraft:ore_metal:0> * 5, [[null, null, uu], [uu, null, uu], [null, null, null]]);
recipes.addShaped("uu_tin_ore", <railcraft:ore_metal:1> * 5, [[null, null, null], [uu, null, uu], [null, null, uu]]);
recipes.addShaped("uu_silver_ore", <railcraft:ore_metal:3> * 2, [[null, uu, null], [uu, null, uu], [uu, uu, null]]);
recipes.addShapeless("greenhouse_gearbox_to_tin", tin * 12, [<forestry:greenhouse:3>]);

// Ars Magica and the Aurorian each have a moonstone, and they are not the same thing.
<ore:oreMoonstone>.remove(<arsmagica2:moonstone_ore>);
<ore:blockMoonstone>.remove(<arsmagica2:moonstone_block>);
