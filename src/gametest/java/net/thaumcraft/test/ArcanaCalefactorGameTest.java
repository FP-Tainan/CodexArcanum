package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.machine.CalefactorBlockEntity;
import net.thaumcraft.arcana.machine.FocusItem;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;

/**
 * O <b>Calefator</b> e os <b>Focos</b>: o primeiro consumidor da rede de Etherium.
 *
 * <p>Ele cozinha sem combustível, deixa pó de vinteum pelo caminho e dobra o que sai quando bebe das três
 * fontes ao mesmo tempo.
 */
public class ArcanaCalefactorGameTest {
    /** <b>Os nove focos estão lá</b> — o de Gente entrou com o Refinador —, e os de grau têm os graus do original. */
    @GameTest(maxTicks = 20)
    public void theFociAreRegistered(GameTestHelper helper) {
        if (ArcanaItems.FOCI.size() != 9) {
            helper.fail("são nove focos: contei " + ArcanaItems.FOCI.size());
            return;
        }
        var menor = (FocusItem) ArcanaItems.FOCI.get("focus_lesser");
        var maior = (FocusItem) ArcanaItems.FOCI.get("focus_greater");
        var carga = (FocusItem) ArcanaItems.FOCI.get("focus_charge");
        if (menor.level() != 1 || maior.level() != 2 || carga.level() != 0) {
            helper.fail("os graus são 1, 2 e nenhum: deram " + menor.level() + ", " + maior.level()
                    + " e " + carga.level());
            return;
        }
        if (carga.filters() || !((FocusItem) ArcanaItems.FOCI.get("focus_monster")).filters()) {
            helper.fail("o de Carga não é de mira e o de Monstro é");
            return;
        }
        helper.succeed();
    }

    /**
     * <b>O Calefator cozinha com Etherium e sem lenha</b>, e deixa pó pelo caminho.
     *
     * <p>Aqui a energia entra à mão, que é o que a Chave de Cristal faria: o que se prova é a máquina, e
     * não a rede, que já tem a prova dela.
     */
    @GameTest(maxTicks = 120)
    public void thecalefactorCooksWithEtherium(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relativo = new BlockPos(2, 2, 2);
        BlockPos onde = helper.absolutePos(relativo);
        helper.setBlock(relativo, ArcanaBlocks.CALEFACTOR);
        CalefactorBlockEntity calefator = helper.getBlockEntity(relativo, CalefactorBlockEntity.class);
        calefator.setItem(CalefactorBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 8));

        // três focos de carga cortam o tempo a um oitavo: 220 vira menos de trinta batidas
        for (int i = 0; i < 3; i++) {
            calefator.setItem(CalefactorBlockEntity.SLOT_FOCUS_FIRST + i,
                    new ItemStack(ArcanaItems.FOCI.get("focus_charge")));
        }
        if (calefator.cookTime() != CalefactorBlockEntity.BASE_COOK_TIME / 8) {
            helper.fail("com três focos de carga o tempo vai a um oitavo: deu " + calefator.cookTime());
            return;
        }

        helper.succeedWhen(() -> {
            // a energia volta a encher a cada olhada, que é o que uma fonte ligada faria
            PowerNodes.of(level).setPower(onde, calefator, PowerType.NEUTRAL, CalefactorBlockEntity.CAPACITY);
            helper.assertTrue(calefator.getItem(CalefactorBlockEntity.SLOT_OUTPUT).is(Items.IRON_INGOT),
                    "o ferro cru devia ter virado lingote");
        });
    }

    /** <b>Sem energia ele não cozinha</b>, e é isso que o faz valer a pena ligar à rede. */
    @GameTest(maxTicks = 60)
    public void withoutEtheriumItDoesNothing(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.CALEFACTOR);
        CalefactorBlockEntity calefator = helper.getBlockEntity(relativo, CalefactorBlockEntity.class);
        calefator.setItem(CalefactorBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 8));
        for (int i = 0; i < 3; i++) {
            calefator.setItem(CalefactorBlockEntity.SLOT_FOCUS_FIRST + i,
                    new ItemStack(ArcanaItems.FOCI.get("focus_charge")));
        }

        helper.runAfterDelay(50, () -> {
            if (!calefator.getItem(CalefactorBlockEntity.SLOT_OUTPUT).isEmpty()) {
                helper.fail("sem Etherium ele não devia ter cozinhado nada");
                return;
            }
            helper.succeed();
        });
    }

    /**
     * <b>Os focos mexem nos números, e na direção que o original diz.</b>
     *
     * <p>O de Carga corta o tempo a metade e <b>encarece</b> 2,25 vezes; o de Mana barateia a metade.
     * Quem quiser depressa e barato põe os dois.
     */
    @GameTest(maxTicks = 20)
    public void thefociChangeTheNumbers(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.CALEFACTOR);
        CalefactorBlockEntity calefator = helper.getBlockEntity(relativo, CalefactorBlockEntity.class);

        if (calefator.cookTime() != CalefactorBlockEntity.BASE_COOK_TIME
                || Math.abs(calefator.powerPerTick() - CalefactorBlockEntity.BASE_POWER_PER_TICK) > 1.0e-5f) {
            helper.fail("pelado, ele leva 220 batidas e gasta 0,85");
            return;
        }

        calefator.setItem(CalefactorBlockEntity.SLOT_FOCUS_FIRST,
                new ItemStack(ArcanaItems.FOCI.get("focus_charge")));
        if (calefator.cookTime() != CalefactorBlockEntity.BASE_COOK_TIME / 2) {
            helper.fail("um foco de carga corta o tempo a metade: deu " + calefator.cookTime());
            return;
        }
        if (Math.abs(calefator.powerPerTick() - CalefactorBlockEntity.BASE_POWER_PER_TICK * 2.25f) > 1.0e-4f) {
            helper.fail("e encarece 2,25 vezes: deu " + calefator.powerPerTick());
            return;
        }

        calefator.setItem(CalefactorBlockEntity.SLOT_FOCUS_FIRST + 1,
                new ItemStack(ArcanaItems.FOCI.get("focus_mana")));
        float esperado = CalefactorBlockEntity.BASE_POWER_PER_TICK * 2.25f * 0.5f;
        if (Math.abs(calefator.powerPerTick() - esperado) > 1.0e-4f) {
            helper.fail("com um de mana por cima devia dar " + esperado + ": deu " + calefator.powerPerTick());
            return;
        }
        helper.succeed();
    }

    /** <b>Só a casa de entrada aceita o que vem de fora</b>, como no original. */
    @GameTest(maxTicks = 20)
    public void onlyTheInputTakesThingsFromOutside(GameTestHelper helper) {
        BlockPos relativo = new BlockPos(2, 2, 2);
        helper.setBlock(relativo, ArcanaBlocks.CALEFACTOR);
        CalefactorBlockEntity calefator = helper.getBlockEntity(relativo, CalefactorBlockEntity.class);
        ItemStack ferro = new ItemStack(Items.RAW_IRON);
        if (!calefator.canPlaceItem(CalefactorBlockEntity.SLOT_INPUT, ferro)) {
            helper.fail("a casa de entrada aceita");
            return;
        }
        for (int i = 1; i < CalefactorBlockEntity.SIZE; i++) {
            if (calefator.canPlaceItem(i, ferro)) {
                helper.fail("a casa " + i + " não devia aceitar nada de fora");
                return;
            }
        }
        helper.succeed();
    }
}
