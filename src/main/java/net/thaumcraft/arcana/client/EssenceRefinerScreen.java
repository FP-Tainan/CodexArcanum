package net.thaumcraft.arcana.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.EssenceRefinerMenu;
import org.joml.Matrix3x2fStack;

/**
 * A tela do Refinador de Essência: o {@code GuiEssenceRefiner} da 1.4.0.009.
 *
 * <p>A folha tem 176 por <b>232</b>, e por cima da cruz há um <b>anel</b> de 108 pixels, meio transparente.
 * Ele <b>gira</b> — um vigésimo de grau por quadro, como no original — enquanto há refinação e a rede dá o
 * bastante, e <b>muda de cor</b> com o progresso: começa ciano e acaba violeta. Se a refinação estiver
 * parada por falta de Etherium, o anel <b>pisca a vermelho</b>, meio segundo aceso e meio apagado.
 *
 * <p>O original rodava a textura dentro do quadrado; aqui roda-se o quadrado, que num anel redondo dá no mesmo.
 */
public class EssenceRefinerScreen extends AbstractContainerScreen<EssenceRefinerMenu> {
    private static final Identifier FOLHA = Thaumcraft.id("textures/gui/gui_essence_refiner.png");
    private static final Identifier ANEL = Thaumcraft.id("textures/gui/gui_essence_refiner_ring.png");

    private static final int ANEL_X = 34;
    private static final int ANEL_Y = 28;
    private static final int ANEL_LADO = 108;
    private static final int ANEL_TEXTURA = 106;

    /** Os graus que o anel já rodou. */
    private float rotação;

    public EssenceRefinerScreen(EssenceRefinerMenu menu, Inventory mochila, Component título) {
        super(menu, mochila, título, 176, 232);
        // o original não escreve rótulo nenhum nesta tela
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    /** A cor do anel: a conta do original, de ciano a violeta, ou o vermelho do aviso. */
    public static int ringColour(float progresso, boolean refina, boolean energia, long milissegundos) {
        if (refina && !energia && (milissegundos / 50L) % 20L < 10L) return ARGB.colorFromFloat(0.5f, 1.0f, 0.0f, 0.0f);
        return ARGB.colorFromFloat(0.5f,
                0.094117f + 0.3647f * progresso,
                0.878431f - 0.84705f * progresso,
                0.858823f - 0.29803f * progresso);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, FOLHA, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);

        float progresso = this.menu.progress();
        if (progresso > 0.0f && this.menu.powered()) this.rotação += 0.05f;
        int cor = ringColour(progresso, this.menu.refining(), this.menu.powered(), net.minecraft.util.Util.getMillis());

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(this.leftPos + ANEL_X + ANEL_LADO / 2.0f, this.topPos + ANEL_Y + ANEL_LADO / 2.0f);
        pose.rotate((float) Math.toRadians(this.rotação));
        graphics.blit(GuiPipeline.TEXTURED, ANEL, -ANEL_LADO / 2, -ANEL_LADO / 2, 0, 0, ANEL_LADO, ANEL_LADO,
                ANEL_TEXTURA, ANEL_TEXTURA, ANEL_TEXTURA, ANEL_TEXTURA, cor);
        pose.popMatrix();
    }
}
