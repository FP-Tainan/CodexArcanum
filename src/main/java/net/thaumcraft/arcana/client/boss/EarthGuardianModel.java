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
 * O {@code ModelEarthGuardian}: as caixas do original, número por número, numa folha de 64 por 64.
 *
 * <p>O original empurrava e girava o corpo inteiro com o OpenGL antes de desenhar cada peça; aqui isso vira duas
 * peças vazias por cima de todas: o <b>giro</b>, que inclina o corpo na Pancada e no arremesso e o rodopia no
 * Golpe, e o <b>corpo</b>, que sobe e desce devagar. O bastão e a pedra ficam numa terceira, que balança a metade.
 */
public class EarthGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart giro, corpo, baixo, cabeça;
    private final ModelPart[] bastões;
    private final ModelPart braçoE1, braçoE2, ombroE1, ombroE2, braçoD1, braçoD2, ombroD1, ombroD2;
    private final ModelPart[] pedras;

    public EarthGuardianModel(ModelPart raiz) {
        super(raiz);
        this.giro = raiz.getChild("giro");
        this.corpo = this.giro.getChild("corpo");
        this.baixo = this.corpo.getChild("baixo");
        this.cabeça = this.corpo.getChild("Head");
        this.bastões = new ModelPart[]{this.baixo.getChild("RodMain"), this.baixo.getChild("Rod1"), this.baixo.getChild("Rod2"),
                this.baixo.getChild("Rod3"), this.baixo.getChild("Rod4")};
        this.braçoE1 = this.corpo.getChild("LeftArm1");
        this.braçoE2 = this.corpo.getChild("LeftArm2");
        this.ombroE1 = this.corpo.getChild("LeftShoulder1");
        this.ombroE2 = this.corpo.getChild("LeftShoulder2");
        this.braçoD1 = this.corpo.getChild("RightArmUpper");
        this.braçoD2 = this.corpo.getChild("RightArmLower");
        this.ombroD1 = this.corpo.getChild("RightShoulder1");
        this.ombroD2 = this.corpo.getChild("RightShoulder2");
        this.pedras = new ModelPart[]{this.baixo.getChild("Rock1"), this.baixo.getChild("Rock2"), this.baixo.getChild("Rock3")};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition giro = raiz.addOrReplaceChild("giro", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition corpo = giro.addOrReplaceChild("corpo", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition baixo = corpo.addOrReplaceChild("baixo", CubeListBuilder.create(), PartPose.ZERO);
        // Core2 não é desenhada no original
        baixo.addOrReplaceChild("Rod3", CubeListBuilder.create().texOffs(42, 31).addBox(-2.5f, -5.0f, 1.5f, 1, 10, 1), PartPose.offsetAndRotation(0.0f, 11.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        baixo.addOrReplaceChild("Rod4", CubeListBuilder.create().texOffs(42, 31).addBox(1.5f, -5.0f, 1.5f, 1, 10, 1), PartPose.offsetAndRotation(0.0f, 11.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        baixo.addOrReplaceChild("Rod2", CubeListBuilder.create().texOffs(42, 31).addBox(-2.5f, -5.0f, -2.5f, 1, 10, 1), PartPose.offsetAndRotation(0.0f, 11.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        baixo.addOrReplaceChild("Rod1", CubeListBuilder.create().texOffs(42, 31).addBox(1.5f, -5.0f, -2.5f, 1, 10, 1), PartPose.offsetAndRotation(0.0f, 11.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Core1", CubeListBuilder.create().texOffs(33, 2).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6), PartPose.offsetAndRotation(0.0f, -2.0f, 0.0f, -Mth.PI / 4.0f, -Mth.HALF_PI, -Mth.PI / 4.0f));
        corpo.addOrReplaceChild("LeftShoulder1", CubeListBuilder.create().texOffs(0, 31).addBox(-1.0f, -1.0f, -4.0f, 8, 8, 8), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, -0.6108652f));
        corpo.addOrReplaceChild("Shoulders", CubeListBuilder.create().texOffs(0, 21).addBox(-5.0f, -3.0f, -3.0f, 10, 3, 6), PartPose.offsetAndRotation(0.0f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightArmUpper", CubeListBuilder.create().texOffs(33, 18).addBox(-8.5f, 3.0f, -2.0f, 4, 8, 4), PartPose.offsetAndRotation(-2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("LeftArm1", CubeListBuilder.create().texOffs(33, 18).addBox(4.5f, 3.0f, -2.0f, 4, 8, 4), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightArmLower", CubeListBuilder.create().texOffs(50, 17).addBox(-8.0f, 11.0f, -1.5f, 3, 10, 3), PartPose.offsetAndRotation(-2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("LeftArm2", CubeListBuilder.create().texOffs(50, 17).addBox(5.0f, 11.0f, -1.5f, 3, 10, 3), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        baixo.addOrReplaceChild("RodMain", CubeListBuilder.create().texOffs(33, 31).addBox(-1.0f, -7.0f, -1.0f, 2, 16, 2), PartPose.offsetAndRotation(0.0f, 11.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck", CubeListBuilder.create().texOffs(0, 15).addBox(-2.0f, -1.0f, -2.0f, 4, 1, 4), PartPose.offsetAndRotation(0.0f, -10.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -6.0f, -4.0f, 8, 6, 8), PartPose.offsetAndRotation(0.0f, -11.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("LeftShoulder2", CubeListBuilder.create().texOffs(0, 48).addBox(0.0f, 0.0f, -5.0f, 6, 6, 10), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, -0.6108652f));
        corpo.addOrReplaceChild("RightShoulder2", CubeListBuilder.create().texOffs(0, 48).addBox(-6.0f, 0.0f, -5.0f, 6, 6, 10), PartPose.offsetAndRotation(-2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.6108652f));
        corpo.addOrReplaceChild("RightShoulder1", CubeListBuilder.create().texOffs(0, 31).addBox(-7.0f, -1.0f, -4.0f, 8, 8, 8), PartPose.offsetAndRotation(-2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.6108652f));
        baixo.addOrReplaceChild("Rock1", CubeListBuilder.create().texOffs(0, 31).addBox(-2.0f, 17.76f, -4.0f, 7, 8, 8), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        baixo.addOrReplaceChild("Rock2", CubeListBuilder.create().texOffs(1, 32).addBox(-10.0f, 18.76f, -4.0f, 8, 6, 7), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        baixo.addOrReplaceChild("Rock3", CubeListBuilder.create().texOffs(1, 32).addBox(-6.0f, 16.76f, -2.0f, 8, 6, 7), PartPose.offsetAndRotation(2.5f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        float idade = estado.ageInTicks;
        float sobe = Mth.sin(idade / 7.0f) / 15.0f;
        this.corpo.y = sobe * 16.0f;
        this.baixo.y = -sobe * 8.0f;
        this.cabeça.xRot = estado.xRot * Mth.DEG_TO_RAD;
        this.cabeça.yRot = estado.yRot * Mth.DEG_TO_RAD;
        for (ModelPart bastão : this.bastões) bastão.yRot = idade * 0.02f;
        for (ModelPart pedra : this.pedras) pedra.visible = estado.pedra;

        float t = estado.tempo;
        float lax = 0, rax = 0, lay = 0, ray = 0, laz = 0, raz = 0, lsz = 0, rsz = 0;
        float inclina = 0, desce = 0, roda = 0;
        switch (estado.ação) {
            case SMASH -> {
                float max = 120.0f, fim = 90.0f, devagar = 16.0f, depressa = 4.0f, segura = 10.0f, ergue = 10.0f;
                if (t < devagar) {
                    lax = -max * (t / devagar) * Mth.DEG_TO_RAD;
                } else if (t < devagar + depressa) {
                    float pct = (t - devagar) / depressa;
                    float graus = -max + fim * pct;
                    lax = graus * Mth.DEG_TO_RAD;
                    inclina = (max + graus) / 2.0f;
                    desce = pct;
                } else if (t < devagar + depressa + segura) {
                    lax = -fim * Mth.DEG_TO_RAD;
                    inclina = fim / 2.0f;
                    desce = 1.0f;
                } else {
                    float pct = 1.0f - (t - devagar - depressa - segura) / ergue;
                    float graus = -max + fim * pct;
                    lax = (-max + fim * (1.0f - pct)) * Mth.DEG_TO_RAD;
                    inclina = (max + graus) / 2.0f;
                    desce = pct;
                }
                rax = lax;
                lay = ray = lax / 2.0f;
            }
            case STRIKE -> {
                float max = 50.0f, devagar = 4.0f, depressa = 11.0f;
                if (t < devagar) {
                    laz = -max * (t / devagar) * Mth.DEG_TO_RAD;
                } else if (t < devagar + depressa) {
                    float pct = (t - devagar) / depressa;
                    laz = (-max + max * pct) * Mth.DEG_TO_RAD;
                    roda = estado.braçoEsquerdo ? 360.0f * pct : -360.0f * pct;
                }
                if (!estado.braçoEsquerdo) {
                    raz = -laz;
                    rsz = laz;
                    laz = 0.0f;
                } else {
                    lsz = laz;
                }
            }
            case THROWING_ROCK -> {
                float max = 120.0f, fim = 60.0f, devagar = 8.0f, depressa = 10.0f, segura = 7.0f;
                if (t < devagar) {
                    float pct = t / devagar;
                    float graus = -max * pct;
                    lax = graus * Mth.DEG_TO_RAD;
                    inclina = -graus / 2.0f;
                    desce = pct;
                } else if (t < devagar + depressa) {
                    float pct = 1.0f - (t - devagar) / depressa;
                    lax = (-fim * (1.0f - pct) - max) * Mth.DEG_TO_RAD;
                    inclina = max * pct / 2.0f;
                    desce = pct;
                } else if (t < devagar + depressa + segura) {
                    lax = (-fim - max) * Mth.DEG_TO_RAD;
                } else {
                    float pct = 1.0f - (t - devagar - depressa - segura) / 5.0f;
                    lax = (-fim - max) * pct * Mth.DEG_TO_RAD;
                }
                rax = lax;
                lay = ray = lax / 4.0f;
            }
            default -> {
            }
        }
        this.giro.xRot = inclina * Mth.DEG_TO_RAD;
        this.giro.yRot = roda * Mth.DEG_TO_RAD;
        this.corpo.y += desce * 16.0f;

        this.braçoE1.xRot += lax;
        this.braçoE2.xRot += lax;
        this.braçoE1.zRot += laz;
        this.braçoE2.zRot += laz;
        this.ombroE1.xRot += lax;
        this.ombroE2.xRot += lax;
        this.ombroE1.yRot += lay;
        this.ombroE2.yRot += lay;
        this.ombroE1.zRot += lsz;
        this.ombroE2.zRot += lsz;
        this.braçoD1.xRot += rax;
        this.braçoD2.xRot += rax;
        this.braçoD1.zRot += raz;
        this.braçoD2.zRot += raz;
        this.ombroD1.xRot += rax;
        this.ombroD2.xRot += rax;
        this.ombroD1.yRot -= ray;
        this.ombroD2.yRot -= ray;
        this.ombroD1.zRot -= rsz;
        this.ombroD2.zRot -= rsz;
        for (ModelPart pedra : this.pedras) pedra.xRot += rax;
    }
}
