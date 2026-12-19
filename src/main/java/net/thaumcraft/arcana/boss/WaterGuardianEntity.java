package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import net.thaumcraft.arcana.mob.ArcanaMobs;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Guardião da Água</b>: o {@code EntityWaterGuardian}. Um corpo de vidro azul que flutua sobre tentáculos,
 * com orbes girando em volta. Tem só 75 de vida e dez de armadura, e nível de magia dez.
 *
 * <p>Mas é difícil de acertar: seis em cada dez golpes passam por ele como por água, e ele só ri. Faz <b>duas
 * cópias</b> de si que somem em vinte segundos, ou quando qualquer uma delas apanha; e se quem apanhou foi uma
 * cópia, o verdadeiro fica livre para o ataque forte, uma chuva de jatos d'água para todo lado por cinco segundos.
 * Fora isso, lança Túmulo d'Água e Afogar e rodopia contra quem chega perto.
 *
 * <p>O raio o fere em dobro; o gelo não o fere, e nada que venha de outro Guardião da Água tampouco.
 */
public class WaterGuardianEntity extends GuardianEntity {
    private static final EntityDataAccessor<Boolean> CÓPIA =
            SynchedEntityData.defineId(WaterGuardianEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int LEVEL = 10;

    private @Nullable WaterGuardianEntity mestre;
    private final WaterGuardianEntity[] cópias = new WaterGuardianEntity[2];
    private boolean forte;

    public WaterGuardianEntity(EntityType<? extends WaterGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.BLUE);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(75.0, 10.0);
    }

    /** O {@code waterBolt}: Projétil com Túmulo d'Água e Afogar. */
    public static Spell waterBolt() {
        return ArcanaMobs.spell(Shapes.PROJECTILE, Essences.WATERY_GRAVE, Essences.DROWN);
    }

    /** O jato do ataque forte: Projétil com Túmulo d'Água, Dano Mágico e Repulsão. */
    public static Spell chaosBolt() {
        return ArcanaMobs.spell(Shapes.PROJECTILE, Essences.WATERY_GRAVE, Essences.MAGIC_DAMAGE, Essences.KNOCKBACK);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(CÓPIA, false);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(2, new ChaosWaterBolt(this));
        this.goalSelector.addGoal(3, new CloneSelf(this));
        this.goalSelector.addGoal(4, new GuardianGoals.CastSpell(this, waterBolt(), 12, 23, 5, GuardianAction.CASTING));
        this.goalSelector.addGoal(3, new GuardianGoals.Spin(this, 0.5, 4.0f, ArcanaMobSounds.NATURE_GUARDIAN_WHIRL));
    }

    @Override
    public int magicLevel() {
        return LEVEL;
    }

    public boolean isClone() {
        return this.entityData.get(CÓPIA);
    }

    /** Se o ataque forte está livre: uma cópia apanhou. */
    public boolean uberAvailable() {
        return this.forte;
    }

    public @Nullable WaterGuardianEntity master() {
        return this.mestre;
    }

    private void setMaster(WaterGuardianEntity quem) {
        this.entityData.set(CÓPIA, true);
        this.mestre = quem;
    }

    /** O fim do {@code EntityAICloneSelf}: duas cópias no mesmo lugar, que somem com quatrocentas batidas. */
    public void cloneSelf(ServerLevel level) {
        for (int i = 0; i < 2; i++) {
            WaterGuardianEntity outra = new WaterGuardianEntity(ArcanaEntities.WATER_GUARDIAN, level);
            outra.setMaster(this);
            outra.setPos(this.getX(), this.getY(), this.getZ());
            level.addFreshEntity(outra);
            this.cópias[i] = outra;
        }
    }

    public List<WaterGuardianEntity> clones() {
        return java.util.Arrays.stream(this.cópias).filter(java.util.Objects::nonNull).toList();
    }

    private boolean temCópias() {
        return this.cópias[0] != null || this.cópias[1] != null;
    }

    private void someCópias() {
        for (int i = 0; i < 2; i++) {
            if (this.cópias[i] != null) this.cópias[i].discard();
            this.cópias[i] = null;
        }
    }

    @Override
    public void tick() {
        if (this.action() == GuardianAction.CASTING) this.forte = false;
        if (!this.level().isClientSide()) {
            if (this.forte && this.action() != GuardianAction.CASTING && this.action() != GuardianAction.IDLE) {
                this.setAction(GuardianAction.IDLE);
            }
            if (this.isClone() && (this.mestre == null || this.tickCount > 400)) {
                this.discard();
                return;
            }
        }
        super.tick();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        if (fonte.getDirectEntity() instanceof WaterGuardianEntity) return false;
        if (this.isClone() && this.mestre != null) {
            this.mestre.forte = true;
            this.mestre.someCópias();
        } else if (this.temCópias()) {
            this.someCópias();
        }
        if (!this.isClone() && this.random.nextInt(10) < 6) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), ArcanaMobSounds.WATER_GUARDIAN_IDLE,
                    SoundSource.HOSTILE, 1.0f, 0.4f + this.random.nextFloat() * 0.6f);
            return false;
        }
        return super.hurtServer(level, fonte, dano);
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(ArcanaDamage.LIGHTNING)) dano *= 2.0f;
        if (fonte.getDirectEntity() instanceof WaterGuardianEntity) dano = 0.0f;
        if (fonte.is(ArcanaDamage.FROST)) dano = 0.0f;
        return dano;
    }

    @Override
    public boolean isActionValid(GuardianAction ação) {
        if (this.forte && ação != GuardianAction.CASTING) return false;
        if (ação == GuardianAction.CASTING) return this.forte;
        return ação != GuardianAction.CLONE || !this.isClone();
    }

    /** As cópias não deixam nada: nem saque nem experiência. */
    @Override
    protected boolean shouldDropLoot(ServerLevel level) {
        return !this.isClone() && super.shouldDropLoot(level);
    }

    @Override
    public boolean shouldDropExperience() {
        return !this.isClone() && super.shouldDropExperience();
    }

    @Override
    public @Nullable SoundEvent attackSound() {
        // o original apontava para um "mob.waterguardian.attack" que não existia: o golpe é mudo
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.WATER_GUARDIAN_IDLE;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource fonte) {
        return null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.WATER_GUARDIAN_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putBoolean("is_clone", this.isClone());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.entityData.set(CÓPIA, entrada.getBooleanOr("is_clone", false));
    }

    /**
     * O {@code EntityAIChaosWaterBolt}: com o ataque forte livre, o Guardião gira a esmo e solta um jato d'água a
     * cada batida, para um lado diferente, por cinco segundos.
     */
    static class ChaosWaterBolt extends GuardianGoals.Base {
        private static final Spell JATO = chaosBolt();

        ChaosWaterBolt(WaterGuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.dono.action() == GuardianAction.IDLE && this.dono.isActionValid(GuardianAction.CASTING);
        }

        @Override
        public boolean canContinueToUse() {
            return !(this.dono.action() == GuardianAction.CASTING && this.dono.ticksInAction() > 100);
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
        }

        @Override
        public void tick() {
            if (this.dono.action() != GuardianAction.CASTING) this.dono.setAction(GuardianAction.CASTING);
            if (this.dono.level() instanceof ServerLevel level) {
                float giro = level.getRandom().nextFloat() * 360.0f;
                this.dono.setYRot(giro);
                this.dono.yRotO = giro;
                this.dono.setYHeadRot(giro);
                this.dono.setYBodyRot(giro);
                SpellCast.cast(level, JATO, this.dono, this.dono, this.dono.position().add(0.0, this.dono.getEyeHeight(), 0.0));
            }
        }
    }

    /**
     * O {@code EntityAICloneSelf}: com alvo, o verdadeiro para por um segundo e meio e, na trigésima batida,
     * deixa duas cópias de si onde está. Descansa duzentas perguntas.
     */
    static class CloneSelf extends GuardianGoals.Base {
        CloneSelf(WaterGuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !this.esperando() && this.dono.action() == GuardianAction.IDLE
                    && this.dono.isActionValid(GuardianAction.CLONE) && this.alvoVivo();
        }

        @Override
        public boolean canContinueToUse() {
            return !(this.dono.action() == GuardianAction.CLONE && this.dono.ticksInAction() > GuardianAction.CLONE.maxTime());
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(200);
        }

        @Override
        public void tick() {
            if (this.dono.action() != GuardianAction.CLONE) this.dono.setAction(GuardianAction.CLONE);
            if (this.dono.ticksInAction() == 30 && this.dono.level() instanceof ServerLevel level) {
                ((WaterGuardianEntity) this.dono).cloneSelf(level);
            }
        }
    }
}
