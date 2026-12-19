package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.mob.ManaVortexEntity;

/** Os sete bichos do mundo em fila, os ovos na barra; depois a noite, com o Darkling apagado e o Vórtice. */
public class ArcanaMobsClientTest implements FabricClientGameTest {
    private static final String[] BICHOS = {"mana_creeper", "dryad", "mana_elemental", "water_elemental", "earth_elemental",
            "fire_elemental", "darkling"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("gamerule doMobSpawning false");
            server.runCommand("weather clear");
            server.runCommand("tp @p 0.5 -60 0.5 0 15");
            for (int i = 0; i < BICHOS.length; i++) {
                double x = -4.0 + i * 1.5;
                server.runCommand("summon thaumcraft:" + BICHOS[i] + " " + x + " -60 6 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
            }
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                for (int i = 0; i < BICHOS.length; i++) {
                    var ovo = BuiltInRegistries.ITEM.getValue(Thaumcraft.id(BICHOS[i] + "_spawn_egg"));
                    jogador.getInventory().setItem(i, new ItemStack(ovo));
                }
                jogador.getInventory().setSelectedSlot(8);
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                long quantos = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(Thaumcraft.MOD_ID)) quantos++;
                }
                if (quantos < BICHOS.length) throw new AssertionError("os sete bichos deviam estar no cliente: " + quantos);
            });
            context.takeScreenshot("arcana_bichos_de_dia");

            // de noite o Darkling some pela metade; o Vórtice longe da fila, para não sugar ninguém
            server.runCommand("time set 15000");
            server.runCommand("effect give @p minecraft:night_vision infinite 0 true");
            server.runOnServer(s -> {
                var nível = s.overworld();
                ManaVortexEntity vórtice = new ManaVortexEntity(ArcanaEntities.MANA_VORTEX, nível);
                vórtice.setVida(2000);
                vórtice.snapTo(0.5, -58.5, 13.5, 0.0f, 0.0f);
                nível.addFreshEntity(vórtice);
            });
            context.waitTicks(100);
            context.takeScreenshot("arcana_bichos_de_noite");
        }
    }
}
