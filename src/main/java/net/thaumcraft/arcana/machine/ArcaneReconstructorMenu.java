package net.thaumcraft.arcana.machine;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.registry.TCMenus;

/**
 * A tela do Reconstrutor Arcano: o {@code ContainerArcaneReconstructor} da 1.4.0.009.
 *
 * <p>Três focos em baixo, a peça em conserto no meio — de onde só se tira —, <b>seis casas de entrada</b>
 * à esquerda e <b>seis de saída</b> à direita, em duas colunas de três cada.
 *
 * <p>E as três <b>casas-fantasma de runa</b> no alto, da tranca de chave-mestra.
 */
public class ArcaneReconstructorMenu extends AbstractContainerMenu {
    /** Quantas casas da máquina aparecem na tela. */
    private static final int À_VISTA = 19;

    private final Container máquina;

    public ArcaneReconstructorMenu(int id, Inventory mochila) {
        this(id, mochila, new SimpleContainer(ArcaneReconstructorBlockEntity.SIZE));
    }

    public ArcaneReconstructorMenu(int id, Inventory mochila, Container máquina) {
        super(TCMenus.ARCANE_RECONSTRUCTOR, id);
        checkContainerSize(máquina, ArcaneReconstructorBlockEntity.SIZE);
        this.máquina = máquina;
        máquina.startOpen(mochila.player);

        for (int i = 0; i < 3; i++) {
            this.addSlot(new Slot(máquina, ArcaneReconstructorBlockEntity.SLOT_FOCUS_FIRST + i, 62 + i * 18, 88, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack pilha) {
                    return pilha.is(ArcanaItems.FOCI.get("focus_charge")) || pilha.is(ArcanaItems.FOCI.get("focus_mana"));
                }
            });
        }
        this.addSlot(new Slot(máquina, ArcaneReconstructorBlockEntity.SLOT_WORKING, 80, 48, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack pilha) {
                return false;
            }
        });

        int casa = ArcaneReconstructorBlockEntity.SLOT_IN_FIRST;
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 2; coluna++) {
                this.addSlot(new Slot(máquina, casa++, 8 + coluna * 18, 30 + linha * 18, Slot.Section.CONTAINER));
            }
        }
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 2; coluna++) {
                this.addSlot(new Slot(máquina, casa++, 134 + coluna * 18, 30 + linha * 18, Slot.Section.CONTAINER));
            }
        }

        // as três runas da tranca de chave-mestra, fantasmas, no alto da tela como no original
        net.thaumcraft.arcana.keystone.RuneLockMenu.addGhosts(this::addSlot, máquina, ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST);

        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 118 + linha * 18, Slot.Section.CONTAINER));
            }
        }
        for (int coluna = 0; coluna < 9; coluna++) {
            this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 176, Slot.Section.CONTAINER));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player quem, int qual) {
        ItemStack movido = ItemStack.EMPTY;
        Slot casa = this.slots.get(qual);
        if (casa == null || !casa.hasItem()) return movido;

        ItemStack pilha = casa.getItem();
        movido = pilha.copy();
        if (qual < À_VISTA) {
            if (!this.moveItemStackTo(pilha, À_VISTA, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (pilha.is(ArcanaItems.FOCI.get("focus_charge")) || pilha.is(ArcanaItems.FOCI.get("focus_mana"))) {
            if (!this.moveItemStackTo(pilha, 0, 3, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(pilha, 4, 10, false)) {
            return ItemStack.EMPTY;
        }

        if (pilha.isEmpty()) casa.set(ItemStack.EMPTY);
        else casa.setChanged();
        return movido;
    }

    /** A casa-fantasma de runa grava uma cópia do que está na mão, e não come nada. */
    @Override
    public void clicked(int qual, int botão, net.minecraft.world.inventory.ContainerInput como, Player quem) {
        if (net.thaumcraft.arcana.keystone.RuneLockMenu.clickGhost(this, qual, como, this.máquina)) return;
        super.clicked(qual, botão, como, quem);
    }

    @Override
    public boolean stillValid(Player quem) {
        return this.máquina.stillValid(quem);
    }

    @Override
    public void removed(Player quem) {
        super.removed(quem);
        this.máquina.stopOpen(quem);
    }
}
