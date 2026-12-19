package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.AffinityData;
import net.thaumcraft.arcana.AffinityEffects;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.ManaClock;
import net.thaumcraft.arcana.ManaPotionBundleItem;
import net.thaumcraft.arcana.ManaPotionItem;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.machine.Rituals;

/** As poções, o bolo, o martini e os efeitos de mana do Ars Magica 2. */
public class ArcanaManaItemsGameTest {
    private static ServerPlayer mago(GameTestHelper helper, float mana) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.removeAllEffects();
        quem.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        Mana.set(quem, new Mana(30, mana, 0.0f, 0.0f));
        return quem;
    }

    /** Cada poção devolve a mana dela e deixa a Regeneração de Mana do grau e do tempo dela. */
    @GameTest
    public void potionsRestoreAndRegenerate(GameTestHelper helper) {
        for (ManaPotionItem.Tier qual : ManaPotionItem.Tier.values()) {
            ServerPlayer quem = mago(helper, 0.0f);
            Mana.set(quem, new Mana(99, 0.0f, 0.0f, 0.0f));
            ManaPotionItem.drink(quem, qual);
            float esperada = Math.min(qual.mana, Mana.of(quem).maxMana());
            if (Math.abs(Mana.of(quem).mana() - esperada) > 0.01f) {
                helper.fail(qual.name + " devia dar " + esperada + " e deu " + Mana.of(quem).mana());
            }
            MobEffectInstance regen = quem.getEffect(ArcanaEffects.MANA_REGEN);
            if (regen == null || regen.getAmplifier() != qual.regenLevel || regen.getDuration() != qual.regenTicks) {
                helper.fail(qual.name + " devia deixar a Regeneração " + qual.regenLevel + " por " + qual.regenTicks);
            }
        }
        var menor = new ItemStack(ArcanaItems.MANA_POTIONS.get(ManaPotionItem.Tier.LESSER));
        var resto = menor.get(DataComponents.USE_REMAINDER);
        if (resto == null || !resto.convertInto().is(Items.GLASS_BOTTLE)) helper.fail("e deixa o frasco");
        if (menor.getMaxStackSize() != 1) helper.fail("e não empilha");
        helper.succeed();
    }

    /** Com a mana cheia, a poção não se bebe. */
    @GameTest
    public void aFullMageWillNotDrink(GameTestHelper helper) {
        ServerPlayer quem = mago(helper, 0.0f);
        var poção = new ItemStack(ArcanaItems.MANA_POTIONS.get(ManaPotionItem.Tier.STANDARD));
        quem.setItemInHand(InteractionHand.MAIN_HAND, poção);
        if (poção.getItem().use(helper.getLevel(), quem, InteractionHand.MAIN_HAND) == InteractionResult.FAIL) {
            helper.fail("com a mana baixa, bebe");
        }
        quem.stopUsingItem();
        Mana.set(quem, Mana.of(quem).withMana(Mana.of(quem).maxMana()));
        if (poção.getItem().use(helper.getLevel(), quem, InteractionHand.MAIN_HAND) != InteractionResult.FAIL) {
            helper.fail("com a mana cheia, não bebe");
        }
        helper.succeed();
    }

    /** O feixe dá três goles, um frasco por gole, e o barbante no fim. */
    @GameTest
    public void theBundleHasThreeSips(GameTestHelper helper) {
        ServerPlayer quem = mago(helper, 0.0f);
        quem.getInventory().clearContent();
        var item = ArcanaItems.MANA_POTION_BUNDLES.get(ManaPotionItem.Tier.LESSER);
        ItemStack feixe = new ItemStack(item);
        if (ManaPotionBundleItem.uses(feixe) != 3) helper.fail("o feixe começa com três");

        feixe = item.finishUsingItem(feixe, helper.getLevel(), quem);
        if (ManaPotionBundleItem.uses(feixe) != 2) helper.fail("depois de um gole, dois");
        feixe = item.finishUsingItem(feixe, helper.getLevel(), quem);
        feixe = item.finishUsingItem(feixe, helper.getLevel(), quem);
        if (!feixe.is(Items.STRING)) helper.fail("no fim, sobra o barbante: " + feixe);
        if (quem.getInventory().countItem(Items.GLASS_BOTTLE) != 3) helper.fail("e três frascos");
        if (Math.abs(Mana.of(quem).mana() - 300.0f) > 0.01f) helper.fail("e trezentos de mana, cem por gole");
        helper.succeed();
    }

    /** O bolo dá Regeneração de Mana por trinta segundos, e se come sem fome. */
    @GameTest
    public void theCakeRegenerates(GameTestHelper helper) {
        var bolo = new ItemStack(ArcanaItems.MANA_CAKE);
        var comida = bolo.get(DataComponents.FOOD);
        if (comida == null || comida.nutrition() != 3 || !comida.canAlwaysEat()) helper.fail("três de fome, sempre");
        if (!dá(bolo, ArcanaEffects.MANA_REGEN, 600)) helper.fail("e Regeneração de Mana por 600 batidas");
        helper.succeed();
    }

    /** O martini dá a Redução de Esgotamento, que deixa três quartos do desgaste. */
    @GameTest
    public void theMartiniReducesBurnout(GameTestHelper helper) {
        if (!dá(new ItemStack(ArcanaItems.MANA_MARTINI), ArcanaEffects.BURNOUT_REDUCTION, 300)) {
            helper.fail("o martini dá a Redução por 300 batidas");
        }
        ServerPlayer quem = mago(helper, 500.0f);
        SpellCast.charge(quem, 0.0f, 100.0f);
        if (Math.abs(Mana.of(quem).burnout() - 100.0f) > 0.01f) helper.fail("sem ela, cem de desgaste");
        Mana.set(quem, Mana.of(quem).withBurnout(0.0f));
        quem.addEffect(new MobEffectInstance(ArcanaEffects.BURNOUT_REDUCTION, 300, 0));
        SpellCast.charge(quem, 0.0f, 100.0f);
        if (Math.abs(Mana.of(quem).burnout() - 75.0f) > 0.01f) helper.fail("com ela, setenta e cinco");
        helper.succeed();
    }

    /** A Poção de Etherium Infundido sobe o teto da mana metade, e ele desce quando ela acaba. */
    @GameTest
    public void infusedEtheriumRaisesTheCeiling(GameTestHelper helper) {
        ServerPlayer quem = mago(helper, 0.0f);
        float teto = Mana.of(quem).maxMana();
        var poção = ArcanaItems.INFUSED_ETHERIUM_POTION;
        poção.finishUsingItem(new ItemStack(poção), helper.getLevel(), quem);
        var efeito = quem.getEffect(ArcanaEffects.MANA_BOOST);
        if (efeito == null || efeito.getAmplifier() != 1 || efeito.getDuration() != 6000) {
            helper.fail("Mana Máxima II por cinco minutos");
        }
        if (Math.abs(Mana.of(quem).maxMana() - teto * 1.5f) > 0.01f) helper.fail("o teto sobe metade na hora");

        Mana.set(quem, Mana.of(quem).withMana(teto * 1.4f));
        if (Math.abs(Mana.of(quem).mana() - teto * 1.4f) > 0.01f) helper.fail("e cabe mana acima do teto velho");
        if (poção.use(helper.getLevel(), quem, InteractionHand.MAIN_HAND) != InteractionResult.FAIL) {
            helper.fail("e não se bebe outra enquanto ela dura");
        }

        quem.removeEffect(ArcanaEffects.MANA_BOOST);
        ManaClock.tick(quem);
        if (Math.abs(Mana.of(quem).maxMana() - teto) > 0.01f) helper.fail("acabada, o teto volta");
        if (Mana.of(quem).mana() > teto + 0.01f) helper.fail("e o que passava dele se perde");
        helper.succeed();
    }

    /** A Clareza paga um feitiço inteiro e vai embora com ele. */
    @GameTest
    public void clarityPaysForOneSpell(GameTestHelper helper) {
        ServerPlayer quem = mago(helper, 500.0f);
        quem.addEffect(new MobEffectInstance(ArcanaEffects.CLARITY, 140, 0));
        Spell feitiço = Spell.of(Shapes.SELF, Essences.HEAL);
        quem.setHealth(4.0f);
        var saiu = SpellCast.cast(helper.getLevel(), feitiço, quem, null, quem.position());
        if (!saiu.ok()) helper.fail("devia sair: " + saiu);
        if (Math.abs(Mana.of(quem).mana() - 500.0f) > 0.01f) helper.fail("com Clareza, de graça");
        if (quem.hasEffect(ArcanaEffects.CLARITY)) helper.fail("e ela vai embora");
        quem.setHealth(4.0f);
        SpellCast.cast(helper.getLevel(), feitiço, quem, null, quem.position());
        if (Mana.of(quem).mana() >= 500.0f) helper.fail("o seguinte já se paga");
        helper.succeed();
    }

    /** E ela vem do Arcano: acima de quarenta por cento, cinco por cento de chance a cada feitiço. */
    @GameTest
    public void clarityComesFromTheArcane(GameTestHelper helper) {
        ServerPlayer quem = mago(helper, 500.0f);
        AffinityData.set(quem, AffinityData.NONE);
        for (int i = 0; i < 300; i++) AffinityEffects.maybeClarity(quem);
        if (quem.hasEffect(ArcanaEffects.CLARITY)) helper.fail("sem Arcano, nunca");

        AffinityData.set(quem, AffinityData.NONE.with(Affinity.ARCANE, Affinity.MAX_DEPTH));
        for (int i = 0; i < 300 && !quem.hasEffect(ArcanaEffects.CLARITY); i++) AffinityEffects.maybeClarity(quem);
        var clara = quem.getEffect(ArcanaEffects.CLARITY);
        if (clara == null || clara.getDuration() != 140) helper.fail("com Arcano cheio, alguma hora vem, por 140");
        helper.succeed();
    }

    /** A Agilidade sobe um bloco sem pular e pula meia vez mais. */
    @GameTest
    public void agilityStepsAndJumps(GameTestHelper helper) {
        ServerPlayer quem = mago(helper, 0.0f);
        double passo = quem.getAttributeValue(Attributes.STEP_HEIGHT);
        double pulo = quem.getAttributeValue(Attributes.JUMP_STRENGTH);
        quem.addEffect(new MobEffectInstance(ArcanaEffects.AGILITY, 200, 0));
        if (quem.getAttributeValue(Attributes.STEP_HEIGHT) < 1.0) helper.fail("o passo passa de um bloco");
        if (Math.abs(quem.getAttributeValue(Attributes.JUMP_STRENGTH) - pulo * 1.5) > 1.0e-6) {
            helper.fail("e o pulo é uma vez e meia");
        }
        if (passo >= 1.0) helper.fail("sem ela, não passava");
        helper.succeed();
    }

    /** O Escudo de Mana voltou à ampulheta, com a essência arcana e um feixe lendário cheio. */
    @GameTest
    public void manaShieldIsBackInTheHourglass(GameTestHelper helper) {
        var rito = Rituals.of("mana_shield");
        if (rito == null) {
            helper.fail("o Escudo de Mana tem rito");
            return;
        }
        var itens = rito.reagents().stream().map(r -> r.get().getItem()).toList();
        if (!itens.contains(ArcanaItems.ESSENCES.get("arcane_essence"))
                || !itens.contains(ArcanaItems.MANA_POTION_BUNDLES.get(ManaPotionItem.Tier.LEGENDARY))) {
            helper.fail("pede a essência arcana e o feixe lendário: " + itens);
        }
        helper.succeed();
    }

    private static boolean dá(ItemStack coisa, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> qual,
                              int batidas) {
        var consumo = coisa.get(DataComponents.CONSUMABLE);
        if (consumo == null) return false;
        for (var efeito : consumo.onConsumeEffects()) {
            if (efeito instanceof ApplyStatusEffectsConsumeEffect dá) {
                for (var instância : dá.effects()) {
                    if (instância.getEffect().equals(qual) && instância.getDuration() == batidas) return true;
                }
            }
        }
        return false;
    }
}
