package craftville.core.farming;

import craftville.core.Tags;
import forestry.core.CreativeTabForestry;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Electron tubes that program a multi-farm to be one of the {@link SpecialFarm}s. */
public class ItemFarmTube extends Item {

    public ItemFarmTube() {
        setRegistryName(Tags.MOD_ID, "electron_tube");
        setTranslationKey(Tags.MOD_ID + ".electron_tube");
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(CreativeTabForestry.tabForestry);
    }

    ItemStack get(SpecialFarm farm, int count) {
        return new ItemStack(this, count, farm.ordinal());
    }

    /** Null for an item damage no farm belongs to. */
    @Nullable
    public static SpecialFarm getFarm(ItemStack stack) {
        SpecialFarm[] farms = SpecialFarm.values();
        return stack.getMetadata() < farms.length ? farms[stack.getMetadata()] : null;
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        SpecialFarm farm = getFarm(stack);
        return farm == null ? getTranslationKey() : getTranslationKey() + "." + farm.id;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            for (SpecialFarm farm : SpecialFarm.values()) {
                if (farm.isAvailable()) {
                    items.add(get(farm, 1));
                }
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        SpecialFarm farm = getFarm(stack);
        if (farm != null) {
            tooltip.add(I18n.format(farm.getTranslationKey()));
            for (int line = 1; I18n.hasKey(farm.getTranslationKey() + ".description." + line); line++) {
                tooltip.add(TextFormatting.GRAY + I18n.format(farm.getTranslationKey() + ".description." + line));
            }
        }
    }
}
