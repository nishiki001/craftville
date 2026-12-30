# Publishing on CurseForge

`python3 release/curseforge.py` builds the package in `release/build/`. The texts and pictures for the pages are in `pages/`.

1. Create the projects Craftville Core and Electrical Age: Craftville Edition, upload their jars and wait until both are approved.
2. Write their project and file numbers into `mods.json` and run the script again. Now `-test` is gone from the package's name.
3. Upload the package to the modpack, "Craftville - Crank to Rocket", project 1918656. The plain name was taken.

After an update of a mod, change its numbers in `mods.json` and its name in `instance/mods.txt`. The script stops if the two differ.
The version of Cleanroom is in `overrides/config/relauncher.json`.

Advanced Rocketry leaves out some recipes on the very first start if its recipe files are missing. That is why they are in `instance/.minecraft/config/advRocketry/`.
