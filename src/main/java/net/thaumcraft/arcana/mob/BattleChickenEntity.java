package net.thaumcraft.arcana.mob;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A <b>galinha de batalha</b>: o {@code EntityBattleChicken}. De capacete e charuto, com quarenta de vida, vinte de
 * armadura e seis de bicada. Não nasce sozinha: é o que a <b>Invocação</b> chama no lugar da galinha quando o
 * feitiço leva Dano e Pressa.
 *
 * <p>Bate as asas e cai devagar como a galinha, e nunca se machuca na queda.
 */
public class BattleChickenEntity extends Monster {
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    public float flapping = 1.0f;

    public BattleChickenEntity(EntityType<? extends BattleChickenEntity> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.ARMOR, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 0.7, true));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;
        this.flapSpeed += (this.onGround() ? -1.0f : 4.0f) * 0.3f;
        this.flapSpeed = Math.clamp(this.flapSpeed, 0.0f, 1.0f);
        if (!this.onGround() && this.flapping < 1.0f) this.flapping = 1.0f;
        this.flapping *= 0.9f;
        Vec3 anda = this.getDeltaMovement();
        if (!this.onGround() && anda.y < 0.0) this.setDeltaMovement(anda.multiply(1.0, 0.6, 1.0));
        this.flap += this.flapping * 2.0f;
    }

    @Override
    public boolean causeFallDamage(double queda, float multiplicador, DamageSource fonte) {
        return false;
    }

    /** Os sons da galinha de sempre; a morte do original também era o "hurt". */
    private static net.minecraft.world.entity.animal.chicken.ChickenSoundVariant.ChickenSoundSet galinha() {
        return SoundEvents.CHICKEN_SOUNDS.get(net.minecraft.world.entity.animal.chicken.ChickenSoundVariants.SoundSet.CLASSIC).adultSounds();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return galinha().ambientSound().map(net.minecraft.core.Holder::value).orElse(null);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return galinha().hurtSound().map(net.minecraft.core.Holder::value).orElse(null);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return galinha().hurtSound().map(net.minecraft.core.Holder::value).orElse(null);
    }
}
