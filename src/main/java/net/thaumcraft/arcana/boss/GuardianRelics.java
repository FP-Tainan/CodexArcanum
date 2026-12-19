package net.thaumcraft.arcana.boss;

import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;

/**
 * As <b>relíquias</b> que os Guardiões deixam: o que cada uma é e o que faz.
 *
 * <p>Todas saem com <b>Alma Presa</b>, numa chance de três em dez, e são do material {@code UNIQUE} do original:
 * duzentos de durabilidade. As que se vestem não se desenham como folha de armadura: cada uma tem o seu modelo,
 * feito com a pele do próprio Guardião.
 */
public final class GuardianRelics {
    private GuardianRelics() {
    }

    private static ResourceKey<EquipmentAsset> asset(String nome) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id(nome));
    }

    private static TagKey<Item> conserto(String nome) {
        return TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_" + nome));
    }

    /**
     * A <b>Armadura da Terra</b>: o peitoral com as ombreiras e os braços de pedra do Guardião. Mostra dezesseis
     * de armadura, que é o que o original punha na barra; a encantabilidade zero do original vira um.
     */
    public static final ArmorMaterial EARTH_ARMOR = new ArmorMaterial(200, Map.of(ArmorType.CHESTPLATE, 16), 1,
            SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f, conserto("earth_guardian_armor"), asset("earth_guardian_armor"));

    /** Os <b>Orbes d'Água</b>: vestem-se como calças, não protegem nada e giram em volta da cintura. */
    public static final ArmorMaterial WATER_ORBS = new ArmorMaterial(200, Map.of(ArmorType.LEGGINGS, 0), 1,
            SoundEvents.ARMOR_EQUIP_GENERIC, 0.0f, 0.0f, conserto("water_guardian_orbs"), asset("water_guardian_orbs"));

    /**
     * As <b>Orelhas do Guardião do Fogo</b>: vestem-se na cabeça e não protegem nada, mas quem as usa não leva dano de
     * fogo nenhum (o {@code onEntityAttacked} do original).
     */
    public static final ArmorMaterial FIRE_EARS = new ArmorMaterial(200, Map.of(ArmorType.HELMET, 0), 1,
            SoundEvents.ARMOR_EQUIP_GOLD, 0.0f, 0.0f, conserto("fire_guardian_ears"), asset("fire_guardian_ears"));

    /** Liga o que as relíquias fazem por evento. */
    public static void init() {
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((quem, fonte, quanto) -> !fireproof(quem, fonte));
    }

    /** Fogo não pega em quem veste as Orelhas. */
    public static boolean fireproof(LivingEntity quem, DamageSource fonte) {
        return quem instanceof Player && ArcanaItems.FIRE_GUARDIAN_EARS != null && wears(quem, ArcanaItems.FIRE_GUARDIAN_EARS, EquipmentSlot.HEAD)
                && (fonte.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || fonte.is(net.thaumcraft.arcana.ArcanaDamage.FIRE));
    }

    /**
     * O <b>Grimório Arcano</b> na mão: o feitiço custa três quartos da mana e quatro décimos do desgaste (o
     * {@code onManaCost} do original).
     */
    public static boolean holdsSpellbook(LivingEntity quem) {
        return ArcanaItems.ARCANE_SPELLBOOK != null
                && (quem.getMainHandItem().is(ArcanaItems.ARCANE_SPELLBOOK) || quem.getOffhandItem().is(ArcanaItems.ARCANE_SPELLBOOK));
    }

    public static boolean wears(LivingEntity quem, Item qual, EquipmentSlot onde) {
        ItemStack coisa = quem.getItemBySlot(onde);
        return !coisa.isEmpty() && coisa.is(qual);
    }

    /**
     * O soco de pedra: quem veste a Armadura da Terra e bate de mão vazia fere quatro a mais e arremessa o
     * alvo para longe (três blocos por batida correndo, dois andando). O {@code onEntityHurt} do original.
     */
    public static float hurt(LivingEntity levou, DamageSource fonte, float dano) {
        if (!(fonte.getDirectEntity() instanceof Player bateu) || !(levou.level() instanceof ServerLevel level)) return dano;
        if (ArcanaItems.EARTH_GUARDIAN_ARMOR == null || !wears(bateu, ArcanaItems.EARTH_GUARDIAN_ARMOR, EquipmentSlot.CHEST)
                || !bateu.getMainHandItem().isEmpty()) {
            return dano;
        }
        double ângulo = Math.atan2(levou.getZ() - bateu.getZ(), levou.getX() - bateu.getX());
        double rapidez = bateu.isSprinting() ? 3.0 : 2.0;
        double sobe = bateu.isSprinting() ? 0.5 : 0.325;
        levou.push(rapidez * Math.cos(ângulo), sobe, rapidez * Math.sin(ângulo));
        levou.needsSync = true;
        level.playSound(null, levou.getX(), levou.getY(), levou.getZ(), ArcanaMobSounds.EARTH_ARMOR_PUNCH, SoundSource.PLAYERS,
                0.4f, level.getRandom().nextFloat() * 0.1f + 0.9f);
        return dano + 4.0f;
    }

    /**
     * Os Orbes na água: Respiração Aquática do Ars Magica renovada sempre que falta pouco, e a correnteza deixa
     * de levar quem os veste (essa parte está em {@link #ignoresCurrents}).
     */
    public static void tick(Player quem) {
        if (ArcanaItems.WATER_GUARDIAN_ORBS == null || !quem.isInWater() || !wears(quem, ArcanaItems.WATER_GUARDIAN_ORBS, EquipmentSlot.LEGS)) return;
        MobEffectInstance tem = quem.getEffect(ArcanaEffects.WATER_BREATHING);
        if (tem == null || tem.getDuration() <= 200) quem.addEffect(new MobEffectInstance(ArcanaEffects.WATER_BREATHING, 400, 2));
    }

    /** O {@code applyReverseWaterMovement}: com os Orbes, a água em movimento não empurra quem está nela. */
    public static boolean ignoresCurrents(Player quem) {
        return ArcanaItems.WATER_GUARDIAN_ORBS != null && wears(quem, ArcanaItems.WATER_GUARDIAN_ORBS, EquipmentSlot.LEGS);
    }
}
