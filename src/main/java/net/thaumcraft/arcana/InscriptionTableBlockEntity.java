package net.thaumcraft.arcana;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A <b>Mesa de Inscrição</b>: a {@code TileEntityInscriptionTable} do Ars Magica 2.
 *
 * <p>É onde um feitiço deixa de ser ideia e vira <b>receita</b>. Põem-se as peças em fila — a Forma primeiro,
 * depois as Essências e os Modificadores dela —, e a mesa lê a frase e diz se ela faz sentido. Com um <b>Livro e
 * Pena</b> na casa do livro, ela escreve a <b>Receita de Feitiço</b>: o livro que vai no púlpito do Altar de
 * Criação, onde o feitiço é feito de fato. É o caminho do original, onde a mesa só escreve e quem faz é o altar.
 *
 * <p><b>Ela não gasta as peças.</b> No original elas nem sequer são coisas: são <i>perícias</i>, aprendidas
 * numa árvore, e quem as sabe escreve com elas quantos feitiços quiser. Aqui viraram itens, mas o espírito
 * fica: a mesa lê e devolve. O que ela gasta é o livro.
 */
public class InscriptionTableBlockEntity extends BlockEntity implements Container, MenuProvider {
    /** Quantas peças cabem numa frase: as nove casas da mesa. */
    public static final int RECIPE_SIZE = 9;

    /** E a casa de onde sai a receita escrita. */
    public static final int RESULT = RECIPE_SIZE;

    /** E a do Livro e Pena em que ela se escreve. */
    public static final int BOOK = RECIPE_SIZE + 1;

    public static final int SIZE = RECIPE_SIZE + 2;

    private final NonNullList<ItemStack> itens = NonNullList.withSize(SIZE, ItemStack.EMPTY);

    /** O que a última leitura disse da frase, para a tela mostrar. */
    private SpellValidator.Result leitura = SpellValidator.Result.EMPTY;

    public InscriptionTableBlockEntity(BlockPos onde, BlockState state) {
        super(ArcanaBlocks.INSCRIPTION_TABLE_ENTITY, onde, state);
    }

    /** As peças que estão na mesa, em fila, sem os buracos. */
    public List<SpellPart> recipe() {
        return SpellValidator.onlyParts(this.postas());
    }

    /**
     * As casas da mesa já lidas: cada peça com o que se pôs <b>ao lado dela</b>.
     *
     * <p>Uma casa com <b>tinta</b> não é uma peça: é a escolha da peça que vier antes. Lê-se da esquerda para
     * a direita, como a frase.
     */
    public List<SpellValidator.Posta> postas() {
        return ler(this.itens, RECIPE_SIZE);
    }

    /** A mesma leitura, para quem tiver as casas noutro lugar — a tela do lado de quem joga, por exemplo. */
    public static List<SpellValidator.Posta> ler(List<ItemStack> casas, int quantas) {
        var postas = new ArrayList<SpellValidator.Posta>();
        for (int i = 0; i < quantas; i++) {
            ItemStack coisa = casas.get(i);
            SpellPart qual = SpellPartItem.of(coisa);
            if (qual != null) {
                postas.add(new SpellValidator.Posta(qual));
                continue;
            }
            Integer tinta = Modifiers.dye(coisa);
            if (tinta != null && !postas.isEmpty()) {
                var antes = postas.removeLast();
                postas.add(new SpellValidator.Posta(antes.peça(), tinta));
                continue;
            }
            // a Filactéria cheia, logo depois da Invocação, escolhe o bicho: é o reagente da receita do original
            if (net.thaumcraft.arcana.utility.CrystalPhylacteryItem.isFull(coisa) && !postas.isEmpty()
                    && postas.getLast().peça() == Essences.SUMMON) {
                var bicho = net.thaumcraft.arcana.utility.CrystalPhylacteryItem.typeOf(coisa);
                if (bicho != null) {
                    postas.removeLast();
                    postas.add(new SpellValidator.Posta(Essences.SUMMON, net.thaumcraft.arcana.utility.CrystalPhylacteryItem.signal(bicho)));
                }
            }
        }
        return List.copyOf(postas);
    }

    /** O que a mesa acha da frase que está nela. */
    public SpellValidator.Result reading() {
        return this.leitura;
    }

    /**
     * Relê a frase e escreve — ou apaga — a receita da casa de saída.
     *
     * <p>Corre a cada mexida numa casa, que é o que faz a mesa responder enquanto se escreve em vez de só no
     * fim. Só escreve com a frase boa, com um Livro e Pena na casa do livro, e se toda peça da frase se fizer
     * no altar.
     */
    public void reread() {
        List<SpellValidator.Posta> postas = this.postas();
        this.leitura = SpellValidator.validateWithData(postas);

        if (!this.leitura.ok() || !this.itens.get(BOOK).is(net.minecraft.world.item.Items.WRITABLE_BOOK)) {
            this.itens.set(RESULT, ItemStack.EMPTY);
        } else {
            Spell feitiço = SpellValidator.buildWithData(postas);
            this.itens.set(RESULT, net.thaumcraft.arcana.altar.SpellRecipes.guide(feitiço) == null
                    ? ItemStack.EMPTY : net.thaumcraft.arcana.altar.SpellRecipeBook.write(feitiço, ""));
        }
        this.setChanged();
    }

    /**
     * A receita foi tirada: ela leva o nome de quem a tirou, como o livro do original, e gasta um Livro e Pena.
     * A frase fica, pronta para outra receita.
     */
    public void taken(Player quem, ItemStack receita) {
        sign(quem, receita);
        this.itens.get(BOOK).shrink(1);
        this.reread();
    }

    /** Põe o nome de quem a tirou na capa da receita. */
    public static void sign(Player quem, ItemStack receita) {
        var dentro = receita.get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);
        if (dentro != null && dentro.author().isEmpty()) {
            receita.set(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT,
                    new net.minecraft.world.item.component.WrittenBookContent(dentro.title(),
                            quem.getName().getString(), dentro.generation(), dentro.pages(), dentro.resolved()));
        }
    }

    // ------------------------------------------------------------------ o baú

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.itens.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int qual) {
        return this.itens.get(qual);
    }

    @Override
    public ItemStack removeItem(int qual, int quantos) {
        ItemStack saiu = ContainerHelper.removeItem(this.itens, qual, quantos);
        if (qual != RESULT) this.reread();
        return saiu;
    }

    @Override
    public ItemStack removeItemNoUpdate(int qual) {
        return ContainerHelper.takeItem(this.itens, qual);
    }

    @Override
    public void setItem(int qual, ItemStack isso) {
        this.itens.set(qual, isso);
        if (qual != RESULT) this.reread();
    }

    @Override
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public void clearContent() {
        this.itens.clear();
        this.leitura = SpellValidator.Result.EMPTY;
    }

    /** Só peças de feitiço entram nas casas da frase, e só Livro e Pena na do livro. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack isso) {
        if (qual == BOOK) return isso.is(net.minecraft.world.item.Items.WRITABLE_BOOK);
        return qual != RESULT && isso.getItem() instanceof SpellPartItem;
    }

    /** A receita só sai pela mão: um funil que a puxasse não gastaria o livro. */
    @Override
    public boolean canTakeItem(Container destino, int qual, ItemStack isso) {
        return qual != RESULT;
    }

    // ------------------------------------------------------------------ a tela

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumcraft.inscription_table");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new InscriptionMenu(id, mochila, this);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.itens);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.itens.clear();
        ContainerHelper.loadAllItems(input, this.itens);
        this.leitura = SpellValidator.validate(this.recipe());
    }
}
