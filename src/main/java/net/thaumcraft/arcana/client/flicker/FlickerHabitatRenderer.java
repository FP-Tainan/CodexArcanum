package net.thaumcraft.arcana.client.flicker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
import net.thaumcraft.arcana.flicker.FlickerHabitatBlockEntity;
import net.thaumcraft.client.render.ObjMesh;
import net.thaumcraft.client.render.ObjModel;
import org.jetbrains.annotations.Nullable;

/**
 * O {@code FlickerHabitatRenderer}: a moldura do {@code flickerHabitat.obj} e, havendo coisa dentro, o
 * cristal girando e balançando, da cor do Flicker ou do foco. No reforço o cristal se deita para o lado
 * do principal e fica um pouco menor.
 */
public class FlickerHabitatRenderer implements BlockEntityRenderer<FlickerHabitatBlockEntity, FlickerHabitatRenderer.State> {
    public static final Identifier PELE = Thaumcraft.id("textures/block/flicker_habitat.png");
    public static final String MODELO = "flicker_habitat";

    public static class State extends BlockEntityRenderState {
        boolean crystal;
        @Nullable Direction main;
        float rotation;
        float bob;
        int color = 0xFFFFFF;
    }

    public FlickerHabitatRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FlickerHabitatBlockEntity casa, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(casa, estado, parcial, câmara, migalhas);
        estado.crystal = !casa.item().isEmpty();
        estado.main = casa.mainDirection();
        estado.rotation = casa.rotation() + parcial;
        estado.bob = casa.bob();
        estado.color = casa.crystalColor(casa.getLevel() == null ? 0 : casa.getLevel().getGameTime());
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        pose.pushPose();
        pose.translate(0.5f, 0.0f, 0.5f);
        frame(pose, coletor, estado.lightCoords);
        if (estado.crystal) {
            if (estado.main != null) {
                switch (estado.main) {
                    case DOWN -> {
                        pose.rotateDegrees(Axis.ZP, 180.0f);
                        pose.translate(0.0f, -0.9f, 0.0f);
                    }
                    case EAST -> {
                        pose.rotateDegrees(Axis.ZP, -90.0f);
                        pose.translate(-0.5f, -0.45f, 0.0f);
                    }
                    case NORTH -> {
                        pose.rotateDegrees(Axis.XP, -90.0f);
                        pose.translate(0.0f, -0.45f, 0.5f);
                    }
                    case SOUTH -> {
                        pose.rotateDegrees(Axis.XP, 90.0f);
                        pose.translate(0.0f, -0.45f, -0.5f);
                    }
                    case WEST -> {
                        pose.rotateDegrees(Axis.ZP, 90.0f);
                        pose.translate(0.5f, -0.45f, 0.0f);
                    }
                    default -> {
                    }
                }
                pose.scale(0.85f, 0.85f, 0.85f);
            }
            pose.rotateDegrees(Axis.YP, estado.rotation);
            pose.translate(0.0f, estado.bob, 0.0f);
            float[] cristal = ObjModel.part(MODELO, "crystal");
            int cor = 0xFF000000 | estado.color;
            coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PELE),
                    (m, v) -> ObjMesh.draw(cristal, m, v, estado.lightCoords, OverlayTexture.NO_OVERLAY, cor));
        }
        pose.popPose();
    }

    /** A moldura, que o desenhista do item também usa. */
    static void frame(PoseStack pose, SubmitNodeCollector coletor, int luz) {
        float[] moldura = ObjModel.part(MODELO, "frame");
        coletor.submitCustomGeometry(pose, RenderTypes.entityCutout(PELE),
                (m, v) -> ObjMesh.draw(moldura, m, v, luz, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));
    }
}
