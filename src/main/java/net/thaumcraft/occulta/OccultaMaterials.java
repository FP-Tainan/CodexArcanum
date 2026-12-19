package net.thaumcraft.occulta;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.thaumcraft.Thaumcraft;

import java.util.Map;

/**
 * De que são feitas as coisas de vestir do Ars Occulta.
 *
 * <p>Por enquanto são só os <b>Abafadores</b>, e eles não são armadura: no original não protegem de nada, nem se
 * gastam — servem para tapar as orelhas e mais nada. Aqui ficam com zero de proteção e zero de tenacidade, que é
 * o mais perto que o jogo de hoje chega disso.
 *
 * <p>A durabilidade é a do original, {@code Integer.MAX_VALUE}, e não zero: <b>zero não é o mesmo que nunca se
 * gastar</b>. O jogo de hoje olha para a peça que <i>tem</i> durabilidade, seja ela qual for, e a primeira
 * pancada que o dono leva gasta um ponto dela — com zero de conta, a peça se desfaz no primeiro golpe e o grito
 * da mandrágora passava a alcançar quem trazia os abafadores. Com a conta do original, nunca se gastam.
 *
 * <p>A encantabilidade é <b>um</b>, e não zero, porque o jogo de hoje não aceita zero — o mesmo desvio que a
 * Cabeça de Isaac do Ars Mortuorum tinha (ela saiu do Codex junto com o Isaac).
 */
public final class OccultaMaterials {
    public static final ResourceKey<EquipmentAsset> EARMUFFS_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("earmuffs"));

    /** A durabilidade do original: tanta que não se gasta. A conta do elmo a multiplica, e por isso não vai ao topo. */
    public static final int NEVER_WEARS = Integer.MAX_VALUE / 16;

    public static final ArmorMaterial EARMUFFS = new ArmorMaterial(NEVER_WEARS,
            Map.of(ArmorType.HELMET, 0), 1, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_earmuffs")), EARMUFFS_ASSET);

    /**
     * A cara das roupas de caçador.
     *
     * <p>É uma só, e <b>nada dela se desenha</b>: quem desenha as roupas é o
     * {@link net.thaumcraft.occulta.client.HunterClothesRenderer}, com o modelo próprio do original. A cara
     * existe só porque o jogo pede uma a toda armadura.
     *
     * <p>E <b>não tem arquivo nenhum</b>, como a dos abafadores: o jogo não aceita uma cara com a lista
     * de camadas vazia, e uma cara que ninguém procura é mais honesta do que uma camada de mentira.
     */
    public static final ResourceKey<EquipmentAsset> HUNTER_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("hunter_clothes"));

    /** A conta de durabilidade do ferro, que é por quanto o jogo multiplica a base de cada peça. */
    public static final int IRON_WEAR = 15;

    /**
     * De que são feitas as <b>roupas de caçador</b>: o {@code ArmorMaterial.CLOTH} com a durabilidade do ferro.
     *
     * <p>É o que o original faz, letra por letra, e é a melhor piada do mod: a roupa <b>protege como couro</b> —
     * um, três, dois e um — mas <b>dura como ferro</b>. Quem caça o que a espada não mata não se protege com
     * placa: anda de casaco, e o casaco aguenta.
     *
     * <p>Elas se <b>tingem</b>, como o couro, e cada peça tem a sua cor de fábrica, que são as do original.
     */
    public static final ArmorMaterial HUNTER = new ArmorMaterial(IRON_WEAR,
            Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3,
                    ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_hunter_clothes")), HUNTER_ASSET);

    /**
     * A cara das <b>roupas de bruxa</b>.
     *
     * <p>Como as outras do ramo: existe porque o jogo pede uma a toda armadura, e não tem arquivo
     * nenhum — quem as desenha é o {@link net.thaumcraft.occulta.client.WitchClothesRenderer}, com o
     * modelo do original.
     */
    public static final ResourceKey<EquipmentAsset> WITCH_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("witch_clothes"));

    /** A conta de durabilidade do couro. */
    public static final int LEATHER_WEAR = 5;

    /**
     * De que são feitas as <b>roupas de bruxa</b>: <b>couro</b>, e nada mais.
     *
     * <p>O original escreve {@code ArmorMaterial.CLOTH} e pronto — sem a piada da durabilidade de
     * ferro que ele prega às roupas de caçador. Um chapéu de bruxa gasta-se como um chapéu de couro,
     * e é de propósito: ele não é para levar pancada, é para cozinhar com ele na cabeça.
     */
    public static final ArmorMaterial WITCH = new ArmorMaterial(LEATHER_WEAR,
            Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3,
                    ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_witch_clothes")), WITCH_ASSET);

    /**
     * A cara da <b>roupa de goblin</b>.
     *
     * <p>Como a das roupas de caçador: existe porque o jogo pede uma, e não tem arquivo nenhum — quem a
     * desenha é o {@link net.thaumcraft.occulta.client.GoblinClothesRenderer}, com o modelo do original.
     */
    public static final ResourceKey<EquipmentAsset> GOBLIN_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("goblin_clothes"));

    /** A conta de durabilidade do diamante, que é a da Fita Torcida. */
    public static final int DIAMOND_WEAR = 33;

    /**
     * De que é feita a <b>Fita Torcida</b>: a proteção do <b>ferro</b> com a durabilidade do
     * <b>diamante</b>.
     *
     * <p>É o que o original faz — {@code ArmorMaterial.IRON} com {@code DIAMOND.getDurability} — e diz o
     * que ela é: uma fita de metal que não se parte.
     */
    public static final ArmorMaterial GOBLIN_BAND = new ArmorMaterial(DIAMOND_WEAR,
            Map.of(ArmorType.HELMET, 2), 9, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_goblin_clothes")), GOBLIN_ASSET);

    /** A cara das <b>roupas da Morte</b>, desenhada pelo {@code DeathClothesRenderer}. */
    public static final ResourceKey<EquipmentAsset> DEATH_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Thaumcraft.id("deaths_clothes"));

    /**
     * De que são feitas as <b>roupas da Morte</b>: a proteção do <b>ferro</b> com a durabilidade do
     * <b>diamante</b>.
     *
     * <p>É o que o original escreve — {@code ArmorMaterial.IRON} com {@code DIAMOND.getDurability} — e é a
     * mesma piada da Fita Torcida: elas protegem como ferro e <b>não se gastam</b>.
     */
    public static final ArmorMaterial DEATH = new ArmorMaterial(DIAMOND_WEAR,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6,
                    ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            9, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_deaths_clothes")), DEATH_ASSET);


    /**
     * E de que são feitas a <b>Aljava do Mog</b> e a <b>Cinta do Gulg</b>: a proteção do <b>couro</b>
     * com a durabilidade do <b>ferro</b>.
     *
     * <p>A mesma piada das roupas de caçador: elas não protegem quase nada, e duram.
     */
    public static final ArmorMaterial GOBLIN_CLOTH = new ArmorMaterial(IRON_WEAR,
            Map.of(ArmorType.CHESTPLATE, 3, ArmorType.LEGGINGS, 2), 15,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f,
            TagKey.create(Registries.ITEM, Thaumcraft.id("repairs_goblin_clothes")), GOBLIN_ASSET);

    private OccultaMaterials() {
    }
}
