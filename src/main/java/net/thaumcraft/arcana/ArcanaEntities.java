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

    private ArcanaEntities() {
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(
            String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Thaumcraft.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    /** Sem uso fora do porte: obriga a classe a ser carregada, e com ela o Projétil a se registrar. */
    public static void init() {
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(FLICKER,
                net.thaumcraft.arcana.flicker.FlickerEntity.attributes());
    }
}
