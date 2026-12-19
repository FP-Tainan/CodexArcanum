package net.thaumcraft.arcana.mob;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.registry.TCParticles;

import java.util.EnumSet;

/**
 * O <b>Elemental de Água</b>: o {@code EntityWaterElemental}. Mora na beira do mar e dos rios e não passeia:
 * fica parado até ver alguém.
 *
 * <p>Não fere com o golpe. Encosta, joga o alvo para cima e para trás e lhe põe a <b>Cova d'Água</b> por cinco
 * segundos, que puxa para o fundo quem cair na água. Solta bolhas que sobem.
 */
public class WaterElementalEntity extends Monster {
    public WaterElementalEntity(EntityType<? extends WaterElementalEntity> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new Golpe(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        if (this.level().isClientSide() && this.random.nextBoolean()) {
            this.level().addParticle(ColorParticleOption.create(TCParticles.SPELL, 0xFF3F76E4),
                    this.getX() + this.random.nextFloat() * 0.2 - 0.1, this.getY() + 1.1,
                    this.getZ() + this.random.nextFloat() * 0.4 - 0.2, 0.0, 0.1, 0.0);
        }
        super.tick();
    }

    /**
     * O {@code EntityAIWaterElementalAttack}: anda até o jogador e, encostado, o joga longe e lhe põe a Cova
     * d'Água. Só persegue gente: outro bicho que o fira vira alvo, mas ele não vai atrás.
     */
    static final class Golpe extends Goal {
        private static final double PASSO = 0.46;
        private final WaterElementalEntity dono;
        private LivingEntity alvo;
        private int espera;
        private int repensa;

        Golpe(WaterElementalEntity dono) {
            this.dono = dono;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!(this.dono.getTarget() instanceof Player gente) || !gente.isAlive()) return false;
            this.alvo = gente;
            return this.dono.getNavigation().createPath(gente, 0) != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.dono.getTarget() != null && this.alvo != null && this.alvo.isAlive()
                    && !this.dono.getNavigation().isDone();
        }

        @Override
        public void start() {
            this.dono.getNavigation().moveTo(this.alvo, PASSO);
            this.repensa = 0;
        }

        @Override
        public void stop() {
            this.alvo = null;
            this.dono.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            if (this.dono.getSensing().hasLineOfSight(this.alvo) && --this.repensa <= 0) {
                this.repensa = 4 + this.dono.getRandom().nextInt(7);
                this.dono.getNavigation().moveTo(this.alvo, PASSO);
            }
            this.espera = Math.max(this.espera - 1, 0);
            double alcance = this.dono.getBbWidth() * 2.0f * this.dono.getBbWidth() * 2.0f;
            if (this.dono.distanceToSqr(this.alvo.getX(), this.alvo.getY(), this.alvo.getZ()) <= alcance
                    && this.espera <= 0) {
                this.espera = 20;
                joga(this.dono, this.alvo);
            }
        }
    }

    /** O empurrão do golpe, com o que um jogador sentia no original: o que o pacote de velocidade somava. */
    public static void joga(LivingEntity quem, LivingEntity alvo) {
        double dx = quem.getX() - alvo.getX();
        double dz = quem.getZ() - alvo.getZ();
        while (dx * dx + dz * dz < 1.0e-4) {
            dx = (Math.random() - Math.random()) * 0.01;
            dz = (Math.random() - Math.random()) * 0.01;
        }
        double plano = Math.sqrt(dx * dx + dz * dz);
        float força = 0.4f;
        Vec3 ia = alvo.getDeltaMovement().scale(0.5);
        double my = Math.min(ia.y + força, força);
        alvo.push(-dx / plano * força + ia.x, my, -dz / plano * força + ia.z);
        alvo.addEffect(new MobEffectInstance(ArcanaEffects.WATERY_GRAVE, 100, 1));
    }
}
