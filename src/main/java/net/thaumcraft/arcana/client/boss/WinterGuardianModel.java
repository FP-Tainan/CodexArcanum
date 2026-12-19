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
 * O {@code ModelWinterGuardian}: as caixas do original, número por número, numa folha de 128 por 128.
 *
 * <p>O original girava e empurrava o corpo inteiro com o OpenGL nos golpes; aqui são três peças vazias por cima de
 * tudo: a que <b>inclina</b> para a frente, a que <b>roda</b> em volta do eixo e a que <b>desce</b> na Pancada. Os
 * enfeites, as barras, os ombros e as bolas de baixo orbitam devagar; cada braço some enquanto está no ar.
 */
public class WinterGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart inclina, roda, corpo;
    private final ModelPart[] cabeça, orbitam, contrários, esquerdo, direito;

    public WinterGuardianModel(ModelPart raiz) {
        super(raiz);
        this.inclina = raiz.getChild("inclina");
        this.roda = this.inclina.getChild("roda");
        this.corpo = this.roda.getChild("corpo");
        this.cabeça = partes("head1", "head2", "head3", "head4", "head5");
        this.orbitam = partes("ornament1", "ornament2", "ornament3", "ornament4", "bar1", "bar2", "bar3", "bar4");
        // os ombros e as bolas giram nos dois eixos; dois dos ombros, ao contrário
        this.contrários = partes("rightshoulder2", "leftshoulder2");
        this.esquerdo = partes("leftarm", "lefthand1", "lefthand2", "lefthand3", "lefthand4");
        this.direito = partes("rightarm", "righthand1", "righthand2", "righthand3", "righthand4");
    }

    private ModelPart[] partes(String... nomes) {
        ModelPart[] achou = new ModelPart[nomes.length];
        for (int i = 0; i < nomes.length; i++) achou[i] = this.corpo.getChild(nomes[i]);
        return achou;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition corpo = malha.getRoot().addOrReplaceChild("inclina", CubeListBuilder.create(), PartPose.ZERO)
                .addOrReplaceChild("roda", CubeListBuilder.create(), PartPose.ZERO)
                .addOrReplaceChild("corpo", CubeListBuilder.create(), PartPose.ZERO);
        corpo.addOrReplaceChild("Shape1", CubeListBuilder.create().texOffs(96, 42).addBox(-4.0f, -4.0f, -4.0f, 8, 8, 8), PartPose.offsetAndRotation(0.0f, -5.0f, 0.0f, 0.0f, 0.0f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("Shape2", CubeListBuilder.create().texOffs(92, 23).addBox(-4.0f, -4.0f, -5.0f, 8, 8, 10), PartPose.offsetAndRotation(0.0f, -9.0f, 0.0f, 0.0f, 0.0f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("Shape3", CubeListBuilder.create().texOffs(84, 0).addBox(-5.0f, -5.0f, -6.0f, 10, 10, 12), PartPose.offsetAndRotation(-7.0f, -14.9f, 0.0f, 0.0f, 0.0f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("Shape4", CubeListBuilder.create().texOffs(84, 0).addBox(-5.0f, -5.0f, -6.0f, 10, 10, 12), PartPose.offsetAndRotation(7.0f, -14.9f, 0.0f, 0.0f, 0.0f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("Shape5", CubeListBuilder.create().texOffs(69, 110).addBox(-7.0f, -7.0f, -5.5f, 14, 7, 11), PartPose.offsetAndRotation(0.0f, -15.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("head1", CubeListBuilder.create().texOffs(79, 95).addBox(-5.0f, -4.0f, -5.0f, 10, 4, 10), PartPose.offsetAndRotation(0.0f, -22.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("head5", CubeListBuilder.create().texOffs(79, 95).addBox(-5.0f, -10.0f, -5.0f, 10, 4, 10), PartPose.offsetAndRotation(0.0f, -22.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("head4", CubeListBuilder.create().texOffs(89, 73).addBox(2.0f, -6.0f, -4.5f, 2, 1, 9), PartPose.offsetAndRotation(0.0f, -22.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("head3", CubeListBuilder.create().texOffs(89, 73).addBox(-4.0f, -6.0f, -4.5f, 2, 1, 9), PartPose.offsetAndRotation(0.0f, -22.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(83, 84).addBox(-5.0f, -6.0f, -3.0f, 10, 2, 8), PartPose.offsetAndRotation(0.0f, -22.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("rightshoulder1", CubeListBuilder.create().texOffs(112, 72).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(-12.0f, -22.0f, 0.0f, (float) (Math.PI / 4), -1.570796f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("rightshoulder2", CubeListBuilder.create().texOffs(112, 72).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(-12.0f, -22.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (Math.PI / 4)));
        corpo.addOrReplaceChild("leftshoulder2", CubeListBuilder.create().texOffs(112, 72).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(12.0f, -22.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (Math.PI / 4)));
        corpo.addOrReplaceChild("leftshoulder1", CubeListBuilder.create().texOffs(112, 72).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(12.0f, -22.0f, 0.0f, (float) (Math.PI / 4), -1.570796f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("lowerball2", CubeListBuilder.create().texOffs(104, 59).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (-Math.PI / 4)));
        corpo.addOrReplaceChild("lowerball1", CubeListBuilder.create().texOffs(104, 59).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (Math.PI / 4)));
        corpo.addOrReplaceChild("bar2", CubeListBuilder.create().texOffs(120, 86).addBox(6.0f, -6.0f, -1.0f, 2, 12, 2), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("bar4", CubeListBuilder.create().texOffs(120, 86).addBox(-8.0f, -6.0f, -1.0f, 2, 12, 2), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("bar1", CubeListBuilder.create().texOffs(120, 101).addBox(-1.0f, -7.0f, -8.0f, 2, 14, 2), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("bar3", CubeListBuilder.create().texOffs(120, 101).addBox(-1.0f, -7.0f, 6.0f, 2, 14, 2), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("ornament1", CubeListBuilder.create().texOffs(120, 81).addBox(-0.5f, -1.5f, -10.00667f, 3, 3, 1), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, (float) (Math.PI / 4), 0.0f));
        corpo.addOrReplaceChild("ornament4", CubeListBuilder.create().texOffs(120, 81).addBox(-1.5f, -1.5f, 8.5f, 3, 3, 1), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, (float) (Math.PI / 4), 0.0f));
        corpo.addOrReplaceChild("ornament2", CubeListBuilder.create().texOffs(120, 81).addBox(-1.5f, -1.5f, -9.5f, 3, 3, 1), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, (float) (-Math.PI / 4), 0.0f));
        corpo.addOrReplaceChild("ornament3", CubeListBuilder.create().texOffs(120, 81).addBox(-1.5f, -1.5f, 8.5f, 3, 3, 1), PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.0f, (float) (-Math.PI / 4), 0.0f));
        corpo.addOrReplaceChild("leftarm", CubeListBuilder.create().texOffs(59, 0).addBox(-3.0f, 0.0f, -3.0f, 6, 26, 6), PartPose.offsetAndRotation(20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("rightarm", CubeListBuilder.create().texOffs(59, 0).addBox(-3.0f, 0.0f, -3.0f, 6, 26, 6), PartPose.offsetAndRotation(-20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("righthand3", CubeListBuilder.create().texOffs(81, 59).addBox(-3.0f, 27.0f, -2.0f, 6, 1, 5), PartPose.offsetAndRotation(-20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("lefthand2", CubeListBuilder.create().texOffs(81, 59).addBox(-3.0f, 27.0f, -2.0f, 6, 1, 5), PartPose.offsetAndRotation(20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("righthand2", CubeListBuilder.create().texOffs(91, 66).addBox(-3.0f, 26.0f, -2.0f, 1, 1, 5), PartPose.offsetAndRotation(-20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("righthand4", CubeListBuilder.create().texOffs(91, 66).addBox(2.0f, 26.0f, -2.0f, 1, 1, 5), PartPose.offsetAndRotation(-20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("lefthand3", CubeListBuilder.create().texOffs(91, 66).addBox(2.0f, 26.0f, -2.0f, 1, 1, 5), PartPose.offsetAndRotation(20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("lefthand4", CubeListBuilder.create().texOffs(91, 66).addBox(-3.0f, 26.0f, -2.0f, 1, 1, 5), PartPose.offsetAndRotation(20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("lefthand1", CubeListBuilder.create().texOffs(120, 118).addBox(-3.0f, 26.0f, -1.0f, 3, 2, 1), PartPose.offsetAndRotation(20.0f, -17.0f, -2.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("righthand1", CubeListBuilder.create().texOffs(120, 118).addBox(0.0f, 26.0f, -3.0f, 3, 2, 1), PartPose.offsetAndRotation(-20.0f, -17.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        for (ModelPart peça : this.cabeça) {
            peça.xRot = estado.xRot * Mth.DEG_TO_RAD;
            peça.yRot = estado.yRot * Mth.DEG_TO_RAD;
        }
        float órbita = estado.ageInTicks * 2.0f * Mth.DEG_TO_RAD;
        for (ModelPart peça : this.orbitam) peça.yRot += órbita;
        for (String nome : new String[]{"rightshoulder1", "leftshoulder1", "lowerball1", "lowerball2"}) {
            ModelPart peça = this.corpo.getChild(nome);
            peça.xRot += órbita;
            peça.yRot += órbita;
        }
        for (ModelPart peça : this.contrários) {
            peça.xRot -= órbita;
            peça.yRot -= órbita;
        }
        for (ModelPart peça : this.esquerdo) peça.visible = estado.braçoE;
        for (ModelPart peça : this.direito) peça.visible = estado.braçoD;

        float t = estado.tempo;
        float braço = 0.0f, braçoD = 0.0f, inclina = 0.0f, roda = 0.0f, desce = 0.0f;
        boolean usaDireito = !estado.braçoE;
        switch (estado.ação) {
            case SMASH -> {
                float max = 120.0f, fim = 90.0f, devagar = 16.0f, depressa = 4.0f, segura = 10.0f, ergue = 10.0f;
                if (t < devagar) {
                    braço = -max * (t / devagar);
                } else if (t < devagar + depressa) {
                    float pct = (t - devagar) / depressa;
                    braço = -max + fim * pct;
                    inclina = (max + braço) / 2.0f;
                    desce = pct;
                } else if (t < devagar + depressa + segura) {
                    braço = -fim;
                    inclina = fim / 2.0f;
                    desce = 1.0f;
                } else {
                    float pct = 1.0f - (t - devagar - depressa - segura) / ergue;
                    braço = -max + fim * (1.0f - pct);
                    inclina = (max + (-max + fim * pct)) / 2.0f;
                    desce = pct;
                }
                braçoD = braço;
                usaDireito = false;
            }
            case STRIKE -> {
                if (t < 9.0f) {
                    braço = -110.0f * (t / 9.0f);
                } else if (t < 15.0f) {
                    float pct = (t - 9.0f) / 6.0f;
                    braço = -110.0f + 110.0f * pct;
                    inclina = 40.0f * pct;
                    roda = estado.braçoE ? 40.0f * pct : -40.0f * pct;
                }
            }
            case LAUNCHING -> {
                braço = t < 12.0f ? -95.0f * (t / 12.0f) : -95.0f;
                if (t >= 12.0f && t < 16.0f) {
                    float pct = (t - 12.0f) / 4.0f;
                    roda = estado.braçoE ? -40.0f * pct : 40.0f * pct;
                } else if (t >= 16.0f) {
                    float pct = Math.min((t - 16.0f) / 4.0f, 1.0f);
                    roda = estado.braçoE ? -40.0f + 40.0f * pct : 40.0f - 40.0f * pct;
                }
            }
            case SPINNING -> {
                if (t < 4.0f) {
                    braço = -50.0f * (t / 4.0f);
                } else if (t < 15.0f) {
                    float pct = (t - 4.0f) / 11.0f;
                    braço = -50.0f + 50.0f * pct;
                    roda = estado.braçoE ? 360.0f * pct : -360.0f * pct;
                }
                if (usaDireito) {
                    braçoD = -braço;
                    usaDireito = false;
                }
            }
            default -> {
            }
        }
        if (usaDireito) {
            braçoD = braço;
            braço = 0.0f;
        }
        this.inclina.xRot = inclina * Mth.DEG_TO_RAD;
        this.roda.yRot = roda * Mth.DEG_TO_RAD;
        this.corpo.y = desce * 16.0f;
        for (ModelPart peça : this.esquerdo) peça.xRot = braço * Mth.DEG_TO_RAD;
        for (ModelPart peça : this.direito) peça.xRot = braçoD * Mth.DEG_TO_RAD;
    }
}
