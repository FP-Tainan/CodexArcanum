package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.thaumcraft.arcana.keystone.RuneLockMenu;
import net.thaumcraft.registry.TCMenus;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A Bancada do Mago aberta: o {@code ContainerMagiciansWorkbench}.
 *
 * <p>Duas grades de criação lado a lado, cada uma com o seu resultado; o depósito de vinte e sete casas à
 * direita; a mochila embaixo e as três runas da fechadura no canto. O que fica nas grades <b>fica</b> quando a
 * tela fecha — a bancada é um móvel, não uma mesa de trabalho que devolve tudo.
 *
 * <p>Duas coisas que a mesa do jogo não faz:
 * <ul>
 *   <li>Quando criar gastaria a <b>última</b> unidade de uma casa da grade e o depósito tem mais daquilo, sai do
 *   depósito e a grade continua montada — o {@code searchAndDecrement} do original.</li>
 *   <li>Cada coisa criada é <b>lembrada</b> (oito, no máximo), e um clique na lembrança monta a receita de novo
 *   tirando as coisas do depósito. Shift e clique tranca ou destranca a lembrança.</li>
 * </ul>
 */
public class MagiciansWorkbenchMenu extends RuneLockMenu {
    /** Os botões: as duas limpezas, a montagem de uma lembrança e o trinco dela. */
    public static final int CLEAR_FIRST = 0;
    public static final int CLEAR_SECOND = 1;
    public static final int RECALL = 10;
    public static final int LOCK = 20;

    private final @Nullable MagiciansWorkbenchBlockEntity bancada;
    private final Player quem;
    private final boolean upgraded;
    private final Grid primeira;
    private final Grid segunda;
    private final ResultContainer resultadoA = new ResultContainer();
    private final ResultContainer resultadoB = new ResultContainer();
    private final NonNullList<ItemStack> visto = NonNullList.withSize(MagiciansWorkbenchBlockEntity.STORAGE_START, ItemStack.EMPTY);

    /** Onde começa cada pedaço na lista de casas. */
    public final int resultA, segundaInicio, resultB, depósito, mochila, barra, runas;

    public MagiciansWorkbenchMenu(int id, Inventory inventory, MagiciansWorkbenchBlockEntity.Opening abertura) {
        this(id, inventory, inventory.player.level().getBlockEntity(abertura.pos()) instanceof MagiciansWorkbenchBlockEntity achou
                ? achou : null, abertura.upgraded());
    }

    public MagiciansWorkbenchMenu(int id, Inventory inventory, MagiciansWorkbenchBlockEntity bancada) {
        this(id, inventory, bancada, bancada.upgraded());
    }

    private MagiciansWorkbenchMenu(int id, Inventory inventory, @Nullable MagiciansWorkbenchBlockEntity bancada, boolean melhorada) {
        super(TCMenus.MAGICIANS_WORKBENCH, id, bancada != null ? bancada : new SimpleContainer(MagiciansWorkbenchBlockEntity.SIZE));
        this.bancada = bancada;
        this.quem = inventory.player;
        this.upgraded = melhorada;
        this.bloco.startOpen(inventory.player);
        this.primeira = new Grid(this.bloco, 0, 3, 3);
        this.segunda = this.upgraded ? new Grid(this.bloco, MagiciansWorkbenchBlockEntity.SECOND, 3, 3)
                : new Grid(this.bloco, MagiciansWorkbenchBlockEntity.SECOND, 2, 2);

        for (int i = 0; i < 3; i++) {
            for (int k = 0; k < 3; k++) this.addSlot(new Slot(this.bloco, k + i * 3, 19 + k * 18, 29 + i * 18, Slot.Section.CONTAINER));
        }
        this.resultA = this.slots.size();
        this.addSlot(new CraftSlot(this.quem, this.primeira, this.resultadoA, 37, 89));
        this.segundaInicio = this.slots.size();
        if (this.upgraded) {
            for (int i = 0; i < 3; i++) {
                for (int k = 0; k < 3; k++) {
                    this.addSlot(new Slot(this.bloco, MagiciansWorkbenchBlockEntity.SECOND + k + i * 3, 93 + k * 18, 29 + i * 18,
                            Slot.Section.CONTAINER));
                }
            }
        } else {
            for (int i = 0; i < 2; i++) {
                for (int k = 0; k < 2; k++) {
                    this.addSlot(new Slot(this.bloco, MagiciansWorkbenchBlockEntity.SECOND + k + i * 2, 102 + k * 18, 38 + i * 18,
                            Slot.Section.CONTAINER));
                }
            }
        }
        this.resultB = this.slots.size();
        this.addSlot(new CraftSlot(this.quem, this.segunda, this.resultadoB, 111, 89));
        this.depósito = this.slots.size();
        for (int i = 0; i < 9; i++) {
            for (int k = 0; k < 3; k++) {
                this.addSlot(new Slot(this.bloco, MagiciansWorkbenchBlockEntity.STORAGE_START + k + i * 3, 167 + k * 18, 1 + i * 18,
                        Slot.Section.CONTAINER));
            }
        }
        this.mochila = this.slots.size();
        for (int i = 0; i < 3; i++) {
            for (int k = 0; k < 9; k++) this.addSlot(new Slot(inventory, k + i * 9 + 9, 20 + k * 18, 168 + i * 18, Slot.Section.INVENTORY));
        }
        this.barra = this.slots.size();
        for (int k = 0; k < 9; k++) this.addSlot(new Slot(inventory, k, 20 + k * 18, 226, Slot.Section.HOTBAR));
        this.runas = this.slots.size();
        this.addSlot(new GhostSlot(this.bloco, MagiciansWorkbenchBlockEntity.RUNES_START, 194, 177));
        this.addSlot(new GhostSlot(this.bloco, MagiciansWorkbenchBlockEntity.RUNES_START + 1, 194, 195));
        this.addSlot(new GhostSlot(this.bloco, MagiciansWorkbenchBlockEntity.RUNES_START + 2, 194, 213));
        this.casasDoBloco = this.slots.size();
        this.refresh();
    }

    public @Nullable MagiciansWorkbenchBlockEntity workbench() {
        return this.bancada;
    }

    public boolean upgraded() {
        return this.upgraded;
    }

    public List<MagiciansWorkbenchBlockEntity.Memory> memory() {
        return this.bancada == null ? List.of() : this.bancada.memory();
    }

    // ------------------------------------------------------------------ as grades

    /** Uma grade de criação que é um pedaço das casas da bancada. */
    public static final class Grid implements CraftingContainer {
        private final Container dono;
        private final int início, largura, altura;

        Grid(Container dono, int início, int largura, int altura) {
            this.dono = dono;
            this.início = início;
            this.largura = largura;
            this.altura = altura;
        }

        public boolean small() {
            return this.largura == 2;
        }

        @Override
        public int getWidth() {
            return this.largura;
        }

        @Override
        public int getHeight() {
            return this.altura;
        }

        @Override
        public List<ItemStack> getItems() {
            List<ItemStack> lista = new ArrayList<>();
            for (int i = 0; i < this.getContainerSize(); i++) lista.add(this.getItem(i));
            return lista;
        }

        @Override
        public int getContainerSize() {
            return this.largura * this.altura;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < this.getContainerSize(); i++) if (!this.getItem(i).isEmpty()) return false;
            return true;
        }

        @Override
        public ItemStack getItem(int qual) {
            return this.dono.getItem(this.início + qual);
        }

        @Override
        public ItemStack removeItem(int qual, int quantos) {
            return this.dono.removeItem(this.início + qual, quantos);
        }

        @Override
        public ItemStack removeItemNoUpdate(int qual) {
            return this.dono.removeItemNoUpdate(this.início + qual);
        }

        @Override
        public void setItem(int qual, ItemStack pilha) {
            this.dono.setItem(this.início + qual, pilha);
        }

        @Override
        public void setChanged() {
            this.dono.setChanged();
        }

        @Override
        public boolean stillValid(Player quem) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < this.getContainerSize(); i++) this.setItem(i, ItemStack.EMPTY);
        }

        @Override
        public void fillStackedContents(StackedItemContents conta) {
            for (int i = 0; i < this.getContainerSize(); i++) conta.accountSimpleStack(this.getItem(i));
        }
    }

    /** O resultado de uma grade: a casa do original, que gasta do depósito antes de desmontar a grade. */
    private final class CraftSlot extends ResultSlot {
        private final Grid grade;

        CraftSlot(Player quem, Grid grade, ResultContainer resultado, int x, int y) {
            super(quem, grade, resultado, 0, x, y);
            this.grade = grade;
        }

        @Override
        public void onTake(Player gente, ItemStack levou) {
            this.checkTakeAchievements(levou);
            MagiciansWorkbenchMenu.this.craft(this.grade, levou);
        }
    }

    // ------------------------------------------------------------------ criar

    @Override
    public void broadcastChanges() {
        boolean mudou = false;
        for (int i = 0; i < this.visto.size(); i++) {
            ItemStack agora = this.bloco.getItem(i);
            if (!ItemStack.matches(agora, this.visto.get(i))) {
                this.visto.set(i, agora.copy());
                mudou = true;
            }
        }
        if (mudou) this.refresh();
        super.broadcastChanges();
    }

    /** Os dois resultados, pelas receitas do jogo. Só o servidor sabe das receitas. */
    public void refresh() {
        if (!(this.quem.level() instanceof ServerLevel level)) return;
        this.resultadoA.setItem(0, result(level, this.primeira));
        this.resultadoB.setItem(0, result(level, this.segunda));
    }

    private static ItemStack result(ServerLevel level, Grid grade) {
        CraftingInput entrada = grade.asCraftInput();
        if (entrada.isEmpty()) return ItemStack.EMPTY;
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, entrada, level)
                .map(achou -> achou.value().assemble(entrada))
                .filter(pilha -> pilha.isItemEnabled(level.enabledFeatures()))
                .orElse(ItemStack.EMPTY);
    }

    /** Criou: lembra a receita, gasta uma de cada casa (do depósito, se for a última) e devolve as sobras. */
    private void craft(Grid grade, ItemStack saiu) {
        if (!(this.quem.level() instanceof ServerLevel level) || this.bancada == null) return;
        if (!saiu.isEmpty()) this.bancada.remember(saiu, grade.getItems(), grade.small());
        CraftingInput.Positioned posta = grade.asPositionedCraftInput();
        CraftingInput entrada = posta.input();
        NonNullList<ItemStack> sobras = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, entrada, level)
                .map(achou -> achou.value().getRemainingItems(entrada))
                .orElseGet(() -> CraftingRecipe.defaultCraftingReminder(entrada));
        for (int y = 0; y < entrada.height(); y++) {
            for (int x = 0; x < entrada.width(); x++) {
                int casa = x + posta.left() + (y + posta.top()) * grade.getWidth();
                ItemStack ali = grade.getItem(casa);
                ItemStack sobra = sobras.get(x + y * entrada.width());
                if (ali.isEmpty()) {
                    if (!sobra.isEmpty()) grade.setItem(casa, sobra);
                    continue;
                }
                if (ali.getCount() <= 1 && this.takeFromStorage(ali, sobra)) continue;
                grade.removeItem(casa, 1);
                ali = grade.getItem(casa);
                if (sobra.isEmpty()) continue;
                if (ali.isEmpty()) grade.setItem(casa, sobra);
                else if (ItemStack.isSameItemSameComponents(ali, sobra)) {
                    sobra.grow(ali.getCount());
                    grade.setItem(casa, sobra);
                } else this.give(sobra);
            }
        }
        this.refresh();
    }

    /** O {@code searchAndDecrement}: gasta do depósito uma igual; a sobra fica no lugar ou vai para quem cria. */
    private boolean takeFromStorage(ItemStack igual, ItemStack sobra) {
        for (int i = MagiciansWorkbenchBlockEntity.STORAGE_START; i < MagiciansWorkbenchBlockEntity.RUNES_START; i++) {
            ItemStack guardada = this.bloco.getItem(i);
            if (guardada.isEmpty() || !ItemStack.isSameItemSameComponents(guardada, igual)) continue;
            this.bloco.removeItem(i, 1);
            if (!sobra.isEmpty()) {
                if (this.bloco.getItem(i).isEmpty()) this.bloco.setItem(i, sobra);
                else this.give(sobra);
            }
            return true;
        }
        return false;
    }

    private void give(ItemStack coisa) {
        if (!this.quem.getInventory().add(coisa)) this.quem.drop(coisa, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    // ------------------------------------------------------------------ os botões

    @Override
    public boolean clickMenuButton(Player gente, int qual) {
        if (this.bancada == null) return false;
        if (qual == CLEAR_FIRST || qual == CLEAR_SECOND) {
            int de = qual == CLEAR_FIRST ? 0 : this.segundaInicio;
            int até = qual == CLEAR_FIRST ? this.resultA : this.resultB;
            for (int i = de; i < até; i++) this.quickMoveStack(gente, i);
            this.refresh();
            return true;
        }
        if (qual >= RECALL && qual < RECALL + MagiciansWorkbenchBlockEntity.MEMORY) {
            this.recall(qual - RECALL);
            return true;
        }
        if (qual >= LOCK && qual < LOCK + MagiciansWorkbenchBlockEntity.MEMORY) {
            this.bancada.toggleLock(qual - LOCK);
            return true;
        }
        return false;
    }

    /** O que uma lembrança pede de cada coisa, juntando as iguais. */
    private static List<ItemStack> needs(MagiciansWorkbenchBlockEntity.Memory lembrança) {
        List<ItemStack> soma = new ArrayList<>();
        fora:
        for (ItemStack c : lembrança.components()) {
            if (c.isEmpty()) continue;
            for (ItemStack já : soma) {
                if (ItemStack.isSameItemSameComponents(já, c)) {
                    já.grow(1);
                    continue fora;
                }
            }
            soma.add(c.copyWithCount(1));
        }
        return soma;
    }

    /** Se o depósito tem tudo o que a lembrança pede: o {@code hasComponents}. */
    public boolean hasComponents(int qual) {
        List<MagiciansWorkbenchBlockEntity.Memory> lista = this.memory();
        if (qual < 0 || qual >= lista.size()) return false;
        for (ItemStack precisa : needs(lista.get(qual))) {
            int tem = 0;
            for (int i = MagiciansWorkbenchBlockEntity.STORAGE_START; i < MagiciansWorkbenchBlockEntity.RUNES_START; i++) {
                ItemStack guardada = this.bloco.getItem(i);
                if (ItemStack.isSameItemSameComponents(guardada, precisa)) tem += guardada.getCount();
            }
            if (tem < precisa.getCount()) return false;
        }
        return true;
    }

    /** Se alguma das grades já mostra aquilo como resultado: o {@code isRecipeAlreadyInGrid}. */
    public boolean alreadyInGrid(int qual) {
        List<MagiciansWorkbenchBlockEntity.Memory> lista = this.memory();
        if (qual < 0 || qual >= lista.size()) return false;
        ItemStack saída = lista.get(qual).output();
        return ItemStack.isSameItemSameComponents(this.slots.get(this.resultA).getItem(), saída)
                || ItemStack.isSameItemSameComponents(this.slots.get(this.resultB).getItem(), saída);
    }

    /**
     * A grade em que aquela lembrança cabe agora, ou nenhuma: o {@code gridIsFreeFor}. Uma receita de três por
     * três só cabe na segunda grade depois da melhoria; e a segunda grade é a preferida, como no original.
     */
    public @Nullable Grid freeGridFor(int qual) {
        List<MagiciansWorkbenchBlockEntity.Memory> lista = this.memory();
        if (qual < 0 || qual >= lista.size()) return null;
        boolean pequena = lista.get(qual).small();
        if ((pequena || this.upgraded) && this.segunda.isEmpty()) return this.segunda;
        if (this.primeira.isEmpty()) return this.primeira;
        return null;
    }

    /** O {@code moveRecipeToCraftingGrid}: tira do depósito e monta na grade livre. */
    private void recall(int qual) {
        List<MagiciansWorkbenchBlockEntity.Memory> lista = this.memory();
        if (qual < 0 || qual >= lista.size() || this.alreadyInGrid(qual) || !this.hasComponents(qual)) return;
        Grid grade = this.freeGridFor(qual);
        if (grade == null) return;
        MagiciansWorkbenchBlockEntity.Memory lembrança = lista.get(qual);
        // primeiro gasta do depósito
        for (ItemStack precisa : needs(lembrança)) {
            int falta = precisa.getCount();
            for (int i = MagiciansWorkbenchBlockEntity.STORAGE_START; i < MagiciansWorkbenchBlockEntity.RUNES_START && falta > 0; i++) {
                ItemStack guardada = this.bloco.getItem(i);
                if (!ItemStack.isSameItemSameComponents(guardada, precisa)) continue;
                int tira = Math.min(falta, guardada.getCount());
                this.bloco.removeItem(i, tira);
                falta -= tira;
            }
        }
        // e monta: a receita lembrada tem a largura da grade em que foi feita
        int largura = lembrança.small() ? 2 : 3;
        List<ItemStack> peças = lembrança.components();
        for (int i = 0; i < peças.size(); i++) {
            int x = i % largura, y = i / largura;
            if (x >= grade.getWidth() || y >= grade.getHeight()) continue;
            ItemStack c = peças.get(i);
            grade.setItem(x + y * grade.getWidth(), c.isEmpty() ? ItemStack.EMPTY : c.copyWithCount(1));
        }
        this.refresh();
    }

    // ------------------------------------------------------------------ o Shift

    @Override
    public ItemStack quickMoveStack(Player gente, int qual) {
        Slot de = this.slots.get(qual);
        if (de instanceof GhostSlot || !de.hasItem()) return ItemStack.EMPTY;
        ItemStack pilha = de.getItem();
        ItemStack era = pilha.copy();
        int fim = this.runas;
        if (qual == this.resultA || qual == this.resultB) {
            if (!this.moveItemStackTo(pilha, this.depósito, fim, true)) return ItemStack.EMPTY;
            de.onQuickCraft(pilha, era);
        } else if (qual < this.depósito) {
            // da grade: para o depósito e a mochila, de trás para a frente
            if (!this.moveItemStackTo(pilha, this.depósito, fim, true)) return ItemStack.EMPTY;
        } else if (qual < this.mochila) {
            if (!this.moveItemStackTo(pilha, this.mochila, fim, false)) return ItemStack.EMPTY;
        } else if (qual < this.barra) {
            if (!this.moveItemStackTo(pilha, this.depósito, this.mochila, false)
                    && !this.moveItemStackTo(pilha, this.barra, fim, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(pilha, this.depósito, this.mochila, false)
                && !this.moveItemStackTo(pilha, this.mochila, this.barra, false)) {
            return ItemStack.EMPTY;
        }
        if (pilha.isEmpty()) de.setByPlayer(ItemStack.EMPTY);
        else de.setChanged();
        if (pilha.getCount() == era.getCount()) return ItemStack.EMPTY;
        de.onTake(gente, pilha);
        return era;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack mão, Slot casa) {
        return !(casa instanceof ResultSlot) && super.canTakeItemForPickAll(mão, casa);
    }
}
