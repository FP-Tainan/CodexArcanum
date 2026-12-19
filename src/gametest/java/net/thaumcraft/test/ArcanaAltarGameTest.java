package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.SpellPart;
import net.thaumcraft.arcana.SpellParts;
import net.thaumcraft.arcana.altar.CraftingAltarBlockEntity;
import net.thaumcraft.arcana.altar.CraftingAltarStructure;
import net.thaumcraft.arcana.altar.SpellRecipeBook;
import net.thaumcraft.arcana.altar.SpellRecipes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * O <b>Altar de Criação</b>: a tabela dos reagentes, a figura e o caminho inteiro da Runa em Branco ao feitiço.
 */
public class ArcanaAltarGameTest {
    /** O altar fica no alto da arena, com o piso da figura quatro blocos abaixo. */
    private static final BlockPos ALTAR = new BlockPos(3, 5, 3);

    // ------------------------------------------------------------------ a tabela

    /** Toda peça tem receita no altar, menos as duas que o original deixou sem: Náusea e Embaralhar. */
    @GameTest
    public void everyPartHasARecipe(GameTestHelper helper) {
        List<String> semReceita = new ArrayList<>();
        List<SpellPart> todas = new ArrayList<>();
        todas.addAll(SpellParts.shapes());
        todas.addAll(SpellParts.essences());
        todas.addAll(SpellParts.modifiers());
        for (SpellPart peça : todas) {
            if (!SpellRecipes.craftable(peça)) semReceita.add(peça.name());
        }
        semReceita.sort(String::compareTo);
        helper.assertTrue(semReceita.equals(List.of("nauseate", "scramble_synapses")),
                "só Náusea e Embaralhar ficam sem receita, e ficaram: " + semReceita);
        helper.succeed();
    }

    /** Cada Vínculo pede o Catalisador da sua ferramenta. */
    @GameTest
    public void eachBindingAsksForItsCatalyst(GameTestHelper helper) {
        for (var tipo : net.thaumcraft.arcana.BoundToolItem.Kind.values()) {
            SpellPart vínculo = SpellParts.byName("binding_" + tipo.name().toLowerCase(java.util.Locale.ROOT));
            var pede = SpellRecipes.of(vínculo, null);
            helper.assertTrue(pede != null, "o Vínculo " + tipo + " tem receita");
            boolean temCatalisador = pede.stream().anyMatch(r -> r instanceof SpellRecipes.Thing coisa
                    && coisa.accepts().test(new ItemStack(ArcanaItems.BINDING_CATALYSTS.get(tipo))));
            helper.assertTrue(temCatalisador, "e pede o Catalisador " + tipo);
        }
        helper.succeed();
    }

    /** A Cor pede o corante da cor escolhida na Mesa. */
    @GameTest
    public void theColourAsksForItsDye(GameTestHelper helper) {
        int verde = net.thaumcraft.arcana.Modifiers.tint(net.minecraft.world.item.DyeColor.LIME);
        var pede = SpellRecipes.of(net.thaumcraft.arcana.Modifiers.COLOUR, verde);
        helper.assertTrue(pede != null, "a Cor tem receita");
        ItemStack limão = new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.LIME));
        ItemStack azul = new ItemStack(Items.DYE.pick(net.minecraft.world.item.DyeColor.BLUE));
        boolean aceitaLimão = pede.stream().anyMatch(r -> r instanceof SpellRecipes.Thing c && c.accepts().test(limão));
        boolean aceitaAzul = pede.stream().anyMatch(r -> r instanceof SpellRecipes.Thing c && c.accepts().test(azul));
        helper.assertTrue(aceitaLimão && !aceitaAzul, "o corante verde-limão, e não outro");
        helper.succeed();
    }

    /** O livro da receita: três partes, a lista começa na Runa em Branco e acaba no Pergaminho. */
    @GameTest
    public void theRecipeBookHasItsPages(GameTestHelper helper) {
        Spell feitiço = Spell.of(Shapes.SELF, Essences.HEAL);
        ItemStack livro = SpellRecipeBook.write(feitiço, "Teste");
        helper.assertTrue(livro.is(Items.WRITTEN_BOOK), "é um livro escrito");
        helper.assertTrue(feitiço.equals(SpellRecipeBook.read(livro)), "que guarda o feitiço");
        var guia = SpellRecipes.guide(feitiço);
        helper.assertTrue(guia != null && guia.size() == 6, "Si Mesmo tem quatro passos e Cura dois: " + guia);
        Map<String, Integer> lista = SpellRecipes.materials(guia);
        List<String> nomes = new ArrayList<>(lista.keySet());
        helper.assertTrue(nomes.getFirst().equals(new ItemStack(ArcanaItems.RUNE_BLANK).getHoverName().getString()),
                "a lista começa na Runa em Branco");
        helper.assertTrue(nomes.getLast().equals(new ItemStack(ArcanaItems.SPELL_PARCHMENT).getHoverName().getString()),
                "e acaba no Pergaminho");
        var dentro = livro.get(DataComponents.WRITTEN_BOOK_CONTENT);
        helper.assertTrue(dentro != null && dentro.pages().size() >= 3, "e tem pelo menos três páginas");
        helper.succeed();
    }

    // ------------------------------------------------------------------ a figura

    /** A figura de pilares norte-sul, de tijolo de pedra com vidro: um teto de três peças. */
    @GameTest
    public void thePrimaryStructureIsFound(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos altar = helper.absolutePos(ALTAR);
        CraftingAltarStructure.build(level, altar, false, CraftingAltarStructure.MATERIALS.getFirst(), Blocks.GLASS, 0);
        var achou = CraftingAltarStructure.check(level, altar);
        helper.assertTrue(achou.valid(), "a figura está montada");
        helper.assertTrue(achou.maxParts() == 3, "vidro dá uma, tijolo de pedra duas: " + achou.maxParts());
        helper.assertTrue(achou.lectern() != null && level.getBlockState(achou.lectern()).is(ArcanaBlocks.ARCANE_LECTERN),
                "e acha o púlpito");

        // uma escada virada para o lado errado desfaz a figura
        BlockPos escada = altar.offset(-1, 0, 0);
        BlockState dela = level.getBlockState(escada);
        level.setBlock(escada, dela.setValue(StairBlock.FACING, dela.getValue(StairBlock.FACING).getOpposite()), 2);
        helper.assertFalse(CraftingAltarStructure.check(level, altar).valid(), "escada virada não vale");
        level.setBlock(escada, dela, 2);
        helper.assertTrue(CraftingAltarStructure.check(level, altar).valid(), "e desvirada volta a valer");

        // a alavanca no chão não serve
        BlockPos alavanca = achou.lever();
        level.setBlock(alavanca, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR), 2);
        helper.assertFalse(CraftingAltarStructure.check(level, altar).valid(), "a alavanca tem de estar na parede");
        helper.succeed();
    }

    /** A de pilares leste-oeste, de quartzo com pedra-do-sol: o maior teto, treze peças. */
    @GameTest
    public void theSecondaryStructureIsFound(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos altar = helper.absolutePos(ALTAR);
        CraftingAltarStructure.build(level, altar, true, CraftingAltarStructure.MATERIALS.get(2),
                ArcanaBlocks.MATERIAL_BLOCKS.get("sunstone"), 2);
        var achou = CraftingAltarStructure.check(level, altar);
        helper.assertTrue(achou.valid(), "a figura virada também vale");
        helper.assertTrue(achou.maxParts() == 13, "pedra-do-sol dá dez, quartzo três: " + achou.maxParts());

        // um aumento diferente dos outros desfaz a figura
        level.setBlock(altar.offset(0, -4, 0), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        helper.assertFalse(CraftingAltarStructure.check(level, altar).valid(), "os cinco aumentos têm de ser iguais");
        helper.succeed();
    }

    // ------------------------------------------------------------------ o caminho inteiro

    /**
     * Da Runa em Branco ao feitiço: Si Mesmo com Cura, que passa por um passo de Etherium. A prova joga no poço,
     * uma coisa de cada vez, o que o púlpito mostra; liga a alavanca quando a vez é do Etherium; e joga o
     * Pergaminho no fim.
     */
    @GameTest(maxTicks = 600)
    public void theAltarMakesTheSpell(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos altar = montar(helper, Spell.of(Shapes.SELF, Essences.HEAL), "Cura de Bolso");
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        Vec poço = new Vec(altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5);

        // um punhado de terra sozinho no poço não acorda o altar
        ItemEntity terra = jogar(level, poço, new ItemStack(Items.DIRT));
        boolean[] começou = {false};
        boolean[] sobrou = {false};
        helper.onEachTick(() -> {
            if (!começou[0]) {
                if (helper.getTick() < 5) return;
                helper.assertFalse(dele.crafting(), "a terra não acorda o altar");
                terra.discard();
                jogar(level, poço, new ItemStack(ArcanaItems.RUNE_BLANK, 3));
                começou[0] = true;
                return;
            }
            if (!dele.crafting()) return;
            if (!level.getEntitiesOfClass(ItemEntity.class, dele.pit(), e -> !e.getItem().is(ArcanaItems.RUNE_BLANK)).isEmpty()) return;
            var guia = dele.guide(level);
            if (guia == null) return;
            if (dele.progress() < guia.size()) {
                var passo = guia.get(dele.progress());
                if (passo.reagent() instanceof SpellRecipes.Thing coisa) {
                    jogar(level, poço, coisa.icon().get());
                } else {
                    dele.setPower(PowerType.NEUTRAL, CraftingAltarBlockEntity.CAPACITY);
                    BlockState alavanca = level.getBlockState(dele.structure().lever());
                    if (!alavanca.getValue(LeverBlock.POWERED)) {
                        level.setBlock(dele.structure().lever(), alavanca.setValue(LeverBlock.POWERED, true), 3);
                    }
                }
            } else if (!sobrou[0]) {
                jogar(level, poço, new ItemStack(ArcanaItems.SPELL_PARCHMENT));
                sobrou[0] = true;
            }
        });
        helper.succeedWhen(() -> {
            AABB embaixo = new AABB(altar).move(0, -3, 0).inflate(2, 2, 2);
            var feitiços = level.getEntitiesOfClass(ItemEntity.class, embaixo, e -> e.getItem().is(ArcanaItems.SPELL));
            helper.assertTrue(feitiços.size() == 1, "sai um feitiço embaixo do altar");
            ItemStack feitiço = feitiços.getFirst().getItem();
            helper.assertTrue(Spell.of(Shapes.SELF, Essences.HEAL).equals(SpellItem.spellOf(feitiço)), "e é o do livro");
            helper.assertTrue("Cura de Bolso".equals(feitiço.getHoverName().getString()),
                    "com o nome dado ao livro na bigorna: " + feitiço.getHoverName().getString());
            helper.assertFalse(dele.crafting(), "e o altar dorme");
            helper.assertFalse(level.getBlockState(dele.structure().lever()).getValue(LeverBlock.POWERED),
                    "a alavanca foi desligada pelo altar");
            var runas = level.getEntitiesOfClass(ItemEntity.class, dele.pit(), e -> e.getItem().is(ArcanaItems.RUNE_BLANK));
            helper.assertTrue(runas.size() == 1 && runas.getFirst().getItem().getCount() == 2,
                    "das três runas jogadas, só uma foi gasta");
        });
    }

    /** O que não é o próximo fica no chão; e clicar no altar devolve o que já foi jogado. */
    @GameTest(maxTicks = 200)
    public void theWrongThingStaysAndDeactivateGivesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos altar = montar(helper, Spell.of(Shapes.SELF, Essences.HEAL), "Teste");
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        Vec poço = new Vec(altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5);
        jogar(level, poço, new ItemStack(ArcanaItems.RUNE_BLANK));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(dele.crafting(), "a runa acorda o altar");
            // Si Mesmo começa pelo Aum; a pena não é ele
            jogar(level, poço, new ItemStack(Items.FEATHER));
            jogar(level, poço, new ItemStack(ArcanaBlocks.AUM));
        });
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(dele.progress() == 1, "o Aum foi aceito: " + dele.progress());
            var penas = level.getEntitiesOfClass(ItemEntity.class, dele.pit(), e -> e.getItem().is(Items.FEATHER));
            helper.assertTrue(penas.size() == 1, "e a pena ficou no chão");
            penas.getFirst().discard();
            dele.deactivate(level);
            helper.assertFalse(dele.crafting(), "clicar no altar desfaz o feitiço");
        });
        helper.succeedWhen(() -> {
            var aum = level.getEntitiesOfClass(ItemEntity.class, new AABB(altar).inflate(3, 4, 3),
                    e -> e.getItem().is(ArcanaBlocks.AUM.asItem()));
            helper.assertTrue(aum.size() == 1, "e devolve o Aum");
            helper.assertTrue(dele.progress() == 0 && dele.added().isEmpty(), "e começa do zero");
        });
    }

    /** O púlpito avisa: o próximo reagente flutua, e o feitiço grande demais tinge o livro. */
    @GameTest(maxTicks = 100)
    public void theLecternShowsWhatComesNext(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Projétil com Dano de Fogo, Cura e Dano de Gelo: quatro peças, num teto de três
        Spell grande = new Spell(List.of(new Spell.Stage(Shapes.PROJECTILE,
                List.of(Essences.FIRE_DAMAGE, Essences.HEAL, Essences.FROST_DAMAGE), List.of(), Map.of())));
        BlockPos altar = montar(helper, grande, "Teste");
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        ArcaneLecternBlockEntity púlpito = (ArcaneLecternBlockEntity) level.getBlockEntity(dele.structure().lectern());
        Vec poço = new Vec(altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5);
        jogar(level, poço, new ItemStack(ArcanaItems.RUNE_BLANK));
        helper.succeedWhen(() -> {
            helper.assertTrue(dele.crafting(), "o altar acordou");
            helper.assertTrue(púlpito.overpowered(), "o livro avisa que o feitiço passa do teto");
            helper.assertTrue(púlpito.next().is(ArcanaItems.MATERIALS.get("vinteum_dust")),
                    "e o próximo é o pó de vinteum do Projétil: " + púlpito.next());
        });
    }

    /** A Invocação aceita a Filactéria cheia, e não a vazia: é ela que escolhe o bicho do feitiço. */
    @GameTest(maxTicks = 40)
    public void theSummonTakesAFullPhylactery(GameTestHelper helper) {
        var pede = SpellRecipes.of(Essences.SUMMON, null);
        ItemStack vaca = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
        net.thaumcraft.arcana.utility.CrystalPhylacteryItem.addFill(vaca, EntityTypes.COW, 100);
        boolean aceita = pede.stream().anyMatch(r -> r instanceof SpellRecipes.Thing c && c.accepts().test(vaca));
        helper.assertTrue(aceita, "a Invocação aceita a filactéria cheia");
        boolean vazia = pede.stream().anyMatch(r -> r instanceof SpellRecipes.Thing c
                && c.accepts().test(new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY)));
        helper.assertFalse(vazia, "e não a vazia");
        helper.succeed();
    }

    // ------------------------------------------------------------------ o Cristal de Exportação de Feitiço

    /**
     * O Cristal de Exportação de Feitiço, preso num baú perto do altar: como saída, aceita só o que o altar quer
     * agora, um só; como entrada, deixa sair o resto e segura o que o altar quer.
     */
    @GameTest(maxTicks = 100)
    public void theSpellExportCrystalStocksTheNextReagent(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos altar = montar(helper, Spell.of(Shapes.SELF, Essences.HEAL), "Teste");
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        helper.setBlock(new BlockPos(6, 2, 6), Blocks.CHEST);
        helper.setBlock(new BlockPos(6, 3, 6), ArcanaBlocks.CRYSTAL_MARKERS.get(net.thaumcraft.arcana.flicker.CrystalMarkerType.SPELL_EXPORT)
                .defaultBlockState().setValue(net.thaumcraft.arcana.flicker.CrystalMarkerBlock.ATTACHED, net.minecraft.core.Direction.DOWN));
        var marca = helper.getBlockEntity(new BlockPos(6, 3, 6), net.thaumcraft.arcana.flicker.CrystalMarkerBlockEntity.class);
        var baú = helper.getBlockEntity(new BlockPos(6, 2, 6), net.minecraft.world.level.block.entity.ChestBlockEntity.class);
        var tipo = net.thaumcraft.arcana.flicker.CrystalMarkerType.SPELL_EXPORT;
        ItemStack aum = new ItemStack(ArcanaBlocks.AUM);
        ItemStack terra = new ItemStack(Items.DIRT);
        helper.assertTrue(marca.altarWantCount(aum) == 0, "com o altar dormindo, ele não quer nada");
        jogar(level, new Vec(altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5), new ItemStack(ArcanaItems.RUNE_BLANK));
        helper.succeedWhen(() -> {
            helper.assertTrue(dele.crafting(), "o altar acordou");
            marca.refreshAltars();
            // Si Mesmo começa pelo Aum
            helper.assertTrue(marca.altarWantCount(aum) == 1, "o altar quer o Aum agora");
            helper.assertTrue(tipo.input && tipo.output, "ele é de entrada e de saída");
            helper.assertFalse(tipo.canExport(marca, aum, baú), "como entrada, segura o Aum");
            helper.assertTrue(tipo.canExport(marca, terra, baú), "e deixa sair a terra");
            helper.assertTrue(tipo.accept(marca, baú, terra.copy()) == 0, "como saída, não aceita terra");
            helper.assertTrue(tipo.accept(marca, baú, aum.copyWithCount(5)) == 1, "e aceita um Aum só");
            helper.assertTrue(tipo.accept(marca, baú, aum.copyWithCount(5)) == 0, "e não mais, com um já no baú");
        });
    }

    // ------------------------------------------------------------------ ajuda

    private record Vec(double x, double y, double z) {
    }

    /** Monta a figura de tijolo de pedra com vidro, o altar no meio e a receita no púlpito. */
    static BlockPos montar(GameTestHelper helper, Spell feitiço, String nome) {
        ServerLevel level = helper.getLevel();
        BlockPos altar = helper.absolutePos(ALTAR);
        CraftingAltarStructure.build(level, altar, false, CraftingAltarStructure.MATERIALS.getFirst(), Blocks.GLASS, 0);
        level.setBlock(altar, ArcanaBlocks.CRAFTING_ALTAR.defaultBlockState(), 3);
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        dele.recheck(level);
        if (!dele.structure().valid()) throw helper.assertionException(Component.literal("a figura devia estar montada"));
        ItemStack livro = SpellRecipeBook.write(feitiço, "Teste");
        livro.set(DataComponents.CUSTOM_NAME, Component.literal(nome));
        ((ArcaneLecternBlockEntity) level.getBlockEntity(dele.structure().lectern())).setBook(livro);
        return altar;
    }

    private static ItemEntity jogar(ServerLevel level, Vec onde, ItemStack coisa) {
        ItemEntity monte = new ItemEntity(level, onde.x(), onde.y(), onde.z(), coisa, 0.0, 0.0, 0.0);
        monte.setPickUpDelay(40);
        level.addFreshEntity(monte);
        return monte;
    }
}
