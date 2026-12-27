package craftville.core;

import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Found by the mod loader, which applies these patches once the other mods' classes are available. One file per patched mod. */
public class MixinLoader implements ILateMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        return Stream.of("forestry", "ic2", "betterwithaddons", "railcraft").filter(Loader::isModLoaded)
                // The tank is filled by the other mod's aqueducts.
                .filter(mod -> !mod.equals("railcraft") || Loader.isModLoaded("betterwithaddons"))
                .map(mod -> "mixins." + Tags.MOD_ID + "." + mod + ".json").collect(Collectors.toList());
    }
}
