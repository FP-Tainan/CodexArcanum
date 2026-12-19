package net.thaumcraft.arcana.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.thaumcraft.arcana.Spell;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;

/**
 * O {@code EntityAIRangedAttackSpell}: com alvo, o bicho lança um feitiço pronto de até quinze blocos, vendo o
 * alvo, a cada tantas batidas. Perto e sem ter visto o alvo por mais de um segundo, fica parado; longe, ou
 * vendo há mais de um segundo, anda até um ponto a seis blocos do alvo, na conta do original. Se não acha
 * caminho, larga o alvo.
 */
public class RangedSpellGoal extends Goal {
    private static final double LONGE = 225.0;
    private final PathfinderMob dono;
    private final double passo;
    private final int intervalo;
    private final Spell feitiço;
    private final BooleanSupplier vale;
    private LivingEntity alvo;
    private int espera;
    private int visto;

    /**
     * @param vale se este feitiço está com o bicho: os magos só lançam os do livro que carregam
     */
    public RangedSpellGoal(PathfinderMob dono, double passo, int intervalo, Spell feitiço, BooleanSupplier vale) {
        this.dono = dono;
        this.passo = passo;
        this.intervalo = intervalo;
        this.feitiço = feitiço;
        this.vale = vale;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public RangedSpellGoal(PathfinderMob dono, double passo, int intervalo, Spell feitiço) {
        this(dono, passo, intervalo, feitiço, () -> true);
    }

    @Override
    public boolean canUse() {
        LivingEntity quem = this.dono.getTarget();
        if (quem == null || !quem.isAlive() || !this.vale.getAsBoolean()) return false;
        this.alvo = quem;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse() && !this.dono.getNavigation().isDone();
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
        double longe = this.dono.distanceToSqr(this.alvo.getX(), this.alvo.getBoundingBox().minY, this.alvo.getZ());
        boolean vê = this.dono.getSensing().hasLineOfSight(this.alvo);
        this.visto = vê ? this.visto + 1 : 0;
        if (longe <= LONGE && this.visto <= 20) {
            this.dono.getNavigation().stop();
        } else {
            double dz = this.alvo.getZ() - this.dono.getZ();
            double dx = this.alvo.getX() - this.dono.getX();
            double ângulo = -Math.atan2(dz, dx);
            double x = this.alvo.getX() + Math.cos(ângulo) * 6.0;
            double z = this.alvo.getZ() + Math.sin(ângulo) * 6.0;
            if (!this.dono.getNavigation().moveTo(x, this.alvo.getY(), z, this.passo)) {
                this.dono.getNavigation().stop();
                this.dono.setTarget(null);
                return;
            }
        }
        this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
        this.espera = Math.max(this.espera - 1, 0);
        if (this.espera <= 0 && longe <= LONGE && vê && this.dono.level() instanceof ServerLevel level) {
            ArcanaMobs.cast(level, this.dono, this.alvo, this.feitiço);
            this.dono.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            this.espera = this.intervalo;
        }
    }
}
