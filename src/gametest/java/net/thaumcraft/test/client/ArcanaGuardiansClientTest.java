package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.boss.EarthGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.WaterGuardianEntity;

/**
 * Os Guardiões da Terra e da Água parados lado a lado, um suporte de armadura vestindo as duas relíquias, os três
 * anéis de incrustação no chão e, na barra, os ovos, as incrustações e as relíquias. Depois a Terra na Pancada e a
 * Água girando, para ver os dois em ação.
 */
public class ArcanaGuardiansClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set 6000");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("gamerule doMobSpawning false");
            server.runCommand("weather clear");
            server.runCommand("tp @p 0.5 -60 -3.5 0 20");
            String[] metais = {"iron_inlay", "redstone_inlay", "gold_inlay"};
            for (int k = 0; k < metais.length; k++) {
                int cx = -4 + k * 4;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        if (i != 0 || j != 0) server.runCommand("setblock " + (cx + i) + " -60 " + (1 + j) + " thaumcraft:" + metais[k]);
                    }
                }
            }
            server.runCommand("summon thaumcraft:earth_guardian -3.5 -60 8.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:water_guardian 4.5 -60 7.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon minecraft:armor_stand 0.5 -60 5.5 {ShowArms:1b,Rotation:[180f,0f],"
                    + "equipment:{chest:{id:\"thaumcraft:earth_guardian_armor\"},legs:{id:\"thaumcraft:water_guardian_orbs\"}}}");
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                String[] itens = {"earth_guardian_spawn_egg", "water_guardian_spawn_egg", "iron_inlay", "redstone_inlay", "gold_inlay"};
                for (int i = 0; i < itens.length; i++) {
                    jogador.getInventory().setItem(i, new ItemStack(BuiltInRegistries.ITEM.getValue(Thaumcraft.id(itens[i]))));
                }
                jogador.getInventory().setItem(5, ArcanaItems.soulbound(ArcanaItems.EARTH_GUARDIAN_ARMOR, s.registryAccess()));
                jogador.getInventory().setItem(6, ArcanaItems.soulbound(ArcanaItems.WATER_GUARDIAN_ORBS, s.registryAccess()));
                jogador.getInventory().setSelectedSlot(8);
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                int guardiões = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e.getType() == ArcanaEntities.EARTH_GUARDIAN || e.getType() == ArcanaEntities.WATER_GUARDIAN) guardiões++;
                }
                if (guardiões != 2) throw new AssertionError("os dois Guardiões deviam estar no cliente: " + guardiões);
            });
            context.takeScreenshot("arcana_guardioes_parados");

            // em ação: a Terra no meio da Pancada e a Água no Giro
            server.runOnServer(s -> {
                var nível = s.overworld();
                for (var e : nível.getAllEntities()) {
                    if (e instanceof EarthGuardianEntity terra) terra.setAction(GuardianAction.SMASH);
                    if (e instanceof WaterGuardianEntity água) água.setAction(GuardianAction.SPINNING);
                }
            });
            context.waitTicks(15);
            context.runOnClient(minecraft -> {
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e instanceof EarthGuardianEntity terra && terra.action() != GuardianAction.SMASH)
                        throw new AssertionError("a ação chega ao cliente: " + terra.action());
                }
            });
            context.takeScreenshot("arcana_guardioes_em_acao");
        }
    }
}
