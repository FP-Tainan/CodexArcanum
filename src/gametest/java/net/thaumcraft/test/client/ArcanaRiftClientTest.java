package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.RiftStorage;
import net.thaumcraft.arcana.RiftStorageEntity;

/** A Fenda no ar, e o depósito de seis fileiras aberto por ela. */
public class ArcanaRiftClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("tp @p 0 -60 0 0 0");
            context.waitTicks(20);

            RiftStorageEntity[] fenda = new RiftStorageEntity[1];
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var level = (net.minecraft.server.level.ServerLevel) jogador.level();
                fenda[0] = RiftStorageEntity.open(level, jogador.position().add(0.0, 0.5, 3.0), 3);
                NonNullList<ItemStack> casas = NonNullList.withSize(RiftStorage.SIZE, ItemStack.EMPTY);
                casas.set(0, new ItemStack(Items.DIAMOND, 12));
                casas.set(4, new ItemStack(Items.ENDER_PEARL, 3));
                casas.set(30, new ItemStack(Items.BOOK));
                casas.set(53, new ItemStack(Items.EMERALD, 64));
                RiftStorage.set(jogador, casas);
            });
            // ela cresce em dois segundos e meio
            context.waitTicks(80);
            context.takeScreenshot("arcana_fenda");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                fenda[0].interact(jogador, InteractionHand.MAIN_HAND, fenda[0].position());
            });
            context.waitTicks(10);
            context.runOnClient(minecraft -> {
                if (!(minecraft.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen)) {
                    throw new AssertionError("a Fenda devia abrir o depósito");
                }
            });
            context.takeScreenshot("arcana_fenda_deposito");
        }
    }
}
