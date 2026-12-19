package net.thaumcraft.arcana.altar;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellPart;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A <b>Receita de Feitiço</b>: o livro que a Mesa de Inscrição escreve, o {@code writeRecipeAndDataToBook} do
 * original.
 *
 * <p>É um livro escrito comum, que se lê como qualquer outro, com as três partes do original: a frase, peça por
 * peça; a lista de materiais, que começa com a Runa em Branco e acaba com o Pergaminho de Feitiço; e as
 * afinidades das Essências, em porcentagem. Por dentro ele leva a frase inteira, e é dela que o Altar de Criação
 * tira o que pedir.
 */
public final class SpellRecipeBook {
    /** O título fixo do original. */
    public static final String TITLE = "Spell Recipe";
    /** Quantas linhas cabem numa página sem a quebrar. */
    private static final int LINHAS = 11;

    private SpellRecipeBook() {
    }

    /** O feitiço que o livro guarda, se ele for uma Receita. */
    public static @Nullable Spell read(ItemStack livro) {
        return livro.get(ArcanaComponents.SPELL_RECIPE);
    }

    public static boolean isRecipe(ItemStack livro) {
        return livro.is(Items.WRITTEN_BOOK) && read(livro) != null;
    }

    /**
     * Escreve a Receita daquele feitiço.
     *
     * @param autor quem a escreveu, que vai na capa como no original
     */
    public static ItemStack write(Spell feitiço, String autor) {
        ItemStack livro = new ItemStack(Items.WRITTEN_BOOK);
        List<SpellRecipes.Step> guia = SpellRecipes.guide(feitiço);
        List<Filterable<Component>> páginas = new ArrayList<>();
        for (Component página : pages(feitiço, guia == null ? List.of() : guia)) {
            páginas.add(Filterable.passThrough(página));
        }
        livro.set(DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(Filterable.passThrough(TITLE), autor, 0, páginas, true));
        livro.set(DataComponents.CUSTOM_NAME, Component.translatable("item.thaumcraft.spell_recipe"));
        livro.set(ArcanaComponents.SPELL_RECIPE, feitiço);
        return livro;
    }

    /** As páginas: a frase, os materiais e as afinidades, cada parte começando numa página nova. */
    static List<Component> pages(Spell feitiço, List<SpellRecipes.Step> guia) {
        List<Component> linhas = new ArrayList<>();
        List<Component> páginas = new ArrayList<>();

        linhas.add(Component.translatable("tc.altar.book.combination").withStyle(net.minecraft.ChatFormatting.BOLD));
        for (Spell.Stage etapa : feitiço.stages()) {
            linhas.add(nome(etapa.shape()));
            for (SpellPart peça : etapa.essences()) linhas.add(Component.literal("-").append(nome(peça)));
            for (SpellPart peça : etapa.modifiers()) linhas.add(Component.literal("-").append(nome(peça)));
        }
        fecha(linhas, páginas);

        linhas.add(Component.translatable("tc.altar.book.materials").withStyle(net.minecraft.ChatFormatting.BOLD));
        for (Map.Entry<String, Integer> coisa : SpellRecipes.materials(guia).entrySet()) {
            linhas.add(Component.literal(coisa.getValue() + " x " + coisa.getKey()));
        }
        fecha(linhas, páginas);

        // as afinidades das Essências, das menos às mais presentes, como o original as conta
        Map<Affinity, Integer> conta = new EnumMap<>(Affinity.class);
        int essências = 0;
        for (Spell.Stage etapa : feitiço.stages()) {
            for (SpellPart.Essence peça : etapa.essences()) {
                essências++;
                for (Affinity qual : peça.affinities()) conta.merge(qual, 1, Integer::sum);
            }
        }
        linhas.add(Component.translatable("tc.altar.book.affinities").withStyle(net.minecraft.ChatFormatting.BOLD));
        int total = essências;
        conta.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(par -> linhas.add(Component.translatable(par.getKey().key())
                        .append(String.format(java.util.Locale.ROOT, ": %.2f%%", par.getValue() * 100.0f / total))));
        fecha(linhas, páginas);
        return páginas;
    }

    private static Component nome(SpellPart peça) {
        return Component.translatable(ArcanaItems.itemOf(peça).getDescriptionId());
    }

    /** Fecha uma parte: as linhas viram páginas de {@value #LINHAS}, e a parte seguinte começa noutra. */
    private static void fecha(List<Component> linhas, List<Component> páginas) {
        MutableComponent página = Component.empty();
        int nela = 0;
        for (Component linha : linhas) {
            if (nela == LINHAS) {
                páginas.add(página);
                página = Component.empty();
                nela = 0;
            }
            if (nela > 0) página.append("\n");
            página.append(linha);
            nela++;
        }
        if (nela > 0) páginas.add(página);
        linhas.clear();
    }
}
