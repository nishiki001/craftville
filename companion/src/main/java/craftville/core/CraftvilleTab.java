package craftville.core;

import craftville.core.farming.SpecialFarm;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Everything this mod adds, on a page of its own. */
public final class CraftvilleTab extends CreativeTabs {

    public static final CraftvilleTab TAB = new CraftvilleTab();

    private CraftvilleTab() {
        super(Tags.MOD_ID);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ItemStack createIcon() {
        return new ItemStack(CraftvilleCore.TUBE, 1, SpecialFarm.SPIRIT.ordinal());
    }
}
