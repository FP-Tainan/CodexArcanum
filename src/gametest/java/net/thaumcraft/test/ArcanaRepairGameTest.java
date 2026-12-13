package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.machine.ArcaneDeconstructorBlockEntity;
import net.thaumcraft.arcana.machine.ArcaneReconstructorBlockEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;

/**
 * As duas máquinas que fazem e desfazem: o <b>Reconstrutor</b> e o <b>Desconstrutor Arcanos</b>.
 */
public class ArcanaRepairGameTest {
    /**
     * <b>O Reconstrutor puxa a peça gasta e conserta-a, um ponto de cada vez.</b>
     *
     * <p>A energia entra à mão, que é o que uma fonte ligada faria.
     */
    @GameTest(maxTicks = 200)
    public void thereconstructorMendsOnePointAtATime(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relativo = new BlockPos(2, 2, 2);
        BlockPos onde = helper.absolutePos(relativo);
        helper.setBlock(relativo, ArcanaBlocks.ARCANE_RECONSTRUCTOR);
        ArcaneReconstructorBlockEntity máquina = helper.getBlockEntity(relativo, ArcaneReconstructorBlockEntity.class);

        ItemStack picareta = new ItemStack(Items.IRON_PICKAXE);
        picareta.setDamageValue(5);
        máquina.setItem(ArcaneReconstructorBlockEntity.SLOT_IN_FIRST, picareta);
        // três focos de carga levam o passo de vinte a cinco batidas
        for (int i = 0; i < 3; i++) {
            máquina.setItem(ArcaneReconstructorBlockEntity.SLOT_FOCUS_FIRST + i,
                    new ItemStack(ArcanaItems.FOCI.get("focus_charge")));
        }
        if (máquina.repairRate() != 5) {
            helper.fail("com três focos de carga o passo vai a cinco: deu " + máquina.repairRate());
            return;
        }

        helper.succeedWhen(() -> {
            PowerNodes.of(level).setPower(onde, máquina, PowerType.NEUTRAL, ArcaneReconstructorBlockEntity.CAPACITY);
            ItemStack saiu = máquina.getItem(ArcaneReconstructorBlockEntity.SLOT_OUT_FIRST);
            helper.assertTrue(!saiu.isEmpty() && saiu.is(Items.IRON_PICKAXE) && !saiu.isDamaged(),
                    "a picareta devia ter saído inteira na casa de saída");
        });
    }

    /** <b>Os focos mexem no passo e no preço</b>, e o de Mana desconta cada vez menos. */
    @GameTest(maxTicks = 20)
    public void thefociChangeTheRateAndThePrice(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.ARCANE_RECONSTRUCTOR);
        ArcaneReconstructorBlockEntity máquina = helper.getBlockEntity(relativo, ArcaneReconstructorBlockEntity.class);

        if (máquina.repairRate() != ArcaneReconstructorBlockEntity.REPAIR_RATE
                || máquina.repairCost() != ArcaneReconstructorBlockEntity.REPAIR_COST) {
            helper.fail("pelado, o passo é de vinte e o preço de 250");
            return;
        }
        // o original desconta 100, depois 50, depois 25: 250 → 150 → 100 → 75
        float[] esperado = {150.0f, 100.0f, 75.0f};
        for (int i = 0; i < 3; i++) {
            máquina.setItem(ArcaneReconstructorBlockEntity.SLOT_FOCUS_FIRST + i,
                    new ItemStack(ArcanaItems.FOCI.get("focus_mana")));
            if (Math.abs(máquina.repairCost() - esperado[i]) > 1.0e-4f) {
                helper.fail("com " + (i + 1) + " focos de mana o preço devia ser " + esperado[i]
                        + ": deu " + máquina.repairCost());
                return;
            }
        }
        helper.succeed();
    }

    /** <b>Ele não conserta bloco nem o que não se gasta.</b> */
    @GameTest(maxTicks = 60)
    public void itdoesNotMendWhatDoesNotWear(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relativo = new BlockPos(2, 2, 2);
        BlockPos onde = helper.absolutePos(relativo);
        helper.setBlock(relativo, ArcanaBlocks.ARCANE_RECONSTRUCTOR);
        ArcaneReconstructorBlockEntity máquina = helper.getBlockEntity(relativo, ArcaneReconstructorBlockEntity.class);
        máquina.setItem(ArcaneReconstructorBlockEntity.SLOT_IN_FIRST, new ItemStack(Items.STONE, 4));
        máquina.setItem(ArcaneReconstructorBlockEntity.SLOT_IN_FIRST + 1, new ItemStack(Items.DIAMOND, 4));

        helper.runAfterDelay(50, () -> {
            PowerNodes.of(level).setPower(onde, máquina, PowerType.NEUTRAL, ArcaneReconstructorBlockEntity.CAPACITY);
            if (!máquina.working().isEmpty()) {
                helper.fail("nem pedra nem diamante se consertam, e ele puxou " + máquina.working());
                return;
            }
            helper.succeed();
        });
    }

    /**
     * <b>O Desconstrutor desfaz, e devolve ao baú do lado.</b>
     *
     * <p>É assim que o original entrega o que saiu: ele procura uma caixa nos vinte e seis lugares à
     * volta e, não achando, atira ao chão.
     */
    @GameTest(maxTicks = 300)
    public void thedeconstructorGivesBackToTheChestBeside(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relativo = new BlockPos(2, 2, 2);
        BlockPos onde = helper.absolutePos(relativo);
        helper.setBlock(relativo, ArcanaBlocks.ARCANE_DECONSTRUCTOR);
        helper.setBlock(new BlockPos(3, 2, 2), net.minecraft.world.level.block.Blocks.CHEST);
        ArcaneDeconstructorBlockEntity máquina = helper.getBlockEntity(relativo, ArcaneDeconstructorBlockEntity.class);
        // um bloco de ferro desfaz-se em nove lingotes
        máquina.setItem(ArcaneDeconstructorBlockEntity.SLOT_INPUT, new ItemStack(Items.IRON_BLOCK, 1));

        helper.succeedWhen(() -> {
            PowerNodes.of(level).setPower(onde, máquina, PowerType.DARK, ArcaneDeconstructorBlockEntity.CHARGE_RATE);
            var baú = helper.getBlockEntity(new BlockPos(3, 2, 2), net.minecraft.world.level.block.entity.ChestBlockEntity.class);
            boolean achou = false;
            for (int i = 0; i < baú.getContainerSize(); i++) {
                if (baú.getItem(i).is(Items.IRON_INGOT)) achou = true;
            }
            helper.assertTrue(achou, "o baú do lado devia ter recebido os lingotes");
        });
    }

    /** <b>Ele só bebe Trevas</b>, e é a única máquina do mod que faz isso. */
    @GameTest(maxTicks = 20)
    public void thedeconstructorOnlyDrinksDark(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.ARCANE_DECONSTRUCTOR);
        ArcaneDeconstructorBlockEntity máquina = helper.getBlockEntity(relativo, ArcaneDeconstructorBlockEntity.class);
        var tipos = máquina.validPowerTypes();
        if (tipos.length != 1 || tipos[0] != PowerType.DARK) {
            helper.fail("o Desconstrutor só se serve de Trevas");
            return;
        }
        helper.succeed();
    }

    /** <b>A Parede Mágica não deixa nada</b>, e faz-se dezesseis de cada vez. */
    @GameTest(maxTicks = 20)
    public void themagicWallLeavesNothing(GameTestHelper helper) {
        var caiu = net.minecraft.world.level.block.Block.getDrops(
                ArcanaBlocks.MAGIC_WALL.defaultBlockState(), helper.getLevel(),
                helper.absolutePos(new BlockPos(1, 2, 1)), null, null,
                new ItemStack(Items.IRON_PICKAXE));
        if (!caiu.isEmpty()) {
            helper.fail("a Parede Mágica não devia deixar nada, deixou " + caiu);
            return;
        }
        helper.succeed();
    }
}
