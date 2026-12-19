package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.keystone.KeystoneChestBlockEntity;
import net.thaumcraft.arcana.keystone.KeystoneMenus;
import net.thaumcraft.arcana.keystone.KeystoneReceptacleBlock;
import net.thaumcraft.arcana.keystone.KeystoneReceptacleBlockEntity;
import net.thaumcraft.arcana.keystone.SeerStoneBlockEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;

import java.util.List;

/** Os blocos de Pedra-Chave postos, o portal aceso, o olho da Pedra-Vidente aberto, e as telas da pedra e do baú. */
public class ArcanaKeystoneClientTest implements FabricClientGameTest {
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

            // a fileira: porta, alçapão, baú, barreira e pedra-vidente
            server.runCommand("tp @p 0 -60 0 180 20");
            server.runCommand("setblock -3 -60 -4 thaumcraft:keystone_door[half=lower,facing=south]");
            server.runCommand("setblock -3 -59 -4 thaumcraft:keystone_door[half=upper,facing=south]");
            server.runCommand("setblock -2 -60 -4 thaumcraft:keystone_trapdoor[half=bottom,facing=south]");
            server.runCommand("setblock -1 -60 -4 thaumcraft:keystone_chest[facing=south]");
            server.runCommand("setblock 0 -60 -4 thaumcraft:astral_barrier");
            server.runCommand("setblock 2 -60 -4 thaumcraft:arcane_seer_stone[facing=up]");
            server.runOnServer(s -> {
                ServerLevel nível = s.overworld();
                if (!(nível.getBlockEntity(new BlockPos(2, -60, -4)) instanceof SeerStoneBlockEntity pedra)) {
                    throw new AssertionError("a pedra-vidente devia estar no chão");
                }
                pedra.setItem(0, new ItemStack(ArcanaItems.FOCI.get("focus_lesser")));
                pedra.setItem(1, new ItemStack(ArcanaItems.FOCI.get("focus_creature")));
                PowerNodes.of(nível).setPower(pedra.getBlockPos(), pedra, PowerType.LIGHT, 100.0f);
                var porco = EntityTypes.PIG.create(nível, EntitySpawnReason.COMMAND);
                porco.snapTo(4.5, -60.0, -7.5);
                porco.setNoAi(true);
                nível.addFreshEntity(porco);
            });
            context.waitTicks(50);
            server.runOnServer(s -> {
                if (!(s.overworld().getBlockEntity(new BlockPos(2, -60, -4)) instanceof SeerStoneBlockEntity pedra) || !pedra.seeing()) {
                    throw new AssertionError("a pedra-vidente devia ver o porco");
                }
            });
            context.takeScreenshot("arcana_pedras_chave_blocos");

            // o portal aceso, no alto do arco de tijolos
            server.runOnServer(s -> {
                ServerLevel nível = s.overworld();
                BlockPos topo = new BlockPos(0, -56, -8);
                Direction lado = Direction.SOUTH.getClockWise();
                BlockState tijolo = Blocks.STONE_BRICKS.defaultBlockState();
                BlockState degrau = Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
                for (int sinal = -1; sinal <= 1; sinal += 2) {
                    nível.setBlockAndUpdate(topo.relative(lado, sinal), tijolo);
                    nível.setBlockAndUpdate(topo.relative(lado, sinal).below(1), degrau);
                    nível.setBlockAndUpdate(topo.relative(lado, 2 * sinal).below(1), tijolo);
                    nível.setBlockAndUpdate(topo.relative(lado, 2 * sinal).below(2), tijolo);
                    nível.setBlockAndUpdate(topo.relative(lado, 2 * sinal).below(3), tijolo);
                    nível.setBlockAndUpdate(topo.relative(lado, sinal).below(3), degrau);
                }
                for (int l = -2; l <= 2; l++) nível.setBlockAndUpdate(topo.relative(lado, l).below(4), tijolo);
                nível.setBlockAndUpdate(topo, ArcanaBlocks.KEYSTONE_RECEPTACLE.defaultBlockState()
                        .setValue(KeystoneReceptacleBlock.FACING, Direction.SOUTH));
                if (!(nível.getBlockEntity(topo) instanceof KeystoneReceptacleBlockEntity portal)) {
                    throw new AssertionError("o receptáculo devia estar no alto do arco");
                }
                PowerNodes.of(nível).setPower(topo, portal, PowerType.NEUTRAL, 1000.0f);
                if (!portal.canActivate()) throw new AssertionError("o portal devia poder acender");
                portal.setActive(0L);
            });
            server.runCommand("tp @p 0 -60 -1 180 -5");
            context.waitTicks(30);
            context.takeScreenshot("arcana_portal_aceso");

            // a tela do baú, com as runas na fechadura
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                if (!(s.overworld().getBlockEntity(new BlockPos(-1, -60, -4)) instanceof KeystoneChestBlockEntity baú)) {
                    throw new AssertionError("o baú devia estar no chão");
                }
                baú.setItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
                baú.setItem(KeystoneChestBlockEntity.STORAGE, new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED)));
                baú.setItem(KeystoneChestBlockEntity.STORAGE + 1, new ItemStack(ArcanaItems.RUNES.get(DyeColor.BLUE)));
                jogador.openMenu(baú);
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.RuneLockScreen.Chest)) {
                    throw new AssertionError("o baú devia abrir a tela dele");
                }
            });
            context.takeScreenshot("arcana_bau_tela");
            context.runOnClient(minecraft -> minecraft.player.closeContainer());
            context.waitTicks(5);

            // e a tela da Pedra-Chave, com duas runas gravadas
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ItemStack pedra = new ItemStack(ArcanaItems.KEYSTONE);
                pedra.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(
                        new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED)), new ItemStack(ArcanaItems.RUNES.get(DyeColor.BLUE)))));
                jogador.getInventory().setItem(0, pedra);
                jogador.getInventory().setSelectedSlot(0);
                jogador.getInventory().setItem(9, new ItemStack(ArcanaItems.RUNES.get(DyeColor.GREEN), 8));
                jogador.openMenu(new SimpleMenuProvider((id, mochila, gente) -> new KeystoneMenus.Stone(id, mochila, 0),
                        Component.translatable("container.thaumcraft.keystone")));
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.RuneLockScreen.Stone)) {
                    throw new AssertionError("a pedra devia abrir a tela dela");
                }
            });
            context.takeScreenshot("arcana_pedra_chave_tela");
        }
    }
}
