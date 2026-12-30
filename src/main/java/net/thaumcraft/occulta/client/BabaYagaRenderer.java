package net.thaumcraft.occulta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.occulta.baba.BabaYagaEntity;

/**
 * O desenhista da Baba Yaga: o {@code RenderBabaYaga} e o {@code ModelBabaYaga} do Witchery.
 *
 * <p>É a bruxa do jogo com a aba do chapéu maior e, por baixo, o que faz dela a Baba Yaga: anda metida num
 * <b>pilão</b> e rema com a <b>mão do pilão</b>, que balança como o nariz dela. A pele tem 128 por 128, e por
 * isso o modelo da bruxa do jogo, que espera 64 por 128, a desenhava toda fora do lugar.
 */
public class BabaYagaRenderer extends MobRenderer<BabaYagaEntity, WitchRenderState, WitchModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("baba_yaga"), "main");

    private static final Identifier PELE = Thaumcraft.id("textures/entity/baba_yaga.png");

    private static final float MÃO_X = -1.152537f;
    private static final float MÃO_Y = -2.305074f;
    private static final float MÃO_Z = 1.839205f;

    public BabaYagaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new Modelo(contexto.bakeLayer(LAYER)), 0.5f);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();

        PartDefinition cabeça = raiz.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0f, -10.0f, -4.0f, 8.0f, 10.0f, 8.0f),
                PartPose.ZERO);
        cabeça.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(24, 0)
                        .addBox(-1.0f, -1.0f, -6.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offset(0.0f, -2.0f, 0.0f));

        PartDefinition chapéu = cabeça.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(0, 98)
                        .addBox(0.0f, 0.0f, 0.0f, 14.0f, 2.0f, 14.0f),
                PartPose.offset(-7.0f, -10.03125f, -7.0f));
        PartDefinition copa = chapéu.addOrReplaceChild("hat2",
                CubeListBuilder.create().texOffs(0, 76)
                        .addBox(0.0f, 0.0f, 0.0f, 7.0f, 4.0f, 7.0f),
                PartPose.offsetAndRotation(3.75f, -4.0f, 4.0f, -0.05235988f, 0.0f, 0.02617994f));
        PartDefinition bico = copa.addOrReplaceChild("hat3",
                CubeListBuilder.create().texOffs(0, 87)
                        .addBox(0.0f, 0.0f, 0.0f, 4.0f, 4.0f, 4.0f),
                PartPose.offsetAndRotation(1.75f, -4.0f, 2.0f, -0.10471976f, 0.0f, 0.05235988f));
        bico.addOrReplaceChild("hat4",
                CubeListBuilder.create().texOffs(0, 95)
                        .addBox(0.0f, 0.0f, 0.0f, 1.0f, 2.0f, 1.0f, new CubeDeformation(0.25f)),
                PartPose.offsetAndRotation(1.75f, -2.0f, 2.0f, -0.20943952f, 0.0f, 0.10471976f));

        raiz.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 20)
                        .addBox(-4.0f, 0.0f, -3.0f, 8.0f, 12.0f, 6.0f)
                        .texOffs(0, 38)
                        .addBox(-4.0f, 0.0f, -3.0f, 8.0f, 18.0f, 6.0f, new CubeDeformation(0.5f)),
                PartPose.ZERO);
        raiz.addOrReplaceChild("arms",
                CubeListBuilder.create()
                        .texOffs(44, 22).addBox(-8.0f, -2.0f, -2.0f, 4.0f, 8.0f, 4.0f)
                        .texOffs(44, 22).addBox(4.0f, -2.0f, -2.0f, 4.0f, 8.0f, 4.0f)
                        .texOffs(40, 38).addBox(-4.0f, 2.0f, -2.0f, 8.0f, 4.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 3.0f, -1.0f, -0.75f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 22)
                        .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(-2.0f, 12.0f, 0.0f));
        raiz.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 22).mirror()
                        .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(2.0f, 12.0f, 0.0f));
        raiz.addOrReplaceChild("cloak",
                CubeListBuilder.create().texOffs(94, 0)
                        .addBox(0.0f, 0.0f, 0.0f, 8.0f, 10.0f, 0.0f),
                PartPose.offsetAndRotation(-3.5f, -0.5f, 3.5f, 0.1f, 0.0f, 0.0f));

        raiz.addOrReplaceChild("mortar",
                CubeListBuilder.create().mirror()
                        .texOffs(80, 88).addBox(1.0f, 7.0f, 2.0f, 12.0f, 7.0f, 12.0f)
                        .texOffs(72, 107).addBox(0.0f, 0.0f, 1.0f, 14.0f, 7.0f, 14.0f),
                PartPose.offset(-7.0f, 10.0f, -8.0f));
        raiz.addOrReplaceChild("pestle",
                CubeListBuilder.create().mirror()
                        .texOffs(124, 0).addBox(-1.0f, -7.0f, 0.0f, 1.0f, 12.0f, 1.0f)
                        .texOffs(116, 13).addBox(-2.0f, 5.0f, -1.0f, 3.0f, 12.0f, 3.0f),
                PartPose.offsetAndRotation(-3.0f, 6.0f, -4.0f, MÃO_X, MÃO_Y, MÃO_Z));

        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public WitchRenderState createRenderState() {
        return new WitchRenderState();
    }

    @Override
    public void extractRenderState(BabaYagaEntity baba, WitchRenderState estado, float parcial) {
        super.extractRenderState(baba, estado, parcial);
        estado.entityId = baba.getId();
        estado.isHoldingItem = !baba.getMainHandItem().isEmpty();
    }

    /** O {@code glTranslatef(0, -0.2, 0)} do original: o pilão não encosta no chão. */
    @Override
    protected void scale(WitchRenderState estado, PoseStack pose) {
        pose.translate(0.0f, -0.2f, 0.0f);
    }

    @Override
    public Identifier getTextureLocation(WitchRenderState estado) {
        return PELE;
    }

    /** A bruxa do jogo, com as pernas quietas dentro do pilão e a mão do pilão balançando. */
    private static final class Modelo extends WitchModel {
        private final ModelPart mão;
        private final ModelPart pernaDireita;
        private final ModelPart pernaEsquerda;

        Modelo(ModelPart raiz) {
            super(raiz);
            this.mão = raiz.getChild("pestle");
            this.pernaDireita = raiz.getChild("right_leg");
            this.pernaEsquerda = raiz.getChild("left_leg");
        }

        @Override
        public void setupAnim(WitchRenderState estado) {
            super.setupAnim(estado);
            this.pernaDireita.xRot = 0.0f;
            this.pernaEsquerda.xRot = 0.0f;
            float passo = estado.ageInTicks * 0.01f * (estado.entityId % 10);
            this.mão.xRot = MÃO_X + Mth.sin(passo) * 4.5f * Mth.DEG_TO_RAD;
            this.mão.zRot = MÃO_Z + Mth.cos(passo) * 2.5f * Mth.DEG_TO_RAD;
        }
    }
}
