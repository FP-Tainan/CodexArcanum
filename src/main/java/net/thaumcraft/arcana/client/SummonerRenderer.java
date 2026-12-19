package net.thaumcraft.arcana.client;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.thaumcraft.arcana.machine.SummonerBlockEntity;
import net.thaumcraft.client.render.ObjMesh;
import net.thaumcraft.client.render.ObjModel;
import org.jetbrains.annotations.Nullable;

/**
 * O cristal do <b>Invocador</b>: o {@code renderCrystal} do {@code ModelSummoner}. O corpo é modelo de bloco; o
 * cristal vem por cima, sem luz, vermelho quando não pode chamar, verde quando está pronto e azul com o bicho de pé.
 */
public class SummonerRenderer implements BlockEntityRenderer<SummonerBlockEntity, SummonerRenderer.State> {
    private static final Identifier PELE = Thaumcraft.id("textures/block/essence_conduit.png");
    private static final int SEM_SOMBRA = 0xF000F0;
    private static final int AZUL = 0xFF267CB3;
    private static final int VERDE = 0xFF00FF00;
    private static final int VERMELHO = 0xFFFF0000;

    public static class State extends BlockEntityRenderState {
        int cor = VERMELHO;
    }

    public SummonerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SummonerBlockEntity invocador, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(invocador, estado, parcial, câmara, migalhas);
        estado.cor = switch (invocador.look()) {
            case SUMMONED -> AZUL;
            case READY -> VERDE;
            case IDLE -> VERMELHO;
        };
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        float[] cristal = ObjModel.part("arcana_crystal", null);
        if (cristal.length == 0) return;
        pose.pushPose();
        // o translate(0,5; 1,5; 0,5) do desenhista, o translate(0; 0,6; 0) do cristal e o scale(2, −2, 2), com o espelho de fora
        pose.translate(0.5f, 1.5f - 0.6f, 0.5f);
        pose.scale(2.0f, 2.0f, -2.0f);
        int cor = estado.cor;
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PELE),
                (m, v) -> ObjMesh.draw(cristal, m, v, SEM_SOMBRA, OverlayTexture.NO_OVERLAY, cor));
        pose.popPose();
    }
}
