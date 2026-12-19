package net.thaumcraft.arcana.mob;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * O <b>Darkling</b>: o {@code EntityDarkling}. Um bichinho do Inferno, meio bloco de tudo, que anda em bando de
 * quatro a oito, pula em quem vê e morde.
 *
 * <p>De noite ele fica meio transparente e avermelhado, e quem tem Visão Verdadeira o vê inteiro. Bravo, ele
 * arreganha o focinho. O Aurem Negro não o puxa.
 */
public class DarklingEntity extends Monster {
    private static final EntityDataAccessor<Boolean> BRAVO =
            SynchedEntityData.defineId(DarklingEntity.class, EntityDataSerializers.BOOLEAN);

    public DarklingEntity(EntityType<? extends DarklingEntity> tipo, Level level) {
        super(tipo, level);
    }

    /** Sete de vida; o resto é o de base do 1.7.10. */
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 7.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BRAVO, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.6f));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 0.5, true));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.4));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Se tem em quem morder: é o que arreganha o focinho. */
    public boolean bravo() {
        return this.entityData.get(BRAVO);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide()) this.entityData.set(BRAVO, this.getTarget() != null);
        super.tick();
    }

    @Override
    protected InteractionResult mobInteract(Player quem, InteractionHand mão) {
        return InteractionResult.PASS;
    }
}
