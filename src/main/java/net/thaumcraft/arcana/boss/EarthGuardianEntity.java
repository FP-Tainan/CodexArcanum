package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;

/**
 * O <b>Guardião da Terra</b>: o {@code EntityEarthGuardian}. Um colosso de pedra de três metros e meio, com
 * ombreiras de rocha e um bastão que gira sozinho no lugar das pernas. Tem 140 de vida e 23 de armadura.
 *
 * <p>Arranca pedras do chão e as atira de longe, bate no chão soltando ondas de choque, gira o braço contra quem
 * chega perto e se limpa de efeitos com um Dissipar. O gelo o fere em dobro; o raio, a um quarto.
 *
 * <p>Nasce no anel de incrustação de ferro, com esmeralda, topázio azul e quimerita, sobre tijolo de pedra
 * cinzelado cercado de obsidiana e com quatro tochas de vinteum; e, ao nascer, abre espaço à força.
 */
public class EarthGuardianEntity extends GuardianEntity {
    /** Só no cliente: o braço do próximo Golpe. */
    private boolean braçoEsquerdo;

    public EarthGuardianEntity(EntityType<? extends EarthGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(140.0, 23.0);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(1, new ThrowRock(this, 0.5));
        this.goalSelector.addGoal(2, new GuardianGoals.Smash(this, 0.5, GuardianGoals.Kind.PHYSICAL));
        this.goalSelector.addGoal(2, new GuardianGoals.Strike(this, 0.5, 4.0f, GuardianGoals.Kind.PHYSICAL));
    }

    /** Se a pedra aparece na mão: do sexto ao vigésimo sexto instante do arremesso. */
    public boolean showsRock() {
        return this.action() == GuardianAction.THROWING_ROCK && this.ticksInAction() > 5 && this.ticksInAction() < 27;
    }

    public boolean leftArm() {
        return this.braçoEsquerdo;
    }

    /**
     * O original queria alternar os braços a cada Golpe, mas conferia a troca depois de já ter trocado a ação, e
     * o braço nunca mudava; aqui alterna.
     */
    @Override
    protected void onActionChanged(GuardianAction ação) {
        if (ação == GuardianAction.STRIKE) this.braçoEsquerdo = !this.braçoEsquerdo;
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.ticksInAction() > 40) this.setAction(GuardianAction.IDLE);
        super.tick();
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(ArcanaDamage.FROST)) return dano * 2.0f;
        if (fonte.is(ArcanaDamage.LIGHTNING)) return dano / 4.0f;
        return dano;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.EARTH_GUARDIAN_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.EARTH_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.EARTH_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.EARTH_GUARDIAN_DEATH;
    }

    /**
     * O {@code EntityAIThrowRock}: com alvo, chega a dez blocos dele, para, ergue os braços e, na vigésima sétima
     * batida, atira a pedra. Descansa cinquenta perguntas.
     */
    static class ThrowRock extends GuardianGoals.Base {
        private final double passo;
        private LivingEntity alvo;

        ThrowRock(GuardianEntity dono, double passo) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
            this.passo = passo;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || !this.alvoVivo()) return false;
            this.alvo = this.dono.getTarget();
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo() && (this.dono.action() != GuardianAction.THROWING_ROCK
                    || this.dono.ticksInAction() <= GuardianAction.THROWING_ROCK.maxTime());
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(50);
            this.alvo = null;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            if (this.dono.distanceToSqr(this.alvo) > 100.0) {
                this.dono.getNavigation().moveTo(this.alvo, this.passo);
                return;
            }
            this.dono.getNavigation().stop();
            if (this.dono.action() != GuardianAction.THROWING_ROCK) this.dono.setAction(GuardianAction.THROWING_ROCK);
            if (this.dono.ticksInAction() == 27 && this.dono.level() instanceof ServerLevel level) {
                GuardianGoals.som(this.dono);
                this.dono.lookAt(this.alvo, 180.0f, 180.0f);
                level.addFreshEntity(new ThrownRockEntity(level, this.dono, 2.0));
            }
        }
    }
}
