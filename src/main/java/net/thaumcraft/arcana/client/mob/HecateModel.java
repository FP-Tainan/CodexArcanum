package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * O {@code ModelHecate}: um tronco de capuz sem pernas, que paira, com dois braços longos de mão de três dedos
 * (dois dedos e um polegar, de três falanges cada). Folha de 64 por 32.
 *
 * <p>Parada, fica de pé; andando, o tronco tomba para a frente até 1,22 radiano e a cabeça compensa. Os braços
 * vêm esticados à frente, oitenta graus acima da vertical, e balançam devagar, cada um no seu compasso.
 */
public class HecateModel extends EntityModel<HecateRenderer.State> {
    private static final float GRAU = (float) (Math.PI / 180.0);
    private final ModelPart main, head, ombroE, ombroD, cotoveloE, cotoveloD;
    private final ModelPart dedoForaE, dedoDentroE, polegarE, dedoForaD, dedoDentroD, polegarD;
    private final ModelPart[] falangesForaE, falangesDentroE, falangesForaD, falangesDentroD;

    public HecateModel(ModelPart raiz) {
        super(raiz);
        this.main = raiz.getChild("main");
        this.head = this.main.getChild("head");
        this.ombroE = this.main.getChild("left_shoulder");
        this.ombroD = this.main.getChild("right_shoulder");
        this.cotoveloE = this.ombroE.getChild("elbow");
        this.cotoveloD = this.ombroD.getChild("elbow");
        ModelPart mãoE = this.cotoveloE.getChild("hand");
        ModelPart mãoD = this.cotoveloD.getChild("hand");
        this.dedoForaE = mãoE.getChild("outer");
        this.dedoDentroE = mãoE.getChild("inner");
        this.polegarE = mãoE.getChild("thumb");
        this.dedoForaD = mãoD.getChild("outer");
        this.dedoDentroD = mãoD.getChild("inner");
        this.polegarD = mãoD.getChild("thumb");
        this.falangesForaE = falanges(this.dedoForaE);
        this.falangesDentroE = falanges(this.dedoDentroE);
        this.falangesForaD = falanges(this.dedoForaD);
        this.falangesDentroD = falanges(this.dedoDentroD);
    }

    private static ModelPart[] falanges(ModelPart dedo) {
        ModelPart um = dedo.getChild("knuckle");
        return new ModelPart[]{um, um.getChild("tip")};
    }

    private static PartDefinition caixa(PartDefinition pai, String nome, int u, int v, float x, float y, float z, int w, int h,
                                        int d, float px, float py, float pz) {
        return pai.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).mirror().addBox(x, y, z, w, h, d),
                PartPose.offset(px, py, pz));
    }

    /** Um dedo de três falanges de um bloquinho, a 0,6 (ou 0,5 no polegar) uma da outra. */
    private static void dedo(PartDefinition mão, String nome, int u, int v, int u1, int v1, int u2, int v2, float px, float pz,
                             float passo, float py) {
        PartDefinition base = caixa(mão, nome, u, v, -0.5f, -0.5f, -1, 1, 1, 1, px, py, pz);
        PartDefinition meio = caixa(base, "knuckle", u1, v1, -0.5f, -0.5f, -1, 1, 1, 1, 0, passo, 0);
        caixa(meio, "tip", u2, v2, -0.5f, -0.5f, -1, 1, 1, 1, 0, passo, 0);
    }

    private static void braço(PartDefinition main, String nome, float lado, int uOmbro, int uCotovelo) {
        PartDefinition ombro = caixa(main, nome, uOmbro, 8, -1.5f, 0, -1, 3, 3, 2, 5.5f * lado, 1, 0);
        PartDefinition cotovelo = caixa(ombro, "elbow", uCotovelo, 13, -1.5f, 0, -1, 3, 4, 2, 0, 3, 0);
        PartDefinition mão = caixa(cotovelo, "hand", 20, 11, -1, 0, -0.5f, 2, 1, 1, 0, 4, 0);
        // na mão esquerda o dedo de fora fica a +0,5 e o polegar a -1; na direita, espelhados
        dedo(mão, "outer", 20, 17, 24, 14, 20, 14, 0.5f * lado, 0.5f, 0.6f, 0.6f);
        dedo(mão, "inner", 24, 17, 24, 14, 24, 14, -0.5f * lado, 0.5f, 0.6f, 0.6f);
        dedo(mão, "thumb", 24, 14, 24, 14, 24, 14, -1.0f * lado, 0.5f, 0.5f, 0.0f);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition main = caixa(malha.getRoot(), "main", 32, 15, -4, 0, -1.5f, 8, 10, 4, 0, 0, 0);
        PartDefinition head = caixa(main, "head", 15, 0, -3, -3, -2, 6, 4, 4, 0, -1, 0.5f);
        caixa(head, "face", 0, 0, -2, -2, 0, 4, 4, 1, 0, 0, -1.9f);
        braço(main, "left_shoulder", 1, 0, 0);
        braço(main, "right_shoulder", -1, 9, 9);
        return LayerDefinition.create(malha, 64, 32);
    }

    @Override
    public void setupAnim(HecateRenderer.State estado) {
        super.setupAnim(estado);
        float tomba = estado.inclina;
        this.main.xRot = tomba;
        this.head.xRot = -tomba;
        this.ombroE.xRot = -80.0f * GRAU - tomba + estado.braçoE;
        this.ombroD.xRot = -80.0f * GRAU - tomba + estado.braçoD;
        this.cotoveloE.xRot = -15.0f * GRAU;
        this.cotoveloD.xRot = -15.0f * GRAU;
        dobra(this.dedoForaE, this.falangesForaE, -19.0f);
        dobra(this.dedoDentroE, this.falangesDentroE, 19.0f);
        dobra(this.dedoForaD, this.falangesForaD, 19.0f);
        dobra(this.dedoDentroD, this.falangesDentroD, -19.0f);
        this.polegarE.zRot = 45.0f * GRAU;
        this.polegarD.zRot = -45.0f * GRAU;
    }

    private static void dobra(ModelPart dedo, ModelPart[] falanges, float lado) {
        dedo.xRot = -19.0f * GRAU;
        dedo.zRot = lado * GRAU;
        for (ModelPart falange : falanges) falange.xRot = -dedo.xRot;
    }
}
