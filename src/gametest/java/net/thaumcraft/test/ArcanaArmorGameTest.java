package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.ManaClock;
import net.thaumcraft.arcana.armor.Imbuement;
import net.thaumcraft.arcana.armor.ImbuementTableBlockEntity;
import net.thaumcraft.arcana.armor.ImbuementTableMenu;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.armor.MageArmor;
import net.thaumcraft.arcana.machine.WardingCandleItem;

import java.util.List;

/** As armaduras do Ars Magica 2, a Mesa de Imbuir, as imbuições e os dois encantamentos. */
public class ArcanaArmorGameTest {
    private static ServerPlayer gente(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        return quem;
    }

    private static ItemStack com(net.minecraft.world.item.Item item, Imbuement... quais) {
        ItemStack peça = new ItemStack(item);
        List<String> ids = new java.util.ArrayList<>();
        for (Imbuement qual : quais) ids.add(qual.id());
        peça.set(ArcanaComponents.IMBUEMENTS, List.copyOf(ids));
        return peça;
    }

    private static void veste(ServerPlayer quem, net.minecraft.world.item.Item elmo, net.minecraft.world.item.Item peito,
                              net.minecraft.world.item.Item calças, net.minecraft.world.item.Item botas) {
        quem.setItemSlot(EquipmentSlot.HEAD, new ItemStack(elmo));
        quem.setItemSlot(EquipmentSlot.CHEST, new ItemStack(peito));
        quem.setItemSlot(EquipmentSlot.LEGS, new ItemStack(calças));
        quem.setItemSlot(EquipmentSlot.FEET, new ItemStack(botas));
    }

    private static double armadura(net.minecraft.world.item.Item item, EquipmentSlot casa) {
        return new ItemStack(item).getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .compute(Attributes.ARMOR, 0.0, casa);
    }

    /** As contas do original: proteção 2-6-4-2 e 3-8-6-3, durabilidade 33 e 48 vezes a base de cada peça. */
    @GameTest
    public void theArmorsHaveTheOriginalNumbers(GameTestHelper helper) {
        helper.assertTrue(armadura(ArcanaItems.MAGE_ROBES, EquipmentSlot.CHEST) == 6.0, "o manto protege seis");
        helper.assertTrue(armadura(ArcanaItems.MAGE_HOOD, EquipmentSlot.HEAD) == 2.0, "o capuz protege dois");
        helper.assertTrue(armadura(ArcanaItems.BATTLEMAGE_ARMOR, EquipmentSlot.CHEST) == 8.0, "a armadura de guerreiro protege oito");
        helper.assertTrue(armadura(ArcanaItems.MAGITECH_GOGGLES, EquipmentSlot.HEAD) == 2.0, "os óculos protegem dois");
        helper.assertTrue(new ItemStack(ArcanaItems.MAGE_ROBES).getMaxDamage() == 33 * 16, "o manto dura 528");
        helper.assertTrue(new ItemStack(ArcanaItems.BATTLEMAGE_BOOTS).getMaxDamage() == 48 * 13, "as botas de guerreiro duram 624");
        helper.succeed();
    }

    /** O conjunto inteiro conta; misturado ou com os óculos, não. E ele enche a mana mais depressa e fere mais. */
    @GameTest
    public void theFullSetCounts(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        int sem = ManaClock.regenTicks(quem, 10);
        veste(quem, ArcanaItems.MAGE_HOOD, ArcanaItems.MAGE_ROBES, ArcanaItems.MAGE_LEGGINGS, ArcanaItems.MAGE_BOOTS);
        helper.assertTrue(MageArmor.fullSet(quem) == MageArmor.Set.MAGE, "quatro peças de mago são o conjunto");
        helper.assertTrue(MageArmor.damageFactor(quem) == 1.05f, "o de mago fere cinco por cento a mais");
        helper.assertTrue(MageArmor.duration(quem, 100) == 125, "e faz durar um quarto a mais");
        int com = ManaClock.regenTicks(quem, 10);
        helper.assertTrue(com == (int) (sem * 0.8f), "a mana enche em oitenta por cento do tempo: " + sem + " -> " + com);

        quem.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArcanaItems.MAGITECH_GOGGLES));
        helper.assertTrue(MageArmor.fullSet(quem) == null, "com os óculos não é mais conjunto");
        quem.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArcanaItems.BATTLEMAGE_HOOD));
        helper.assertTrue(MageArmor.fullSet(quem) == null, "misturado também não");
        helper.succeed();
    }

    /** A régua de 2014: trinta níveis são 825 pontos, e cada nível de imbuição pede doze a mais. */
    @GameTest
    public void theArmorLevelUsesTheOldRuler(GameTestHelper helper) {
        helper.assertTrue(Imbuements.xpForLevel(30) == 825, "trinta níveis são 825 pontos");
        helper.assertTrue(Imbuements.levelFromXp(825.0f) == 30, "e 825 pontos são trinta níveis");
        helper.assertTrue(Imbuements.levelFromXp(824.0f) == 29, "um a menos é 29");
        helper.assertTrue(Imbuement.MANA_REGEN.cost() == 30 && Imbuement.LIFE_SAVING.cost() == 66, "30 e 66");
        helper.succeed();
    }

    /** Um por nível, na ordem, só na peça certa, e só com os níveis — a não ser no criativo. */
    @GameTest
    public void imbuingFollowsTheTiers(GameTestHelper helper) {
        ItemStack peito = new ItemStack(Items.IRON_CHESTPLATE);
        helper.assertFalse(Imbuements.canImbue(peito, Imbuement.MANA_REGEN, false), "sem níveis não dá");
        helper.assertFalse(Imbuements.canImbue(peito, Imbuement.STEP_ASSIST, true), "o Passo Alto não é de peito");
        helper.assertFalse(Imbuements.canImbue(peito, Imbuement.RESIST_FIRE, true), "o terceiro não vem antes do primeiro");
        helper.assertFalse(Imbuements.canImbue(new ItemStack(Items.STICK), Imbuement.MANA_REGEN, true), "um graveto não se veste");

        Imbuements.addXp(peito, Imbuements.xpForLevel(30) + 10.0f);
        helper.assertTrue(Imbuements.imbue(peito, Imbuement.FLICKER_LURE, false), "com trinta níveis entra a do primeiro");
        helper.assertTrue(Imbuements.xp(peito) == 10.0f, "e os trinta níveis saem da peça: " + Imbuements.xp(peito));
        helper.assertFalse(Imbuements.canImbue(peito, Imbuement.MANA_REGEN, true), "o primeiro já tem a sua");
        helper.assertTrue(Imbuements.imbue(peito, Imbuement.RESIST_EXPLOSION, true), "no criativo o segundo entra sem níveis");
        helper.assertTrue(Imbuements.list(peito).equals(List.of("fl_lure", "dr_exp")), "guardadas na ordem");
        helper.assertFalse(peito.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE), "peça de fora não brilha");

        ItemStack manto = new ItemStack(ArcanaItems.MAGE_ROBES);
        Imbuements.imbue(manto, Imbuement.MANA_REGEN, true);
        helper.assertTrue(Boolean.TRUE.equals(manto.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)), "a de mago brilha");
        helper.succeed();
    }

    /** A mesa: a peça entra, o botão imbui, e o servidor recusa o que não pode. */
    @GameTest
    public void theTableImbuesWithAButton(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        helper.setBlock(new BlockPos(1, 1, 1), ArcanaBlocks.IMBUEMENT_TABLE);
        ImbuementTableBlockEntity mesa = helper.getBlockEntity(new BlockPos(1, 1, 1), ImbuementTableBlockEntity.class);
        helper.assertFalse(mesa.canPlaceItem(0, new ItemStack(Items.DIRT)), "terra não entra na mesa");
        ItemStack bota = new ItemStack(ArcanaItems.MAGE_BOOTS);
        mesa.setItem(0, bota);
        ImbuementTableMenu menu = new ImbuementTableMenu(0, quem.getInventory(), mesa);
        helper.assertFalse(menu.clickMenuButton(quem, Imbuement.RUN_SPEED.ordinal()), "sem níveis o botão não faz nada");
        Imbuements.addXp(mesa.getItem(0), Imbuements.xpForLevel(30));
        helper.assertFalse(menu.clickMenuButton(quem, Imbuement.FLICKER_LURE.ordinal()), "a Isca não é de bota");
        helper.assertTrue(menu.clickMenuButton(quem, Imbuement.RUN_SPEED.ordinal()), "com os níveis, imbui");
        helper.assertTrue(Imbuements.has(mesa.getItem(0), Imbuement.RUN_SPEED), "a bota ganhou a Corrida Ligeira");

        // o Shift leva a bota da mesa ao pé
        menu.quickMoveStack(quem, 0);
        helper.assertTrue(mesa.isEmpty() && quem.getItemBySlot(EquipmentSlot.FEET).is(ArcanaItems.MAGE_BOOTS),
                "o Shift calça a bota");
        helper.succeed();
    }

    /** As resistências cortam quinze por cento por peça, e só do que é delas; apanhar dá experiência. */
    @GameTest
    public void resistancesCutTheirDamage(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.setItemSlot(EquipmentSlot.CHEST, com(Items.IRON_CHESTPLATE, Imbuement.RESIST_FIRE));
        quem.setItemSlot(EquipmentSlot.LEGS, com(Items.IRON_LEGGINGS, Imbuement.RESIST_FIRE));
        var fontes = helper.getLevel().damageSources();
        float fogo = Imbuements.hurt(quem, fontes.inFire(), 10.0f);
        helper.assertTrue(Math.abs(fogo - 10.0f * 0.85f * 0.85f) < 0.001f, "duas peças: " + fogo);
        float queda = Imbuements.hurt(quem, fontes.fall(), 10.0f);
        helper.assertTrue(queda == 10.0f, "a queda passa inteira");
        helper.assertTrue(Imbuements.xp(quem.getItemBySlot(EquipmentSlot.CHEST)) > 0.0f, "apanhar deu experiência à peça");
        helper.succeed();
    }

    /** O Salva-Vidas: quem morreria fica com cinco corações, e só uma vez até o peito descansar. */
    @GameTest
    public void lifeSavingSavesOnce(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.setItemSlot(EquipmentSlot.CHEST, com(Items.IRON_CHESTPLATE, Imbuement.LIFE_SAVING));
        // o jogador falso não toma dano (o cliente dele nunca carregou), então se chama a morte direto
        var morte = net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.invoker();
        var fonte = helper.getLevel().damageSources().generic();
        quem.setHealth(0.0f);
        helper.assertFalse(morte.allowDeath(quem, fonte, 1000.0f), "a morte foi cancelada");
        helper.assertTrue(quem.getHealth() == 10.0f, "salvo com dez de vida: " + quem.getHealth());
        helper.assertTrue(Imbuements.resting(quem, EquipmentSlot.CHEST) == 8000, "o peito descansa oito mil batidas");
        helper.assertTrue(morte.allowDeath(quem, fonte, 1000.0f), "descansando, não salva de novo");
        helper.succeed();
    }

    /** O Passo Alto, a Corrida e a Mineração mexem nos números do corpo; tirar a peça os desfaz. */
    @GameTest
    public void attributesFollowThePieces(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        double passo = quem.getAttributeValue(Attributes.STEP_HEIGHT);
        quem.setItemSlot(EquipmentSlot.LEGS, com(Items.IRON_LEGGINGS, Imbuement.STEP_ASSIST));
        quem.setItemSlot(EquipmentSlot.HEAD, com(Items.IRON_HELMET, Imbuement.MINING_SPEED));
        Imbuements.tick(quem);
        helper.assertTrue(Math.abs(quem.getAttributeValue(Attributes.STEP_HEIGHT) - (passo + 0.4111)) < 0.001,
                "sobe um bloco inteiro");
        helper.assertTrue(Math.abs(quem.getAttributeValue(Attributes.BLOCK_BREAK_SPEED) - 1.5) < 0.001, "minera uma vez e meia");
        quem.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        Imbuements.tick(quem);
        helper.assertTrue(Math.abs(quem.getAttributeValue(Attributes.STEP_HEIGHT) - passo) < 0.001, "sem as calças, volta");
        helper.succeed();
    }

    /** O Pulo Alto dá vinte blocos de almofada; o Andar sobre a Água firma a água, a não ser agachado. */
    @GameTest
    public void jumpAndWaterWalking(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.setItemSlot(EquipmentSlot.LEGS, com(Items.IRON_LEGGINGS, Imbuement.JUMP_BOOST));
        helper.assertTrue(Imbuements.fall(quem, 25.0f) == 5.0f, "25 blocos viram cinco");
        helper.assertFalse(Imbuements.walksOnWater(quem, Fluids.WATER.defaultFluidState()), "sem as botas, afunda");
        quem.setItemSlot(EquipmentSlot.FEET, com(Items.IRON_BOOTS, Imbuement.WATER_WALKING));
        helper.assertTrue(Imbuements.walksOnWater(quem, Fluids.WATER.defaultFluidState()), "com elas, anda");
        helper.assertFalse(Imbuements.walksOnWater(quem, Fluids.LAVA.defaultFluidState()), "na lava, não");
        quem.setShiftKeyDown(true);
        helper.assertFalse(Imbuements.walksOnWater(quem, Fluids.WATER.defaultFluidState()), "agachado, afunda");
        helper.succeed();
    }

    /** A peça de mago gasta se conserta com mana. */
    @GameTest
    public void mageArmorRepairsWithMana(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        Mana.set(quem, Mana.of(quem).withLevel(20).withMana(Mana.maxManaFor(20)));
        float antes = Mana.of(quem).mana();
        ItemStack manto = new ItemStack(ArcanaItems.MAGE_ROBES);
        manto.setDamageValue(50);
        quem.setItemSlot(EquipmentSlot.CHEST, manto);
        for (int i = 0; i < 3; i++) MageArmor.repair(quem, 20);
        helper.assertTrue(quem.getItemBySlot(EquipmentSlot.CHEST).getDamageValue() <= 47, "voltou três pontos");
        helper.assertTrue(Mana.of(quem).mana() < antes, "e a mana pagou");

        ItemStack ferro = new ItemStack(Items.IRON_CHESTPLATE);
        ferro.setDamageValue(50);
        quem.setItemSlot(EquipmentSlot.CHEST, ferro);
        MageArmor.repair(quem, 20);
        helper.assertTrue(ferro.getDamageValue() == 50, "ferro não se conserta com mana");
        helper.succeed();
    }

    /** O que é preso à alma sai da mochila antes de cair, e o resto fica. */
    @GameTest
    public void soulboundItemsAreKept(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.getInventory().setItem(5, com(Items.IRON_HELMET, Imbuement.SOULBOUND));
        quem.getInventory().setItem(6, new ItemStack(Items.DIRT));
        Imbuements.keepSoulbound(quem);
        helper.assertTrue(quem.getInventory().getItem(5).isEmpty(), "o elmo saiu da mochila");
        helper.assertTrue(quem.getInventory().getItem(6).is(Items.DIRT), "a terra ficou para cair");
        var guardou = quem.getAttached(Imbuements.KEPT);
        helper.assertTrue(guardou != null && guardou.size() == 1 && guardou.getFirst().slot() == 5, "e o elmo ficou guardado");
        helper.succeed();
    }

    /** Os dois encantamentos existem, e a Resistência Mágica só protege de magia. */
    @GameTest
    public void theEnchantmentsExist(GameTestHelper helper) {
        var registro = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        helper.assertTrue(registro.get(Imbuements.SOULBOUND_ENCHANTMENT).isPresent(), "a Alma Presa existe");
        var resiste = registro.get(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT,
                net.thaumcraft.Thaumcraft.id("magic_resist")));
        helper.assertTrue(resiste.isPresent(), "a Resistência Mágica existe");

        ServerPlayer quem = gente(helper);
        ItemStack peito = new ItemStack(Items.IRON_CHESTPLATE);
        peito.enchant(resiste.get(), 5);
        quem.setItemSlot(EquipmentSlot.CHEST, peito);
        var fontes = helper.getLevel().damageSources();
        float magia = EnchantmentHelper.getDamageProtection(helper.getLevel(), quem, fontes.magic());
        float queda = EnchantmentHelper.getDamageProtection(helper.getLevel(), quem, fontes.fall());
        helper.assertTrue(Math.abs(magia - 18.75f) < 0.01f, "cinco níveis, quinze por cento cada: " + magia);
        helper.assertTrue(queda == 0.0f, "a queda não é magia");

        ItemStack bota = new ItemStack(Items.IRON_BOOTS);
        bota.enchant(registro.get(Imbuements.SOULBOUND_ENCHANTMENT).get(), 1);
        helper.assertTrue(Imbuements.soulbound(bota), "o encantamento prende à alma");
        helper.succeed();
    }

    /** Com o elmo de achar minério, a vela fica preta a dois passos. */
    @GameTest
    public void pinpointOresMakesTheFlameBlack(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.GOLD_BLOCK);
        ItemStack vela = new ItemStack(ArcanaItems.WARDING_CANDLE);
        WardingCandleItem.tune(vela, Blocks.GOLD_BLOCK);
        BlockPos meio = helper.absolutePos(new BlockPos(1, 1, 2));
        WardingCandleItem.search(helper.getLevel(), vela, meio, Blocks.GOLD_BLOCK);
        helper.assertTrue(WardingCandleItem.flame(vela) == WardingCandleItem.RED, "sem o elmo, vermelha");
        WardingCandleItem.search(helper.getLevel(), vela, meio, Blocks.GOLD_BLOCK, true);
        helper.assertTrue(WardingCandleItem.flame(vela) == WardingCandleItem.BLACK, "com ele, preta");
        helper.succeed();
    }

    /** A Isca de Flicker no peito: o Flicker não se assusta com quem a veste. */
    @GameTest
    public void theFlickerLureCalmsFlickers(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.setItemSlot(EquipmentSlot.CHEST, com(Items.IRON_CHESTPLATE, Imbuement.FLICKER_LURE));
        helper.assertTrue(Imbuements.wears(quem, EquipmentSlot.CHEST, Imbuement.FLICKER_LURE), "veste a isca");
        helper.assertTrue(Imbuements.magicXpFactor(quem) == 1.0f, "sem a imbuição de experiência, nada a mais");
        quem.setItemSlot(EquipmentSlot.CHEST, com(Items.IRON_CHESTPLATE, Imbuement.MAGIC_XP));
        helper.assertTrue(Imbuements.magicXpFactor(quem) == 1.25f, "com ela, um quarto a mais");
        helper.succeed();
    }
}
