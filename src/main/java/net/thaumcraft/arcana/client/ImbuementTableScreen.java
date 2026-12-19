package net.thaumcraft.arcana.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.armor.Imbuement;
import net.thaumcraft.arcana.armor.ImbuementTableMenu;
import net.thaumcraft.arcana.armor.Imbuements;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A tela da Mesa de Imbuir: o {@code GuiArmorImbuer}.
 *
 * <p>Quatro linhas, uma por nível, e em cada uma as imbuições que cabem na peça da mesa. Em <b>cinza</b> as que
 * não se podem escolher; em <b>cor</b> as que se podem, e a já escolhida. Um clique numa colorida imbui.
 *
 * <p>Os ícones ficam <b>por baixo</b> da folha, que tem as molduras vazadas: é assim que o original desenha.
 *
 * <p><b>Desvio declarado.</b> A folha tem uma coluna a mais: o elmo tem cinco imbuições no primeiro nível, e o
 * original desenhava a quinta fora da folha.
 */
public class ImbuementTableScreen extends AbstractContainerScreen<ImbuementTableMenu> {
    private static final Identifier FOLHA = Thaumcraft.id("textures/gui/imbuement_table.png");
    private static final Identifier CORES = Thaumcraft.id("textures/gui/imbuement_icons.png");
    private static final Identifier CINZA = Thaumcraft.id("textures/gui/imbuement_icons_bw.png");

    private static final int ICON_W = 43;
    private static final int ICON_H = 24;
    private static final int START_X = 22;
    private static final int START_Y = 23;
    private static final int STEP_X = 52;
    private static final int STEP_Y = 45;

    public ImbuementTableScreen(ImbuementTableMenu menu, Inventory mochila, Component título) {
        super(menu, mochila, título, ImbuementTableMenu.WIDTH, ImbuementTableMenu.HEIGHT);
        // o original não escreve rótulo nenhum nesta tela
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    /** Uma imbuição na tela: onde está, e se se pode escolher. */
    private record Posta(Imbuement qual, int x, int y, boolean escolhe, boolean escolhida) {
    }

    private List<Posta> postas() {
        List<Posta> lista = new ArrayList<>();
        ItemStack peça = this.menu.piece();
        EquipmentSlot casa = Imbuements.slotOf(peça);
        if (casa == null) return lista;
        boolean criativo = this.minecraft != null && this.minecraft.player != null
                && this.minecraft.player.hasInfiniteMaterials();
        for (int nível = 0; nível < Imbuement.TIERS; nível++) {
            Imbuement já = Imbuements.inTier(peça, nível);
            List<Imbuement> daqui = Imbuement.forTier(nível, casa);
            for (int i = 0; i < daqui.size(); i++) {
                Imbuement qual = daqui.get(i);
                lista.add(new Posta(qual, this.leftPos + START_X + STEP_X * i, this.topPos + START_Y + STEP_Y * nível,
                        Imbuements.canImbue(peça, qual, criativo), já == qual));
            }
        }
        return lista;
    }

    private static @Nullable Posta sob(List<Posta> postas, double x, double y) {
        for (Posta posta : postas) {
            if (x >= posta.x() && x <= posta.x() + ICON_W && y >= posta.y() && y <= posta.y() + ICON_H) return posta;
        }
        return null;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        List<Posta> postas = this.postas();
        // o fundo das molduras é preto, como o retângulo que o original pinta por baixo de tudo
        for (int nível = 0; nível < Imbuement.TIERS; nível++) {
            for (int i = 0; i < 5; i++) {
                int x = this.leftPos + START_X + STEP_X * i, y = this.topPos + START_Y + STEP_Y * nível;
                graphics.fill(x, y, x + ICON_W, y + ICON_H, 0xFF000000);
            }
        }
        for (Posta posta : postas) {
            Identifier folha = posta.escolhe() || posta.escolhida() ? CORES : CINZA;
            int u = posta.qual().icon() % 5 * ICON_W, v = posta.qual().icon() / 5 * ICON_H;
            graphics.blit(GuiPipeline.TEXTURED, folha, posta.x(), posta.y(), u, v, ICON_W, ICON_H, 256, 256);
        }
        graphics.blit(GuiPipeline.TEXTURED, FOLHA, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, ImbuementTableMenu.WIDTH, ImbuementTableMenu.HEIGHT);

        Posta posta = sob(postas, graphics.mouseX(), graphics.mouseY());
        if (posta == null) return;
        List<Component> linhas = new ArrayList<>();
        linhas.add(Component.translatable(posta.qual().key()));
        if (posta.escolhida()) {
            linhas.add(Component.translatable("tc.imbuement.taken").withStyle(ChatFormatting.GRAY));
        } else {
            linhas.add(Component.translatable("tc.imbuement.cost", posta.qual().cost())
                    .withStyle(posta.escolhe() ? ChatFormatting.GRAY : ChatFormatting.RED));
        }
        graphics.setComponentTooltipForNextFrame(this.font, linhas, graphics.mouseX(), graphics.mouseY());
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent evento, boolean duplo) {
        Posta posta = sob(this.postas(), evento.x(), evento.y());
        if (posta != null && posta.escolhe() && this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, posta.qual().ordinal());
            return true;
        }
        return super.mouseClicked(evento, duplo);
    }
}
