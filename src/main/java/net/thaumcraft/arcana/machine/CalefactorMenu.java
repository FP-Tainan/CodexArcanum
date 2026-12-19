package net.thaumcraft.arcana.machine;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.registry.TCMenus;

/**
 * A tela do Calefator: o {@code ContainerCalefactor} da 1.4.0.009, com as medidas dele.
 *
 * <p>Seis casas à vista: o que entra em (80, 48), o que sai em (80, 88), <b>três focos</b> em cima — e só
 * de Carga ou de Mana — e a <b>sobra de pó</b> em (110, 84), de onde só se tira.
 *
 * <p>E as três <b>casas-fantasma de runa</b> no alto, (62, 8) a (98, 8), da tranca de chave-mestra.
 */
public class CalefactorMenu extends AbstractContainerMenu {
    public static final int DATA_SIZE = 2;
    public static final int DATA_COOK = 0;
    public static final int DATA_COOK_TOTAL = 1;

    /** Quantas casas da máquina aparecem na tela. */
    private static final int À_VISTA = 9;

    private final Container calefator;
    private final ContainerData dados;

    public CalefactorMenu(int id, Inventory mochila) {
        this(id, mochila, new SimpleContainer(CalefactorBlockEntity.SIZE), new SimpleContainerData(DATA_SIZE));
    }

    public CalefactorMenu(int id, Inventory mochila, CalefactorBlockEntity calefator) {
        this(id, mochila, calefator, calefator.data());
    }

    public CalefactorMenu(int id, Inventory mochila, Container calefator, ContainerData dados) {
        super(TCMenus.CALEFACTOR, id);
        checkContainerSize(calefator, CalefactorBlockEntity.SIZE);
        checkContainerDataCount(dados, DATA_SIZE);
        this.calefator = calefator;
        this.dados = dados;
        this.addDataSlots(dados);
        calefator.startOpen(mochila.player);

        this.addSlot(new Slot(calefator, CalefactorBlockEntity.SLOT_INPUT, 80, 48, Slot.Section.CONTAINER));
        this.addSlot(new Slot(calefator, CalefactorBlockEntity.SLOT_OUTPUT, 80, 88, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack pilha) {
                return false;
            }
        });
        for (int i = 0; i < 3; i++) {
            this.addSlot(new Slot(calefator, CalefactorBlockEntity.SLOT_FOCUS_FIRST + i, 62 + i * 18, 28, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack pilha) {
                    return pilha.is(ArcanaItems.FOCI.get("focus_charge")) || pilha.is(ArcanaItems.FOCI.get("focus_mana"));
                }
            });
        }
        this.addSlot(new Slot(calefator, CalefactorBlockEntity.SLOT_DUST, 110, 84, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack pilha) {
                return false;
            }
        });

        // as três runas da tranca de chave-mestra, fantasmas, no alto da tela como no original
        net.thaumcraft.arcana.keystone.RuneLockMenu.addGhosts(this::addSlot, calefator, CalefactorBlockEntity.SLOT_RUNE_FIRST);

        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 122 + linha * 18, Slot.Section.CONTAINER));
            }
        }
        for (int coluna = 0; coluna < 9; coluna++) {
            this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 180, Slot.Section.CONTAINER));
        }
    }

    /** O quanto o cozimento já andou, de zero a um. */
    public float cooked() {
        int total = this.dados.get(DATA_COOK_TOTAL);
        return total <= 0 ? 0.0f : Math.min(1.0f, this.dados.get(DATA_COOK) / (float) total);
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
            if (!this.moveItemStackTo(pilha, 2, 5, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(pilha, 0, 1, false)) {
            return ItemStack.EMPTY;
        }

        if (pilha.isEmpty()) casa.set(ItemStack.EMPTY);
        else casa.setChanged();
        return movido;
    }

    /** A casa-fantasma de runa grava uma cópia do que está na mão, e não come nada. */
    @Override
    public void clicked(int qual, int botão, net.minecraft.world.inventory.ContainerInput como, Player quem) {
        if (net.thaumcraft.arcana.keystone.RuneLockMenu.clickGhost(this, qual, como, this.calefator)) return;
        super.clicked(qual, botão, como, quem);
    }

    @Override
    public boolean stillValid(Player quem) {
        return this.calefator.stillValid(quem);
    }

    @Override
    public void removed(Player quem) {
        super.removed(quem);
        this.calefator.stopOpen(quem);
    }
}
