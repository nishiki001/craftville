// The way through the pack. Each stage has one hard gate; the other parts here give the lesser-known corners of a mod
// one job on the way. When a gate changes, change ProgressionTests in Craftville Core with it.
// Every shaped recipe here is a mirror image, either left to right or top to bottom. The tests check that too.
import crafttweaker.item.IIngredient;
import crafttweaker.item.IItemStack;

val plank = <ore:plankWood>;
val cobble = <ore:cobblestone>;
val obsidian = <ore:obsidian>;
val redstone = <ore:dustRedstone>;
val diamondIngot = <ore:ingotDiamond>;
val hempBolt = <betterwithaddons:bolt:0>;
val washi = <betterwithaddons:japanmat:11>;
val machineBlock = <ic2:blockmachinelv:0>;
val advancedMachineBlock = <ic2:blockmachinemv:0>;
val plateIron = <ore:plateIron>;
val plateSteel = <ore:plateSteel>;
val glassPane = <ore:blockGlass>;
val goldChipset = <buildcraftsilicon:redstone_chipset:2>;
val diamondChipset = <buildcraftsilicon:redstone_chipset:4>;

// ---------------------------------------------------------------- Stage 1: Better With Mods

// White brick comes from End stone, which would put the aqueduct at the very end. Stone brick does the job.
recipes.addShaped("aqueduct_from_stone_brick", <betterwithaddons:aqueduct:0> * 6,
    [[<minecraft:clay>, <minecraft:clay>, <minecraft:clay>],
     [<minecraft:stonebrick>, <minecraft:stonebrick>, <minecraft:stonebrick>]]);

// A bed that needs no place of its own takes the cloth of Atum and tanned leather.
recipes.remove(<openblocks:sleeping_bag>);
recipes.addShaped("sleeping_bag", <openblocks:sleeping_bag>,
    [[<atum:linen_cloth>, <atum:linen_cloth>, <atum:linen_cloth>],
     [<betterwithmods:material:6>, <ore:wool>, <betterwithmods:material:6>],
     [<atum:linen_cloth>, <atum:linen_cloth>, <atum:linen_cloth>]]);

// The press strains through woven cloth: a bolt from the spinning wheel.
recipes.remove(<growthcraft_cellar:fruit_press>);
recipes.addShaped("fruit_press", <growthcraft_cellar:fruit_press>,
    [[plank, <minecraft:piston>, plank],
     [<ore:ingotIron>, <ore:ingotIron>, <ore:ingotIron>],
     [plank, hempBolt, plank]]);

// ---------------------------------------------------------------- Stage 2: Railcraft

// GATE: the rolling machine runs on leather belts, and every plate comes out of it.
recipes.remove(<railcraft:equipment:0>);
recipes.addShaped("rolling_machine", <railcraft:equipment:0>,
    [[<ore:gearBronze>, <minecraft:piston>, <ore:gearBronze>],
     [<betterwithmods:material:9>, <minecraft:crafting_table>, <betterwithmods:material:9>],
     [<ore:gearBronze>, <minecraft:piston>, <ore:gearBronze>]]);

// Steel needs hellfire, and fireclay that only the stone macerator grinds. A batch makes twice as many bricks as before.
val fireclay = <ore:dustClay>;
recipes.remove(<railcraft:blast_furnace>);
recipes.addShaped("blast_furnace_brick", <railcraft:blast_furnace> * 8,
    [[fireclay, <minecraft:nether_brick>, fireclay],
     [<minecraft:soul_sand>, <betterwithmods:material:17>, <minecraft:soul_sand>],
     [fireclay, <minecraft:nether_brick>, fireclay]]);

// The bricks of the coke oven are bound with potash from a stoked cauldron. The other ways to make them are gone.
for oven in [<railcraft:coke_oven>, <railcraft:coke_oven_red>] as crafttweaker.item.IItemStack[] {
    recipes.remove(oven);
}
recipes.addShaped("coke_oven_brick", <railcraft:coke_oven> * 4,
    [[<minecraft:sand:0>, <minecraft:brick>, <minecraft:sand:0>],
     [<minecraft:brick>, <betterwithmods:material:21>, <minecraft:brick>],
     [<minecraft:sand:0>, <minecraft:brick>, <minecraft:sand:0>]]);
recipes.addShaped("coke_oven_brick_red", <railcraft:coke_oven_red> * 4,
    [[<minecraft:sand:1>, <minecraft:brick>, <minecraft:sand:1>],
     [<minecraft:brick>, <betterwithmods:material:21>, <minecraft:brick>],
     [<minecraft:sand:1>, <minecraft:brick>, <minecraft:sand:1>]]);

// Railcraft's steam engines work, but this version comes without their recipes. Same shape as BuildCraft's engines.
// The hobbyist's engine makes its own steam, so it is the first engine of all. The other two need a boiler, and each is
// built out of the one before it.
recipes.addShaped("steam_engine_hobby", <railcraft:engine_steam_hobby>,
    [[<ore:nuggetGold>, <ore:nuggetGold>, <ore:nuggetGold>], [null, glassPane, null], [<ore:gearBronze>, <minecraft:piston>, <ore:gearBronze>]]);
recipes.addShaped("steam_engine_low", <railcraft:engine_steam_low>,
    [[plateIron, plateIron, plateIron], [null, <railcraft:engine_steam_hobby>, null], [<ore:gearIron>, <minecraft:piston>, <ore:gearIron>]]);
recipes.addShaped("steam_engine_high", <railcraft:engine_steam_high>,
    [[plateSteel, plateSteel, plateSteel], [null, <railcraft:engine_steam_low>, null], [<ore:gearSteel>, <minecraft:piston>, <ore:gearSteel>]]);
// GATE: the jaws of the rock crusher are of jaded stone, which stands on the plains in monoliths and is nowhere else.
val jadedStone = <railcraft:jaded_stone> | <railcraft:jaded:*>;
recipes.remove(<railcraft:rock_crusher>);
recipes.addShaped("rock_crusher", <railcraft:rock_crusher> * 4,
    [[<ore:gemDiamond>, <minecraft:piston>, <ore:gemDiamond>],
     [jadedStone, <ore:blockSteel>, jadedStone],
     [<ore:gemDiamond>, <minecraft:piston>, <ore:gemDiamond>]]);
// The turbine is the last of the steam engines, and the best of the others is what turns it.
recipes.remove(<railcraft:steam_turbine>);
recipes.addShaped("steam_turbine", <railcraft:steam_turbine> * 4,
    [[<ore:blockSteel>, plateSteel, <ore:blockSteel>],
     [plateSteel, <railcraft:engine_steam_high>, plateSteel],
     [<ore:blockSteel>, <railcraft:charge:5>, <ore:blockSteel>]]);

// A firebox is lined with plates.
recipes.remove(<railcraft:boiler_firebox_solid>);
recipes.addShaped("solid_firebox", <railcraft:boiler_firebox_solid>,
    [[<minecraft:netherbrick>, <minecraft:netherbrick>, <minecraft:netherbrick>],
     [plateIron, <minecraft:fire_charge>, plateIron],
     [<minecraft:netherbrick>, <minecraft:furnace>, <minecraft:netherbrick>]]);

// A mill stone with teeth of diamond and a fire under it. It has recipes of its own, see StoneMacerator in Craftville Core.
recipes.remove(<ic2:blockmachinelv:15>);
recipes.addShaped("stone_macerator", <ic2:blockmachinelv:15>,
    [[diamondIngot, <minecraft:piston>, diamondIngot],
     [plateIron, <betterwithmods:single_machine:0>, plateIron],
     [<minecraft:stonebrick>, <minecraft:furnace>, <minecraft:stonebrick>]]);

// The tank only collects rain now. An aqueduct that ends at its wall fills it, see WaterTankMixin in Craftville Core.
recipes.remove(<railcraft:tank_water>);
recipes.addShaped("water_tank_siding", <railcraft:tank_water> * 6,
    [[plank, plank, plank],
     [<ore:plateBronze>, <ore:slimeball>, <ore:plateBronze>],
     [plank, plank, plank]]);

// Cart loaders weigh what they move.
val weightSensor = <betterwithaddons:weight_wood> | <betterwithaddons:weight_stone>;
recipes.remove(<railcraft:manipulator:0>);
recipes.addShaped("item_loader", <railcraft:manipulator:0>,
    [[cobble, weightSensor, cobble],
     [cobble, <minecraft:hopper>, cobble],
     [cobble, <railcraft:detector:0>, cobble]]);
recipes.remove(<railcraft:manipulator:1>);
recipes.addShaped("item_unloader", <railcraft:manipulator:1>,
    [[cobble, weightSensor, cobble],
     [cobble, <railcraft:detector:0>, cobble],
     [cobble, <minecraft:hopper>, cobble]]);

// ---------------------------------------------------------------- Stage 3: BuildCraft and Forestry

// GATE: iron gears and sturdy casings are made of plates, so BuildCraft and Forestry follow Railcraft.
recipes.remove(<buildcraftcore:gear_iron>);
recipes.addShaped("iron_gear", <buildcraftcore:gear_iron>,
    [[null, <ore:plateIron>, null],
     [<ore:plateIron>, <ore:gearStone>, <ore:plateIron>],
     [null, <ore:plateIron>, null]]);

recipes.remove(<forestry:sturdy_machine>);
recipes.addShaped("sturdy_casing", <forestry:sturdy_machine>,
    [[<ore:plateBronze>, <ore:plateBronze>, <ore:plateBronze>],
     [<ore:plateBronze>, null, <ore:plateBronze>],
     [<ore:plateBronze>, <ore:plateBronze>, <ore:plateBronze>]]);

// The scarab that opens the way to Atum has a golden shell.
recipes.removeByRecipeName("atum:scarab");
recipes.addShaped("scarab", <atum:scarab>, [[<ore:plateGold>, <ore:gemDiamond>, <ore:plateGold>], [null, <ore:plateGold>, null]]);

// The Stirling engine gives half the power of the hobbyist's engine, but it needs no water. It comes just after it.
recipes.remove(<buildcraftcore:engine:1>);
recipes.addShaped("stirling_engine", <buildcraftcore:engine:1>,
    [[cobble, cobble, cobble], [null, glassPane, null], [<ore:gearIron>, <minecraft:piston>, <ore:gearIron>]]);

// Digging and burning oil are work for steel.
recipes.remove(<buildcraftcore:engine:2>);
recipes.addShaped("combustion_engine", <buildcraftcore:engine:2>,
    [[plateSteel, plateSteel, plateSteel], [null, glassPane, null], [<ore:gearIron>, <minecraft:piston>, <ore:gearIron>]]);
recipes.remove(<buildcraftfactory:mining_well>);
recipes.addShaped("mining_well", <buildcraftfactory:mining_well>,
    [[plateSteel, redstone, plateSteel],
     [plateSteel, <ore:gearIron>, plateSteel],
     [plateSteel, <silentgems:pickaxe:*>, plateSteel]]);

// Oil is work of its own: a pump of steel that a chipset watches over, and a distiller that a better one does.
val oilTank = <buildcraftfactory:tank>;
recipes.remove(<buildcraftfactory:pump>);
recipes.addShaped("pump", <buildcraftfactory:pump>,
    [[plateSteel, <buildcraftsilicon:redstone_chipset:1>, plateSteel],
     [plateSteel, <ore:gearIron>, plateSteel],
     [oilTank, <minecraft:bucket>, oilTank]]);
recipes.remove(<buildcraftfactory:distiller>);
recipes.addShaped("distiller", <buildcraftfactory:distiller>,
    [[plateSteel, goldChipset, plateSteel],
     [oilTank, <ore:gearDiamond>, oilTank],
     [plateSteel, <minecraft:redstone_torch>, plateSteel]]);

// The Aether opens only to water in a skyroot bucket (see aether_legacy.cfg), and skyroot grows up there. Wood that Forestry's
// carpenter has soaked in seed oil will do for the first one.
val oiledStick = <forestry:oak_stick>;
recipes.addShaped("first_skyroot_bucket", <aether_legacy:skyroot_bucket:0>,
    [[oiledStick, null, oiledStick], [null, oiledStick, null]]);

// Every other world has a treasure, made with the machines of that world and what its bosses leave behind. It is a tool: the
// next tier's machines are built with it, and it stays. Atum has the Eye of Ra. Ceramic comes out of its kiln, linen off its
// spinning wheel, and the sun disc belongs to the pharaoh.
val eyeOfRa = <craftvillecore:eye_of_ra>;
val ceramic = <atum:ceramic_white>;
val linen = <atum:linen_cloth>;
recipes.addShaped("eye_of_ra", eyeOfRa,
    [[ceramic, linen, ceramic],
     [<ore:ingotKhnumite>, <craftvillecore:sun_disc>, <ore:ingotKhnumite>],
     [ceramic, linen, ceramic]]);

// GATE: a laser stands in crushed obsidian, so the rock crusher and its turbine come before IndustrialCraft's macerator.
// A laser is a lens and a ruby full of energy, like the very first one; the table it shines on is set with khnumite, and the Eye of Ra lines the beam up.
val crushedObsidian = <railcraft:generic:7>;
recipes.remove(<buildcraftsilicon:laser>);
recipes.addShaped("laser", <buildcraftsilicon:laser>,
    [[redstone, redstone, crushedObsidian],
     [redstone, <silentgems:gemsuper:0>, <betterwithmods:lens>],
     [redstone, redstone, crushedObsidian]]);

recipes.remove(<buildcraftsilicon:assembly_table>);
recipes.addShaped("assembly_table", <buildcraftsilicon:assembly_table>,
    [[obsidian, <ore:ingotKhnumite>, obsidian],
     [obsidian, eyeOfRa.reuse(), obsidian],
     [obsidian, <ore:gearDiamond>, obsidian]]);

// The quarry digs with a pickaxe from the soulforged steel anvil, and a chipset tells it where.
recipes.remove(<buildcraftbuilders:quarry>);
recipes.addShaped("quarry", <buildcraftbuilders:quarry>,
    [[<ore:gearIron>, <buildcraftsilicon:redstone_chipset:1>, <ore:gearIron>],
     [<ore:gearGold>, <forestry:sturdy_machine>, <ore:gearGold>],
     [<ore:gearDiamond>, <betterwithmods:steel_pickaxe>, <ore:gearDiamond>]]);

// Every logistics pipe has this chip in it.
recipes.remove(<logisticspipes:chip_fpga_raw>);
recipes.addShaped("raw_fpga", <logisticspipes:chip_fpga_raw> * 16,
    [[<ore:sand>, goldChipset, <ore:sand>],
     [<ore:ingotGold>, redstone, <ore:ingotGold>],
     [<ore:sand>, <minecraft:dye:4>, <ore:sand>]]);

// Barrels grow with the pack. Iron plates come from the rolling machine, chipsets from the laser, and a barrel without a bottom
// takes gems from space.
val barrelUpgrade = <yabba:upgrade_blank>;
val barrelTiers = {
    <yabba:upgrade_iron_tier> : <ore:plateIron>,
    <yabba:upgrade_gold_tier> : goldChipset,
    <yabba:upgrade_diamond_tier> : <ic2:itemmisc:452>
} as IIngredient[IItemStack];
for tier, part in barrelTiers {
    recipes.remove(tier);
    recipes.addShaped(tier.definition.id.split(":")[1], tier, [[null, part, null], [part, barrelUpgrade, part], [null, part, null]]);
}
val spaceGem = <craftvillecore:gem_super:24> | <craftvillecore:gem_super:25> | <craftvillecore:gem_super:26> | <craftvillecore:gem_super:27> | <craftvillecore:gem_super:28> | <craftvillecore:gem_super:29>;
recipes.remove(<yabba:upgrade_star_tier>);
recipes.addShaped("upgrade_star_tier", <yabba:upgrade_star_tier> * 4,
    [[barrelUpgrade, spaceGem, barrelUpgrade],
     [spaceGem, <minecraft:nether_star>, spaceGem],
     [barrelUpgrade, spaceGem, barrelUpgrade]]);

// The architect table compares blocks with its blueprint, which is what a block matcher does.
recipes.remove(<buildcraftbuilders:architect>);
recipes.addShaped("architect_table", <buildcraftbuilders:architect>,
    [[<ore:dyeBlack>, <buildcraftcore:marker_volume>, <ore:dyeBlack>],
     [<ore:dyeYellow>, <betterwithaddons:block_matcher>, <ore:dyeYellow>],
     [<ore:gearDiamond>, <buildcraftbuilders:snapshot:2>, <ore:gearDiamond>]]);

// The villages of Millenaire build whole towns from plans. BuildCraft's builder learns it from a tool of theirs, whatever the people.
// BuildCraft 8 has no recipe for it at all.
val villageTool = <ore:toolVillage>;
for tool in [
    <millenaire:normanpickaxe>, <millenaire:normanaxe>, <millenaire:normanshovel>, <millenaire:normanhoe>,
    <millenaire:byzantinepickaxe>, <millenaire:byzantineaxe>, <millenaire:byzantineshovel>, <millenaire:byzantinehoe>,
    <millenaire:mayanpickaxe>, <millenaire:mayanaxe>, <millenaire:mayanshovel>, <millenaire:mayanhoe>,
    <millenaire:brickmould>, <millenaire:ulu>, <millenaire:yumibow>
] as IItemStack[] {
    villageTool.add(tool);
}
recipes.addShaped("builder", <buildcraftbuilders:builder>,
    [[<ore:dyeBlack>, <buildcraftcore:marker_volume>, <ore:dyeBlack>],
     [<ore:dyeYellow>, villageTool, <ore:dyeYellow>],
     [<ore:gearDiamond>, <ore:chestWood>, <ore:gearDiamond>]]);
// BuildCraft 8 also forgot the recipe of its filler. This is the one it had before.
recipes.addShaped("filler", <buildcraftbuilders:filler>,
    [[<ore:dyeBlack>, <buildcraftcore:marker_volume>, <ore:dyeBlack>],
     [<ore:dyeYellow>, <ore:workbench>, <ore:dyeYellow>],
     [<ore:gearGold>, <ore:chestWood>, <ore:gearGold>]]);

// The lumbermill of Extra Trees leaves bark that nothing asked for. It tans leather as other bark does.
val bark = <extratrees:misc:1> * 4;
mods.betterwithmods.Cauldron.addUnstoked([<betterwithmods:material:7>, bark], [<betterwithmods:material:6>]);
mods.betterwithmods.Cauldron.addUnstoked([<betterwithmods:material:33> * 2, bark], [<betterwithmods:material:32> * 2]);

// ---------------------------------------------------------------- Stage 4: IndustrialCraft

// GATE: machine blocks need steel plates and circuits need a laser-made chipset.
recipes.remove(machineBlock);
recipes.addShaped("machine_block", machineBlock,
    [[<ore:plateSteel>, <ore:ingotRefinedIron>, <ore:plateSteel>],
     [<ore:ingotRefinedIron>, null, <ore:ingotRefinedIron>],
     [<ore:plateSteel>, <ore:ingotRefinedIron>, <ore:plateSteel>]]);
// Taking one apart must not turn steel back into more refined iron than went in.
recipes.removeByRecipeName("ic2:shaped_item.itemingotadviron_845672146");

// The first machines are built around the ones they replace: the boiler's firebox and the iron furnace. The macerator is
// not, as the stone one keeps its job. All of them have a machine block in the middle.
recipes.remove(<ic2:blockgenerator:0>);
recipes.addShaped("generator", <ic2:blockgenerator:0>,
    [[null, <ic2:itembatre>, null], [plateIron, machineBlock, plateIron], [null, <railcraft:boiler_firebox_solid>, null]]);
recipes.remove(<ic2:blockmachinelv:2>);
recipes.addShaped("electric_furnace", <ic2:blockmachinelv:2>,
    [[null, <ic2:itemmisc:451>, null], [redstone, machineBlock, redstone], [null, <ic2:blockmachinelv:1>, null]]);
recipes.remove(<ic2:blockmachinelv:3>);
recipes.addShaped("macerator", <ic2:blockmachinelv:3>,
    [[<minecraft:flint>, <minecraft:flint>, <minecraft:flint>],
     [<ic2:itemmisc:451>, machineBlock, <ic2:itemmisc:451>],
     [cobble, diamondIngot, cobble]]);

// The Aether has a gyroscope: the altar makes the gravitite float, the freezer makes rings that turn without rubbing, the
// incubator hatches a moa for its down, and the three bosses each have a part. A compressor has to press dead straight.
val gyroscope = <craftvillecore:gyroscope>;
val floating = <aether_legacy:enchanted_gravitite>;
val coldRing = <aether_legacy:ice_ring>;
val down = <craftvillecore:moa_down>;
recipes.addShaped("gyroscope", gyroscope,
    [[floating, <craftvillecore:queen_feather>, floating],
     [coldRing, <craftvillecore:sun_ember>, coldRing],
     [down, <craftvillecore:slider_heart>, down]]);
recipes.remove(<ic2:blockmachinelv:5>);
recipes.addShaped("compressor", <ic2:blockmachinelv:5>,
    [[<ore:stone>, gyroscope.reuse(), <ore:stone>],
     [<ore:stone>, machineBlock, <ore:stone>],
     [<ore:stone>, <ic2:itemmisc:451>, <ore:stone>]]);

recipes.remove(<ic2:itemmisc:451>);
// A chipset is a couple of minutes of one laser, so it makes two.
recipes.addShaped("electronic_circuit", <ic2:itemmisc:451> * 2,
    [[<ic2:itemcable:1>, <ic2:itemcable:1>, <ic2:itemcable:1>],
     [redstone, <buildcraftsilicon:redstone_chipset:0>, redstone],
     [<ic2:itemcable:1>, <ic2:itemcable:1>, <ic2:itemcable:1>]]);

// Dissolving saltpeter takes so much heat that water freezes. The salt of a hot spring is saltpeter, so ice does not take a
// winter or the Aether.
val saltpeter = <ore:dustSaltpeter>;
recipes.addShaped("saltpeter_ice", <minecraft:ice>,
    [[null, saltpeter, null], [saltpeter, <minecraft:water_bucket>, saltpeter], [null, saltpeter, null]]);

// The salt of a hot spring is what makes a battery rechargeable.
recipes.remove(<ic2:itembatre>);
recipes.addShaped("re_battery", <ic2:itembatre>,
    [[null, <ic2:itemcable:1>, null],
     [<ore:ingotTin>, <craftvillecore:spring_salt>, <ore:ingotTin>],
     [<ore:ingotTin>, redstone, <ore:ingotTin>]]);

// Paper insulates the BatBox: washi, which has been through the soaking and the drying unit.
recipes.remove(<ic2:blockelectric:0>);
recipes.addShaped("batbox", <ic2:blockelectric:0>,
    [[plank, <ic2:itemcable:1>, plank],
     [<ic2:itembatre>, <ic2:itembatre>, <ic2:itembatre>],
     [plank, washi, plank]]);
recipes.addShapeless("batbox_from_cart", <ic2:blockelectric:0>, [<railcraft:cart_ic2_batbox>]);

// A crystal that holds a million units has a circuit to let them out again.
recipes.remove(<ic2:itembatcrystal>);
recipes.addShaped("energy_crystal", <ic2:itembatcrystal>,
    [[redstone, <ic2:itemmisc:451>, redstone],
     [redstone, <ore:gemDiamond>, redstone],
     [redstone, redstone, redstone]]);

// The better circuit has the better chipset.
recipes.remove(<ic2:itemmisc:452>);
recipes.addShaped("advanced_circuit", <ic2:itemmisc:452>,
    [[redstone, goldChipset, redstone],
     [<ore:dustGlowstone>, <ic2:itemmisc:451>, <ore:dustGlowstone>],
     [redstone, <minecraft:dye:4>, redstone]]);

// Advanced machines are held together by zanite from the Aether, one gem in every corner.
val alloy = <ic2:itemmisc:257>;
val carbon = <ic2:itemmisc:256>;
recipes.remove(advancedMachineBlock);
recipes.addShaped("advanced_machine_block", advancedMachineBlock,
    [[<ore:gemZanite>, carbon, <ore:gemZanite>], [alloy, machineBlock, alloy], [<ore:gemZanite>, carbon, <ore:gemZanite>]]);
recipes.addShaped("advanced_machine_block_turned", advancedMachineBlock,
    [[<ore:gemZanite>, alloy, <ore:gemZanite>], [carbon, machineBlock, carbon], [<ore:gemZanite>, alloy, <ore:gemZanite>]]);

// The Tropics: IC2's sawmill cuts the mug, the carpenter mixes the drink with spirit, and only that drink takes anybody along
// (see PinaColada in Craftville Core). The beach chair alone is just a chair.
recipes.remove(<tropicraft:bamboo_mug>);
recipes.remove(<tropicraft:cocktail>);

// Reactors are clad in zirconium, as real ones are. It comes from the Tropics.
val chamberPlate = <ic2:itemmisc:259>;
recipes.remove(<ic2:blockchambers:0>);
recipes.addShaped("reactor_chamber", <ic2:blockchambers:0>,
    [[<ore:gemZirconium>, chamberPlate, <ore:gemZirconium>], [chamberPlate, machineBlock, chamberPlate], [<ore:gemZirconium>, chamberPlate, <ore:gemZirconium>]]);

// ---------------------------------------------------------------- Stage 5: Ars Magica and Advanced Solars

// GATE: advanced machine blocks and energy crystals. They wake a crafting altar, and they drive the essence refiner,
// without which there is no greater focus.
val vinteum = <arsmagica2:vinteum_dust>;
val energyCrystal = <ic2:itembatcrystal:*>;
// The Tropics have a pearl out of the sifter, set in crystals that only grow there. It pulls at magic as the moon does at the sea.
val tidalPearl = <craftvillecore:tidal_pearl>;
val shell = <tropicraft:shell:*>;
for pearl in [<tropicraft:white_pearl>, <tropicraft:black_pearl>] as crafttweaker.item.IItemStack[] {
    mods.jei.JEI.addDescription(pearl, "Lies in the sand, now and then. Right-click a sifter with sand to look for it.");
}
recipes.addShaped("tidal_pearl", tidalPearl,
    [[<ore:gemZirconium>, shell, <ore:gemZirconium>],
     [<tropicraft:eudialyte>, <tropicraft:black_pearl> | <tropicraft:white_pearl>, <tropicraft:eudialyte>],
     [<ore:gemZirconium>, shell, <ore:gemZirconium>]]);
recipes.remove(<arsmagica2:crafting_altar>);
recipes.addShaped("crafting_altar", <arsmagica2:crafting_altar>,
    [[<ore:stone>, tidalPearl.reuse(), <ore:stone>],
     [energyCrystal, advancedMachineBlock, energyCrystal],
     [<ore:stone>, vinteum, <ore:stone>]]);
recipes.remove(<arsmagica2:essence_refiner>);
recipes.addShaped("essence_refiner", <arsmagica2:essence_refiner>,
    [[<arsmagica2:arcane_ash>, energyCrystal, <arsmagica2:arcane_ash>],
     [obsidian, advancedMachineBlock, obsidian],
     [plank, plank, plank]]);
recipes.remove(<arsmagica2:greater_focus>);
recipes.addShaped("greater_focus", <arsmagica2:greater_focus>,
    [[<arsmagica2:arcane_ash>, <arsmagica2:essence_arcane>, <arsmagica2:arcane_ash>],
     [<arsmagica2:purified_vinteum_dust>, <arsmagica2:standard_focus>, <arsmagica2:purified_vinteum_dust>],
     [<arsmagica2:arcane_ash>, <arsmagica2:essence_arcane>, <arsmagica2:arcane_ash>]]);

// Only magic opens the way to the Aurorian: arcane essence binds the bricks of its portal.
recipes.remove(<theaurorian:aurorianportalframebricks>);
recipes.addShaped("aurorian_portal_frame", <theaurorian:aurorianportalframebricks> * 8,
    [[<theaurorian:aurorianstone>, <theaurorian:aurorianstone>, <theaurorian:aurorianstone>],
     [<theaurorian:aurorianstone>, <arsmagica2:essence_arcane>, <theaurorian:aurorianstone>],
     [<theaurorian:aurorianstone>, <theaurorian:aurorianstone>, <theaurorian:aurorianstone>]]);

// Panels that also work at night hold moonstone from the Aurorian.
val glass = <advancedsolars:irradiantglasspane>;
recipes.remove(<advancedsolars:advancedsolarpanel>);
recipes.addShaped("advanced_solar_panel", <advancedsolars:advancedsolarpanel>,
    [[glass, <ore:ingotMoonstone>, glass],
     [alloy, <ic2:blockcompactedgenerator:0>, alloy],
     [<ic2:itemmisc:452>, <advancedsolars:irradiantreinforcedplate>, <ic2:itemmisc:452>]]);

// ---------------------------------------------------------------- Electrical Age

// GATE: volts and amperes begin where IC2 ends, with contacts of iridium and uranium that was bred in a running reactor.
// Near-depleted cells will not do, those can be crafted. From here on everything is built anew, as nothing turns EU back into volts.
// Its tungsten lies in the Aurorian and its cinnabar in the Nether, see eln.cfg.
val copperWire = <eln:shared_item:4160>;
val cheapChip = <ore:circuitElnBasic>;
val advancedChip = <ore:circuitElnAdvanced>;
val mercury = <eln:shared_item:7683>;
val bredCell = <ore:cellReEnrichedUranium>;
for cell in [<ic2:itemmisc:550>, <ic2:itemmisc:551>, <ic2:itemmisc:552>, <ic2:itemmisc:553>, <ic2:itemmisc:554>, <ic2:itemmisc:555>] as IItemStack[] {
    bredCell.add(cell);
    mods.jei.JEI.addDescription(cell, "Bred in a reactor: put a depleted isotope cell beside uranium cells and let the reactor run. The more uranium cells touch it and the hotter the reactor is, the sooner it is done.", "Two of them go into the first machine blocks of Electrical Age.");
}
recipes.remove(<eln:shared_item:7684>);
recipes.addShaped("electrical_machine_block", <eln:shared_item:7684> * 8,
    [[plateSteel, copperWire, plateSteel],
     [bredCell, <ic2:itemmisc:258>, bredCell],
     [plateSteel, copperWire, plateSteel]]);
// The better one contains the first one.
recipes.remove(<eln:shared_item:7685>);
recipes.addShaped("electrical_advanced_machine_block", <eln:shared_item:7685>,
    [[null, <eln:shared_item:773>, null],
     [<eln:shared_item:773>, <eln:shared_item:7684>, <eln:shared_item:773>],
     [null, <eln:shared_item:773>, null]]);
// Extra Bees has a bee that finds tungsten. Its grains set around moonstone, so that it saves digging but not the way to the Aurorian.
recipes.remove(<eln:shared_item:582>);
recipes.addShaped("tungsten_from_bees", <eln:shared_item:582> * 2,
    [[<extrabees:misc:16>, null, <extrabees:misc:16>],
     [null, <ore:ingotMoonstone>, null],
     [<extrabees:misc:16>, null, <extrabees:misc:16>]]);
// The first rectifiers were bulbs of mercury. These turn volts into EU.
recipes.remove(<eln:energy_converter_lv>);
recipes.addShaped("converter_50v", <eln:energy_converter_lv>,
    [[plateIron, mercury, plateIron],
     [<eln:sixnode:2052>, <eln:shared_item:7684>, <eln:sixnode:2052>],
     [plateIron, cheapChip, plateIron]]);
recipes.remove(<eln:energy_converter_mv>);
recipes.addShaped("converter_200v", <eln:energy_converter_mv>,
    [[plateSteel, mercury, plateSteel],
     [<eln:sixnode:2060>, <eln:energy_converter_lv>, <eln:sixnode:2060>],
     [plateSteel, <eln:shared_item:7685>, plateSteel]]);
recipes.remove(<eln:energy_converter_hv>);
recipes.addShaped("converter_800v", <eln:energy_converter_hv>,
    [[plateSteel, mercury, plateSteel],
     [<eln:sixnode:2064>, <eln:energy_converter_mv>, <eln:sixnode:2064>],
     [plateSteel, advancedChip, plateSteel]]);

// ---------------------------------------------------------------- Stage 6: motors

// The advanced motor has a core of the plain magnet between two advanced ones, so the magnetizer's two magnets both have a use.
val ironMagnet = <eln:shared_item:832>;
val alloyMagnet = <eln:shared_item:833>;
val rareEarthMagnet = <ic2:itemmisc:263>;
recipes.remove(<eln:shared_item:641>);
recipes.addShaped("electrical_advanced_motor", <eln:shared_item:641>,
    [[redstone, <eln:sixnode:2060>, redstone],
     [alloyMagnet, ironMagnet, alloyMagnet],
     [<eln:sixnode:2060>, redstone, <eln:sixnode:2060>]]);
ironMagnet.addTooltip(format.gray("The core of an advanced motor (Electrical Age)."));
alloyMagnet.addTooltip(format.gray("Two of them go around the core of an advanced motor (Electrical Age)."));
rareEarthMagnet.addTooltip(format.gray("For the motors of Advanced Rocketry, and for IC2's own machines."));

// GATE: what turns in the machines of the space age is an advanced motor of Electrical Age, between two magnets of rare earth:
// IC2's extractor finds it in stone, the compressor presses it and the electrolyzer charges it. Each better motor contains the last.
function motor(name as string, result as IItemStack, core as IIngredient, plate as IIngredient, coil as IIngredient, rod as IIngredient) {
    recipes.remove(result);
    recipes.addShaped(name, result, [[plate, coil, plate], [rod, core, rod], [plate, coil, plate]]);
}
motor("motor", <libvulpes:motor>, <eln:shared_item:641>, plateSteel, <ore:coilCopper>, rareEarthMagnet);
motor("advanced_motor", <libvulpes:advancedmotor>, <libvulpes:motor>, plateSteel, <ore:coilGold>, <ore:stickSteel>);
motor("enhanced_motor", <libvulpes:enhancedmotor>, <libvulpes:advancedmotor>, <ore:plateTitanium>, <ore:coilAluminum>, <ore:stickTitanium>);
motor("elite_motor", <libvulpes:elitemotor>, <libvulpes:enhancedmotor>, <ore:plateIridium>, <ore:coilTitanium>, <ore:stickIridium>);

// ---------------------------------------------------------------- Stage 6: Advanced Rocketry

// GATE: every space machine is built from this casing.
recipes.remove(<libvulpes:structuremachine>);
recipes.addShaped("machine_structure", <libvulpes:structuremachine> * 16,
    [[<ore:stickIron>, plateSteel, <ore:stickIron>],
     [plateSteel, advancedMachineBlock, plateSteel],
     [<ore:stickIron>, plateSteel, <ore:stickIron>]]);

// These three came without the casing. The press and the furnace made plates and steel long before Railcraft could.
val casing = <libvulpes:structuremachine>;
val userInterface = <advancedrocketry:misc:0>;
recipes.remove(<advancedrocketry:platepress>);
recipes.addShaped("small_plate_press", <advancedrocketry:platepress>,
    [[plateSteel, <minecraft:piston>, plateSteel],
     [plateSteel, casing, plateSteel],
     [<ore:ingotIron>, <ore:ingotIron>, <ore:ingotIron>]]);
// The Aurorian has a core that its own forge makes by moonlight, of the Moon Queen's trophy and an ingot from the scrapper. It
// lights the first furnace of the space age, and all the other machines come out of that one.
val moonCore = <craftvillecore:moon_core>;
mods.jei.JEI.addDescription(<theaurorian:trophymoonqueen>, "The Moon Queen leaves it behind. Her temple floats in the Aurorian, and takes the amulets of the Keeper and the Spider Mother to get into.");
mods.theaurorian.MoonlightForge.addRecipe(<theaurorian:trophymoonqueen>, <theaurorian:aurorianiteingot>, moonCore);
recipes.remove(<advancedrocketry:arcfurnace>);
recipes.addShaped("electric_arc_furnace", <advancedrocketry:arcfurnace>,
    [[<minecraft:netherbrick>, userInterface, <minecraft:netherbrick>],
     [<advancedrocketry:ic:4>, casing, <advancedrocketry:ic:4>],
     [<minecraft:netherbrick>, moonCore.reuse(), <minecraft:netherbrick>]]);
recipes.remove(<libvulpes:coalgenerator>);
recipes.addShaped("coal_generator", <libvulpes:coalgenerator>,
    [[null, <libvulpes:battery:0>, null], [plateSteel, casing, plateSteel], [null, <minecraft:furnace>, null]]);

// The assembler that makes every space circuit needs clever hands.
recipes.remove(<advancedrocketry:precisionassemblingmachine>);
recipes.addShaped("precision_assembler", <advancedrocketry:precisionassemblingmachine>,
    [[<ic2:itemmisc:452>, userInterface, <ic2:itemmisc:452>],
     [<advancedrocketry:ic:4>, casing, <advancedrocketry:ic:4>],
     [<ore:gearSteel>, <advancedrocketry:ic:3>, <ore:gearSteel>]]);

// The launch pad stands on what the rock crusher makes of obsidian, and the furnaces of space are lined with fireclay too.
recipes.remove(<advancedrocketry:concrete>);
recipes.addShaped("concrete", <advancedrocketry:concrete> * 16,
    [[<ore:sand>, <minecraft:water_bucket>, <ore:sand>],
     [<ore:gravel>, crushedObsidian, <ore:gravel>],
     [<ore:sand>, <ore:gravel>, <ore:sand>]]);
recipes.remove(<advancedrocketry:blastbrick>);
recipes.addShaped("heat_proof_brick", <advancedrocketry:blastbrick> * 16,
    [[fireclay, <minecraft:brick_block>, fireclay],
     [<minecraft:brick_block>, <minecraft:magma_cream>, <minecraft:brick_block>],
     [fireclay, <minecraft:brick_block>, fireclay]]);
// Zinc and silver batteries ran the suits and the ships of the real flights to the Moon.
recipes.remove(<advancedrocketry:spacechestplate>);
recipes.addShaped("space_suit_chest", <advancedrocketry:spacechestplate>,
    [[<ore:wool>, <ore:stickIron>, <ore:wool>],
     [<railcraft:battery_zinc_silver>, <advancedrocketry:fueltank>, <railcraft:battery_zinc_silver>],
     [<ore:wool>, <libvulpes:productfan:6>, <ore:wool>]]);

// The first rocket is made of everywhere you have been.
// Zirconium from the Tropics lines the engine, as it does not melt.
recipes.remove(<advancedrocketry:rocketmotor>);
recipes.addShaped("rocket_engine", <advancedrocketry:rocketmotor>,
    [[<ore:ingotSteel>, <ore:ingotSteel>, <ore:ingotSteel>],
     [<ore:gemZirconium>, <ore:plateTitanium>, <ore:gemZirconium>],
     [<ore:plateTitanium>, null, <ore:plateTitanium>]]);
// Khnumite from Atum guides the machine that puts the rocket together, as it did the lasers.
recipes.remove(<advancedrocketry:rocketbuilder>);
recipes.addShaped("rocket_assembler", <advancedrocketry:rocketbuilder>,
    [[<ore:stickTitanium>, userInterface, <ore:stickTitanium>],
     [<advancedrocketry:ic:3>, casing, <advancedrocketry:ic:3>],
     [<ore:gearTitanium>, <ore:ingotKhnumite>, <ore:gearTitanium>]]);
// Moonstone from the Aurorian, gravitite from the Aether, a focus from the arcane and a blade's steel from the tatara.
recipes.remove(<advancedrocketry:guidancecomputer>);
recipes.addShaped("guidance_computer", <advancedrocketry:guidancecomputer>,
    [[<ore:ingotMoonstone>, <arsmagica2:greater_focus>, <ore:ingotMoonstone>],
     [diamondChipset, casing, diamondChipset],
     [<aether_legacy:enchanted_gravitite>, <betterwithaddons:japanmat:24>, <aether_legacy:enchanted_gravitite>]]);

// The assembler packs a whole building, which is what BuildCraft's builder knows how to unpack.
val titaniumPlate = <libvulpes:productplate:7>;
val dilithiumDust = <libvulpes:productdust:0>;
recipes.remove(<advancedrocketry:stationbuilder>);
recipes.addShaped("station_assembler", <advancedrocketry:stationbuilder>,
    [[<advancedrocketry:ic:2>, userInterface, <advancedrocketry:ic:2>],
     [dilithiumDust, <buildcraftbuilders:builder>, dilithiumDust],
     [<libvulpes:productgear:7>, <advancedrocketry:rocketbuilder>, <libvulpes:productgear:7>]]);

// A warp core runs on dilithium that a chaos altar has charged, through the clearest gem there is.
recipes.remove(<advancedrocketry:warpcore>);
recipes.addShaped("warp_core", <advancedrocketry:warpcore>,
    [[titaniumPlate, <advancedrocketry:ic:2>, titaniumPlate],
     [<craftvillecore:charged_dilithium>, <libvulpes:coil0:4>, <craftvillecore:charged_dilithium>],
     [titaniumPlate, <advancedrocketry:ic:2>, titaniumPlate]]);

// A new world starts in a flower pot.
recipes.remove(<advancedrocketry:terraformer>);
recipes.addShaped("terraformer", <advancedrocketry:terraformer>,
    [[<advancedrocketry:productgear:0>, <ore:gemDilithium>, <advancedrocketry:productgear:0>],
     [<advancedrocketry:ic:5>, <libvulpes:advstructuremachine>, <advancedrocketry:ic:5>],
     [<advancedrocketry:productgear:0>, <betterwithmods:planter>, <advancedrocketry:productgear:0>]]);
