package net.thaumcraft.arcana.machine;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;
import net.thaumcraft.registry.TCMenus;

/** A tela do Gerador Inerte: o {@code ContainerInertSpawner}, uma casa para a Filactéria e a mochila. */
public class InertSpawnerMenu extends AbstractContainerMenu {
    private final Container gerador;

    public InertSpawnerMenu(int id, Inventory mochila) {
        this(id, mochila, new SimpleContainer(1));
    }

    public InertSpawnerMenu(int id, Inventory mochila, Container gerador) {
        super(TCMenus.INERT_SPAWNER, id);
        checkContainerSize(gerador, 1);
        this.gerador = gerador;
        gerador.startOpen(mochila.player);
        this.addSlot(new Slot(gerador, 0, 79, 47, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack pilha) {
                return pilha.getItem() instanceof CrystalPhylacteryItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 84 + linha * 18, Slot.Section.INVENTORY));
            }
        }
        for (int coluna = 0; coluna < 9; coluna++) this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 142, Slot.Section.HOTBAR));
    }

    @Override
    public ItemStack quickMoveStack(Player quem, int qual) {
        Slot de = this.slots.get(qual);
        if (!de.hasItem()) return ItemStack.EMPTY;
        ItemStack pilha = de.getItem();
        ItemStack era = pilha.copy();
        if (qual == 0) {
            if (!this.moveItemStackTo(pilha, 1, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(pilha, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (pilha.isEmpty()) de.setByPlayer(ItemStack.EMPTY);
        else de.setChanged();
        return era;
    }

    @Override
    public boolean stillValid(Player quem) {
        return this.gerador.stillValid(quem);
    }

    @Override
    public void removed(Player quem) {
        super.removed(quem);
        this.gerador.stopOpen(quem);
    }
}
