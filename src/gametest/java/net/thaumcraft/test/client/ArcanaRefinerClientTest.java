package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.machine.EssenceRefinerBlockEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.world.ArcanaFlowersFeature;
import net.thaumcraft.world.WitchwoodTrees;

/**
 * A madeira-de-bruxa e o Refinador vistos de perto: a árvore grande com o Aum ao pé e uma poça de Etherium
 * Líquido ao lado, o Refinador a trabalhar, as essências na barra, e a tela com o anel a rodar.
 */
public class ArcanaRefinerClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("weather clear");
            server.runCommand("tp @p ~ ~40 ~ 180 10");

            // num terraço no ar, para o terreno não tapar nada: a árvore, a poça e as flores
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                // a voar, para ficar onde o pôs o tp
                jogador.getAbilities().flying = true;
                jogador.onUpdateAbilities();
                ServerLevel nível = (ServerLevel) jogador.level();
                BlockPos pé = jogador.blockPosition();
                BlockPos chão = pé.below();
                for (int x = -9; x <= 9; x++) {
                    for (int z = -22; z <= 2; z++) {
                        nível.setBlock(chão.offset(x, 0, z), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                BlockPos árvore = pé.north(14);
                for (int i = 0; i < 40 && !nível.getBlockState(árvore).is(ArcanaBlocks.WITCHWOOD_LOG); i++) {
                    WitchwoodTrees.huge(nível, nível.getRandom(), árvore);
                }
                ArcanaFlowersFeature.clump(nível, nível.getRandom(), árvore, ArcanaBlocks.AUM);
                BlockPos poça = chão.north(6).east(4);
                for (int x = 0; x < 2; x++) {
                    for (int z = 0; z < 2; z++) {
                        nível.setBlock(poça.offset(x, 0, z), ArcanaBlocks.LIQUID_ETHERIUM.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                BlockPos muda = chão.north(6).east(3);
                nível.setBlock(muda.above(), ArcanaBlocks.WITCHWOOD_SAPLING.defaultBlockState(), Block.UPDATE_ALL);
                // a Wakebloom na água e a Raiz de Tarma na pedra
                BlockPos água = chão.north(5).west(4);
                nível.setBlock(água, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
                nível.setBlock(água.above(), ArcanaBlocks.WAKEBLOOM.defaultBlockState(), Block.UPDATE_ALL);
                BlockPos pedra = chão.north(4).west(2);
                nível.setBlock(pedra, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
                nível.setBlock(pedra.above(), ArcanaBlocks.TARMA_ROOT.defaultBlockState(), Block.UPDATE_ALL);
            });
            context.waitTicks(40);
            context.takeScreenshot("arcana_madeira_de_bruxa");

            // o Refinador num pedestal, com cinza para três essências
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ServerLevel nível = (ServerLevel) jogador.level();
                BlockPos onde = jogador.blockPosition().north(3);
                nível.setBlock(onde, ArcanaBlocks.ESSENCE_REFINER.defaultBlockState()
                        .setValue(net.thaumcraft.arcana.machine.EssenceRefinerBlock.FACING, net.minecraft.core.Direction.SOUTH),
                        Block.UPDATE_ALL);
                if (nível.getBlockEntity(onde) instanceof EssenceRefinerBlockEntity refinador) {
                    for (int i = 0; i < 5; i++) {
                        refinador.setItem(i, new ItemStack(ArcanaItems.MATERIALS.get("arcane_ash"), 3));
                    }
                    PowerNodes.of(nível).setPower(onde, refinador, PowerType.NEUTRAL, EssenceRefinerBlockEntity.CAPACITY);
                }
            });
            server.runCommand("execute as @p at @s run tp @s ~ ~ ~ 180 25");
            context.waitTicks(30);
            context.takeScreenshot("arcana_refinador");

            // as treze essências, o cristal e o balde
            String[] coisas = {"arcane_essence", "earth_essence", "air_essence", "fire_essence", "water_essence",
                    "nature_essence", "pure_essence", "deficit_crystal", "bucket_liquid_etherium"};
            for (int i = 0; i < coisas.length; i++) {
                server.runCommand("item replace entity @p hotbar." + i + " with thaumcraft:" + coisas[i]);
            }
            String[] mais = {"ice_essence", "lightning_essence", "life_essence", "ender_essence",
                    "high_essence_core", "base_essence_core", "focus_player"};
            for (int i = 0; i < mais.length; i++) {
                server.runCommand("item replace entity @p inventory." + i + " with thaumcraft:" + mais[i]);
            }
            context.waitTicks(20);
            context.takeScreenshot("arcana_essencias");

            // e a tela, com a refinação a meio
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ServerLevel nível = (ServerLevel) jogador.level();
                BlockPos onde = jogador.blockPosition().north(3);
                if (nível.getBlockEntity(onde) instanceof EssenceRefinerBlockEntity refinador) {
                    PowerNodes.of(nível).setPower(onde, refinador, PowerType.NEUTRAL, EssenceRefinerBlockEntity.CAPACITY);
                    refinador.setItem(EssenceRefinerBlockEntity.SLOT_RUNE_FIRST + 1,
                            new ItemStack(ArcanaItems.RUNES.get(net.minecraft.world.item.DyeColor.GREEN)));
                    jogador.openMenu(refinador);
                }
            });
            context.waitTicks(60);
            context.takeScreenshot("arcana_refinador_tela");
        }
    }
}
