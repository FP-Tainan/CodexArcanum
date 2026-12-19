package net.thaumcraft.arcana.client.keystone;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.keystone.SeerStoneBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O olho da Pedra-Vidente: o {@code SeerStoneRenderer}. Um quadro virado para a câmera, meio bloco, tirado da
 * folha {@code eye_bw} de dez por dez e tingido de azul, como o original pintava o olho de Etherium neutro.
 */
public class SeerStoneRenderer implements BlockEntityRenderer<SeerStoneBlockEntity, SeerStoneRenderer.State> {
    public static final Identifier EYE = Thaumcraft.id("textures/entity/seer_eye.png");
    private static final int TINTA = 0xFF0033FF;

    public static class State extends BlockEntityRenderState {
        int frame = -1;
        Direction facing = Direction.UP;
    }

    public SeerStoneRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SeerStoneBlockEntity pedra, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(pedra, estado, parcial, câmara, migalhas);
        estado.frame = pedra.eyeFrame();
        estado.facing = pedra.facing();
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        if (estado.frame < 0) return;
        Direction lado = estado.facing;
        pose.pushPose();
        // o olho flutua um pouco à frente da base, para o lado em que a pedra olha
        pose.translate(0.5 + 0.125 * lado.getStepX(), 0.5 + 0.125 * lado.getStepY(), 0.5 + 0.125 * lado.getStepZ());
        pose.rotate(câmara.orientation);
        int f = estado.frame;
        float u0 = (f % 10) * 0.1f, u1 = u0 + 0.1f;
        float v0 = (f / 10) * 0.1f, v1 = v0 + 0.1f;
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(EYE), (m, b) -> {
            canto(m, b, -0.25f, -0.25f, u0, v1);
            canto(m, b, 0.25f, -0.25f, u1, v1);
            canto(m, b, 0.25f, 0.25f, u1, v0);
            canto(m, b, -0.25f, 0.25f, u0, v0);
        });
        pose.popPose();
    }

    private static void canto(PoseStack.Pose m, VertexConsumer b, float x, float y, float u, float v) {
        b.addVertex(m, x, y, 0.0f).setColor(TINTA).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(m, 0.0f, 0.0f, 1.0f);
    }
}
