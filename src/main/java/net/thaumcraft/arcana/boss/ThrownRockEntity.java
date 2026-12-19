package net.thaumcraft.arcana.boss;

import java.util.UUID;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEntities;
import org.jetbrains.annotations.Nullable;

/**
 * A <b>pedra</b> que o Guardião da Terra arranca do chão e atira: o {@code EntityThrownRock} comum (o mesmo arquivo
 * do original servia à estrela cadente e ao meteoro, que aqui já são entidades à parte).
 *
 * <p>Sai dos olhos do Guardião a dois blocos por batida, em linha reta, sem cair. A primeira criatura viva no
 * caminho leva <b>dez</b> de dano; um bloco a desfaz. Atravessa quem a atirou, dura cinco segundos e some se quem
 * a atirou morrer.
 */
public class ThrownRockEntity extends Entity {
    private @Nullable UUID quem;
    private @Nullable LivingEntity atirador;

    public ThrownRockEntity(EntityType<? extends ThrownRockEntity> tipo, Level level) {
        super(tipo, level);
        this.noPhysics = true;
    }

    /** O construtor do original: dos olhos de quem atira, virada para onde ele olha, à rapidez dada. */
    public ThrownRockEntity(Level level, LivingEntity quem, double rapidez) {
        this(ArcanaEntities.THROWN_ROCK, level);
        this.atirador = quem;
        this.quem = quem.getUUID();
        float yaw = quem.getYRot() * Mth.DEG_TO_RAD;
        float pitch = quem.getXRot() * Mth.DEG_TO_RAD;
        this.setPos(quem.getX() - Mth.cos(yaw) * 0.16, quem.getEyeY() - 0.1, quem.getZ() - Mth.sin(yaw) * 0.16);
        Vec3 rumo = new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch)).normalize();
        rumo = rumo.add(this.random.nextGaussian() * 0.0075 * rapidez, this.random.nextGaussian() * 0.0075 * rapidez,
                this.random.nextGaussian() * 0.0075 * rapidez).scale(rapidez);
        this.setDeltaMovement(rumo);
        this.vira(rumo);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    private void vira(Vec3 rumo) {
        this.setYRot((float) (Mth.atan2(rumo.x, rumo.z) * Mth.RAD_TO_DEG));
        this.setXRot((float) (Mth.atan2(rumo.y, rumo.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    public @Nullable LivingEntity thrower() {
        if (this.atirador == null && this.quem != null && this.level() instanceof ServerLevel level
                && level.getEntity(this.quem) instanceof LivingEntity achou) {
            this.atirador = achou;
        }
        return this.atirador;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            LivingEntity dono = this.thrower();
            if (dono == null || !dono.isAlive() || this.tickCount > 100) {
                this.discard();
                return;
            }
        }
        Vec3 anda = this.getDeltaMovement();
        Vec3 de = this.position();
        Vec3 para = de.add(anda);
        HitResult acerto = this.level().clip(new ClipContext(de, para, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (acerto.getType() != HitResult.Type.MISS) para = acerto.getLocation();
        LivingEntity dono = this.atirador;
        int idade = this.tickCount;
        EntityHitResult bicho = ProjectileUtil.getEntityHitResult(this.level(), this, de, para,
                this.getBoundingBox().expandTowards(anda).inflate(1.0),
                e -> e.isPickable() && (e != dono || idade >= 25), 0.3f);
        if (bicho != null) acerto = bicho;
        if (acerto.getType() != HitResult.Type.MISS && this.level() instanceof ServerLevel level && this.bate(level, acerto)) return;
        this.setPos(de.add(anda));
        this.vira(anda);
        this.setYRot(Mth.rotLerp(0.2f, this.yRotO, this.getYRot()));
        this.setXRot(Mth.rotLerp(0.2f, this.xRotO, this.getXRot()));
    }

    /** O {@code HitObject}: diz se a pedra acabou. */
    private boolean bate(ServerLevel level, HitResult acerto) {
        if (acerto instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity vivo) {
            LivingEntity dono = this.thrower();
            if (vivo == dono || dono == null) return false;
            vivo.hurtServer(level, level.damageSources().mobAttack(dono), 10.0f);
        }
        this.discard();
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float quanto) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
    }
}
