// Silent's Gems makes the tools of this pack: flint, then flint with an iron tip, gems, a diamond tip, and at last supercharged
// gems. Each step digs what the next one is made of. Vanilla's stone, iron, gold and diamond tools are not made any more.
import crafttweaker.item.IItemStack;

val pickaxe = <silentgems:pickaxe:*>;
val shovel = <silentgems:shovel:*>;
val axe = <silentgems:axe:*>;
val sword = <silentgems:sword:*>;
val hoe = <silentgems:hoe:*>;
val steelPickaxe = <betterwithmods:steel_pickaxe:*>;
val steelShovel = <betterwithmods:steel_shovel:*>;
val anyGem = <silentgems:gem:*>;
val stick = <ore:stickWood>;

val vanillaTools = [
    <minecraft:stone_pickaxe>, <minecraft:stone_shovel>, <minecraft:stone_axe>, <minecraft:stone_sword>, <minecraft:stone_hoe>,
    <minecraft:iron_pickaxe>, <minecraft:iron_shovel>, <minecraft:iron_axe>, <minecraft:iron_sword>, <minecraft:iron_hoe>,
    <minecraft:golden_pickaxe>, <minecraft:golden_shovel>, <minecraft:golden_axe>, <minecraft:golden_sword>, <minecraft:golden_hoe>,
    <minecraft:diamond_pickaxe>, <minecraft:diamond_shovel>, <minecraft:diamond_axe>, <minecraft:diamond_sword>, <minecraft:diamond_hoe>
] as IItemStack[];

// Whatever was built with a vanilla tool takes one of ours. Machines that wanted diamond get soulforged steel.
recipes.replaceAllOccurences(<minecraft:diamond_pickaxe:*>, steelPickaxe, <openblocks:block_breaker>);
for part in [<railcraft:mow_track_relayer>, <railcraft:firestone_cut>] as IItemStack[] {
    recipes.replaceAllOccurences(<minecraft:diamond_pickaxe:*>, steelPickaxe, part);
}
recipes.replaceAllOccurences(<minecraft:diamond_shovel:*>, steelShovel, <railcraft:mow_undercutter>);
for tool in [<minecraft:iron_pickaxe:*>, <minecraft:golden_pickaxe:*>, <minecraft:diamond_pickaxe:*>] as IItemStack[] {
    recipes.replaceAllOccurences(tool, pickaxe);
}
for tool in [<minecraft:iron_shovel:*>, <minecraft:golden_shovel:*>, <minecraft:diamond_shovel:*>] as IItemStack[] {
    recipes.replaceAllOccurences(tool, shovel);
}
for tool in [<minecraft:stone_axe:*>, <minecraft:iron_axe:*>, <minecraft:golden_axe:*>, <minecraft:diamond_axe:*>] as IItemStack[] {
    recipes.replaceAllOccurences(tool, axe);
}
for tool in [<minecraft:iron_sword:*>, <minecraft:golden_sword:*>, <minecraft:diamond_sword:*>] as IItemStack[] {
    recipes.replaceAllOccurences(tool, sword);
}
recipes.replaceAllOccurences(<minecraft:golden_hoe:*>, hoe);

// Ars Magica adds these two after the scripts have run, and they want vanilla tools. The same again with ours.
recipes.addShaped("flicker_focus_butchery_modified", <arsmagica2:flicker_focus:0>,
    [[<minecraft:porkchop>, <minecraft:beef>, <minecraft:chicken>],
     [<arsmagica2:flicker_jar:3>, sword, <arsmagica2:flicker_jar:4>],
     [<arsmagica2:rune:1>, <arsmagica2:evil_book>, <arsmagica2:rune:1>]]);
recipes.addShaped("flicker_focus_groundskeeper_modified", <arsmagica2:flicker_focus:4>,
    [[shovel, null, pickaxe],
     [<arsmagica2:flicker_jar:2>, <arsmagica2:essence_earth>, <arsmagica2:flicker_jar:6>],
     [null, <arsmagica2:rune:0>, null]]);

for tool in vanillaTools {
    recipes.remove(tool);
    mods.jei.JEI.hide(tool);
}

// The match picks differed only by the tool inside, so now they show their metal.
val hellfire = <betterwithmods:material:17>;
val matchPicks = {
    <betterwithaddons:iron_matchpick>: <ore:ingotIron>, <betterwithaddons:gold_matchpick>: <ore:ingotGold>, <betterwithaddons:diamond_matchpick>: <ore:ingotDiamond>
} as crafttweaker.oredict.IOreDictEntry[IItemStack];
for pick, metal in matchPicks {
    recipes.remove(pick);
    recipes.addShaped(pick, [[hellfire, pickaxe, hellfire], [null, metal, null], [null, stick, null]]);
}

// GATE: only a diamond tip digs obsidian, and without obsidian nobody gets to the Nether. It takes a diamond ingot, and gems.
val diamondTip = <silentgems:tipupgrade:2>;
recipes.remove(diamondTip);
recipes.addShaped("diamond_tip", diamondTip,
    [[null, <ore:ingotDiamond>, null],
     [anyGem, <silentgems:craftingmaterial:12>, anyGem]]);
// GATE: other mods' pickaxes do not get to gems or obsidian any earlier. A mason pick needs the tip of its metal, neptunium a
// diamond tip, and the bronze ones are not made. Forestry's digs obsidian, so its kit goes as well.
val masonPicks = {
    <betterwithaddons:iron_masonpick>: <silentgems:tipupgrade:0>, <betterwithaddons:gold_masonpick>: <silentgems:tipupgrade:1>, <betterwithaddons:diamond_masonpick>: diamondTip
} as IItemStack[IItemStack];
for pick, tip in masonPicks {
    recipes.remove(pick);
    recipes.addShaped(pick, [[null, tip, null], [null, pickaxe, null], [null, stick, null]]);
}
val neptunium = <aquaculture:loot:1>;
recipes.remove(<aquaculture:neptunium_pickaxe>);
recipes.addShaped("neptunium_pickaxe", <aquaculture:neptunium_pickaxe>, [[neptunium, neptunium, neptunium], [null, diamondTip, null], [null, stick, null]]);
mods.forestry.Carpenter.removeRecipe(<forestry:kit_pickaxe>);
for bronze in [<forestry:bronze_pickaxe>, <forestry:kit_pickaxe>, <ic2:itemtoolbronzepickaxe>] as IItemStack[] {
    recipes.remove(bronze);
    mods.jei.JEI.hide(bronze);
}
// IC2 pours obsidian out of cells, which needs no pickaxe at all.
recipes.remove(<minecraft:obsidian>);
// Supercharged gems are full of glowstone. IC2 mixes some out of gold dust, but it belongs to the Nether.
recipes.remove(<minecraft:glowstone_dust>);

// ProjectRed has a ruby, a sapphire and a peridot of its own. The gems of the same name take their place.
val twins = [
    <projectred-core:resource_item:200>, <projectred-core:resource_item:201>, <projectred-core:resource_item:202>,
    <projectred-exploration:stone:5>, <projectred-exploration:stone:6>, <projectred-exploration:stone:7>,
    <projectred-exploration:stone_wall:5>, <projectred-exploration:stone_wall:6>, <projectred-exploration:stone_wall:7>,
    <projectred-exploration:ruby_pickaxe>, <projectred-exploration:ruby_shovel>, <projectred-exploration:ruby_axe>,
    <projectred-exploration:ruby_sword>, <projectred-exploration:ruby_hoe>, <projectred-exploration:ruby_sickle>, <projectred-exploration:ruby_saw>,
    <projectred-exploration:sapphire_pickaxe>, <projectred-exploration:sapphire_shovel>, <projectred-exploration:sapphire_axe>,
    <projectred-exploration:sapphire_sword>, <projectred-exploration:sapphire_hoe>, <projectred-exploration:sapphire_sickle>, <projectred-exploration:sapphire_saw>,
    <projectred-exploration:peridot_pickaxe>, <projectred-exploration:peridot_shovel>, <projectred-exploration:peridot_axe>,
    <projectred-exploration:peridot_sword>, <projectred-exploration:peridot_hoe>, <projectred-exploration:peridot_sickle>, <projectred-exploration:peridot_saw>,
    <projectred-exploration:ruby_helmet>, <projectred-exploration:ruby_chestplate>, <projectred-exploration:ruby_leggings>, <projectred-exploration:ruby_boots>,
    <projectred-exploration:sapphire_helmet>, <projectred-exploration:sapphire_chestplate>, <projectred-exploration:sapphire_leggings>, <projectred-exploration:sapphire_boots>,
    <projectred-exploration:peridot_helmet>, <projectred-exploration:peridot_chestplate>, <projectred-exploration:peridot_leggings>, <projectred-exploration:peridot_boots>
] as IItemStack[];
for twin in twins {
    recipes.remove(twin);
    mods.jei.JEI.hide(twin);
}
for ore in [<projectred-exploration:ore:0>, <projectred-exploration:ore:1>, <projectred-exploration:ore:2>] as IItemStack[] {
    mods.jei.JEI.hide(ore);
}
val fromOldOre = {
    <projectred-exploration:ore:0>: <silentgems:gem:0>, <projectred-exploration:ore:1>: <silentgems:gem:9>, <projectred-exploration:ore:2>: <silentgems:gem:5>
} as IItemStack[IItemStack];
for ore, gem in fromOldOre {
    furnace.remove(<*>, ore);
    furnace.addRecipe(gem, ore, 1.0);
}
