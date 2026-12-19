package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;

/**
 * Os bichos da fatia 18 em fila, de noite com visão noturna (a Hécate se desfaz ao sol): os dois magos com o
 * tomo na mão, a Hécate, a galinha de batalha, a vaca do inferno e o Aldeão Mago; os ovos na barra.
 */
public class ArcanaMagesClientTest implements FabricClientGameTest {
    private static final String[] BICHOS = {"light_mage", "dark_mage", "hecate", "battle_chicken", "hell_cow", "mage_villager"};
    private static final String[] OVOS = {"light_mage", "dark_mage", "hecate", "hell_cow", "mage_villager"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set 18000");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("gamerule doMobSpawning false");
            server.runCommand("weather clear");
            server.runCommand("effect give @p minecraft:night_vision infinite 0 true");
            server.runCommand("tp @p 0.5 -60 0.5 0 15");
            for (int i = 0; i < BICHOS.length; i++) {
                double x = -4.5 + i * 1.8;
                server.runCommand("summon thaumcraft:" + BICHOS[i] + " " + x + " -60 6 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
            }
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                for (int i = 0; i < OVOS.length; i++) {
                    var ovo = BuiltInRegistries.ITEM.getValue(Thaumcraft.id(OVOS[i] + "_spawn_egg"));
                    jogador.getInventory().setItem(i, new ItemStack(ovo));
                }
                jogador.getInventory().setItem(5, net.thaumcraft.arcana.ArcanaItems.hellCowHorn(s.registryAccess()));
                jogador.getInventory().setSelectedSlot(8);
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                long quantos = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(Thaumcraft.MOD_ID)) quantos++;
                }
                if (quantos < BICHOS.length) throw new AssertionError("os seis bichos deviam estar no cliente: " + quantos);
            });
            context.takeScreenshot("arcana_magos_em_fila");

            // de perto: a Hécate e a vaca
            server.runCommand("tp @p -0.3 -60 3.2 0 10");
            context.waitTicks(20);
            context.takeScreenshot("arcana_hecate_e_vaca");
        }
    }
}
