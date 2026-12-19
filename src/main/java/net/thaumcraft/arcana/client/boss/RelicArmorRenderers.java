package net.thaumcraft.arcana.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;

/**
 * As relíquias vestidas: os {@code ModelEarthGuardianChest}, {@code ModelWaterGuardianOrbs} e {@code ModelFireGuardianEars}
 * do original, cada um com a pele do seu Guardião. Não são folha de armadura; são caixas próprias por cima do corpo.
 */
public final class RelicArmorRenderers {
    public static final ModelLayerLocation EARTH = new ModelLayerLocation(Thaumcraft.id("earth_guardian_armor"), "main");
    public static final ModelLayerLocation WATER = new ModelLayerLocation(Thaumcraft.id("water_guardian_orbs"), "main");
    public static final ModelLayerLocation FIRE = new ModelLayerLocation(Thaumcraft.id("fire_guardian_ears"), "main");

    /** Qual das relíquias. */
    enum Tipo { EARTH, WATER, FIRE }

    private RelicArmorRenderers() {
    }

    /** O esqueleto do bípede sem caixa nenhuma, para cada relíquia pôr só as suas. */
    private static PartDefinition vazio(MeshDefinition malha) {
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        raiz.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        raiz.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0f, 2.0f, 0.0f));
        raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0f, 2.0f, 0.0f));
        raiz.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12.0f, 0.0f));
        raiz.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12.0f, 0.0f));
        return raiz;
    }

    /**
     * A Armadura da Terra: o tronco de pedra, os dois braços grossos e as quatro ombreiras. O original esticava o
     * tronco em 1,4 por 1,3 por 0,8 e os braços em 1,4 por 1,3 por 1,4.
     */
    public static LayerDefinition earthLayer() {
        MeshDefinition malha = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f);
        PartDefinition raiz = vazio(malha);
        raiz.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 31).addBox(-10.0f, 0.0f, -4.0f, 7, 8, 8),
                new PartPose(6.5f * 1.4f, -0.208f, 0.0f, 0.0f, 0.0f, 0.0f, 1.4f, 1.3f, 0.8f));
        raiz.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(33, 18).addBox(-2.5f, 2.0f, -1.0f, 4, 8, 4),
                new PartPose(-7.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.4f, 1.3f, 1.4f));
        raiz.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(33, 18).addBox(-1.5f, 2.0f, -2.0f, 4, 8, 4),
                new PartPose(7.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.4f, 1.3f, 1.4f));
        raiz.addOrReplaceChild("LeftShoulder1", CubeListBuilder.create().texOffs(0, 31).addBox(2.0f, -5.0f, -4.0f, 8, 8, 8),
                PartPose.offset(2.5f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("Shoulders", CubeListBuilder.create().texOffs(0, 21).addBox(-5.0f, -3.0f, -3.0f, 10, 3, 6),
                PartPose.ZERO);
        raiz.addOrReplaceChild("LeftShoulder2", CubeListBuilder.create().texOffs(0, 48).addBox(3.0f, -4.0f, -5.0f, 6, 6, 10),
                PartPose.offset(2.5f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("RightShoulder2", CubeListBuilder.create().texOffs(0, 48).addBox(-9.0f, -4.0f, -5.0f, 6, 6, 10),
                PartPose.offset(-2.5f, 0.0f, 0.0f));
        raiz.addOrReplaceChild("RightShoulder1", CubeListBuilder.create().texOffs(0, 31).addBox(-10.0f, -5.0f, -4.0f, 8, 8, 8),
                PartPose.offset(-2.5f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 64, 64);
    }

    /** Os Orbes d'Água: oito enfeites que giram em volta da cintura, um grau por batida. */
    public static LayerDefinition waterLayer() {
        MeshDefinition malha = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f);
        PartDefinition raiz = vazio(malha);
        PartDefinition orbes = raiz.addOrReplaceChild("orbes", CubeListBuilder.create(), PartPose.ZERO);
        float q = Mth.PI / 4.0f;
        float[] giro4 = {-3.0f * q, -q, q, 3.0f * q};
        String[] nomes4 = {"ornament4", "ornament2", "ornament6", "ornament7"};
        for (int i = 0; i < 4; i++) {
            orbes.addOrReplaceChild(nomes4[i], CubeListBuilder.create().texOffs(0, 15)
                    .addBox(0.0f, 9.5f, i == 1 ? -2.2f : -2.0f, 2, 1, 2), PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, Mth.HALF_PI, giro4[i], 0.0f));
        }
        float[] giro8 = {q, -q, 3.0f * q, -3.0f * q};
        String[] nomes8 = {"ornament8", "ornament1", "ornament5", "ornament3"};
        for (int i = 0; i < 4; i++) {
            orbes.addOrReplaceChild(nomes8[i], CubeListBuilder.create().texOffs(0, 19).addBox(9.0f, 0.5f, -1.5f, 2, 1, 1),
                    PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, 0.0f, giro8[i], 0.0f));
        }
        return LayerDefinition.create(malha, 64, 64);
    }

    /**
     * As Orelhas do Guardião do Fogo: as quatro barbatanas da cabeça dele, presas à cabeça de quem as veste, três
     * décimos de bloco acima.
     */
    public static LayerDefinition fireLayer() {
        MeshDefinition malha = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f);
        PartDefinition cabeça = vazio(malha).getChild("head");
        PartPose acima = PartPose.offset(0.0f, -4.8f, 0.0f);
        cabeça.addOrReplaceChild("Head6", CubeListBuilder.create().texOffs(63, 65).addBox(4.0f, -1.5f, -5.0f, 2, 3, 6), acima);
        cabeça.addOrReplaceChild("Head4", CubeListBuilder.create().texOffs(63, 65).addBox(-6.0f, -1.5f, -5.0f, 2, 3, 6), acima);
        cabeça.addOrReplaceChild("Head5", CubeListBuilder.create().texOffs(63, 57).addBox(-5.5f, -1.0f, 1.0f, 1, 2, 5), acima);
        cabeça.addOrReplaceChild("Head7", CubeListBuilder.create().texOffs(63, 57).addBox(4.5f, -1.0f, 1.0f, 1, 2, 5), acima);
        return LayerDefinition.create(malha, 128, 128);
    }

    /** O modelo de uma relíquia: as peças do bípede que ela não usa ficam escondidas. */
    static class Model extends HumanoidModel<HumanoidRenderState> {
        private final Tipo tipo;
        private final ModelPart[] soltas;
        private final float[] alturas;

        Model(ModelPart raiz, Tipo tipo) {
            super(raiz);
            this.tipo = tipo;
            boolean terra = tipo == Tipo.EARTH;
            this.soltas = tipo == Tipo.FIRE ? new ModelPart[0] : terra
                    ? new ModelPart[]{raiz.getChild("LeftShoulder1"), raiz.getChild("Shoulders"), raiz.getChild("LeftShoulder2"),
                    raiz.getChild("RightShoulder2"), raiz.getChild("RightShoulder1")}
                    : new ModelPart[]{raiz.getChild("orbes")};
            this.alturas = new float[this.soltas.length];
            for (int i = 0; i < this.soltas.length; i++) this.alturas[i] = this.soltas[i].y;
        }

        @Override
        public void setupAnim(HumanoidRenderState estado) {
            super.setupAnim(estado);
            boolean terra = this.tipo == Tipo.EARTH;
            this.head.visible = this.tipo == Tipo.FIRE;
            this.hat.visible = false;
            this.rightLeg.visible = this.leftLeg.visible = false;
            this.body.visible = terra;
            this.leftArm.visible = terra;
            // o braço direito de pedra só aparece com a mão vazia, como no original
            this.rightArm.visible = terra && estado.rightHandItemStack.isEmpty();
            // as peças soltas não seguem o corpo; descem junto quando se agacha
            float desce = estado.isCrouching ? 3.2f : 0.0f;
            for (int i = 0; i < this.soltas.length; i++) this.soltas[i].y = this.alturas[i] + desce;
            if (this.tipo == Tipo.WATER) this.soltas[0].yRot = (estado.ageInTicks % 360.0f) * Mth.DEG_TO_RAD;
        }
    }

    /** O desenhista: um por relíquia, cada um na sua casa do corpo. */
    public static class Renderer implements ArmorRenderer {
        private final Model modelo;
        private final Identifier pele;
        private final EquipmentSlot casa;

        private Renderer(EntityRendererProvider.Context context, ModelLayerLocation camada, Tipo tipo, String pele,
                         EquipmentSlot casa) {
            this.modelo = new Model(context.bakeLayer(camada), tipo);
            this.pele = Thaumcraft.id("textures/entity/" + pele + ".png");
            this.casa = casa;
        }

        public static Renderer earth(EntityRendererProvider.Context context) {
            return new Renderer(context, EARTH, Tipo.EARTH, "earth_guardian", EquipmentSlot.CHEST);
        }

        public static Renderer water(EntityRendererProvider.Context context) {
            return new Renderer(context, WATER, Tipo.WATER, "water_guardian", EquipmentSlot.LEGS);
        }

        public static Renderer fire(EntityRendererProvider.Context context) {
            return new Renderer(context, FIRE, Tipo.FIRE, "fire_guardian", EquipmentSlot.HEAD);
        }

        @Override
        public void render(PoseStack pose, SubmitNodeCollector coletor, ItemStack coisa, HumanoidRenderState estado,
                           EquipmentSlot casa, int luz, HumanoidModel<HumanoidRenderState> contexto) {
            if (casa != this.casa) return;
            coletor.submitModel(this.modelo, estado, pose, RenderTypes.armorCutoutNoCull(this.pele), luz,
                    OverlayTexture.NO_OVERLAY, -1, null, 0);
        }
    }
}
