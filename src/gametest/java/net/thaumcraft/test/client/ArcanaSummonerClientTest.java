package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.machine.SummonerBlockEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;

/** O Invocador nas três cores, o Gerador Inerte, as filactérias na barra e a tela do Invocador. */
public class ArcanaSummonerClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode survival @p");
            server.runCommand("effect give @p minecraft:resistance infinite 255 true");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("gamerule doMobSpawning false");
            server.runCommand("weather clear");
            server.runCommand("tp @p 0.5 -60 0.5 0 20");
            // três Invocadores: um sem Etherium (vermelho), um pronto (verde) e um com o guardião (azul)
            server.runCommand("setblock -2 -60 4 thaumcraft:summoner");
            server.runCommand("setblock 0 -60 4 thaumcraft:summoner");
            server.runCommand("setblock 2 -60 4 thaumcraft:summoner");
            server.runCommand("setblock 2 -60 5 minecraft:redstone_block");
            server.runCommand("setblock 4 -60 4 thaumcraft:inert_spawner");
            server.runOnServer(s -> {
                var nível = s.overworld();
                for (int x : new int[]{0, 2}) {
                    BlockPos onde = new BlockPos(x, -60, 4);
                    if (!(nível.getBlockEntity(onde) instanceof SummonerBlockEntity invocador)) {
                        throw new AssertionError("o Invocador devia estar no chão");
                    }
                    invocador.setItem(SummonerBlockEntity.SPELL, SpellItem.write(new ItemStack(ArcanaItems.SPELL),
                            Spell.of(Shapes.TOUCH, Essences.SUMMON)));
                    PowerNodes.of(nível).setPower(onde, invocador, PowerType.DARK, 2500.0f);
                }
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ItemStack vazia = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
                ItemStack quarto = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
                CrystalPhylacteryItem.addFill(quarto, EntityTypes.COW, 30.0f);
                ItemStack metade = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
                CrystalPhylacteryItem.addFill(metade, EntityTypes.ZOMBIE, 70.0f);
                ItemStack cheia = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
                CrystalPhylacteryItem.addFill(cheia, EntityTypes.PIG, 100.0f);
                jogador.getInventory().setItem(0, vazia);
                jogador.getInventory().setItem(1, quarto);
                jogador.getInventory().setItem(2, metade);
                jogador.getInventory().setItem(3, cheia);
                jogador.getInventory().setItem(4, new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY.asItem()));
                jogador.getInventory().setItem(5, new ItemStack(net.thaumcraft.arcana.ArcanaBlocks.SUMMONER));
                jogador.getInventory().setItem(6, new ItemStack(net.thaumcraft.arcana.ArcanaBlocks.INERT_SPAWNER));
                jogador.getInventory().setSelectedSlot(8);
            });
            context.waitTicks(40);
            context.runOnClient(minecraft -> {
                if (!(minecraft.level.getBlockEntity(new BlockPos(2, -60, 4)) instanceof SummonerBlockEntity azul)
                        || azul.look() != SummonerBlockEntity.Look.SUMMONED) {
                    throw new AssertionError("o Invocador com sinal devia ter o guardião");
                }
                if (!(minecraft.level.getBlockEntity(new BlockPos(0, -60, 4)) instanceof SummonerBlockEntity verde)
                        || verde.look() != SummonerBlockEntity.Look.READY) {
                    throw new AssertionError("o Invocador com Etherium devia estar pronto");
                }
            });
            context.takeScreenshot("arcana_invocador_e_filacterias");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                if (!(s.overworld().getBlockEntity(new BlockPos(0, -60, 4)) instanceof SummonerBlockEntity invocador)) return;
                invocador.setItem(0, new ItemStack(ArcanaItems.FOCI.get("focus_mana")));
                invocador.setItem(SummonerBlockEntity.RUNE_FIRST, new ItemStack(ArcanaItems.RUNES.get(net.minecraft.world.item.DyeColor.BLUE)));
                jogador.openMenu(invocador);
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.RuneLockScreen.Summoner)) {
                    throw new AssertionError("o Invocador devia abrir a tela dele");
                }
            });
            context.takeScreenshot("arcana_invocador_tela");
        }
    }
}
