package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>meteoro de pedra-da-lua</b>: a {@code EntityThrownRock} do Ars Magica 2 no feitio de meteoro.
 *
 * <p>Cai do teto do mundo na direção do alvo, devagar de lado e depressa para baixo, deixando fumaça. Ao
 * bater num bloco explode (uma explosão pequena, de 0,8, que quebra o chão) e deixa de uma a seis pedras
 * em volta, das quais a primeira é sempre minério de pedra-da-lua e as outras, meio a meio, minério ou pedra.
 */
public class MoonstoneMeteorEntity extends Entity {
    private @Nullable Vec3 target;

    public MoonstoneMeteorEntity(EntityType<? extends MoonstoneMeteorEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setTarget(Vec3 alvo) {
        this.target = alvo;
    }

    public @Nullable Vec3 target() {
        return this.target;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder construtor) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.target != null) {
            double dx = this.getX() - this.target.x;
            double dy = this.getY() - this.target.y;
            double dz = this.getZ() - this.target.z;
            double ângulo = Math.atan2(dz, dx);
            double vertical = Math.atan2(dy, Math.sqrt(dx * dx + dz * dz));
            this.setDeltaMovement(-Math.cos(ângulo) * 0.2, -Math.sin(vertical) * 2.5, -Math.sin(ângulo) * 0.2);
        }
        Vec3 de = this.position();
        Vec3 para = de.add(this.getDeltaMovement());
        BlockHitResult bateu = this.level().clip(new ClipContext(de, para, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, this));
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
        if (bateu.getType() == HitResult.Type.BLOCK && this.level() instanceof ServerLevel servidor) {
            this.impact(servidor, bateu.getLocation());
            return;
        }
        this.setPos(para);
        if (this.getY() < this.level().getMinY() - 16) this.discard();
    }

    private void impact(ServerLevel level, Vec3 onde) {
        Vec3 alvo = this.target == null ? onde : this.target;
        level.explode(this, alvo.x, alvo.y, alvo.z, 0.8f, Level.ExplosionInteraction.TNT);
        int quantas = this.random.nextInt(6) + 1;
        BlockPos centro = BlockPos.containing(alvo);
        for (int i = 0; i < quantas; i++) this.ore(level, centro, i == 0);
        this.discard();
    }

    /** O {@code generateSurfaceOreAtOffset}: sobe até achar ar, e ali põe minério ou pedra. */
    private void ore(ServerLevel level, BlockPos centro, boolean certo) {
        BlockPos.MutableBlockPos onde = centro.offset(this.random.nextInt(4) - 2, 0, this.random.nextInt(4) - 2).mutable();
        while (!level.isEmptyBlock(onde) && onde.getY() < level.getMaxY()) onde.move(0, 1, 0);
        if (this.random.nextInt(4) >= 2 && !certo) level.setBlock(onde, Blocks.STONE.defaultBlockState(), 2);
        else level.setBlock(onde, ArcanaBlocks.ORES.get("moonstone").defaultBlockState(), 2);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float quanto) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distância) {
        return distância < 65536.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        this.target = entrada.read("target", Vec3.CODEC).orElse(null);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        if (this.target != null) saída.store("target", Vec3.CODEC, this.target);
    }
}
