package craftville.core.gems;

import craftville.core.Tags;
import net.minecraft.util.text.translation.I18n;
import net.silentchaos512.gems.lib.EnumGem;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

/** Six gems for each world, one for every trade. Never change their order: it is their damage value. */
public enum WorldGem {
    LIBYAN_GLASS(Trade.LASTING, 0xE8D44A), DESERT_ROSE(Trade.DIGGING, 0xD98E5F), SARD(Trade.FIGHTING, 0xA8381E),
    FAIENCE(Trade.MAGIC, 0x1FA9C9), AMAZONITE(Trade.ARMOR, 0x4FC79A), CHALCEDONY(Trade.SPEED, 0xB9C4DE),

    CELESTINE(Trade.LASTING, 0x8EC5F2), DANBURITE(Trade.DIGGING, 0xF4E08A), AERINITE(Trade.FIGHTING, 0x3D6FC4),
    ANGELITE(Trade.MAGIC, 0xB7A6EE), SERAPHINITE(Trade.ARMOR, 0x3E9A68), GOSHENITE(Trade.SPEED, 0xEAF6F4),

    LARIMAR(Trade.LASTING, 0x5FCBE6), PARAIBA(Trade.DIGGING, 0x12E0C4), FIRE_OPAL(Trade.FIGHTING, 0xFF6A1A),
    ABALONE(Trade.MAGIC, 0xC06FD0), CHRYSOCOLLA(Trade.ARMOR, 0x1C9A94), SEA_GLASS(Trade.SPEED, 0xA4EBB4),

    LABRADORITE(Trade.LASTING, 0x4C82B8), BENITOITE(Trade.DIGGING, 0x2E4FF0), NUUMMITE(Trade.FIGHTING, 0x5A4632),
    CHAROITE(Trade.MAGIC, 0x9A3FE0), ASTROPHYLLITE(Trade.ARMOR, 0xC48A2C), SUGILITE(Trade.SPEED, 0xD43A9C),

    LONSDALEITE(Trade.LASTING, 0xF6F0DA), MOISSANITE(Trade.DIGGING, 0xB4FFE9), PALLASITE(Trade.FIGHTING, 0xC6D83A),
    TRANQUILLITYITE(Trade.MAGIC, 0xC2502E), ARMALCOLITE(Trade.ARMOR, 0x7C8496), HIBONITE(Trade.SPEED, 0x3AA0FF);

    /** What a gem is better at than the others of its world. */
    enum Trade {
        LASTING, DIGGING, FIGHTING, MAGIC, ARMOR, SPEED;

        /** The best gem of a trade is half as good again as the others. */
        float times(Trade wanted) {
            return this == wanted ? 1.5F : 1;
        }
    }

    final Trade trade;
    final int color;

    WorldGem(Trade trade, int color) {
        this.trade = trade;
        this.color = color;
    }

    public Realm getRealm() {
        return Realm.values()[ordinal() / Realm.GEMS];
    }

    public static WorldGem of(Realm realm, int number) {
        return values()[realm.ordinal() * Realm.GEMS + number];
    }

    static WorldGem byDamage(int damage) {
        return values()[Math.floorMod(damage, values().length)];
    }

    public int getNumber() {
        return ordinal() % Realm.GEMS;
    }

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }

    @SuppressWarnings("deprecation")
    String getDisplayName() {
        return I18n.translateToLocal("item." + Tags.MOD_ID + ".gem." + getName() + ".name");
    }

    /** The gem of Silent's Gems that looks most like this one. Its things come in the colours of its own gems only. */
    EnumGem getLookalike() {
        return Collections.min(Arrays.asList(EnumGem.values()), Comparator.comparingInt(gem -> distance(gem.getColor(), color)));
    }

    private static int distance(int one, int other) {
        int red = (one >> 16 & 255) - (other >> 16 & 255), green = (one >> 8 & 255) - (other >> 8 & 255), blue = (one & 255) - (other & 255);
        return red * red + green * green + blue * blue;
    }

    /** As Silent's Gems names its own, such as gemBlackDiamond. */
    String getOreName(String prefix) {
        StringBuilder name = new StringBuilder(prefix);
        for (String word : getName().split("_")) {
            name.append(Character.toUpperCase(word.charAt(0))).append(word, 1, word.length());
        }
        return name.toString();
    }
}
