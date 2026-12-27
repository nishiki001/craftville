package craftville.core.gems;

import craftville.core.CraftvilleTab;
import craftville.core.Tags;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Locale;

/** All gems of the other worlds: plain, supercharged or in shards. */
public class ItemWorldGem extends Item {

    ItemWorldGem(String name) {
        setRegistryName(Tags.MOD_ID, name);
        setTranslationKey(Tags.MOD_ID + "." + name);
        setHasSubtypes(true);
        setCreativeTab(CraftvilleTab.TAB);
    }

    public ItemStack stack(WorldGem gem, int count) {
        return new ItemStack(this, count, gem.ordinal());
    }

    @Override
    @SuppressWarnings("deprecation")
    public String getItemStackDisplayName(ItemStack stack) {
        return net.minecraft.util.text.translation.I18n.translateToLocalFormatted(getTranslationKey() + ".name", WorldGem.byDamage(stack.getItemDamage()).getDisplayName());
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            for (WorldGem gem : WorldGem.values()) {
                if (gem.getRealm().isLoaded()) {
                    items.add(stack(gem, 1));
                }
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        WorldGem gem = WorldGem.byDamage(stack.getItemDamage());
        lines.add(I18n.format(Tags.MOD_ID + ".trade." + gem.trade.name().toLowerCase(Locale.ROOT)));
    }
}
