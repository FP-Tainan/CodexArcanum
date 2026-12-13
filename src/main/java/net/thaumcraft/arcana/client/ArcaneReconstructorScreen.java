package net.thaumcraft.arcana.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.ArcaneReconstructorMenu;

/**
 * A tela do Reconstrutor Arcano: o {@code GuiArcaneReconstructor} da 1.4.0.009.
 *
 * <p>176 por <b>200</b>, e <b>sem mostrador nenhum</b>: o original desenha só a folha. Quem quiser saber
 * se ele está a trabalhar olha para os anéis.
 */
public class ArcaneReconstructorScreen extends AbstractContainerScreen<ArcaneReconstructorMenu> {
    private static final Identifier FOLHA = Thaumcraft.id("textures/gui/gui_arcane_reconstructor.png");

    public ArcaneReconstructorScreen(ArcaneReconstructorMenu menu, Inventory mochila, Component título) {
        super(menu, mochila, título, 176, 200);
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int rato, int ratoY, float parcial) {
        super.extractBackground(graphics, rato, ratoY, parcial);
        graphics.blit(RenderPipelines.GUI_TEXTURED, FOLHA, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);
    }
}
