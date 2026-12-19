package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellParts;
import net.thaumcraft.arcana.machine.Multiblock;
import net.thaumcraft.arcana.machine.Rituals;
import net.thaumcraft.arcana.machine.WardingCandleItem;
import net.thaumcraft.arcana.machine.WizardChalkBlock;

import java.util.List;

/**
 * Os <b>Rituais</b> do Ars Magica 2 e a <b>Vela de Proteção</b>.
 *
 * <p>Um rito é um feitiço lançado no meio de uma figura de giz com os reagentes no chão. Estas provas
 * desenham as figuras de verdade, jogam os itens de verdade, e conferem as três coisas que o rito faz: o que
 * ele muda, o que ele come, e o que ele deixa.
 */
public class ArcanaRitualsGameTest {
    /** O meio das figuras: longe o bastante das bordas para a figura de sete por sete caber. */
    private static final BlockPos MEIO = new BlockPos(4, 2, 4);

    /** Um chão de pedra embaixo da figura, para o giz ter onde se apoiar. */
    private static void chão(GameTestHelper helper) {
        for (int i = -4; i <= 4; i++) {
            for (int j = -4; j <= 4; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.STONE);
        }
    }

    /** Desenha um grupo da figura no chão: giz onde ela pede giz, vela onde ela pede vela. */
    private static void desenha(GameTestHelper helper, Multiblock.Group grupo) {
        for (var lugar : grupo.allowed().entrySet()) {
            Block qual = lugar.getValue().getFirst();
            var feitio = qual == ArcanaBlocks.WIZARD_CHALK
                    ? qual.defaultBlockState().setValue(WizardChalkBlock.VARIANT, 0) : qual.defaultBlockState();
            helper.setBlock(MEIO.offset(lugar.getKey()), feitio);
        }
    }

    private static Multiblock.Group grupo(Multiblock figura, String nome, GameTestHelper helper) {
        var g = figura.group(nome);
        if (g == null) throw new IllegalStateException("sem grupo " + nome);
        return g;
    }

    /** Joga um item no chão da roda, parado. */
    private static ItemEntity joga(GameTestHelper helper, ItemStack coisa, int dx, int dz) {
        BlockPos onde = helper.absolutePos(MEIO.offset(dx, 0, dz));
        ItemEntity monte = new ItemEntity(helper.getLevel(), onde.getX() + 0.5, onde.getY() + 0.05,
                onde.getZ() + 0.5, coisa, 0.0, 0.0, 0.0);
        monte.setNoPickUpDelay();
        monte.setNeverPickUp();
        monte.setUnlimitedLifetime();
        helper.getLevel().addFreshEntity(monte);
        return monte;
    }

    private static Spell comPoder(net.thaumcraft.arcana.SpellPart.Essence qual, int poderes) {
        List<net.thaumcraft.arcana.SpellPart.Modifier> mods = new java.util.ArrayList<>();
        for (int i = 0; i < poderes; i++) mods.add(Modifiers.BUFF_POWER);
        return new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(qual), mods)));
    }

    // ------------------------------------------------------------------ as figuras

    /** A ampulheta pega virada para os dois lados, e não pega faltando um risco. */
    @GameTest(maxTicks = 20)
    public void theHourglassIsFoundBothWays(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        chão(helper);
        BlockPos meio = helper.absolutePos(MEIO);

        if (Rituals.HOURGLASS.checkStructure(level, meio)) {
            helper.fail("sem giz nenhum não há ampulheta");
            return;
        }
        for (String lado : new String[]{"WE", "NS"}) {
            var g = grupo(Rituals.HOURGLASS, lado, helper);
            desenha(helper, g);
            if (!Rituals.HOURGLASS.checkStructure(level, meio)) {
                helper.fail("a ampulheta " + lado + " devia pegar");
                return;
            }
            // tira um risco da ponta e ela deixa de pegar
            BlockPos ponta = g.allowed().keySet().stream().filter(p -> Math.abs(p.getX()) == 2 || Math.abs(p.getZ()) == 2)
                    .findFirst().orElseThrow();
            helper.setBlock(MEIO.offset(ponta), Blocks.AIR);
            if (Rituals.HOURGLASS.checkStructure(level, meio)) {
                helper.fail("faltando um risco, a ampulheta " + lado + " não pega");
                return;
            }
            Rituals.HOURGLASS.eraseOwn(level, meio);
        }
        helper.succeed();
    }

    /** A corrupção e a purificação pedem as velas: com giz no lugar delas, não pegam. */
    @GameTest(maxTicks = 20)
    public void theCandleFiguresNeedTheCandles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        chão(helper);
        BlockPos meio = helper.absolutePos(MEIO);

        desenha(helper, Rituals.PURIFICATION.main());
        if (!Rituals.PURIFICATION.checkStructure(level, meio)) {
            helper.fail("a purificação desenhada devia pegar");
            return;
        }
        helper.setBlock(MEIO.offset(2, 0, 2), ArcanaBlocks.WIZARD_CHALK.defaultBlockState()
                .setValue(WizardChalkBlock.VARIANT, 0));
        if (Rituals.PURIFICATION.checkStructure(level, meio)) {
            helper.fail("com giz no lugar de uma vela, não");
            return;
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ a ampulheta

    /** Na ampulheta, com o pó de pedra-luminosa no chão, a Pressa ganha uma hora por grau. */
    @GameTest(maxTicks = 40)
    public void aBlessingInTheHourglassGainsAnHourPerGrade(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        desenha(helper, grupo(Rituals.HOURGLASS, "NS", helper));
        ItemEntity pó = joga(helper, new ItemStack(Items.GLOWSTONE_DUST, 64), 2, 0);

        var porco = helper.spawn(EntityTypes.PIG, MEIO);
        porco.setNoAi(true);
        Essences.HASTE.onEntity(level, comPoder(Essences.HASTE, 1), quem, porco);

        var tem = porco.getEffect(ArcanaEffects.HASTE);
        // 600 de base, e grau um: duas horas a mais
        int esperado = 600 + Rituals.HOUR * 2;
        if (tem == null || tem.getDuration() != esperado) {
            helper.fail("devia durar " + esperado + ", e deu " + (tem == null ? "nada" : tem.getDuration()));
            return;
        }
        if (pó.isAlive()) helper.fail("e o rito come o monte inteiro, os sessenta e quatro");
        porco.discard();
        helper.succeed();
    }

    /** Um item a mais na roda estraga o rito, e nada é comido. */
    @GameTest(maxTicks = 40)
    public void anExtraItemSpoilsTheRite(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        desenha(helper, grupo(Rituals.HOURGLASS, "WE", helper));
        ItemEntity pó = joga(helper, new ItemStack(Items.GLOWSTONE_DUST), 0, 2);
        ItemEntity lixo = joga(helper, new ItemStack(Items.STICK), 0, -2);

        var porco = helper.spawn(EntityTypes.PIG, MEIO);
        porco.setNoAi(true);
        Essences.HASTE.onEntity(level, Spell.of(Shapes.TOUCH, Essences.HASTE), quem, porco);

        var tem = porco.getEffect(ArcanaEffects.HASTE);
        if (tem == null || tem.getDuration() != 600) {
            helper.fail("com lixo na roda, só a meia hora de base");
            return;
        }
        if (!pó.isAlive() || !lixo.isAlive()) helper.fail("e o rito que não pegou não come nada");
        porco.discard();
        pó.discard();
        lixo.discard();
        helper.succeed();
    }

    /** Sem a figura, os reagentes no chão não fazem nada. */
    @GameTest(maxTicks = 40)
    public void withoutTheFigureTheReagentsAreJustItems(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        ItemEntity pó = joga(helper, new ItemStack(Items.GLOWSTONE_DUST), 1, 1);

        var porco = helper.spawn(EntityTypes.PIG, MEIO);
        porco.setNoAi(true);
        Essences.HASTE.onEntity(level, Spell.of(Shapes.TOUCH, Essences.HASTE), quem, porco);

        var tem = porco.getEffect(ArcanaEffects.HASTE);
        if (tem == null || tem.getDuration() != 600) helper.fail("sem giz, só a meia hora");
        if (!pó.isAlive()) helper.fail("e o pó fica");
        porco.discard();
        pó.discard();
        helper.succeed();
    }

    /** O Encantar também tem ampulheta: trigo, sementes e cenoura. */
    @GameTest(maxTicks = 40)
    public void charmHasItsHourglassToo(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        desenha(helper, grupo(Rituals.HOURGLASS, "NS", helper));
        joga(helper, new ItemStack(Items.WHEAT), 2, 0);
        joga(helper, new ItemStack(Items.WHEAT_SEEDS), -2, 0);
        joga(helper, new ItemStack(Items.CARROT), 0, 2);

        var zumbi = helper.spawn(EntityTypes.ZOMBIE, MEIO);
        zumbi.setNoAi(true);
        Essences.CHARM.onEntity(level, Spell.of(Shapes.TOUCH, Essences.CHARM), quem, zumbi);

        var tem = zumbi.getEffect(ArcanaEffects.CHARMED);
        if (tem == null || tem.getDuration() != 600 + Rituals.HOUR) {
            helper.fail("uma hora a mais no grau zero, e deu " + (tem == null ? "nada" : tem.getDuration()));
            return;
        }
        if (!Rituals.onTheGround(level, helper.absolutePos(MEIO)).isEmpty()) helper.fail("e os três somem");
        zumbi.discard();
        helper.succeed();
    }

    /** O Banir Chuva ao contrário: na ampulheta, com balde d'água e neve, ele chama a chuva. */
    @GameTest(maxTicks = 40)
    public void banishRainInTheHourglassCallsTheRain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        desenha(helper, grupo(Rituals.HOURGLASS, "WE", helper));
        joga(helper, new ItemStack(Items.WATER_BUCKET), 2, 1);
        joga(helper, new ItemStack(Items.SNOW_BLOCK), -2, 1);

        var tempo = level.getWeatherData();
        tempo.setRaining(false);
        boolean pegou = Essences.BANISH_RAIN.onBlock(level, Spell.of(Shapes.TOUCH, Essences.BANISH_RAIN), quem,
                helper.absolutePos(MEIO), Direction.UP, Vec3.atCenterOf(helper.absolutePos(MEIO)));
        boolean chove = tempo.isRaining();
        // devolve o tempo como estava, porque o céu é de todas as provas
        tempo.setRaining(false);
        level.setRainLevel(0.0f);

        if (!pegou || !chove) {
            helper.fail("com o rito, o Banir Chuva chama a chuva");
            return;
        }
        if (!Rituals.onTheGround(level, helper.absolutePos(MEIO)).isEmpty()) helper.fail("e come o balde e a neve");
        helper.succeed();
    }

    // ------------------------------------------------------------------ o Obelisco

    /**
     * O Dano de Fogo no Obelisco, no meio da corrupção, com Foco de Monstro e pedra-do-sol no chão: vira Aurem
     * Negro. A figura some — mas só o giz e as velas: uma pedra que estava num lugar da figura fica.
     */
    @GameTest(maxTicks = 40)
    public void corruptionTurnsTheObeliskIntoABlackAurem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        helper.setBlock(MEIO, ArcanaBlocks.OBELISK);
        desenha(helper, grupo(Rituals.CORRUPTION, "NS", helper));
        // (1, 0) é giz na corrupção virada para o leste, que não é a desenhada: lá fica uma pedra qualquer
        helper.setBlock(MEIO.offset(1, 0, 0), Blocks.COBBLESTONE);
        // um pouco de combustível dentro do Obelisco, que tem de cair no chão
        helper.getBlockEntity(MEIO, net.thaumcraft.arcana.machine.ObeliskBlockEntity.class)
                .setItem(0, new ItemStack(ArcanaItems.MATERIALS.get("vinteum_dust"), 3));
        joga(helper, new ItemStack(ArcanaItems.FOCI.get("focus_monster")), 1, 1);
        joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("sunstone")), -1, -1);

        BlockPos obelisco = helper.absolutePos(MEIO);
        if (!Essences.FIRE_DAMAGE.onBlock(level, Spell.of(Shapes.TOUCH, Essences.FIRE_DAMAGE), quem, obelisco,
                Direction.UP, Vec3.atCenterOf(obelisco))) {
            helper.fail("o rito da corrupção devia pegar");
            return;
        }
        helper.assertBlockPresent(ArcanaBlocks.BLACK_AUREM, MEIO);
        helper.assertBlockPresent(Blocks.AIR, MEIO.offset(2, 0, 1));    // uma vela
        helper.assertBlockPresent(Blocks.AIR, MEIO.offset(0, 0, 1));    // um risco
        helper.assertBlockPresent(Blocks.COBBLESTONE, MEIO.offset(1, 0, 0));
        var sobrou = Rituals.onTheGround(level, obelisco);
        if (sobrou.size() != 1 || !sobrou.getFirst().getItem().is(ArcanaItems.MATERIALS.get("vinteum_dust"))
                || sobrou.getFirst().getItem().getCount() != 3) {
            helper.fail("come os reagentes, e o que estava no Obelisco cai: sobrou " + sobrou);
        }
        helper.succeed();
    }

    /** A Luz no Obelisco, no meio da purificação, com pedra-da-lua e Foco de Mana: vira Prisma Celeste. */
    @GameTest(maxTicks = 40)
    public void purificationTurnsTheObeliskIntoACelestialPrism(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        helper.setBlock(MEIO, ArcanaBlocks.OBELISK);
        desenha(helper, Rituals.PURIFICATION.main());
        joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("moonstone")), 1, 0);
        joga(helper, new ItemStack(ArcanaItems.FOCI.get("focus_mana")), 0, 1);

        BlockPos obelisco = helper.absolutePos(MEIO);
        Essences.LIGHT.onBlock(level, Spell.of(Shapes.TOUCH, Essences.LIGHT), quem, obelisco,
                Direction.UP, Vec3.atCenterOf(obelisco));
        helper.assertBlockPresent(ArcanaBlocks.CELESTIAL_PRISM, MEIO);
        helper.assertBlockPresent(Blocks.AIR, MEIO.offset(2, 0, 2));    // as velas também se vão
        helper.assertBlockPresent(Blocks.AIR, MEIO.offset(3, 0, 0));
        helper.succeed();
    }

    /** Sem os reagentes, o Dano de Fogo no Obelisco não faz nada, e a figura fica. */
    @GameTest(maxTicks = 40)
    public void withoutReagentsTheObeliskStays(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        chão(helper);
        helper.setBlock(MEIO, ArcanaBlocks.OBELISK);
        desenha(helper, grupo(Rituals.CORRUPTION, "WE", helper));

        BlockPos obelisco = helper.absolutePos(MEIO);
        if (Essences.FIRE_DAMAGE.onBlock(level, Spell.of(Shapes.TOUCH, Essences.FIRE_DAMAGE), quem, obelisco,
                Direction.UP, Vec3.atCenterOf(obelisco))) {
            helper.fail("sem reagentes não há rito");
            return;
        }
        helper.assertBlockPresent(ArcanaBlocks.OBELISK, MEIO);
        helper.assertBlockPresent(ArcanaBlocks.WARDING_CANDLE, MEIO.offset(1, 0, 2));
        helper.succeed();
    }

    /**
     * Todo rito tem o nome de uma essência que existe, e todo reagente é um item de verdade. Um nome errado
     * aqui faria o rito nunca pegar, sem erro nenhum.
     */
    @GameTest
    public void everyRiteBelongsToARealEssence(GameTestHelper helper) {
        if (Rituals.all().size() != 28) {
            helper.fail("vinte e uma da ampulheta, o Banir Chuva, os dois do Obelisco, os três do Gerador Inerte e o do Outro Mundo: deu " + Rituals.all().size());
            return;
        }
        for (var rito : Rituals.all().entrySet()) {
            if (!(SpellParts.byName(rito.getKey()) instanceof net.thaumcraft.arcana.SpellPart.Essence)) {
                helper.fail("não há essência chamada " + rito.getKey());
                return;
            }
            for (var reagente : rito.getValue().reagents()) {
                if (reagente.get().isEmpty()) {
                    helper.fail("o rito de " + rito.getKey() + " pede um item vazio");
                    return;
                }
            }
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ a Vela de Proteção

    private static ServerPlayer comVela(GameTestHelper helper, GameType modo) {
        ServerPlayer gente = (ServerPlayer) helper.makeMockServerPlayer(modo);
        gente.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArcanaItems.WARDING_CANDLE));
        return gente;
    }

    private static InteractionResult usa(ServerPlayer gente, BlockPos onde, Direction face) {
        return gente.getMainHandItem().useOn(new UseOnContext(gente, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(onde), face, onde, false)));
    }

    /** Agachado, a vela nova leva o bloco em que toca e passa a procurá-lo, de chama verde. */
    @GameTest(maxTicks = 20)
    public void theCandleTunesToABlockAndTakesIt(GameTestHelper helper) {
        ServerPlayer gente = comVela(helper, GameType.SURVIVAL);
        gente.setShiftKeyDown(true);
        helper.setBlock(MEIO, Blocks.GOLD_BLOCK);

        usa(gente, helper.absolutePos(MEIO), Direction.UP);
        ItemStack vela = gente.getMainHandItem();
        helper.assertBlockPresent(Blocks.AIR, MEIO);
        if (WardingCandleItem.searching(vela) != Blocks.GOLD_BLOCK) {
            helper.fail("devia procurar ouro");
            return;
        }
        if (WardingCandleItem.flame(vela) != WardingCandleItem.GREEN) helper.fail("e começar de chama verde");
        if (!vela.getHoverName().getString().contains("(")) helper.fail("e o nome diz o que ela procura");
        helper.succeed();
    }

    /** Vermelha perto, azul longe, verde sem nada; e um andar acima ou abaixo ainda conta. */
    @GameTest(maxTicks = 20)
    public void theFlameSaysHowFar(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack vela = new ItemStack(ArcanaItems.WARDING_CANDLE);
        // um bloco que nenhuma outra prova põe, para a vizinhança não atrapalhar
        Block procura = Blocks.REINFORCED_DEEPSLATE;
        WardingCandleItem.tune(vela, procura);
        BlockPos meio = helper.absolutePos(MEIO);

        WardingCandleItem.search(level, vela, meio, procura);
        if (WardingCandleItem.flame(vela) != WardingCandleItem.GREEN) {
            helper.fail("sem nada perto, verde");
            return;
        }
        level.setBlockAndUpdate(meio.offset(8, 1, 0), procura.defaultBlockState());
        WardingCandleItem.search(level, vela, meio, procura);
        if (WardingCandleItem.flame(vela) != WardingCandleItem.BLUE) {
            helper.fail("a oito blocos e um andar acima, azul");
            return;
        }
        level.setBlockAndUpdate(meio.offset(-3, -1, 4), procura.defaultBlockState());
        WardingCandleItem.search(level, vela, meio, procura);
        if (WardingCandleItem.flame(vela) != WardingCandleItem.RED) {
            helper.fail("a quatro blocos, vermelha");
            return;
        }
        level.setBlockAndUpdate(meio.offset(8, 1, 0), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(meio.offset(-3, -1, 4), Blocks.AIR.defaultBlockState());
        helper.succeed();
    }

    /** A vela nova vai para o chão e acende; quebrada, devolve uma vela nova. */
    @GameTest(maxTicks = 20)
    public void aNewCandleGoesDownAndComesBackNew(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer gente = comVela(helper, GameType.SURVIVAL);
        gente.getMainHandItem().setDamageValue(5000);
        helper.setBlock(MEIO, Blocks.STONE);

        usa(gente, helper.absolutePos(MEIO), Direction.UP);
        helper.assertBlockPresent(ArcanaBlocks.WARDING_CANDLE, MEIO.above());
        if (!gente.getMainHandItem().isEmpty()) helper.fail("e sai da mão");

        BlockPos casa = helper.absolutePos(MEIO.above());
        var feitio = level.getBlockState(casa);
        if (feitio.getLightEmission() != 14) helper.fail("luz catorze");
        var caiu = Block.getDrops(feitio, level, casa, null, null, ItemStack.EMPTY);
        if (caiu.size() != 1 || !caiu.getFirst().is(ArcanaItems.WARDING_CANDLE) || caiu.getFirst().getDamageValue() != 0) {
            helper.fail("quebrada, devolve uma vela inteira: deu " + caiu);
        }
        helper.succeed();
    }

    /** Uma vela sintonizada não vai para o chão. */
    @GameTest(maxTicks = 20)
    public void aTunedCandleWontGoDown(GameTestHelper helper) {
        // o jogador de mentira do servidor não tem conexão, e o recado de recusa quebraria nele
        var gente = helper.makeMockPlayer(GameType.SURVIVAL);
        gente.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArcanaItems.WARDING_CANDLE));
        WardingCandleItem.tune(gente.getMainHandItem(), Blocks.IRON_ORE);
        helper.setBlock(MEIO, Blocks.STONE);

        BlockPos chão = helper.absolutePos(MEIO);
        gente.getMainHandItem().useOn(new UseOnContext(gente, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(chão), Direction.UP, chão, false)));
        helper.assertBlockPresent(Blocks.AIR, MEIO.above());
        if (gente.getMainHandItem().isEmpty()) helper.fail("e fica na mão");
        helper.succeed();
    }

    /** Na mão ela gasta uma batida por batida, e acaba; no criativo não gasta. */
    @GameTest(maxTicks = 20)
    public void theCandleBurnsWhileHeld(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer gente = comVela(helper, GameType.SURVIVAL);
        ItemStack vela = gente.getMainHandItem();

        for (int i = 0; i < 10; i++) vela.inventoryTick(level, gente, EquipmentSlot.MAINHAND);
        if (vela.getDamageValue() != 10) {
            helper.fail("dez batidas na mão, dez de gasto: deu " + vela.getDamageValue());
            return;
        }
        vela.setDamageValue(WardingCandleItem.DURATION - 1);
        vela.inventoryTick(level, gente, EquipmentSlot.MAINHAND);
        if (!vela.isEmpty()) {
            helper.fail("no fim das dezoito mil, ela acaba");
            return;
        }

        ServerPlayer criativo = comVela(helper, GameType.CREATIVE);
        ItemStack outra = criativo.getMainHandItem();
        outra.inventoryTick(level, criativo, EquipmentSlot.MAINHAND);
        if (outra.getDamageValue() != 0) helper.fail("no criativo não gasta");
        helper.succeed();
    }

    /** Com a vela na mão, uma luz anda junto; largando a vela, a luz se apaga. */
    @GameTest(maxTicks = 20)
    public void theCandleLightsTheWay(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer gente = comVela(helper, GameType.SURVIVAL);
        BlockPos onde = helper.absolutePos(MEIO);
        gente.snapTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 0.0f, 0.0f);
        gente.tickCount = 0;

        ArcanaEffects.tick(level, gente);
        BlockPos cabeça = BlockPos.containing(gente.getX(), gente.getEyeY(), gente.getZ());
        if (!level.getBlockState(cabeça).is(Blocks.LIGHT)) {
            helper.fail("com a vela na mão, uma luz na altura da cabeça");
            return;
        }
        gente.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        ArcanaEffects.tick(level, gente);
        if (level.getBlockState(cabeça).is(Blocks.LIGHT)) helper.fail("e sem ela, a luz se apaga");
        helper.succeed();
    }

    /** O componente sobrevive: a vela sintonizada guarda o bloco. */
    @GameTest(maxTicks = 20)
    public void theTunedBlockIsKept(GameTestHelper helper) {
        ItemStack vela = new ItemStack(ArcanaItems.WARDING_CANDLE);
        WardingCandleItem.tune(vela, Blocks.DIAMOND_ORE);
        ItemStack cópia = vela.copy();
        if (cópia.get(ArcanaComponents.CANDLE_SEARCH) != Blocks.DIAMOND_ORE) helper.fail("a cópia guarda o bloco");
        helper.succeed();
    }
}
