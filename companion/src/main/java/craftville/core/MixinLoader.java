package craftville.core;

import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Found by the mod loader, which applies these patches once the other mods' classes are available. One file per patched mod, and one each for what aqueducts do for Railcraft and what connected textures do to barrels. */
public class MixinLoader implements ILateMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        List<String> patches = Stream.of("forestry", "ic2", "betterwithaddons", "railcraft", "tropicraft", "betterquesting").filter(Loader::isModLoaded).collect(Collectors.toList());
        if (patches.contains("railcraft") && patches.contains("betterwithaddons")) {
            patches.add("aqueduct");
        }
        if (Loader.isModLoaded("yabba") && Loader.isModLoaded("ctm")) {
            patches.add("barrels");
        }
        return patches.stream().map(patch -> "mixins." + Tags.MOD_ID + "." + patch + ".json").collect(Collectors.toList());
    }
}
