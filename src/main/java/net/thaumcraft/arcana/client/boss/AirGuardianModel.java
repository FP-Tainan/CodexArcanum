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
 * O <b>Guardião do Ar</b> ({@code ModelAirGuardian}): um tronco pequeno que flutua sobre duas bolas cruzadas no
 * lugar das pernas. As bolas giram sem parar e o corpo sobe e desce, um pouco atrás delas.
 *
 * <p>No furacão ele roda inteiro, com os braços para o alto.
 */
public class AirGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart giro, bolas, tronco;
    private final ModelPart bola1, bola2, cabeça, braçoD, ombroD, braçoE, ombroE;

    public AirGuardianModel(ModelPart raiz) {
        super(raiz);
        this.giro = raiz.getChild("giro");
        this.bolas = this.giro.getChild("bolas");
        this.tronco = this.giro.getChild("tronco");
        this.bola1 = this.bolas.getChild("Ball1");
        this.bola2 = this.bolas.getChild("Ball2");
        this.cabeça = this.tronco.getChild("Head");
        this.braçoD = this.tronco.getChild("RightArm");
        this.ombroD = this.tronco.getChild("RightShoulder");
        this.braçoE = this.tronco.getChild("LeftArm");
        this.ombroE = this.tronco.getChild("LeftShoulder");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition giro = malha.getRoot().addOrReplaceChild("giro", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bolas = giro.addOrReplaceChild("bolas", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition tronco = giro.addOrReplaceChild("tronco", CubeListBuilder.create(), PartPose.ZERO);
        bolas.addOrReplaceChild("Ball1", CubeListBuilder.create().texOffs(21, 0).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6), PartPose.offsetAndRotation(0.0f, 10.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (Math.PI / 4)));
        bolas.addOrReplaceChild("Ball2", CubeListBuilder.create().texOffs(21, 0).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6), PartPose.offsetAndRotation(0.0f, 10.0f, 0.0f, (float) (-Math.PI / 4), -1.570796f, (float) (-Math.PI / 4)));
        tronco.addOrReplaceChild("LowerTorso", CubeListBuilder.create().texOffs(0, 21).addBox(-2.0f, -6.0f, -2.0f, 4, 6, 4), PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tronco.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(0, 32).addBox(-3.0f, -8.0f, -3.0f, 6, 8, 6), PartPose.offsetAndRotation(0.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tronco.addOrReplaceChild("RightShoulder", CubeListBuilder.create().texOffs(0, 47).addBox(-4.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(-3.0f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tronco.addOrReplaceChild("LeftShoulder", CubeListBuilder.create().texOffs(0, 56).addBox(0.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(3.0f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tronco.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(17, 55).addBox(-3.5f, 2.0f, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(-3.0f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tronco.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(17, 55).addBox(0.5f, 2.0f, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(3.0f, -7.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tronco.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(17, 17).addBox(-3.5f, -7.0f, -3.5f, 7, 7, 7), PartPose.offsetAndRotation(0.0f, -9.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        float idade = estado.ageInTicks;
        float t = estado.tempo;
        this.cabeça.xRot = estado.xRot * Mth.DEG_TO_RAD;
        this.cabeça.yRot = estado.yRot * Mth.DEG_TO_RAD;
        if (estado.ação == net.thaumcraft.arcana.boss.GuardianAction.SPINNING) this.giro.yRot = (-40.0f * t % 360.0f) * Mth.DEG_TO_RAD;
        // as bolas sobem e descem, e o corpo vai atrás delas
        this.bolas.y = Mth.sin(idade / 10.0f) / 17.0f * 16.0f;
        this.tronco.y = this.bolas.y + Mth.sin(idade / 10.0f - 2.0f) / 17.0f * 16.0f;
        float órbita = (idade * 2.0f % 360.0f) * Mth.DEG_TO_RAD;
        this.bola1.yRot += órbita;
        this.bola2.yRot += órbita;
        this.bola2.xRot += órbita - Mth.PI / 4.0f;
        float direito = 0.0f, esquerdo = 0.0f;
        switch (estado.ação) {
            case CASTING -> {
                direito = FireGuardianModel.lança(t);
                if (estado.braçoEsquerdo) {
                    esquerdo = direito;
                    direito = 0.0f;
                }
            }
            case LONG_CASTING -> direito = esquerdo = FireGuardianModel.lança(t);
            case SPINNING -> direito = esquerdo = Math.min(180.0f, 180.0f * (t / 20.0f)) * Mth.DEG_TO_RAD;
            default -> {
            }
        }
        this.braçoD.xRot = this.ombroD.xRot = direito;
        this.braçoE.xRot = this.ombroE.xRot = esquerdo;
    }
}
