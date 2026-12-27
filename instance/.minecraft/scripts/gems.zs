// Silent's Gems makes the tools of this pack: flint, then flint with an iron tip, gems, a diamond tip, and at last supercharged
// gems. Each step digs what the next one is made of.
import crafttweaker.item.IItemStack;

val pickaxe = <silentgems:pickaxe:*>;
val anyGem = <silentgems:gem:*>;
val stick = <ore:stickWood>;

// They can still be made, because other mods' recipes ask for them, but they are good for nothing else.
val vanillaTools = [
    <minecraft:stone_pickaxe>, <minecraft:stone_shovel>, <minecraft:stone_axe>, <minecraft:stone_sword>, <minecraft:stone_hoe>,
    <minecraft:iron_pickaxe>, <minecraft:iron_shovel>, <minecraft:iron_axe>, <minecraft:iron_sword>, <minecraft:iron_hoe>,
    <minecraft:golden_pickaxe>, <minecraft:golden_shovel>, <minecraft:golden_axe>, <minecraft:golden_sword>, <minecraft:golden_hoe>,
    <minecraft:diamond_pickaxe>, <minecraft:diamond_shovel>, <minecraft:diamond_axe>, <minecraft:diamond_sword>, <minecraft:diamond_hoe>
] as IItemStack[];
for tool in vanillaTools {
    tool.maxDamage = 1;
    tool.anyDamage().addTooltip(format.red("Useless as a tool: it breaks right away."));
    tool.anyDamage().addTooltip(format.gray("Make one of flint or gems (Silent's Gems), or use another mod's."));
}
for pick in [<minecraft:stone_pickaxe>, <minecraft:iron_pickaxe>, <minecraft:golden_pickaxe>, <minecraft:diamond_pickaxe>] as IItemStack[] {
    pick.definition.setHarvestLevel("pickaxe", 0);
}

// GATE: only a diamond tip digs obsidian, and without obsidian nobody gets to the Nether. It takes a diamond ingot, and gems.
val diamondTip = <silentgems:tipupgrade:2>;
recipes.remove(diamondTip);
recipes.addShaped("diamond_tip", diamondTip,
    [[null, <ore:ingotDiamond>, null],
     [anyGem, <silentgems:craftingmaterial:12>, anyGem]]);
// GATE: no other pickaxe gets to obsidian any earlier. The diamond mason pick and the neptunium one take a diamond tip, and what
// is made of bronze or bought in a village digs like iron.
recipes.remove(<betterwithaddons:diamond_masonpick>);
recipes.addShaped("diamond_masonpick", <betterwithaddons:diamond_masonpick>, [[null, diamondTip, null], [null, pickaxe, null], [null, stick, null]]);
val neptunium = <aquaculture:loot:1>;
recipes.remove(<aquaculture:neptunium_pickaxe>);
recipes.addShaped("neptunium_pickaxe", <aquaculture:neptunium_pickaxe>, [[neptunium, neptunium, neptunium], [null, diamondTip, null], [null, stick, null]]);
for pick in [<forestry:bronze_pickaxe>, <millenaire:normanpickaxe>, <millenaire:byzantinepickaxe>, <millenaire:mayanpickaxe>] as IItemStack[] {
    pick.definition.setHarvestLevel("pickaxe", 2);
}

// IC2 pours obsidian out of cells, which needs no pickaxe at all.
recipes.remove(<minecraft:obsidian>);
// Supercharged gems are full of glowstone. IC2 mixes some out of gold dust, but it belongs to the Nether.
recipes.remove(<minecraft:glowstone_dust>);

// ProjectRed has a ruby, a sapphire and a peridot of its own. The gems of the same name do for its tools and armor as well.
for twin in [<projectred-core:resource_item:200>, <projectred-core:resource_item:201>, <projectred-core:resource_item:202>] as IItemStack[] {
    recipes.remove(twin);
    mods.jei.JEI.hide(twin);
}
recipes.replaceAllOccurences(<projectred-core:resource_item:200>, <ore:gemRuby>);
recipes.replaceAllOccurences(<projectred-core:resource_item:201>, <ore:gemSapphire>);
recipes.replaceAllOccurences(<projectred-core:resource_item:202>, <ore:gemPeridot>);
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
