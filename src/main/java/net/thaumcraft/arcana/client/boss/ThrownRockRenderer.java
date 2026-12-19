package net.thaumcraft.arcana.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.boss.ThrownRockEntity;
import net.thaumcraft.arcana.client.flicker.MoonstoneMeteorRenderer;

/**
 * O {@code RenderThrownRock}: as três pedras do {@code ModelThrownRock}, com a pele do Guardião da Terra, viradas
 * para onde a pedra voa. É o mesmo modelo que o meteoro de pedra-da-lua usa.
 */
public class ThrownRockRenderer extends EntityRenderer<ThrownRockEntity, ThrownRockRenderer.State> {
    private static final Identifier PELE = Thaumcraft.id("textures/entity/earth_guardian.png");
    private final ModelPart pedra;

    public static class State extends EntityRenderState {
        float giro;
    }

    public ThrownRockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.pedra = context.bakeLayer(MoonstoneMeteorRenderer.LAYER);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ThrownRockEntity pedra, State estado, float parcial) {
        super.extractRenderState(pedra, estado, parcial);
        estado.giro = pedra.getYRot(parcial);
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 180.0f - estado.giro);
        pose.translate(0.0f, 1.501f, 0.0f);
        pose.scale(-1.0f, -1.0f, 1.0f);
        coletor.submitModelPart(this.pedra, pose, RenderTypes.entityCutout(PELE), estado.lightCoords, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
        super.submit(estado, pose, coletor, câmara);
    }
}
