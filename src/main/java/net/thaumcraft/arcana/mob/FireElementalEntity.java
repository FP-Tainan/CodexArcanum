package net.thaumcraft.arcana.mob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/**
 * O <b>Elemental de Fogo</b>: o {@code EntityFireElemental}. Um bípede de brasa do Inferno que não queima, brilha
 * sempre no escuro e pega fogo quando acha em quem bater.
 *
 * <p>De perto ele bate; de até quinze blocos, vendo o alvo, joga um Projétil de Dano de Fogo com Ignição a
 * cada segundo. A água e a chuva o ferem um ponto por batida. Parado, solta fumaça.
 */
public class FireElementalEntity extends Monster {
    private static final EntityDataAccessor<Boolean> ACESO =
            SynchedEntityData.defineId(FireElementalEntity.class, EntityDataSerializers.BOOLEAN);
    /** Quanto ele segue aceso depois de perder o alvo: o {@code burnTimer}. */
    private int apaga;

    public FireElementalEntity(EntityType<? extends FireElementalEntity> tipo, Level level) {
        super(tipo, level);
        if (this.getNavigation() instanceof GroundPathNavigation chão) chão.setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 15.0).add(Attributes.ARMOR, 5.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACESO, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new BreakDoorGoal(this, dificuldade -> dificuldade == Difficulty.HARD));
        this.goalSelector.addGoal(2, new FireBolt(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.5, false));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Se está aceso: tem alvo, ou o perdeu faz menos de um segundo. */
    public boolean aceso() {
        return this.entityData.get(ACESO);
    }

    @Override
    public boolean displayFireAnimation() {
        return this.aceso();
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            LivingEntity alvo = this.getTarget();
            if (alvo != null && alvo.isAlive()) {
                if (!this.aceso()) {
                    this.entityData.set(ACESO, true);
                    this.apaga = 20;
                }
            } else if (this.apaga > 0) {
                this.apaga--;
            } else if (this.aceso()) {
                this.entityData.set(ACESO, false);
            }
        }
        super.aiStep();
    }

    @Override
    public void tick() {
        if (this.level().isClientSide() && this.random.nextInt(100) > 75 && !this.aceso()) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE,
                    this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth(),
                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                    this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth(), 0.0, 0.0, 0.0);
        }
        super.tick();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    /**
     * O {@code EntityAIFireballAttack}: de mais de dois blocos e até quinze, vendo o alvo, um Projétil de fogo a
     * cada vinte batidas. Perto demais, deixa o soco para o outro objetivo.
     */
    static final class FireBolt extends Goal {
        private static final double LONGE = 225.0;
        private final FireElementalEntity dono;
        private LivingEntity alvo;
        private int espera;
        private int vendo;

        FireBolt(FireElementalEntity dono) {
            this.dono = dono;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity quem = this.dono.getTarget();
            if (quem == null) return false;
            this.alvo = quem;
            return this.dono.distanceToSqr(quem) >= 4.0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() || !this.dono.getNavigation().isDone();
        }

        @Override
        public void stop() {
            this.alvo = null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            double longe = this.dono.distanceToSqr(this.alvo.getX(), this.alvo.getY(), this.alvo.getZ());
            boolean vê = this.dono.getSensing().hasLineOfSight(this.alvo);
            this.vendo = vê ? this.vendo + 1 : 0;
            if (longe <= LONGE && this.vendo <= 20) {
                this.dono.getNavigation().stop();
            } else if (!this.dono.getNavigation().moveTo(this.alvo, 0.5)) {
                this.dono.getNavigation().stop();
                this.dono.setTarget(null);
            }
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            this.espera = Math.max(this.espera - 1, 0);
            if (this.espera <= 0 && longe <= LONGE && vê && this.dono.level() instanceof ServerLevel level) {
                ArcanaMobs.cast(level, this.dono, this.alvo, ArcanaMobs.fireBolt());
                this.espera = 20;
            }
        }
    }
}
