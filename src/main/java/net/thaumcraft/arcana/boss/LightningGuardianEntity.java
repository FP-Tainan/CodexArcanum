package net.thaumcraft.arcana.boss;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Guardião do Raio</b>: o {@code EntityLightningGuardian}. Um vulto de armadura com o corpo de pura
 * eletricidade, de três metros. Tem 250 de vida e 18 de armadura.
 *
 * <p>Fere de longe com relâmpagos, enche o ar de estática que fere tudo a oito blocos, lança runas de raio e o
 * Embaralhar Sinapses, e, ferido, ergue o alvo no ar, castiga-o lá em cima, joga-o no chão e chama um raio. O
 * dano mágico o fere em dobro; o afogamento, quatro vezes; o raio o <b>cura</b>.
 *
 * <p>Nasce da efígie de raio, na chuva, sobre uma bateria de mana com duas grades de ferro.
 */
public class LightningGuardianEntity extends GuardianEntity {
    public LightningGuardianEntity(EntityType<? extends LightningGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(250.0, 18.0);
    }

    /** O {@code NPCSpells.lightningRune}: projétil que vira runa que explode em raio. */
    public static Spell lightningRune() {
        return new Spell(List.of(
                new Spell.Stage(Shapes.PROJECTILE, List.of(), List.of()),
                new Spell.Stage(Shapes.RUNE, List.of(), List.of()),
                new Spell.Stage(Shapes.AOE, List.of(Essences.LIGHTNING_DAMAGE), List.of(Modifiers.DAMAGE))));
    }

    /** O {@code NPCSpells.scrambleSynapses}: projétil de raio rápido que embaralha as sinapses de quem está em volta. */
    public static Spell scrambleSynapses() {
        return new Spell(List.of(
                new Spell.Stage(Shapes.PROJECTILE, List.of(Essences.LIGHTNING_DAMAGE), List.of(Modifiers.SPEED)),
                new Spell.Stage(Shapes.AOE, List.of(Essences.SCRAMBLE_SYNAPSES),
                        List.of(Modifiers.RADIUS, Modifiers.RADIUS, Modifiers.RADIUS, Modifiers.RADIUS, Modifiers.RADIUS))));
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(2, new LightningRod(this));
        this.goalSelector.addGoal(3, new Static(this));
        this.goalSelector.addGoal(3, new GuardianGoals.CastSpell(this, lightningRune(), 22, 27, 200, GuardianAction.CASTING));
        this.goalSelector.addGoal(3, new GuardianGoals.CastSpell(this, scrambleSynapses(), 45, 60, 300, GuardianAction.SMASH));
        this.goalSelector.addGoal(5, new Bolt(this));
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity alvo = this.getTarget();
        if (alvo != null && !this.level().isClientSide()) {
            if (this.action() != GuardianAction.LONG_CASTING) alvo.setNoGravity(false);
            if (this.distanceToSqr(alvo) > 64.0 && this.action() == GuardianAction.IDLE) this.getNavigation().moveTo(alvo, 0.5);
        }
    }

    @Override
    public void die(DamageSource fonte) {
        if (this.getTarget() != null) this.getTarget().setNoGravity(false);
        super.die(fonte);
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(ArcanaDamage.LIGHTNING) || fonte.is(DamageTypes.LIGHTNING_BOLT)) return -dano;
        if (fonte.is(DamageTypeTags.WITCH_RESISTANT_TO) || fonte.is(DamageTypes.INDIRECT_MAGIC)) dano *= 2.0f;
        if (fonte.is(DamageTypes.DROWN) || fonte.is(ArcanaDamage.DROWN)) dano *= 4.0f;
        return dano;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.LIGHTNING_GUARDIAN_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.LIGHTNING_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.LIGHTNING_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.LIGHTNING_GUARDIAN_DEATH;
    }

    private void tocar(SoundEvent som) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), som, SoundSource.HOSTILE, 1.0f,
                this.random.nextFloat() * 0.5f + 0.5f);
    }

    /** Fere com o raio do Ars Magica, que atravessa a armadura. */
    private void raio(ServerLevel level, LivingEntity quem, float dano) {
        quem.hurtServer(level, ArcanaDamage.lightning(level, this), dano);
    }

    /**
     * O {@code EntityAILightningBolt}: com o alvo à vista, um relâmpago na sétima batida; quatro em cada cinco
     * acertam, com três de dano, tiram o voo do jogador e o derrubam da montaria. Longe demais, vai atrás dele.
     */
    public static class Bolt extends GuardianGoals.Animated {
        public Bolt(LightningGuardianEntity dono) {
            super(dono, GuardianAction.STRIKE, 15);
        }

        @Override
        protected boolean shouldAnimate() {
            LivingEntity alvo = this.dono.getTarget();
            return !this.esperando() && alvo != null && this.dono.getSensing().hasLineOfSight(alvo);
        }

        @Override
        public void stop() {
            super.stop();
            this.espera(3);
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            this.dono.getLookControl().setLookAt(alvo, 30.0f, 30.0f);
            if (this.dono.ticksInAction() != 7 || !(this.dono.level() instanceof ServerLevel level)) return;
            LightningGuardianEntity raio = (LightningGuardianEntity) this.dono;
            if (this.dono.getSensing().hasLineOfSight(alvo)) {
                if (this.dono.distanceToSqr(alvo) > 400.0) {
                    this.dono.getNavigation().moveTo(alvo, 0.5);
                } else {
                    this.dono.getNavigation().stop();
                    if (this.dono.getRandom().nextDouble() > 0.2) {
                        raio.raio(level, alvo, 3.0f);
                        if (alvo instanceof Player gente) {
                            if (gente.getAbilities().flying) {
                                gente.getAbilities().flying = false;
                                gente.onUpdateAbilities();
                            }
                            if (gente.isPassenger()) gente.stopRiding();
                        }
                    }
                }
            }
            raio.tocar(ArcanaMobSounds.LIGHTNING_GUARDIAN_ATTACK);
        }
    }

    /**
     * O {@code EntityAIStatic}: com o alvo a oito blocos e à vista, carrega por cinco segundos; da sexagésima
     * sétima batida em diante, de quinze em quinze, e ao fim, fere com oito de raio tudo a oito blocos.
     */
    public static class Static extends GuardianGoals.Animated {
        public Static(LightningGuardianEntity dono) {
            super(dono, GuardianAction.CHARGE, 107);
        }

        @Override
        protected boolean shouldAnimate() {
            LivingEntity alvo = this.dono.getTarget();
            return !this.esperando() && alvo != null && this.dono.distanceToSqr(alvo) <= 64.0
                    && this.dono.getSensing().hasLineOfSight(alvo);
        }

        @Override
        public void stop() {
            this.descarga();
            super.stop();
            this.espera(50);
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            this.dono.getLookControl().setLookAt(alvo, 10.0f, 10.0f);
            int t = this.dono.ticksInAction();
            if (t == 20) ((LightningGuardianEntity) this.dono).tocar(ArcanaMobSounds.LIGHTNING_GUARDIAN_STATIC);
            if (t > 66 && t % 15 == 0 && this.dono.getSensing().hasLineOfSight(alvo)) this.descarga();
        }

        private void descarga() {
            if (!(this.dono.level() instanceof ServerLevel level)) return;
            LightningGuardianEntity raio = (LightningGuardianEntity) this.dono;
            for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, this.dono.getBoundingBox().inflate(8.0, 3.0, 8.0))) {
                if (quem != this.dono) raio.raio(level, quem, 8.0f);
            }
        }
    }

    /**
     * O {@code EntityAILightningRod}: só com três quartos da vida ou menos. Ergue o alvo seis blocos no ar em
     * três segundos, segura-o lá, castiga-o com três de raio por batida, joga-o no chão e chama um raio sobre ele.
     * Quanto mais vida tem, mais demora para repetir.
     */
    public static class LightningRod extends GuardianGoals.Animated {
        private @Nullable LivingEntity alvo;
        private @Nullable Vec3 começo;
        private boolean jogou;
        private boolean chamou;

        public LightningRod(LightningGuardianEntity dono) {
            super(dono, GuardianAction.LONG_CASTING, 173);
        }

        @Override
        protected boolean shouldAnimate() {
            LivingEntity quem = this.dono.getTarget();
            return !this.esperando() && this.dono.getHealth() <= this.dono.getMaxHealth() * 0.75f && quem != null
                    && this.dono.getSensing().hasLineOfSight(quem);
        }

        @Override
        public void stop() {
            if (this.alvo != null) this.alvo.setNoGravity(false);
            this.alvo = null;
            this.começo = null;
            this.jogou = false;
            this.chamou = false;
            float fator = this.dono.getHealth() / this.dono.getMaxHealth() + 0.1f;
            super.stop();
            this.espera((int) (500.0f * fator));
        }

        @Override
        public boolean canContinueToUse() {
            if (this.dono.ticksInAction() > 25 && (this.alvo == null || !this.alvo.isAlive() || this.começo == null)) return false;
            return super.canContinueToUse();
        }

        @Override
        public void tick() {
            if (!(this.dono.level() instanceof ServerLevel level)) return;
            LightningGuardianEntity raio = (LightningGuardianEntity) this.dono;
            int t = this.dono.ticksInAction();
            if (t <= 25) {
                this.alvo = this.dono.getTarget();
                if (this.alvo != null) this.começo = this.alvo.position();
                return;
            }
            if (this.alvo == null || this.começo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            if (t > 85 && t <= 150 && t % 20 == 0) raio.tocar(ArcanaMobSounds.LIGHTNING_GUARDIAN_ROD);
            if (t <= 85) {
                this.segura(this.começo.y + (t - 25) * 0.1);
                if (t == 30) raio.tocar(ArcanaMobSounds.LIGHTNING_GUARDIAN_ROD_START);
            } else if (t <= 150) {
                this.segura(this.começo.y + 6.0);
                if (t > 105) {
                    if (t > 115) raio.raio(level, this.alvo, 3.0f);
                    if (t % 20 == 0) raio.tocar(ArcanaMobSounds.LIGHTNING_GUARDIAN_IDLE);
                }
            } else if (t <= 158) {
                if (!this.jogou) {
                    this.alvo.setNoGravity(false);
                    this.alvo.push(0.0, -3.0, 0.0);
                    this.alvo.needsSync = true;
                    this.alvo.fallDistance = 5.0;
                    this.jogou = true;
                }
            } else if (t > 165 && !this.chamou) {
                this.chamou = true;
                LightningBolt relâmpago = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (relâmpago != null) {
                    relâmpago.snapTo(this.alvo.getX(), this.alvo.getY(), this.alvo.getZ());
                    level.addFreshEntity(relâmpago);
                }
            }
        }

        private void segura(double y) {
            this.alvo.setNoGravity(true);
            this.alvo.teleportTo(this.começo.x, y, this.começo.z);
            this.alvo.setDeltaMovement(Vec3.ZERO);
            this.alvo.resetFallDistance();
        }

        /** Só para as provas: quem está sendo erguido. */
        public @Nullable LivingEntity lifted() {
            return this.alvo;
        }
    }
}
