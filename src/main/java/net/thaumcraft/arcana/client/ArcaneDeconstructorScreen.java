package net.thaumcraft.arcana.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.ArcaneDeconstructorMenu;

/**
 * A tela do Desconstrutor Arcano: o {@code GuiArcaneDeconstructor} da 1.4.0.009.
 *
 * <p>176 por <b>198</b>, com o mostrador de dezoito pixels em (79, 65) a encher de cima para baixo.
 */
public class ArcaneDeconstructorScreen extends AbstractContainerScreen<ArcaneDeconstructorMenu> {
    private static final Identifier FOLHA = Thaumcraft.id("textures/gui/gui_arcane_deconstructor.png");

    private static final int BAR_X = 79;
    private static final int BAR_Y = 65;
    private static final int BAR_W = 17;
    private static final int BAR_H = 18;
    private static final int BAR_U = 176;

    public ArcaneDeconstructorScreen(ArcaneDeconstructorMenu menu, Inventory mochila, Component título) {
        super(menu, mochila, título, 176, 198);
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        int rato = graphics.mouseX(), ratoY = graphics.mouseY(); float parcial = graphics.partialTicks();
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, FOLHA, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);

        int quanto = Math.round(BAR_H * this.menu.progress());
        if (quanto <= 0) return;
        graphics.blit(GuiPipeline.TEXTURED, FOLHA,
                this.leftPos + BAR_X, this.topPos + BAR_Y, BAR_U, 0, BAR_W, quanto, 256, 256);
    }
}
