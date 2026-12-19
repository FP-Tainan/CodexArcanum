package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * O {@code ModelHellCow}: uma vaca de pé, de chifres, tetas, cauda e um machado de cabo longo atravessado nas
 * costas, numa folha de 128 por 64. Os braços ficam parados; as pernas andam como as do bípede.
 *
 * <p>No original os chifres guardavam a inclinação de cada um, mas o desenho copia a da cabeça por cima, e é o que
 * aparece: aqui também os seis chifres e o focinho giram exatamente como a cabeça. O quarto pedaço da lâmina nunca
 * era desenhado, e fica de fora.
 */
public class HellCowModel extends EntityModel<LivingEntityRenderState> {
    private static final String[] CHIFRES = {"horn1", "horn2", "horn3", "horn4", "horn5", "horn6", "snout"};
    private final ModelPart cabeça, pernaD, pernaE;
    private final ModelPart[] chifres = new ModelPart[CHIFRES.length];

    public HellCowModel(ModelPart raiz) {
        super(raiz);
        this.cabeça = raiz.getChild("head");
        this.pernaD = raiz.getChild("right_leg");
        this.pernaE = raiz.getChild("left_leg");
        for (int i = 0; i < CHIFRES.length; i++) this.chifres[i] = raiz.getChild(CHIFRES[i]);
    }

    private static void caixa(PartDefinition raiz, String nome, int u, int v, float x, float y, float z, int w, int h, int d,
                              float px, float py, float pz, float rx, float ry, float rz) {
        raiz.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition r = malha.getRoot();
        float machadoY = -0.3490659f, machadoZ = 0.2268928f;
        caixa(r, "tail", 22, 27, -0.5f, 0, 0, 1, 10, 1, 0, 11, 5, 0.7063936f, 0, 0);
        caixa(r, "snout", 18, 15, -2, -3, -5, 4, 3, 3, 0, -5, -2, 0, 0, 0);
        caixa(r, "handle", 0, 40, -24, 0, 0, 25, 1, 1, 8, 6, -7, 0, machadoY, machadoZ);
        caixa(r, "body", 36, 8, -6, -10, -7, 12, 18, 10, 0, 5, 2, 0, 0, 0);
        caixa(r, "right_leg", 0, 16, -4, 0, -2, 4, 12, 4, -3, 12, 0.1f, 0, 0, 0);
        caixa(r, "left_leg", 0, 16, 0, 0, -2, 4, 12, 4, 3, 12, 0.1f, 0, 0, 0);
        caixa(r, "arm1", 0, 16, -3, 0, -3, 4, 12, 4, -7, -4, -1, -0.9294653f, 0, 0);
        caixa(r, "arm2", 0, 16, -1, 0, -3, 4, 12, 4, 7, -4, -1, -0.3717861f, 0, 0);
        caixa(r, "udders", 52, 0, -2, -3, 0, 4, 6, 2, 0, 10, -6, 0.122173f, 0, 0);
        caixa(r, "horn1", 27, 22, -4, -11, -2, 1, 3, 1, 0, -5, -1, 0, 0, 0);
        caixa(r, "horn2", 27, 22, 3, -11, -2, 1, 3, 1, 0, -5, -1, 0, 0, 0);
        caixa(r, "horn3", 17, 22, 3, -13, -1, 1, 4, 1, 0, -5, -2, 0, 0, 0);
        caixa(r, "horn4", 17, 22, -4, -13, -2, 1, 4, 1, 0, -5, -1, 0, 0, 0);
        caixa(r, "horn5", 22, 22, -3.5f, -9.5f, -1, 1, 3, 1, 0, -5, -2, 0, 0, 0);
        caixa(r, "horn6", 22, 22, 2.5f, -9.5f, -2, 1, 3, 1, 0, -5, -1, 0, 0, 0);
        caixa(r, "head", 0, 0, -4, -8, -3, 8, 8, 6, 0, -5, -2, 0, 0, 0);
        caixa(r, "axe_head1", 0, 43, -33, -1, 0, 9, 3, 1, 8, 6, -7, 0, machadoY, machadoZ);
        caixa(r, "axe_head2", 21, 43, -30, -2, 0, 5, 1, 1, 8, 6, -7, 0, machadoY, machadoZ);
        caixa(r, "axe_head3", 47, 43, -34, -1, 0, 1, 2, 1, 8, 6, -7, 0, machadoY, machadoZ);
        return LayerDefinition.create(malha, 128, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState estado) {
        super.setupAnim(estado);
        this.cabeça.xRot = estado.xRot * Mth.DEG_TO_RAD;
        this.cabeça.yRot = estado.yRot * Mth.DEG_TO_RAD;
        for (ModelPart chifre : this.chifres) {
            chifre.xRot = this.cabeça.xRot;
            chifre.yRot = this.cabeça.yRot;
            chifre.zRot = 0.0f;
        }
        float passo = estado.walkAnimationPos, força = estado.walkAnimationSpeed;
        this.pernaD.xRot = Mth.cos(passo * 0.6662f) * 1.4f * força;
        this.pernaE.xRot = Mth.cos(passo * 0.6662f + Mth.PI) * 1.4f * força;
    }
}
