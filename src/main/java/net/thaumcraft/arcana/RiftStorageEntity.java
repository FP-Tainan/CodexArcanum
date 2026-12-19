package net.thaumcraft.arcana;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * A <b>Fenda</b> aberta: o {@code EntityRiftStorage} do Ars Magica 2.
 *
 * <p>Um redemoinho parado no ar, que dura um minuto. Clicar nele abre o depósito de quem clicou, com uma, três ou
 * seis fileiras conforme a força com que ela foi aberta. Clicar agachado fecha a Fenda em um segundo. Ela não se
 * fere nem se empurra.
 */
public class RiftStorageEntity extends Entity {
    /** Um minuto, como no original. */
    public static final int LIFE = 1200;
    /** Quanto ela leva para fechar quando se pede. */
    public static final int CLOSING = 20;

    private static final EntityDataAccessor<Integer> LEVEL =
            SynchedEntityData.defineId(RiftStorageEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TTL =
            SynchedEntityData.defineId(RiftStorageEntity.class, EntityDataSerializers.INT);

    public RiftStorageEntity(EntityType<? extends RiftStorageEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static RiftStorageEntity open(ServerLevel level, Vec3 onde, int nível) {
        RiftStorageEntity fenda = new RiftStorageEntity(ArcanaEntities.RIFT_STORAGE, level);
        fenda.setStorageLevel(nível);
        fenda.setPos(onde.x, onde.y, onde.z);
        level.addFreshEntity(fenda);
        return fenda;
    }

    public int storageLevel() {
        return this.entityData.get(LEVEL);
    }

    public void setStorageLevel(int nível) {
        this.entityData.set(LEVEL, Math.clamp(nível, 1, 3));
    }

    /** Até que batida ela vive. */
    public int ticksToLive() {
        return this.entityData.get(TTL);
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        if (!this.level().isClientSide() && this.tickCount >= this.ticksToLive()) this.discard();
    }

    /** O tamanho do redemoinho: cresce ao abrir e encolhe no último segundo. Só para o desenho. */
    public float scale(float partial) {
        float t = this.tickCount + partial;
        float falta = this.ticksToLive() - t;
        if (falta <= CLOSING) return Math.max(0.0f, falta / CLOSING);
        return Math.min(1.0f, (float) Math.sin(Math.min(t / 50.0, Math.PI / 2)));
    }

    /** E o giro, do original. */
    public float rotation(float partial) {
        float t = this.tickCount + partial;
        return (float) (t * 0.5 - 100.0 * Math.cos(t / 100.0));
    }

    @Override
    public InteractionResult interact(Player quem, InteractionHand mão, Vec3 onde) {
        if (this.level().isClientSide()) return InteractionResult.SUCCESS;
        if (quem.isShiftKeyDown()) {
            this.entityData.set(TTL, Math.min(this.ticksToLive(), this.tickCount + CLOSING));
            return InteractionResult.SUCCESS;
        }
        int fileiras = RiftStorage.rows(this.storageLevel());
        quem.openMenu(new SimpleMenuProvider((id, mochila, gente) -> new ChestMenu(
                switch (fileiras) {
                    case 3 -> MenuType.GENERIC_9x3;
                    case 6 -> MenuType.GENERIC_9x6;
                    default -> MenuType.GENERIC_9x1;
                }, id, mochila, new RiftStorage.Open(gente, this), fileiras),
                Component.translatable("container.thaumcraft.rift_storage")));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LEVEL, 1);
        builder.define(TTL, LIFE);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("storage_level", this.storageLevel());
        output.putInt("ticks_to_live", this.ticksToLive() - this.tickCount);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.setStorageLevel(input.getIntOr("storage_level", 1));
        this.entityData.set(TTL, input.getIntOr("ticks_to_live", LIFE));
    }
}
