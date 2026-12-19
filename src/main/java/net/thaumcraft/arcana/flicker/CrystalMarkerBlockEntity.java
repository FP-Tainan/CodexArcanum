package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * O que um <b>Cristal Marcador</b> guarda: o {@code TileEntityCrystalMarker} do original.
 *
 * <p>A prioridade (de 0 a 9; o final é sempre 11), o habitat a que está ligado, e os nove itens do filtro,
 * que são itens de verdade guardados nele e caem quando ele quebra.
 */
public class CrystalMarkerBlockEntity extends BlockEntity implements Container {
    public static final int FILTER_SIZE = 9;
    /** No original o cristal só se liga a habitats a menos de vinte blocos. */
    public static final double LINK_DISTANCE_SQ = 400.0;

    private final NonNullList<ItemStack> filter = NonNullList.withSize(FILTER_SIZE, ItemStack.EMPTY);
    private int priority;
    private @Nullable BlockPos habitat;

    public CrystalMarkerBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.CRYSTAL_MARKER_ENTITY, onde, feitio);
        if (this.type() == CrystalMarkerType.FINAL_EXPORT) this.priority = FlickerHabitatBlockEntity.PRIORITY_FINAL;
    }

    public CrystalMarkerType type() {
        return this.getBlockState().getBlock() instanceof CrystalMarkerBlock marca ? marca.type() : CrystalMarkerType.IMPORT;
    }

    /** O lado do cristal em que está o baú. */
    public Direction attached() {
        return this.getBlockState().hasProperty(CrystalMarkerBlock.ATTACHED)
                ? this.getBlockState().getValue(CrystalMarkerBlock.ATTACHED) : Direction.DOWN;
    }

    public BlockPos attachedPos() {
        return this.getBlockPos().relative(this.attached());
    }

    /** A face do baú que toca o cristal, por onde entram e saem as coisas. */
    public Direction face() {
        return this.attached().getOpposite();
    }

    public int priority() {
        return this.priority;
    }

    public @Nullable BlockPos habitat() {
        return this.habitat;
    }

    // ------------------------------------------------------------------ ligar

    /** Liga a um habitat, como a chave de cristal pede. */
    public boolean linkToHabitat(BlockPos onde, @Nullable Player quem) {
        if (!(this.level instanceof ServerLevel servidor)) return false;
        if (!(servidor.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity casa)) return false;
        if (this.getBlockPos().distSqr(onde) > LINK_DISTANCE_SQ) {
            if (quem != null) quem.sendSystemMessage(Component.translatable("tc.flicker.habitat_too_far"));
            return false;
        }
        if (this.habitat != null && !this.habitat.equals(onde)
                && servidor.getBlockEntity(this.habitat) instanceof FlickerHabitatBlockEntity velha) {
            velha.unlinkMarker(this.getBlockPos());
        }
        casa.linkMarker(this.getBlockPos(), this.type(), this.priority);
        this.habitat = onde.immutable();
        this.setChanged();
        if (quem != null) quem.sendSystemMessage(Component.translatable("tc.flicker.marker_linked"));
        return true;
    }

    /** Passa para a prioridade seguinte, de 0 a 9 e de volta. */
    public void cyclePriority(@Nullable Player quem) {
        if (this.type() == CrystalMarkerType.IMPORT) {
            if (quem != null) quem.sendSystemMessage(Component.translatable("tc.flicker.no_priority"));
            return;
        }
        if (this.type() == CrystalMarkerType.FINAL_EXPORT) return;
        int era = this.priority;
        this.priority = (this.priority + 1) % 10;
        if (this.level instanceof ServerLevel servidor && this.habitat != null
                && servidor.getBlockEntity(this.habitat) instanceof FlickerHabitatBlockEntity casa) {
            casa.moveMarker(this.getBlockPos(), era, this.priority);
        }
        this.setChanged();
        if (quem != null) quem.sendSystemMessage(Component.translatable("tc.flicker.priority_set", this.priority));
    }

    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        super.preRemoveSideEffects(onde, feitio);
        if (this.level instanceof ServerLevel servidor && this.habitat != null
                && servidor.getBlockEntity(this.habitat) instanceof FlickerHabitatBlockEntity casa) {
            casa.unlinkMarker(onde);
        }
    }

    // ------------------------------------------------------------------ o filtro

    public boolean filterHas(ItemStack pilha) {
        for (ItemStack f : this.filter) if (!f.isEmpty() && ItemStack.isSameItem(f, pilha)) return true;
        return false;
    }

    public int filterCount(ItemStack pilha) {
        int conta = 0;
        for (ItemStack f : this.filter) if (!f.isEmpty() && ItemStack.isSameItem(f, pilha)) conta += f.getCount();
        return conta;
    }

    // ------------------------------------------------------------------ o de Exportação de Feitiço

    /** De quanto em quanto ele procura os altares em volta, e relê o que eles querem: o do original. */
    public static final int ALTAR_SCAN = 600;
    public static final int ALTAR_FILTER = 100;
    public static final int ALTAR_RANGE = 10;

    private final java.util.List<BlockPos> altares = new java.util.ArrayList<>();
    private java.util.List<java.util.function.Predicate<ItemStack>> pedidos = java.util.List.of();
    private long altaresEm = Long.MIN_VALUE / 2;
    private long pedidosEm = Long.MIN_VALUE / 2;

    /** O que os Altares de Criação a até dez blocos querem agora, um pedido por altar que esteja fazendo. */
    public java.util.List<java.util.function.Predicate<ItemStack>> altarWants() {
        if (!(this.level instanceof ServerLevel servidor) || this.type() != CrystalMarkerType.SPELL_EXPORT) {
            return java.util.List.of();
        }
        long agora = servidor.getGameTime();
        if (agora - this.altaresEm >= ALTAR_SCAN) {
            this.altaresEm = agora;
            this.pedidosEm = Long.MIN_VALUE / 2;
            this.altares.clear();
            BlockPos aqui = this.getBlockPos();
            for (BlockPos p : BlockPos.betweenClosed(aqui.offset(-ALTAR_RANGE, -ALTAR_RANGE, -ALTAR_RANGE),
                    aqui.offset(ALTAR_RANGE, ALTAR_RANGE, ALTAR_RANGE))) {
                if (servidor.getBlockState(p).is(ArcanaBlocks.CRAFTING_ALTAR)) this.altares.add(p.immutable());
            }
        }
        if (agora - this.pedidosEm >= ALTAR_FILTER) {
            this.pedidosEm = agora;
            java.util.List<java.util.function.Predicate<ItemStack>> novos = new java.util.ArrayList<>();
            this.altares.removeIf(p -> !(servidor.getBlockEntity(p) instanceof net.thaumcraft.arcana.altar.CraftingAltarBlockEntity));
            for (BlockPos p : this.altares) {
                var altar = (net.thaumcraft.arcana.altar.CraftingAltarBlockEntity) servidor.getBlockEntity(p);
                var quer = altar.nextWanted(servidor);
                if (quer != null) novos.add(quer);
            }
            this.pedidos = java.util.List.copyOf(novos);
            if (!novos.isEmpty()) {
                servidor.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x0080FF, 0.8f),
                        aqui().getX() + 0.5, aqui().getY() + 0.5, aqui().getZ() + 0.5, 15, 0.3, 0.3, 0.3, 0.02);
            }
        }
        return this.pedidos;
    }

    private BlockPos aqui() {
        return this.getBlockPos();
    }

    /** Quantos altares querem aquela coisa agora. */
    public int altarWantCount(ItemStack pilha) {
        int conta = 0;
        for (var quer : this.altarWants()) if (quer.test(pilha)) conta++;
        return conta;
    }

    /** Faz reler os altares na próxima vez, sem esperar: para as provas e para quem acabou de montar um. */
    public void refreshAltars() {
        this.altaresEm = Long.MIN_VALUE / 2;
    }

    // ------------------------------------------------------------------ ajudas do transporte

    /** As casas de um baú que se veem por aquela face. */
    public static int[] slots(Container baú, Direction face) {
        if (baú instanceof WorldlyContainer lados) return lados.getSlotsForFace(face);
        return IntStream.range(0, baú.getContainerSize()).toArray();
    }

    public static boolean canTake(Container baú, int casa, ItemStack pilha, Direction face) {
        return !(baú instanceof WorldlyContainer lados) || lados.canTakeItemThroughFace(casa, pilha, face);
    }

    /** Quantos daquele item o baú tem nas casas que se veem pela face. */
    public static int likeCount(Container baú, ItemStack pilha, Direction face) {
        int conta = 0;
        for (int casa : slots(baú, face)) {
            ItemStack lá = baú.getItem(casa);
            if (ItemStack.isSameItem(lá, pilha)) conta += lá.getCount();
        }
        return conta;
    }

    /** Os lugares que um baú ocupa: ele e, se for baú duplo, a outra metade. */
    public static Set<BlockPos> footprint(Level level, BlockPos onde) {
        Set<BlockPos> lugares = new HashSet<>();
        lugares.add(onde);
        BlockState lá = level.getBlockState(onde);
        if (lá.getBlock() instanceof ChestBlock && lá.hasProperty(ChestBlock.TYPE)
                && lá.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            lugares.add(ChestBlock.getConnectedBlockPos(onde, lá));
        }
        return lugares;
    }

    // ------------------------------------------------------------------ o depósito do filtro

    @Override
    public int getContainerSize() {
        return FILTER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.filter.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int casa) {
        return this.filter.get(casa);
    }

    @Override
    public ItemStack removeItem(int casa, int quanto) {
        ItemStack tirou = ContainerHelper.removeItem(this.filter, casa, quanto);
        if (!tirou.isEmpty()) this.setChanged();
        return tirou;
    }

    @Override
    public ItemStack removeItemNoUpdate(int casa) {
        return ContainerHelper.takeItem(this.filter, casa);
    }

    @Override
    public void setItem(int casa, ItemStack pilha) {
        this.filter.set(casa, pilha);
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public void clearContent() {
        this.filter.clear();
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putInt("priority", this.priority);
        if (this.habitat != null) saída.putLong("habitat", this.habitat.asLong());
        ContainerHelper.saveAllItems(saída, this.filter);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.priority = entrada.getIntOr("priority", this.priority);
        long casa = entrada.getLongOr("habitat", Long.MIN_VALUE);
        this.habitat = casa == Long.MIN_VALUE ? null : BlockPos.of(casa);
        this.filter.clear();
        ContainerHelper.loadAllItems(entrada, this.filter);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registos) {
        return this.saveWithoutMetadata(registos);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
