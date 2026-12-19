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
 * O {@code ModelWaterGuardian}: o corpo de vidro, os oito tentáculos, as quatro barras e os oito enfeites que
 * giram em volta, na folha de 64 por 64 do original.
 *
 * <p>O corpo inteiro flutua num balanço lento (a peça <b>tudo</b>, que também rodopia no Giro e no lançamento), e
 * os enfeites balançam no dobro do tempo por cima disso. As cópias giram os enfeites para o outro lado.
 */
public class WaterGuardianModel extends EntityModel<GuardianRenderState> {
    private final ModelPart tudo, enfeites;
    private final ModelPart[] giram;
    private final ModelPart tEsq, tDir, tFrente, tTrás, tFE, tTE, tTD, tFD;

    public WaterGuardianModel(ModelPart raiz) {
        super(raiz);
        this.tudo = raiz.getChild("tudo");
        this.enfeites = this.tudo.getChild("enfeites");
        this.giram = new ModelPart[]{this.enfeites.getChild("ornament1"), this.enfeites.getChild("ornament2"),
                this.enfeites.getChild("ornament3"), this.enfeites.getChild("ornament4"), this.enfeites.getChild("ornament5"),
                this.enfeites.getChild("ornament6"), this.enfeites.getChild("ornament7"), this.enfeites.getChild("ornament8"),
                this.tudo.getChild("bar1"), this.tudo.getChild("bar2"), this.tudo.getChild("bar3"), this.tudo.getChild("bar4")};
        this.tEsq = this.tudo.getChild("tentacleleft");
        this.tDir = this.tudo.getChild("tentacleright");
        this.tFrente = this.tudo.getChild("tentaclefront");
        this.tTrás = this.tudo.getChild("tentacleback");
        this.tFE = this.tudo.getChild("tentaclefrontleft");
        this.tTE = this.tudo.getChild("tentaclebackleft");
        this.tTD = this.tudo.getChild("tentaclebackright");
        this.tFD = this.tudo.getChild("tentaclefrontright");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition tudo = raiz.addOrReplaceChild("tudo", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition enfeites = tudo.addOrReplaceChild("enfeites", CubeListBuilder.create(), PartPose.ZERO);
        tudo.addOrReplaceChild("Shape1", CubeListBuilder.create().texOffs(10, 56).addBox(-2.0f, -2.0f, -2.0f, 4, 4, 4), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, -Mth.PI / 4.0f, -Mth.HALF_PI, Mth.PI / 4.0f));
        tudo.addOrReplaceChild("Shape4", CubeListBuilder.create().texOffs(0, 42).addBox(-5.0f, 0.0f, -1.0f, 10, 5, 1), PartPose.offsetAndRotation(0.0f, 4.0f, -4.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape5", CubeListBuilder.create().texOffs(0, 42).addBox(-5.0f, 0.0f, 0.0f, 10, 5, 1), PartPose.offsetAndRotation(0.0f, 4.0f, 4.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape6", CubeListBuilder.create().texOffs(0, 28).addBox(0.0f, 0.0f, -4.0f, 1, 5, 8), PartPose.offsetAndRotation(4.0f, 4.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape7", CubeListBuilder.create().texOffs(0, 28).addBox(-1.0f, 0.0f, -4.0f, 1, 5, 8), PartPose.offsetAndRotation(-4.0f, 4.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentaclefrontleft", CubeListBuilder.create().texOffs(0, 49).addBox(0.0f, 0.0f, -1.0f, 1, 14, 1), PartPose.offsetAndRotation(3.0f, 9.0f, -3.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentaclebackleft", CubeListBuilder.create().texOffs(0, 49).addBox(0.0f, 0.0f, 0.0f, 1, 14, 1), PartPose.offsetAndRotation(3.0f, 9.0f, 3.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape11", CubeListBuilder.create().texOffs(27, 62).addBox(-4.0f, 0.0f, 0.0f, 8, 1, 1), PartPose.offsetAndRotation(0.0f, 8.0f, -4.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentaclebackright", CubeListBuilder.create().texOffs(0, 49).addBox(-1.0f, 0.0f, 0.0f, 1, 14, 1), PartPose.offsetAndRotation(-3.0f, 9.0f, 3.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentaclefrontright", CubeListBuilder.create().texOffs(0, 49).addBox(-1.0f, 0.0f, -1.0f, 1, 14, 1), PartPose.offsetAndRotation(-3.0f, 9.0f, -3.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape3", CubeListBuilder.create().texOffs(23, 42).addBox(-5.0f, -1.0f, -5.0f, 10, 1, 10), PartPose.offsetAndRotation(0.0f, 4.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape8", CubeListBuilder.create().texOffs(19, 32).addBox(-4.0f, -1.0f, -4.0f, 8, 1, 8), PartPose.offsetAndRotation(0.0f, 3.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape14", CubeListBuilder.create().texOffs(27, 62).addBox(-4.0f, 0.0f, -1.0f, 8, 1, 1), PartPose.offsetAndRotation(0.0f, 8.0f, 4.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape15", CubeListBuilder.create().texOffs(27, 54).addBox(0.0f, 0.0f, -3.0f, 1, 1, 6), PartPose.offsetAndRotation(-4.0f, 8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("Shape16", CubeListBuilder.create().texOffs(27, 54).addBox(-1.0f, 0.0f, -3.0f, 1, 1, 6), PartPose.offsetAndRotation(4.0f, 8.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentacleright", CubeListBuilder.create().texOffs(5, 53).addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(-3.5f, 9.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentacleleft", CubeListBuilder.create().texOffs(5, 53).addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(3.5f, 9.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentaclefront", CubeListBuilder.create().texOffs(5, 53).addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(0.0f, 9.0f, -3.5f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("tentacleback", CubeListBuilder.create().texOffs(5, 53).addBox(-0.5f, 0.0f, -0.5f, 1, 10, 1), PartPose.offsetAndRotation(0.0f, 9.0f, 3.5f, 0.0f, 0.0f, 0.0f));
        tudo.addOrReplaceChild("bar3", CubeListBuilder.create().texOffs(0, 0).addBox(8.0f, -0.5f, -3.5f, 1, 1, 10), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, Mth.HALF_PI, 0.0f));
        tudo.addOrReplaceChild("bar1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0f, -0.5f, -6.5f, 1, 1, 10), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, -Mth.HALF_PI, 0.0f, 0.0f));
        enfeites.addOrReplaceChild("ornament4", CubeListBuilder.create().texOffs(0, 15).addBox(0.0f, 9.5f, -2.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, -Mth.PI * 0.75f, 0.0f));
        enfeites.addOrReplaceChild("ornament2", CubeListBuilder.create().texOffs(0, 15).addBox(0.0f, 9.5f, -2.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, -Mth.PI / 4.0f, 0.0f));
        enfeites.addOrReplaceChild("ornament6", CubeListBuilder.create().texOffs(0, 15).addBox(0.0f, 9.5f, -2.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, Mth.PI / 4.0f, 0.0f));
        enfeites.addOrReplaceChild("ornament7", CubeListBuilder.create().texOffs(0, 15).addBox(0.0f, 9.5f, -2.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, Mth.PI * 0.75f, 0.0f));
        enfeites.addOrReplaceChild("ornament8", CubeListBuilder.create().texOffs(0, 19).addBox(9.0f, 0.5f, -1.5f, 2, 1, 1), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, 0.0f, Mth.PI / 4.0f, 0.0f));
        enfeites.addOrReplaceChild("ornament1", CubeListBuilder.create().texOffs(0, 19).addBox(9.0f, 0.5f, -1.5f, 2, 1, 1), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, 0.0f, -Mth.PI / 4.0f, 0.0f));
        enfeites.addOrReplaceChild("ornament5", CubeListBuilder.create().texOffs(0, 19).addBox(9.0f, 0.5f, -1.5f, 2, 1, 1), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, 0.0f, Mth.PI * 0.75f, 0.0f));
        enfeites.addOrReplaceChild("ornament3", CubeListBuilder.create().texOffs(0, 19).addBox(9.0f, 0.5f, -1.5f, 2, 1, 1), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, 0.0f, -Mth.PI * 0.75f, 0.0f));
        tudo.addOrReplaceChild("bar2", CubeListBuilder.create().texOffs(0, 0).addBox(8.0f, -0.5f, -3.5f, 1, 1, 10), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, -Mth.HALF_PI, 0.0f));
        tudo.addOrReplaceChild("bar4", CubeListBuilder.create().texOffs(0, 0).addBox(8.0f, -0.5f, -3.5f, 1, 1, 10), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        float idade = estado.ageInTicks;
        this.tudo.y = (Mth.sin(idade / 10.0f) / 8.0f - 0.19f) * 16.0f;
        this.enfeites.y = (Mth.sin(idade / 20.0f) / 4.0f - 0.19f) * 16.0f;
        float órbita = (idade * 2.0f % 360.0f) * (estado.cópia ? -1.0f : 1.0f) * Mth.DEG_TO_RAD;
        for (ModelPart peça : this.giram) peça.yRot += órbita;
        switch (estado.ação) {
            case IDLE -> {
                float balança = Mth.sin(idade / 10.0f) / 6.0f;
                this.tEsq.zRot -= balança;
                this.tDir.zRot += balança;
                this.tFrente.xRot += balança;
                this.tTrás.xRot -= balança;
                this.tFD.xRot = -this.tFrente.xRot;
                this.tFD.zRot = -this.tDir.zRot;
                this.tTD.xRot = -this.tTrás.xRot;
                this.tTD.zRot = -this.tDir.zRot;
                this.tTE.xRot = -this.tTrás.xRot;
                this.tTE.zRot = -this.tEsq.zRot;
                this.tFE.xRot = -this.tFrente.xRot;
                this.tFE.zRot = -this.tEsq.zRot;
            }
            case SPINNING, CASTING -> {
                float t = estado.tempo;
                float graus;
                if (t < 11.0f) graus = 45.0f * (t / 10.0f);
                else if (t < 18.0f) graus = 45.0f;
                else if (estado.ação == net.thaumcraft.arcana.boss.GuardianAction.CASTING) graus = 45.0f * ((23.0f - t) / 5.0f);
                else if (t < 150.0f) graus = 45.0f;
                else graus = 45.0f * ((160.0f - t) / 10.0f);
                float a = graus > 0.0f ? graus * Mth.DEG_TO_RAD : 0.0f;
                this.tEsq.zRot -= a;
                this.tDir.zRot += a;
                this.tFrente.xRot -= a;
                this.tTrás.xRot += a;
                this.tFD.xRot = -a;
                this.tFD.zRot = a;
                this.tTD.xRot = a;
                this.tTD.zRot = a;
                this.tTE.xRot = a;
                this.tTE.zRot = -a;
                this.tFE.xRot = -a;
                this.tFE.zRot = -a;
                this.tudo.yRot = -30.0f * t * Mth.DEG_TO_RAD;
            }
            default -> {
            }
        }
    }
}
