package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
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
 * A fechadura das portas e do alçapão: o {@code TileEntityKeystoneDoor}. Três runas-fantasma e mais nada.
 */
public class KeystoneLockBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> runas = NonNullList.withSize(Keystones.RUNES, ItemStack.EMPTY);

    public KeystoneLockBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.KEYSTONE_LOCK_ENTITY, onde, feitio);
    }

    public List<ItemStack> runes() {
        return this.runas;
    }

    /** As runas da tranca são fantasmas: funil nenhum as tira, senão viravam runas de verdade. */
    @Override
    public boolean canTakeItem(net.minecraft.world.Container destino, int qual, ItemStack pilha) {
        return false;
    }

    /** E o funil não põe nada onde não deve. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return Keystones.RUNES;
    }

    @Override
    public boolean isEmpty() {
        return this.runas.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int qual) {
        return this.runas.get(qual);
    }

    @Override
    public ItemStack removeItem(int qual, int quantos) {
        ItemStack saiu = ContainerHelper.removeItem(this.runas, qual, quantos);
        this.setChanged();
        return saiu;
    }

    @Override
    public ItemStack removeItemNoUpdate(int qual) {
        return ContainerHelper.takeItem(this.runas, qual);
    }

    @Override
    public void setItem(int qual, ItemStack pilha) {
        this.runas.set(qual, pilha);
        this.setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public void clearContent() {
        this.runas.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.thaumcraft.keystone_lock");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Lock(id, mochila, this);
    }

    /** As runas são fantasmas: quebrar a fechadura não as derrama. */
    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.runas);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.runas.clear();
        ContainerHelper.loadAllItems(entrada, this.runas);
    }
}
