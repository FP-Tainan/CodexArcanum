package net.thaumcraft.occulta.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.occulta.vampire.VampireEntity;

/**
 * O desenhista do Vampiro: o {@code RenderVampire} e o {@code ModelVampire} do Witchery.
 *
 * <p>É o corpo de gente com a <b>cabeça de aldeão</b>: dez de altura em vez de oito, e o nariz. A cabeça está
 * pintada noutro canto da pele (28, 46), e por isso o corpo de gente do jogo não serve sozinho: procurava a
 * cabeça onde a pele não tem nada, e o vampiro andava sem ela.
 *
 * <p>A roupa de vampiro que o original lhe veste é um conjunto de armadura que este porte ainda não trouxe.
 * <b>Declarado no {@code PORTE.md}.</b>
 */
public class VampireRenderer
        extends MobRenderer<VampireEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("vampire"), "main");

    private static final Identifier PELE = Thaumcraft.id("textures/entity/vampire.png");

    public VampireRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new HumanoidModel<>(contexto.bakeLayer(LAYER)), 0.5f);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition malha = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f);
        PartDefinition cabeça = malha.getRoot().addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(28, 46)
                        .addBox(-4.0f, -10.0f, -4.0f, 8.0f, 10.0f, 8.0f),
                PartPose.ZERO);
        cabeça.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.5f)),
                PartPose.ZERO);
        cabeça.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(52, 46)
                        .addBox(-1.0f, -1.0f, -6.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offset(0.0f, -2.0f, 0.0f));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState estado) {
        return PELE;
    }
}
