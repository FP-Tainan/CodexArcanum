package net.thaumcraft.arcana.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.utility.MagiciansWorkbenchBlockEntity;
import net.thaumcraft.arcana.utility.MagiciansWorkbenchMenu;

import java.util.ArrayList;
import java.util.List;

/**
 * A tela da Bancada do Mago: o {@code GuiMagiciansWorkbench}, montada dos mesmos pedaços da figura do original
 * — o tampo, o depósito, a mochila, a fechadura, as grades e a fileira das lembranças.
 */
public class MagiciansWorkbenchScreen extends AbstractContainerScreen<MagiciansWorkbenchMenu> {
    public static final Identifier FOLHA = Thaumcraft.id("textures/gui/magicians_workbench.png");

    public MagiciansWorkbenchScreen(MagiciansWorkbenchMenu menu, Inventory mochila, Component título) {
        super(menu, mochila, título, 220, 251);
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    private void pedaço(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h) {
        graphics.blit(GuiPipeline.TEXTURED, FOLHA, x, y, u, v, w, h, 256, 256);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int l = this.leftPos, t = this.topPos;
        this.pedaço(graphics, l, t, 0, 0, 166, 136);
        this.pedaço(graphics, l + 166, t, 202, 0, 54, 162);
        this.pedaço(graphics, l + 12, t + 162, 0, 137, 176, 89);
        this.pedaço(graphics, l + 191, t + 172, 178, 0, 24, 72);
        this.pedaço(graphics, l + 18, t + 28, 202, 162, 54, 54);
        this.pedaço(graphics, l + 35, t + 87, 19, 225, 20, 20);
        if (this.menu.upgraded()) this.pedaço(graphics, l + 92, t + 28, 202, 162, 54, 54);
        else this.pedaço(graphics, l + 101, t + 37, 202, 162, 36, 36);
        this.pedaço(graphics, l + 109, t + 87, 19, 225, 20, 20);
        // os dois botões de limpar, um X em cima de cada grade
        this.botão(graphics, l + 40, t + 15);
        this.botão(graphics, l + 114, t + 15);
        List<MagiciansWorkbenchBlockEntity.Memory> lista = this.menu.memory();
        for (int i = 0; i < lista.size(); i++) {
            int x = l + i * 20, y = t + 136;
            this.pedaço(graphics, x, y, 0, 229, 19, 24);
            if (lista.get(i).locked()) this.pedaço(graphics, x + 5, y + 20, 39, 225, 8, 10);
            graphics.item(lista.get(i).output(), l + 1 + i * 20, t + 140);
        }
    }

    private void botão(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 10, y + 10, 0xFF8B8B8B);
        graphics.fill(x + 1, y + 1, x + 10, y + 10, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + 9, y + 9, 0xFFC6C6C6);
        graphics.text(this.font, "X", x + 2, y + 1, 0xFF404040, false);
    }

    /** Qual lembrança está sob o mouse, ou −1. */
    private int lembrançaEm(double mx, double my) {
        int quantas = this.menu.memory().size();
        for (int i = 0; i < quantas; i++) {
            int x = this.leftPos + i * 20, y = this.topPos + 136;
            if (mx >= x && mx < x + 19 && my >= y && my < y + 24) return i;
        }
        return -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mx = graphics.mouseX(), my = graphics.mouseY();
        super.extractRenderState(graphics);
        int qual = this.lembrançaEm(mx, my);
        if (qual < 0) return;
        MagiciansWorkbenchBlockEntity.Memory lembrança = this.menu.memory().get(qual);
        List<Component> linhas = new ArrayList<>();
        if (this.menu.alreadyInGrid(qual)) {
            linhas.add(lembrança.output().getHoverName().copy().withStyle(ChatFormatting.GREEN));
        } else if (this.menu.freeGridFor(qual) == null) {
            linhas.add(Component.translatable("tc.workbench.grid_in_use1").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            linhas.add(Component.translatable("tc.workbench.grid_in_use2").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        } else if (this.menu.hasComponents(qual)) {
            linhas.add(lembrança.output().getHoverName());
        } else {
            linhas.add(lembrança.output().getHoverName().copy().append(" (")
                    .append(Component.translatable("tc.workbench.components_missing")).append(")").withStyle(ChatFormatting.RED));
        }
        linhas.add(Component.translatable(lembrança.locked() ? "tc.workbench.unlock" : "tc.workbench.lock"));
        linhas.add(Component.literal(lembrança.small() ? "(2x2)" : "(3x3)"));
        graphics.setComponentTooltipForNextFrame(this.font, linhas, mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int qual = this.lembrançaEm(mx, my);
        if (qual >= 0) {
            int botão = event.hasShiftDown() ? MagiciansWorkbenchMenu.LOCK + qual : MagiciansWorkbenchMenu.RECALL + qual;
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, botão);
            return true;
        }
        for (int i = 0; i < 2; i++) {
            int x = this.leftPos + (i == 0 ? 40 : 114), y = this.topPos + 15;
            if (mx >= x && mx < x + 10 && my >= y && my < y + 10) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                        i == 0 ? MagiciansWorkbenchMenu.CLEAR_FIRST : MagiciansWorkbenchMenu.CLEAR_SECOND);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

}
