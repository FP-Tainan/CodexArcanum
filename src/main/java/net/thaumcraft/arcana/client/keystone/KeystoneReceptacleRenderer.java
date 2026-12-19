package net.thaumcraft.arcana.client.keystone;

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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.keystone.KeystoneReceptacleBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O portal aceso: o {@code KeystoneReceptacleRenderer}. Um quadro de quatro por quatro debaixo do receptáculo,
 * no plano do arco, com a figura {@code gateway} do original — vinte e cinco quadros, um por batida —, à luz
 * cheia e visto dos dois lados.
 */
public class KeystoneReceptacleRenderer implements BlockEntityRenderer<KeystoneReceptacleBlockEntity, KeystoneReceptacleRenderer.State> {
    public static final Identifier PORTAL = Thaumcraft.id("textures/entity/gateway_portal.png");
    public static final int FRAMES = 25;

    public static class State extends BlockEntityRenderState {
        boolean active;
        Direction facing = Direction.NORTH;
        int frame;
    }

    public KeystoneReceptacleRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(KeystoneReceptacleBlockEntity portal, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(portal, estado, parcial, câmara, migalhas);
        estado.active = portal.isActive();
        estado.facing = portal.facing();
        estado.frame = portal.getLevel() == null ? 0 : (int) (portal.getLevel().getGameTime() % FRAMES);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        if (!estado.active) return;
        pose.pushPose();
        pose.translate(0.5, -1.5, 0.5);
        // o quadro fica no plano do arco: de frente para onde o receptáculo olha
        pose.rotate(Axis.YP.rotationDegrees(-estado.facing.toYRot()));
        float v0 = estado.frame / (float) FRAMES, v1 = (estado.frame + 1) / (float) FRAMES;
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PORTAL), (m, b) -> {
            quad(m, b, v0, v1, 1.0f);
            quad(m, b, v0, v1, -1.0f);
        });
        pose.popPose();
    }

    private static void quad(PoseStack.Pose m, VertexConsumer b, float v0, float v1, float lado) {
        float x = 2.0f * lado;
        canto(m, b, -x, -2.0f, 0.0f, v1, lado);
        canto(m, b, x, -2.0f, 1.0f, v1, lado);
        canto(m, b, x, 2.0f, 1.0f, v0, lado);
        canto(m, b, -x, 2.0f, 0.0f, v0, lado);
    }

    private static void canto(PoseStack.Pose m, VertexConsumer b, float x, float y, float u, float v, float lado) {
        b.addVertex(m, x, y, 0.0f).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(m, 0.0f, 0.0f, lado);
    }
}
