package craftville.core.gems;

import craftville.core.CraftvilleTab;
import craftville.core.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** The gems of one world in its own rock. */
public class BlockWorldGemOre extends Block {

    public static final PropertyInteger GEM = PropertyInteger.create("gem", 0, Realm.GEMS - 1);

    private final Realm realm;

    BlockWorldGemOre(Realm realm) {
        super(Material.ROCK);
        this.realm = realm;
        setRegistryName(Tags.MOD_ID, "gem_ore_" + realm.getName());
        setTranslationKey(Tags.MOD_ID + ".gem_ore");
        setHardness(3);
        setResistance(5);
        setHarvestLevel("pickaxe", realm.harvestLevel);
        setCreativeTab(CraftvilleTab.TAB);
    }

    ItemBlock createItem() {
        ItemBlock item = new ItemBlock(this) {
            @Override
            public int getMetadata(int damage) {
                return damage;
            }

            @Override
            public String getTranslationKey(ItemStack stack) {
                return super.getTranslationKey() + "." + getGem(stack.getItemDamage()).getName();
            }
        };
        item.setHasSubtypes(true).setRegistryName(getRegistryName());
        return item;
    }

    private WorldGem getGem(int number) {
        return WorldGem.of(realm, MathHelper.clamp(number, 0, Realm.GEMS - 1));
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
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        for (int number = 0; number < Realm.GEMS; number++) {
            items.add(new ItemStack(this, 1, number));
        }
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return WorldGems.GEM;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return getGem(state.getValue(GEM)).ordinal();
    }

    /** As with vanilla's diamonds. */
    @Override
    public int quantityDroppedWithBonus(int fortune, Random random) {
        return fortune > 0 ? Math.max(1, random.nextInt(fortune + 2)) : 1;
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        return 3 + realm.ordinal() + RANDOM.nextInt(4);
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(this, 1, state.getValue(GEM));
    }

    /** The rock is one picture and the gems lie on top of it. */
    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT_MIPPED;
    }
}
