package net.thaumcraft.arcana.utility;

import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.registry.TCMenus;

/**
 * A bolsa aberta: o {@code ContainerRuneBag} e o {@code ContainerEssenceBag}. As casas da bolsa em duas
 * fileiras, a mochila embaixo, e a casa da própria bolsa travada enquanto ela está aberta.
 */
public abstract class ArcanaBagMenu extends AbstractContainerMenu {
    private final ArcanaBagItem.Kind kind;
    private final SimpleContainer bolsa;
    private final int casaDaBolsa;
    /** A casa da bolsa no menu, ou −1 quando ela está na outra mão. */
    private final int casaTravada;

    protected ArcanaBagMenu(MenuType<?> tipo, ArcanaBagItem.Kind kind, int id, Inventory mochila, int casaDaBolsa,
                            int x0, int colunas) {
        super(tipo, id);
        this.kind = kind;
        this.casaDaBolsa = casaDaBolsa;
        this.bolsa = new SimpleContainer(kind.size);
        ItemStack segurada = mochila.getItem(casaDaBolsa);
        if (segurada.getItem() instanceof ArcanaBagItem item && item.kind() == kind) {
            NonNullList<ItemStack> dentro = ArcanaBagItem.contents(segurada, kind.size);
            for (int i = 0; i < kind.size; i++) this.bolsa.setItem(i, dentro.get(i));
        }
        // o original enche coluna por coluna: duas casas de cima para baixo, depois a próxima coluna
        int índice = 0;
        for (int x = 0; x < colunas; x++) {
            for (int y = 0; y < 2; y++) {
                this.addSlot(new Slot(this.bolsa, índice++, x0 + x * 18, 8 + y * 18, Slot.Section.CONTAINER) {
                    @Override
                    public boolean mayPlace(ItemStack pilha) {
                        return ArcanaBagMenu.this.kind.accepts(pilha);
                    }
                });
            }
        }
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 58 + linha * 18, Slot.Section.INVENTORY));
            }
        }
        int travada = -1;
        for (int coluna = 0; coluna < 9; coluna++) {
            if (coluna == casaDaBolsa) {
                travada = this.slots.size();
                this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 116, Slot.Section.HOTBAR) {
                    @Override
                    public boolean mayPickup(Player gente) {
                        return false;
                    }

                    @Override
                    public boolean mayPlace(ItemStack pilha) {
                        return false;
                    }
                });
            } else {
                this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 116, Slot.Section.HOTBAR));
            }
        }
        this.casaTravada = travada;
    }

    @Override
    public void clicked(int qual, int botão, ContainerInput como, Player quem) {
        if (qual >= 0 && qual == this.casaTravada) return;
        if (como == ContainerInput.SWAP && botão == this.casaDaBolsa) return;
        super.clicked(qual, botão, como, quem);
    }

    @Override
    public ItemStack quickMoveStack(Player quem, int qual) {
        if (qual == this.casaTravada) return ItemStack.EMPTY;
        Slot de = this.slots.get(qual);
        if (!de.hasItem()) return ItemStack.EMPTY;
        ItemStack pilha = de.getItem();
        ItemStack era = pilha.copy();
        int casas = this.kind.size;
        if (qual < casas) {
            if (!this.moveItemStackTo(pilha, casas, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (!this.kind.accepts(pilha) || !this.moveItemStackTo(pilha, 0, casas, false)) {
            return ItemStack.EMPTY;
        }
        if (pilha.isEmpty()) de.setByPlayer(ItemStack.EMPTY);
        else de.setChanged();
        return era;
    }

    @Override
    public boolean stillValid(Player quem) {
        return quem.getInventory().getItem(this.casaDaBolsa).getItem() instanceof ArcanaBagItem item && item.kind() == this.kind;
    }

    /** Fechou: o que ficou dentro volta para a bolsa; se ela sumiu, volta para a mochila. */
    @Override
    public void removed(Player quem) {
        super.removed(quem);
        if (quem.level().isClientSide()) return;
        ItemStack segurada = quem.getInventory().getItem(this.casaDaBolsa);
        if (segurada.getItem() instanceof ArcanaBagItem item && item.kind() == this.kind) {
            java.util.List<ItemStack> lista = new java.util.ArrayList<>();
            for (int i = 0; i < this.kind.size; i++) lista.add(this.bolsa.getItem(i).copy());
            ArcanaBagItem.setContents(segurada, lista);
        } else {
            for (int i = 0; i < this.kind.size; i++) {
                ItemStack coisa = this.bolsa.removeItemNoUpdate(i);
                if (!coisa.isEmpty() && !quem.getInventory().add(coisa)) {
                    quem.drop(coisa, false, net.minecraft.util.Prediction.SERVER_ONLY);
                }
            }
        }
    }

    /** A Bolsa de Runas: oito colunas de duas, a partir do canto. */
    public static class Runes extends ArcanaBagMenu {
        public Runes(int id, Inventory mochila) {
            this(id, mochila, mochila.getSelectedSlot());
        }

        public Runes(int id, Inventory mochila, int casa) {
            super(TCMenus.RUNE_BAG, ArcanaBagItem.Kind.RUNES, id, mochila, casa, 8, 8);
        }
    }

    /** A Bolsa de Essências: seis colunas de duas, mais para dentro. */
    public static class Essences extends ArcanaBagMenu {
        public Essences(int id, Inventory mochila) {
            this(id, mochila, mochila.getSelectedSlot());
        }

        public Essences(int id, Inventory mochila, int casa) {
            super(TCMenus.ESSENCE_BAG, ArcanaBagItem.Kind.ESSENCES, id, mochila, casa, 26, 6);
        }
    }
}
