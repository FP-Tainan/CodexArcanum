package net.thaumcraft.arcana.armor;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.Mana;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * As armaduras do Ars Magica 2: o {@code AMArmor}, o {@code ArsMagicaArmorMaterial} e o {@code ArmorHelper}.
 *
 * <p>São dois conjuntos e uma peça solta. O <b>de mago</b> é de lã e couro, protege pouco e ajuda muito a
 * magia; o <b>de mago guerreiro</b> é de obsidiana, protege como diamante e ajuda pouco. Os <b>Óculos
 * Magitécnicos</b> são a peça solta: mostram a energia das máquinas.
 *
 * <p>Toda peça destas <b>se conserta com mana</b>: a cada batida em que está gasta, come um tanto da mana de quem
 * a veste e guarda um tanto de conserto, e quando o guardado passa de um, a peça volta um ponto. Com o conjunto
 * inteiro, custa um quarto a menos.
 *
 * <p>E o conjunto inteiro dá mais: a mana enche mais depressa, os feitiços ferem mais e duram mais.
 */
public final class MageArmor {
    /** Os conjuntos, com as contas do {@code ArsMagicaArmorMaterial}. */
    public enum Set {
        MAGE(0.055588625f, 0.06670635f, 0.8f, 1.05f, 1.25f),
        BATTLEMAGE(0.31034124f, 0.2464095f, 0.95f, 1.025f, 1.1f),
        /** O dos Óculos: o {@code UNIQUE}, que não forma conjunto com nada. */
        UNIQUE(0.31034124f, 0.2464095f, 1.0f, 1.0f, 1.0f);

        /** Quanta mana uma peça gasta por batida para se consertar. */
        public final float infusionCost;
        /** Quanto de conserto uma peça guarda por batida. */
        public final float infusionRepair;
        /** Por quanto o conjunto inteiro multiplica o tempo de encher a mana. */
        public final float regen;
        /** Por quanto o conjunto inteiro multiplica o dano dos feitiços. */
        public final float damage;
        /** Por quanto o conjunto inteiro multiplica a duração dos feitiços. */
        public final float duration;

        Set(float infusionCost, float infusionRepair, float regen, float damage, float duration) {
            this.infusionCost = infusionCost;
            this.infusionRepair = infusionRepair;
            this.regen = regen;
            this.damage = damage;
            this.duration = duration;
        }
    }

    public static final ResourceKey<EquipmentAsset> MAGE_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("mage"));
    public static final ResourceKey<EquipmentAsset> BATTLEMAGE_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("battlemage"));
    public static final ResourceKey<EquipmentAsset> MAGITECH_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("magitech"));

    /**
     * O de mago: 2, 6, 4 e 2 de proteção, durabilidade 33 e encantabilidade 15. O original herda do ouro o som e
     * o conserto na bigorna, e por isso ele se conserta com <b>ouro</b>.
     */
    public static final ArmorMaterial MAGE = new ArmorMaterial(33,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 2),
            15, SoundEvents.ARMOR_EQUIP_GOLD, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_mage_armor")), MAGE_ASSET);

    /** O de mago guerreiro: 3, 8, 6 e 3, durabilidade 48 e encantabilidade 10. Herda do ferro. */
    public static final ArmorMaterial BATTLEMAGE = new ArmorMaterial(48,
            Map.of(ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 8, ArmorType.LEGGINGS, 6, ArmorType.BOOTS, 3),
            10, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_battlemage_armor")), BATTLEMAGE_ASSET);

    /**
     * Os Óculos: dois de proteção e durabilidade 200. A encantabilidade do original é zero, que o jogo de hoje
     * não aceita; fica <b>um</b>. Herdam do pano, e se consertam com couro.
     */
    public static final ArmorMaterial MAGITECH = new ArmorMaterial(200,
            Map.of(ArmorType.HELMET, 2), 1, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_magitech_goggles")), MAGITECH_ASSET);

    private static final Map<Item, Set> SETS = new HashMap<>();

    /** As quatro casas do corpo, na ordem do original: das botas ao elmo. */
    public static final EquipmentSlot[] SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST,
            EquipmentSlot.HEAD};

    private MageArmor() {
    }

    /** Marca a peça como sendo daquele conjunto. */
    public static Item mark(Item peça, Set qual) {
        SETS.put(peça, qual);
        return peça;
    }

    /** De que conjunto esta peça é, ou {@code null} se ela não é do Ars Magica. */
    public static @Nullable Set of(ItemStack peça) {
        return peça.isEmpty() ? null : SETS.get(peça.getItem());
    }

    /**
     * O conjunto que a pessoa veste inteiro, ou {@code null}: o {@code getFullArsMagicaArmorSet}.
     *
     * <p>As quatro peças têm de ser do mesmo; os Óculos são um conjunto de uma peça só, e nunca o completam.
     */
    public static @Nullable Set fullSet(LivingEntity quem) {
        Set achou = null;
        for (EquipmentSlot casa : SLOTS) {
            Set este = of(quem.getItemBySlot(casa));
            if (este == null || (achou != null && achou != este)) return null;
            achou = este;
        }
        return achou == Set.UNIQUE ? null : achou;
    }

    /** Por quanto o conjunto multiplica o tempo de encher a mana. */
    public static float regenFactor(LivingEntity quem) {
        Set qual = fullSet(quem);
        return qual == null ? 1.0f : qual.regen;
    }

    /** Por quanto o conjunto multiplica o dano de um feitiço de quem o veste. */
    public static float damageFactor(LivingEntity quem) {
        Set qual = fullSet(quem);
        return qual == null ? 1.0f : qual.damage;
    }

    /** A duração de um feitiço de quem veste o conjunto: o {@code modifyDurationBasedOnArmor}. */
    public static int duration(LivingEntity quem, int batidas) {
        return (int) (batidas * durationFactor(quem));
    }

    /** Por quanto o conjunto multiplica a duração dos feitiços. */
    public static float durationFactor(LivingEntity quem) {
        Set qual = fullSet(quem);
        return qual == null ? 1.0f : qual.duration;
    }

    /** O conserto guardado de cada peça, entre uma batida e outra; some ao sair do jogo, como no original. */
    private static final java.util.WeakHashMap<ServerPlayer, float[]> GUARDADO = new java.util.WeakHashMap<>();

    /**
     * O conserto pela mana: o {@code HandleArmorInfusion}.
     *
     * <p><b>Desvio declarado.</b> O original corre a cada batida; aqui corre de vinte em vinte, cobrando e
     * guardando vinte vezes de uma vez. Dá no mesmo, e não manda a conta da mana ao cliente a toda batida.
     *
     * @param vezes quantas batidas esta conta vale
     */
    public static void repair(ServerPlayer quem, int vezes) {
        float custo = 0.0f;
        for (EquipmentSlot casa : SLOTS) {
            ItemStack peça = quem.getItemBySlot(casa);
            Set qual = of(peça);
            if (qual != null && peça.isDamaged()) custo += qual.infusionCost * vezes;
        }
        if (custo <= 0.0f) return;
        if (fullSet(quem) != null) custo *= 0.75f;

        Mana conta = Mana.of(quem);
        if (conta.mana() <= custo) return;
        Mana.set(quem, conta.withMana(conta.mana() - custo));

        float[] guardado = GUARDADO.computeIfAbsent(quem, q -> new float[4]);
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack peça = quem.getItemBySlot(SLOTS[i]);
            Set qual = of(peça);
            if (qual == null || !peça.isDamaged()) continue;
            guardado[i] += qual.infusionRepair * vezes;
            if (guardado[i] > 1.0f) {
                int volta = (int) Math.floor(guardado[i]);
                peça.setDamageValue(Math.max(0, peça.getDamageValue() - volta));
                guardado[i] -= volta;
            }
        }
    }
}
