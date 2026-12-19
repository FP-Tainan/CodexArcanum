package net.thaumcraft.arcana.mob;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.thaumcraft.arcana.ArcanaEntities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.SpellPart;

import java.util.List;

/**
 * O que os bichos do Ars Magica dividem: os feitiços prontos que eles lançam (o {@code NPCSpells}) e a mana de
 * quem tem mana — o jogador e os bichos que são {@link ManaHolder}.
 */
public final class ArcanaMobs {
    private ArcanaMobs() {
    }

    /**
     * Onde cada um nasce, com os pesos e bandos do {@code EntityManager.initializeSpawns}. Os tipos de bioma do
     * Forge viram as etiquetas comuns do Fabric.
     */
    public static void init() {
        ArcanaMobSounds.init();
        net.thaumcraft.arcana.boss.GuardianSummons.init();
        var foraCogumelo = BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(ConventionalBiomeTags.IS_MUSHROOM).negate());
        BiomeModifications.addSpawn(foraCogumelo, MobCategory.MONSTER, ArcanaEntities.MANA_ELEMENTAL, 2, 1, 1);
        BiomeModifications.addSpawn(foraCogumelo, MobCategory.MONSTER, ArcanaEntities.MANA_CREEPER, 3, 1, 1);

        var dríades = BiomeSelectors.foundInOverworld()
                .and(BiomeSelectors.tag(ConventionalBiomeTags.IS_FOREST)
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_BEACH))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_MAGICAL))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_HILL))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_JUNGLE))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_MOUNTAIN))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_PLAINS)))
                .and(BiomeSelectors.tag(ConventionalBiomeTags.IS_SNOWY)
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_ICY))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_MUSHROOM))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_WASTELAND))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_SWAMP))
                        .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_DESERT)).negate());
        BiomeModifications.addSpawn(dríades, MobCategory.CREATURE, ArcanaEntities.DRYAD, 5, 1, 2);

        var água = BiomeSelectors.tag(ConventionalBiomeTags.IS_OCEAN).or(BiomeSelectors.tag(ConventionalBiomeTags.IS_RIVER));
        BiomeModifications.addSpawn(água, MobCategory.MONSTER, ArcanaEntities.WATER_ELEMENTAL, 3, 1, 3);

        var morros = BiomeSelectors.tag(ConventionalBiomeTags.IS_HILL)
                .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_MOUNTAIN))
                .or(BiomeSelectors.tag(ConventionalBiomeTags.IS_WINDSWEPT));
        BiomeModifications.addSpawn(morros, MobCategory.MONSTER, ArcanaEntities.EARTH_ELEMENTAL, 2, 1, 2);

        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), MobCategory.MONSTER, ArcanaEntities.DARKLING, 5, 4, 8);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), MobCategory.MONSTER, ArcanaEntities.FIRE_ELEMENTAL, 2, 1, 1);

        noChão(ArcanaEntities.DRYAD, Mob::checkMobSpawnRules);
        noChão(ArcanaEntities.DARKLING, Monster::checkMonsterSpawnRules);
        noChão(ArcanaEntities.EARTH_ELEMENTAL, Monster::checkMonsterSpawnRules);
        noChão(ArcanaEntities.FIRE_ELEMENTAL, Monster::checkAnyLightMonsterSpawnRules);
        noChão(ArcanaEntities.WATER_ELEMENTAL, Monster::checkMonsterSpawnRules);
        noChão(ArcanaEntities.MANA_ELEMENTAL, Monster::checkMonsterSpawnRules);
        noChão(ArcanaEntities.MANA_CREEPER, Monster::checkMonsterSpawnRules);

        // fatia 18: os magos e a Hécate, que só aparecem a quem já tem nível (8 e 20 de média por perto)
        BiomeModifications.addSpawn(foraCogumelo, MobCategory.MONSTER, ArcanaEntities.LIGHT_MAGE, 1, 1, 3);
        BiomeModifications.addSpawn(foraCogumelo, MobCategory.MONSTER, ArcanaEntities.DARK_MAGE, 1, 1, 3);
        BiomeModifications.addSpawn(foraCogumelo, MobCategory.MONSTER, ArcanaEntities.HECATE, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), MobCategory.MONSTER, ArcanaEntities.HECATE, 4, 1, 2);
        noChão(ArcanaEntities.LIGHT_MAGE, (tipo, level, razão, onde, sorte) -> averageNearbyLevel(level, onde) >= 8
                && Monster.isDarkEnoughToSpawn(level, onde, sorte) && Mob.checkMobSpawnRules(tipo, level, razão, onde, sorte));
        noChão(ArcanaEntities.DARK_MAGE, (tipo, level, razão, onde, sorte) -> averageNearbyLevel(level, onde) >= 8
                && Monster.checkMonsterSpawnRules(tipo, level, razão, onde, sorte));
        noChão(ArcanaEntities.HECATE, (tipo, level, razão, onde, sorte) -> averageNearbyLevel(level, onde) >= 20
                && Monster.checkMonsterSpawnRules(tipo, level, razão, onde, sorte));
        noChão(ArcanaEntities.HELL_COW, Monster::checkMonsterSpawnRules);
        noChão(ArcanaEntities.BATTLE_CHICKEN, Monster::checkMonsterSpawnRules);
    }

    private static <T extends Mob> void noChão(EntityType<T> tipo, SpawnPlacements.SpawnPredicate<T> regra) {
        SpawnPlacements.register(tipo, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, regra);
    }

    /** Uma etapa só, sem modificador. */
    public static Spell spell(SpellPart.Shape forma, SpellPart.Essence... essências) {
        return new Spell(List.of(new Spell.Stage(forma, List.of(essências), List.of())));
    }

    /** O {@code fireBolt}: Projétil com Dano de Fogo e Ignição. */
    public static Spell fireBolt() {
        return spell(Shapes.PROJECTILE, Essences.FIRE_DAMAGE, Essences.IGNITION);
    }

    /** Uma etapa com modificadores. */
    public static Spell spell(SpellPart.Shape forma, List<SpellPart.Essence> essências, List<SpellPart.Modifier> modificadores) {
        return new Spell(List.of(new Spell.Stage(forma, essências, modificadores)));
    }

    /** Os seis ataques dos magos, do {@code NPCSpells}: o fraco, o normal e o forte de cada lado. */
    public enum MageSpell {
        /** Projétil com Dano Físico. */
        LIGHT_DIMINISHED,
        /** Projétil com Dano de Gelo e Lentidão. */
        LIGHT_NORMAL,
        /** Projétil com Dano Mágico e Cegueira, com Dano. */
        LIGHT_AUGMENTED,
        /** Projétil com Dano Mágico. */
        DARK_DIMINISHED,
        /** Projétil com Dano de Fogo e Ignição. */
        DARK_NORMAL,
        /** Projétil com Dano de Raio e Repulsão, com Dano. */
        DARK_AUGMENTED;

        public Spell spell() {
            return switch (this) {
                case LIGHT_DIMINISHED -> ArcanaMobs.spell(Shapes.PROJECTILE, Essences.PHYSICAL_DAMAGE);
                case LIGHT_NORMAL -> ArcanaMobs.spell(Shapes.PROJECTILE, Essences.FROST_DAMAGE, Essences.SLOW);
                case LIGHT_AUGMENTED -> ArcanaMobs.spell(Shapes.PROJECTILE, List.of(Essences.MAGIC_DAMAGE, Essences.BLIND),
                        List.of(net.thaumcraft.arcana.Modifiers.DAMAGE));
                case DARK_DIMINISHED -> ArcanaMobs.spell(Shapes.PROJECTILE, Essences.MAGIC_DAMAGE);
                case DARK_NORMAL -> fireBolt();
                case DARK_AUGMENTED -> ArcanaMobs.spell(Shapes.PROJECTILE, List.of(Essences.LIGHTNING_DAMAGE, Essences.KNOCKBACK),
                        List.of(net.thaumcraft.arcana.Modifiers.DAMAGE));
            };
        }
    }

    /** O {@code healSelf}: Si Mesmo com Cura. */
    public static Spell healSelf() {
        return spell(Shapes.SELF, Essences.HEAL);
    }

    /** O {@code arcaneBolt}: Projétil com Dano Mágico. */
    public static Spell arcaneBolt() {
        return spell(Shapes.PROJECTILE, Essences.MAGIC_DAMAGE);
    }

    /**
     * O {@code getAverageNearbyPlayerMagicLevel}: a média dos níveis de magia de quem joga a até 250 blocos, na
     * conta inteira do original (que arredonda para baixo). Sem ninguém, zero.
     */
    public static int averageNearbyLevel(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos onde) {
        int soma = 0, quantos = 0;
        for (Player gente : level.players()) {
            if (Math.abs(gente.getX() - onde.getX()) > 250.0 || Math.abs(gente.getY() - onde.getY()) > 250.0
                    || Math.abs(gente.getZ() - onde.getZ()) > 250.0) continue;
            soma += magicLevel(gente);
            quantos++;
        }
        return quantos == 0 ? 0 : soma / quantos;
    }

    /**
     * Lança o feitiço de dentro do bicho, virado para o alvo. O original lançava para onde o corpo apontava,
     * e o corpo acompanhava a cabeça; aqui o bicho se vira de vez antes de lançar.
     */
    public static SpellCast.Result cast(ServerLevel level, Mob quem, LivingEntity alvo, Spell feitiço) {
        quem.lookAt(alvo, 360.0f, 360.0f);
        quem.setYBodyRot(quem.getYRot());
        return SpellCast.cast(level, feitiço, quem, alvo, quem.position().add(0.0, quem.getEyeHeight(), 0.0));
    }

    /** A mana máxima de quem tem mana; zero para o resto. */
    public static float maxMana(LivingEntity quem) {
        if (quem instanceof Player gente) return Mana.of(gente).maxMana();
        if (quem instanceof ManaHolder bicho) return bicho.maxMana();
        return 0.0f;
    }

    public static float mana(LivingEntity quem) {
        if (quem instanceof Player gente) return Mana.of(gente).mana();
        if (quem instanceof ManaHolder bicho) return bicho.mana();
        return 0.0f;
    }

    public static void setMana(LivingEntity quem, float quanto) {
        quanto = Math.max(0.0f, quanto);
        if (quem instanceof Player gente) Mana.set(gente, Mana.of(gente).withMana(quanto));
        else if (quem instanceof ManaHolder bicho) bicho.setMana(quanto);
    }

    /** O nível de magia de quem tem: o do jogador, o de cada bicho com mana, zero para o resto. */
    public static int magicLevel(LivingEntity quem) {
        if (quem instanceof Player gente) return Mana.of(gente).level();
        if (quem instanceof ManaHolder bicho) return bicho.magicLevel();
        return 0;
    }

    /** O ponto dos olhos, para os fachos que saem de um bicho e chegam no outro. */
    static Vec3 olhos(LivingEntity quem) {
        return new Vec3(quem.getX(), quem.getEyeY(), quem.getZ());
    }
}
