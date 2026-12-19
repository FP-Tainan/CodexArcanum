package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlock;
import net.thaumcraft.arcana.flicker.CrystalMarkerType;
import net.thaumcraft.arcana.flicker.FlickerEntity;
import net.thaumcraft.arcana.flicker.FlickerHabitatBlock;
import net.thaumcraft.arcana.flicker.FlickerHabitatBlockEntity;

/** Os Flickers no mundo (o bicho, o habitat com reforço, a isca e os cristais num baú) e os itens no inventário. */
public class ArcanaFlickersClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var level = jogador.level();
                BlockPos pé = jogador.blockPosition();
                BlockPos base = pé.offset(0, 0, 4);
                jogador.snapTo(pé.getX() + 0.5, pé.getY(), pé.getZ() + 0.5, 0.0f, 20.0f);

                BlockPos casa = base.offset(-1, 0, 0);
                level.setBlock(casa, ArcanaBlocks.FLICKER_HABITAT.defaultBlockState(), 3);
                FlickerHabitatBlock.decide(level, casa);
                BlockPos reforço = casa.offset(0, 1, 0);
                level.setBlock(reforço, ArcanaBlocks.FLICKER_HABITAT.defaultBlockState(), 3);
                FlickerHabitatBlock.decide(level, reforço);
                if (level.getBlockEntity(casa) instanceof FlickerHabitatBlockEntity h) {
                    h.setItem(new ItemStack(ArcanaItems.FLICKER_FOCI.get("natures_bounty")));
                }
                if (level.getBlockEntity(reforço) instanceof FlickerHabitatBlockEntity h) {
                    h.setItem(new ItemStack(ArcanaItems.FLICKER_JARS.get(Affinity.FIRE)));
                }

                level.setBlock(base.offset(1, 0, 0), ArcanaBlocks.FLICKER_LURE.defaultBlockState(), 3);

                BlockPos baú = base.offset(3, 0, 0);
                level.setBlock(baú, Blocks.CHEST.defaultBlockState(), 3);
                level.setBlock(baú.above(), ArcanaBlocks.CRYSTAL_MARKERS.get(CrystalMarkerType.IMPORT).defaultBlockState()
                        .setValue(CrystalMarkerBlock.ATTACHED, Direction.DOWN), 3);
                level.setBlock(baú.north(), ArcanaBlocks.CRYSTAL_MARKERS.get(CrystalMarkerType.REGULATE_MULTI).defaultBlockState()
                        .setValue(CrystalMarkerBlock.ATTACHED, Direction.SOUTH), 3);
                level.setBlock(baú.west(), ArcanaBlocks.CRYSTAL_MARKERS.get(CrystalMarkerType.EXPORT).defaultBlockState()
                        .setValue(CrystalMarkerBlock.ATTACHED, Direction.EAST), 3);

                FlickerEntity bicho = FlickerEntity.spawn(level, Vec3.atCenterOf(base.offset(-3, 1, 0)), Affinity.ARCANE);
                bicho.setNoAi(true);
                FlickerEntity outro = FlickerEntity.spawn(level, Vec3.atCenterOf(base.offset(-3, 1, -1)), Affinity.NATURE);
                outro.setNoAi(true);
            });
            context.waitTicks(40);
            context.takeScreenshot("arcana_flickers_mundo");
            server.runCommand("gamemode survival @p");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var mochila = jogador.getInventory();
                mochila.clearContent();
                int i = 0;
                mochila.setItem(i++, new ItemStack(ArcanaItems.FLICKER_JAR));
                for (var jarro : ArcanaItems.FLICKER_JARS.values()) mochila.setItem(i++, new ItemStack(jarro));
                for (var foco : ArcanaItems.FLICKER_FOCI.values()) mochila.setItem(i++, new ItemStack(foco));
                mochila.setItem(i++, new ItemStack(ArcanaItems.RUNE_BLANK));
                for (var runa : ArcanaItems.RUNES.values()) {
                    if (i < 36) mochila.setItem(i++, new ItemStack(runa));
                }
            });
            context.waitTicks(10);
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(
                    new net.minecraft.client.gui.screens.inventory.InventoryScreen(minecraft.player)));
            context.waitTicks(10);
            context.takeScreenshot("arcana_flickers_itens");
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(null));

            server.runOnServer(s -> {
                var mochila = s.getPlayerList().getPlayers().getFirst().getInventory();
                mochila.clearContent();
                int i = 0;
                mochila.setItem(i++, new ItemStack(ArcanaBlocks.FLICKER_HABITAT));
                mochila.setItem(i++, new ItemStack(ArcanaBlocks.FLICKER_LURE));
                for (var cristal : ArcanaBlocks.CRYSTAL_MARKERS.values()) mochila.setItem(i++, new ItemStack(cristal));
                for (var runa : ArcanaItems.RUNES.values()) mochila.setItem(i++, new ItemStack(runa));
            });
            context.waitTicks(10);
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(
                    new net.minecraft.client.gui.screens.inventory.InventoryScreen(minecraft.player)));
            context.waitTicks(10);
            context.takeScreenshot("arcana_flickers_blocos");
        }
    }
}
