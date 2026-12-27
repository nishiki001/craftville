# Craftville Core

Ties the mods of the Craftville modpack together. By nishiki001 and Claude. For Minecraft 1.12.2; needs Forestry 5.8.2 or newer.

## Farming

Lets Forestry's multi-farms grow the crops, fruit and trees of other mods. All other mods are optional: only plants of installed mods are added.

| Farm | Soil to supply | Plants |
| --- | --- | --- |
| Crops | Dirt | Atum emmer and flax; Aurorian lavender and silkberry; Better With Addons rice, rush and tea; Millénaire rice, turmeric, maize, cotton and grapes; Extra Trees hops; Silent's Gems fluffy puffs; Tropicraft pineapple |
| Crops | Clay (becomes rice paddies) | Growthcraft rice |
| Orchard | planted by hand | Growthcraft hops, grapes and apples; Atum dates; Aether blue berries; the apples, olives, pistachios, cherries and blossoms of Millénaire's trees |
| Reeds | planted by hand | Tropicraft bamboo |
| Arboretum | Coarse dirt (most also take dirt) | Trees of Growthcraft, Better With Addons and Millénaire, Aurorian silentwood; Growthcraft bamboo; Atum palm and Tropicraft mahogany and fruit trees need coarse dirt |
| Arboretum | Sand | Tropicraft palm |
| Arboretum | Aether dirt | Skyroot and golden oak |
| Arboretum | Light Aurorian grass | Weeping willow |
| Arboretum | Soul sand | Bloodwood, only in the Nether |
| Witchwood Grove (Arcane Electron Tube) | Coarse dirt | Witchwood, fed with Vinteum Dust in place of essence pools |
| Alien Grove (Alien Electron Tube) | Coarse dirt | Advanced Rocketry's lightwood, fed with Bone Meal |
| Ecksie Garden (Spirit Electron Tube) | Coarse dirt | All ecksie saplings, whose leaves are trimmed again and again |

The three new tubes are made in the Thermionic Fabricator like Forestry's own and soldered onto a circuit board.

A farm plants in its owner's name. Millénaire crops and saplings are only planted once a village has taught the owner to grow them.

Forestry plants in the wrong dimension when one player owns farms in several; this mod fixes that.

## Gems

With Silent's Gems, five more worlds have six gems each: Atum, the Aether, the Tropics, the Aurorian, and the Moon and planets of Advanced Rocketry. They make tools and armor, better from world to world, and can be supercharged. Only newly explored land has them.

The Chaos Striker, made of chaos essence, is then the only thing that lights a portal to the Nether.

## Hot springs

With Better With Addons installed, hot springs rise on open, level ground. Bathing in one heals. No bucket or pump can carry the water, but an aqueduct can, as long as its channel runs all the way from the spring. On the way it stays teal and steams. A soaking unit with such water on all four sides needs no pool and no ice on top. It turns clay into spring salt, which counts as saltpeter, and eggs into hot spring eggs.

An aqueduct that ends at a Railcraft water tank also fills the tank.

## Treasures of other worlds

Four items without a use of their own, for packs that lock a tier of machines behind each world: the Eye of Ra (Atum), the Aether Gyroscope, the Tidal Pearl (the Tropics) and the Moon Core (the Aurorian). Their recipes are up to the pack. These parts for them come from the worlds themselves:

- A pharaoh leaves his sun disc.
- The Slider, the Valkyrie Queen and the Sun Spirit each leave a part of the gyroscope besides their key.
- A moa that hatches in an incubator leaves two pieces of moa down.

## Machines

- IC2 Classic's stone macerator only takes what is on its own list: ores give one dust and every other time a second, and nothing else grinds clay to dust.
- Railcraft's rock crusher gives a dust of IC2 Classic's for an ore, every other time a second, and at times nuggets of another metal. Lead, nickel and zinc become nuggets, up to 15 for an ore.
- Railcraft's battery blocks hold ten times as much and give it out five times as fast, enough for one or two to run a rock crusher.
- Advanced Rocketry's rocket fuel is made of oxygen and BuildCraft's light fuel, instead of hydrogen.
- IC2 Classic's sawmill cuts bamboo mugs from bundles of bamboo, and Forestry's carpenter mixes a piña colada with Extra Trees' neutral spirit.
- Rutile and bauxite take a pickaxe with an iron tip or better. Flint used to dig them.
- With Better With Mods, a bed takes hemp cloth and two pieces of wooden siding in place of planks.
- The quest book no longer blows small chapters up until they fill the window.
- Only a piña colada takes a player on a beach chair to the Tropics, not everything that makes dizzy.

## Recipe pages

Growthcraft has no pages in Just Enough Items or Had Enough Items. This mod adds one for each of its machines: fruit press, brew kettle, culture jar, fermentation barrel, pancheon, churn, cheese vat and cheese press. They are read from Growthcraft's own recipe lists, so changes made with CraftTweaker show up too. The stone macerator and the hot spring bath have pages as well.

## Building and testing

`./gradlew build` with Java 25; the mod is `build/libs/craftvillecore-<version>.jar`.

The tests run in the game. `./gradlew reobfGametestJar` builds a second mod, `craftvillecore-<version>-gametest.jar`. Put both jars and the mods above on a server with a new world and start it: every plant gets a real multi-farm, the results are logged and the server stops.

When the pack's CraftTweaker scripts are on that server too, the tests also walk every recipe: each stage of the pack must be reachable, and not reachable around its gate, and whatever the quest book asks for must be obtainable. After changing a gate in `progression.zs`, change `ProgressionTests` with it.

## Licence

MIT, see [LICENSE](LICENSE). The build scripts come from [CleanroomMC's template](https://github.com/CleanroomMC/TemplateDevEnv).
