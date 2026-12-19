package net.thaumcraft.arcana.mob;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.SpellFx;

/**
 * O <b>Vórtice de Mana</b>: o {@code EntityManaVortex}, que o Creeper de Mana deixa no lugar dele.
 *
 * <p>Vive de 50 a 300 batidas. Enquanto faltam mais de 30, puxa para si quem estiver em volta (três blocos e
 * mais um a cada 50 batidas de idade) e rouba de cada um um por cento da mana máxima por batida. Cinco batidas
 * antes de sumir, estoura: fere quem ele vê com meio por cento do que roubou, até cem.
 */
public class ManaVortexEntity extends Entity {
    private static final EntityDataAccessor<Integer> VIDA =
            SynchedEntityData.defineId(ManaVortexEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ROUBOU =
            SynchedEntityData.defineId(ManaVortexEntity.class, EntityDataSerializers.FLOAT);
    private float giro;
    private float tamanho;
    private boolean estourou;

    public ManaVortexEntity(EntityType<? extends ManaVortexEntity> tipo, Level level) {
        super(tipo, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VIDA, 50 + this.random.nextInt(250));
        builder.define(ROUBOU, 0.0f);
    }

    public int vida() {
        return this.entityData.get(VIDA);
    }

    public void setVida(int batidas) {
        this.entityData.set(VIDA, batidas);
    }

    public float roubou() {
        return this.entityData.get(ROUBOU);
    }

    public float giro() {
        return this.giro;
    }

    public float tamanho() {
        return this.tamanho;
    }

    /** O que o estouro fere: meio por cento do roubado, até cem; e, dividido por cem, a cor dos raios. */
    public float dano() {
        return Math.min(this.roubou() * 0.005f, 100.0f);
    }

    @Override
    public void tick() {
        super.tick();
        this.giro += 5.0f;
        int falta = this.vida() - this.tickCount;
        if (!this.level().isClientSide() && (this.isRemoved() || this.tickCount >= this.vida())) {
            this.discard();
            return;
        }
        if (falta <= 20) this.tamanho -= 0.05f;
        else if (this.tamanho < 0.99f) this.tamanho = (float) Math.sin(this.tickCount / 50.0f);

        double raio = 3.0 + Math.floor(this.tickCount / 50.0);
        AABB volta = this.getBoundingBox().inflate(raio, 2.0, raio);
        if (falta <= 5 && !this.estourou) {
            this.estourou = true;
            if (this.level() instanceof ServerLevel level) {
                float dano = this.dano();
                for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, volta)) {
                    if (this.vê(quem)) quem.hurtServer(level, level.damageSources().source(
                            net.minecraft.world.damagesource.DamageTypes.MAGIC, this), dano);
                }
                for (int i = 0; i < 360; i += 10) {
                    double a = Math.toRadians(i);
                    SpellFx.mote(level, 0xFF3D3DCC, this.position(),
                            new Vec3(Math.cos(a) * 0.7, 0.0, Math.sin(a) * 0.7), 0.0);
                }
            }
        }
        if (falta > 30 && this.level() instanceof ServerLevel level) {
            for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, volta)) {
                if (!this.vê(quem)) continue;
                float rouba = Math.min(ArcanaMobs.maxMana(quem) * 0.01f, ArcanaMobs.mana(quem));
                if (rouba > 0.0f) {
                    this.entityData.set(ROUBOU, this.roubou() + rouba);
                    ArcanaMobs.setMana(quem, ArcanaMobs.mana(quem) - rouba);
                }
                Vec3 rumo = new Vec3(quem.getX() - this.getX(), quem.getY() - this.getY(), quem.getZ() - this.getZ())
                        .normalize().scale(-0.075);
                quem.push(rumo.x, rumo.y, rumo.z);
                if (this.tickCount % 4 == 0) {
                    SpellFx.mote(level, Affinity.ARCANE.color, quem.position().add(0.0, quem.getBbHeight() / 2.0, 0.0),
                            this.position().subtract(quem.position()).scale(0.1), 0.0);
                }
            }
        }
    }

    /** Se não há bloco entre ele e os olhos de quem: o raio que o original traçava. */
    private boolean vê(LivingEntity quem) {
        var bate = this.level().clip(new ClipContext(this.position(), ArcanaMobs.olhos(quem),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return bate.getType() == HitResult.Type.MISS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float quanto) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        saída.putInt("ticksToExist", this.vida());
        saída.putFloat("manaStolen", this.roubou());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        this.setVida(entrada.getIntOr("ticksToExist", this.vida()));
        this.entityData.set(ROUBOU, entrada.getFloatOr("manaStolen", 0.0f));
    }
}
