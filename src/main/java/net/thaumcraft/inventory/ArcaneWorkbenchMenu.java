package net.thaumcraft.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.block.entity.ArcaneWorkbenchBlockEntity;
import net.thaumcraft.crafting.ArcaneRecipe;
import net.thaumcraft.crafting.ArcaneRecipes;
import net.thaumcraft.item.WandItem;
import net.thaumcraft.registry.TCMenus;

import java.util.ArrayList;
import java.util.List;

/**
 * As casas da bancada arcana, nos mesmos lugares do Thaumcraft 4.2.3.5.
 *
 * <p>O resultado fica em (160, 64) e a varinha em (160, 24); a grade de três por três começa em (40, 40)
 * com vinte e quatro pontos de passo, que é bem mais folgado que a grade de dezoito da bancada comum. O
 * inventário de quem joga fica embaixo, a partir de (16, 151).
 */
public class ArcaneWorkbenchMenu extends AbstractContainerMenu {
    private final Container bench;
    /** O que a bancada tinha na última conta, para refazê-la só quando muda. */
    private final NonNullList<ItemStack> seen = NonNullList.withSize(ArcaneWorkbenchBlockEntity.SIZE, ItemStack.EMPTY);
    private final ResultContainer result = new ResultContainer();
    private final Player player;

    public ArcaneWorkbenchMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(ArcaneWorkbenchBlockEntity.SIZE));
    }

    public ArcaneWorkbenchMenu(int id, Inventory inventory, Container bench) {
        super(TCMenus.ARCANE_WORKBENCH, id);
        checkContainerSize(bench, ArcaneWorkbenchBlockEntity.SIZE);
        this.bench = bench;
        this.player = inventory.player;
        bench.startOpen(inventory.player);

        // o resultado, que só sai se a varinha puder pagar
        this.addSlot(new ArcaneResultSlot(this, inventory.player, this.result, 0, 160, 64));
        // a varinha, que fica de lado
        this.addSlot(new Slot(bench, ArcaneWorkbenchBlockEntity.WAND_SLOT, 160, 24, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof WandItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        // a grade
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                this.addSlot(new Slot(bench, col + row * 3, 40 + col * 24, 40 + row * 24, Slot.Section.CONTAINER));
            }
        }
        // o inventário de quem joga
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 16 + col * 18, 151 + row * 18, Slot.Section.INVENTORY));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 16 + col * 18, 209, Slot.Section.HOTBAR));
        }
        this.refresh();
    }

    /**
     * A bancada guarda as coisas no próprio bloco, e um baú não avisa o menu quando alguém mexe nele — por isso o
     * resultado é refeito a cada tique, quando a grade ou a varinha mudam de verdade. (No original o {@code TileMagicWorkbench}
     * avisava a tela a cada mudança.)
     */
    @Override
    public void broadcastChanges() {
        if (this.gridChanged()) this.refresh();
        super.broadcastChanges();
    }

    /** A grade (e a varinha) está diferente da última vez que o resultado foi calculado? */
    private boolean gridChanged() {
        boolean changed = false;
        for (int slot = 0; slot < ArcaneWorkbenchBlockEntity.SIZE; slot++) {
            ItemStack now = this.bench.getItem(slot);
            if (!ItemStack.matches(now, this.seen.get(slot))) {
                this.seen.set(slot, now.copy());
                changed = true;
            }
        }
        return changed;
    }

    /** Refaz o que a grade está pedindo, e se a varinha dá conta de pagar. */
    public void refresh() {
        ArcaneRecipe recipe = this.resolve();
        if (recipe == null || !this.canAfford(recipe)) {
            this.result.setItem(0, ItemStack.EMPTY);
            return;
        }
        this.result.setItem(0, recipe.result().copy());
    }

    /**
     * A receita que a grade fecha para quem está na bancada: as de tabela e, se nenhuma, a montagem de
     * varinha. Sem a pesquisa, a bancada não monta nem mostra o custo — é a regra do original.
     */
    private ArcaneRecipe resolve() {
        ArcaneRecipe recipe = ArcaneRecipes.find(this.grid());
        if (recipe != null) {
            return net.thaumcraft.research.ResearchManager.knows(this.player, recipe.research()) ? recipe : null;
        }
        return net.thaumcraft.crafting.ArcaneWandRecipe.find(this.grid(), this.player);
    }

    private List<ItemStack> grid() {
        List<ItemStack> grid = new ArrayList<>(9);
        for (int slot = 0; slot < 9; slot++) grid.add(this.bench.getItem(slot));
        return grid;
    }

    /** A varinha na bancada tem vis bastante para esta receita? */
    public boolean canAfford(ArcaneRecipe recipe) {
        ItemStack wand = this.bench.getItem(ArcaneWorkbenchBlockEntity.WAND_SLOT);
        if (!(wand.getItem() instanceof WandItem)) return false;
        return WandItem.consume(wand, recipe.cost(), false, this.player);
    }

    /** Cobra o vis da varinha e gasta o que estava na grade. */
    public void take() {
        ArcaneRecipe recipe = this.resolve();
        if (recipe == null) return;
        ItemStack wand = this.bench.getItem(ArcaneWorkbenchBlockEntity.WAND_SLOT);
        if (!WandItem.consume(wand, recipe.cost(), true, this.player)) return;
        for (int slot = 0; slot < 9; slot++) this.bench.removeItem(slot, 1);
        this.refresh();
    }

    @Override
    public void slotsChanged(Container container) {
        this.refresh();
        super.slotsChanged(container);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.bench.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.bench.stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // as casas da bancada vão para o inventário e vice-versa, como em qualquer bancada
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int benchSlots = 11;
        if (index < benchSlots) {
            if (!this.moveItemStackTo(stack, benchSlots, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, 1, benchSlots, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    /** O que a grade daria, se a varinha desse conta. */
    public ArcaneRecipe pending() {
        return this.resolve();
    }

    /** A varinha posta na bancada, ou vazio. */
    public ItemStack wand() {
        return this.bench.getItem(ArcaneWorkbenchBlockEntity.WAND_SLOT);
    }
}
