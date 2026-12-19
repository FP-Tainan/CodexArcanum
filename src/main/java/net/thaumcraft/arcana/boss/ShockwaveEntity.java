package net.thaumcraft.arcana.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaEntities;

/**
 * A <b>onda de choque</b> da Pancada: o {@code EntityShockwave}. Uma faixa rente ao chão, de três blocos de largura,
 * que corre em linha reta por três segundos levantando lascas do chão. Quem joga e é tocado por ela leva dois de
 * dano.
 *
 * <p>Não é guardada: some quando o mundo fecha, como no original, que não guardava nem a direção.
 */
public class ShockwaveEntity extends Entity {
    private float rapidez;
    private float ângulo;

    public ShockwaveEntity(EntityType<? extends ShockwaveEntity> tipo, Level level) {
        super(tipo, level);
    }

    public ShockwaveEntity(Level level, LivingEntity quem) {
        this(ArcanaEntities.SHOCKWAVE, level);
    }

    /** O {@code setMoveSpeedAndAngle}: a rapidez por batida e o rumo, em graus. */
    public void mover(float rapidez, float graus) {
        this.rapidez = rapidez;
        this.ângulo = (float) Math.toRadians(graus);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= 60) {
            this.discard();
            return;
        }
        if (this.level().isClientSide()) {
            BlockPos embaixo = BlockPos.containing(this.getX(), this.getY() - 0.2, this.getZ());
            BlockState chão = this.level().getBlockState(embaixo);
            if (!chão.isAir()) {
                for (int i = 0; i < 5; i++) {
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, chão),
                            this.getX() + (this.random.nextFloat() - 0.5) * this.getBbWidth(), this.getBoundingBox().minY + 0.1,
                            this.getZ() + (this.random.nextFloat() - 0.5) * this.getBbWidth(), 0.0, 1.5, 0.0);
                }
            }
            return;
        }
        this.move(MoverType.SELF, new net.minecraft.world.phys.Vec3(Math.cos(this.ângulo) * this.rapidez, 0.0,
                Math.sin(this.ângulo) * this.rapidez));
        if (this.level() instanceof ServerLevel level) {
            for (Player gente : level.getEntitiesOfClass(Player.class, this.getBoundingBox())) {
                gente.hurtServer(level, level.damageSources().generic(), 2.0f);
            }
        }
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
