package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.ManaPotionItem;

/** As poções, os feixes, o bolo, o martini e a Poção de Etherium no inventário, com os efeitos novos ao lado. */
public class ArcanaManaItemsClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode survival @p");
            server.runCommand("time set noon");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var mochila = jogador.getInventory();
                mochila.clearContent();
                int i = 0;
                for (var qual : ManaPotionItem.Tier.values()) {
                    mochila.setItem(i, new ItemStack(ArcanaItems.MANA_POTIONS.get(qual)));
                    mochila.setItem(9 + i, new ItemStack(ArcanaItems.MANA_POTION_BUNDLES.get(qual)));
                    i++;
                }
                var usado = new ItemStack(ArcanaItems.MANA_POTION_BUNDLES.get(ManaPotionItem.Tier.EPIC));
                usado.setDamageValue(1);
                mochila.setItem(14, usado);
                mochila.setItem(5, new ItemStack(ArcanaItems.MANA_CAKE, 3));
                mochila.setItem(6, new ItemStack(ArcanaItems.MANA_MARTINI));
                mochila.setItem(7, new ItemStack(ArcanaItems.INFUSED_ETHERIUM_POTION));
                jogador.addEffect(new MobEffectInstance(ArcanaEffects.MANA_BOOST, 6000, 1));
                jogador.addEffect(new MobEffectInstance(ArcanaEffects.CLARITY, 140, 0));
                jogador.addEffect(new MobEffectInstance(ArcanaEffects.AGILITY, 600, 0));
                jogador.addEffect(new MobEffectInstance(ArcanaEffects.BURNOUT_REDUCTION, 300, 0));
                jogador.addEffect(new MobEffectInstance(ArcanaEffects.MANA_REGEN, 600, 1));
            });
            context.waitTicks(20);
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(
                    new net.minecraft.client.gui.screens.inventory.InventoryScreen(minecraft.player)));
            context.waitTicks(10);
            context.takeScreenshot("arcana_mana_itens");
        }
    }
}
