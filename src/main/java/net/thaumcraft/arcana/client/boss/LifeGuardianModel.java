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
 * O <b>Guardião da Vida</b> ({@code ModelLifeGuardian}): a pirâmide de degraus com as quatro colunas e as quatro
 * pontas gira devagar em volta de si e sobe e desce; as quatro rodas de fora não giram com ela, mas cada uma roda
 * no próprio eixo.
 */
public class LifeGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart giro;
    private final ModelPart roda21, roda22, roda23, roda24;

    public LifeGuardianModel(ModelPart raiz) {
        super(raiz);
        this.giro = raiz.getChild("giro");
        this.roda21 = raiz.getChild("Shape21");
        this.roda22 = raiz.getChild("Shape22");
        this.roda23 = raiz.getChild("Shape23");
        this.roda24 = raiz.getChild("Shape24");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition giro = raiz.addOrReplaceChild("giro", CubeListBuilder.create(), PartPose.ZERO);
        giro.addOrReplaceChild("Shape3", CubeListBuilder.create().texOffs(0, 79).mirror(false).addBox(-3.0f, -1.0f, -3.0f, 6, 1, 6), PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape4", CubeListBuilder.create().texOffs(0, 69).mirror(false).addBox(-4.0f, -1.0f, -4.0f, 8, 1, 8), PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape5", CubeListBuilder.create().texOffs(0, 57).mirror(false).addBox(-5.0f, -1.0f, -5.0f, 10, 1, 10), PartPose.offsetAndRotation(0.0f, 4.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape6", CubeListBuilder.create().texOffs(0, 38).mirror(false).addBox(-6.0f, -6.0f, -6.0f, 12, 6, 12), PartPose.offsetAndRotation(0.0f, 3.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape7", CubeListBuilder.create().texOffs(0, 24).mirror(false).addBox(-5.0f, -3.0f, -5.0f, 10, 3, 10), PartPose.offsetAndRotation(0.0f, -3.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape8", CubeListBuilder.create().texOffs(0, 13).mirror(false).addBox(-4.0f, -2.0f, -4.0f, 8, 2, 8), PartPose.offsetAndRotation(0.0f, -6.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape9", CubeListBuilder.create().texOffs(0, 5).mirror(false).addBox(-3.0f, -1.0f, -3.0f, 6, 1, 6), PartPose.offsetAndRotation(0.0f, -8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape10", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-1.5f, -1.0f, -1.5f, 3, 1, 3), PartPose.offsetAndRotation(0.0f, -9.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape11", CubeListBuilder.create().texOffs(0, 104).mirror(false).addBox(-8.0f, -1.0f, -1.0f, 16, 2, 2), PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, (float) ((float) (-Math.PI / 4)), 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape12", CubeListBuilder.create().texOffs(0, 104).mirror(false).addBox(-8.0f, -1.0f, -1.0f, 16, 2, 2), PartPose.offsetAndRotation(0.0f, 6.0f, 0.0f, (float) ((float) (-Math.PI / 4)), -1.570796f, 0.0f));
        giro.addOrReplaceChild("Shape13", CubeListBuilder.create().texOffs(9, 109).mirror(false).addBox(-1.0f, -10.0f, -1.0f, 2, 11, 2), PartPose.offsetAndRotation(7.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape14", CubeListBuilder.create().texOffs(27, 109).mirror(false).addBox(-1.0f, -10.0f, -1.0f, 2, 11, 2), PartPose.offsetAndRotation(-7.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape15", CubeListBuilder.create().texOffs(18, 109).mirror(false).addBox(-1.0f, -10.0f, -1.0f, 2, 11, 2), PartPose.offsetAndRotation(0.0f, 5.0f, 7.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape16", CubeListBuilder.create().texOffs(0, 109).mirror(false).addBox(-1.0f, -10.0f, -1.0f, 2, 11, 2), PartPose.offsetAndRotation(0.0f, 5.0f, -7.0f, 0.0f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape17", CubeListBuilder.create().texOffs(36, 114).mirror(false).addBox(-0.5f, -6.0f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(-7.0f, -5.0f, 0.0f, 0.0f, 0.0f, 0.4537856f));
        giro.addOrReplaceChild("Shape18", CubeListBuilder.create().texOffs(36, 114).mirror(false).addBox(-0.5f, -6.0f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(7.0f, -5.0f, 0.0f, 0.0f, 0.0f, -0.4537856f));
        giro.addOrReplaceChild("Shape19", CubeListBuilder.create().texOffs(36, 114).mirror(false).addBox(-0.5f, -6.0f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(0.0f, -5.0f, -7.0f, -0.4537856f, 0.0f, 0.0f));
        giro.addOrReplaceChild("Shape20", CubeListBuilder.create().texOffs(36, 114).mirror(false).addBox(-0.5f, -6.0f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(0.0f, -5.0f, 7.0f, 0.4537856f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Shape21", CubeListBuilder.create().texOffs(41, 114).mirror(false).addBox(-7.0f, -7.0f, 0.0f, 14, 14, 0), PartPose.offsetAndRotation(0.0f, 0.0f, -9.0f, 0.0f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Shape22", CubeListBuilder.create().texOffs(41, 114).mirror(false).addBox(-7.0f, -7.0f, 0.0f, 14, 14, 0), PartPose.offsetAndRotation(0.0f, 0.0f, 9.0f, 0.0f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Shape23", CubeListBuilder.create().texOffs(41, 100).mirror(false).addBox(0.0f, -7.0f, -7.0f, 0, 14, 14), PartPose.offsetAndRotation(9.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Shape24", CubeListBuilder.create().texOffs(41, 100).mirror(false).addBox(0.0f, -7.0f, -7.0f, 0, 14, 14), PartPose.offsetAndRotation(-9.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        float idade = estado.ageInTicks;
        // o glRotatef((idade) * 2) e o sobe-e-desce do original, em volta do meio do modelo
        this.giro.yRot = idade * 2.0f * Mth.DEG_TO_RAD;
        this.giro.y = Mth.sin(idade / 15.0f) / 10.0f * 16.0f;
        float roda = idade * 0.05f;
        this.roda21.zRot = roda;
        this.roda22.zRot = roda;
        this.roda23.xRot = roda;
        this.roda24.xRot = roda;
    }
}
