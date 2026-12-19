package net.thaumcraft.arcana.client.boss;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.boss.AirSledEntity;

/**
 * O <b>Trenó do Ar</b> ({@code RenderAirSled} e {@code ModelAirGuardianHoverball}): as duas bolas cruzadas do
 * Guardião do Ar, com a pele dele, rodando cada uma para um lado.
 */
public class AirSledRenderer extends MobRenderer<AirSledEntity, LivingEntityRenderState, AirSledRenderer.Model> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("air_sled"), "main");
    private static final Identifier PELE = Thaumcraft.id("textures/entity/air_guardian.png");

    public AirSledRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(LAYER)), 0.5f);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("Ball1", CubeListBuilder.create().texOffs(21, 0).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6),
                PartPose.offset(0.0f, 10.0f, 0.0f));
        raiz.addOrReplaceChild("Ball2", CubeListBuilder.create().texOffs(21, 0).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6),
                PartPose.offset(0.0f, 10.0f, 0.0f));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState estado) {
        return PELE;
    }

    /** As duas bolas, rodando um grau por batida em três eixos. */
    public static class Model extends EntityModel<LivingEntityRenderState> {
        private final ModelPart bola1, bola2;

        Model(ModelPart raiz) {
            super(raiz);
            this.bola1 = raiz.getChild("Ball1");
            this.bola2 = raiz.getChild("Ball2");
        }

        @Override
        public void setupAnim(LivingEntityRenderState estado) {
            super.setupAnim(estado);
            float giro = estado.ageInTicks * Mth.DEG_TO_RAD;
            this.bola1.setRotation(giro + Mth.PI / 4.0f, giro, giro);
            this.bola2.setRotation(-giro, giro, -giro);
        }
    }
}
