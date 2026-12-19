package net.thaumcraft.arcana.boss;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import net.thaumcraft.occulta.NoDrops;

/**
 * O <b>Guardião da Vida</b> ({@code EntityLifeGuardian}): uma pirâmide de degraus que gira no ar, com quatro
 * colunas e quatro rodas em volta. Tem 200 de vida e nenhuma armadura, e se cura dois a cada duas batidas de
 * relógio grandes (quarenta batidas).
 *
 * <p>Ele não luta sozinho. De tempos em tempos chama <b>três aliados</b> entre os Elementais da Terra, do Fogo e de
 * Mana e o Darkling, com velocidade, força e regeneração, Escudo Mágico e, se ele já perdeu metade da vida,
 * Encolher. Enquanto houver um aliado de pé, <b>o golpe que era dele vai para um aliado</b>, e quem bateu vira o
 * alvo de todos. Sem aliados, ele atira projéteis que dão enjoo e embaralham as sinapses.
 *
 * <p>Os aliados duram 1800 batidas, não deixam nada ao morrer e morrem também se ele morrer ou se ficarem a mais de
 * trinta blocos dele.
 */
public class LifeGuardianEntity extends GuardianEntity {
    /** O {@code setSummonDuration(mob, 1800)} do original. */
    public static final int PRAZO = 1800;
    /** A trela dos aliados, ao quadrado: os trinta blocos do original. */
    public static final double TRELA = 900.0;

    private final List<UUID> lacaios = new ArrayList<>();
    private final List<Long> acabam = new ArrayList<>();

    public LifeGuardianEntity(EntityType<? extends LifeGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(200.0, 0.0);
    }

    /** O {@code NPCSpells.healSelf}. */
    public static Spell healSelf() {
        return ArcaneGuardianEntity.healSelf();
    }

    /** O {@code NPCSpells.nauseate}: projétil de Enjoo e Embaralhar Sinapses. */
    public static Spell nauseate() {
        return new Spell(List.of(new Spell.Stage(Shapes.PROJECTILE,
                List.of(Essences.NAUSEATE, Essences.SCRAMBLE_SYNAPSES), List.of())));
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(1, new GuardianGoals.CastSpell(this, healSelf(), 16, 23, 100, GuardianAction.CASTING,
                quem -> quem.getHealth() < quem.getMaxHealth()));
        this.goalSelector.addGoal(2, new GuardianGoals.CastSpell(this, nauseate(), 16, 23, 20, GuardianAction.CASTING,
                quem -> ((LifeGuardianEntity) quem).minionCount() == 0));
        this.goalSelector.addGoal(3, new SummonAllies(this));
    }

    /** Quantos aliados ele tem de pé agora. */
    public int minionCount() {
        return this.lacaios.size();
    }

    /** Os aliados de pé, no servidor. */
    public List<Mob> minions(ServerLevel level) {
        List<Mob> vivos = new ArrayList<>();
        for (UUID id : this.lacaios) {
            if (level.getEntity(id) instanceof Mob lacaio && lacaio.isAlive()) vivos.add(lacaio);
        }
        return vivos;
    }

    /** Chama um aliado para o lado dele: os efeitos, a marca de não deixar nada, e o prazo. */
    public void addMinion(ServerLevel level, Mob lacaio) {
        lacaio.addEffect(new MobEffectInstance(MobEffects.SPEED, 99999, 1));
        lacaio.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 99999, 1));
        lacaio.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 99999, 1));
        lacaio.addEffect(new MobEffectInstance(ArcanaEffects.MAGIC_SHIELD, 99999, 1));
        if (this.getHealth() < this.getMaxHealth() / 2.0f) lacaio.addEffect(new MobEffectInstance(ArcanaEffects.SHRINK, 99999, 1));
        NoDrops.marca(lacaio);
        level.addFreshEntity(lacaio);
        this.lacaios.add(lacaio.getUUID());
        this.acabam.add(level.getGameTime() + PRAZO);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        long agora = level.getGameTime();
        for (int i = this.lacaios.size() - 1; i >= 0; i--) {
            Entity quem = level.getEntity(this.lacaios.get(i));
            if (!(quem instanceof LivingEntity lacaio) || !lacaio.isAlive()) {
                this.lacaios.remove(i);
                this.acabam.remove(i);
            } else if (agora >= this.acabam.get(i) || lacaio.distanceToSqr(this) > TRELA) {
                lacaio.hurtServer(level, level.damageSources().genericKill(), 5000.0f);
            }
        }
        if (this.tickCount % 100 == 0) {
            // o fio de luz entre ele e cada aliado
            for (Mob lacaio : this.minions(level)) {
                Vec3 de = this.position().add(0.0, 1.0, 0.0);
                Vec3 para = lacaio.position().add(0.0, lacaio.getBbHeight() / 2.0, 0.0);
                for (int k = 0; k <= 10; k++) {
                    Vec3 p = de.lerp(para, k / 10.0);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
        }
        if (this.tickCount % 40 == 0) this.heal(2.0f);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        Entity direto = fonte.getDirectEntity();
        List<Mob> vivos = this.minions(level);
        if (direto instanceof LivingEntity quem) {
            for (Mob lacaio : vivos) if (lacaio != quem) lacaio.setTarget(quem);
        }
        if (vivos.isEmpty() || direto instanceof AbstractArrow || fonte.is(DamageTypes.IN_WALL)
                || fonte.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, fonte, dano);
        }
        // o golpe vai para um aliado ao acaso, e ele mesmo não sente nada
        Mob escolhido = vivos.get(this.getRandom().nextInt(vivos.size()));
        if (escolhido != direto) escolhido.hurtServer(level, fonte, Math.min(dano, TETO));
        return false;
    }

    @Override
    public void die(DamageSource fonte) {
        if (this.level() instanceof ServerLevel level) {
            for (Mob lacaio : this.minions(level)) lacaio.hurtServer(level, level.damageSources().genericKill(), 5000.0f);
        }
        super.die(fonte);
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.LIFE_GUARDIAN_HEAL;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.LIFE_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.LIFE_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.LIFE_GUARDIAN_DEATH;
    }

    /**
     * O {@code EntityAISummonAllies}: quando não está lançando nada, ergue as mãos e, na décima sexta batida, chama
     * três aliados a até um bloco dele. A ação dura 23 batidas, e ele descansa duzentas perguntas.
     */
    public static class SummonAllies extends GuardianGoals.Base {
        private static final List<EntityType<? extends Mob>> QUEM = List.of(ArcanaEntities.EARTH_ELEMENTAL,
                ArcanaEntities.FIRE_ELEMENTAL, ArcanaEntities.MANA_ELEMENTAL, ArcanaEntities.DARKLING);

        private boolean feito;
        private int batidas;

        public SummonAllies(LifeGuardianEntity dono) {
            super(dono, EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE) return false;
            this.feito = false;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.feito;
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(200);
            this.feito = true;
            this.batidas = 0;
        }

        @Override
        public void tick() {
            if (this.dono.action() != GuardianAction.CASTING) this.dono.setAction(GuardianAction.CASTING);
            this.batidas++;
            if (this.batidas == 16 && this.dono.level() instanceof ServerLevel level) {
                level.playSound(null, this.dono.getX(), this.dono.getY(), this.dono.getZ(), ArcanaMobSounds.LIFE_GUARDIAN_SUMMON,
                        SoundSource.HOSTILE, 1.0f, this.dono.getRandom().nextFloat() * 0.5f + 0.5f);
                for (int i = 0; i < 3; i++) {
                    EntityType<? extends Mob> tipo = QUEM.get(level.getRandom().nextInt(QUEM.size()));
                    Mob lacaio = tipo.create(level, EntitySpawnReason.MOB_SUMMONED);
                    if (lacaio == null) continue;
                    lacaio.snapTo(this.dono.getX() + level.getRandom().nextDouble() * 2.0 - 1.0, this.dono.getY(),
                            this.dono.getZ() + level.getRandom().nextDouble() * 2.0 - 1.0, 0.0f, 0.0f);
                    ((LifeGuardianEntity) this.dono).addMinion(level, lacaio);
                }
            }
            if (this.batidas >= 23) this.feito = true;
        }
    }
}
