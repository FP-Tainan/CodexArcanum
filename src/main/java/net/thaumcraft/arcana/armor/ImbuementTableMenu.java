package net.thaumcraft.arcana.armor;

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.registry.TCMenus;

/**
 * As casas da Mesa de Imbuir: o {@code ContainerArmorInfuser}.
 *
 * <p>São cinco, e só cinco: a da mesa, no meio, e embaixo as quatro do corpo de quem a usa — elmo, peito,
 * calças e botas. A mochila não aparece; a peça vai e volta <b>do corpo</b>, com um clique de Shift.
 *
 * <p>Escolher uma imbuição é um clique de botão: o número é o lugar dela em {@link Imbuement#values()}, e o
 * servidor confere tudo de novo antes de imbuir.
 */
public class ImbuementTableMenu extends AbstractContainerMenu {
    /** O tamanho da folha: a do original, com uma coluna a mais. */
    public static final int WIDTH = 299;
    public static final int HEIGHT = 250;
    /** Onde fica a casa da mesa. */
    public static final int TABLE_X = 139;
    public static final int TABLE_Y = 197;

    /** As casas do corpo, na ordem da tela. */
    public static final EquipmentSlot[] BODY = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET};
    private static final Identifier[] EMPTY = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

    private final Container mesa;

    public ImbuementTableMenu(int id, Inventory mochila) {
        this(id, mochila, new SimpleContainer(1));
    }

    public ImbuementTableMenu(int id, Inventory mochila, Container mesa) {
        super(TCMenus.IMBUEMENT_TABLE, id);
        checkContainerSize(mesa, 1);
        this.mesa = mesa;
        mesa.startOpen(mochila.player);

        this.addSlot(new Slot(mesa, 0, TABLE_X, TABLE_Y, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack pilha) {
                return Imbuements.slotOf(pilha) != null;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int i = 0; i < BODY.length; i++) {
            this.addSlot(new ArmorSlot(mochila, mochila.player, BODY[i], Inventory.INVENTORY_SIZE + BODY[i].getIndex(),
                    112 + 18 * i, 221, EMPTY[i]));
        }
    }

    /** A peça na mesa. */
    public ItemStack piece() {
        return this.getSlot(0).getItem();
    }

    @Override
    public boolean clickMenuButton(Player quem, int qual) {
        Imbuement[] todas = Imbuement.values();
        if (qual < 0 || qual >= todas.length) return false;
        ItemStack peça = this.mesa.getItem(0);
        if (!Imbuements.imbue(peça, todas[qual], quem.hasInfiniteMaterials())) return false;
        this.mesa.setChanged();
        this.broadcastChanges();
        return true;
    }

    /**
     * O Shift: da mesa vai para a casa do corpo onde a peça se veste, e do corpo vai para a mesa — cada um só
     * se o outro lado estiver vazio, como no original.
     */
    @Override
    public ItemStack quickMoveStack(Player quem, int qual) {
        Slot de = this.slots.get(qual);
        ItemStack pilha = de.getItem();
        EquipmentSlot casa = Imbuements.slotOf(pilha);
        if (pilha.isEmpty() || casa == null) return ItemStack.EMPTY;
        Slot para;
        if (qual == 0) {
            int onde = java.util.Arrays.asList(BODY).indexOf(casa);
            para = this.slots.get(1 + onde);
        } else {
            para = this.slots.get(0);
        }
        if (para.hasItem() || !para.mayPlace(pilha)) return ItemStack.EMPTY;
        para.setByPlayer(pilha.copy(), ItemStack.EMPTY);
        de.setByPlayer(ItemStack.EMPTY, pilha);
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player quem) {
        return this.mesa.stillValid(quem);
    }

    @Override
    public void removed(Player quem) {
        super.removed(quem);
        this.mesa.stopOpen(quem);
    }
}
