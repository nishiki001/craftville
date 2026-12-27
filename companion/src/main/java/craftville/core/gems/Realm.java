package craftville.core.gems;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.util.ResourceLocation;

import java.util.Locale;

/** The worlds with gems of their own, in the order the pack leads there. Each has better ones than the last. */
public enum Realm {
    ATUM("atum", "atum", "atum:limestone", 3, 5, 60, 900, 10, 5, 17),
    AETHER("aether_legacy", "AetherI", "aether_legacy:holystone", 3, 10, 100, 1200, 11.5F, 6, 18),
    TROPICS("tropicraft", "Tropics", "minecraft:stone", 3, 5, 55, 1600, 13, 7, 20),
    AURORIAN("theaurorian", "theaurorian", "theaurorian:aurorianstone", 4, 5, 55, 2100, 15, 8.5F, 22),
    SPACE("advancedrocketry", "planet", "minecraft:stone", 4, 5, 55, 3000, 18, 10, 24);

    static final int GEMS = 6;

    private final String mod, dimension, rock;
    /** What a pickaxe needs for the ore, and what one of these gems can dig. */
    final int harvestLevel;
    final int lowest, highest, durability;
    final float speed, damage, protection;

    Realm(String mod, String dimension, String rock, int harvestLevel, int lowest, int highest, int durability, float speed, float damage, float protection) {
        this.mod = mod;
        this.dimension = dimension;
        this.rock = rock;
        this.harvestLevel = harvestLevel;
        this.lowest = lowest;
        this.highest = highest;
        this.durability = durability;
        this.speed = speed;
        this.damage = damage;
        this.protection = protection;
    }

    public boolean isLoaded() {
        return Loader.isModLoaded(mod);
    }

    /** By the kind of world, because its number is up to the config, and every planet has its own. */
    public boolean isHere(World world) {
        return world.provider.getDimensionType().getName().equals(dimension);
    }

    public Block getRock() {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(rock));
    }

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
