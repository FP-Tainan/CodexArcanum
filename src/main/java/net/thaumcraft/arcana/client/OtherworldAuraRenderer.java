package net.thaumcraft.arcana.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.altar.OtherworldAuraBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O brilho da <b>Aura do Outro Mundo</b>: o {@code RenderOtherworldAura}.
 *
 * <p>Cinco quadros do {@code sc_auto} virados para a câmera, um dentro do outro, de 1,25 a 0,25, tingidos de
 * magenta e acesos no escuro. Cada um gira para um lado, mais depressa quanto maior, e pulsa no seu passo.
 */
public class OtherworldAuraRenderer implements BlockEntityRenderer<OtherworldAuraBlockEntity, OtherworldAuraRenderer.State> {
    public static final Identifier TEXTURE = Thaumcraft.id("textures/entity/otherworld_aura.png");
    /** O magenta do original: (1, 0, 0,75). */
    private static final int TINTA = 0xFFFF00BF;
    private static final float[] ESCALAS = {1.25f, 1.0f, 0.75f, 0.5f, 0.25f};

    public static class State extends BlockEntityRenderState {
        float time;
        long millis;
    }

    public OtherworldAuraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(OtherworldAuraBlockEntity aura, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(aura, estado, parcial, câmara, migalhas);
        estado.time = (aura.getLevel() == null ? 0 : aura.getLevel().getGameTime() % 72000L) + parcial;
        estado.millis = System.currentTimeMillis();
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        for (int i = 0; i < ESCALAS.length; i++) {
            float s = ESCALAS[i];
            int lado = i % 2 == 0 ? 1 : -1;
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.rotate(câmara.orientation);
            pose.translate(0.0f, 0.25f, 0.0f);
            pose.rotateDegrees(Axis.ZP, estado.time * s * 2.0f * lado);
            float pulso = Math.abs(Mth.sin(estado.millis / 1000.0f * s)) + 0.01f;
            pose.scale(s * pulso, s * pulso, s * pulso);
            pose.translate(0.0f, -0.25f, 0.0f);
            coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(TEXTURE), (m, b) -> {
                canto(m, b, -0.5f, -0.25f, 0.0f, 1.0f);
                canto(m, b, 0.5f, -0.25f, 1.0f, 1.0f);
                canto(m, b, 0.5f, 0.75f, 1.0f, 0.0f);
                canto(m, b, -0.5f, 0.75f, 0.0f, 0.0f);
            });
            pose.popPose();
        }
    }

    private static void canto(PoseStack.Pose m, VertexConsumer b, float x, float y, float u, float v) {
        b.addVertex(m, x, y, 0.0f).setColor(TINTA).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(m, 0.0f, 0.0f, 1.0f);
    }
}
