package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.boss.EnderGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.GuardianRelics;
import net.thaumcraft.arcana.boss.LifeGuardianEntity;

/**
 * Os Guardiões da Vida e do Fim parados lado a lado, entre eles um suporte de armadura com as Botas do Fim; na
 * barra, os dois ovos e as duas relíquias. Depois os dois em ação: a Vida chamando aliados e o Fim rugindo. Por
 * fim, o jogador calça as botas, agacha e vira o mundo: de ponta-cabeça, ele cai para cima.
 */
public class ArcanaGuardians4ClientTest implements FabricClientGameTest {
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
            server.runCommand("tp @p 0.5 -60 -7.5 0 8");
            server.runCommand("summon thaumcraft:life_guardian -3.5 -60 6.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:ender_guardian 4.5 -60 6.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon minecraft:armor_stand 0.5 -60 4.5 {Rotation:[180f,0f]}");
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                String[] ovos = {"life_guardian_spawn_egg", "ender_guardian_spawn_egg"};
                for (int i = 0; i < ovos.length; i++) {
                    jogador.getInventory().setItem(i, new ItemStack(BuiltInRegistries.ITEM.getValue(Thaumcraft.id(ovos[i]))));
                }
                jogador.getInventory().setItem(2, ArcanaItems.soulbound(ArcanaItems.LIFE_WARD, s.registryAccess()));
                jogador.getInventory().setItem(3, ArcanaItems.soulbound(ArcanaItems.ENDER_BOOTS, s.registryAccess()));
                jogador.getInventory().setSelectedSlot(8);
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof ArmorStand suporte) suporte.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArcanaItems.ENDER_BOOTS));
                }
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                int guardiões = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e.getType() == ArcanaEntities.LIFE_GUARDIAN || e.getType() == ArcanaEntities.ENDER_GUARDIAN) guardiões++;
                }
                if (guardiões != 2) throw new AssertionError("a Vida e o Fim deviam estar no cliente: " + guardiões);
            });
            context.takeScreenshot("arcana_guardioes4_parados");

            // em ação: a Vida de mãos erguidas, o Fim rugindo de asas abertas
            server.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof LifeGuardianEntity vida) vida.setAction(GuardianAction.CASTING);
                    if (e instanceof EnderGuardianEntity fim) fim.setAction(GuardianAction.LONG_CASTING);
                }
            });
            context.waitTicks(30);
            context.runOnClient(minecraft -> {
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e instanceof EnderGuardianEntity fim && fim.action() != GuardianAction.LONG_CASTING)
                        throw new AssertionError("o rugido chega ao cliente: " + fim.action());
                }
            });
            context.takeScreenshot("arcana_guardioes4_em_acao");
            server.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof EnderGuardianEntity fim) fim.setAction(GuardianAction.SHIELD_BASH);
                }
            });
            context.waitTicks(6);
            context.takeScreenshot("arcana_guardioes4_fim_protegido");

            // as Botas do Fim: calçadas, agachar vira o mundo, e a virada chega ao cliente
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                jogador.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArcanaItems.ENDER_BOOTS));
                GuardianRelics.flip(jogador, true);
            });
            context.waitTicks(10);
            context.runOnClient(minecraft -> {
                if (!GuardianRelics.flipped(minecraft.player)) throw new AssertionError("a gravidade virada chega ao cliente");
                if (minecraft.player.getEyeHeight() > 1.0f) throw new AssertionError("de ponta-cabeça, os olhos descem: " + minecraft.player.getEyeHeight());
            });
            server.runCommand("fill -2 -57 -4 3 -57 1 minecraft:stone");
            server.runCommand("tp @p 0.5 -60 -1.5 180 0");
            context.waitTicks(5);
            context.runOnClient(minecraft -> minecraft.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(5);
            context.takeScreenshot("arcana_guardioes4_botas_viradas");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            server.runOnServer(s -> GuardianRelics.flip(s.getPlayerList().getPlayers().getFirst(), false));
        }
    }
}
