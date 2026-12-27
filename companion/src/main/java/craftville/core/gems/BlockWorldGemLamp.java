package craftville.core.gems;

import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** A redstone lamp of gems. The inverted one shines until redstone puts it out. */
public class BlockWorldGemLamp extends BlockWorldGem {

    public static final PropertyBool LIT = PropertyBool.create("lit");
    private static final int LIT_META = 8, DELAY = 4;

    BlockWorldGemLamp(GemKind kind, Realm realm) {
        super(kind, realm);
        setDefaultState(getDefaultState().withProperty(LIT, false));
    }

    private boolean shines(World world, BlockPos pos) {
        return world.isBlockPowered(pos) != (kind == GemKind.INVERTED_LAMP);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, GEM, LIT);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return super.getStateFromMeta(meta & LIT_META - 1).withProperty(LIT, (meta & LIT_META) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return super.getMetaFromState(state) | (state.getValue(LIT) ? LIT_META : 0);
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float x, float y, float z, int meta, EntityLivingBase placer, EnumHand hand) {
        return getStateFromMeta(meta).withProperty(LIT, shines(world, pos));
    }

    /** On at once and off a little later, as vanilla's lamp, so that a quick pulse does not flicker. */
    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (!world.isRemote && state.getValue(LIT) != shines(world, pos)) {
            if (state.getValue(LIT)) {
                world.scheduleUpdate(pos, this, DELAY);
            } else {
                world.setBlockState(pos, state.withProperty(LIT, true), 2);
            }
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && state.getValue(LIT) && !shines(world, pos)) {
            world.setBlockState(pos, state.withProperty(LIT, false), 2);
        }
    }
}
