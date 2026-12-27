package craftville.core.gems;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** Everything Silent's Gems makes a block of with its own gems, just as hard as there. */
public enum GemKind {
    ORE("gem_ore", Material.ROCK, SoundType.STONE, 3, 5, 0),
    BLOCK("gem_block", Material.ROCK, SoundType.METAL, 3, 30, 1),
    SUPER_BLOCK("gem_block_super", Material.ROCK, SoundType.METAL, 7, 6000000, 3),
    GLASS("gem_glass", Material.GLASS, SoundType.GLASS, 0.3F, 1.5F, -1),
    COATED_BRICK("gem_brick_coated", Material.ROCK, SoundType.STONE, 2, 30, 0),
    SPECKLED_BRICK("gem_brick_speckled", Material.ROCK, SoundType.STONE, 2, 30, 0),
    LAMP("gem_lamp", Material.REDSTONE_LIGHT, SoundType.GLASS, 0.3F, 10, -1),
    INVERTED_LAMP("gem_lamp_inverted", Material.REDSTONE_LIGHT, SoundType.GLASS, 0.3F, 10, -1);

    private final String name;
    final Material material;
    final SoundType sound;
    final float hardness, resistance;
    /** Below 0: any tool will do. An ore goes by its world instead. */
    final int harvestLevel;

    GemKind(String name, Material material, SoundType sound, float hardness, float resistance, int harvestLevel) {
        this.name = name;
        this.material = material;
        this.sound = sound;
        this.hardness = hardness;
        this.resistance = resistance;
        this.harvestLevel = harvestLevel;
    }

    public String getName() {
        return name;
    }

    BlockWorldGem create(Realm realm) {
        switch (this) {
            case ORE:
                return new BlockWorldGemOre(realm);
            case LAMP:
            case INVERTED_LAMP:
                return new BlockWorldGemLamp(this, realm);
            default:
                return new BlockWorldGem(this, realm);
        }
    }
}
