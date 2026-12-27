package craftville.core.gems;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Map;
import java.util.Random;

/** Puts the gems into the rock of their worlds. */
public class GemGenerator implements IWorldGenerator {

    private static final int VEINS = 6, SIZE = 6;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator generator, IChunkProvider provider) {
        for (Map.Entry<Realm, BlockWorldGem> ore : WorldGems.BLOCKS.get(GemKind.ORE).entrySet()) {
            Realm realm = ore.getKey();
            if (realm.isHere(world)) {
                Block rock = realm.getRock();
                for (int vein = 0; vein < VEINS; vein++) {
                    IBlockState gem = ore.getValue().getDefaultState().withProperty(BlockWorldGem.GEM, random.nextInt(Realm.GEMS));
                    // Vanilla's generator moves the vein to where a chunk may still be decorated.
                    BlockPos pos = new BlockPos((chunkX << 4) + random.nextInt(16), realm.lowest + random.nextInt(realm.highest - realm.lowest), (chunkZ << 4) + random.nextInt(16));
                    new WorldGenMinable(gem, SIZE, state -> state != null && state.getBlock() == rock).generate(world, random, pos);
                }
            }
        }
    }
}
