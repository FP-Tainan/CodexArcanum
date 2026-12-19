package net.thaumcraft.arcana.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.boss.LightningGuardianEntity;

/**
 * O {@code RenderLightningGuardian}: a armadura é o desenho comum; o corpo de raio vem por cima, numa camada que
 * soma luz e rola a pele devagar, como a do creeper carregado.
 */
public class LightningGuardianRenderer extends GuardianRenderer<LightningGuardianEntity, LightningGuardianModel> {
    private static final Identifier RAIO = Thaumcraft.id("textures/entity/lightning_guardian_lt.png");

    public LightningGuardianRenderer(EntityRendererProvider.Context context, ModelLayerLocation camada) {
        super(context, new LightningGuardianModel(context.bakeLayer(camada), false), Thaumcraft.id("textures/entity/lightning_guardian.png"), 1.0f);
        LightningGuardianModel brilho = new LightningGuardianModel(context.bakeLayer(camada), true);
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector coletor, int luz, GuardianRenderState estado, float yRot, float xRot) {
                float t = estado.ageInTicks;
                coletor.order(1).submitModel(brilho, estado, pose, RenderTypes.energySwirl(RAIO, t * 0.008f % 1.0f, t * 0.005f % 1.0f),
                        luz, OverlayTexture.NO_OVERLAY, -1, null, estado.outlineColor);
            }
        });
    }
}
