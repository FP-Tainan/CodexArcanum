package net.thaumcraft.arcana.client.boss;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * O {@code ModelPlantGuardian}: as caixas do original, número por número, numa folha de 128 por 128.
 *
 * <p>Tudo fica sob uma peça vazia, o <b>giro</b>, que faz o que o original fazia com o OpenGL: rodopia o corpo
 * inteiro no giro e o vira de lado no golpe e na pancada de escudo. As dezesseis gavinhas giram devagar o tempo
 * todo; a foice some da mão enquanto está no ar.
 */
public class NatureGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart giro, cabeça;
    private final ModelPart[] gavinhas = new ModelPart[16];
    private final ModelPart[] foice;
    private final ModelPart[] braçoFoice;
    private final ModelPart[] escudo;

    public NatureGuardianModel(ModelPart raiz) {
        super(raiz);
        this.giro = raiz.getChild("giro");
        this.cabeça = this.giro.getChild("Head");
        for (int i = 0; i < 16; i++) this.gavinhas[i] = this.giro.getChild("Tendril" + (i + 1));
        this.foice = new ModelPart[]{this.giro.getChild("Shape39"), this.giro.getChild("Sickle2"), this.giro.getChild("Sickle3"),
                this.giro.getChild("Sickle4"), this.giro.getChild("Sickle5")};
        this.braçoFoice = new ModelPart[]{this.giro.getChild("SickleArm1"), this.giro.getChild("SickleArm2"), this.foice[0], this.foice[1],
                this.foice[2], this.foice[3], this.foice[4]};
        this.escudo = new ModelPart[]{this.giro.getChild("SheildArm1"), this.giro.getChild("ShieldArm2"), this.giro.getChild("Shield")};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition giro = malha.getRoot().addOrReplaceChild("giro", CubeListBuilder.create(), PartPose.ZERO);
        giro.addOrReplaceChild("Head", CubeListBuilder.create().mirror()
                .texOffs(7, 51).addBox("Shape34", -1.0f, -7.0f, 3.0f, 2, 2, 10)
                .texOffs(5, 30).addBox("Shape33", -5.0f, -5.5f, 3.0f, 2, 2, 5)
                .texOffs(5, 30).addBox("Shape32", 3.0f, -5.5f, 3.0f, 2, 2, 5)
                .texOffs(5, 38).addBox("Shape31", -5.0f, -8.5f, 0.0f, 2, 2, 8)
                .texOffs(5, 38).addBox("Shape30", 3.0f, -8.5f, 2.0f, 2, 2, 8)
                .texOffs(0, 64).addBox("Shape29", -2.0f, -11.0f, -2.0f, 4, 2, 20)
                .texOffs(5, 49).addBox("Shape28", -5.0f, -11.0f, 0.0f, 2, 2, 12)
                .texOffs(5, 49).addBox("Shape27", 3.0f, -11.0f, 0.0f, 2, 2, 12)
                .texOffs(65, 24).addBox("Shape26", -4.0f, -10.0f, -6.0f, 8, 6, 12)
                .texOffs(36, 48).addBox("Neck", -2.0f, -4.0f, -2.0f, 4, 4, 4), PartPose.offset(0.0f, -39.0f, 0.0f));
        giro.addOrReplaceChild("Tendril1", CubeListBuilder.create().texOffs(0, 0).addBox(3.5f, 0.0f, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (Math.PI / 12), 0.0f, 0.0f));
        giro.addOrReplaceChild("Tendril2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 0.0f, -4.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, (float) (-Math.PI / 12)));
        giro.addOrReplaceChild("Tendril3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 0.0f, 3.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, (float) (Math.PI / 12)));
        giro.addOrReplaceChild("Tendril4", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, 0.0f, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (-Math.PI / 12), 0.0f, 0.0f));
        giro.addOrReplaceChild("Tendril5", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5f, 3.7f, -0.8f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (-Math.PI / 12), 0.0f, (float) (-Math.PI / 12)));
        giro.addOrReplaceChild("Tendril6", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 3.7f, -5.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (Math.PI / 12), 0.0f, (float) (-Math.PI / 12)));
        giro.addOrReplaceChild("Tendril7", CubeListBuilder.create().texOffs(0, 0).addBox(4.6f, 3.7f, -0.2f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (Math.PI / 12), 0.0f, (float) (Math.PI / 12)));
        giro.addOrReplaceChild("Tendril8", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 3.6f, 4.6f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (-Math.PI / 12), 0.0f, (float) (Math.PI / 12)));
        giro.addOrReplaceChild("Tendril9", CubeListBuilder.create().texOffs(0, 0).addBox(-7.4f, 7.2f, -1.2f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (-Math.PI / 12), 0.0f, (float) (-Math.PI / 6)));
        giro.addOrReplaceChild("Tendril10", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 7.1f, -7.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (Math.PI / 6), 0.0f, (float) (-Math.PI / 12)));
        giro.addOrReplaceChild("Tendril11", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, 7.0f, 6.5f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (-Math.PI / 6), 0.0f, (float) (Math.PI / 12)));
        giro.addOrReplaceChild("Tendril12", CubeListBuilder.create().texOffs(0, 0).addBox(6.5f, 7.0f, 0.3f, 1, 5, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, (float) (Math.PI / 12), 0.0f, (float) (Math.PI / 6)));
        giro.addOrReplaceChild("LowerCube1", CubeListBuilder.create().texOffs(5, 0).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (-Math.PI / 4)));
        giro.addOrReplaceChild("LowerCube2", CubeListBuilder.create().texOffs(5, 0).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (Math.PI / 4)));
        giro.addOrReplaceChild("Body4", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Body3", CubeListBuilder.create().texOffs(36, 17).addBox(-3.5f, -8.0f, -3.5f, 7, 8, 7), PartPose.offsetAndRotation(0.0f, -8.0f, 0.0f, -0.1396263f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Body2", CubeListBuilder.create().texOffs(36, 33).addBox(-3.0f, -8.0f, -3.0f, 6, 8, 6), PartPose.offsetAndRotation(0.0f, -16.0f, 1.0f, -0.0698132f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Body1", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8), PartPose.offsetAndRotation(0.0f, -23.5f, 1.5f, 0.0698132f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(69, 0).addBox(-6.0f, -8.0f, -5.0f, 12, 8, 10), PartPose.offsetAndRotation(0.0f, -31.0f, 1.0f, 0.0698132f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shoulders", CubeListBuilder.create().texOffs(69, 19).addBox(-8.0f, -1.0f, -1.0f, 16, 2, 2), PartPose.offsetAndRotation(0.0f, -37.0f, 0.5f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("SheildArm1", CubeListBuilder.create().texOffs(0, 9).addBox(-4.0f, -2.0f, -3.0f, 4, 14, 6), PartPose.offsetAndRotation(-8.0f, -37.0f, 0.5f, -0.0872665f, -0.3839724f, 0.2792527f));
        giro.addOrReplaceChild("SickleArm1", CubeListBuilder.create().texOffs(0, 9).addBox(0.0f, -2.0f, -3.0f, 4, 14, 6), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, (float) (Math.PI / 12), -0.3141593f, -0.1047198f));
        giro.addOrReplaceChild("ShieldArm2", CubeListBuilder.create().texOffs(114, 0).addBox(-4.5f, 1.0f, 9.0f, 3, 12, 4), PartPose.offsetAndRotation(-8.0f, -37.0f, 0.5f, -1.32645f, -0.7504916f, 0.1745329f));
        giro.addOrReplaceChild("SickleArm2", CubeListBuilder.create().texOffs(114, 0).addBox(0.5f, 9.0f, 4.0f, 3, 12, 4), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, (float) (-Math.PI / 12), -0.373645f, -0.1189716f));
        giro.addOrReplaceChild("Tendril13", CubeListBuilder.create().texOffs(0, 30).addBox(2.5f, -1.3f, 3.0f, 1, 14, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.418879f));
        giro.addOrReplaceChild("Tendril14", CubeListBuilder.create().texOffs(0, 30).addBox(-4.0f, -1.2f, 2.5f, 1, 14, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.418879f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Tendril15", CubeListBuilder.create().texOffs(0, 30).addBox(-3.7f, -1.4f, -4.0f, 1, 14, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, -0.418879f));
        giro.addOrReplaceChild("Tendril16", CubeListBuilder.create().texOffs(0, 30).addBox(3.0f, -1.2f, -3.7f, 1, 14, 1), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.418879f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape39", CubeListBuilder.create().texOffs(0, 90).addBox(0.0f, 20.0f, -27.0f, 2, 2, 36), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, (float) (Math.PI / 12), -0.3316126f, -0.1745329f));
        giro.addOrReplaceChild("Sickle2", CubeListBuilder.create().texOffs(114, 112).addBox(-0.5f, 15.0f, -31.0f, 3, 12, 4), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, (float) (Math.PI / 12), -0.3316126f, -0.1745329f));
        giro.addOrReplaceChild("Sickle3", CubeListBuilder.create().texOffs(120, 78).addBox(0.5f, 13.0f, -29.5f, 1, 30, 3), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, (float) (Math.PI / 12), -0.3316126f, -0.1745329f));
        giro.addOrReplaceChild("Sickle4", CubeListBuilder.create().texOffs(107, 114).addBox(0.5f, 18.0f, -48.5f, 1, 12, 2), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, 0.8901179f, -0.3316126f, -0.1745329f));
        giro.addOrReplaceChild("Sickle5", CubeListBuilder.create().texOffs(102, 119).addBox(0.5f, 3.0f, -56.5f, 1, 8, 1), PartPose.offsetAndRotation(8.0f, -37.0f, 0.5f, 1.396263f, -0.3316126f, -0.1745329f));
        giro.addOrReplaceChild("Shield", CubeListBuilder.create().texOffs(84, 45).addBox(-3.0f, -2.0f, -9.0f, 20, 30, 2), PartPose.offsetAndRotation(-8.0f, -37.0f, 0.5f, -0.0872665f, 0.6806784f, 0.0872665f));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        this.cabeça.yRot = estado.yRot * Mth.DEG_TO_RAD;
        this.cabeça.xRot = estado.xRot * Mth.DEG_TO_RAD;
        float gira = estado.ageInTicks * 0.2f;
        for (ModelPart gavinha : this.gavinhas) gavinha.yRot = gira;
        for (ModelPart peça : this.foice) peça.visible = estado.foice;

        float t = estado.tempo;
        float fx = 0, fy = 0, fz = 0, ey = 0, ez = 0, roda = 0;
        switch (estado.ação) {
            case SPINNING -> {
                float graus = t < 20.0f ? 60.0f * (t / 20.0f) : 60.0f;
                fz = -graus * Mth.DEG_TO_RAD;
                ez = graus * Mth.DEG_TO_RAD;
                roda = -40.0f * t;
            }
            case STRIKE -> {
                if (t < 10.0f) {
                    fx = -120.0f * (t / 10.0f);
                    fy = 60.0f * (t / 10.0f);
                } else if (t < 13.0f) {
                    float pct = (t - 10.0f) / 3.0f;
                    fx = -120.0f + 120.0f * pct;
                    fy = 60.0f - 60.0f * pct;
                }
                fx *= Mth.DEG_TO_RAD;
                fy *= Mth.DEG_TO_RAD;
                ey = fy;
                roda = ey * Mth.RAD_TO_DEG;
            }
            case SHIELD_BASH -> {
                if (t < 10.0f) ey = -60.0f * (t / 10.0f);
                else if (t < 13.0f) ey = -60.0f + 60.0f * ((t - 10.0f) / 3.0f);
                ey *= Mth.DEG_TO_RAD;
                fy = ey / 2.0f;
                roda = ey * Mth.RAD_TO_DEG;
            }
            case THROWING_SICKLE -> {
                float graus = 0.0f;
                if (t < 10.0f) graus = -180.0f * (t / 10.0f);
                else if (t < 13.0f) graus = -180.0f + 180.0f * ((t - 10.0f) / 3.0f);
                fx = graus * Mth.DEG_TO_RAD;
            }
            default -> {
            }
        }
        this.giro.yRot = roda * Mth.DEG_TO_RAD;
        for (ModelPart peça : this.braçoFoice) {
            peça.xRot += fx;
            peça.yRot += fy;
            peça.zRot += fz;
        }
        for (ModelPart peça : this.escudo) {
            peça.yRot += ey;
            peça.zRot += ez;
        }
    }
}
