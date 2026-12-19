package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.client.MimicModel;
import net.thaumcraft.arcana.keystone.SpellSealedDoorBlockEntity;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;
import net.thaumcraft.arcana.utility.EverstoneBlockEntity;
import net.thaumcraft.registry.TCItems;

/** A fileira da fatia 15 posta no chão, a mesma fileira sob a Visão Verdadeira, e a tela da porta selada. */
public class ArcanaFixturesClientTest implements FabricClientGameTest {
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

            server.runCommand("tp @p 0.5 -60 0.5 0 25");
            // a porta selada, a tocha de parede contra a obsidiana e a de pé
            server.runCommand("setblock -5 -60 4 thaumcraft:spell_sealed_door[half=lower,facing=north]");
            server.runCommand("setblock -5 -59 4 thaumcraft:spell_sealed_door[half=upper,facing=north]");
            server.runCommand("setblock -4 -60 5 minecraft:obsidian");
            server.runCommand("setblock -4 -59 5 minecraft:obsidian");
            server.runCommand("setblock -4 -59 4 thaumcraft:vinteum_wall_torch[facing=north]");
            server.runCommand("setblock -3 -60 4 thaumcraft:vinteum_torch");
            // as Pedras Eternas: uma de tijolos e outra quebrada, a se refazer
            server.runCommand("setblock -2 -60 4 thaumcraft:everstone");
            server.runCommand("setblock -1 -60 4 thaumcraft:everstone");
            // o atril com o Thaumonomicon, de frente para quem joga
            server.runCommand("setblock 0 -60 4 thaumcraft:arcane_lectern[facing=north]");
            // as ilusões olham para o sul, para o pedregulho atrás delas
            server.runCommand("setblock 1 -60 4 thaumcraft:illusion_block[facing=south]");
            server.runCommand("setblock 2 -60 4 thaumcraft:ethereal_illusion_block[facing=south]");
            server.runCommand("fill 1 -60 6 2 -60 6 minecraft:mossy_cobblestone");
            server.runCommand("setblock 1 -59 4 thaumcraft:illusion_block[facing=south]");
            server.runCommand("setblock 3 -60 4 thaumcraft:slipstream_generator");
            server.runOnServer(s -> {
                var nível = s.overworld();
                if (!(nível.getBlockEntity(new BlockPos(-2, -60, 4)) instanceof EverstoneBlockEntity tijolos)
                        || !(nível.getBlockEntity(new BlockPos(-1, -60, 4)) instanceof EverstoneBlockEntity quebrada)) {
                    throw new AssertionError("as Pedras Eternas deviam estar no chão");
                }
                tijolos.setFacade(Blocks.BRICKS.defaultBlockState());
                quebrada.crumble();
                if (!(nível.getBlockEntity(new BlockPos(0, -60, 4)) instanceof ArcaneLecternBlockEntity atril)) {
                    throw new AssertionError("o atril devia estar no chão");
                }
                atril.setBook(new ItemStack(TCItems.THAUMONOMICON));
            });
            // a quebrada só aparece depois da metade do relógio
            context.waitTicks(EverstoneBlockEntity.RECONSTRUCT / 2 + 40);
            context.runOnClient(minecraft -> {
                if (MimicModel.trueSight) throw new AssertionError("ninguém devia estar sob a Visão Verdadeira ainda");
            });
            context.takeScreenshot("arcana_fatia15_blocos");

            server.runCommand("effect give @p thaumcraft:aa_true_sight 60");
            context.waitTicks(30);
            context.runOnClient(minecraft -> {
                if (!MimicModel.trueSight) throw new AssertionError("a Visão Verdadeira devia ter chegado ao desenho");
            });
            context.takeScreenshot("arcana_fatia15_visao_verdadeira");
            server.runCommand("effect clear @p thaumcraft:aa_true_sight");

            // a tela da porta selada, com um feitiço-senha
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                if (!(s.overworld().getBlockEntity(new BlockPos(-5, -60, 4)) instanceof SpellSealedDoorBlockEntity porta)) {
                    throw new AssertionError("a porta selada devia estar no chão");
                }
                porta.setItem(SpellSealedDoorBlockEntity.SPELL, SpellItem.write(new ItemStack(ArcanaItems.SPELL),
                        Spell.of(Shapes.TOUCH, Essences.LIGHT)));
                porta.setItem(0, new ItemStack(ArcanaItems.RUNES.get(net.minecraft.world.item.DyeColor.PURPLE)));
                jogador.openMenu(porta);
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.RuneLockScreen.Sealed)) {
                    throw new AssertionError("a porta selada devia abrir a tela dela");
                }
            });
            context.takeScreenshot("arcana_porta_selada_tela");
        }
    }
}
