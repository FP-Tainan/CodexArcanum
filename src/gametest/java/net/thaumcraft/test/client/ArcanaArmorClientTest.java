package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.armor.Imbuement;
import net.thaumcraft.arcana.armor.ImbuementTableBlockEntity;
import net.thaumcraft.arcana.armor.Imbuements;

/** As armaduras de mago vestidas, a Mesa de Imbuir no chão, e a tela dela com uma peça já imbuída. */
public class ArcanaArmorClientTest implements FabricClientGameTest {
    private static void veste(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String quais) {
        String[] peças = quais.split(",");
        String[] casas = {"head", "chest", "legs", "feet"};
        for (int i = 0; i < 4; i++) {
            server.runCommand("item replace entity @p armor." + casas[i] + " with thaumcraft:" + peças[i]);
        }
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode survival @p");
            server.runCommand("effect give @p minecraft:resistance infinite 255 true");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("weather clear");

            // o conjunto de mago, visto de frente
            veste(server, "mage_hood,mage_robes,mage_leggings,mage_boots");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(30);
            context.takeScreenshot("arcana_mago_vestido");

            // o de mago guerreiro, com os óculos no lugar do capuz
            veste(server, "magitech_goggles,battlemage_armor,battlemage_leggings,battlemage_boots");
            context.waitTicks(20);
            context.takeScreenshot("arcana_guerreiro_vestido");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.FIRST_PERSON));

            // a mesa no chão
            server.runCommand("tp @p 0 -60 0 180 25");
            server.runCommand("setblock 0 -60 -3 thaumcraft:imbuement_table");
            context.waitTicks(20);
            context.takeScreenshot("arcana_mesa_de_imbuir");

            // e a tela, com um manto que já tem a regeneração e níveis para o segundo nível
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var nível = (net.minecraft.server.level.ServerLevel) jogador.level();
                var onde = new net.minecraft.core.BlockPos(0, -60, -3);
                if (!(nível.getBlockEntity(onde) instanceof ImbuementTableBlockEntity mesa)) {
                    throw new AssertionError("a mesa devia estar em " + onde);
                }
                ItemStack manto = new ItemStack(ArcanaItems.MAGE_ROBES);
                Imbuements.imbue(manto, Imbuement.MANA_REGEN, true);
                Imbuements.addXp(manto, Imbuements.xpForLevel(Imbuement.RESIST_PHYSICAL.cost()) + 3.5f);
                mesa.setItem(0, manto);
                jogador.openMenu(mesa);
            });
            // a folha tem 250 de altura: na janela pequena do teste só cabe inteira na escala 1
            context.runOnClient(minecraft -> {
                minecraft.options.guiScale().set(1);
                minecraft.resizeGui();
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.ImbuementTableScreen)) {
                    throw new AssertionError("a mesa devia abrir a tela dela");
                }
            });
            context.takeScreenshot("arcana_mesa_tela");
        }
    }
}
