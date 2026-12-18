package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Enderman;
import net.thaumcraft.shattered.RiftBlockEntity;
import net.thaumcraft.shattered.RiftWalkers;
import net.thaumcraft.shattered.ShatteredBlocks;

/**
 * Os endermans e as fendas.
 *
 * <p>A ideia de quem joga: são eles que atravessam os rasgões, e é por isso que andam entre os mundos. Aqui
 * confere-se o que dá para conferir sem esperar pelo acaso — quem conta como andarilho do Véu, e que uma fenda
 * crescida põe um cá fora quando a sorte calha.
 */
public class RiftWalkersGameTest {
    /** Ao pé de uma fenda, um enderman é dos que andam no Véu; longe dela, não. */
    @GameTest
    public void theOnesByARiftWalkTheVeil(GameTestHelper helper) {
        BlockPos fenda = new BlockPos(1, 2, 1);
        helper.setBlock(fenda, ShatteredBlocks.RIFT);

        Enderman perto = EntityTypes.ENDERMAN.create(helper.getLevel(), EntitySpawnReason.EVENT);
        perto.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(2.5, 2.0, 1.5)), 0.0f, 0.0f);
        perto.setYHeadRot(0.0f);
        helper.getLevel().addFreshEntity(perto);
        if (!RiftWalkers.walksTheVeil(perto)) helper.fail("este estava ao pé de uma fenda");

        helper.getLevel().removeBlock(helper.absolutePos(fenda), false);
        if (RiftWalkers.walksTheVeil(perto)) helper.fail("e este já não tem fenda nenhuma por perto");

        perto.discard();
        helper.succeed();
    }

    /** Uma fenda pequena não põe ninguém cá fora, por mais voltas que se dê. */
    @GameTest
    public void theSmallRiftSendsNobody(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ShatteredBlocks.RIFT);
        var fenda = helper.getBlockEntity(onde, RiftBlockEntity.class);
        if (fenda.size() >= RiftWalkers.EMERGE_SIZE) helper.fail("a fenda nasce pequena");

        for (int volta = 0; volta < 4000; volta++) {
            RiftWalkers.maybeEmerge(helper.getLevel(), helper.absolutePos(onde), fenda);
        }
        // só a casa da fenda e o que lhe encosta: os testes correm lado a lado, e um olhar largo apanhava os
        // endermans do teste do lado
        if (!helper.getLevel().getEntitiesOfClass(Enderman.class, perto(helper, onde)).isEmpty()) {
            helper.fail("uma fenda daquele tamanho não põe ninguém cá fora");
        }
        helper.succeed();
    }

    /** E uma já crescida põe, e depois pára quando a vizinhança enche. */
    @GameTest
    public void theGrownRiftSendsThemOutAndThenStops(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ShatteredBlocks.RIFT);
        var fenda = helper.getBlockEntity(onde, RiftBlockEntity.class);
        // cresce-a até passar da conta, como o tique faz sozinho ao fim de um bom bocado
        while (fenda.size() < RiftWalkers.EMERGE_SIZE) fenda.grow();

        var perto = perto(helper, onde);
        for (int volta = 0; volta < 400000; volta++) {
            RiftWalkers.maybeEmerge(helper.getLevel(), helper.absolutePos(onde), fenda);
        }
        int quantos = helper.getLevel().getEntitiesOfClass(Enderman.class, perto).size();
        if (quantos == 0) helper.fail("com tantas voltas, algum havia de ter saído");
        if (quantos > RiftWalkers.CROWD) helper.fail("e a fenda pára nos " + RiftWalkers.CROWD + "; achei " + quantos);

        for (Enderman quem : helper.getLevel().getEntitiesOfClass(Enderman.class, perto)) quem.discard();
        helper.succeed();
    }

    /** E uma fenda que cresce solta um Fio do Mundo de vez em quando — não sempre, mas acontece. */
    @GameTest
    public void theGrowingRiftShedsThread(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ShatteredBlocks.RIFT);
        var fenda = helper.getBlockEntity(onde, RiftBlockEntity.class);

        // a fenda presa não solta nada: quem prendeu ganhou uma porta e perdeu a colheita
        fenda.setStabilized(true);
        for (int volta = 0; volta < 20000; volta++) fenda.grow();
        if (!fios(helper, onde).isEmpty()) helper.fail("a fenda presa não solta fio nenhum");

        // e a solta volta ao tamanho de antes, para poder crescer outra vez
        fenda.setStabilized(false);
        for (int volta = 0; volta < 60000; volta++) fenda.grow();
        var achados = fios(helper, onde);
        if (achados.isEmpty()) helper.fail("com tantas voltas, algum fio havia de ter caído");
        for (var fio : achados) fio.discard();
        helper.succeed();
    }

    /** Os Fios do Mundo caídos ao pé da fenda. */
    private static java.util.List<net.minecraft.world.entity.item.ItemEntity> fios(
            GameTestHelper helper, BlockPos onde) {
        return helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                perto(helper, onde),
                item -> item.getItem().is(net.thaumcraft.shattered.ShatteredItems.WORLD_THREAD));
    }

    /** A casa da fenda e o que lhe encosta, e nada mais: os testes correm com vizinhos à vista. */
    private static net.minecraft.world.phys.AABB perto(GameTestHelper helper, BlockPos onde) {
        return new net.minecraft.world.phys.AABB(helper.absolutePos(onde)).inflate(2.5);
    }
}
