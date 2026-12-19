package net.thaumcraft.arcana.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.RiftStorageEntity;
import net.thaumcraft.client.render.AdditiveGlow;

/**
 * A Fenda vista: o {@code RenderRiftStorage} do original. Duas figuras viradas para a câmera, uma girando para cada
 * lado, de dois blocos de largura no tamanho cheio.
 */
public class RiftStorageRenderer extends EntityRenderer<RiftStorageEntity, RiftStorageRenderer.State> {
    private static final Identifier RIFT = Thaumcraft.id("textures/entity/rift.png");
    private static final Identifier RIFT_2 = Thaumcraft.id("textures/entity/rift2.png");

    public static class State extends EntityRenderState {
        float scale;
        float rotation;
    }

    public RiftStorageRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RiftStorageEntity entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.scale = entity.scale(partial);
        state.rotation = entity.rotation(partial);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.scale > 0.0f) {
            pose.pushPose();
            pose.translate(0.0f, 0.75f, 0.0f);
            pose.rotate(camera.orientation);
            camada(pose, collector, RIFT, state.rotation, state.scale, 0xCCFFFFFF, 0.0f);
            camada(pose, collector, RIFT_2, -state.rotation, state.scale, 0xFFFFFFFF, 0.05f);
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }

    private static void camada(PoseStack pose, SubmitNodeCollector collector, Identifier textura, float giro,
                               float tamanho, int cor, float frente) {
        pose.pushPose();
        pose.rotate(Axis.ZP.rotationDegrees(giro));
        float meio = tamanho;
        collector.submitCustomGeometry(pose, AdditiveGlow.blended(textura), (matrix, buffer) -> {
            canto(matrix, buffer, -meio, -meio, frente, 0.0f, 1.0f, cor);
            canto(matrix, buffer, meio, -meio, frente, 1.0f, 1.0f, cor);
            canto(matrix, buffer, meio, meio, frente, 1.0f, 0.0f, cor);
            canto(matrix, buffer, -meio, meio, frente, 0.0f, 0.0f, cor);
        });
        pose.popPose();
    }

    private static void canto(PoseStack.Pose matrix, VertexConsumer buffer, float x, float y, float z,
                              float u, float v, int cor) {
        buffer.addVertex(matrix, x, y, z).setColor(cor).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                .setNormal(matrix, 0.0f, 0.0f, 1.0f);
    }
}
