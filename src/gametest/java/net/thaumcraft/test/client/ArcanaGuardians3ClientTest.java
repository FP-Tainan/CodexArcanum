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
import net.thaumcraft.arcana.boss.AirGuardianEntity;
import net.thaumcraft.arcana.boss.ArcaneGuardianEntity;
import net.thaumcraft.arcana.boss.FireGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianAction;

/**
 * Os Guardiões do Fogo e do Arcano parados lado a lado, entre eles um suporte de armadura com as Orelhas e o Trenó
 * do Ar no chão; na barra, os três ovos e as três relíquias. O Guardião do Ar só vive no alto, então a foto dele
 * é tirada voando, na altura 170. Depois os três em ação: o Fogo cuspindo fogo, o Arcano lançando e o Ar girando.
 */
public class ArcanaGuardians3ClientTest implements FabricClientGameTest {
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
            server.runCommand("summon thaumcraft:fire_guardian -4.5 -60 8.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:arcane_guardian 5.5 -60 8.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:air_sled 0.5 -60 2.5 {Rotation:[180f,0f]}");
            server.runCommand("summon minecraft:armor_stand 0.5 -60 6.5 {Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:air_guardian 0.5 170 1.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                String[] ovos = {"fire_guardian_spawn_egg", "air_guardian_spawn_egg", "arcane_guardian_spawn_egg"};
                for (int i = 0; i < ovos.length; i++) {
                    jogador.getInventory().setItem(i, new ItemStack(BuiltInRegistries.ITEM.getValue(Thaumcraft.id(ovos[i]))));
                }
                jogador.getInventory().setItem(3, ArcanaItems.soulbound(ArcanaItems.FIRE_GUARDIAN_EARS, s.registryAccess()));
                jogador.getInventory().setItem(4, ArcanaItems.soulbound(ArcanaItems.AIR_SLED, s.registryAccess()));
                jogador.getInventory().setItem(5, ArcanaItems.soulbound(ArcanaItems.ARCANE_SPELLBOOK, s.registryAccess()));
                jogador.getInventory().setSelectedSlot(8);
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof ArmorStand suporte) suporte.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArcanaItems.FIRE_GUARDIAN_EARS));
                }
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                int guardiões = 0, trenós = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e.getType() == ArcanaEntities.FIRE_GUARDIAN || e.getType() == ArcanaEntities.ARCANE_GUARDIAN) guardiões++;
                    if (e.getType() == ArcanaEntities.AIR_SLED) trenós++;
                }
                if (guardiões != 2) throw new AssertionError("o Fogo e o Arcano deviam estar no cliente: " + guardiões);
                if (trenós != 1) throw new AssertionError("o Trenó devia estar no chão: " + trenós);
            });
            context.takeScreenshot("arcana_guardioes3_parados");

            // o Ar, no alto: o jogador voa até lá
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                jogador.getAbilities().flying = true;
                jogador.onUpdateAbilities();
            });
            server.runCommand("tp @p 0.5 169.5 -4.5 0 0");
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                boolean achou = false;
                for (var e : minecraft.level.entitiesForRendering()) if (e instanceof AirGuardianEntity) achou = true;
                if (!achou) throw new AssertionError("no alto, o Guardião do Ar vive");
            });
            context.takeScreenshot("arcana_guardioes3_ar");

            // em ação
            server.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof FireGuardianEntity fogo) fogo.setAction(GuardianAction.LONG_CASTING);
                    if (e instanceof ArcaneGuardianEntity arcano) arcano.setAction(GuardianAction.CASTING);
                    if (e instanceof AirGuardianEntity ar) ar.setAction(GuardianAction.SPINNING);
                }
            });
            context.waitTicks(12);
            context.runOnClient(minecraft -> {
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e instanceof AirGuardianEntity ar && ar.action() != GuardianAction.SPINNING)
                        throw new AssertionError("o furacão chega ao cliente: " + ar.action());
                }
            });
            context.takeScreenshot("arcana_guardioes3_ar_em_acao");
            server.runCommand("tp @p 0.5 -60 -7.5 0 8");
            server.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) {
                    if (e instanceof FireGuardianEntity fogo) fogo.setAction(GuardianAction.LONG_CASTING);
                    if (e instanceof ArcaneGuardianEntity arcano) arcano.setAction(GuardianAction.CASTING);
                }
            });
            context.waitTicks(16);
            context.runOnClient(minecraft -> {
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e instanceof FireGuardianEntity fogo && fogo.action() != GuardianAction.LONG_CASTING)
                        throw new AssertionError("o lança-chamas chega ao cliente: " + fogo.action());
                    if (e instanceof ArcaneGuardianEntity arcano && arcano.action() != GuardianAction.CASTING)
                        throw new AssertionError("o feitiço chega ao cliente: " + arcano.action());
                }
            });
            context.takeScreenshot("arcana_guardioes3_em_acao");
        }
    }
}
