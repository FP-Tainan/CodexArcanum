package net.thaumcraft.arcana.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.mob.LightMageEntity;
import net.thaumcraft.arcana.mob.ManaHolder;
import org.jetbrains.annotations.Nullable;

/**
 * A base dos dez <b>Guardiões</b>: o {@code AM2Boss} do original.
 *
 * <p>Todo Guardião tem uma <b>ação</b> corrente ({@link GuardianAction}), que o cliente recebe para animar o corpo,
 * e conta há quantas batidas está nela; passadas duzentas, volta a ficar parado. Procura quem joga e os Magos da
 * Luz a até 48 blocos, nunca some sozinho e não aceita laço.
 *
 * <p>E apanha de um jeito próprio:
 * <ul>
 *   <li>nenhum golpe lhe tira mais de <b>sete</b> de vida, e depois do teto cada Guardião aplica as suas fraquezas e
 *   resistências; o que der zero ou menos <b>cura</b> em vez de ferir;</li>
 *   <li>depois de ferido, fica <b>quarenta</b> batidas protegido, o dobro de um bicho comum;</li>
 *   <li><b>flecha não o fere</b>, e se quem atirou está a mais de trinta blocos, o Guardião vai até ele num salto;
 *   qualquer outra coisa que o fira de mais de trinta blocos o traz também;</li>
 *   <li>preso numa parede, em vez de sufocar <b>quebra</b> os blocos em volta;</li>
 *   <li>e o <b>Silêncio</b> não pega nele.</li>
 * </ul>
 */
public abstract class GuardianEntity extends Monster implements ManaHolder {
    private static final EntityDataAccessor<Integer> AÇÃO =
            SynchedEntityData.defineId(GuardianEntity.class, EntityDataSerializers.INT);
    /** O nível de magia do {@code setMagicLevelWithMana(50)} da base. */
    public static final int LEVEL = 50;
    /** O teto de cada golpe. */
    public static final float TETO = 7.0f;
    /** Trinta blocos, ao quadrado: de mais longe que isto, quem fere traz o Guardião até si. */
    public static final double LONGE = 900.0;

    private final ServerBossEvent barra;
    private int tempoNaAção;
    private float mana;

    protected GuardianEntity(EntityType<? extends GuardianEntity> tipo, Level level, BossEvent.BossBarColor cor) {
        super(tipo, level);
        this.barra = new ServerBossEvent(this.getUUID(), this.getDisplayName(), cor, BossEvent.BossBarOverlay.PROGRESS);
        this.mana = this.maxMana();
    }

    /**
     * Os atributos comuns: os 48 blocos de faro do original e o degrau de 1,02. A velocidade é a de qualquer bicho
     * do 1.7.10 que não diz a sua, 0,7; as IAs andam a metade disso.
     */
    public static AttributeSupplier.Builder base(double vida, double armadura) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, vida)
                .add(Attributes.ARMOR, armadura)
                .add(Attributes.MOVEMENT_SPEED, 0.7)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.STEP_HEIGHT, 1.02);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(AÇÃO, GuardianAction.IDLE.ordinal());
    }

    @Override
    protected final void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LightMageEntity.class, true));
        this.registerGuardianGoals();
    }

    /** O {@code initSpecificAI}: as IAs de cada Guardião. */
    protected abstract void registerGuardianGoals();

    /** O som do golpe, que as IAs tocam quando a ação acerta; o Guardião da Água não tem. */
    public abstract @Nullable SoundEvent attackSound();

    /** O {@code modifyDamageAmount}: as fraquezas e resistências, depois do teto de sete. */
    protected float modifyDamage(DamageSource fonte, float dano) {
        return dano;
    }

    /** O {@code isActionValid}: se esta ação pode começar agora. */
    public boolean isActionValid(GuardianAction ação) {
        return true;
    }

    public GuardianAction action() {
        return GuardianAction.of(this.entityData.get(AÇÃO));
    }

    /** Muda a ação e zera a conta de batidas; o cliente recebe a mudança e zera a dele. */
    public void setAction(GuardianAction ação) {
        this.entityData.set(AÇÃO, ação.ordinal());
        this.tempoNaAção = 0;
    }

    public int ticksInAction() {
        return this.tempoNaAção;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dado) {
        super.onSyncedDataUpdated(dado);
        if (AÇÃO.equals(dado)) {
            this.tempoNaAção = 0;
            this.onActionChanged(this.action());
        }
    }

    /** No cliente, quando a ação muda: o Guardião da Terra troca de braço a cada Golpe. */
    protected void onActionChanged(GuardianAction ação) {
    }

    @Override
    public void tick() {
        this.tempoNaAção++;
        if (!this.level().isClientSide() && this.tempoNaAção > 200) this.setAction(GuardianAction.IDLE);
        super.tick();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.barra.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        if (fonte.is(DamageTypes.IN_WALL)) {
            // o original quebrava os blocos em volta da origem do mundo, por engano; aqui são os do próprio Guardião
            BlockPos aqui = this.blockPosition();
            for (BlockPos onde : BlockPos.betweenClosed(aqui.offset(-1, 0, -1), aqui.offset(1, 2, 1))) {
                var estado = level.getBlockState(onde);
                if (!estado.isAir() && estado.getDestroySpeed(level, onde) >= 0.0f) level.destroyBlock(onde, true, this);
            }
            return false;
        }
        Entity direto = fonte.getDirectEntity();
        if (direto instanceof AbstractArrow flecha) {
            Entity atirou = flecha.getOwner();
            if (atirou != null && this.distanceToSqr(atirou) > LONGE) this.teleportTo(atirou.getX(), atirou.getY(), atirou.getZ());
            return false;
        }
        if (direto != null && !(direto instanceof Player) && this.distanceToSqr(direto) > LONGE) {
            this.teleportTo(direto.getX(), direto.getY(), direto.getZ());
        }
        dano = this.modifyDamage(fonte, Math.min(dano, TETO));
        if (dano <= 0.0f) {
            this.heal(-dano);
            return false;
        }
        if (super.hurtServer(level, fonte, dano)) {
            this.damageCooldownTime = 40;
            return true;
        }
        return false;
    }

    /** Silêncio não pega: as duas portas por onde um efeito entra. */
    @Override
    public boolean addEffect(MobEffectInstance efeito, @Nullable Entity fonte) {
        if (efeito.is(ArcanaEffects.SILENCE)) return false;
        return super.addEffect(efeito, fonte);
    }

    @Override
    public void forceAddEffect(MobEffectInstance efeito, @Nullable Entity fonte) {
        if (!efeito.is(ArcanaEffects.SILENCE)) super.forceAddEffect(efeito, fonte);
    }

    @Override
    public boolean removeWhenFarAway(double distância) {
        return false;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer quem) {
        super.startSeenByPlayer(quem);
        this.barra.setName(this.getDisplayName());
        this.barra.addPlayer(quem);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer quem) {
        super.stopSeenByPlayer(quem);
        this.barra.removePlayer(quem);
    }

    @Override
    public void setCustomName(@Nullable net.minecraft.network.chat.Component nome) {
        super.setCustomName(nome);
        this.barra.setName(this.getDisplayName());
    }

    @Override
    public int magicLevel() {
        return LEVEL;
    }

    @Override
    public float mana() {
        return this.mana;
    }

    @Override
    public void setMana(float quanto) {
        this.mana = Math.max(0.0f, Math.min(quanto, this.maxMana()));
    }

    @Override
    public float maxMana() {
        return Mana.maxManaFor(this.magicLevel());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putFloat("mana", this.mana);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.mana = entrada.getFloatOr("mana", this.maxMana());
        if (this.hasCustomName()) this.barra.setName(this.getDisplayName());
    }
}
