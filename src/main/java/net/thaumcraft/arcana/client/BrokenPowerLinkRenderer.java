package net.thaumcraft.arcana.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.machine.BrokenPowerLinkBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O Elo Partido visto pelos <b>Óculos Magitécnicos</b>: o {@code RenderBrokenPowerLink} do
 * {@code SimpleBlockRenderHandler}, um cubo inteiro com a textura do {@code BrokenNodeBlock}, só para quem tem os
 * óculos na cabeça. Para os outros não se desenha nada.
 */
public class BrokenPowerLinkRenderer implements BlockEntityRenderer<BrokenPowerLinkBlockEntity, BrokenPowerLinkRenderer.State> {
    public static final Identifier TEXTURE = Thaumcraft.id("textures/block/broken_power_link.png");

    public static class State extends BlockEntityRenderState {
        boolean visto;
    }

    public BrokenPowerLinkRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BrokenPowerLinkBlockEntity elo, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(elo, estado, parcial, câmara, migalhas);
        var eu = Minecraft.getInstance().player;
        estado.visto = eu != null && Imbuements.seesPower(eu);
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        if (!estado.visto) return;
        int luz = estado.lightCoords;
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucentCull(TEXTURE), (m, b) -> {
            // as seis faces, de fora para dentro
            face(m, b, luz, 0, 0, 1, new float[][]{{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}});
            face(m, b, luz, 0, 0, -1, new float[][]{{1, 0, 0}, {0, 0, 0}, {0, 1, 0}, {1, 1, 0}});
            face(m, b, luz, 1, 0, 0, new float[][]{{1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}});
            face(m, b, luz, -1, 0, 0, new float[][]{{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}});
            face(m, b, luz, 0, 1, 0, new float[][]{{0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}});
            face(m, b, luz, 0, -1, 0, new float[][]{{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}});
        });
    }

    private static final float[][] UV = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};

    private static void face(PoseStack.Pose m, VertexConsumer b, int luz, float nx, float ny, float nz, float[][] cantos) {
        for (int i = 0; i < 4; i++) {
            b.addVertex(m, cantos[i][0], cantos[i][1], cantos[i][2]).setColor(0xFFFFFFFF).setUv(UV[i][0], UV[i][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(m, nx, ny, nz);
        }
    }
}
