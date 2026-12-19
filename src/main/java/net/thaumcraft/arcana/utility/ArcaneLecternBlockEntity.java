package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.registry.TCItems;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Atril Arcano</b>: o {@code TileEntityLectern}. Guarda um livro aberto em cima — o Thaumonomicon ou um livro
 * escrito —, que folheia sozinho como o da mesa de encantamento.
 */
public class ArcaneLecternBlockEntity extends BlockEntity {
    private ItemStack book = ItemStack.EMPTY;

    // a animação do livro, só no cliente: a da mesa de encantamento, sem virar para quem chega
    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;

    public ArcaneLecternBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.ARCANE_LECTERN_ENTITY, onde, feitio);
    }

    /** O {@code getValidItems}: o livro escrito e o compêndio, que aqui é o Thaumonomicon. */
    public static boolean accepts(ItemStack pilha) {
        return pilha.is(Items.WRITTEN_BOOK) || pilha.is(TCItems.THAUMONOMICON);
    }

    public ItemStack book() {
        return this.book;
    }

    public boolean hasBook() {
        return !this.book.isEmpty();
    }

    public void setBook(ItemStack livro) {
        this.book = livro;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // ------------------------------------------------------------------ o que o Altar de Criação mostra nele

    /** O próximo reagente do altar, que flutua em cima do livro: o {@code tooltipStack} do original. */
    private ItemStack next = ItemStack.EMPTY;
    /** O altar está fazendo um feitiço e não há livro: o livro fantasma, vermelho. */
    private boolean needsBook;
    /** O feitiço do livro tem mais peças do que o altar aguenta: o livro tingido de vermelho. */
    private boolean overpowered;

    public ItemStack next() {
        return this.next;
    }

    public boolean needsBook() {
        return this.needsBook;
    }

    public boolean overpowered() {
        return this.overpowered;
    }

    /** O altar avisa o que mostrar; só manda ao cliente quando muda. */
    public void setAltarDisplay(ItemStack próximo, boolean semLivro, boolean demais) {
        if (ItemStack.matches(this.next, próximo) && this.needsBook == semLivro && this.overpowered == demais) return;
        this.next = próximo.copyWithCount(Math.min(1, próximo.getCount()));
        this.needsBook = semLivro;
        this.overpowered = demais;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** O {@code updateBookRender}: abre e folheia ao acaso. */
    public void clientTick(Level level) {
        RandomSource sorte = level.getRandom();
        this.oOpen = this.open;
        this.open = Math.clamp(this.open + 0.1f, 0.0f, 1.0f);
        if (this.open < 0.5f || sorte.nextInt(40) == 0) {
            float antes = this.flipT;
            do {
                this.flipT += sorte.nextInt(4) - sorte.nextInt(4);
            } while (antes == this.flipT);
        }
        this.time++;
        this.oFlip = this.flip;
        float passo = Math.clamp((this.flipT - this.flip) * 0.4f, -0.2f, 0.2f);
        this.flipA += (passo - this.flipA) * 0.9f;
        this.flip += this.flipA;
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.book = entrada.read("book", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.next = entrada.read("altar_next", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.needsBook = entrada.getBooleanOr("altar_needs_book", false);
        this.overpowered = entrada.getBooleanOr("altar_overpowered", false);
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        if (!this.book.isEmpty()) saída.store("book", ItemStack.CODEC, this.book);
        if (!this.next.isEmpty()) saída.store("altar_next", ItemStack.CODEC, this.next);
        if (this.needsBook) saída.putBoolean("altar_needs_book", true);
        if (this.overpowered) saída.putBoolean("altar_overpowered", true);
    }

    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level != null && !this.book.isEmpty()) Block.popResource(this.level, onde, this.book);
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
