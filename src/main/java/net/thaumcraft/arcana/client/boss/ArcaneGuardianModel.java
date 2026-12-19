package net.thaumcraft.arcana.client.boss;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.thaumcraft.arcana.boss.GuardianAction;

/**
 * O <b>Guardião Arcano</b> ({@code ModelArcaneGuardian}): o mago de capuz com o livro numa mão e a varinha na outra,
 * flutuando, e a runa grande atrás dele, que gira em volta de si e vira para o lado do alvo.
 *
 * <p>Ao lançar, a varinha sobe e a saia abre.
 */
public class ArcaneGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart corpo, runa, sigilo;
    private final ModelPart[] cabeça;
    private final ModelPart[] varinha;
    private final ModelPart saiaE, saiaD, saiaFrente, saiaTrásE, saiaTrásD;

    public ArcaneGuardianModel(ModelPart raiz) {
        super(raiz);
        this.corpo = raiz.getChild("corpo");
        this.runa = this.corpo.getChild("SigilHelper");
        this.sigilo = this.runa.getChild("Sigil");
        this.cabeça = new ModelPart[]{this.corpo.getChild("Head"), this.corpo.getChild("HoodLeft"), this.corpo.getChild("HoodRight"),
                this.corpo.getChild("HoodTop"), this.corpo.getChild("HoodBack")};
        this.varinha = new ModelPart[]{this.corpo.getChild("RightUpperArm"), this.corpo.getChild("RightForearm"),
                this.corpo.getChild("RightHand"), this.corpo.getChild("Wand")};
        this.saiaE = this.corpo.getChild("PantsLeft");
        this.saiaD = this.corpo.getChild("PantsRight");
        this.saiaFrente = this.corpo.getChild("PantsFront");
        this.saiaTrásE = this.corpo.getChild("PantsBackLeft");
        this.saiaTrásD = this.corpo.getChild("PantsBackRight");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition corpo = malha.getRoot().addOrReplaceChild("corpo", CubeListBuilder.create(), PartPose.ZERO);
        corpo.addOrReplaceChild("FootLeft", CubeListBuilder.create().texOffs(120, 68).addBox(-1.0f, 0.0f, -1.0f, 2, 12, 2), PartPose.offsetAndRotation(2.0f, 0.0f, -1.0f, 0.122173f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("FootRight", CubeListBuilder.create().texOffs(120, 68).addBox(-1.0f, 0.0f, -1.0f, 2, 12, 2), PartPose.offsetAndRotation(-2.0f, 0.0f, -1.0f, (float) (Math.PI / 12), 0.0f, 0.0f));
        corpo.addOrReplaceChild("PantsUpper", CubeListBuilder.create().texOffs(104, 83).addBox(-4.0f, -4.0f, -2.0f, 8, 4, 4), PartPose.offsetAndRotation(0.0f, 0.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Chest", CubeListBuilder.create().texOffs(104, 59).addBox(-4.0f, -4.0f, -2.0f, 8, 4, 4), PartPose.offsetAndRotation(0.0f, -8.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Spine", CubeListBuilder.create().texOffs(103, 8).addBox(-1.0f, -3.0f, -1.0f, 2, 6, 2), PartPose.offsetAndRotation(0.0f, -6.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Cube1", CubeListBuilder.create().texOffs(118, 1).addBox(-2.0f, -2.0f, -0.5f, 4, 4, 1), PartPose.offsetAndRotation(0.0f, -6.0f, -1.0f, 0.0f, 0.0f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("Cube2", CubeListBuilder.create().texOffs(101, 0).addBox(-0.5f, -2.0f, -2.0f, 1, 4, 4), PartPose.offsetAndRotation(0.0f, -6.0f, -1.0f, (float) (-Math.PI / 4), 0.0f, 0.0f));
        corpo.addOrReplaceChild("Cube3", CubeListBuilder.create().texOffs(101, 0).addBox(-0.5f, -2.0f, -2.0f, 1, 4, 4), PartPose.offsetAndRotation(0.0f, -6.0f, -1.0f, (float) (-Math.PI / 4), (float) (-Math.PI / 4), 0.0f));
        corpo.addOrReplaceChild("Cube4", CubeListBuilder.create().texOffs(101, 0).addBox(-0.5f, -2.0f, -2.0f, 1, 4, 4), PartPose.offsetAndRotation(0.0f, -6.0f, -1.0f, (float) (-Math.PI / 4), (float) (Math.PI / 4), 0.0f));
        corpo.addOrReplaceChild("PantsFront", CubeListBuilder.create().texOffs(110, 105).addBox(-4.0f, 0.0f, -1.0f, 8, 9, 1), PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, -0.0019622f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("PantsBackLeft", CubeListBuilder.create().texOffs(99, 105).addBox(-2.0f, 0.0f, 0.0f, 4, 9, 1), PartPose.offsetAndRotation(2.0f, 0.0f, 0.0f, 0.1570796f, 0.1919862f, 0.0349066f));
        corpo.addOrReplaceChild("PantsBackRight", CubeListBuilder.create().texOffs(88, 105).addBox(-2.0f, 0.0f, 0.0f, 4, 9, 1), PartPose.offsetAndRotation(-2.0f, 0.0f, 0.0f, 0.3141593f, 0.0698132f, 0.0f));
        corpo.addOrReplaceChild("PantsLeft", CubeListBuilder.create().texOffs(121, 92).addBox(-1.0f, 0.0f, -1.5f, 1, 9, 3), PartPose.offsetAndRotation(4.0f, 0.0f, -1.0f, 0.2094395f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightUpperArm", CubeListBuilder.create().texOffs(103, 68).addBox(-4.0f, -2.0f, -2.0f, 4, 5, 4), PartPose.offsetAndRotation(-4.0f, -10.0f, -1.0f, 0.0f, 0.0f, 0.4363323f));
        corpo.addOrReplaceChild("LeftUpperArm", CubeListBuilder.create().texOffs(103, 68).addBox(0.0f, -2.0f, -2.0f, 4, 5, 4), PartPose.offsetAndRotation(4.0f, -10.0f, -1.0f, -0.6108652f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightForearm", CubeListBuilder.create().texOffs(69, 68).addBox(-5.0f, 1.0f, -1.3f, 4, 5, 4), PartPose.offsetAndRotation(-4.0f, -10.0f, -1.0f, 0.0f, -0.2268928f, 0.122173f));
        corpo.addOrReplaceChild("LeftLowerArm", CubeListBuilder.create().texOffs(86, 68).addBox(0.0f, -2.0f, -2.0f, 4, 5, 4), PartPose.offsetAndRotation(6.0f, -8.0f, -3.0f, 1.570796f, -1.553343f, 2.181662f));
        corpo.addOrReplaceChild("LeftHand", CubeListBuilder.create().texOffs(113, 78).addBox(-1.0f, -1.0f, -1.0f, 1, 2, 2), PartPose.offsetAndRotation(3.0f, -6.5f, -4.0f, (float) (-Math.PI / 4), 0.0f, 0.0f));
        corpo.addOrReplaceChild("Book", CubeListBuilder.create().texOffs(91, 120).addBox(-4.0f, -3.0f, -1.0f, 4, 6, 2), PartPose.offsetAndRotation(2.0f, -6.0f, -4.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightHand", CubeListBuilder.create().texOffs(106, 78).addBox(-4.5f, 0.0f, -7.0f, 2, 2, 1), PartPose.offsetAndRotation(-4.0f, -10.0f, -1.0f, (float) (Math.PI / 2), -0.296706f, 0.1745329f));
        corpo.addOrReplaceChild("Wand", CubeListBuilder.create().texOffs(98, 97).addBox(-2.5f, 1.5f, -13.0f, 1, 1, 6), PartPose.offsetAndRotation(-4.0f, -10.0f, -1.0f, (float) (Math.PI / 2), -0.1396263f, 0.2094395f));
        corpo.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(100, 44).addBox(-3.5f, -8.0f, -3.5f, 7, 7, 7), PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck", CubeListBuilder.create().texOffs(95, 116).addBox(-1.0f, -1.0f, -1.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("HoodRight", CubeListBuilder.create().texOffs(91, 17).addBox(-4.5f, -8.0f, -4.0f, 1, 8, 8), PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("HoodLeft", CubeListBuilder.create().texOffs(110, 17).addBox(3.5f, -8.0f, -4.0f, 1, 8, 8), PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("HoodBack", CubeListBuilder.create().texOffs(112, 7).addBox(-3.5f, -8.0f, 3.0f, 7, 8, 1), PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("HoodTop", CubeListBuilder.create().texOffs(94, 34).addBox(-4.5f, -9.0f, -4.0f, 9, 1, 8), PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition runa = corpo.addOrReplaceChild("SigilHelper", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        runa.addOrReplaceChild("Sigil", CubeListBuilder.create().texOffs(0, 0).addBox(-22.0f, -22.0f, 7.0f, 44, 44, 0), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("PantsRight", CubeListBuilder.create().texOffs(113, 92).addBox(-1.0f, 0.0f, -1.5f, 1, 9, 3), PartPose.offsetAndRotation(-3.0f, 0.0f, -1.0f, 0.2094395f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        float idade = estado.ageInTicks;
        float sobe = Mth.sin(idade / 10.0f) / 10.0f;
        this.corpo.y += sobe * 16.0f;
        // a runa vai um pouco mais abaixo, e balança outra vez por conta dela
        this.runa.y += (sobe - 0.25f) * 16.0f;
        this.runa.yRot = estado.runa;
        this.sigilo.zRot = idade / 30.0f;
        for (ModelPart parte : this.cabeça) {
            parte.xRot = estado.xRot * Mth.DEG_TO_RAD;
            parte.yRot = estado.yRot * Mth.DEG_TO_RAD;
        }
        float braço = 0.0f, saia = 0.0f;
        if (estado.ação == GuardianAction.CASTING) {
            float t = estado.tempo;
            braço = FireGuardianModel.lança(t);
            if (t >= 10.0f && t < 13.0f) saia = -45.0f * ((t - 10.0f) / 3.0f) * Mth.DEG_TO_RAD;
            else if (t >= 13.0f && t < 19.0f) saia = (-45.0f + 45.0f * ((t - 13.0f) / 6.0f)) * Mth.DEG_TO_RAD;
        }
        for (ModelPart parte : this.varinha) parte.xRot += braço;
        this.saiaE.zRot += saia;
        this.saiaD.zRot -= saia;
        this.saiaFrente.xRot += saia;
        this.saiaTrásE.xRot -= saia;
        this.saiaTrásD.xRot -= saia;
    }
}
