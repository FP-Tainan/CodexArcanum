package net.thaumcraft.arcana.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.SpellFx;

import java.util.EnumSet;

/**
 * O <b>Elemental de Mana</b>: o {@code EntityManaElemental}. Um gigante lento, de dois blocos e meio, que vive
 * da própria mana: quando ela acaba, ele se desfaz.
 *
 * <p>Ele tem a mana de um mago de nível 15 — 1248 — e ela só desce de fora: o Dreno de Mana e o Vórtice de
 * Mana a puxam. De até cinco blocos, vendo o alvo, solta um facho a cada 35 batidas que erra quatro vezes em
 * dez; quando acerta, fere um ponto e rouba dez de mana por nível de quem levou.
 */
public class ManaElementalEntity extends Monster implements ManaHolder {
    /** O nível de magia do original. */
    public static final int LEVEL = 15;
    private float mana = Mana.maxManaFor(LEVEL);

    public ManaElementalEntity(EntityType<? extends ManaElementalEntity> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.ARMOR, 12.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new Dreno(this, 0.25, 35, 1, 10));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.2));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.2));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public int magicLevel() {
        return LEVEL;
    }

    @Override
    public float maxMana() {
        return Mana.maxManaFor(LEVEL);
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
    public void tick() {
        // sem mana, ele se desfaz
        if (this.level() instanceof ServerLevel level && this.mana <= 0.0f && this.isAlive()) {
            this.hurtServer(level, this.damageSources().magic(), 500.0f);
        }
        super.tick();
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
    }

    /**
     * O {@code EntityAIManaDrainBolt}: de até cinco blocos, vendo o alvo, um facho a cada tantas batidas. Erra
     * 43 em 100 (10 em 100 com Velocidade). Acertando, fere e rouba mana pelo nível de quem levou; roubando mais
     * de cem, cura um ponto e, no difícil, deixa o alvo lento e o bicho ligeiro por dois segundos.
     */
    public static final class Dreno extends Goal {
        private static final double PERTO = 25.0;
        private final PathfinderMob dono;
        private final double passo;
        private final int intervalo;
        private final int dano;
        private final int porNível;
        private LivingEntity alvo;
        private int espera;
        private int vendo;

        public Dreno(PathfinderMob dono, double passo, int intervalo, int dano, int porNível) {
            this.dono = dono;
            this.passo = passo;
            this.intervalo = intervalo;
            this.dano = dano;
            this.porNível = porNível;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity quem = this.dono.getTarget();
            if (quem == null) return false;
            this.alvo = quem;
            return true;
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
            if (longe <= PERTO && this.vendo >= 20) this.dono.getNavigation().stop();
            else this.dono.getNavigation().moveTo(this.alvo, this.passo);
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            this.espera = Math.max(this.espera - 1, 0);
            if (this.espera <= 0 && longe <= PERTO && vê && this.dono.level() instanceof ServerLevel level) {
                facho(level, this.dono, this.alvo, this.dano, this.porNível);
                this.espera = this.intervalo;
            }
        }
    }

    /** Um facho só; devolve se acertou. */
    public static boolean facho(ServerLevel level, LivingEntity quem, LivingEntity alvo, int dano, int porNível) {
        int erra = quem.hasEffect(MobEffects.SPEED) ? 10 : 43;
        var de = ArcanaMobs.olhos(quem);
        if (level.getRandom().nextInt(100) < erra) {
            var até = ArcanaMobs.olhos(alvo).add(level.getRandom().nextFloat() - 0.5,
                    level.getRandom().nextFloat() - 0.5, level.getRandom().nextFloat() - 0.5);
            SpellFx.chain(level, Affinity.ARCANE.color, de, até);
            return false;
        }
        SpellFx.chain(level, Affinity.ARCANE.color, de, ArcanaMobs.olhos(alvo));
        float rouba = porNível * ArcanaMobs.magicLevel(alvo);
        ArcanaMobs.setMana(alvo, ArcanaMobs.mana(alvo) - rouba);
        alvo.hurtServer(level, level.damageSources().indirectMagic(quem, quem), dano);
        if (rouba > 100.0f) {
            quem.heal(1.0f);
            if (level.getDifficulty() == Difficulty.HARD) {
                alvo.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, true, true));
                quem.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 3, true, true));
            }
        }
        return true;
    }
}
