package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlaceOnFluidBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.api.aspects.Aspects;
import net.thaumcraft.api.aspects.ObjectAspects;
import net.thaumcraft.occulta.OccultaBlocks;
import net.thaumcraft.occulta.OccultaCrops;
import net.thaumcraft.occulta.OccultaGrassSeeds;
import net.thaumcraft.occulta.OccultaItems;
import net.thaumcraft.occulta.WitchCropBlock;

import java.util.List;

/**
 * As oito plantas do ofício: quantas idades têm, onde pegam, o que cai delas e o que a farinha de osso lhes faz.
 */
public class OccultaCropsGameTest {
    /** As oito, com as idades que o {@code WitcheryBlocks} lhes dá. */
    private static final List<Block> AS_OITO = List.of(
            OccultaBlocks.BELLADONNA, OccultaBlocks.MANDRAKE, OccultaBlocks.WATER_ARTICHOKE,
            OccultaBlocks.SNOWBELL, OccultaBlocks.WORMWOOD, OccultaBlocks.MINDRAKE,
            OccultaBlocks.WOLFSBANE, OccultaBlocks.GARLIC);

    @GameTest
    public void theEightPlantsHaveTheirAges(GameTestHelper helper) {
        for (Block planta : AS_OITO) {
            if (!(planta instanceof WitchCropBlock crop)) {
                helper.fail(planta + " devia ser planta do ofício");
                return;
            }
            int idades = crop.getMaxAge();
            int esperado = planta == OccultaBlocks.WOLFSBANE ? 7 : planta == OccultaBlocks.GARLIC ? 5 : 4;
            if (idades != esperado) helper.fail(planta + " devia ter " + esperado + " idades; tem " + idades);
            // e a idade tem de ir de zero ao fim, sem buraco
            BlockState feita = crop.getStateForAge(idades);
            if (crop.getAge(feita) != idades) helper.fail(planta + " não guarda a última idade");
        }
        helper.succeed();
    }

    /** Cada semente planta a sua planta, e a da alcachofra é a única que se usa sobre a água. */
    @GameTest
    public void eachSeedPlantsItsOwnCrop(GameTestHelper helper) {
        confereSemente(helper, OccultaItems.BELLADONNA_SEEDS, OccultaBlocks.BELLADONNA);
        confereSemente(helper, OccultaItems.MANDRAKE_SEEDS, OccultaBlocks.MANDRAKE);
        confereSemente(helper, OccultaItems.WATER_ARTICHOKE_SEEDS, OccultaBlocks.WATER_ARTICHOKE);
        confereSemente(helper, OccultaItems.SNOWBELL_SEEDS, OccultaBlocks.SNOWBELL);
        confereSemente(helper, OccultaItems.WORMWOOD_SEEDS, OccultaBlocks.WORMWOOD);
        confereSemente(helper, OccultaItems.MINDRAKE_BULB, OccultaBlocks.MINDRAKE);
        confereSemente(helper, OccultaItems.WOLFSBANE_SEEDS, OccultaBlocks.WOLFSBANE);
        confereSemente(helper, OccultaItems.GARLIC, OccultaBlocks.GARLIC);
        if (!(OccultaItems.WATER_ARTICHOKE_SEEDS instanceof PlaceOnFluidBlockItem)) {
            helper.fail("a semente da alcachofra tem de poder ser usada sobre a água");
        }
        helper.succeed();
    }

    /** Terra arada serve a sete delas; a alcachofra quer água, e pedra não serve a nenhuma. */
    @GameTest
    public void theyOnlyTakeInTheirOwnGround(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 3, 1);
        BlockPos chão = onde.below();
        for (Block planta : AS_OITO) {
            boolean água = planta == OccultaBlocks.WATER_ARTICHOKE;

            helper.setBlock(chão, Blocks.FARMLAND);
            boolean naTerra = planta.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(onde));
            if (naTerra == água) helper.fail(planta + (água ? " não devia pegar em terra arada" : " devia pegar em terra arada"));

            helper.setBlock(chão, Blocks.WATER);
            boolean naÁgua = planta.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(onde));
            if (naÁgua != água) helper.fail(planta + (água ? " devia pegar sobre a água" : " não devia pegar sobre a água"));

            helper.setBlock(chão, Blocks.STONE);
            if (planta.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(onde))) {
                helper.fail(planta + " não devia pegar em pedra");
            }
        }
        // e a grama e a terra servem, que é mais largo que o do trigo
        helper.setBlock(chão, Blocks.GRASS_BLOCK);
        if (!OccultaBlocks.BELLADONNA.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(onde))) {
            helper.fail("a beladona devia pegar em grama, como no original");
        }
        helper.succeed();
    }

    /**
     * Planta nenhuma serve de chão a outra — e a losna só se sustenta sobre si mesma, que é o que ela faz ao
     * empilhar-se. É o aperto pedido, e é desvio do original, que aceitava planta em cima de planta.
     */
    @GameTest
    public void noPlantStandsOnAnother(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 3, 1);
        BlockPos chão = onde.below();
        for (Block debaixo : AS_OITO) {
            helper.setBlock(chão, debaixo);
            for (Block emCima : AS_OITO) {
                boolean pega = emCima.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(onde));
                boolean vale = emCima == OccultaBlocks.WORMWOOD && debaixo == OccultaBlocks.WORMWOOD;
                if (pega != vale) {
                    helper.fail(vale ? "a losna sustenta a losna que subiu dela"
                            : emCima + " não devia pegar sobre " + debaixo);
                }
            }
        }
        helper.setBlock(chão, Blocks.AIR);
        helper.setBlock(onde, Blocks.AIR);
        helper.succeed();
    }

    /** E a semente recusa o clique sobre planta, mesmo sobre a losna, que só se empilha sozinha. */
    @GameTest
    public void noSeedIsSownOnAPlant(GameTestHelper helper) {
        BlockPos chão = new BlockPos(1, 2, 1);
        BlockPos onde = chão.above();
        helper.setBlock(chão.below(), Blocks.FARMLAND);
        helper.setBlock(chão, OccultaBlocks.WORMWOOD);

        var quemPlanta = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        quemPlanta.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.item.ItemStack(OccultaItems.WORMWOOD_SEEDS));
        helper.useBlock(chão, quemPlanta, new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(chão)),
                net.minecraft.core.Direction.UP, helper.absolutePos(chão), false));
        if (!helper.getLevel().getBlockState(helper.absolutePos(onde)).isAir()) {
            helper.fail("não se semeia em cima de planta, nem a losna sobre losna");
        }

        // e o mesmo clique, em terra arada, planta: é o que mostra que a prova de cima não passou à toa
        helper.setBlock(chão, Blocks.AIR);
        helper.setBlock(chão.below(), Blocks.FARMLAND);
        helper.useBlock(chão.below(), quemPlanta, new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(chão.below())),
                net.minecraft.core.Direction.UP, helper.absolutePos(chão.below()), false));
        if (!helper.getLevel().getBlockState(helper.absolutePos(chão)).is(OccultaBlocks.WORMWOOD)) {
            helper.fail("em terra arada a mesma semente devia plantar");
        }

        helper.setBlock(chão, Blocks.AIR);
        helper.succeed();
    }

    /** Planta verde larga uma semente e mais nada. */
    @GameTest
    public void anUnripePlantOnlyGivesBackItsSeed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Block planta : AS_OITO) {
            WitchCropBlock crop = (WitchCropBlock) planta;
            List<ItemStack> caiu = OccultaCrops.drops(planta, crop.getStateForAge(0), level, level.getRandom(), 0);
            if (caiu.size() != 1 || !caiu.get(0).is(crop.getBaseSeedId().asItem())) {
                helper.fail(planta + " verde devia largar uma semente só; largou " + caiu);
            }
        }
        helper.succeed();
    }

    /**
     * Planta feita larga a colheita e, em média, uma semente e meia — três tentativas de oito em quinze.
     */
    @GameTest
    public void aRipePlantGivesItsHarvestAndSomeSeeds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WitchCropBlock beladona = (WitchCropBlock) OccultaBlocks.BELLADONNA;
        BlockState feita = beladona.getStateForAge(beladona.getMaxAge());
        int voltas = 400;
        int sementes = 0;
        for (int volta = 0; volta < voltas; volta++) {
            List<ItemStack> caiu = OccultaCrops.drops(OccultaBlocks.BELLADONNA, feita, level, level.getRandom(), 0);
            long flores = caiu.stream().filter(is -> is.is(OccultaItems.BELLADONNA_FLOWER)).count();
            if (flores != 1) {
                helper.fail("a beladona feita devia largar uma flor; largou " + flores);
                return;
            }
            sementes += caiu.stream().filter(is -> is.is(OccultaItems.BELLADONNA_SEEDS)).count();
        }
        double média = sementes / (double) voltas;
        double conta = OccultaCrops.SEED_TRIES * OccultaCrops.SEED_CHANCE / 15.0;
        if (Math.abs(média - conta) > 0.3) {
            helper.fail("devia dar perto de " + conta + " sementes por colheita; deu " + média);
        }
        // e a fortuna acrescenta tentativas
        int comFortuna = 0;
        for (int volta = 0; volta < voltas; volta++) {
            comFortuna += OccultaCrops.drops(OccultaBlocks.BELLADONNA, feita, level, level.getRandom(), 3).stream()
                    .filter(is -> is.is(OccultaItems.BELLADONNA_SEEDS)).count();
        }
        if (comFortuna <= sementes) helper.fail("a fortuna devia render mais sementes");
        helper.succeed();
    }

    /** A campainha-de-neve dá bola de neve, e a Agulha de Gelo numa colheita de cada cinco. */
    @GameTest
    public void theSnowbellSometimesGivesAnIcyNeedle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WitchCropBlock campainha = (WitchCropBlock) OccultaBlocks.SNOWBELL;
        BlockState feita = campainha.getStateForAge(campainha.getMaxAge());
        int voltas = 600;
        int agulhas = 0;
        for (int volta = 0; volta < voltas; volta++) {
            List<ItemStack> caiu = OccultaCrops.drops(OccultaBlocks.SNOWBELL, feita, level, level.getRandom(), 0);
            if (caiu.stream().noneMatch(is -> is.is(Items.SNOWBALL))) {
                helper.fail("a campainha-de-neve devia largar bola de neve; largou " + caiu);
                return;
            }
            agulhas += caiu.stream().filter(is -> is.is(OccultaItems.ICY_NEEDLE)).count();
        }
        double parte = agulhas / (double) voltas;
        if (Math.abs(parte - OccultaCrops.ICY_NEEDLE) > 0.08) {
            helper.fail("a agulha devia sair em " + OccultaCrops.ICY_NEEDLE + " das colheitas; saiu em " + parte);
        }
        helper.succeed();
    }

    /** A mindrake dá um bulbo sempre, e o segundo uma vez em quatro; e não dá semente de outra coisa. */
    @GameTest
    public void theMinedrakeGivesBulbs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WitchCropBlock mindrake = (WitchCropBlock) OccultaBlocks.MINDRAKE;
        BlockState feita = mindrake.getStateForAge(mindrake.getMaxAge());
        int voltas = 600;
        int bulbos = 0;
        for (int volta = 0; volta < voltas; volta++) {
            List<ItemStack> caiu = OccultaCrops.drops(OccultaBlocks.MINDRAKE, feita, level, level.getRandom(), 0);
            if (caiu.isEmpty() || caiu.size() > 2) {
                helper.fail("a mindrake devia largar um bulbo ou dois; largou " + caiu);
                return;
            }
            for (ItemStack is : caiu) {
                if (!is.is(OccultaItems.MINDRAKE_BULB)) {
                    helper.fail("a mindrake só larga bulbo; largou " + is);
                    return;
                }
            }
            bulbos += caiu.size();
        }
        double média = bulbos / (double) voltas;
        double conta = 1.0 + 1.0 / OccultaCrops.MINDRAKE_AGAIN;
        if (Math.abs(média - conta) > 0.15) {
            helper.fail("devia dar perto de " + conta + " bulbos por colheita; deu " + média);
        }
        helper.succeed();
    }

    /**
     * A mandrágora foge de quem a arranca fora de hora: de dia quase sempre, de noite quase nunca.
     *
     * <p>A conta olha a hora que o mundo de prova tem, seja ela qual for, e confere a chance dessa hora.
     */
    @GameTest
    public void theMandrakeEscapesByDay(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WitchCropBlock mandrágora = (WitchCropBlock) OccultaBlocks.MANDRAKE;
        BlockState feita = mandrágora.getStateForAge(mandrágora.getMaxAge());
        int voltas = 500;
        int fugiu = 0;
        for (int volta = 0; volta < voltas; volta++) {
            if (OccultaCrops.drops(OccultaBlocks.MANDRAKE, feita, level, level.getRandom(), 0).isEmpty()) fugiu++;
        }
        double parte = fugiu / (double) voltas;
        double conta = level.isBrightOutside() ? OccultaCrops.ESCAPE_BY_DAY : OccultaCrops.ESCAPE_BY_NIGHT;
        if (Math.abs(parte - conta) > 0.1) {
            helper.fail("de " + (level.isBrightOutside() ? "dia" : "noite") + " a mandrágora devia fugir em "
                    + conta + " das vezes; fugiu em " + parte);
        }
        // e nenhuma das outras foge
        RandomSource sorte = level.getRandom();
        for (Block planta : AS_OITO) {
            if (planta == OccultaBlocks.MANDRAKE) continue;
            if (OccultaCrops.escapa(planta, level, sorte)) helper.fail(planta + " não foge de quem a colhe");
        }
        helper.succeed();
    }

    /** A farinha de osso adianta duas ou mais idades na beladona, e uma só na mindrake e na acônito. */
    @GameTest
    public void bonemealHelpsSomeMoreThanOthers(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 3, 1);
        helper.setBlock(onde.below(), Blocks.FARMLAND);
        for (Block planta : List.of(OccultaBlocks.BELLADONNA, OccultaBlocks.MINDRAKE, OccultaBlocks.WOLFSBANE)) {
            WitchCropBlock crop = (WitchCropBlock) planta;
            boolean devagar = planta != OccultaBlocks.BELLADONNA;
            for (int volta = 0; volta < 20; volta++) {
                BlockPos absoluto = helper.absolutePos(onde);
                helper.getLevel().setBlockAndUpdate(absoluto, crop.getStateForAge(0));
                crop.performBonemeal(helper.getLevel(), helper.getLevel().getRandom(), absoluto,
                        helper.getLevel().getBlockState(absoluto), net.minecraft.world.level.block.BonemealSource.INTERACTION);
                int idade = crop.getAge(helper.getLevel().getBlockState(absoluto));
                if (devagar && idade != 1) {
                    helper.fail(planta + " não aceita adiantar mais de uma idade; foi para " + idade);
                    return;
                }
                if (!devagar && idade < 2) {
                    helper.fail(planta + " devia adiantar duas idades ou mais; foi para " + idade);
                    return;
                }
            }
        }
        helper.succeed();
    }

    /** A losna feita sobe outra em cima dela; as outras não sobem. */
    @GameTest
    public void wormwoodStacksItself(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde.below(), Blocks.FARMLAND);
        WitchCropBlock losna = (WitchCropBlock) OccultaBlocks.WORMWOOD;
        BlockPos absoluto = helper.absolutePos(onde);
        level.setBlockAndUpdate(absoluto, losna.getStateForAge(losna.getMaxAge()));
        for (int volta = 0; volta < 20; volta++) {
            level.getBlockState(absoluto).randomTick(level, absoluto, level.getRandom());
        }
        if (!level.getBlockState(absoluto.above()).is(OccultaBlocks.WORMWOOD)) {
            helper.fail("a losna feita devia subir outra em cima dela");
            return;
        }
        // e a de cima não sobe mais nenhuma, porque já tem losna embaixo
        level.setBlockAndUpdate(absoluto.above(), losna.getStateForAge(losna.getMaxAge()));
        for (int volta = 0; volta < 20; volta++) {
            level.getBlockState(absoluto.above()).randomTick(level, absoluto.above(), level.getRandom());
        }
        if (level.getBlockState(absoluto.above(2)).is(OccultaBlocks.WORMWOOD)) {
            helper.fail("a losna não devia subir uma terceira");
        }
        helper.succeed();
    }

    /** Com luz, a planta cresce sozinha; a mindrake demora mais que as outras. */
    @GameTest
    public void theyGrowWithLight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos onde = new BlockPos(1, 3, 1);
        helper.setBlock(onde.below(), Blocks.FARMLAND);
        BlockPos absoluto = helper.absolutePos(onde);
        WitchCropBlock beladona = (WitchCropBlock) OccultaBlocks.BELLADONNA;
        level.setBlockAndUpdate(absoluto, beladona.getStateForAge(0));
        for (int volta = 0; volta < 400; volta++) {
            level.getBlockState(absoluto).randomTick(level, absoluto, level.getRandom());
        }
        if (beladona.getAge(level.getBlockState(absoluto)) == 0) {
            helper.fail("a beladona devia ter crescido em quatrocentas batidas do acaso");
        }
        helper.succeed();
    }

    /** E o thaumômetro tem o que ler nelas: os números do {@code ModHookThaumcraft4} do próprio Witchery. */
    @GameTest
    public void theHarvestsHaveTheirAspects(GameTestHelper helper) {
        var raiz = ObjectAspects.of(OccultaItems.MANDRAKE_ROOT);
        if (raiz.getAmount(Aspects.PLANT) != 2 || raiz.getAmount(Aspects.MAN) != 1
                || raiz.getAmount(Aspects.EARTH) != 1) {
            helper.fail("a raiz de mandrágora é herba 2, humanus 1 e terra 1; veio " + raiz);
        }
        var agulha = ObjectAspects.of(OccultaItems.ICY_NEEDLE);
        if (agulha.getAmount(Aspects.COLD) != 4) helper.fail("a agulha de gelo é gelum 4; veio " + agulha);
        var flor = ObjectAspects.of(OccultaItems.BELLADONNA_FLOWER);
        if (flor.getAmount(Aspects.POISON) != 4 || flor.getAmount(Aspects.DEATH) != 4) {
            helper.fail("a flor de beladona é venenum 4 e mortuus 4; veio " + flor);
        }
        var semente = ObjectAspects.of(OccultaItems.BELLADONNA_SEEDS);
        if (semente.getAmount(Aspects.PLANT) != 1 || semente.getAmount(Aspects.POISON) != 1) {
            helper.fail("a semente de beladona é herba 1 e venenum 1; veio " + semente);
        }
        // e a planta no chão, que não vira item nenhum
        var planta = ObjectAspects.ofBlock(OccultaBlocks.BELLADONNA);
        if (planta == null || planta.getAmount(Aspects.CROP) != 1) {
            helper.fail("a beladona plantada é messis 1 também; veio " + planta);
        }
        helper.succeed();
    }

    /** O mato larga as sementes do ofício, com os pesos do {@code addGrassSeed} do original. */
    @GameTest
    public void theGrassGivesTheFirstSeeds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var tabela = level.getServer().reloadableRegistries()
                .getLootTable(Blocks.SHORT_GRASS.getLootTable().orElseThrow());
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
                        helper.absoluteVec(net.minecraft.world.phys.Vec3.ZERO))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE,
                        Blocks.SHORT_GRASS.defaultBlockState())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL,
                        ItemStack.EMPTY)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK);
        int voltas = 4000;
        int sementes = 0;
        int mandrágoras = 0;
        for (int volta = 0; volta < voltas; volta++) {
            for (ItemStack caiu : tabela.getRandomItems(params, volta)) {
                if (caiu.is(OccultaItems.MANDRAKE_SEEDS)) mandrágoras++;
                if (OccultaItems.shown().contains(caiu.getItem())) sementes++;
            }
        }
        if (sementes == 0) helper.fail("o mato devia largar sementes do ofício");
        int pesos = OccultaGrassSeeds.WEIGHTS.values().stream().mapToInt(Integer::intValue).sum()
                + OccultaGrassSeeds.WHEAT_WEIGHT;
        double esperado = OccultaGrassSeeds.CHANCE * 5.0 / pesos;
        double saiu = mandrágoras / (double) voltas;
        if (Math.abs(saiu - esperado) > 0.015) {
            helper.fail("a mandrágora devia sair em " + esperado + " dos matos; saiu em " + saiu);
        }
        helper.succeed();
    }

    private static void confereSemente(GameTestHelper helper, net.minecraft.world.item.Item semente, Block planta) {
        if (!(semente instanceof BlockItem posta) || posta.getBlock() != planta) {
            helper.fail(semente + " devia plantar " + planta);
        }
    }
}
