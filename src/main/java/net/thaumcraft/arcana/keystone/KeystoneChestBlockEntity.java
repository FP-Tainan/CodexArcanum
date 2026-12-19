package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;

import java.util.List;

/**
 * O <b>Baú de Pedra-Chave</b>: o {@code TileEntityKeystoneChest}. Vinte e sete casas e, depois delas, as três
 * runas-fantasma da fechadura.
 */
public class KeystoneChestBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int STORAGE = 27;
    public static final int SIZE = STORAGE + Keystones.RUNES;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int abertos;

    public KeystoneChestBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.KEYSTONE_CHEST_ENTITY, onde, feitio);
    }

    public List<ItemStack> runes() {
        return this.items.subList(STORAGE, SIZE);
    }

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

    /** As runas da fechadura não entram por funil nem por nada. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return qual < STORAGE;
    }

    @Override
    public boolean canTakeItem(Container para, int qual, ItemStack pilha) {
        return qual < STORAGE;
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
        if (this.abertos++ == 0 && this.level != null) {
            this.level.playSound(null, this.worldPosition, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5f,
                    this.level.getRandom().nextFloat() * 0.1f + 0.9f);
        }
    }

    @Override
    public void stopOpen(net.minecraft.world.entity.ContainerUser quem) {
        if (--this.abertos <= 0 && this.level != null) {
            this.abertos = 0;
            this.level.playSound(null, this.worldPosition, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f,
                    this.level.getRandom().nextFloat() * 0.1f + 0.9f);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.thaumcraft.keystone_chest");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Chest(id, mochila, this);
    }

    /** Quebrado, derrama o que guarda; as runas-fantasma somem. */
    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level == null) return;
        for (int i = 0; i < STORAGE; i++) Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(), this.items.get(i));
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
    }
}
