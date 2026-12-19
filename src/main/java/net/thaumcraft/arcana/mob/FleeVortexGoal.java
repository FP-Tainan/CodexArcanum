package net.thaumcraft.arcana.mob;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;

/**
 * O {@code EntityAIAvoidEntity} dos magos apontado para o Vórtice de Mana: vendo um a menos de dez blocos, foge
 * para longe dele, mais depressa quando está a menos de sete.
 */
public class FleeVortexGoal extends Goal {
    private final PathfinderMob dono;
    private final double longe;
    private final double passoLonge;
    private final double passoPerto;
    private ManaVortexEntity vórtice;
    private Path caminho;

    public FleeVortexGoal(PathfinderMob dono, double longe, double passoLonge, double passoPerto) {
        this.dono = dono;
        this.longe = longe;
        this.passoLonge = passoLonge;
        this.passoPerto = passoPerto;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        this.vórtice = this.dono.level().getEntitiesOfClass(ManaVortexEntity.class, this.dono.getBoundingBox().inflate(this.longe, 3.0, this.longe),
                        v -> this.dono.getSensing().hasLineOfSight(v)).stream()
                .min(Comparator.comparingDouble(this.dono::distanceToSqr)).orElse(null);
        if (this.vórtice == null) return false;
        Vec3 para = DefaultRandomPos.getPosAway(this.dono, 16, 7, this.vórtice.position());
        if (para == null || this.vórtice.distanceToSqr(para) < this.vórtice.distanceToSqr(this.dono)) return false;
        this.caminho = this.dono.getNavigation().createPath(para.x, para.y, para.z, 0);
        return this.caminho != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.dono.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.dono.getNavigation().moveTo(this.caminho, this.passoLonge);
    }

    @Override
    public void stop() {
        this.vórtice = null;
    }

    @Override
    public void tick() {
        if (this.vórtice == null) return;
        this.dono.getNavigation().setSpeedModifier(this.dono.distanceToSqr(this.vórtice) < 49.0 ? this.passoPerto : this.passoLonge);
    }
}
