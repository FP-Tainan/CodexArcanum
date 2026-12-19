package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.LightningGuardianEntity;
import net.thaumcraft.arcana.boss.NatureGuardianEntity;
import net.thaumcraft.arcana.boss.ThrownRelicEntity;
import net.thaumcraft.arcana.boss.WinterGuardianEntity;

/**
 * Os Guardiões da Natureza, do Inverno e do Raio parados lado a lado e, na barra, os três ovos e as três relíquias.
 * Depois a foice e o braço parados no ar, na frente dos donos (que ficam sem eles), a Natureza golpeando, o
 * Inverno atirando e o Raio no Para-raios.
 */
public class ArcanaGuardians2ClientTest implements FabricClientGameTest {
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
            server.runCommand("summon thaumcraft:nature_guardian -5.5 -60 8.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:winter_guardian 0.5 -60 8.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runCommand("summon thaumcraft:lightning_guardian 6.5 -60 8.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                String[] ovos = {"nature_guardian_spawn_egg", "winter_guardian_spawn_egg", "lightning_guardian_spawn_egg"};
                for (int i = 0; i < ovos.length; i++) {
                    jogador.getInventory().setItem(i, new ItemStack(BuiltInRegistries.ITEM.getValue(Thaumcraft.id(ovos[i]))));
                }
                jogador.getInventory().setItem(3, ArcanaItems.soulbound(ArcanaItems.NATURE_GUARDIAN_SCYTHE, s.registryAccess()));
                jogador.getInventory().setItem(4, ArcanaItems.soulbound(ArcanaItems.WINTER_GUARDIAN_ARM, s.registryAccess()));
                jogador.getInventory().setItem(5, ArcanaItems.soulbound(ArcanaItems.LIGHTNING_CHARM, s.registryAccess()));
                jogador.getInventory().setSelectedSlot(8);
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                int guardiões = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e.getType() == ArcanaEntities.NATURE_GUARDIAN || e.getType() == ArcanaEntities.WINTER_GUARDIAN
                            || e.getType() == ArcanaEntities.LIGHTNING_GUARDIAN) guardiões++;
                }
                if (guardiões != 3) throw new AssertionError("os três Guardiões deviam estar no cliente: " + guardiões);
            });
            context.takeScreenshot("arcana_guardioes2_parados");
            server.runCommand("tp @p 6.5 -59 0.5 0 -5");
            context.waitTicks(5);
            context.takeScreenshot("arcana_guardioes2_raio_perto");
            server.runCommand("tp @p 0.5 -60 -7.5 0 8");

            // em ação: a foice e o braço parados no ar, a Natureza golpeando, o Inverno atirando, o Raio no Para-raios
            server.runOnServer(s -> {
                var nível = s.overworld();
                for (var e : nível.getAllEntities()) {
                    if (e instanceof NatureGuardianEntity natureza) {
                        ThrownRelicEntity foice = ThrownRelicEntity.sickle(nível, natureza, 0.0);
                        foice.setPos(new Vec3(-3.5, -58.5, 3.5));
                        foice.setDeltaMovement(Vec3.ZERO);
                        nível.addFreshEntity(foice);
                        natureza.setAction(GuardianAction.SHIELD_BASH);
                    }
                    if (e instanceof WinterGuardianEntity inverno) {
                        ThrownRelicEntity braço = ThrownRelicEntity.arm(nível, inverno, 0.0);
                        braço.setPos(new Vec3(2.0, -58.5, 3.5));
                        braço.setDeltaMovement(Vec3.ZERO);
                        nível.addFreshEntity(braço);
                        inverno.setAction(GuardianAction.LAUNCHING);
                    }
                    if (e instanceof LightningGuardianEntity raio) raio.setAction(GuardianAction.LONG_CASTING);
                }
            });
            context.waitTicks(12);
            context.runOnClient(minecraft -> {
                int voando = 0;
                for (var e : minecraft.level.entitiesForRendering()) {
                    if (e instanceof ThrownRelicEntity) voando++;
                    if (e instanceof NatureGuardianEntity natureza && natureza.hasSickle())
                        throw new AssertionError("com a foice no ar, a Natureza fica sem ela no cliente");
                    if (e instanceof WinterGuardianEntity inverno && inverno.hasLeftArm())
                        throw new AssertionError("com o braço no ar, o Inverno fica sem o esquerdo no cliente");
                    if (e instanceof LightningGuardianEntity raio && raio.action() != GuardianAction.LONG_CASTING)
                        throw new AssertionError("a ação chega ao cliente: " + raio.action());
                }
                if (voando != 2) throw new AssertionError("a foice e o braço deviam estar no ar: " + voando);
            });
            context.takeScreenshot("arcana_guardioes2_em_acao");
            server.runCommand("tp @p 6.5 -59 0.5 0 -5");
            context.waitTicks(5);
            context.takeScreenshot("arcana_guardioes2_raio_em_acao");
        }
    }
}
