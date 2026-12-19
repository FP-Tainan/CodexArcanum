package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.SkillTree;
import net.thaumcraft.arcana.utility.ArcanaBagMenu;
import net.thaumcraft.arcana.utility.MagiciansWorkbenchBlockEntity;

import java.util.List;

/** A Bancada do Mago posta e aberta, a bolsa de runas aberta, e os utensílios novos na barra. */
public class ArcanaUtilityClientTest implements FabricClientGameTest {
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

            server.runCommand("tp @p 0 -60 0 180 25");
            server.runCommand("setblock 0 -60 -3 thaumcraft:magicians_workbench[facing=south]");
            server.runCommand("setblock -2 -60 -3 thaumcraft:magicians_workbench[facing=east]");
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var mochila = jogador.getInventory();
                mochila.setItem(0, new ItemStack(ArcanaItems.RUNE_BAG));
                mochila.setItem(1, new ItemStack(ArcanaItems.ESSENCE_BAG));
                mochila.setItem(2, new ItemStack(ArcanaItems.JOURNAL));
                mochila.setItem(3, new ItemStack(ArcanaItems.AFFINITY_TOMES.get(Affinity.NONE)));
                mochila.setItem(4, new ItemStack(ArcanaItems.AFFINITY_TOMES.get(Affinity.FIRE)));
                mochila.setItem(5, new ItemStack(ArcanaItems.INFINITY_ORBS.get(SkillTree.Point.BLUE)));
                mochila.setItem(6, new ItemStack(ArcanaItems.INFINITY_ORBS.get(SkillTree.Point.GREEN)));
                mochila.setItem(7, new ItemStack(ArcanaItems.INFINITY_ORBS.get(SkillTree.Point.RED)));
                mochila.setItem(8, new ItemStack(ArcanaItems.MAGITECH_STAFF));
                mochila.setItem(9, new ItemStack(ArcanaItems.WORKBENCH_UPGRADE));
                mochila.setSelectedSlot(8);
            });
            context.waitTicks(20);
            context.takeScreenshot("arcana_bancada_e_utensilios");

            // a bancada aberta, melhorada, com uma grade montada e duas lembranças
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                if (!(s.overworld().getBlockEntity(new BlockPos(0, -60, -3)) instanceof MagiciansWorkbenchBlockEntity bancada)) {
                    throw new AssertionError("a bancada devia estar no chão");
                }
                bancada.upgrade();
                bancada.setItem(0, new ItemStack(Items.OAK_LOG));
                for (int i = 0; i < 9; i++) bancada.setItem(MagiciansWorkbenchBlockEntity.SECOND + i, new ItemStack(Items.COBBLESTONE));
                bancada.setItem(MagiciansWorkbenchBlockEntity.SECOND + 4, ItemStack.EMPTY);
                bancada.setItem(MagiciansWorkbenchBlockEntity.STORAGE_START, new ItemStack(Items.OAK_LOG, 32));
                bancada.setItem(MagiciansWorkbenchBlockEntity.STORAGE_START + 1, new ItemStack(Items.COBBLESTONE, 64));
                bancada.setItem(MagiciansWorkbenchBlockEntity.RUNES_START, new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED)));
                bancada.remember(new ItemStack(Items.OAK_PLANKS, 4), List.of(new ItemStack(Items.OAK_LOG)), false);
                bancada.remember(new ItemStack(Items.STICK, 4), List.of(new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY,
                        new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY), true);
                bancada.toggleLock(1);
                jogador.openMenu(bancada);
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.MagiciansWorkbenchScreen tela)) {
                    throw new AssertionError("a bancada devia abrir a tela dela");
                }
                if (tela.getMenu().memory().size() != 2) throw new AssertionError("a tela devia ver as duas lembranças");
                if (!tela.getMenu().upgraded()) throw new AssertionError("a tela devia ver a melhoria");
            });
            context.takeScreenshot("arcana_bancada_tela");
            context.runOnClient(minecraft -> minecraft.player.closeContainer());
            context.waitTicks(5);

            // e a bolsa de runas aberta
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ItemStack bolsa = new ItemStack(ArcanaItems.RUNE_BAG);
                bolsa.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(
                        new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED), 8), new ItemStack(ArcanaItems.RUNES.get(DyeColor.BLUE), 3),
                        new ItemStack(ArcanaItems.RUNE_BLANK, 16))));
                jogador.getInventory().setItem(0, bolsa);
                jogador.getInventory().setSelectedSlot(0);
                jogador.openMenu(new SimpleMenuProvider((id, mochila, gente) -> new ArcanaBagMenu.Runes(id, mochila, 0),
                        Component.translatable("item.thaumcraft.rune_bag")));
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.thaumcraft.arcana.client.ArcanaBagScreen.Runes)) {
                    throw new AssertionError("a bolsa devia abrir a tela dela");
                }
            });
            context.takeScreenshot("arcana_bolsa_runas_tela");
        }
    }
}
