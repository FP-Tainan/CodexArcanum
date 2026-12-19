package net.thaumcraft.arcana.keystone;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * O que toda tela de fechadura tem: as três <b>casas-fantasma</b> de runa e a mochila de quem a abre.
 *
 * <p>A casa-fantasma é o {@code SlotGhostRune} do original: clicar nela com uma runa na mão grava uma
 * <b>cópia</b> e a runa continua na mão; clicar de mão vazia apaga. A fechadura não come runa nenhuma, e por
 * isso quebrá-la não devolve nada.
 *
 * <p>As outras casas do bloco (o baú, o foco) são casas de verdade, e o Shift leva a coisa entre elas e a
 * mochila.
 */
public abstract class RuneLockMenu extends AbstractContainerMenu {
    protected final Container bloco;
    /** Quantas casas do começo da lista são do bloco (as fantasmas inclusive). */
    protected int casasDoBloco;

    protected RuneLockMenu(@Nullable MenuType<?> tipo, int id, Container bloco) {
        super(tipo, id);
        this.bloco = bloco;
    }

    /** Uma casa-fantasma de runa. */
    public static class GhostSlot extends Slot {
        public GhostSlot(Container onde, int qual, int x, int y) {
            super(onde, qual, x, y, Slot.Section.CONTAINER);
        }

        @Override
        public boolean mayPlace(ItemStack pilha) {
            return Keystones.isRune(pilha);
        }

        @Override
        public boolean mayPickup(Player quem) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    /** Uma casa de verdade que só aceita o que o filtro deixa, uma coisa de cada vez. */
    public static class OnlySlot extends Slot {
        private final Predicate<ItemStack> aceita;

        public OnlySlot(Container onde, int qual, int x, int y, Predicate<ItemStack> aceita) {
            super(onde, qual, x, y, Slot.Section.CONTAINER);
            this.aceita = aceita;
        }

        @Override
        public boolean mayPlace(ItemStack pilha) {
            return this.aceita.test(pilha);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    protected void ghosts(int primeira, int x, int y) {
        for (int i = 0; i < Keystones.RUNES; i++) this.addSlot(new GhostSlot(this.bloco, primeira + i, x + 18 * i, y));
    }

    /** A mochila: três fileiras a partir de {@code y} e a barra 58 abaixo. */
    protected void player(Inventory mochila, int y) {
        this.casasDoBloco = this.slots.size();
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, y + linha * 18, Slot.Section.INVENTORY));
            }
        }
        for (int coluna = 0; coluna < 9; coluna++) this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, y + 58, Slot.Section.HOTBAR));
    }

    @Override
    public void clicked(int qual, int botão, ContainerInput como, Player quem) {
        if (clickGhost(this, qual, como, this.bloco)) return;
        super.clicked(qual, botão, como, quem);
    }

    /**
     * O clique numa casa-fantasma, também para as telas que não descendem desta (as das máquinas trancáveis:
     * Calefator, Refinador, Desconstrutor e Reconstrutor). Devolve se era uma casa-fantasma.
     */
    public static boolean clickGhost(AbstractContainerMenu tela, int qual, ContainerInput como, Container bloco) {
        if (qual < 0 || qual >= tela.slots.size() || !(tela.slots.get(qual) instanceof GhostSlot fantasma)) return false;
        if (como == ContainerInput.PICKUP || como == ContainerInput.QUICK_MOVE) {
            ItemStack mão = tela.getCarried();
            if (mão.isEmpty()) fantasma.set(ItemStack.EMPTY);
            else if (fantasma.mayPlace(mão)) fantasma.set(mão.copyWithCount(1));
            bloco.setChanged();
        }
        return true;
    }

    /** As três casas-fantasma das máquinas, no alto da tela, onde o original as tinha. */
    public static void addGhosts(java.util.function.Consumer<Slot> põe, Container bloco, int primeira) {
        for (int i = 0; i < Keystones.RUNES; i++) põe.accept(new GhostSlot(bloco, primeira + i, 62 + 18 * i, 8));
    }

    @Override
    public ItemStack quickMoveStack(Player quem, int qual) {
        Slot de = this.slots.get(qual);
        if (!de.hasItem()) return ItemStack.EMPTY;
        ItemStack pilha = de.getItem();
        ItemStack era = pilha.copy();
        if (qual < this.casasDoBloco) {
            if (!this.moveItemStackTo(pilha, this.casasDoBloco, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (!this.moveToBlock(pilha)) {
            return ItemStack.EMPTY;
        }
        if (pilha.isEmpty()) de.setByPlayer(ItemStack.EMPTY);
        else de.setChanged();
        return era;
    }

    /** Leva da mochila para as casas de verdade do bloco; as fantasmas ficam de fora. */
    protected boolean moveToBlock(ItemStack pilha) {
        boolean moveu = false;
        for (int i = 0; i < this.casasDoBloco && !pilha.isEmpty(); i++) {
            Slot casa = this.slots.get(i);
            if (casa instanceof GhostSlot || !casa.mayPlace(pilha)) continue;
            moveu |= this.moveItemStackTo(pilha, i, i + 1, false);
        }
        return moveu;
    }

    @Override
    public boolean stillValid(Player quem) {
        return this.bloco.stillValid(quem);
    }

    @Override
    public void removed(Player quem) {
        super.removed(quem);
        this.bloco.stopOpen(quem);
    }
}
