package net.thaumcraft.shattered;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * A fenda que mora numa porta: o {@code TileEntityEntranceRift} das Portas Dimensionais.
 *
 * <p>Ela guarda para onde leva — um mundo, um lugar e para que lado se sai — e passa quem a atravessa para lá.
 * Sem destino, a primeira travessia manda abrir um bolso e se aponta para ele.
 *
 * <p><b>Do original fica de fora, por enquanto</b>, o registro de fendas: lá as fendas formam um grafo, acham-se
 * umas às outras e se remendam quando uma morre. Aqui cada fenda sabe só de si. O que ela guarda cabe no que o
 * grafo há de querer depois, então isto não se joga fora quando ele chegar.
 */
public class RiftBlockEntity extends BlockEntity {
    /** Para onde a fenda leva. */
    public record Destination(ResourceKey<Level> level, BlockPos pos, float yaw) {
        public static final Codec<Destination> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("level").forGetter(Destination::level),
                BlockPos.CODEC.fieldOf("pos").forGetter(Destination::pos),
                Codec.FLOAT.optionalFieldOf("yaw", 0.0f).forGetter(Destination::yaw)
        ).apply(instance, Destination::new));

        public GlobalPos global() {
            return new GlobalPos(this.level, this.pos);
        }
    }

    private @Nullable Destination destination;
    /** De onde a fenda veio, para a porta de volta saber para onde apontar. */
    private @Nullable Destination source;

    public RiftBlockEntity(BlockPos pos, BlockState state) {
        super(ShatteredBlocks.RIFT_ENTITY, pos, state);
    }


    /**
     * Se a fenda está presa: o {@code stabilized} do {@code TileEntityFloatingRift}.
     *
     * <p>Uma fenda presa deixa de comer o mundo em volta. Quem a prende é o Firma-Fendas.
     */
    private boolean stabilized;


    /**
     * O rosto da fenda solta: o tamanho, o giro e qual das catorze formas é a dela.
     *
     * <p>São o {@code size}, o {@code riftYaw} e o {@code curveId} do {@code TileEntityFloatingRift}. O giro e a
     * forma são sorteados quando a fenda nasce e não mudam mais; o tamanho cresce sozinho enquanto ela não
     * estiver presa.
     */
    private float size;
    private float riftYaw = -1.0f;
    private int curveId = -1;

    /**
     * Quanto a fenda cresce por tique, e até onde.
     *
     * <p>O original soma dez vezes por tique {@code 1/(tamanho+1)} e nunca para. <b>Desvio declarado:</b> aqui
     * ela para no {@link #MAX_SIZE}, senão ao fim de uma hora o rasgão teria vinte blocos de ponta a ponta.
     */
    public static final int GROWTH_STEPS = 10;
    public static final float MAX_SIZE = 600.0f;

    /**
     * Se a fenda nasceu com o mundo.
     *
     * <p><b>Isto é do porte, e não do original:</b> lá toda a fenda se vê. Aqui, a pedido de quem joga, as que
     * já estavam no mundo só aparecem a quem tem os {@link VeilSight Óculos do Véu}, e as que o thaumaturgo
     * mesmo fez — a porta que assentou, a fenda que rasgou com a Assinatura — estão sempre à vista.
     *
     * <p>Vem ligado, porque quem põe fendas sem passar por mãos de ninguém é a geração do mundo; quem as faz de
     * propósito o desliga.
     */
    private boolean natural = true;

    public boolean natural() {
        return this.natural;
    }

    public void setNatural(boolean nascida) {
        this.natural = nascida;
        this.setChanged();
    }

    /**
     * Se esta fenda é <b>brava</b>: se ela veio de uma das que já estavam no mundo.
     *
     * <p><b>Isto é do porte, e não do original.</b> Lá toda a porta abre o mesmo bolso liso. Aqui, a pedido de
     * quem joga, quem prende uma fenda do mundo com o Firma-Fendas e lhe assenta uma porta em cima ganha outra
     * coisa: um bolso com tema, e mais duas portas nele que levam a outros bolsos com tema. As portas feitas na
     * bancada e assentadas onde calhou continuam abrindo o bolso liso do original.
     */
    private boolean wild;

    /** E qual era a sala de onde se veio, para a seguinte não sair a mesma. */
    private @Nullable String room;

    public boolean wild() {
        return this.wild;
    }

    public void setWild(boolean bravo) {
        this.wild = bravo;
        this.setChanged();
    }

    public @Nullable String room() {
        return this.room;
    }

    public void setRoom(@Nullable String sala) {
        this.room = sala;
        this.setChanged();
    }

    public float size() {
        return this.size;
    }

    public float riftYaw() {
        return this.riftYaw;
    }

    public int curveId() {
        return this.curveId;
    }

    /** Sorteia o rosto da fenda, se ela ainda não tiver um. */
    public void rollFace(net.minecraft.util.RandomSource random) {
        if (this.riftYaw >= 0.0f) return;
        this.riftYaw = random.nextInt(360);
        this.curveId = random.nextInt(1024);
        this.setChanged();
    }

    /**
     * Quantas vezes, em média, uma fenda que está crescendo solta um Fio do Mundo.
     *
     * <p><b>Isto é do porte, e não do original.</b> Quem manda pediu: <i>conforme ela fosse aumentando de
     * tamanho, fosse dropando, não todas as vezes, um fio do mundo</i>. Faz sentido — é o Véu se esgarçando, e é
     * de esgarçar que o fio vem. Quem prende a fenda ganha uma porta e perde a colheita.
     */
    public static final int THREAD_CHANCE = 1200;

    /** O crescer de cada tique, enquanto a fenda não estiver presa. */
    public void grow() {
        if (this.stabilized || this.size >= MAX_SIZE) return;
        for (int passo = 0; passo < GROWTH_STEPS; passo++) {
            this.size = Math.min(MAX_SIZE, this.size + 1.0f / (this.size + 1.0f));
        }
        // e de vez em quando ela deixa cair um fio: é o Véu se esgarçando, e é de esgarçar que o fio vem
        if (this.level instanceof ServerLevel mundo && mundo.getRandom().nextInt(THREAD_CHANCE) == 0) {
            shedThread(mundo);
        }
        // o feitio vai ao cliente de vez em quando, e não a cada tique
        if ((int) this.size % 16 == 0) this.setChanged();
    }

    /** Larga um Fio do Mundo embaixo da fenda, com um empurrãozinho para ele não ficar preso nela. */
    private void shedThread(ServerLevel mundo) {
        var fio = new net.minecraft.world.entity.item.ItemEntity(mundo,
                this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.3, this.worldPosition.getZ() + 0.5,
                new net.minecraft.world.item.ItemStack(ShatteredItems.WORLD_THREAD));
        fio.setDeltaMovement(
                (mundo.getRandom().nextDouble() - 0.5) * 0.08, -0.04,
                (mundo.getRandom().nextDouble() - 0.5) * 0.08);
        fio.setDefaultPickUpDelay();
        mundo.addFreshEntity(fio);
    }
    public boolean stabilized() {
        return this.stabilized;
    }

    public void setStabilized(boolean preso) {
        this.stabilized = preso;
        this.setChanged();
    }
    public @Nullable Destination destination() {
        return this.destination;
    }

    public void setDestination(@Nullable Destination destination) {
        this.destination = destination;
        this.setChanged();
    }

    public @Nullable Destination source() {
        return this.source;
    }

    public void setSource(@Nullable Destination source) {
        this.source = source;
        this.setChanged();
    }

    /**
     * Passa quem atravessa para o outro lado. Sem destino, abre-se um bolso e a fenda passa a apontar para ele —
     * que é o que a porta de madeira do original faz na primeira vez que alguém a atravessa.
     */
    public boolean teleport(Entity quem) {
        if (!(this.level instanceof ServerLevel aqui)) return false;
        if (this.destination == null) {
            Destination feito = Pockets.open(aqui, this.worldPosition, this.wild, this.room);
            if (feito == null) return false;
            this.setDestination(feito);
        }
        ServerLevel destino = aqui.getServer().getLevel(this.destination.level());
        if (destino == null) return false;

        BlockPos onde = this.destination.pos();
        aqui.playSound(null, this.worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
        if (quem instanceof ServerPlayer jogador) {
            jogador.teleportTo(destino, onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, Set.of(),
                    this.destination.yaw(), 0.0f, false);
        } else {
            quem.teleportTo(destino, onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, Set.of(),
                    this.destination.yaw(), 0.0f, false);
        }
        destino.playSound(null, onde, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
        return true;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.destination = input.read("destination", Destination.CODEC).orElse(null);
        this.source = input.read("source", Destination.CODEC).orElse(null);
        this.stabilized = input.getBooleanOr("stabilized", false);
        this.size = input.getFloatOr("size", 0.0f);
        this.riftYaw = input.getFloatOr("yaw", -1.0f);
        this.curveId = input.getIntOr("curve", -1);
        this.natural = input.getBooleanOr("natural", true);
        this.wild = input.getBooleanOr("wild", false);
        this.room = input.getString("room").orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.destination != null) output.store("destination", Destination.CODEC, this.destination);
        if (this.source != null) output.store("source", Destination.CODEC, this.source);
        if (this.stabilized) output.putBoolean("stabilized", true);
        if (this.size > 0.0f) output.putFloat("size", this.size);
        if (this.riftYaw >= 0.0f) output.putFloat("yaw", this.riftYaw);
        if (this.curveId >= 0) output.putInt("curve", this.curveId);
        if (!this.natural) output.putBoolean("natural", false);
        if (this.wild) output.putBoolean("wild", true);
        if (this.room != null) output.putString("room", this.room);
    }

    /** O rosto da fenda tem de chegar ao cliente: é ele quem desenha o rasgão. */
    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }
}
