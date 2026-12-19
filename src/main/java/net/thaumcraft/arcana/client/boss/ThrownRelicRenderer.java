package net.thaumcraft.arcana.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.boss.ThrownRelicEntity;

/**
 * O {@code RenderThrownSickle} e o {@code RenderWinterGuardianArm}: a foice do {@code ModelPlantGuardianSickle},
 * que rodopia, e o braço do {@code ModelWinterGuardianArm}, de mão para a frente, com a pele do seu Guardião.
 *
 * <p>O original girava a foice em volta do ponto de onde o modelo começa, longe do meio dela; aqui ela gira em
 * volta do próprio meio, em cima de onde a entidade está.
 */
public class ThrownRelicRenderer extends EntityRenderer<ThrownRelicEntity, ThrownRelicRenderer.State> {
    public static final ModelLayerLocation SICKLE = new ModelLayerLocation(Thaumcraft.id("thrown_sickle"), "main");
    public static final ModelLayerLocation ARM = new ModelLayerLocation(Thaumcraft.id("winter_arm"), "main");
    private static final Identifier NATUREZA = Thaumcraft.id("textures/entity/nature_guardian.png");
    private static final Identifier INVERNO = Thaumcraft.id("textures/entity/winter_guardian.png");
    private final ModelPart foice, braço;

    public static class State extends EntityRenderState {
        float giro;
        boolean braço;
    }

    public ThrownRelicRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.foice = context.bakeLayer(SICKLE);
        this.braço = context.bakeLayer(ARM);
    }

    public static LayerDefinition sickleLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("Shape39", CubeListBuilder.create().texOffs(0, 90).addBox(0.0f, 0.0f, 0.0f, 2, 2, 36), PartPose.offsetAndRotation(0.0f, -6.0f, 2.0f, -3.141593f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Sickle2", CubeListBuilder.create().texOffs(114, 112).addBox(-0.5f, -12.0f, -40.0f, 3, 12, 4), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Sickle3", CubeListBuilder.create().texOffs(120, 78).addBox(0.5f, -17.0f, -37.18667f, 1, 30, 3), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Sickle4", CubeListBuilder.create().texOffs(107, 114).addBox(0.5f, -11.0f, -37.0f, 1, 12, 2), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.6283185f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Sickle5", CubeListBuilder.create().texOffs(102, 119).addBox(0.5f, -17.0f, -32.5f, 1, 8, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 1.134464f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    public static LayerDefinition armLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("leftarm", CubeListBuilder.create().texOffs(59, 0).addBox(-3.0f, -26.0f, -3.0f, 6, 26, 6), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -1.570796f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("lefthand2", CubeListBuilder.create().texOffs(81, 59).addBox(-3.0f, 1.0f, -2.0f, 6, 1, 5), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -1.570796f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("lefthand3", CubeListBuilder.create().texOffs(91, 66).addBox(2.0f, 0.0f, -2.0f, 1, 1, 5), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -1.570796f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("lefthand4", CubeListBuilder.create().texOffs(91, 66).addBox(-3.0f, 0.0f, -2.0f, 1, 1, 5), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -1.570796f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("lefthand1", CubeListBuilder.create().texOffs(120, 118).addBox(-3.0f, 0.0f, -3.0f, 3, 2, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -1.570796f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ThrownRelicEntity arma, State estado, float parcial) {
        super.extractRenderState(arma, estado, parcial);
        estado.giro = arma.getYRot(parcial);
        estado.braço = arma.isArm();
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        pose.pushPose();
        pose.translate(0.0f, 0.25f, 0.0f);
        pose.rotateDegrees(Axis.YP, estado.giro + 180.0f);
        if (!estado.braço) pose.rotateDegrees(Axis.XP, estado.ageInTicks * 36.0f % 360.0f);
        pose.scale(-1.0f, -1.0f, 1.0f);
        if (estado.braço) pose.translate(0.0f, 0.0f, -13.0f / 16.0f);
        else pose.translate(-1.0f / 16.0f, 7.0f / 16.0f, 17.0f / 16.0f);
        coletor.submitModelPart(estado.braço ? this.braço : this.foice, pose,
                RenderTypes.entityCutout(estado.braço ? INVERNO : NATUREZA), estado.lightCoords, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
        super.submit(estado, pose, coletor, câmara);
    }
}
