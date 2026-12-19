package net.thaumcraft.mortuorum.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.mortuorum.NightCrawlerEntity;
import net.thaumcraft.mortuorum.TeddyEntity;

/**
 * Os desenhistas das criaturas do Ars Mortuorum: o {@code RenderNightCrawler} e o {@code RenderTeddy} do
 * Necromancy. O Isaac do original saiu do Codex.
 */
public final class CreatureRenderers {
    public static final ModelLayerLocation NIGHT_CRAWLER = layer("night_crawler");
    public static final ModelLayerLocation TEDDY = layer("teddy");

    private static final Identifier NIGHT_CRAWLER_SKIN = Thaumcraft.id("textures/entity/nightcrawler.png");
    private static final Identifier TEDDY_SKIN = Thaumcraft.id("textures/entity/teddy.png");

    private CreatureRenderers() {
    }

    private static ModelLayerLocation layer(String nome) {
        return new ModelLayerLocation(Thaumcraft.id(nome), "main");
    }

    // ------------------------------------------------------------- os modelos

    /** O {@code ModelNightCrawler}, que o original desenha aumentado e um pouco abaixado. */
    public static class NightCrawlerModel extends EntityModel<LivingEntityRenderState> {
        public NightCrawlerModel(ModelPart root) {
            super(root);
        }
    }

    public static class TeddyModel extends EntityModel<LivingEntityRenderState> {
        public TeddyModel(ModelPart root) {
            super(root);
        }
    }

    // ------------------------------------------------------------- os desenhistas

    public static class NightCrawler extends MobRenderer<NightCrawlerEntity, LivingEntityRenderState, NightCrawlerModel> {
        public NightCrawler(EntityRendererProvider.Context context) {
            super(context, new NightCrawlerModel(context.bakeLayer(NIGHT_CRAWLER)), 0.5f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        /** O {@code glScalef(1.4)} com o {@code glTranslatef(0, -0.4, 0)} que o modelo faz antes de desenhar. */
        @Override
        protected void scale(LivingEntityRenderState state, PoseStack pose) {
            pose.scale(1.4f, 1.4f, 1.4f);
            pose.translate(0.0f, 0.4f, 0.0f);
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return NIGHT_CRAWLER_SKIN;
        }
    }

    public static class Teddy extends MobRenderer<TeddyEntity, LivingEntityRenderState, TeddyModel> {
        public Teddy(EntityRendererProvider.Context context) {
            super(context, new TeddyModel(context.bakeLayer(TEDDY)), 0.3f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return TEDDY_SKIN;
        }
    }

    /** O que o {@code Mth} tem de arredondar para o desenho do ursinho; guardado para não se perder o import. */
    static float wrap(float valor) {
        return Mth.wrapDegrees(valor);
    }
}
