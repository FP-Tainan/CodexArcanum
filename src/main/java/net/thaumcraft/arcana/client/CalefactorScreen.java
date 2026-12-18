package net.thaumcraft.arcana.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.CalefactorMenu;

/**
 * A tela do Calefator: o {@code GuiCalefactor} da 1.4.0.009.
 *
 * <p>A folha é alta — 176 por <b>204</b> —, porque o Calefator tem duas fileiras de casas por cima do
 * inventário. O mostrador do cozimento tem <b>dezoito pixels</b> e <b>enche de cima para baixo</b>, que é
 * o que o original desenha: ele cai sobre o que está a cozinhar.
 */
public class CalefactorScreen extends AbstractContainerScreen<CalefactorMenu> {
    private static final Identifier FOLHA = Thaumcraft.id("textures/gui/gui_calefactor.png");

    private static final int BAR_X = 79;
    private static final int BAR_Y = 65;
    private static final int BAR_W = 17;
    private static final int BAR_H = 18;
    private static final int BAR_U = 176;

    public CalefactorScreen(CalefactorMenu menu, Inventory mochila, Component título) {
        super(menu, mochila, título, 176, 204);
        // o original não escreve rótulo nenhum nesta tela
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        int rato = graphics.mouseX(), ratoY = graphics.mouseY(); float parcial = graphics.partialTicks();
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, FOLHA, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);

        int quanto = Math.round(BAR_H * this.menu.cooked());
        if (quanto <= 0) return;
        graphics.blit(GuiPipeline.TEXTURED, FOLHA,
                this.leftPos + BAR_X, this.topPos + BAR_Y, BAR_U, 0, BAR_W, quanto, 256, 256);
    }
}
