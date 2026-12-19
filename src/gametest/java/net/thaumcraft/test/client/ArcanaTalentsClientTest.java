package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.OcculusBlock;
import net.thaumcraft.arcana.SkillData;
import net.thaumcraft.arcana.SkillTree;
import net.thaumcraft.arcana.Talents;

/** A aba dos Talentos no Óculus, com metade deles sabidos. */
public class ArcanaTalentsClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                Mana.set(jogador, new Mana(50, 0.0f, 0.0f, 0.0f));
                SkillData sabe = SkillData.NONE;
                for (var qual : java.util.List.of(Talents.MANA_REGEN_1, Talents.MANA_REGEN_2,
                        Talents.SPELL_MOTION, Talents.MAGE_BAND_1)) {
                    sabe = sabe.learn(SkillTree.of(qual), 50);
                }
                SkillData.set(jogador, sabe);
                jogador.openMenu(OcculusBlock.provider());
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.SkillTreeScreen tela) {
                    tela.showBranch(SkillTree.Branch.TALENTS);
                } else {
                    throw new AssertionError("o Óculus devia estar aberto");
                }
                if (SkillData.of(minecraft.player).known().size() != 4) {
                    throw new AssertionError("os Talentos não chegaram ao cliente");
                }
            });
            context.waitTicks(10);
            context.takeScreenshot("arcana_talentos");
        }
    }
}
