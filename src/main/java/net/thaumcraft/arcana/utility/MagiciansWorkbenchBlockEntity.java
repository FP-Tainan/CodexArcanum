package net.thaumcraft.arcana.utility;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.keystone.Keystones;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A <b>Bancada do Mago</b>: o {@code TileEntityMagiciansWorkbench}.
 *
 * <p>Quarenta e oito casas, como no original: as nove da primeira grade, as nove da segunda (que é dois por dois
 * até a melhoria e usa só as quatro primeiras), as vinte e sete do depósito e as três runas-fantasma da
 * fechadura. E a <b>memória</b>: as últimas oito receitas feitas aqui, que se podem trancar para não serem
 * esquecidas.
 */
public class MagiciansWorkbenchBlockEntity extends BlockEntity implements Container,
        net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider<MagiciansWorkbenchBlockEntity.Opening> {
    public static final int GRID = 9;
    public static final int SECOND = GRID;
    public static final int STORAGE_START = GRID * 2;
    public static final int STORAGE = 27;
    public static final int RUNES_START = STORAGE_START + STORAGE;
    public static final int SIZE = RUNES_START + Keystones.RUNES;
    /** Quantas receitas ela lembra. */
    public static final int MEMORY = 8;

    /**
     * Uma receita lembrada: o {@code RememberedRecipe}. O que sai, o que entra (uma coisa de cada, na ordem da
     * grade), se foi feita na grade pequena e se está trancada.
     */
    public record Memory(ItemStack output, List<ItemStack> components, boolean small, boolean locked) {
        public static final Codec<Memory> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.fieldOf("output").forGetter(Memory::output),
                ItemStack.OPTIONAL_CODEC.listOf().fieldOf("components").forGetter(Memory::components),
                Codec.BOOL.optionalFieldOf("small", false).forGetter(Memory::small),
                Codec.BOOL.optionalFieldOf("locked", false).forGetter(Memory::locked)
        ).apply(i, Memory::new));

        public Memory toggled() {
            return new Memory(this.output, this.components, this.small, !this.locked);
        }
    }

    /**
     * O que a tela precisa saber antes de montar as casas: onde a bancada está e se ela tem a melhoria. A melhoria
     * muda quantas casas a segunda grade tem, e a bancada do lado de quem joga pode ainda não saber dela.
     */
    public record Opening(BlockPos pos, boolean upgraded) {
        public static final net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, Opening> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.composite(BlockPos.STREAM_CODEC, Opening::pos,
                        net.minecraft.network.codec.ByteBufCodecs.BOOL, Opening::upgraded, Opening::new);
    }

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final List<Memory> memory = new ArrayList<>();
    private boolean upgraded;
    private int abertos;

    public MagiciansWorkbenchBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.MAGICIANS_WORKBENCH_ENTITY, onde, feitio);
    }

    public List<ItemStack> runes() {
        return this.items.subList(RUNES_START, SIZE);
    }

    /** A melhoria de criação: a segunda grade passa a ser três por três. */
    public boolean upgraded() {
        return this.upgraded;
    }

    public void upgrade() {
        this.upgraded = true;
        this.sync();
    }

    public List<Memory> memory() {
        return List.copyOf(this.memory);
    }

    /**
     * O {@code rememberRecipe}: a mesma coisa que já se lembra não entra de novo; cheia, esquece a mais velha que
     * não esteja trancada; e se todas estão trancadas, não lembra.
     */
    public void remember(ItemStack saída, List<ItemStack> componentes, boolean pequena) {
        for (Memory já : this.memory) if (ItemStack.isSameItemSameComponents(já.output(), saída)) return;
        if (this.memory.size() >= MEMORY) {
            int esquece = -1;
            for (int i = 0; i < this.memory.size(); i++) {
                if (!this.memory.get(i).locked()) {
                    esquece = i;
                    break;
                }
            }
            if (esquece < 0) return;
            this.memory.remove(esquece);
        }
        List<ItemStack> uma = new ArrayList<>();
        for (ItemStack c : componentes) uma.add(c.isEmpty() ? ItemStack.EMPTY : c.copyWithCount(1));
        this.memory.add(new Memory(saída.copy(), List.copyOf(uma), pequena, false));
        this.sync();
    }

    public void toggleLock(int qual) {
        if (qual < 0 || qual >= this.memory.size()) return;
        this.memory.set(qual, this.memory.get(qual).toggled());
        this.sync();
    }

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // ------------------------------------------------------------------ o contêiner

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int qual) {
        return this.items.get(qual);
    }

    @Override
    public ItemStack removeItem(int qual, int quantos) {
        ItemStack saiu = ContainerHelper.removeItem(this.items, qual, quantos);
        if (!saiu.isEmpty()) this.setChanged();
        return saiu;
    }

    @Override
    public ItemStack removeItemNoUpdate(int qual) {
        return ContainerHelper.takeItem(this.items, qual);
    }

    @Override
    public void setItem(int qual, ItemStack pilha) {
        this.items.set(qual, pilha);
        pilha.limitSize(this.getMaxStackSize(pilha));
        this.setChanged();
    }

    /** Por funil, só o depósito: o {@code getAccessibleSlotsFromSide} do original. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return qual >= STORAGE_START && qual < RUNES_START;
    }

    @Override
    public boolean canTakeItem(Container para, int qual, ItemStack pilha) {
        return qual >= STORAGE_START && qual < RUNES_START;
    }

    @Override
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public void startOpen(net.minecraft.world.entity.ContainerUser quem) {
        this.abertos++;
    }

    /** A gaveta fecha com o barulho do baú, como no original. */
    @Override
    public void stopOpen(net.minecraft.world.entity.ContainerUser quem) {
        if (--this.abertos <= 0 && this.level != null) {
            this.abertos = 0;
            this.level.playSound(null, this.worldPosition, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f,
                    this.level.getRandom().nextFloat() * 0.1f + 0.9f);
        }
    }

    // ------------------------------------------------------------------ a tela

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumcraft.magicians_workbench");
    }

    @Override
    public Opening getScreenOpeningData(ServerPlayer quem) {
        return new Opening(this.worldPosition, this.upgraded);
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new MagiciansWorkbenchMenu(id, mochila, this);
    }

    /** Quebrada, derrama as grades e o depósito; as runas-fantasma somem, e a melhoria também cai. */
    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level == null) return;
        for (int i = 0; i < RUNES_START; i++) Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(), this.items.get(i));
        if (this.upgraded) {
            Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(),
                    new ItemStack(net.thaumcraft.arcana.ArcanaItems.WORKBENCH_UPGRADE));
        }
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
        saída.putBoolean("upgraded", this.upgraded);
        saída.store("memory", Memory.CODEC.listOf(), List.copyOf(this.memory));
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
        this.upgraded = entrada.getBooleanOr("upgraded", false);
        this.memory.clear();
        entrada.read("memory", Memory.CODEC.listOf()).ifPresent(this.memory::addAll);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registos) {
        return this.saveWithoutMetadata(registos);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
