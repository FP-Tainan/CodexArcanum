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
 * O <b>Guardião do Fogo</b> ({@code ModelFireGuardian}): a cauda que afina para baixo, o pescoço curvo, a cabeça
 * com as orelhas e os dois braços longos, que balançam devagar.
 *
 * <p>No mergulho ele vira de cabeça para baixo e afunda; debaixo da terra não se desenha.
 */
public class FireGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart corpo;
    private final ModelPart[] cabeça;
    private final ModelPart braçoD1, braçoD2, braçoE1, braçoE2;

    public FireGuardianModel(ModelPart raiz) {
        super(raiz);
        this.corpo = raiz.getChild("corpo");
        this.cabeça = new ModelPart[7];
        for (int i = 0; i < 7; i++) this.cabeça[i] = this.corpo.getChild("Head" + (i + 1));
        this.braçoD1 = this.corpo.getChild("RightArm1");
        this.braçoD2 = this.corpo.getChild("RightArm2");
        this.braçoE1 = this.corpo.getChild("LeftArm1");
        this.braçoE2 = this.corpo.getChild("LeftArm2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition corpo = malha.getRoot().addOrReplaceChild("corpo", CubeListBuilder.create(), PartPose.ZERO);
        corpo.addOrReplaceChild("Body9", CubeListBuilder.create().texOffs(24, 15).addBox(-0.5f, 0.0f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(0.0f, -3.0f, 1.5f, (float) (-Math.PI / 12), 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body8", CubeListBuilder.create().texOffs(23, 15).addBox(-1.0f, 0.0f, -1.0f, 2, 6, 2), PartPose.offsetAndRotation(0.0f, -8.5f, 2.5f, -0.1745329f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body7", CubeListBuilder.create().texOffs(21, 15).addBox(-1.5f, 0.0f, -1.5f, 3, 5, 3), PartPose.offsetAndRotation(0.0f, -13.0f, 3.0f, -0.0872665f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body6", CubeListBuilder.create().texOffs(19, 15).addBox(-2.0f, 0.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(0.0f, -17.0f, 3.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body5", CubeListBuilder.create().texOffs(16, 14).addBox(-3.0f, 0.0f, -3.0f, 6, 3, 6), PartPose.offsetAndRotation(0.0f, -20.0f, 3.0f, 0.0872665f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body4", CubeListBuilder.create().texOffs(12, 13).addBox(-4.0f, -2.0f, -4.0f, 8, 2, 8), PartPose.offsetAndRotation(0.0f, -19.5f, 2.5f, 0.1745329f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body3", CubeListBuilder.create().texOffs(8, 10).addBox(-5.0f, -3.0f, -5.0f, 10, 3, 10), PartPose.offsetAndRotation(0.0f, -21.0f, 2.0f, (float) (Math.PI / 12), 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body2", CubeListBuilder.create().texOffs(4, 7).addBox(-6.0f, -4.0f, -6.0f, 12, 4, 12), PartPose.offsetAndRotation(0.0f, -23.0f, 1.0f, 0.3490659f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Body1", CubeListBuilder.create().texOffs(0, 3).addBox(-7.0f, -6.0f, -7.0f, 14, 6, 14), PartPose.offsetAndRotation(0.0f, -26.0f, 0.0f, 0.4363323f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck1", CubeListBuilder.create().texOffs(63, 115).addBox(-6.0f, -1.0f, -6.0f, 12, 1, 12), PartPose.offsetAndRotation(0.0f, -31.0f, -3.0f, 0.5061455f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck2", CubeListBuilder.create().texOffs(67, 117).addBox(-5.0f, -1.0f, -5.0f, 10, 1, 10), PartPose.offsetAndRotation(0.0f, -31.5f, -4.0f, 0.5585054f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck3", CubeListBuilder.create().texOffs(71, 119).addBox(-4.0f, -1.0f, -4.0f, 8, 1, 8), PartPose.offsetAndRotation(0.0f, -32.5f, -4.5f, 0.5934119f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck4", CubeListBuilder.create().texOffs(75, 121).addBox(-3.0f, -1.0f, -3.0f, 6, 1, 6), PartPose.offsetAndRotation(0.0f, -33.5f, -5.0f, 0.6632251f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck5", CubeListBuilder.create().texOffs(79, 123).addBox(-2.0f, -1.0f, -2.0f, 4, 1, 4), PartPose.offsetAndRotation(0.0f, -34.0f, -6.0f, (float) (Math.PI / 4), 0.0f, 0.0f));
        corpo.addOrReplaceChild("Neck6", CubeListBuilder.create().texOffs(83, 125).addBox(-1.0f, -1.0f, -1.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, -34.5f, -7.0f, 0.9075712f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightArm1", CubeListBuilder.create().texOffs(33, 110).addBox(-2.0f, -1.0f, -1.0f, 2, 16, 2), PartPose.offsetAndRotation(-8.0f, -29.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("RightArm2", CubeListBuilder.create().texOffs(42, 108).addBox(-4.0f, 15.0f, -2.0f, 6, 16, 4), PartPose.offsetAndRotation(-8.0f, -29.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("LeftArm1", CubeListBuilder.create().texOffs(33, 110).addBox(0.0f, -1.0f, -1.0f, 2, 16, 2), PartPose.offsetAndRotation(8.0f, -29.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("LeftArm2", CubeListBuilder.create().texOffs(42, 108).addBox(-2.0f, 15.0f, -2.0f, 6, 16, 4), PartPose.offsetAndRotation(8.0f, -29.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head1", CubeListBuilder.create().texOffs(63, 43).addBox(-4.0f, -3.0f, -8.0f, 8, 5, 8), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head6", CubeListBuilder.create().texOffs(63, 65).addBox(4.0f, -1.5f, -5.0f, 2, 3, 6), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head4", CubeListBuilder.create().texOffs(63, 65).addBox(-6.0f, -1.5f, -5.0f, 2, 3, 6), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head5", CubeListBuilder.create().texOffs(63, 57).addBox(-5.5f, -1.0f, 1.0f, 1, 2, 5), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head7", CubeListBuilder.create().texOffs(63, 57).addBox(4.5f, -1.0f, 1.0f, 1, 2, 5), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head2", CubeListBuilder.create().texOffs(14, 16).addBox(-3.5f, -2.0f, -11.0f, 7, 4, 3), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        corpo.addOrReplaceChild("Head3", CubeListBuilder.create().texOffs(63, 29).addBox(-2.5f, -1.5f, -13.0f, 5, 3, 2), PartPose.offsetAndRotation(0.0f, -35.0f, -8.0f, 0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    /** O braço que lança: sobe até 160 graus em dez batidas e desce a 80 em três. */
    static float lança(float t) {
        if (t < 10.0f) return -160.0f * (t / 10.0f) * Mth.DEG_TO_RAD;
        if (t < 13.0f) return (-160.0f + 80.0f * ((t - 10.0f) / 3.0f)) * Mth.DEG_TO_RAD;
        return -80.0f * Mth.DEG_TO_RAD;
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        this.corpo.visible = !estado.debaixo || estado.ação == GuardianAction.SPINNING;
        for (ModelPart parte : this.cabeça) {
            parte.xRot = estado.xRot * Mth.DEG_TO_RAD;
            parte.yRot = estado.yRot * Mth.DEG_TO_RAD;
        }
        float t = estado.tempo;
        float direito = 0.0f, esquerdo = 0.0f;
        switch (estado.ação) {
            case SPINNING -> {
                if (!estado.debaixo) {
                    if (t > 35.0f) this.corpo.y -= 3.0f * ((t - 35.0f) / 5.0f) * 16.0f;
                } else {
                    this.corpo.y += 2.0f * 16.0f;
                }
                if (t > 10.0f) this.corpo.xRot = Math.min(180.0f, 180.0f * ((t - 10.0f) / 20.0f)) * Mth.DEG_TO_RAD;
                direito = esquerdo = Mth.PI;
            }
            case LONG_CASTING -> direito = esquerdo = lança(t);
            case CASTING -> direito = lança(t);
            default -> {
            }
        }
        this.braçoD1.xRot += direito;
        this.braçoD2.xRot += direito;
        this.braçoE1.xRot += esquerdo;
        this.braçoE2.xRot += esquerdo;
        float balança = Mth.sin(estado.ageInTicks % 33.0f / 10.0f) / 10.0f;
        this.braçoD1.zRot = this.braçoD2.zRot = balança;
        this.braçoE1.zRot = this.braçoE2.zRot = -balança;
    }
}
