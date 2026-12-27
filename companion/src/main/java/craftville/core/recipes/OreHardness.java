package craftville.core.recipes;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Rutile and bauxite are the ores of rockets, yet a pickaxe of flint would dig them. They take an iron tip, as gold does. */
public final class OreHardness {

    private static final int IRON = 2;

    private OreHardness() {
    }

    public static void register() {
        for (String ore : new String[]{"oreRutile", "oreAluminum"}) {
            for (ItemStack stack : OreDictionary.getOres(ore, false)) {
                Block block = Block.getBlockFromItem(stack.getItem());
                if (block.getRegistryName().getNamespace().equals("libvulpes")) {
                    block.setHarvestLevel("pickaxe", IRON, block.getStateFromMeta(stack.getItem().getMetadata(stack)));
                }
            }
        }
    }
}
