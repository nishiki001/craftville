package craftville.core;

import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.Collections;
import java.util.List;

/** Found by the mod loader, which applies these patches once the other mods' classes are available. */
public class MixinLoader implements ILateMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList("mixins.craftvillecore.json");
    }
}
