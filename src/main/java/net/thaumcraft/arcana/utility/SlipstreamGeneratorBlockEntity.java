package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import net.thaumcraft.registry.TCParticles;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Gerador de Corrente</b>: o {@code TileEntitySlipstreamGenerator}.
 *
 * <p>Uma coluna de ar de um bloco de largura e {@value #HEIGHT} de altura, em cima dele. Quem está nela, com
 * Etherium no gerador, flutua: a queda para, e quem olha para cima sobe e quem olha para baixo desce, mais depressa
 * quanto mais inclinado; agachado, fica parado. Gasta 0,25 por pessoa a cada batida, do Etherium mais farto.
 *
 * <p>Uma parede no meio do caminho corta a coluna para quem está do outro lado.
 */
public class SlipstreamGeneratorBlockEntity extends PoweredBlockEntity {
    public static final int CAPACITY = 100;
    public static final int CHARGE_RATE = 12;
    public static final int HEIGHT = 50;
    public static final float COST = 0.25f;

    /** Se há Etherium para uma batida: o servidor decide e conta ao cliente, que é quem mexe em quem flutua. */
    private boolean powered;

    public SlipstreamGeneratorBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.SLIPSTREAM_GENERATOR_ENTITY, onde, feitio, CAPACITY);
    }

    public boolean powered() {
        return this.powered;
    }

    @Override
    public boolean canProvidePower(PowerType type) {
        return false;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    /** O {@code playerIsValid}: dentro da coluna, e sem parede entre o gerador e a pessoa. */
    public boolean carries(Player quem) {
        if (quem == null || !quem.isAlive() || quem.isSpectator() || this.level == null) return false;
        BlockPos o = this.worldPosition;
        double folga = 0.2;
        AABB coluna = new AABB(o.getX() - folga, o.getY() + 1, o.getZ() - folga, o.getX() + 1 + folga, o.getY() + 1 + HEIGHT,
                o.getZ() + 1 + folga);
        if (!coluna.intersects(quem.getBoundingBox())) return false;
        Vec3 daqui = new Vec3(o.getX() + 0.5, o.getY() + 1.0, o.getZ() + 0.5);
        return this.level.clip(new ClipContext(daqui, quem.position(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, quem))
                .getType() == HitResult.Type.MISS;
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        PowerNodes rede = PowerNodes.of(level);
        boolean tem = rede.getHighestPower(this.worldPosition) >= COST;
        for (ServerPlayer quem : level.players()) {
            if (!tem || !this.carries(quem)) continue;
            // o cliente é quem flutua; o servidor só não o toma por voador nem lhe conta a queda
            quem.connection.resetFlyingTicks();
            quem.resetFallDistance();
            rede.consumePower(this.worldPosition, this, rede.getHighestPowerType(this.worldPosition), COST);
            tem = rede.getHighestPower(this.worldPosition) >= COST;
        }
        boolean agora = rede.getHighestPower(this.worldPosition) >= COST;
        if (agora != this.powered) {
            this.powered = agora;
            this.setChanged();
            level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** No cliente: quem joga, se estiver na coluna, flutua. */
    public void clientTick(Level level) {
        if (!this.powered) return;
        Player quem = net.thaumcraft.shattered.VeilSight.localPlayer.get();
        if (quem == null || !this.carries(quem)) return;
        lift(quem);
        float inclinação = quem.getXRot();
        float fator = (inclinação > 0.0f ? inclinação - 10.0f : inclinação + 10.0f) / -180.0f;
        if (quem.isShiftKeyDown()) fator = 0.01f;
        for (int i = 0; i < 1; i++) {
            level.addParticle(ColorParticleOption.create(TCParticles.SPELL, 0.9f, 0.95f, 1.0f),
                    quem.getX() + (level.getRandom().nextDouble() - 0.5) * 2.0, quem.getY() + (level.getRandom().nextDouble() - 0.5) * 2.0,
                    quem.getZ() + (level.getRandom().nextDouble() - 0.5) * 2.0, 0.0, Math.abs(fator) * 2.0 * 0.05, 0.0);
        }
    }

    /** O empurrão de cada batida, como o original o dava. */
    public static void lift(Player quem) {
        Vec3 v = quem.getDeltaMovement();
        double vy = v.y * 0.5999999;
        if (Math.abs(vy) < 0.2) {
            vy = 0.0;
            quem.resetFallDistance();
        } else {
            quem.fallDistance = Math.max(0.0, quem.fallDistance - 1.0);
        }
        quem.setDeltaMovement(v.x, vy, v.z);
        if (!quem.isShiftKeyDown()) {
            float inclinação = quem.getXRot();
            float fator = (inclinação > 0.0f ? inclinação - 10.0f : inclinação + 10.0f) / -180.0f;
            if (Math.abs(inclinação) > 10.0f) quem.move(MoverType.SELF, new Vec3(0.0, fator, 0.0));
        }
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.powered = entrada.getBooleanOr("powered", false);
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putBoolean("powered", this.powered);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registros) {
        return this.saveWithoutMetadata(registros);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
