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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlock;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlockEntity;
import net.thaumcraft.client.render.ObjMesh;
import net.thaumcraft.client.render.ObjModel;
import org.jetbrains.annotations.Nullable;

/**
 * O {@code CrystalMarkerRenderer}: o {@code Crystal_Marker.obj} pela metade, deitado contra a face do baú e
 * tingido com a cor do tipo.
 */
public class CrystalMarkerRenderer implements BlockEntityRenderer<CrystalMarkerBlockEntity, CrystalMarkerRenderer.State> {
    public static final Identifier PELE = Thaumcraft.id("textures/block/crystal_marker.png");
    public static final String MODELO = "crystal_marker";

    public static class State extends BlockEntityRenderState {
        Direction attached = Direction.DOWN;
        AABB box = new AABB(0, 0, 0, 1, 1, 1);
        int color = 0xFFFFFF;
    }

    public CrystalMarkerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CrystalMarkerBlockEntity marca, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(marca, estado, parcial, câmara, migalhas);
        estado.attached = marca.attached();
        estado.color = marca.type().color;
        if (marca.getLevel() != null) {
            estado.box = CrystalMarkerBlock.attachedBounds(estado.attached, marca.getLevel(), marca.getBlockPos());
        }
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        pose.pushPose();
        AABB c = estado.box;
        switch (estado.attached) {
            case UP -> {
                pose.translate(0.5, 1.0 + c.minY, 0.5);
                pose.rotateDegrees(Axis.XP, 90.0f);
            }
            case DOWN -> {
                pose.translate(0.5, c.maxY - 1.0, 0.5);
                pose.rotateDegrees(Axis.XP, 270.0f);
            }
            case SOUTH -> {
                pose.translate(0.5, 0.5, 1.0 + c.minZ);
                pose.rotateDegrees(Axis.YP, 180.0f);
            }
            case NORTH -> pose.translate(0.5, 0.5, c.maxZ - 1.0);
            case EAST -> {
                pose.translate(1.0 + c.minX, 0.5, 0.5);
                pose.rotateDegrees(Axis.YP, 270.0f);
            }
            case WEST -> {
                pose.translate(c.maxX - 1.0, 0.5, 0.5);
                pose.rotateDegrees(Axis.YP, 90.0f);
            }
        }
        pose.scale(0.5f, 0.5f, 0.5f);
        draw(pose, coletor, estado.lightCoords, estado.color);
        pose.popPose();
    }

    static void draw(PoseStack pose, SubmitNodeCollector coletor, int luz, int cor) {
        float[] malha = ObjModel.part(MODELO, null);
        int tinta = 0xFF000000 | cor;
        coletor.submitCustomGeometry(pose, RenderTypes.entityCutout(PELE),
                (m, v) -> ObjMesh.draw(malha, m, v, luz, OverlayTexture.NO_OVERLAY, tinta));
    }
}
