package craftville.core.water;

import craftville.core.CraftvilleCore;
import net.minecraft.block.BlockColored;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/** Puts at most one hot spring into every square of the Overworld's map, on open and nearly level ground. */
public class SpringGenerator implements IWorldGenerator {

    /** The side of a square in chunks. About one in three has a good place, plains more often and mountains hardly ever. */
    private static final int SQUARE = 6;
    private static final int TRIES = 6, POOL = 2, RIM = 4, STEEPEST = 3, HEADROOM = 4;
    private static final EnumDyeColor[] CRUST = {EnumDyeColor.WHITE, EnumDyeColor.WHITE, EnumDyeColor.YELLOW, EnumDyeColor.ORANGE};

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator generator, IChunkProvider provider) {
        if (world.provider.getDimension() == 0 && isChosen(world.getSeed(), chunkX, chunkZ)) {
            for (int n = 0; n < TRIES; n++) {
                // Decoration may touch the 16 blocks around the corner between this chunk and the next ones.
                int x = (chunkX << 4) + 8 + RIM + random.nextInt(16 - 2 * RIM), z = (chunkZ << 4) + 8 + RIM + random.nextInt(16 - 2 * RIM);
                if (build(world, x, z, random)) {
                    return;
                }
            }
        }
    }

    /** The world's seed picks one chunk of every square. */
    static boolean isChosen(long seed, int chunkX, int chunkZ) {
        int squareX = Math.floorDiv(chunkX, SQUARE), squareZ = Math.floorDiv(chunkZ, SQUARE);
        Random random = new Random(seed ^ squareX * 341873128712L ^ squareZ * 132897987541L);
        return new ChunkPos(squareX * SQUARE + random.nextInt(SQUARE), squareZ * SQUARE + random.nextInt(SQUARE)).equals(new ChunkPos(chunkX, chunkZ));
    }

    /** Builds a spring around the column if the ground allows it. */
    public static boolean build(World world, int x, int z, Random random) {
        int lowest = 255, highest = 0;
        for (BlockPos column : BlockPos.getAllInBox(x - RIM, 0, z - RIM, x + RIM, 0, z + RIM)) {
            if (isInside(column, x, z)) {
                BlockPos ground = world.getTopSolidOrLiquidBlock(column).down();
                IBlockState state = world.getBlockState(ground);
                if (state.getMaterial().isLiquid() || !state.isFullCube()) {
                    return false;
                }
                lowest = Math.min(lowest, ground.getY());
                highest = Math.max(highest, ground.getY());
            }
        }
        BlockPos center = new BlockPos(x, highest, z);
        if (highest - lowest > STEEPEST || BiomeDictionary.hasType(world.getBiome(center), BiomeDictionary.Type.WATER)) {
            return false;
        }
        for (BlockPos column : BlockPos.getAllInBox(x - RIM, highest, z - RIM, x + RIM, highest, z + RIM)) {
            if (isInside(column, x, z)) {
                boolean pool = distance(column, x, z) <= POOL * POOL + 1;
                for (int down = highest - lowest; down > 0; down--) {
                    world.setBlockState(column.down(down), crust(random), 2);
                }
                world.setBlockState(column, pool ? CraftvilleCore.SPRING_VENT.getDefaultState() : crust(random), 2);
                boolean rim = !pool && distance(column, x, z) <= (POOL + 1) * (POOL + 1) + 1;
                world.setBlockState(column.up(), pool ? CraftvilleCore.HOT_SPRING.getDefaultState() : rim ? crust(random) : Blocks.AIR.getDefaultState(), 2);
                for (int up = 2; up <= HEADROOM; up++) {
                    world.setBlockToAir(column.up(up));
                }
            }
        }
        return true;
    }

    private static boolean isInside(BlockPos column, int x, int z) {
        return distance(column, x, z) <= RIM * RIM + 1;
    }

    private static int distance(BlockPos column, int x, int z) {
        return (column.getX() - x) * (column.getX() - x) + (column.getZ() - z) * (column.getZ() - z);
    }

    private static IBlockState crust(Random random) {
        return Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, CRUST[random.nextInt(CRUST.length)]);
    }
}
