package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.machine.EssenceRefinerBlockEntity;
import net.thaumcraft.arcana.machine.EssenceRefinerRecipes;
import net.thaumcraft.arcana.machine.ObeliskFuel;
import net.thaumcraft.arcana.machine.WitchwoodSaplingBlock;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.world.WitchwoodTrees;

import java.util.List;

/**
 * A outra metade do Ars Magica 2, primeira fatia: a <b>madeira-de-bruxa</b>, o <b>Etherium Líquido</b> e o
 * <b>Refinador de Essência</b>.
 *
 * <p>O Refinador faz as essências com Etherium e sem mais nada; a muda só cresce com poças de Etherium por
 * baixo; as árvores ficam de pé; e cada flor nasce no chão dela.
 */
public class ArcanaRefinerGameTest {
    /** As árvores crescem bem acima da área do teste, para não cair em cima dos vizinhos. */
    private static final int SKY = 120;

    private static ItemStack ash() {
        return new ItemStack(ArcanaItems.MATERIALS.get("arcane_ash"));
    }

    private static void cross(EssenceRefinerBlockEntity refinador, ItemStack... cinco) {
        for (int i = 0; i < cinco.length; i++) refinador.setItem(EssenceRefinerBlockEntity.SLOT_GRID_FIRST + i, cinco[i]);
    }

    /** <b>As treze essências, o cristal, o balde e o Refinador estão lá</b>, e os materiais continuam nove. */
    @GameTest(maxTicks = 20)
    public void theNewThingsAreRegistered(GameTestHelper helper) {
        if (ArcanaItems.ESSENCES.size() != 13) {
            helper.fail("o ItemEssence tem treze metadados: contei " + ArcanaItems.ESSENCES.size());
            return;
        }
        if (ArcanaItems.MATERIALS.size() != 9) {
            helper.fail("as essências não são materiais: os materiais deviam continuar nove");
            return;
        }
        if (ArcanaItems.DEFICIT_CRYSTAL == null || ArcanaItems.BUCKET_LIQUID_ETHERIUM == null) {
            helper.fail("o Cristal de Défice e o balde deviam existir");
            return;
        }
        if (EssenceRefinerRecipes.all().size() != 25) {
            helper.fail("o original tem vinte e cinco receitas no Refinador: contei " + EssenceRefinerRecipes.all().size());
            return;
        }
        helper.succeed();
    }

    /** <b>A posição conta</b>: a mesma cruz noutra ordem não é receita, e a espelhada é. */
    @GameTest(maxTicks = 20)
    public void theCrossIsPositional(GameTestHelper helper) {
        ItemStack pena = new ItemStack(Items.FEATHER);
        ItemStack tarma = new ItemStack(ArcanaBlocks.TARMA_ROOT);
        ItemStack ar = EssenceRefinerRecipes.result(List.of(pena, tarma, ash(), tarma, pena));
        if (!ar.is(ArcanaItems.ESSENCES.get("air_essence"))) {
            helper.fail("penas em cima e em baixo, tarma dos lados, cinza no meio: Essência do Ar");
            return;
        }
        if (!EssenceRefinerRecipes.result(List.of(tarma, pena, ash(), pena, tarma)).is(ArcanaItems.ESSENCES.get("air_essence"))) {
            helper.fail("a espelhada também é Essência do Ar");
            return;
        }
        if (!EssenceRefinerRecipes.result(List.of(pena, pena, ash(), tarma, tarma)).isEmpty()) {
            helper.fail("as mesmas coisas fora do lugar não são receita");
            return;
        }
        if (!EssenceRefinerRecipes.result(List.of(pena, tarma, ItemStack.EMPTY, tarma, pena)).isEmpty()) {
            helper.fail("sem nada no meio não há receita");
            return;
        }
        ItemStack pura = EssenceRefinerRecipes.result(List.of(
                new ItemStack(ArcanaItems.ESSENCES.get("high_essence_core")),
                new ItemStack(ArcanaItems.ESSENCES.get("life_essence")),
                new ItemStack(Items.DIAMOND),
                new ItemStack(ArcanaItems.ESSENCES.get("ender_essence")),
                new ItemStack(ArcanaItems.ESSENCES.get("base_essence_core"))));
        if (!pura.is(ArcanaItems.ESSENCES.get("pure_essence")) || pura.getCount() != 1) {
            helper.fail("os dois núcleos, vida, ender e um diamante fazem uma Essência Pura");
            return;
        }
        helper.succeed();
    }

    /**
     * <b>O Refinador refina com Etherium</b>: quatrocentas batidas, uma peça na saída, uma a menos em cada casa.
     *
     * <p>A energia entra à mão, que é o que a Chave de Cristal faria.
     */
    @GameTest(maxTicks = 460)
    public void theRefinerRefinesWithEtherium(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relativo = new BlockPos(2, 2, 2);
        BlockPos onde = helper.absolutePos(relativo);
        helper.setBlock(relativo, ArcanaBlocks.ESSENCE_REFINER);
        EssenceRefinerBlockEntity refinador = helper.getBlockEntity(relativo, EssenceRefinerBlockEntity.class);
        ItemStack duas = ash().copyWithCount(2);
        cross(refinador, duas.copy(), duas.copy(), duas.copy(), duas.copy(), duas.copy());

        helper.succeedWhen(() -> {
            PowerNodes.of(level).setPower(onde, refinador, PowerType.NEUTRAL, EssenceRefinerBlockEntity.CAPACITY);
            helper.assertTrue(refinador.getItem(EssenceRefinerBlockEntity.SLOT_OUTPUT)
                    .is(ArcanaItems.ESSENCES.get("arcane_essence")), "cinco cinzas deviam ter virado Essência Arcana");
            for (int i = 0; i < EssenceRefinerRecipes.SIZE; i++) {
                helper.assertTrue(refinador.getItem(i).getCount() == 1, "gasta-se uma de cada casa, e só uma");
            }
            helper.assertTrue(refinador.getBlockState().getValue(net.thaumcraft.arcana.machine.EssenceRefinerBlock.LIT),
                    "com cinza para outra, a frente continua acesa");
        });
    }

    /** <b>Sem Etherium a refinação espera onde está</b>, com a frente acesa. */
    @GameTest(maxTicks = 60)
    public void withoutEtheriumItWaits(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.ESSENCE_REFINER);
        EssenceRefinerBlockEntity refinador = helper.getBlockEntity(relativo, EssenceRefinerBlockEntity.class);
        cross(refinador, ash(), ash(), ash(), ash(), ash());

        helper.runAfterDelay(40, () -> {
            if (refinador.remaining() != EssenceRefinerBlockEntity.REFINE_TIME) {
                helper.fail("sem Etherium a contagem não anda: falta " + refinador.remaining());
                return;
            }
            if (!refinador.getItem(EssenceRefinerBlockEntity.SLOT_OUTPUT).isEmpty()) {
                helper.fail("sem Etherium não sai nada");
                return;
            }
            if (!refinador.getBlockState().getValue(net.thaumcraft.arcana.machine.EssenceRefinerBlock.LIT)) {
                helper.fail("a frente acende enquanto há refinação, mesmo parada");
                return;
            }
            // e tirando uma peça da cruz, volta ao início
            refinador.setItem(EssenceRefinerRecipes.TOP, ItemStack.EMPTY);
            helper.runAfterDelay(2, () -> {
                if (refinador.remaining() != 0) {
                    helper.fail("sem receita na cruz a refinação acaba");
                    return;
                }
                helper.succeed();
            });
        });
    }

    /** <b>O balde de água deixa o balde</b>, como na bancada. */
    @GameTest(maxTicks = 460)
    public void theWaterBucketLeavesTheBucket(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relativo = new BlockPos(2, 2, 2);
        BlockPos onde = helper.absolutePos(relativo);
        helper.setBlock(relativo, ArcanaBlocks.ESSENCE_REFINER);
        EssenceRefinerBlockEntity refinador = helper.getBlockEntity(relativo, EssenceRefinerBlockEntity.class);
        ItemStack flor = new ItemStack(ArcanaBlocks.WAKEBLOOM);
        cross(refinador, flor.copy(), new ItemStack(Items.WATER_BUCKET), ash(), new ItemStack(Items.WATER_BUCKET), flor.copy());

        helper.succeedWhen(() -> {
            PowerNodes.of(level).setPower(onde, refinador, PowerType.DARK, EssenceRefinerBlockEntity.CAPACITY);
            helper.assertTrue(refinador.getItem(EssenceRefinerBlockEntity.SLOT_OUTPUT)
                    .is(ArcanaItems.ESSENCES.get("water_essence")), "devia ter saído Essência da Água");
            helper.assertTrue(refinador.getItem(EssenceRefinerRecipes.LEFT).is(Items.BUCKET)
                    && refinador.getItem(EssenceRefinerRecipes.RIGHT).is(Items.BUCKET), "os baldes ficam, vazios");
        });
    }

    /** <b>Ele só bebe Neutro e Trevas</b>, e nada entra por fora: só a saída se tira. */
    @GameTest(maxTicks = 20)
    public void itDrinksNeutralAndDarkAndTakesNothingFromOutside(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.ESSENCE_REFINER);
        EssenceRefinerBlockEntity refinador = helper.getBlockEntity(relativo, EssenceRefinerBlockEntity.class);
        List<PowerType> bebe = List.of(refinador.validPowerTypes());
        if (bebe.size() != 2 || !bebe.contains(PowerType.NEUTRAL) || !bebe.contains(PowerType.DARK)) {
            helper.fail("o Refinador bebe Neutro e Trevas, e só: " + bebe);
            return;
        }
        for (int i = 0; i < EssenceRefinerBlockEntity.SIZE; i++) {
            if (refinador.canPlaceItem(i, ash())) {
                helper.fail("nada entra por fora, nem na casa " + i);
                return;
            }
            boolean sai = refinador.canTakeItem(new SimpleContainer(1), i, ash());
            if (sai != (i == EssenceRefinerBlockEntity.SLOT_OUTPUT)) {
                helper.fail("só a saída se tira por fora: a casa " + i + " respondeu " + sai);
                return;
            }
        }
        helper.succeed();
    }

    /** <b>O balde de Etherium Líquido queima duas mil batidas</b> no Obelisco, e devolve o balde. */
    @GameTest(maxTicks = 20)
    public void theBucketFuelsTheObelisk(GameTestHelper helper) {
        ItemStack balde = new ItemStack(ArcanaItems.BUCKET_LIQUID_ETHERIUM);
        if (ObeliskFuel.burnTime(balde) != ObeliskFuel.ESSENCE_BUCKET) {
            helper.fail("o balde vale duas mil batidas: deu " + ObeliskFuel.burnTime(balde));
            return;
        }
        var resto = balde.getItem().getCraftingRemainder();
        if (resto == null || !resto.create().is(Items.BUCKET)) {
            helper.fail("o balde volta vazio");
            return;
        }
        helper.succeed();
    }

    /** <b>A muda não cresce sem Etherium</b>, e com oito poças à volta do pé cresce em duas voltas. */
    @GameTest(maxTicks = 20)
    public void theSaplingDrinksEtherium(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1)).above(SKY);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) level.setBlock(base.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 3);
        }
        level.setBlock(base.below(), Blocks.DIRT.defaultBlockState(), 3);
        WitchwoodSaplingBlock muda = (WitchwoodSaplingBlock) ArcanaBlocks.WITCHWOOD_SAPLING;
        level.setBlock(base, muda.defaultBlockState(), 3);

        for (int i = 0; i < 5; i++) muda.advance(level, base, level.getBlockState(base), level.getRandom());
        BlockState seca = level.getBlockState(base);
        if (!seca.is(muda) || seca.getValue(WitchwoodSaplingBlock.GROWTH) != 0) {
            helper.fail("sem Etherium por baixo a muda não anda");
            return;
        }

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x != 0 || z != 0) level.setBlock(base.offset(x, -1, z), ArcanaBlocks.LIQUID_ETHERIUM.defaultBlockState(), 2);
            }
        }
        if (WitchwoodSaplingBlock.pools(level, base) != 8) {
            helper.fail("oito poças à volta do pé: contei " + WitchwoodSaplingBlock.pools(level, base));
            return;
        }
        muda.advance(level, base, level.getBlockState(base), level.getRandom());
        if (!level.getBlockState(base).is(muda) || level.getBlockState(base).getValue(WitchwoodSaplingBlock.GROWTH) != 8) {
            helper.fail("uma volta com oito poças leva-a a oito");
            return;
        }
        // a árvore grande pode não caber à primeira; a muda volta cheia e tenta outra vez
        for (int i = 0; i < 20 && level.getBlockState(base).is(muda); i++) {
            muda.advance(level, base, level.getBlockState(base), level.getRandom());
        }
        if (!level.getBlockState(base).is(ArcanaBlocks.WITCHWOOD_LOG)) {
            helper.fail("passada a conta dos dezesseis, a muda devia ter virado árvore");
            return;
        }
        helper.succeed();
    }

    @GameTest
    public void theHugeTreeStandsUp(GameTestHelper helper) {
        this.tree(helper, true, 3, 20);
    }

    @GameTest
    public void theSmallTreeStandsUp(GameTestHelper helper) {
        this.tree(helper, false, 4, 15);
    }

    private void tree(GameTestHelper helper, boolean grande, int minLogs, int minLeaves) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1)).above(SKY);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) level.setBlock(base.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        }
        boolean cresceu = false;
        for (int i = 0; i < 20 && !cresceu; i++) {
            cresceu = grande ? WitchwoodTrees.huge(level, level.getRandom(), base)
                    : WitchwoodTrees.small(level, level.getRandom(), base);
        }
        if (!cresceu) {
            helper.fail("a árvore devia caber com o céu livre em cima");
            return;
        }
        int toras = 0, folhas = 0, soltas = 0;
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-16, -2, -16), base.offset(16, 40, 16))) {
            BlockState aí = level.getBlockState(pos);
            if (aí.is(ArcanaBlocks.WITCHWOOD_LOG)) toras++;
            if (aí.is(ArcanaBlocks.WITCHWOOD_LEAVES)) {
                folhas++;
                if (aí.getValue(LeavesBlock.DISTANCE) >= LeavesBlock.DECAY_DISTANCE && !aí.getValue(LeavesBlock.PERSISTENT)) soltas++;
            }
        }
        if (toras < minLogs) helper.fail("tronco pequeno demais: " + toras + " toras");
        if (folhas < minLeaves) helper.fail("copa rala demais: " + folhas + " folhas");
        if (soltas > 0) helper.fail(soltas + " de " + folhas + " folhas acham que estão soltas");
        helper.succeed();
    }

    /** <b>Cada flor no chão dela</b>: a Raiz de Tarma na pedra, a Wakebloom na água parada, o Aum na relva. */
    @GameTest(maxTicks = 20)
    public void theFlowersKnowTheirGround(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pedra = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos terra = helper.absolutePos(new BlockPos(3, 1, 1));
        BlockPos água = helper.absolutePos(new BlockPos(1, 1, 3));
        level.setBlock(pedra, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(terra, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        level.setBlock(água, Blocks.WATER.defaultBlockState(), 3);

        record Caso(Block flor, BlockPos chão, boolean vive) {
        }
        for (Caso caso : List.of(
                new Caso(ArcanaBlocks.TARMA_ROOT, pedra, true),
                new Caso(ArcanaBlocks.TARMA_ROOT, terra, false),
                new Caso(ArcanaBlocks.WAKEBLOOM, água, true),
                new Caso(ArcanaBlocks.WAKEBLOOM, terra, false),
                new Caso(ArcanaBlocks.AUM, terra, true),
                new Caso(ArcanaBlocks.AUM, água, false))) {
            boolean vive = caso.flor().defaultBlockState().canSurvive(level, caso.chão().above());
            if (vive != caso.vive()) {
                helper.fail(caso.flor().getName().getString() + " em " + level.getBlockState(caso.chão()).getBlock().getName().getString()
                        + (caso.vive() ? " devia viver" : " não devia viver"));
                return;
            }
        }
        helper.succeed();
    }
}
