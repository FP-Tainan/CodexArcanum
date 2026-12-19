package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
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
 * O <b>Guardião da Natureza</b>: o {@code EntityNatureGuardian}. Um gigante de folhas de quase cinco metros, com
 * uma foice numa mão e um escudo na outra, e gavinhas que giram em volta do corpo. Tem 500 de vida e 20 de
 * armadura.
 *
 * <p>Atira a foice, que volta para a mão (sem ela não golpeia, não gira e não atira de novo), rodopia com ela,
 * golpeia com doze de espinho, empurra com o escudo e se limpa de efeitos com um Dissipar. O fogo o fere em
 * dobro; o gelo, uma vez e meia.
 *
 * <p>Aparece onde morre a quinta Dríade num intervalo de vinte segundos.
 */
public class NatureGuardianEntity extends GuardianEntity {
    private static final EntityDataAccessor<Boolean> FOICE = SynchedEntityData.defineId(NatureGuardianEntity.class, EntityDataSerializers.BOOLEAN);

    public NatureGuardianEntity(EntityType<? extends NatureGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(500.0, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(FOICE, true);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(3, new ThrowSickle(this, 0.75));
        this.goalSelector.addGoal(3, new GuardianGoals.Spin(this, 0.5, 8.0f, ArcanaMobSounds.NATURE_GUARDIAN_WHIRL));
        this.goalSelector.addGoal(4, new GuardianGoals.Strike(this, 0.75, 12.0f, GuardianGoals.Kind.CACTUS));
        this.goalSelector.addGoal(5, new GuardianGoals.ShieldBash(this, 0.75));
    }

    /** Se a foice está na mão, e não no ar. */
    public boolean hasSickle() {
        return this.entityData.get(FOICE);
    }

    public void setHasSickle(boolean tem) {
        this.entityData.set(FOICE, tem);
    }

    /** Sem a foice, nada de golpe, giro ou arremesso. */
    @Override
    public boolean isActionValid(GuardianAction ação) {
        if (ação == GuardianAction.STRIKE || ação == GuardianAction.SPINNING || ação == GuardianAction.THROWING_SICKLE) {
            return this.hasSickle();
        }
        return true;
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(ArcanaDamage.FIRE) || fonte.is(DamageTypeTags.IS_FIRE)) return dano * 2.0f;
        if (fonte.is(ArcanaDamage.FROST)) return dano * 1.5f;
        return dano;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.NATURE_GUARDIAN_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.NATURE_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.NATURE_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.NATURE_GUARDIAN_DEATH;
    }

    /**
     * O {@code EntityAIPlantGuardianThrowSickle}: com alvo, chega a dez blocos dele, para e, na décima terceira
     * batida, atira a foice a duas por batida. Descansa cinquenta perguntas.
     */
    public static class ThrowSickle extends GuardianGoals.Base {
        private final double passo;
        private LivingEntity alvo;

        public ThrowSickle(GuardianEntity dono, double passo) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
            this.passo = passo;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || !this.dono.isActionValid(GuardianAction.THROWING_SICKLE)) return false;
            LivingEntity quem = this.dono.getTarget();
            if (quem == null || !quem.isAlive()) return false;
            this.alvo = quem;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo() && (this.dono.action() != GuardianAction.THROWING_SICKLE
                    || this.dono.ticksInAction() <= GuardianAction.THROWING_SICKLE.maxTime());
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
            if (this.dono.action() != GuardianAction.THROWING_SICKLE) this.dono.setAction(GuardianAction.THROWING_SICKLE);
            if (this.dono.ticksInAction() == 12 && this.dono.level() instanceof ServerLevel level) {
                this.dono.lookAt(this.alvo, 180.0f, 180.0f);
                level.addFreshEntity(ThrownRelicEntity.sickle(level, this.dono, 2.0));
            }
        }
    }
}
