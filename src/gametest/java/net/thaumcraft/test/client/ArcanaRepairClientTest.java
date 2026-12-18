package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * O Reconstrutor com os três anéis a pairar e o Desconstrutor com a cara dele, vistos de perto.
 *
 * <p>Os anéis do Reconstrutor só sobem quando ele acorda, e só giram depois de subirem: a foto tem de
 * esperar por isso.
 */
public class ArcanaRepairClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("weather clear");

            server.runCommand("setblock ~-2 ~ ~-5 minecraft:stone");
            server.runCommand("setblock ~-2 ~1 ~-5 thaumcraft:arcane_reconstructor");
            server.runCommand("setblock ~2 ~ ~-5 minecraft:stone");
            server.runCommand("setblock ~2 ~1 ~-5 thaumcraft:arcane_deconstructor");
            server.runCommand("setblock ~ ~1 ~-5 thaumcraft:magic_wall");
            server.runCommand("tp @p ~ ~1 ~ 180 5");
            context.waitTicks(30);
            context.takeScreenshot("arcana_consertar");

            server.runCommand("item replace entity @p hotbar.0 with thaumcraft:arcane_reconstructor");
            server.runCommand("item replace entity @p hotbar.1 with thaumcraft:arcane_deconstructor");
            server.runCommand("item replace entity @p hotbar.2 with thaumcraft:magic_wall");
            context.waitTicks(20);
            context.takeScreenshot("arcana_consertar_itens");

            server.runOnServer(s2 -> {
                var jogador = s2.getPlayerList().getPlayers().getFirst();
                var nivel = (net.minecraft.server.level.ServerLevel) jogador.level();
                var onde = jogador.blockPosition().north(5).west(2).above();
                if (nivel.getBlockEntity(onde) instanceof net.thaumcraft.arcana.machine.ArcaneReconstructorBlockEntity maquina) {
                    jogador.openMenu(maquina);
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("arcana_reconstrutor_tela");
        }
    }
}
