# Craftville

A Minecraft 1.12.2 modpack on [Cleanroom](https://cleanroommc.com): from a hand crank to a rocket, by way of the lesser-known corners of good old mods. A long journey with a real lock on every door.

By nishiki001 and Claude. Work in progress.

| Folder | What it is |
| --- | --- |
| `companion/` | Craftville Core, the pack's own mod, with its in-game tests |
| `instance/` | The pack: configs, recipe scripts and the list of mods. The mods themselves are not in here |
| `release/` | Everything for publishing on CurseForge |
| `quests/` | The quest book. Edit `quests.py`, then run `python3 quests/build.py`. `ids.json` keeps players' progress: never change a number in it |

## Please fork this

You are welcome to take anything here and build on it. This goes above all for [Electrical Age: Craftville Edition](https://github.com/nishiki001/electrical-age-craftville), our fork of Electrical Age, which brings the content of the 1.7.10 mod back to 1.12.2. We laid the groundwork, but will probably not have the time to keep it in step with the 1.7.10 mod. If you would like to adopt it, alone or as a group, please do. Nobody has to ask first.

## The road

1. Better With Mods: wood, wind and water, and Silent's Gems, whose tools take over from vanilla's
2. Railcraft: steam and steel
3. BuildCraft and Forestry: pipes and farms
4. IndustrialCraft 2 Classic: electricity
5. Ars Magica 2 and Advanced Solars
6. Electrical Age: Craftville Edition: volts, amperes and tungsten
7. Advanced Rocketry: lift-off

Each stage opens with one part from the stage before, and every dimension gives one thing the road needs. `instance/.minecraft/scripts/progression.zs` has all of it, stage by stage, and `gems.zs` next to it has the tools: flint, an iron tip, gems, a diamond tip for obsidian and chaos, the Chaos Striker that lights the Nether portal, and supercharged gems. Vanilla's tools can be made for recipes but break right away. Atum, the Aether, the Tropics, the Aurorian and the planets have better gems each. Every recipe of our own is a mirror image of itself.

Runs on Cleanroom 0.7.21-alpha with Java 25; the mods are listed in `instance/mods.txt`. Electrical Age is a fork of our own, in the repository `electrical-age-craftville`.
