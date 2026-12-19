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
 * A tela do Desconstrutor Arcano: o {@code ContainerArcaneDeconstructor} da 1.4.0.009, com as medidas
 * dele.
 *
 * <p>O que entra em (80, 48), <b>nove casas de saída</b> numa fileira em (8..152, 84) de onde só se
 * tira, e três casas de Foco de Carga em cima. E as três casas-fantasma de runa da
 * tranca de chave-mestra, no alto.
 *
 * <p><b>As nove casas de saída nunca se enchem</b>, e é assim no original — ver o bloco-entidade.
 */
public class ArcaneDeconstructorMenu extends AbstractContainerMenu {
    public static final int DATA_SIZE = 1;

    /** Quantas casas da máquina aparecem na tela. */
    private static final int À_VISTA = 16;

    private final Container máquina;
    private final ContainerData dados;

    public ArcaneDeconstructorMenu(int id, Inventory mochila) {
        this(id, mochila, new SimpleContainer(ArcaneDeconstructorBlockEntity.SIZE), new SimpleContainerData(DATA_SIZE));
    }

    public ArcaneDeconstructorMenu(int id, Inventory mochila, ArcaneDeconstructorBlockEntity máquina) {
        this(id, mochila, máquina, máquina.data());
    }

    public ArcaneDeconstructorMenu(int id, Inventory mochila, Container máquina, ContainerData dados) {
        super(TCMenus.ARCANE_DECONSTRUCTOR, id);
        checkContainerSize(máquina, ArcaneDeconstructorBlockEntity.SIZE);
        checkContainerDataCount(dados, DATA_SIZE);
        this.máquina = máquina;
        this.dados = dados;
        this.addDataSlots(dados);
        máquina.startOpen(mochila.player);

        this.addSlot(new Slot(máquina, ArcaneDeconstructorBlockEntity.SLOT_INPUT, 80, 48, Slot.Section.CONTAINER));
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(máquina, ArcaneDeconstructorBlockEntity.SLOT_OUTPUT_FIRST + i, 8 + i * 18, 84, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack pilha) {
                    return false;
                }
            });
        }
        for (int i = 0; i < 3; i++) {
            this.addSlot(new Slot(máquina, ArcaneDeconstructorBlockEntity.SLOT_FOCUS_FIRST + i, 62 + i * 18, 28, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack pilha) {
                    return pilha.is(ArcanaItems.FOCI.get("focus_charge"));
                }
            });
        }

        // as três runas da tranca de chave-mestra, fantasmas, no alto da tela como no original
        net.thaumcraft.arcana.keystone.RuneLockMenu.addGhosts(this::addSlot, máquina, ArcaneDeconstructorBlockEntity.SLOT_RUNE_FIRST);

        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 116 + linha * 18, Slot.Section.CONTAINER));
            }
        }
        for (int coluna = 0; coluna < 9; coluna++) {
            this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 174, Slot.Section.CONTAINER));
        }
    }

    /** O quanto o desfazer já andou, de zero a um. */
    public float progress() {
        return Math.min(1.0f, this.dados.get(0) / (float) ArcaneDeconstructorBlockEntity.DECONSTRUCTION_TIME);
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
        } else if (pilha.is(ArcanaItems.FOCI.get("focus_charge"))) {
            if (!this.moveItemStackTo(pilha, 10, 13, false)) return ItemStack.EMPTY;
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
