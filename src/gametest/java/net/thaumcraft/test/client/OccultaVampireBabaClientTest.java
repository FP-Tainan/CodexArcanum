package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * O <b>Vampiro</b> e a <b>Baba Yaga</b> de corpo inteiro, de frente e de costas: a cabeça dele no lugar, e
 * ela dentro do pilão. Os dois já apareceram desmontados por usarem o modelo do jogo com a pele do original.
 */
public class OccultaVampireBabaClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set midnight");
            server.runCommand("effect give @p night_vision 999 0 true");
            server.runCommand("fill -6 199 -6 6 199 10 grass_block");
            server.runCommand("tp @p 0.5 200 0.5 0 5");
            server.runCommand("summon thaumcraft:vampire -0.6 200 4.5 {NoAI:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:baba_yaga 1.8 200 4.5 {NoAI:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:vampire -3.2 200 5.5 {NoAI:1b,Rotation:[0f,0f]}");
            server.runCommand("summon thaumcraft:baba_yaga 4.2 200 5.5 {NoAI:1b,Rotation:[0f,0f]}");
            context.waitTicks(30);
            singleplayer.getConnection().waitForChunksRender();
            context.takeScreenshot("o_vampiro_e_a_baba_yaga");
        }
    }
}
