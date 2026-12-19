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
import net.thaumcraft.registry.TCMenus;

/**
 * A tela do Refinador de Essência: o {@code ContainerEssenceRefiner} da 1.4.0.009, com as medidas dele.
 *
 * <p>A cruz de cinco no meio — em cima em (80, 41), à esquerda em (48, 73), no meio em (80, 73), à direita em
 * (112, <b>74</b>), um pixel abaixo das outras, como no original, e em baixo em (80, 106) — e a saída em
 * (143, 109), de onde só se tira.
 *
 * <p><b>Shift-clique não põe nada na cruz</b>: do inventário ele só passa coisas para a barra e da barra para
 * o inventário. É o {@code transferStackInSlot} do original, que nunca manda nada para a máquina — a cruz é
 * para se montar à mão, casa a casa.
 *
 * <p>E as três <b>casas-fantasma de runa</b> no alto, da tranca de chave-mestra.
 */
public class EssenceRefinerMenu extends AbstractContainerMenu {
    public static final int DATA_SIZE = 2;
    public static final int DATA_REMAINING = 0;
    public static final int DATA_POWERED = 1;

    /** Quantas casas da máquina aparecem na tela: a cruz e a saída. */
    private static final int À_VISTA = 9;
    private static final int INVENTORY_END = À_VISTA + 27;

    private final Container refinador;
    private final ContainerData dados;

    public EssenceRefinerMenu(int id, Inventory mochila) {
        this(id, mochila, new SimpleContainer(EssenceRefinerBlockEntity.SIZE), new SimpleContainerData(DATA_SIZE));
    }

    public EssenceRefinerMenu(int id, Inventory mochila, EssenceRefinerBlockEntity refinador) {
        this(id, mochila, refinador, refinador.data());
    }

    public EssenceRefinerMenu(int id, Inventory mochila, Container refinador, ContainerData dados) {
        super(TCMenus.ESSENCE_REFINER, id);
        checkContainerSize(refinador, EssenceRefinerBlockEntity.SIZE);
        checkContainerDataCount(dados, DATA_SIZE);
        this.refinador = refinador;
        this.dados = dados;
        this.addDataSlots(dados);
        refinador.startOpen(mochila.player);

        int[][] cruz = {{80, 41}, {48, 73}, {80, 73}, {112, 74}, {80, 106}};
        for (int i = 0; i < cruz.length; i++) {
            this.addSlot(new Slot(refinador, EssenceRefinerBlockEntity.SLOT_GRID_FIRST + i, cruz[i][0], cruz[i][1],
                    Slot.Section.CONTAINER));
        }
        this.addSlot(new Slot(refinador, EssenceRefinerBlockEntity.SLOT_OUTPUT, 143, 109, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack pilha) {
                return false;
            }
        });

        // as três runas da tranca de chave-mestra, fantasmas, no alto da tela como no original
        net.thaumcraft.arcana.keystone.RuneLockMenu.addGhosts(this::addSlot, refinador, EssenceRefinerBlockEntity.SLOT_RUNE_FIRST);

        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 9; coluna++) {
                this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 150 + linha * 18, Slot.Section.CONTAINER));
            }
        }
        for (int coluna = 0; coluna < 9; coluna++) {
            this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 208, Slot.Section.CONTAINER));
        }
    }

    /** Quanto falta da refinação, em batidas. */
    public int remaining() {
        return this.dados.get(DATA_REMAINING);
    }

    /** Se há uma refinação em curso. */
    public boolean refining() {
        return this.remaining() > 0;
    }

    /** O quanto ela já andou, de zero a um. */
    public float progress() {
        return this.refining() ? 1.0f - this.remaining() / (float) EssenceRefinerBlockEntity.REFINE_TIME : 0.0f;
    }

    /** Se a rede está a dar o bastante para uma batida. */
    public boolean powered() {
        return this.dados.get(DATA_POWERED) != 0;
    }

    @Override
    public ItemStack quickMoveStack(Player quem, int qual) {
        Slot casa = this.slots.get(qual);
        if (casa == null || !casa.hasItem()) return ItemStack.EMPTY;

        ItemStack pilha = casa.getItem();
        ItemStack movido = pilha.copy();
        if (qual < À_VISTA) {
            if (!this.moveItemStackTo(pilha, À_VISTA, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (qual < INVENTORY_END) {
            if (!this.moveItemStackTo(pilha, INVENTORY_END, this.slots.size(), false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(pilha, À_VISTA, INVENTORY_END, false)) {
            return ItemStack.EMPTY;
        }

        if (pilha.isEmpty()) casa.set(ItemStack.EMPTY);
        else casa.setChanged();
        if (pilha.getCount() == movido.getCount()) return ItemStack.EMPTY;
        casa.onTake(quem, pilha);
        return movido;
    }

    /** A casa-fantasma de runa grava uma cópia do que está na mão, e não come nada. */
    @Override
    public void clicked(int qual, int botão, net.minecraft.world.inventory.ContainerInput como, Player quem) {
        if (net.thaumcraft.arcana.keystone.RuneLockMenu.clickGhost(this, qual, como, this.refinador)) return;
        super.clicked(qual, botão, como, quem);
    }

    @Override
    public boolean stillValid(Player quem) {
        return this.refinador.stillValid(quem);
    }

    @Override
    public void removed(Player quem) {
        super.removed(quem);
        this.refinador.stopOpen(quem);
    }
}
