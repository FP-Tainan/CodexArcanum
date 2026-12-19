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
 * O {@code ModelDarkling}: um bicho de quatro patas com crina, cauda dupla, focinho de dez lascas, barbatanas e
 * espinhos nas costas, numa folha de 64 por 64. O original o desenha pela metade e meio bloco abaixo.
 *
 * <p>O focinho acompanha a cabeça e, bravo, seis das lascas giram mais quinze radianos — é o que o original
 * soma, e é o que arreganha a boca.
 */
public class DarklingModel extends EntityModel<DarklingRenderer.State> {
    private static final String[] FOCINHO = {"nose1", "nose2", "nose3", "nose4", "nose5", "nose6", "nose7", "nose8",
            "nose9", "nose10"};
    private static final String[] ARREGANHA = {"nose5", "nose6", "nose7", "nose8", "nose9", "nose10"};
    private final ModelPart all;
    private final ModelPart cabeça;
    private final ModelPart[] focinho = new ModelPart[FOCINHO.length];
    private final ModelPart[] arreganha = new ModelPart[ARREGANHA.length];
    private final ModelPart leg1, leg2, leg3, leg4, tail, tail2;

    public DarklingModel(ModelPart root) {
        super(root, net.minecraft.client.renderer.rendertype.RenderTypes::entityTranslucent);
        this.all = root.getChild("all");
        this.cabeça = this.all.getChild("head");
        for (int i = 0; i < FOCINHO.length; i++) this.focinho[i] = this.all.getChild(FOCINHO[i]);
        for (int i = 0; i < ARREGANHA.length; i++) this.arreganha[i] = this.all.getChild(ARREGANHA[i]);
        this.leg1 = this.all.getChild("leg1");
        this.leg2 = this.all.getChild("leg2");
        this.leg3 = this.all.getChild("leg3");
        this.leg4 = this.all.getChild("leg4");
        this.tail = this.all.getChild("tail");
        this.tail2 = this.all.getChild("tail2");
    }

    private static void caixa(PartDefinition pai, String nome, int u, int v, float x, float y, float z, int w, int h, int d,
                              float px, float py, float pz, float rx, float ry, float rz) {
        pai.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        // o glScalef(0.5) seguido do glTranslatef(0; 1,5; 0): meio bloco abaixo, em dezesseis avos
        PartDefinition all = malha.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0.0f, 12.0f, 0.0f));
        float meioPi = 1.570796f, pi12 = (float) (Math.PI / 12);
        caixa(all, "head", 0, 0, -3, -3, -2, 6, 6, 4, -1, 13.5f, -7, 0, 0, 0);
        caixa(all, "body", 18, 14, -4, -2, -3, 6, 9, 6, 0, 14, 2, meioPi, 0, 0);
        caixa(all, "mane", 21, 0, -3, -3, -3, 8, 6, 7, -2, 14, -3, meioPi, 0, 0);
        caixa(all, "leg1", 0, 18, -1, 0, -1, 2, 8, 2, -2.5f, 16, 7, 0, 0, 0);
        caixa(all, "leg2", 0, 18, -1, 0, -1, 2, 8, 2, 0.5f, 16, 7, 0, 0, 0);
        caixa(all, "leg3", 0, 18, -1, 0, -1, 2, 8, 2, -2.5f, 16, -4, 0, 0, 0);
        caixa(all, "leg4", 0, 18, -1, 0, -1, 2, 8, 2, 0.5f, 16, -4, 0, 0, 0);
        caixa(all, "nose8", 0, 10, -1, 0, -8, 1, 1, 2, -0.5f, 13.5f, -7, pi12, 0, 0);
        caixa(all, "nose9", 0, 10, -2, 0, -4, 3, 1, 2, -0.5f, 14.5f, -7, pi12, 0, 0);
        caixa(all, "nose10", 0, 10, -1, 0, -6, 1, 1, 2, -0.5f, 14.5f, -7, pi12, 0, 0);
        caixa(all, "nose1", 0, 10, -2, 0, -4, 3, 1, 2, -0.5f, 11.5f, -7, 0, 0, 0);
        caixa(all, "nose2", 0, 10, -1, -1, -6, 1, 1, 2, -0.5f, 12.5f, -7, 0, 0, 0);
        caixa(all, "nose5", 0, 10, -1, 0, -8, 1, 1, 2, -0.5f, 12.5f, -7, 0, 0, 0);
        caixa(all, "tail2", 0, 36, -0.5f, -0.5f, 3, 2, 2, 3, -1.5f, 13, 9, 0, 0, 0);
        caixa(all, "tail", 0, 42, 0, 0, 0, 1, 1, 3, -1.5f, 13, 9, 0, 0, 0);
        caixa(all, "nose3", 40, 44, -3, 0, -4, 5, 1, 2, -0.5f, 12.5f, -7, 0, 0, 0);
        caixa(all, "nose6", 40, 40, -3, 0, -4, 5, 1, 2, -0.5f, 13.5f, -7, pi12, 0, 0);
        caixa(all, "nose7", 55, 40, -2, 0, -6, 3, 1, 2, -0.5f, 13.5f, -7, pi12, 0, 0);
        caixa(all, "nose4", 55, 44, -2, 0, -6, 3, 1, 2, -0.5f, 12.5f, -7, 0, 0, 0);
        caixa(all, "fin_r1", 16, 36, 0, -5, 0, 1, 5, 1, -3.5f, 10, -4, -0.535372f, 0, 0);
        caixa(all, "fin_r2", 20, 36, 0, -5, 0, 1, 5, 1, -3.4f, 5.6f, -1.6f, -1.37881f, -0.2373648f, 0);
        caixa(all, "fin_r4", 28, 36, -1.5f, -2, 0, 3, 2, 2, -5, 5.7f, 7.2f, -1.963031f, -0.2676811f, 0);
        caixa(all, "fin_r3", 24, 36, 0, -5, 0, 1, 5, 1, -4.6f, 4.6f, 3.2f, -1.963031f, -0.2676811f, 0);
        caixa(all, "fin_l1", 16, 36, 0, -5, 0, 1, 5, 1, 0.5f, 10, -4, -0.535372f, 0, 0);
        caixa(all, "fin_l2", 20, 36, 0, -5, 0, 1, 5, 1, 0.5f, 5.6f, -1.6f, -1.397916f, 0.2379431f, 0);
        caixa(all, "fin_l3", 24, 36, 0, -5, 0, 1, 5, 1, 1.7f, 4.6f, 3.2f, -1.963031f, 0.267686f, 0);
        caixa(all, "fin_l4", 28, 36, -1.5f, -2, 0, 3, 2, 2, 3.2f, 5.7f, 7.2f, -1.963031f, 0.267686f, 0);
        caixa(all, "spike10", 0, 32, 0, -2, 0, 1, 2, 1, -1.5f, 9.4f, 7.5f, -1.396263f, 0, 0);
        caixa(all, "spike9", 0, 32, 0, 0, 0, 1, 2, 1, -1.5f, 9.4f, 7.5f, (float) (-Math.PI / 6), 0, 0);
        caixa(all, "spike3", 0, 32, 0, 0, 0, 1, 2, 1, -1.5f, 8.0f, -4.5f, -0.1745329f, 0, 0);
        caixa(all, "spike5", 0, 32, 0, 0, 0, 1, 2, 1, -1.5f, 8.2f, -0.5f, -0.3490659f, 0, 0);
        caixa(all, "spike7", 0, 32, 0, 0, 0, 1, 2, 1, -1.5f, 9.2f, 3.5f, -0.3490659f, 0, 0);
        caixa(all, "spike4", 0, 32, 0, -2, 0, 1, 2, 1, -1.5f, 8.0f, -4.5f, -1.047198f, 0, 0);
        caixa(all, "spike6", 0, 32, 0, -2, 0, 1, 2, 1, -1.5f, 8.2f, -0.5f, -1.22173f, 0, 0);
        caixa(all, "spike8", 0, 32, 0, -2, 0, 1, 2, 1, -1.5f, 9.2f, 3.5f, -1.22173f, 0, 0);
        // o Spike1 e o Spike2 do original nascem mas não são desenhados
        return LayerDefinition.create(malha, 64, 64);
    }

    @Override
    public void setupAnim(DarklingRenderer.State estado) {
        super.setupAnim(estado);
        this.all.xScale = 0.5f;
        this.all.yScale = 0.5f;
        this.all.zScale = 0.5f;
        float pitch = estado.xRot * Mth.DEG_TO_RAD, yaw = estado.yRot * Mth.DEG_TO_RAD;
        this.cabeça.xRot = pitch;
        this.cabeça.yRot = yaw;
        for (ModelPart lasca : this.focinho) {
            lasca.xRot = pitch;
            lasca.yRot = yaw;
        }
        if (estado.bravo) {
            for (ModelPart lasca : this.arreganha) lasca.xRot += 15.0f;
        }
        float passo = estado.walkAnimationPos, quanto = estado.walkAnimationSpeed;
        this.tail.yRot = Mth.cos(passo * 0.6662f) * 1.4f * quanto;
        this.tail2.yRot = this.tail.yRot;
        this.leg1.xRot = Mth.cos(passo * 0.6662f) * 1.4f * quanto;
        this.leg2.xRot = Mth.cos(passo * 0.6662f + Mth.PI) * 1.4f * quanto;
        this.leg3.xRot = Mth.cos(passo * 0.6662f + Mth.PI) * 1.4f * quanto;
        this.leg4.xRot = Mth.cos(passo * 0.6662f) * 1.4f * quanto;
    }
}
