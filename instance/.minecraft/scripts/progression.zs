// The way through the pack. Each stage has one hard gate; the other parts here give the lesser-known corners of a mod
// one job on the way. When a gate changes, change ProgressionTests in Craftville Core with it.
import crafttweaker.item.IIngredient;

val plank = <ore:plankWood>;
val cobble = <ore:cobblestone>;
val obsidian = <ore:obsidian>;
val redstone = <ore:dustRedstone>;
val diamondIngot = <ore:ingotDiamond>;
val hempBolt = <betterwithaddons:bolt:0>;
val washi = <betterwithaddons:japanmat:11>;
val machineBlock = <ic2:blockmachinelv:0>;
val advancedMachineBlock = <ic2:blockmachinemv:0>;

// ---------------------------------------------------------------- Stage 1: Better With Mods

// White brick comes from End stone, which would put the aqueduct at the very end. Stone brick does the job.
recipes.addShaped("aqueduct_from_stone_brick", <betterwithaddons:aqueduct:0> * 3,
    [[<minecraft:clay>, <minecraft:clay>, <minecraft:clay>],
     [<minecraft:stonebrick>, <minecraft:stonebrick>, <minecraft:stonebrick>]]);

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

// Steel needs hellfire. A batch makes twice as many bricks as before.
recipes.remove(<railcraft:blast_furnace>);
recipes.addShaped("blast_furnace_brick", <railcraft:blast_furnace> * 8,
    [[<minecraft:soul_sand>, <minecraft:nether_brick>, <minecraft:soul_sand>],
     [<minecraft:nether_brick>, <betterwithmods:material:17>, <minecraft:nether_brick>],
     [<minecraft:soul_sand>, <minecraft:nether_brick>, <minecraft:soul_sand>]]);

// The boiler's water tank is fed by an aqueduct.
recipes.remove(<railcraft:tank_water>);
recipes.addShaped("water_tank_siding", <railcraft:tank_water> * 6,
    [[plank, <betterwithaddons:aqueduct:*>, plank],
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

// A laser is a lens and a diamond ingot; the table it shines on is set with khnumite from Atum.
recipes.remove(<buildcraftsilicon:laser>);
recipes.addShaped("laser", <buildcraftsilicon:laser>,
    [[redstone, redstone, obsidian],
     [redstone, diamondIngot, <betterwithmods:lens>],
     [redstone, redstone, obsidian]]);

recipes.remove(<buildcraftsilicon:assembly_table>);
recipes.addShaped("assembly_table", <buildcraftsilicon:assembly_table>,
    [[obsidian, <ore:ingotKhnumite>, obsidian],
     [obsidian, redstone, obsidian],
     [obsidian, <ore:gearDiamond>, obsidian]]);

// The architect table compares blocks with its blueprint, which is what a block matcher does.
recipes.remove(<buildcraftbuilders:architect>);
recipes.addShaped("architect_table", <buildcraftbuilders:architect>,
    [[<ore:dyeBlack>, <buildcraftcore:marker_volume>, <ore:dyeBlack>],
     [<ore:dyeYellow>, <betterwithaddons:block_matcher>, <ore:dyeYellow>],
     [<ore:gearDiamond>, <buildcraftbuilders:snapshot:2>, <ore:gearDiamond>]]);

// ---------------------------------------------------------------- Stage 4: IndustrialCraft

// GATE: machine blocks need steel plates and circuits need a laser-made chipset.
recipes.remove(machineBlock);
recipes.addShaped("machine_block", machineBlock,
    [[<ore:plateSteel>, <ore:ingotRefinedIron>, <ore:plateSteel>],
     [<ore:ingotRefinedIron>, null, <ore:ingotRefinedIron>],
     [<ore:plateSteel>, <ore:ingotRefinedIron>, <ore:plateSteel>]]);
// Taking one apart must not turn steel back into more refined iron than went in.
recipes.removeByRecipeName("ic2:shaped_item.itemingotadviron_845672146");
// This way round the machine block.
recipes.removeByRecipeName("ic2:shaped_tile.blockgenerator_234578637");

recipes.remove(<ic2:itemmisc:451>);
// A chipset is a couple of minutes of one laser, so it makes two.
recipes.addShaped("electronic_circuit", <ic2:itemmisc:451> * 2,
    [[<ic2:itemcable:1>, <ic2:itemcable:1>, <ic2:itemcable:1>],
     [redstone, <buildcraftsilicon:redstone_chipset:0>, redstone],
     [<ic2:itemcable:1>, <ic2:itemcable:1>, <ic2:itemcable:1>]]);

// Paper insulates the BatBox: washi, which has been through the soaking and the drying unit.
recipes.remove(<ic2:blockelectric:0>);
recipes.addShaped("batbox", <ic2:blockelectric:0>,
    [[plank, <ic2:itemcable:1>, plank],
     [<ic2:itembatre>, <ic2:itembatre>, <ic2:itembatre>],
     [plank, washi, plank]]);
recipes.addShapeless("batbox_from_cart", <ic2:blockelectric:0>, [<railcraft:cart_ic2_batbox>]);

// Advanced machines take zanite from the Aether.
val alloy = <ic2:itemmisc:257>;
val carbon = <ic2:itemmisc:256>;
recipes.remove(advancedMachineBlock);
recipes.addShaped("advanced_machine_block", advancedMachineBlock,
    [[<ore:gemZanite>, carbon, null], [alloy, machineBlock, alloy], [null, carbon, null]]);
recipes.addShaped("advanced_machine_block_turned", advancedMachineBlock,
    [[<ore:gemZanite>, alloy, null], [carbon, machineBlock, carbon], [null, alloy, null]]);

// Reactors are clad in zirconium, as real ones are. It comes from the Tropics.
val chamberPlate = <ic2:itemmisc:259>;
recipes.remove(<ic2:blockchambers:0>);
recipes.addShaped("reactor_chamber", <ic2:blockchambers:0>,
    [[<ore:gemZirconium>, chamberPlate, null], [chamberPlate, machineBlock, chamberPlate], [null, chamberPlate, null]]);

// ---------------------------------------------------------------- Stage 5: Ars Magica and Advanced Solars

// GATE: a crafting altar is woken with an energy crystal.
recipes.remove(<arsmagica2:crafting_altar>);
recipes.addShapeless("crafting_altar", <arsmagica2:crafting_altar>, [<arsmagica2:vinteum_dust>, <ore:stone>, <ic2:itembatcrystal>]);

// Panels that also work at night hold moonstone from the Aurorian.
val glass = <advancedsolars:irradiantglasspane>;
recipes.remove(<advancedsolars:advancedsolarpanel>);
recipes.addShaped("advanced_solar_panel", <advancedsolars:advancedsolarpanel>,
    [[glass, <ore:ingotMoonstone>, glass],
     [alloy, <ic2:blockcompactedgenerator:0>, alloy],
     [<ic2:itemmisc:452>, <advancedsolars:irradiantreinforcedplate>, <ic2:itemmisc:452>]]);

// ---------------------------------------------------------------- Stage 6: Advanced Rocketry

// GATE: every space machine is built from this casing.
recipes.remove(<libvulpes:structuremachine>);
recipes.addShaped("machine_structure", <libvulpes:structuremachine> * 16,
    [[<ore:stickIron>, <ore:plateIron>, <ore:stickIron>],
     [<ore:plateIron>, advancedMachineBlock, <ore:plateIron>],
     [<ore:stickIron>, <ore:plateIron>, <ore:stickIron>]]);

// The computer that flies the first rocket carries a piece of everywhere you have been.
recipes.remove(<advancedrocketry:guidancecomputer>);
recipes.addShaped("guidance_computer", <advancedrocketry:guidancecomputer>,
    [[<ore:gemZirconium>, <betterwithaddons:japanmat:24>, <ore:ingotKhnumite>],
     [<buildcraftsilicon:redstone_chipset:4>, <libvulpes:structuremachine>, <ic2:itemmisc:452>],
     [<aether_legacy:enchanted_gravitite>, <arsmagica2:greater_focus>, <ore:ingotMoonstone>]]);

// Railcraft's steam engines work, but this version comes without their recipes. Same shape as BuildCraft's engines.
recipes.addShaped("craftville_engine_steam_hobby", <railcraft:engine_steam_hobby>,
    [[<ore:nuggetGold>, <ore:nuggetGold>, <ore:nuggetGold>], [null, <ore:blockGlass>, null], [<ore:gearWood>, <minecraft:piston>, <ore:gearWood>]]);
recipes.addShaped("craftville_engine_steam_low", <railcraft:engine_steam_low>,
    [[<ore:plateIron>, <ore:plateIron>, <ore:plateIron>], [null, <ore:blockGlass>, null], [<ore:gearIron>, <minecraft:piston>, <ore:gearIron>]]);
recipes.addShaped("craftville_engine_steam_high", <railcraft:engine_steam_high>,
    [[<ore:plateSteel>, <ore:plateSteel>, <ore:plateSteel>], [null, <ore:blockGlass>, null], [<ore:gearSteel>, <minecraft:piston>, <ore:gearSteel>]]);
