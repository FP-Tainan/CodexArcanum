package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellEffectEntity;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;

/**
 * O <b>Guardião do Fogo</b> ({@code EntityFireGuardian}): uma serpente de fogo que flutua, 250 de vida e 17 de
 * armadura.
 *
 * <p>Faz chover fogo em volta de si, cospe fogo como um lança-chamas, derrete a armadura e atira bolas de fogo.
 * E <b>mergulha</b>: salta, cai de cabeça e some debaixo da terra, onde nada o fere, até sair numa explosão de
 * fogo. Três golpes durante o mergulho o tiram de lá. Quem chega a três blocos dele se queima sempre.
 *
 * <p>O fogo o cura em vez de feri-lo; o afogamento fere o dobro e o gelo, um terço.
 */
public class FireGuardianEntity extends GuardianEntity {
    private static final EntityDataAccessor<Boolean> DEBAIXO = SynchedEntityData.defineId(FireGuardianEntity.class, EntityDataSerializers.BOOLEAN);

    private int golpes;

    public FireGuardianEntity(EntityType<? extends FireGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(250.0, 17.0);
    }

    /** O {@code NPCSpells.meltArmor}: um projétil que derrete a armadura. */
    public static Spell meltArmor() {
        return new Spell(List.of(new Spell.Stage(Shapes.PROJECTILE, List.of(Essences.MELT_ARMOR), List.of())));
    }

    /** O {@code NPCSpells.fireBolt}: um projétil de fogo que põe fogo. */
    public static Spell fireBolt() {
        return new Spell(List.of(new Spell.Stage(Shapes.PROJECTILE, List.of(Essences.FIRE_DAMAGE, Essences.IGNITION), List.of())));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(DEBAIXO, false);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new FireRain(this));
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(2, new Dive(this));
        this.goalSelector.addGoal(2, new GuardianGoals.CastSpell(this, meltArmor(), 12, 23, 40, GuardianAction.CASTING));
        this.goalSelector.addGoal(3, new Flamethrower(this));
        this.goalSelector.addGoal(4, new GuardianGoals.CastSpell(this, fireBolt(), 12, 23, 5, GuardianAction.CASTING));
    }

    /** Se está debaixo da terra, depois de cair do mergulho. */
    public boolean isUnderground() {
        return this.entityData.get(DEBAIXO);
    }

    private void setUnderground(boolean está) {
        this.entityData.set(DEBAIXO, está);
    }

    /** Quantos golpes levou neste mergulho. */
    public int hitsWhileDiving() {
        return this.golpes;
    }

    /** O mergulho começa com um salto; qualquer outra ação o traz de volta à superfície. */
    @Override
    public void setAction(GuardianAction ação) {
        super.setAction(ação);
        if (ação == GuardianAction.SPINNING) {
            this.push(0.0, 1.5, 0.0);
        } else {
            this.golpes = 0;
            this.setUnderground(false);
        }
    }

    /** Debaixo da terra ele não arde à vista. */
    @Override
    public boolean displayFireAnimation() {
        return !this.isUnderground();
    }

    @Override
    public void tick() {
        if (this.level() instanceof ServerLevel level) {
            if (this.action() == GuardianAction.SPINNING && this.ticksInAction() == 30) this.nova(level);
            if (this.action() == GuardianAction.LONG_CASTING && this.ticksInAction() == 14) this.playSound(ArcanaMobSounds.FIRE_GUARDIAN_FLAMETHROWER, 1.0f, 1.0f);
            if (this.action() == GuardianAction.LONG_CASTING && this.ticksInAction() > 13) {
                if (this.getTarget() != null) this.getLookControl().setLookAt(this.getTarget(), 10.0f, 10.0f);
                this.flamethrower(level);
            }
            this.flameShield(level);
        } else if (this.action() == GuardianAction.LONG_CASTING && this.ticksInAction() > 13) {
            // as chamas que saem da boca, para a frente
            Vec3 olha = this.getViewVector(1.0f);
            for (int i = 0; i < 3; i++) {
                this.level().addParticle(ParticleTypes.FLAME, this.getX() + olha.x * 1.5, this.getY() + 3.0, this.getZ() + olha.z * 1.5,
                        olha.x * 0.4 + this.random.nextGaussian() * 0.05, this.random.nextGaussian() * 0.05,
                        olha.z * 0.4 + this.random.nextGaussian() * 0.05);
            }
        }
        super.tick();
    }

    /** A explosão de quando sai da terra: cinco de fogo em quem está em volta e abaixo. */
    private void nova(ServerLevel level) {
        AABB caixa = this.getBoundingBox().inflate(2.5).expandTowards(0.0, -3.0, 0.0);
        for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, caixa, e -> e != this)) {
            quem.hurtServer(level, ArcanaDamage.fire(level, this), 5.0f);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() - 1.0, this.getZ(), 12, 2.0, 0.5, 2.0, 0.0);
        this.playSound(ArcanaMobSounds.FIRE_GUARDIAN_NOVA, 1.0f, 1.0f);
    }

    /** O lança-chamas: cinco de fogo em quem está à frente, até três blocos. */
    private void flamethrower(ServerLevel level) {
        Vec3 olha = this.getViewVector(1.0f);
        AABB caixa = this.getBoundingBox().inflate(2.5).expandTowards(olha.x * 3.0, 0.0, olha.z * 3.0);
        for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, caixa, e -> e != this)) {
            quem.hurtServer(level, ArcanaDamage.fire(level, this), 5.0f);
        }
    }

    /** O escudo de chamas: todo jogador a três blocos leva dois de fogo. */
    private void flameShield(ServerLevel level) {
        for (Player quem : level.players()) {
            if (this.distanceToSqr(quem) < 9.0) quem.hurtServer(level, ArcanaDamage.fire(level, this), 2.0f);
        }
    }

    /** Caindo do salto do mergulho, ele entra na terra em vez de se ferir. */
    @Override
    public boolean causeFallDamage(double distância, float multiplicador, DamageSource fonte) {
        if (this.action() == GuardianAction.SPINNING) {
            this.setUnderground(true);
            return false;
        }
        return super.causeFallDamage(distância, multiplicador, fonte);
    }

    private static boolean fogo(DamageSource fonte) {
        return fonte.is(ArcanaDamage.FIRE) || fonte.is(DamageTypeTags.IS_FIRE);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        if (fogo(fonte)) {
            this.heal(dano);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 4, 0.5, 0.5, 0.5, 0.0);
            return false;
        }
        if (this.isUnderground() && this.action() != GuardianAction.SPINNING) return false;
        if (this.action() == GuardianAction.SPINNING) this.golpes++;
        return super.hurtServer(level, fonte, dano);
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(DamageTypes.DROWN) || fonte.is(ArcanaDamage.DROWN)) return dano * 2.0f;
        if (fonte.is(ArcanaDamage.FROST)) return dano / 3.0f;
        return dano;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.FIRE_GUARDIAN_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.FIRE_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.FIRE_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.FIRE_GUARDIAN_DEATH;
    }

    /**
     * A <b>Chuva de Fogo</b> ({@code EntityAIFireRain}): na batida 12 de lançar, abre em volta de si uma Chuva de
     * Fogo de dez blocos que dura quinze segundos. Descansa 150 perguntas.
     */
    public static class FireRain extends GuardianGoals.Base {
        private int batidas;

        public FireRain(GuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || this.dono.getTarget() == null) return false;
            this.batidas = 0;
            this.dono.setAction(GuardianAction.CASTING);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.batidas < 23;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.dono.action() != GuardianAction.CASTING) this.dono.setAction(GuardianAction.CASTING);
            this.batidas++;
            if (this.batidas == 12 && this.dono.level() instanceof ServerLevel level) {
                var chuva = new SpellEffectEntity(level, this.dono, Spell.of(Shapes.SELF), SpellEffectEntity.Kind.FIRE_RAIN);
                chuva.setWeather(SpellEffectEntity.Kind.FIRE_RAIN);
                chuva.setRadius(10.0f);
                chuva.setLife(300);
                chuva.snapTo(this.dono.position());
                level.addFreshEntity(chuva);
            }
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(150);
        }
    }

    /**
     * O <b>mergulho</b> ({@code EntityAIDive}): salta, persegue o alvo e, perto dele, mergulha de novo a cada dois
     * segundos. Acaba com três golpes ou sem alvo, e descansa 300 perguntas.
     */
    public static class Dive extends GuardianGoals.Base {
        private final FireGuardianEntity fogo;

        public Dive(FireGuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE));
            this.fogo = dono;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || this.dono.getTarget() == null) return false;
            this.dono.setAction(GuardianAction.SPINNING);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo() && this.fogo.hitsWhileDiving() < 3 && this.dono.action() == GuardianAction.SPINNING;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            this.dono.getNavigation().moveTo(alvo, 0.75);
            if (this.dono.ticksInAction() > 40 && this.dono.distanceToSqr(alvo) < 64.0) this.dono.setAction(GuardianAction.SPINNING);
        }

        @Override
        public void stop() {
            this.espera(300);
            this.dono.setAction(GuardianAction.IDLE);
        }
    }

    /**
     * O <b>lança-chamas</b> ({@code EntityAIFlamethrower}): longe, ele chega a quatro blocos do alvo; perto, para e
     * cospe fogo por quatro segundos. Descansa 40 perguntas.
     */
    public static class Flamethrower extends GuardianGoals.Base {
        public Flamethrower(GuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !this.esperando() && this.dono.action() == GuardianAction.IDLE && this.dono.getTarget() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo() && this.dono.ticksInAction() <= 80;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            if (this.dono.distanceToSqr(alvo) < 64.0) {
                if (this.dono.action() != GuardianAction.LONG_CASTING) this.dono.setAction(GuardianAction.LONG_CASTING);
                this.dono.getLookControl().setLookAt(alvo, 10.0f, 10.0f);
                this.dono.getNavigation().stop();
            } else {
                Vec3 rumo = this.dono.position().subtract(alvo.position()).multiply(1.0, 0.0, 1.0).normalize().scale(4.0);
                this.dono.getNavigation().moveTo(alvo.getX() + rumo.x, alvo.getY(), alvo.getZ() + rumo.z, 0.5);
            }
        }

        @Override
        public void stop() {
            this.espera(40);
            this.dono.setAction(GuardianAction.IDLE);
        }
    }
}
