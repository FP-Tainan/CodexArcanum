package net.thaumcraft.arcana.armor;

import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * As imbuições de armadura: o {@code ImbuementRegistry} e os dezessete {@code IArmorImbuement} do original.
 *
 * <p>São <b>quatro níveis</b>, e cada peça leva <b>uma de cada</b>, na ordem: só se escolhe a do segundo
 * depois da do primeiro. Cada nível custa níveis de experiência <b>da própria peça</b> — 30, 42, 54 e 66 —, e a
 * peça junta essa experiência apanhando e matando.
 *
 * <p>O nome de cada uma é o do original, que também é o que se guarda na peça.
 */
public enum Imbuement {
    // primeiro nível: as que só mexem num número, ou que outra coisa pergunta se a peça tem
    MANA_REGEN("mn_reg", 0, 0, 0, true, All.ALL),
    BURNOUT_REDUCTION("bn_red", 0, 1, 0, true, All.ALL),
    SOULBOUND("soulbnd", 0, 31, 0, true, All.ALL),
    FLICKER_LURE("fl_lure", 0, 3, 0, true, EquipmentSlot.CHEST),
    PINPOINT_ORES("pp_ore", 0, 16, 0, true, EquipmentSlot.HEAD),
    MAGITECH_GOGGLES("mg_gog", 0, 17, 0, true, EquipmentSlot.HEAD),
    STEP_ASSIST("step_up", 0, 21, 0, true, EquipmentSlot.LEGS),
    RUN_SPEED("run_spd", 0, 26, 0, true, EquipmentSlot.FEET),
    // segundo e terceiro: as resistências
    RESIST_PHYSICAL("dr_phy", 1, 4, 0, true, All.ALL),
    RESIST_DROWN("dr_drn", 1, 5, 0, true, All.ALL),
    RESIST_FALL("dr_fall", 1, 6, 0, true, All.ALL),
    RESIST_EXPLOSION("dr_exp", 1, 7, 0, true, All.ALL),
    RESIST_FIRE("dr_fire", 2, 8, 0, true, All.ALL),
    RESIST_FROST("dr_frst", 2, 9, 0, true, All.ALL),
    RESIST_MAGIC("dr_mage", 2, 10, 0, true, All.ALL),
    RESIST_LIGHTNING("dr_litn", 2, 11, 0, true, All.ALL),
    // quarto: as que fazem coisas
    DISPELLING("dispel", 3, 25, 600, false, EquipmentSlot.LEGS),
    FALL_PROTECTION("fallprot", 3, 27, 900, false, EquipmentSlot.FEET),
    FIRE_PROTECTION("fireprot", 3, 22, 900, true, EquipmentSlot.LEGS),
    FREEDOM("freedom", 3, 29, 0, true, EquipmentSlot.FEET),
    HEALING("healing", 3, 13, 6400, false, EquipmentSlot.CHEST),
    HUNGER_BOOST("hungerup", 3, 20, 0, true, EquipmentSlot.HEAD),
    JUMP_BOOST("highjump", 3, 24, 0, true, EquipmentSlot.LEGS),
    LIFE_SAVING("lifesave", 3, 12, 8000, false, EquipmentSlot.CHEST),
    LIGHTSTEP("lightstep", 3, 30, 0, true, EquipmentSlot.FEET),
    MINING_SPEED("minespd", 3, 18, 0, true, EquipmentSlot.HEAD),
    RECOIL("recoil", 3, 14, 0, true, EquipmentSlot.CHEST),
    SWIM_SPEED("swimspd", 3, 23, 0, true, EquipmentSlot.LEGS),
    WATER_BREATHING("wtrbrth", 3, 19, 4000, false, EquipmentSlot.HEAD),
    WATER_WALKING("wtrwalk", 3, 28, 0, true, EquipmentSlot.FEET),
    MAGIC_XP("mg_xp", 3, 15, 0, true, EquipmentSlot.CHEST),
    THAUMIC_VISION("tc_nrv", 3, 2, 0, true, EquipmentSlot.HEAD);

    /** Os níveis. */
    public static final int TIERS = 4;

    private final String id;
    private final int tier;
    private final int icon;
    private final int cooldown;
    private final boolean onCooldown;
    private final Set<EquipmentSlot> slots;

    Imbuement(String id, int tier, int icon, int cooldown, boolean onCooldown, EquipmentSlot... slots) {
        this.id = id;
        this.tier = tier;
        this.icon = icon;
        this.cooldown = cooldown;
        this.onCooldown = onCooldown;
        this.slots = slots.length == 0 ? EnumSet.noneOf(EquipmentSlot.class) : EnumSet.of(slots[0], slots);
    }

    /** As quatro casas, para quem vale em qualquer peça. */
    private static final class All {
        static final EquipmentSlot[] ALL = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET};
    }

    /** O nome guardado na peça, que é o do original. */
    public String id() {
        return this.id;
    }

    /** O nível, de zero a três. */
    public int tier() {
        return this.tier;
    }

    /** O lugar dela na folha de ícones, de cinco em cinco por linha. */
    public int icon() {
        return this.icon;
    }

    /** Quantas batidas a peça descansa depois de ela agir. */
    public int cooldown() {
        return this.cooldown;
    }

    /** Se ela age mesmo com a peça descansando. */
    public boolean actsOnCooldown() {
        return this.onCooldown;
    }

    /** Se ela vale numa peça daquela casa. */
    public boolean fits(EquipmentSlot casa) {
        return this.slots.contains(casa);
    }

    /** A chave do nome dela. */
    public String key() {
        return "tc.imbuement." + this.id;
    }

    /** Quantos níveis da peça ela pede: o {@code getImbueCost}, trinta e doze por nível. */
    public int cost() {
        return costOf(this.tier);
    }

    public static int costOf(int tier) {
        return 30 + tier * 12;
    }

    public static @Nullable Imbuement byId(String id) {
        for (Imbuement qual : values()) {
            if (qual.id.equals(id)) return qual;
        }
        return null;
    }

    /**
     * As daquele nível que cabem naquela casa, <b>pela ordem do nome</b>: o original as guarda num
     * {@code TreeMap}, e é nessa ordem que a mesa as mostra.
     */
    public static List<Imbuement> forTier(int tier, EquipmentSlot casa) {
        List<Imbuement> lista = new ArrayList<>();
        for (Imbuement qual : values()) {
            if (qual.tier == tier && qual.fits(casa)) lista.add(qual);
        }
        lista.sort(Comparator.comparing(Imbuement::id));
        return lista;
    }
}
