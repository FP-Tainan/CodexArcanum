package net.thaumcraft.arcana.utility;

import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * A <b>Pedra Eterna</b>: o {@code TileEntityEverstone}.
 *
 * <p>Quebrada — a picareta, a explosão ou a redstone —, ela não sai do lugar: perde o corpo, fica translúcida e se
 * refaz em {@value #RECONSTRUCT} batidas. Enquanto houver sinal de redstone nela, o relógio não anda, e o sinal
 * corre pelas Pedras Eternas encostadas (em volta inteira, quinas inclusive): uma alavanca abre uma parede inteira.
 *
 * <p>Pode vestir a cara de outro bloco inteiro e opaco (a fachada), que a Chave de Cristal tira.
 */
public class EverstoneBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    /** O {@code EverstoneRepairRate} do arquivo de configuração do original, no valor de fábrica. */
    public static final int RECONSTRUCT = 180;

    /** O que o desenho de bloco precisa: a fachada (ou nada) e a opacidade, de 0 a 255. */
    public record Look(@Nullable BlockState facade, int alpha) {
    }

    private int timer;
    private @Nullable BlockState facade;
    private boolean poweredFromEverstone;
    private boolean poweredFromRedstone;
    private int lastFade = -1;
    /** Manda o cliente redesenhar o pedaço onde a pedra está; o {@code setBlocksDirty} ignora um estado que não mudou. */
    public static java.util.function.Consumer<BlockPos> redraw = onde -> {
    };

    public EverstoneBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.EVERSTONE_ENTITY, onde, feitio);
    }

    public @Nullable BlockState facade() {
        return this.facade;
    }

    public boolean solid() {
        return this.timer <= 0;
    }

    public int timer() {
        return this.timer;
    }

    public void setFacade(@Nullable BlockState fachada) {
        this.facade = fachada;
        this.setChanged();
        this.sync();
    }

    /** O {@code getFadeStrength}: nada na primeira metade, e depois até meia opacidade. */
    public int fade() {
        if (this.timer <= 0) return 255;
        return this.timer > RECONSTRUCT / 2 ? 0 : (int) (128.0f * ((float) (RECONSTRUCT - this.timer) / RECONSTRUCT));
    }

    /** O {@code onBreak}: o relógio volta ao começo e o corpo some. */
    public void crumble() {
        this.timer = RECONSTRUCT;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState feitio = this.getBlockState();
            if (feitio.hasProperty(EverstoneBlock.SOLID) && feitio.getValue(EverstoneBlock.SOLID)) {
                this.level.setBlock(this.worldPosition, feitio.setValue(EverstoneBlock.SOLID, false), Block.UPDATE_ALL);
            }
            this.sync();
        }
    }

    /** O {@code propagatePoweredByEverstone}: o sinal e a quebra correm pelas vizinhas, quinas inclusive. */
    private void propagate(boolean comSinal, Set<BlockPos> feitas) {
        if (!feitas.add(this.worldPosition.immutable())) return;
        this.poweredFromEverstone = comSinal;
        this.crumble();
        if (this.level instanceof ServerLevel servidor) {
            servidor.sendParticles(ParticleTypes.END_ROD, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5,
                    this.worldPosition.getZ() + 0.5, 2, 0.2, 0.2, 0.2, 0.01);
        }
        for (BlockPos vizinha : BlockPos.betweenClosed(this.worldPosition.offset(-1, -1, -1), this.worldPosition.offset(1, 1, 1))) {
            if (feitas.contains(vizinha)) continue;
            if (this.level.getBlockEntity(vizinha) instanceof EverstoneBlockEntity outra) outra.propagate(comSinal, feitas);
        }
    }

    public void serverTick(ServerLevel level, BlockPos onde, BlockState feitio) {
        boolean sinal = level.hasNeighborSignal(onde);
        if (this.timer <= 0 && sinal) {
            this.propagate(true, new HashSet<>());
            this.poweredFromRedstone = true;
        } else if (this.poweredFromRedstone && !sinal) {
            this.poweredFromRedstone = false;
            this.propagate(false, new HashSet<>());
        }
        if (this.timer > 0 && !sinal && !this.poweredFromEverstone) {
            this.timer--;
            this.setChanged();
            if (this.timer == 0) {
                BlockState agora = level.getBlockState(onde);
                if (agora.hasProperty(EverstoneBlock.SOLID)) level.setBlock(onde, agora.setValue(EverstoneBlock.SOLID, true), Block.UPDATE_ALL);
                this.sync();
            }
        }
    }

    /** No cliente: o mesmo relógio, as lascas da reconstrução, e o redesenho quando a opacidade muda de degrau. */
    public void clientTick(Level level, BlockPos onde, BlockState feitio) {
        if (this.timer > 0 && !level.hasNeighborSignal(onde) && !this.poweredFromEverstone) {
            this.timer--;
            if (this.timer < RECONSTRUCT - 20 && this.timer > 20 && level.getRandom().nextInt(10) < 8) {
                BlockState lasca = this.facade != null ? this.facade : feitio;
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, lasca), onde.getX() + level.getRandom().nextDouble(),
                        onde.getY() + level.getRandom().nextDouble(), onde.getZ() + level.getRandom().nextDouble(), 0.0, 0.0, 0.0);
            }
        }
        int degrau = this.fade() / 16;
        if (degrau != this.lastFade) {
            this.lastFade = degrau;
            redraw.accept(onde);
        }
    }

    private void sync() {
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public Object getRenderData() {
        return new Look(this.facade, this.fade());
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.facade = entrada.read("facade", BlockState.CODEC).orElse(null);
        this.timer = entrada.getIntOr("timer", 0);
        this.poweredFromEverstone = entrada.getBooleanOr("powered_from_everstone", false);
        this.poweredFromRedstone = entrada.getBooleanOr("powered_from_redstone", false);
        if (this.level != null && this.level.isClientSide()) {
            this.lastFade = -1;
            redraw.accept(this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        if (this.facade != null) saída.store("facade", BlockState.CODEC, this.facade);
        saída.putInt("timer", this.timer);
        saída.putBoolean("powered_from_everstone", this.poweredFromEverstone);
        saída.putBoolean("powered_from_redstone", this.poweredFromRedstone);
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
