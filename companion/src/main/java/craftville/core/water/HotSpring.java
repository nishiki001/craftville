package craftville.core.water;

import betterwithaddons.block.BlockAqueduct;
import betterwithaddons.block.BlockAqueductWater;
import betterwithmods.common.BWMBlocks;
import betterwithmods.util.DirUtils;
import craftville.core.CraftvilleCore;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Hot spring water in Better With Addons' aqueducts, and what a soaking unit makes with it. The water in an aqueduct does
 * not know what it is, so asking whether it is hot means following it back. Needs Better With Addons.
 */
public final class HotSpring {

    /** No aqueduct is this long, so a bigger one is a lake somebody built. */
    private static final int LONGEST = 1024;
    private static final Map<ItemStack, ItemStack> BATHS = new LinkedHashMap<>();

    static {
        BATHS.put(new ItemStack(Items.CLAY_BALL), new ItemStack(CraftvilleCore.SPRING_SALT));
        BATHS.put(new ItemStack(Items.EGG), new ItemStack(CraftvilleCore.SPRING_EGG));
    }

    private HotSpring() {
    }

    /** What goes into a soaking unit in hot spring water, and what comes out. */
    public static Map<ItemStack, ItemStack> baths() {
        return Collections.unmodifiableMap(BATHS);
    }

    public static ItemStack bathe(ItemStack input) {
        for (Map.Entry<ItemStack, ItemStack> bath : BATHS.entrySet()) {
            if (bath.getKey().isItemEqual(input)) {
                return bath.getValue().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Whether an aqueduct that touches the block, corners included, runs all the way from a hot spring. Null if it leaves
     * the loaded chunks before one is found.
     */
    @Nullable
    public static Boolean reaches(World world, BlockPos block) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        for (BlockPos water : BlockPos.getAllInBox(block.add(-1, 0, -1), block.add(1, 0, 1))) {
            if (world.isBlockLoaded(water) && isAqueductWater(world, water) && seen.add(water)) {
                open.add(water);
            }
        }
        boolean everythingLoaded = true;
        while (!open.isEmpty() && seen.size() < LONGEST) {
            BlockPos water = open.remove();
            if (!world.isAreaLoaded(water, 2)) {
                everythingLoaded = false;
                continue;
            }
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                BlockPos next = upstream(world, water.offset(side));
                if (world.getBlockState(next).getBlock() == CraftvilleCore.HOT_SPRING) {
                    return true;
                }
                if (isAqueductWater(world, next) && seen.add(next)) {
                    open.add(next);
                }
            }
        }
        return everythingLoaded ? false : null;
    }

    private static boolean isAqueductWater(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock() instanceof BlockAqueductWater;
    }

    /** Where the water at this place comes from: a step up in the channel, the far side of a screw pump, or the place itself. */
    private static BlockPos upstream(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        if (block instanceof BlockAqueduct) {
            return pos.up();
        }
        IBlockState pump = world.getBlockState(pos.down());
        return block == BWMBlocks.TEMP_LIQUID_SOURCE && pump.getBlock() == BWMBlocks.PUMP ? pos.down().offset(pump.getValue(DirUtils.HORIZONTAL)) : pos;
    }
}
