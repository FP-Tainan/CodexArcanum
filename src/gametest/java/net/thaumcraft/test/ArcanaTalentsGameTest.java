package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.thaumcraft.arcana.AffinityData;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.ManaClock;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.OcculusMenu;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.SkillData;
import net.thaumcraft.arcana.SkillTree;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.SpellModifierKind;
import net.thaumcraft.arcana.Summons;
import net.thaumcraft.arcana.Talents;

import java.util.Map;
import java.util.Set;

/** Os Talentos do Ars Magica 2: o quarto ramo da árvore, e o que cada um muda. */
public class ArcanaTalentsGameTest {
    private static void sabe(ServerPlayer quem, Talents.Talent... quais) {
        var nomes = new java.util.HashSet<String>();
        for (var qual : quais) nomes.add(qual.name());
        SkillData.set(quem, new SkillData(Set.copyOf(nomes), Map.of()));
    }

    // ------------------------------------------------------------------ a árvore

    /** Os nove estão no ramo deles, no lugar e na cor do original. */
    @GameTest
    public void theNineAreInTheirBranch(GameTestHelper helper) {
        if (Talents.all().size() != 9) helper.fail("são nove Talentos, e há " + Talents.all().size());
        for (var qual : Talents.all()) {
            var perícia = SkillTree.of(qual);
            if (perícia == null) {
                helper.fail(qual.name() + " devia estar na árvore");
                return;
            }
            if (perícia.branch() != SkillTree.Branch.TALENTS) helper.fail(qual.name() + " é dos Talentos");
        }
        var três = SkillTree.of(Talents.MANA_REGEN_3);
        if (três.point() != SkillTree.Point.RED || três.x() != 275 || três.y() != 165
                || !três.needs().equals(java.util.List.of(Talents.MANA_REGEN_2))) {
            helper.fail("a Regeneração III é vermelha, em 275,165, e pede a II");
        }
        var bando = SkillTree.of(Talents.MAGE_BAND_2);
        if (!bando.needs().equals(java.util.List.of(Talents.MAGE_BAND_1))) helper.fail("o Bando II pede o I");
        helper.succeed();
    }

    /** A Cor voltou para o lugar dela: ao lado da Regeneração de Mana I, raiz dos Talentos. */
    @GameTest
    public void colourLivesWithTheTalents(GameTestHelper helper) {
        var cor = SkillTree.of(Modifiers.COLOUR);
        if (cor.branch() != SkillTree.Branch.TALENTS) helper.fail("a Cor é dos Talentos no original");
        if (!cor.needs().isEmpty()) helper.fail("e não pede nada");
        if (cor.x() != 230 || cor.y() != 75) helper.fail("e fica em 230,75");
        helper.succeed();
    }

    /** Aprender um Talento não entrega item: ele muda quem aprendeu. */
    @GameTest
    public void learningATalentGivesNoItem(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        SkillData.set(quem, SkillData.NONE);
        Mana.set(quem, new Mana(10, 0.0f, 0.0f, 0.0f));
        quem.getInventory().clearContent();

        var menu = new OcculusMenu(0, quem.getInventory());
        int qual = SkillTree.entries().indexOf(SkillTree.of(Talents.MANA_REGEN_1));
        if (!menu.clickMenuButton(quem, qual)) helper.fail("devia dar para comprar a Regeneração I");
        if (!SkillData.of(quem).knows(Talents.MANA_REGEN_1)) helper.fail("e ela devia ficar sabida");
        if (!quem.getInventory().isEmpty()) helper.fail("e nada vai para a mochila");
        helper.succeed();
    }

    /** Cada Talento tem o seu ícone, que fica fora da aba do criativo. */
    @GameTest
    public void talentIconsStayOutOfTheTab(GameTestHelper helper) {
        for (var qual : Talents.all()) {
            var ícone = ArcanaItems.itemOf(qual);
            if (ícone == null) helper.fail(qual.name() + " devia ter ícone");
            else if (ArcanaItems.shown().contains(ícone)) helper.fail(qual.name() + " não é da aba");
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ a mana

    /** A Regeneração encolhe o tempo de encher a mana, e só vale a mais alta. */
    @GameTest
    public void manaRegenShortensTheClock(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        sabe(quem);
        int base = ManaClock.regenTicks(quem, 10);

        sabe(quem, Talents.MANA_REGEN_1);
        if (ManaClock.regenTicks(quem, 10) != (int) (base * 0.95f)) helper.fail("a I corta para 95%");
        sabe(quem, Talents.MANA_REGEN_1, Talents.MANA_REGEN_2);
        if (ManaClock.regenTicks(quem, 10) != (int) (base * 0.85f)) helper.fail("a II corta para 85%");
        sabe(quem, Talents.MANA_REGEN_1, Talents.MANA_REGEN_2, Talents.MANA_REGEN_3);
        if (ManaClock.regenTicks(quem, 10) != (int) (base * 0.7f)) {
            helper.fail("a III corta para 70%, e não se soma às outras");
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ a Afinidade

    /** O Ganho de Afinidade puxa 10% mais Afinidade e ensina 10% menos. */
    @GameTest
    public void affinityGainsTradesXpForAffinity(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        var etapa = Spell.of(Shapes.TOUCH, Essences.FIRE_DAMAGE).first();
        var qual = Essences.FIRE_DAMAGE.affinities().iterator().next();

        sabe(quem);
        AffinityData.set(quem, AffinityData.NONE);
        Mana.set(quem, new Mana(1, 0.0f, 0.0f, 0.0f));
        SpellCast.shiftAffinity(quem, etapa);
        float semAfinidade = AffinityData.of(quem).raw(qual);
        float semXp = Mana.of(quem).xp();

        sabe(quem, Talents.AFFINITY_GAINS);
        AffinityData.set(quem, AffinityData.NONE);
        Mana.set(quem, new Mana(1, 0.0f, 0.0f, 0.0f));
        SpellCast.shiftAffinity(quem, etapa);
        float comAfinidade = AffinityData.of(quem).raw(qual);
        float comXp = Mana.of(quem).xp();

        if (semAfinidade <= 0.0f) helper.fail("o Fogo devia puxar a Afinidade dele");
        if (Math.abs(comAfinidade - semAfinidade * 1.1f) > 1.0e-4f) {
            helper.fail("devia puxar 10% mais: " + semAfinidade + " → " + comAfinidade);
        }
        if (Math.abs(comXp - semXp * 0.9f) > 1.0e-4f) {
            helper.fail("e ensinar 10% menos: " + semXp + " → " + comXp);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ a Conjuração Aumentada

    /** A Conjuração Aumentada escreve a marca no feitiço, e as contas sobem 10%. */
    @GameTest
    public void augmentedCastingRaisesTheNumbers(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        Spell feitiço = new Spell(java.util.List.of(
                new Spell.Stage(Shapes.PROJECTILE, java.util.List.of(Essences.PHYSICAL_DAMAGE),
                        java.util.List.of()),
                new Spell.Stage(Shapes.TOUCH, java.util.List.of(Essences.HEAL), java.util.List.of())));

        sabe(quem);
        if (Talents.augment(quem, feitiço) != feitiço) helper.fail("sem o Talento, nada muda");

        sabe(quem, Talents.AUGMENTED_CASTING);
        Spell forte = Talents.augment(quem, feitiço);
        if (!Talents.augmented(forte)) helper.fail("a marca devia estar escrita");
        if (!Talents.augmented(forte.pop())) helper.fail("e em todas as etapas, não só na primeira");
        if (Talents.augment(quem, forte) != forte) helper.fail("e não se escreve duas vezes");

        if (Math.abs(feitiço.mul(SpellModifierKind.DAMAGE, 10.0) - 10.0) > 1.0e-6) helper.fail("o fraco é 10");
        if (Math.abs(forte.mul(SpellModifierKind.DAMAGE, 10.0) - 11.0) > 1.0e-4) helper.fail("o forte é 11");
        if (Math.abs(forte.add(SpellModifierKind.DAMAGE, 10.0) - 11.0) > 1.0e-4) helper.fail("somando também");

        // e a marca sobrevive a ser escrita e lida, que é o que o projétil e a runa fazem
        var escrito = Spell.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, forte).getOrThrow();
        var lido = Spell.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, escrito).getOrThrow();
        if (!Talents.augmented(lido)) helper.fail("a marca devia sobreviver ao disco");
        helper.succeed();
    }

    /** E o Toque com Dano Físico fere 10% mais nas mãos de quem sabe. */
    @GameTest
    public void augmentedCastingHitsHarder(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        var fraco = helper.spawn(EntityTypes.IRON_GOLEM, new net.minecraft.core.BlockPos(1, 2, 1));
        var forte = helper.spawn(EntityTypes.IRON_GOLEM, new net.minecraft.core.BlockPos(3, 2, 3));
        Spell feitiço = Spell.of(Shapes.TOUCH, Essences.PHYSICAL_DAMAGE);

        sabe(quem);
        SpellCast.cast(helper.getLevel(), feitiço, quem, fraco, fraco.position());
        sabe(quem, Talents.AUGMENTED_CASTING);
        SpellCast.cast(helper.getLevel(), feitiço, quem, forte, forte.position());

        float perdeuFraco = fraco.getMaxHealth() - fraco.getHealth();
        float perdeuForte = forte.getMaxHealth() - forte.getHealth();
        if (perdeuFraco <= 0.0f) helper.fail("o Dano Físico devia ferir");
        if (Math.abs(perdeuForte - perdeuFraco * 1.1f) > 0.05f) {
            helper.fail("devia ferir 10% mais: " + perdeuFraco + " → " + perdeuForte);
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ as invocações

    /** A Invocação Extra abre uma vaga a mais. */
    @GameTest
    public void extraSummonRaisesTheCap(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        var bicho = helper.spawn(EntityTypes.PIG, new net.minecraft.core.BlockPos(1, 2, 1));
        Summons.marca(helper.getLevel(), bicho, quem, Summons.PRAZO);

        sabe(quem);
        if (Summons.cabeMais(helper.getLevel(), quem)) helper.fail("com uma invocação, o teto do original está cheio");
        sabe(quem, Talents.EXTRA_SUMMON);
        if (!Summons.cabeMais(helper.getLevel(), quem)) helper.fail("com a Invocação Extra, cabe mais uma");

        var outro = helper.spawn(EntityTypes.PIG, new net.minecraft.core.BlockPos(3, 2, 3));
        Summons.marca(helper.getLevel(), outro, quem, Summons.PRAZO);
        if (Summons.cabeMais(helper.getLevel(), quem)) helper.fail("mas só uma");
        helper.succeed();
    }

    // ------------------------------------------------------------------ o Movimento ao Conjurar

    /** Quem sabe o Movimento ao Conjurar anda duas vezes e meia mais, mas só com feitiço na mão. */
    @GameTest
    public void spellMotionOnlyWithASpell(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        var feitiço = SpellItem.write(new ItemStack(ArcanaItems.SPELL), Spell.of(Shapes.SELF, Essences.HEAL));

        sabe(quem);
        if (Talents.useSpeed(quem, feitiço, 0.2f) != 0.2f) helper.fail("sem o Talento, a lentidão do jogo");
        sabe(quem, Talents.SPELL_MOTION);
        if (Math.abs(Talents.useSpeed(quem, feitiço, 0.2f) - 0.5f) > 1.0e-6f) helper.fail("com ele, 0.2 × 2.5");
        if (Talents.useSpeed(quem, new ItemStack(Items.BOW), 0.2f) != 0.2f) helper.fail("e um arco não conta");
        if (Talents.useSpeed(quem, feitiço, 0.8f) != 1.0f) helper.fail("e nunca passa da velocidade normal");
        helper.succeed();
    }
}
