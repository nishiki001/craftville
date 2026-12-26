package craftville.core.farming;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;

import java.util.Locale;

/** Farms for trees that need more than good soil. Each has its own electron tube, whose item damage is the ordinal. */
public enum SpecialFarm {
    ARCANE("arsmagica2", 0xFF4A6BFF, "arsmagica2:vinteum_dust", "arsmagica2:vinteum_dust", SpecialFarm::ageWitchwood),
    ALIEN("advancedrocketry", 0xFF59E0C0, "ingotTitanium", "minecraft:dye:15", SpecialFarm::fertilize),
    SPIRIT("betterwithaddons", 0xFFF29AC0, "betterwithaddons:ancestry_bottle", null, null);

    /** Gives one portion of food to a sapling; false if it has no use for it. */
    interface Feeding {
        boolean feed(World world, BlockPos pos, IBlockState sapling);
    }

    private static final int WITCHWOOD_GROWN = 15;
    private static final int WITCHWOOD_STEP = 3;

    public final String id = name().toLowerCase(Locale.ROOT);
    public final int color;
    final String mod;
    /** What the tube is made of: an item or an ore dictionary name. */
    final String material;
    final String food;
    final Feeding feeding;

    SpecialFarm(String mod, int color, String material, String food, Feeding feeding) {
        this.mod = mod;
        this.color = color;
        this.material = material;
        this.food = food;
        this.feeding = feeding;
    }

    public boolean isAvailable() {
        return Loader.isModLoaded(mod);
    }

    public String getTranslationKey() {
        return "craftvillecore.farm." + id;
    }

    /** Stands in for the pools of essence that normally age witchwood; once it is old enough it grows by itself. */
    private static boolean ageWitchwood(World world, BlockPos pos, IBlockState sapling) {
        for (IProperty<?> property : sapling.getPropertyKeys()) {
            if (property.getName().equals("age")) {
                @SuppressWarnings("unchecked")
                IProperty<Integer> age = (IProperty<Integer>) property;
                int years = sapling.getValue(age);
                return years < WITCHWOOD_GROWN
                        && world.setBlockState(pos, sapling.withProperty(age, Math.min(years + WITCHWOOD_STEP, WITCHWOOD_GROWN)));
            }
        }
        return false;
    }

    /** Nothing is used up when the tree finds no room to grow. */
    private static boolean fertilize(World world, BlockPos pos, IBlockState sapling) {
        Block block = sapling.getBlock();
        if (!(block instanceof IGrowable) || !((IGrowable) block).canGrow(world, pos, sapling, false)) {
            return false;
        }
        ((IGrowable) block).grow(world, world.rand, pos, sapling);
        return world.getBlockState(pos) != sapling;
    }
}
