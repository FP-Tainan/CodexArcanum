package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * O Calefator e os oito Focos vistos de perto: o braseiro com o que está a cozinhar a pairar dentro
 * dele, e a tela.
 */
public class ArcanaCalefactorClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("weather clear");

            // o Calefator num pedestal, à altura dos olhos, com ferro cru lá dentro
            server.runCommand("setblock ~ ~ ~-5 minecraft:stone");
            server.runCommand("setblock ~ ~1 ~-5 thaumcraft:calefactor[facing=up]");
            server.runCommand("data merge block ~ ~1 ~-5 {Items:[{Slot:0b,id:\"minecraft:raw_iron\",count:8}]}");
            server.runCommand("tp @p ~2 ~2 ~ 200 15");
            context.waitTicks(30);
            context.takeScreenshot("arcana_calefator");

            // os oito focos na barra
            String[] focos = {"focus_lesser", "focus_standard", "focus_greater", "focus_mana",
                    "focus_charge", "focus_monster", "focus_creature", "focus_item"};
            for (int i = 0; i < focos.length; i++) {
                server.runCommand("item replace entity @p hotbar." + i + " with thaumcraft:" + focos[i]);
            }
            context.waitTicks(20);
            context.takeScreenshot("arcana_focos");

            // e a tela do Calefator
            server.runOnServer(s2 -> {
                var jogador = s2.getPlayerList().getPlayers().getFirst();
                var nível = (net.minecraft.server.level.ServerLevel) jogador.level();
                var onde = jogador.blockPosition().north(5).west(2).above();
                if (nível.getBlockEntity(onde) instanceof net.thaumcraft.arcana.machine.CalefactorBlockEntity calefator) {
                    // duas runas na tranca, para as casas-fantasma aparecerem no alto
                    calefator.setItem(net.thaumcraft.arcana.machine.CalefactorBlockEntity.SLOT_RUNE_FIRST,
                            new net.minecraft.world.item.ItemStack(net.thaumcraft.arcana.ArcanaItems.RUNES.get(net.minecraft.world.item.DyeColor.BLUE)));
                    calefator.setItem(net.thaumcraft.arcana.machine.CalefactorBlockEntity.SLOT_RUNE_FIRST + 2,
                            new net.minecraft.world.item.ItemStack(net.thaumcraft.arcana.ArcanaItems.RUNES.get(net.minecraft.world.item.DyeColor.RED)));
                    jogador.openMenu(calefator);
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("arcana_calefator_tela");
        }
    }
}
