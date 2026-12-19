package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.machine.Multiblock;
import net.thaumcraft.arcana.machine.Rituals;
import net.thaumcraft.arcana.machine.WardingCandleItem;
import net.thaumcraft.arcana.machine.WizardChalkBlock;

/**
 * Os Rituais vistos de cima: a corrupção e a purificação desenhadas em volta de dois Obeliscos, com as velas
 * nos cantos; o rito da corrupção feito, com o Aurem Negro no lugar do Obelisco; e a Vela de Proteção na mão,
 * de chama laranja quando nova e vermelha quando acha o que procura.
 */
public class ArcanaRitualsClientTest implements FabricClientGameTest {
    private static void desenha(ServerLevel nível, BlockPos meio, Multiblock.Group grupo) {
        int i = 0;
        for (var lugar : grupo.allowed().entrySet()) {
            Block qual = lugar.getValue().getFirst();
            var feitio = qual == ArcanaBlocks.WIZARD_CHALK
                    ? qual.defaultBlockState().setValue(WizardChalkBlock.VARIANT, (i++ * 7) % 16) : qual.defaultBlockState();
            nível.setBlock(meio.offset(lugar.getKey()), feitio, Block.UPDATE_ALL);
        }
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        // o pé do jogador quando o terraço foi feito: tudo se mede a partir dele, mesmo depois de ele subir
        BlockPos[] base = new BlockPos[1];
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("weather clear");
            server.runCommand("tp @p ~ ~40 ~ 180 50");

            // num terraço de pedra no ar: a corrupção à esquerda, a purificação à direita
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                jogador.getAbilities().flying = true;
                jogador.onUpdateAbilities();
                ServerLevel nível = (ServerLevel) jogador.level();
                BlockPos pé = jogador.blockPosition();
                base[0] = pé;
                for (int x = -10; x <= 10; x++) {
                    for (int z = -12; z <= 2; z++) {
                        nível.setBlock(pé.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                BlockPos corrupção = pé.north(6).east(4);
                BlockPos purificação = pé.north(6).west(4);
                nível.setBlock(corrupção, ArcanaBlocks.OBELISK.defaultBlockState(), Block.UPDATE_ALL);
                nível.setBlock(purificação, ArcanaBlocks.OBELISK.defaultBlockState(), Block.UPDATE_ALL);
                desenha(nível, corrupção, Rituals.CORRUPTION.group("NS"));
                desenha(nível, purificação, Rituals.PURIFICATION.main());
            });
            // de cima, para as duas figuras caberem
            server.runCommand("tp @p " + base[0].getX() + " " + (base[0].getY() + 9) + " " + (base[0].getZ() + 2)
                    + " 180 55");
            context.waitTicks(40);
            context.takeScreenshot("arcana_rituais_figuras");

            // o rito da corrupção: Foco de Monstro e pedra-do-sol no chão, e o Dano de Fogo no Obelisco
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ServerLevel nível = (ServerLevel) jogador.level();
                BlockPos corrupção = base[0].north(6).east(4);
                for (var coisa : new ItemStack[]{new ItemStack(ArcanaItems.FOCI.get("focus_monster")),
                        new ItemStack(ArcanaItems.MATERIALS.get("sunstone"))}) {
                    ItemEntity monte = new ItemEntity(nível, corrupção.getX() + 1.5, corrupção.getY() + 0.1,
                            corrupção.getZ() + 1.5, coisa, 0.0, 0.0, 0.0);
                    nível.addFreshEntity(monte);
                }
                Rituals.obelisk(nível, "fire_damage", corrupção, ArcanaBlocks.BLACK_AUREM);
            });
            context.waitTicks(40);
            context.takeScreenshot("arcana_rito_aurem");

            // a vela na mão, nova: chama laranja
            server.runCommand("tp @p " + base[0].getX() + " " + base[0].getY() + " " + base[0].getZ() + " 180 10");
            server.runCommand("item replace entity @p hotbar.0 with thaumcraft:warding_candle");
            server.runCommand("item replace entity @p hotbar.1 with thaumcraft:wizard_chalk");
            context.waitTicks(30);
            context.takeScreenshot("arcana_vela_nova");

            // sintonizada na pedra do terraço, que está logo embaixo: chama vermelha
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ItemStack vela = jogador.getMainHandItem();
                WardingCandleItem.tune(vela, Blocks.SMOOTH_STONE);
                WardingCandleItem.search(jogador.level(), vela, jogador.blockPosition(), Blocks.SMOOTH_STONE);
            });
            context.waitTicks(30);
            context.takeScreenshot("arcana_vela_vermelha");
        }
    }
}
