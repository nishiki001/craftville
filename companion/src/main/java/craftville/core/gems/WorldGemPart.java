package craftville.core.gems;

import craftville.core.Tags;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.silentchaos512.gems.api.lib.EnumMaterialTier;
import net.silentchaos512.gems.api.lib.IPartPosition;
import net.silentchaos512.gems.api.lib.ToolPartPosition;
import net.silentchaos512.gems.api.tool.part.ToolPartMain;
import net.silentchaos512.gems.api.tool.part.ToolPartRegistry;

/** Lets Silent's Gems make its tools and armor of our gems. They look like its opal ones in our gem's colour. */
class WorldGemPart extends ToolPartMain {

    private static final String LOOK = "silentgems:opal";
    /** What Silent's Gems adds to a gem when it is supercharged. */
    private static final int LASTS_LONGER = 4, ENCHANTS_BETTER = 8, PROTECTS_BETTER = 4, SUPER_HARVEST_LEVEL = 4;
    private static final float DIGS_FASTER = 4, HITS_HARDER = 3, SWINGS_FASTER = 0.2F, CHARGES_FASTER = 1;
    private static final int ENCHANTABILITY = 14;
    private static final float SWING = 0.9F, CHARGE = 2;

    private final WorldGem gem;
    private final Realm realm;
    private final boolean supercharged;

    WorldGemPart(WorldGem gem, ItemStack stack, boolean supercharged) {
        super(Tags.MOD_ID + ":" + gem.getName() + (supercharged ? "_super" : ""), stack, gem.getOreName("gem") + (supercharged ? "Super" : ""));
        this.gem = gem;
        this.realm = gem.getRealm();
        this.supercharged = supercharged;
        this.tier = supercharged ? EnumMaterialTier.SUPER : EnumMaterialTier.REGULAR;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelResourceLocation getModel(ItemStack tool, ToolPartPosition position, int frame) {
        return ToolPartRegistry.getPart(LOOK).getModel(tool, position, frame);
    }

    @Override
    public int getColor(ItemStack tool, IPartPosition position, int frame) {
        return gem.color;
    }

    @Override
    public int getDurability() {
        return (int) (realm.durability * gem.trade.times(WorldGem.Trade.LASTING)) * (supercharged ? LASTS_LONGER : 1);
    }

    @Override
    public float getHarvestSpeed() {
        return realm.speed * gem.trade.times(WorldGem.Trade.DIGGING) + (supercharged ? DIGS_FASTER : 0);
    }

    @Override
    public int getHarvestLevel() {
        return supercharged ? SUPER_HARVEST_LEVEL : realm.harvestLevel;
    }

    @Override
    public float getMeleeDamage() {
        return realm.damage * gem.trade.times(WorldGem.Trade.FIGHTING) + (supercharged ? HITS_HARDER : 0);
    }

    @Override
    public float getMagicDamage() {
        return realm.damage * gem.trade.times(WorldGem.Trade.MAGIC) + (supercharged ? HITS_HARDER : 0);
    }

    @Override
    public int getEnchantability() {
        return (int) (ENCHANTABILITY * gem.trade.times(WorldGem.Trade.MAGIC)) + (supercharged ? ENCHANTS_BETTER : 0);
    }

    @Override
    public float getMeleeSpeed() {
        return SWING * gem.trade.times(WorldGem.Trade.SPEED) + (supercharged ? SWINGS_FASTER : 0);
    }

    @Override
    public float getChargeSpeed() {
        return CHARGE * gem.trade.times(WorldGem.Trade.SPEED) + (supercharged ? CHARGES_FASTER : 0);
    }

    @Override
    public float getProtection() {
        return realm.protection * (gem.trade == WorldGem.Trade.ARMOR ? 1.2F : 1) + (supercharged ? PROTECTS_BETTER : 0);
    }
}
