package net.thaumcraft.arcana.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.utility.ArcanaBagMenu;

/** As telas das duas bolsas: o {@code GuiRuneBag} e o {@code GuiEssenceBag}, com as figuras do original. */
public class ArcanaBagScreen<M extends ArcanaBagMenu> extends AbstractContainerScreen<M> {
    private final Identifier folha;

    public ArcanaBagScreen(M menu, Inventory mochila, Component título, Identifier folha, int largura) {
        super(menu, mochila, título, largura, 140);
        this.folha = folha;
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, this.folha, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

    public static class Runes extends ArcanaBagScreen<ArcanaBagMenu.Runes> {
        public Runes(ArcanaBagMenu.Runes m, Inventory i, Component t) {
            super(m, i, t, Thaumcraft.id("textures/gui/rune_bag.png"), 175);
        }
    }

    public static class Essences extends ArcanaBagScreen<ArcanaBagMenu.Essences> {
        public Essences(ArcanaBagMenu.Essences m, Inventory i, Component t) {
            super(m, i, t, Thaumcraft.id("textures/gui/essence_bag.png"), 176);
        }
    }
}
