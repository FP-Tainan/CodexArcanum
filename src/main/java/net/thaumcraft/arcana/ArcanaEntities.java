package net.thaumcraft.arcana;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.thaumcraft.Thaumcraft;

/**
 * Os bichos do Ars Arcana — que, por enquanto, é um só e nem é bicho.
 *
 * <p>O Projétil do Ars Magica 2 é uma entidade e não uma partícula, porque ele <b>leva o feitiço dentro de
 * si</b>: quem bate nele não recebe um dano decidido no momento do disparo, recebe a frase inteira rodando
 * no ponto da batida.
 */
public final class ArcanaEntities {
    /**
     * O <b>feitiço voando</b>: a {@code EntitySpellProjectile}.
     *
     * <p>Um quarto de bloco de lado, como no original, e alcance de vista de sessenta e quatro blocos — que é o
     * que o {@code isInRangeToRenderDist} do original dá para uma caixa deste tamanho.
     */
    public static final EntityType<SpellProjectileEntity> SPELL_PROJECTILE = register("spell_projectile",
            EntityType.Builder.<SpellProjectileEntity>of(SpellProjectileEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(1));

    /**
     * A <b>área que fica</b>: a {@code EntitySpellEffect}.
     *
     * <p>Ela não se vê e não se toca: é um ponto invisível que corre o feitiço em quem estiver dentro do raio
     * dela. A Zona, a Parede e a Onda são todas ela, com um feitio diferente.
     */
    public static final EntityType<SpellEffectEntity> SPELL_EFFECT = register("spell_effect",
            EntityType.Builder.<SpellEffectEntity>of(SpellEffectEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(8)
                    .updateInterval(20));

    /**
     * A <b>Estrela Cadente</b>: a {@code EntityThrownRock} no feitio de estrela.
     *
     * <p>Ela cai do teto do mundo e <b>não se vê</b> — o desenhista do original pergunta se é uma estrela e,
     * se for, não desenha nada. O que se vê é o rastro de brasas, e por isso ela precisa de alcance de vista
     * largo: quem está longe tem de ver a estrela chegar.
     */
    public static final EntityType<ShootingStarEntity> SHOOTING_STAR = register("shooting_star",
            EntityType.Builder.<ShootingStarEntity>of(ShootingStarEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(16)
                    .updateInterval(1));

    /** A Fenda aberta: o depósito do jogador, por um minuto. */
    public static final EntityType<RiftStorageEntity> RIFT_STORAGE = register("rift_storage",
            EntityType.Builder.<RiftStorageEntity>of(RiftStorageEntity::new, MobCategory.MISC)
                    .sized(1.5f, 1.5f)
                    .clientTrackingRange(8)
                    .updateInterval(20));

    /** O <b>Flicker</b>: meio bloco, uma criatura do ar à toa, como o morcego. */
    public static final EntityType<net.thaumcraft.arcana.flicker.FlickerEntity> FLICKER = register("flicker",
            EntityType.Builder.<net.thaumcraft.arcana.flicker.FlickerEntity>of(
                            net.thaumcraft.arcana.flicker.FlickerEntity::new, MobCategory.AMBIENT)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(8));

    /** O <b>meteoro de pedra-da-lua</b>: precisa de alcance largo, quem está longe tem de o ver cair. */
    public static final EntityType<net.thaumcraft.arcana.flicker.MoonstoneMeteorEntity> MOONSTONE_METEOR = register("moonstone_meteor",
            EntityType.Builder.<net.thaumcraft.arcana.flicker.MoonstoneMeteorEntity>of(
                            net.thaumcraft.arcana.flicker.MoonstoneMeteorEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(16)
                    .updateInterval(1));

    // ------------------------------------------------------------------ os bichos do mundo (fatia 17)

    /** A <b>Dríade</b>: a moça da mata, que foge de quem bate. */
    public static final EntityType<net.thaumcraft.arcana.mob.DryadEntity> DRYAD = register("dryad",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.DryadEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.DryadEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /** O <b>Darkling</b>: meio bloco de Inferno, em bando. */
    public static final EntityType<net.thaumcraft.arcana.mob.DarklingEntity> DARKLING = register("darkling",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.DarklingEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.DarklingEntity::attributes))
                    .sized(0.5f, 0.5f).eyeHeight(0.4f).clientTrackingRange(8));

    /** O <b>Elemental de Terra</b>. */
    public static final EntityType<net.thaumcraft.arcana.mob.EarthElementalEntity> EARTH_ELEMENTAL = register("earth_elemental",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.EarthElementalEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.EarthElementalEntity::attributes))
                    .sized(1.0f, 2.0f).eyeHeight(1.7f).clientTrackingRange(8));

    /** O <b>Elemental de Fogo</b>, que não queima. */
    public static final EntityType<net.thaumcraft.arcana.mob.FireElementalEntity> FIRE_ELEMENTAL = register("fire_elemental",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.FireElementalEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.FireElementalEntity::attributes))
                    .sized(1.0f, 2.0f).eyeHeight(1.7f).fireImmune().clientTrackingRange(8));

    /** O <b>Elemental de Água</b>. */
    public static final EntityType<net.thaumcraft.arcana.mob.WaterElementalEntity> WATER_ELEMENTAL = register("water_elemental",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.WaterElementalEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.WaterElementalEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /** O <b>Elemental de Mana</b>, de dois blocos e meio. */
    public static final EntityType<net.thaumcraft.arcana.mob.ManaElementalEntity> MANA_ELEMENTAL = register("mana_elemental",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.ManaElementalEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.ManaElementalEntity::attributes))
                    .sized(0.8f, 2.5f).eyeHeight(2.125f).clientTrackingRange(8));

    /** O <b>Creeper de Mana</b>. */
    public static final EntityType<net.thaumcraft.arcana.mob.ManaCreeperEntity> MANA_CREEPER = register("mana_creeper",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.ManaCreeperEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.minecraft.world.entity.monster.Creeper::createAttributes))
                    .sized(0.6f, 1.7f).clientTrackingRange(8));

    /** O <b>Vórtice de Mana</b> que o Creeper de Mana deixa. */
    public static final EntityType<net.thaumcraft.arcana.mob.ManaVortexEntity> MANA_VORTEX = register("mana_vortex",
            EntityType.Builder.<net.thaumcraft.arcana.mob.ManaVortexEntity>of(
                            net.thaumcraft.arcana.mob.ManaVortexEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f)
                    .clientTrackingRange(8)
                    .updateInterval(2));

    /** O <b>Mago da Luz</b>, que entra no bando de quem sabe o Bando de Magos. */
    public static final EntityType<net.thaumcraft.arcana.mob.LightMageEntity> LIGHT_MAGE = register("light_mage",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.LightMageEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.LightMageEntity::attributes))
                    .sized(1.0f, 2.0f).eyeHeight(1.7f).clientTrackingRange(8));

    /** O <b>Mago das Trevas</b>. */
    public static final EntityType<net.thaumcraft.arcana.mob.DarkMageEntity> DARK_MAGE = register("dark_mage",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.DarkMageEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.DarkMageEntity::attributes))
                    .sized(1.0f, 2.0f).eyeHeight(1.7f).clientTrackingRange(8));

    /** A <b>Hécate</b>. */
    public static final EntityType<net.thaumcraft.arcana.mob.HecateEntity> HECATE = register("hecate",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.HecateEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.HecateEntity::attributes))
                    .sized(1.0f, 1.5f).clientTrackingRange(8));

    /** A <b>galinha de batalha</b>, que a Invocação chama. */
    public static final EntityType<net.thaumcraft.arcana.mob.BattleChickenEntity> BATTLE_CHICKEN = register("battle_chicken",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.BattleChickenEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.BattleChickenEntity::attributes))
                    .sized(0.6f, 0.7f).clientTrackingRange(10));

    /** A <b>vaca do inferno</b>, que a Invocação chama. */
    public static final EntityType<net.thaumcraft.arcana.mob.HellCowEntity> HELL_COW = register("hell_cow",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.HellCowEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.HellCowEntity::attributes))
                    .sized(1.0f, 2.5f).eyeHeight(2.125f).clientTrackingRange(10));

    /** O <b>Aldeão Mago</b>. */
    public static final EntityType<net.thaumcraft.arcana.mob.MageVillagerEntity> MAGE_VILLAGER = register("mage_villager",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.mob.MageVillagerEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.mob.MageVillagerEntity::attributes))
                    .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10));

    /** O <b>Guardião da Terra</b>, o colosso de pedra. */
    public static final EntityType<net.thaumcraft.arcana.boss.EarthGuardianEntity> EARTH_GUARDIAN = register("earth_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.EarthGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.EarthGuardianEntity::attributes))
                    .sized(1.5f, 3.5f).clientTrackingRange(10));

    /** O <b>Guardião da Água</b>, e as cópias que ele faz de si. */
    public static final EntityType<net.thaumcraft.arcana.boss.WaterGuardianEntity> WATER_GUARDIAN = register("water_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.WaterGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.WaterGuardianEntity::attributes))
                    .sized(1.0f, 2.0f).clientTrackingRange(10));

    /** A pedra que o Guardião da Terra atira. */
    public static final EntityType<net.thaumcraft.arcana.boss.ThrownRockEntity> THROWN_ROCK = register("thrown_rock",
            EntityType.Builder.<net.thaumcraft.arcana.boss.ThrownRockEntity>of(
                            net.thaumcraft.arcana.boss.ThrownRockEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(1));

    /** A onda de choque da Pancada. */
    public static final EntityType<net.thaumcraft.arcana.boss.ShockwaveEntity> SHOCKWAVE = register("shockwave",
            EntityType.Builder.<net.thaumcraft.arcana.boss.ShockwaveEntity>of(
                            net.thaumcraft.arcana.boss.ShockwaveEntity::new, MobCategory.MISC)
                    .sized(3.0f, 0.2f).clientTrackingRange(8).updateInterval(2));

    /** O <b>Guardião da Natureza</b>, o gigante de folhas com a foice e o escudo. */
    public static final EntityType<net.thaumcraft.arcana.boss.NatureGuardianEntity> NATURE_GUARDIAN = register("nature_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.NatureGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.NatureGuardianEntity::attributes))
                    .sized(1.65f, 4.75f).clientTrackingRange(10));

    /** O <b>Guardião do Inverno</b>, de braços soltos. */
    public static final EntityType<net.thaumcraft.arcana.boss.WinterGuardianEntity> WINTER_GUARDIAN = register("winter_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.WinterGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.WinterGuardianEntity::attributes))
                    .sized(1.25f, 3.25f).clientTrackingRange(10));

    /** O <b>Guardião do Raio</b>. */
    public static final EntityType<net.thaumcraft.arcana.boss.LightningGuardianEntity> LIGHTNING_GUARDIAN = register("lightning_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.LightningGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.LightningGuardianEntity::attributes))
                    .sized(1.75f, 3.0f).eyeHeight(2.0f).clientTrackingRange(10));

    /** A foice da Natureza no ar. */
    public static final EntityType<net.thaumcraft.arcana.boss.ThrownRelicEntity> THROWN_SICKLE = register("thrown_sickle",
            EntityType.Builder.<net.thaumcraft.arcana.boss.ThrownRelicEntity>of(
                            net.thaumcraft.arcana.boss.ThrownRelicEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(1));

    /** O braço do Inverno no ar. */
    public static final EntityType<net.thaumcraft.arcana.boss.ThrownRelicEntity> WINTER_ARM = register("winter_arm",
            EntityType.Builder.<net.thaumcraft.arcana.boss.ThrownRelicEntity>of(
                            net.thaumcraft.arcana.boss.ThrownRelicEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(1));

    // fatia 21: os Guardiões do Fogo, do Ar e do Arcano, o redemoinho e o Trenó do Ar
    public static final EntityType<net.thaumcraft.arcana.boss.FireGuardianEntity> FIRE_GUARDIAN = register("fire_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.FireGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.FireGuardianEntity::attributes))
                    .sized(1.0f, 4.0f).fireImmune().clientTrackingRange(10));

    public static final EntityType<net.thaumcraft.arcana.boss.AirGuardianEntity> AIR_GUARDIAN = register("air_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.AirGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.AirGuardianEntity::attributes))
                    .sized(0.6f, 2.5f).clientTrackingRange(10));

    public static final EntityType<net.thaumcraft.arcana.boss.ArcaneGuardianEntity> ARCANE_GUARDIAN = register("arcane_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.ArcaneGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.ArcaneGuardianEntity::attributes))
                    .sized(1.0f, 3.0f).clientTrackingRange(10));

    public static final EntityType<net.thaumcraft.arcana.boss.WhirlwindEntity> WHIRLWIND = register("whirlwind",
            EntityType.Builder.<net.thaumcraft.arcana.boss.WhirlwindEntity>of(
                            net.thaumcraft.arcana.boss.WhirlwindEntity::new, MobCategory.MISC)
                    .sized(0.8f, 1.8f).clientTrackingRange(8).updateInterval(2));

    public static final EntityType<net.thaumcraft.arcana.boss.AirSledEntity> AIR_SLED = register("air_sled",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.AirSledEntity::new, MobCategory.MISC,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.AirSledEntity::attributes))
                    .sized(0.5f, 1.0f).clientTrackingRange(10));

    public static final EntityType<net.thaumcraft.arcana.boss.LifeGuardianEntity> LIFE_GUARDIAN = register("life_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.LifeGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.LifeGuardianEntity::attributes))
                    .sized(1.0f, 2.0f).eyeHeight(1.5f).clientTrackingRange(10));

    public static final EntityType<net.thaumcraft.arcana.boss.EnderGuardianEntity> ENDER_GUARDIAN = register("ender_guardian",
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(
                            net.thaumcraft.arcana.boss.EnderGuardianEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.arcana.boss.EnderGuardianEntity::attributes))
                    .sized(1.0f, 3.0f).eyeHeight(2.5f).clientTrackingRange(10));

    private ArcanaEntities() {
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(
            String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Thaumcraft.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    /** O <b>Ajudante das Sombras</b> da Aura do Outro Mundo. */
    public static final EntityType<net.thaumcraft.arcana.altar.ShadowHelperEntity> SHADOW_HELPER = register("shadow_helper",
            EntityType.Builder.<net.thaumcraft.arcana.altar.ShadowHelperEntity>of(
                    net.thaumcraft.arcana.altar.ShadowHelperEntity::new, net.minecraft.world.entity.MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(8));

    /** Sem uso fora do porte: obriga a classe a ser carregada, e com ela o Projétil a se registrar. */
    public static void init() {
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(SHADOW_HELPER,
                net.thaumcraft.arcana.altar.ShadowHelperEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(FLICKER,
                net.thaumcraft.arcana.flicker.FlickerEntity.attributes());
        net.thaumcraft.arcana.mob.ArcanaMobs.init();
    }
}
