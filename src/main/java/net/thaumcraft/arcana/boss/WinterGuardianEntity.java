package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;

/**
 * O <b>Guardião do Inverno</b>: o {@code EntityWinterGuardian}. Um vulto de gelo de três metros, de braços
 * soltos que ele atira e que voltam sozinhos, com enfeites que giram em volta. Tem 290 de vida e 23 de armadura.
 *
 * <p>Bate no chão soltando ondas de choque, golpeia com seis de gelo, atira um braço de cada vez em quem está
 * entre sete e quinze blocos (o braço agarra e traz a vítima) e se limpa de efeitos com um Dissipar. A cada cinco
 * segundos congela e cansa quem está colado nele, e se cura na neve com chuva. O gelo não o fere; o fogo, em
 * dobro.
 *
 * <p>Nasce da efígie de gelo, depois de ela consumir três bonecos de neve.
 */
public class WinterGuardianEntity extends GuardianEntity {
    private static final EntityDataAccessor<Boolean> ESQUERDO = SynchedEntityData.defineId(WinterGuardianEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DIREITO = SynchedEntityData.defineId(WinterGuardianEntity.class, EntityDataSerializers.BOOLEAN);

    public WinterGuardianEntity(EntityType<? extends WinterGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.WHITE);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(290.0, 23.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(ESQUERDO, true);
        dados.define(DIREITO, true);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(2, new GuardianGoals.Smash(this, 0.5, GuardianGoals.Kind.FROST));
        this.goalSelector.addGoal(3, new GuardianGoals.Strike(this, 0.5, 6.0f, GuardianGoals.Kind.FROST));
        this.goalSelector.addGoal(4, new LaunchArm(this, 0.5));
    }

    public boolean hasLeftArm() {
        return this.entityData.get(ESQUERDO);
    }

    public boolean hasRightArm() {
        return this.entityData.get(DIREITO);
    }

    /** Um braço sai: primeiro o esquerdo. */
    public void launchOneArm() {
        if (this.hasLeftArm()) this.entityData.set(ESQUERDO, false);
        else if (this.hasRightArm()) this.entityData.set(DIREITO, false);
    }

    /** Um braço volta: primeiro o esquerdo. */
    public void returnOneArm() {
        if (!this.hasLeftArm()) this.entityData.set(ESQUERDO, true);
        else if (!this.hasRightArm()) this.entityData.set(DIREITO, true);
    }

    @Override
    public void tick() {
        if (this.level() instanceof ServerLevel level) {
            var bioma = level.getBiome(this.blockPosition());
            if (level.isRaining() && (bioma.is(ConventionalBiomeTags.IS_SNOWY) || bioma.is(ConventionalBiomeTags.IS_COLD))) {
                this.heal(0.1f);
            }
            if (this.tickCount % 100 == 0) {
                for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0))) {
                    if (quem == this) continue;
                    quem.addEffect(new MobEffectInstance(ArcanaEffects.FROST_SLOW, 220, 1), this);
                    quem.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 220, 3), this);
                }
            }
        }
        super.tick();
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(ArcanaDamage.FROST)) return 0.0f;
        if (fonte.is(ArcanaDamage.FIRE) || fonte.is(DamageTypeTags.IS_FIRE)) return dano * 2.0f;
        return dano;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.WINTER_GUARDIAN_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.WINTER_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.WINTER_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.WINTER_GUARDIAN_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        // um braço no ar quando o mundo fecha não volta mais: o Guardião é salvo inteiro
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
    }

    /**
     * O {@code EntityWinterGuardianLaunchArm}: escolhe o alvo se ele está a mais de quatro blocos, ou qualquer
     * criatura (que não seja jogador no criativo) a mais de sete; chega a doze blocos, para e, na décima quinta
     * batida, atira um braço. Desiste se o alvo sai da faixa de sete a quinze blocos.
     */
    public static class LaunchArm extends GuardianGoals.Base {
        private final double passo;
        private LivingEntity alvo;

        public LaunchArm(WinterGuardianEntity dono, double passo) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
            this.passo = passo;
        }

        private WinterGuardianEntity inverno() {
            return (WinterGuardianEntity) this.dono;
        }

        @Override
        public boolean canUse() {
            LivingEntity quem = this.dono.getTarget();
            if (this.esperando() || quem == null) return false;
            if (!this.inverno().hasLeftArm() && !this.inverno().hasRightArm()) return false;
            if (quem.distanceToSqr(this.dono) > 16.0) {
                this.alvo = quem;
                return true;
            }
            for (LivingEntity outro : this.dono.level().getEntitiesOfClass(LivingEntity.class, this.dono.getBoundingBox().inflate(20.0))) {
                if (outro == this.dono || (outro instanceof Player gente && gente.isCreative())) continue;
                if (outro.distanceToSqr(this.dono) > 49.0) {
                    this.alvo = outro;
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.alvo == null || !this.alvo.isAlive()) return false;
            double longe = this.dono.distanceToSqr(this.alvo);
            if (longe < 49.0 || longe > 225.0) return false;
            return this.dono.action() != GuardianAction.LAUNCHING || this.dono.ticksInAction() <= GuardianAction.LAUNCHING.maxTime();
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.alvo = null;
            if (!this.inverno().hasLeftArm() && !this.inverno().hasRightArm()) this.espera(20);
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            if (this.dono.distanceToSqr(this.alvo) > 144.0 && this.dono.action() == GuardianAction.IDLE) {
                this.dono.getNavigation().moveTo(this.alvo, this.passo);
                return;
            }
            this.dono.getNavigation().stop();
            if (this.dono.action() != GuardianAction.LAUNCHING) this.dono.setAction(GuardianAction.LAUNCHING);
            if (this.dono.ticksInAction() == 14 && this.dono.level() instanceof ServerLevel level) {
                this.dono.lookAt(this.alvo, 180.0f, 180.0f);
                level.playSound(null, this.dono.getX(), this.dono.getY(), this.dono.getZ(), ArcanaMobSounds.WINTER_GUARDIAN_LAUNCH_ARM,
                        SoundSource.HOSTILE, 1.0f, 1.0f);
                level.addFreshEntity(ThrownRelicEntity.arm(level, this.dono, 1.25));
            }
        }
    }
}
