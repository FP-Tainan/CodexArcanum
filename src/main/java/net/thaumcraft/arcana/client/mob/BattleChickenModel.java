package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * O {@code ModelBattleChicken}: a galinha de capacete e charuto, numa folha de 64 por 32. A cabeça, o capacete, o
 * charuto, o bico e a barbela giram juntos com o olhar; as pernas andam e as asas batem como na galinha.
 *
 * <p>A cabeça olha para cima quando a galinha olha para baixo: o original inverte o sinal, e aqui fica igual.
 */
public class BattleChickenModel extends EntityModel<BattleChickenRenderer.State> {
    private static final String[] CABEÇA = {"head", "bill", "chin", "helmet", "cigar"};
    private final ModelPart[] cabeça = new ModelPart[CABEÇA.length];
    private final ModelPart pernaD, pernaE, asaD, asaE;

    public BattleChickenModel(ModelPart raiz) {
        super(raiz);
        for (int i = 0; i < CABEÇA.length; i++) this.cabeça[i] = raiz.getChild(CABEÇA[i]);
        this.pernaD = raiz.getChild("right_leg");
        this.pernaE = raiz.getChild("left_leg");
        this.asaD = raiz.getChild("right_wing");
        this.asaE = raiz.getChild("left_wing");
    }

    private static void caixa(PartDefinition raiz, String nome, int u, int v, float x, float y, float z, int w, int h, int d,
                              float px, float py, float pz, float rx) {
        raiz.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d),
                PartPose.offsetAndRotation(px, py, pz, rx, 0, 0));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        caixa(raiz, "head", 0, 0, -2, -3, -2, 4, 4, 3, 0, 11, -2, 0);
        caixa(raiz, "bill", 14, 0, -2, -1, -4, 4, 2, 2, 0, 11, -2, 0);
        caixa(raiz, "chin", 14, 4, -1, 1, -4, 2, 2, 2, 0, 11, -2, 0);
        caixa(raiz, "right_leg", 26, 0, 0, 0, 0, 3, 5, 3, 0, 18, 0, 0);
        caixa(raiz, "left_leg", 26, 0, -3, 0, 0, 3, 5, 3, 0, 18, 0, 0);
        caixa(raiz, "right_wing", 24, 13, 0, 0, 0, 1, 4, 6, 3, 12, -2, 0);
        caixa(raiz, "left_wing", 24, 13, 0, 0, 0, 1, 4, 6, -4, 12, -2, 0);
        caixa(raiz, "body", 0, 9, -3, -3, -3, 6, 8, 6, 0, 15, 0, Mth.HALF_PI);
        caixa(raiz, "helmet", 39, 0, -3, -4, -3, 6, 3, 5, 0, 11, -2, 0);
        caixa(raiz, "cigar", 39, 9, -2, 0, -7, 1, 1, 3, 0, 11, -2, 0);
        return LayerDefinition.create(malha, 64, 32);
    }

    @Override
    public void setupAnim(BattleChickenRenderer.State estado) {
        super.setupAnim(estado);
        for (ModelPart parte : this.cabeça) {
            parte.xRot = -estado.xRot * Mth.DEG_TO_RAD;
            parte.yRot = estado.yRot * Mth.DEG_TO_RAD;
        }
        float passo = estado.walkAnimationPos, força = estado.walkAnimationSpeed;
        this.pernaD.xRot = Mth.cos(passo * 0.6662f) * 1.4f * força;
        this.pernaE.xRot = Mth.cos(passo * 0.6662f + Mth.PI) * 1.4f * força;
        float asa = (Mth.sin(estado.flap) + 1.0f) * estado.flapSpeed;
        this.asaD.zRot = asa;
        this.asaE.zRot = -asa;
    }
}
