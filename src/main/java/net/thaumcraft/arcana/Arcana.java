package net.thaumcraft.arcana;

import net.thaumcraft.Thaumcraft;

/**
 * O Ars Arcana — o Ars Magica 2 1.4.0.009, de Mithion, com o nome que a lore de quem joga lhe dá.
 *
 * <p>É a <b>gramática da magia</b>. Onde a Thaumaturgia pergunta <i>por que a magia funciona</i> e o Ars Occulta
 * pergunta <i>que vínculo faz o mundo responder</i>, o Ars Arcana pergunta outra coisa: <b>como construir
 * exatamente o efeito que se quer</b>.
 *
 * <p>E a resposta dele é que um feitiço não é uma receita: é uma <b>frase</b>, escrita com três classes de
 * palavra — a <b>Forma</b>, que diz como o efeito entra no mundo; a <b>Essência</b>, que diz o que ele faz; e os
 * <b>Modificadores</b>, que mudam os números de uma e de outra. Trocar uma palavra faz outro feitiço.
 *
 * <p>Ele traz também a <b>Mana</b>, que não é Vis e não a substitui: Vis é a energia que existe no mundo, e Mana
 * é o quanto um corpo consegue puxar dela de uma vez. É por isso que um arcanista seca no meio de uma aura
 * cheia — a energia está lá, o cano é que acabou.
 *
 * <p>Como os outros ramos, mora no mesmo jar do Thaumcraft, com figuras e textos no espaço de nome
 * {@code thaumcraft}, aba própria no criativo e chaves de pesquisa com o prefixo {@code AA_}.
 *
 * <p><b>Por onde vai:</b> está feito o núcleo — a gramática, a mana, e o bastante de cada classe de palavra para
 * um feitiço correr de ponta a ponta. As Formas que faltam, a Afinidade, a árvore de perícias e a mesa onde se
 * escrevem feitiços vêm depois, na ordem que o {@code docs/PORTE.md} marca.
 */
public final class Arcana {
    /** A aba do ramo no Thaumonomicon. */
    public static final String CATEGORY = "ARCANA";

    private Arcana() {
    }

    public static void init() {
        ArcanaComponents.init();
        ArcanaFluids.init();
        ArcanaBlocks.init();
        net.thaumcraft.arcana.tower.Towers.init();
        ArcanaEntities.init();
        ArcanaEffects.init();
        AffinityPools.init();
        Contingency.init();
        // as três coisas que um arcanista carrega: têm de se registrar aqui, e não quando alguém as usa —
        // um anexo registrado tarde não chega à máquina de quem joga
        Mana.init();
        AffinityData.init();
        MarkData.init();
        ManaLinks.init();
        SkillData.init();
        RiftStorage.init();
        SkillTree.init();
        Summons.init();
        // a ordem importa: as peças se registram ao carregar a classe, e os feitiços leem-nas pelo nome
        Shapes.init();
        Essences.init();
        Modifiers.init();
        ArcanaItems.init();
        ArcanaDrops.init();
        net.thaumcraft.arcana.machine.ObeliskFuel.init();
        net.thaumcraft.arcana.machine.EssenceRefinerRecipes.init();
        ManaClock.init();
        net.thaumcraft.arcana.flicker.MoonstoneMeteors.init();
        net.thaumcraft.arcana.armor.Imbuements.init();
        // a Visão Verdadeira mostra as runas de cada jogador, as que o Retorno pede para chamá-lo
        net.thaumcraft.arcana.keystone.RuneSight.init();
        // a Filactéria de Cristal guarda um pouco de quem morre pela mão de quem a leva
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register(
                net.thaumcraft.arcana.utility.CrystalPhylacteryItem::onDeath);
        // a Pedra Eterna: quem a quebra no modo de sobrevivência só a faz sumir por um tempo
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((nível, quem, onde, feitio, entidade) ->
                net.thaumcraft.arcana.utility.EverstoneBlock.beforeBreak(nível, quem, onde, feitio));

        // a aba do ramo no livro: sem ela o ramo existia e ninguém dava por ele
        net.thaumcraft.api.ThaumcraftApi.category(CATEGORY,
                Thaumcraft.id("textures/item/spell.png"),
                Thaumcraft.id("textures/gui/gui_researchback.png"));
        ArcanaTable.research();
        // as receitas do livro pedem itens prontos, e por isso esperam a montagem acabar
        net.thaumcraft.api.ThaumcraftApi.onSetup(ArcanaTable::recipes);
    }
}
