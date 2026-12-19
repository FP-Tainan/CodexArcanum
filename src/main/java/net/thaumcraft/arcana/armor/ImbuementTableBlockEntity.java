package net.thaumcraft.arcana.armor;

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

/**
 * A Mesa de Imbuir: o {@code TileEntityArmorImbuer}.
 *
 * <p>Ela guarda <b>uma peça</b> só, a que está sendo imbuída. As outras casas da tela são as do corpo de quem
 * a usa, e não são dela.
 */
public class ImbuementTableBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public ImbuementTableBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.IMBUEMENT_TABLE_ENTITY, onde, feitio);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.items.getFirst().isEmpty();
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

    /** Uma peça só: a mesa imbui uma coisa de cada vez. */
    @Override
    public int getMaxStackSize() {
        return 1;
    }

    /** Só entra o que se veste no corpo, que é o que pode ser imbuído. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return Imbuements.slotOf(pilha) != null;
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
    public Component getDisplayName() {
        return Component.translatable("container.thaumcraft.imbuement_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new ImbuementTableMenu(id, mochila, this);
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
