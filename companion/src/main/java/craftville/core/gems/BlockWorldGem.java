package craftville.core.gems;

import craftville.core.CraftvilleTab;
import craftville.core.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** One kind of block, in the six gems of one world. */
public class BlockWorldGem extends Block {

    public static final PropertyInteger GEM = PropertyInteger.create("gem", 0, Realm.GEMS - 1);

    final GemKind kind;
    final Realm realm;

    BlockWorldGem(GemKind kind, Realm realm) {
        super(kind.material);
        this.kind = kind;
        this.realm = realm;
        setRegistryName(Tags.MOD_ID, kind.getName() + "_" + realm.getName());
        setTranslationKey(Tags.MOD_ID + "." + kind.getName());
        setHardness(kind.hardness);
        setResistance(kind.resistance);
        setSoundType(kind.sound);
        if (kind.harvestLevel >= 0) {
            setHarvestLevel("pickaxe", kind.harvestLevel);
        }
        setCreativeTab(CraftvilleTab.TAB);
    }

    ItemBlock createItem() {
        ItemBlock item = new ItemBlock(this) {
            @Override
            public int getMetadata(int damage) {
                return damage;
            }

            @Override
            @SuppressWarnings("deprecation")
            public String getItemStackDisplayName(ItemStack stack) {
                return I18n.translateToLocalFormatted(getTranslationKey() + ".name", getGem(stack.getItemDamage()).getDisplayName());
            }
        };
        item.setHasSubtypes(true).setRegistryName(getRegistryName());
        return item;
    }

    WorldGem getGem(int number) {
        return WorldGem.of(realm, MathHelper.clamp(number, 0, Realm.GEMS - 1));
    }

    public WorldGem getGem(IBlockState state) {
        return getGem(state.getValue(GEM));
    }

    public GemKind getKind() {
        return kind;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, GEM);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(GEM, MathHelper.clamp(meta, 0, Realm.GEMS - 1));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(GEM);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return state.getValue(GEM);
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        for (int number = 0; number < Realm.GEMS; number++) {
            items.add(new ItemStack(this, 1, number));
        }
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(this, 1, state.getValue(GEM));
    }

    @Override
    public boolean isBeaconBase(IBlockAccess world, BlockPos pos, BlockPos beacon) {
        return kind == GemKind.BLOCK || kind == GemKind.SUPER_BLOCK;
    }

    @Override
    public boolean canEntityDestroy(IBlockState state, IBlockAccess world, BlockPos pos, Entity entity) {
        return kind == GemKind.SUPER_BLOCK ? entity instanceof EntityPlayer : super.canEntityDestroy(state, world, pos, entity);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        // Block asks this in its constructor, before there is a kind.
        return kind != GemKind.GLASS;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return kind != GemKind.GLASS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return kind == GemKind.GLASS ? BlockRenderLayer.TRANSLUCENT : kind == GemKind.ORE ? BlockRenderLayer.CUTOUT_MIPPED : BlockRenderLayer.SOLID;
    }

    /** No panes between two blocks of the same glass. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return (kind != GemKind.GLASS || world.getBlockState(pos.offset(side)) != state) && super.shouldSideBeRendered(state, world, pos, side);
    }
}
