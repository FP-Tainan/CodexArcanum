package net.thaumcraft.arcana.mob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;

/**
 * A <b>Hécate</b>: o {@code EntityHecate}. Um vulto de capuz que flutua meio metro acima do chão, de dedos longos,
 * e só aparece quando quem joga por perto já tem nível vinte. Bate em quem joga, nos aldeões e nos golens, cai
 * devagar e arromba porta no difícil.
 *
 * <p>Queima ao sol como um zumbi e, pior, às vezes o sol a desfaz de vez. No difícil, quando acha um alvo, fica
 * invisível por três segundos, uma vez a cada meio minuto. Tem nível de magia 7 e seiscentos de mana.
 */
public class HecateEntity extends Monster implements ManaHolder {
    public static final int LEVEL = 7;
    public static final float MAX_MANA = 600.0f;
    private float mana = MAX_MANA;
    private int invisívelEspera;
    /** Só no cliente: a inclinação para a frente quando anda e o balanço dos braços. */
    private float inclina;
    private double braçoE;
    private double braçoD = 12.0;

    public HecateEntity(EntityType<? extends HecateEntity> tipo, Level level) {
        super(tipo, level);
        if (this.getNavigation() instanceof GroundPathNavigation chão) chão.setCanOpenDoors(true);
    }

    /** A vida e o golpe do original sobre o zumbi do 1.7.10: doze de vida, cinco de dano, cinco de armadura. */
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.02);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FleeSunGoal(this, 1.7));
        this.goalSelector.addGoal(2, new BreakDoorGoal(this, dificuldade -> dificuldade == Difficulty.HARD));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.7, false));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, AbstractGolem.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
    }

    @Override
    public int magicLevel() {
        return LEVEL;
    }

    @Override
    public float maxMana() {
        return MAX_MANA;
    }

    @Override
    public float mana() {
        return this.mana;
    }

    @Override
    public void setMana(float quanto) {
        this.mana = Math.max(0.0f, Math.min(quanto, MAX_MANA));
    }

    @Override
    public void tick() {
        if (this.invisívelEspera > 0) this.invisívelEspera--;
        Vec3 anda = this.getDeltaMovement();
        if (anda.y < 0.0) this.setDeltaMovement(anda.x, anda.y * 0.79999, anda.z);
        if (this.level().isClientSide()) {
            if (!this.isInvisible() && this.tickCount % 3 == 0 && this.random.nextInt(3) == 0) {
                double y = this.getY() + 1.1 + (this.inclina >= 0.24f ? 0.3 : 0.0);
                this.level().addParticle(ParticleTypes.SMOKE, this.getX() + this.random.nextFloat() * 0.2 - 0.1, y,
                        this.getZ() + this.random.nextFloat() * 0.4 - 0.2, 0.0, 0.06, 0.0);
            }
            this.braçoE = (this.braçoE + 0.05) % 90.0;
            this.braçoD = (this.braçoD + 0.05) % 90.0;
            boolean anda2 = this.xo != this.getX() || this.zo != this.getZ();
            if (anda2 && this.inclina < 1.22f) this.inclina += 0.12f;
            else if (!anda2 && this.inclina > 0.0f) this.inclina -= 0.12f;
        } else if (this.level().getDifficulty() == Difficulty.HARD && this.getTarget() != null && this.invisívelEspera == 0) {
            this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 2));
            this.invisívelEspera = 600;
        }
        super.tick();
    }

    /** Além de queimar como zumbi, o sol às vezes a desfaz de vez, num sopro de fumaça. */
    @Override
    public void aiStep() {
        if (this.level() instanceof ServerLevel level && this.isAlive() && level.isBrightOutside()) {
            float luz = this.getLightLevelDependentMagicValue();
            if (luz > 0.5f && this.random.nextFloat() * 30.0f < (luz - 0.4f) * 2.0f
                    && level.canSeeSky(BlockPos.containing(this.getX(), this.getY(), this.getZ()))) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 30, 0.3, 0.5, 0.3, 0.02);
                this.hurtServer(level, this.damageSources().onFire(), 5000.0f);
            }
        }
        super.aiStep();
    }

    /** A inclinação do corpo, para o desenho. */
    public float inclina() {
        return this.inclina;
    }

    public float braçoEsquerdo() {
        return (float) (Math.sin(this.braçoE) * 0.3);
    }

    public float braçoDireito() {
        return (float) (Math.cos(this.braçoD) * 0.3);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.HECATE_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.HECATE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.HECATE_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putFloat("mana", this.mana);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.mana = entrada.getFloatOr("mana", MAX_MANA);
    }
}
