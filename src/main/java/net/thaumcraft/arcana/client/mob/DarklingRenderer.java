package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.mob.DarklingEntity;

/**
 * O {@code RenderDarkling}. De noite (das 12 500 às 23 500) ele se apaga e volta conforme a lua anda, nunca
 * abaixo de três décimos, e fica avermelhado. Ferido, morto, ou visto com a Visão Verdadeira, aparece inteiro.
 */
public class DarklingRenderer extends MobRenderer<DarklingEntity, DarklingRenderer.State, DarklingModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("darkling"), "main");
    private static final Identifier PELE = Thaumcraft.id("textures/entity/darkling.png");

    public static class State extends LivingEntityRenderState {
        boolean bravo;
        float alfa = 1.0f;
    }

    public DarklingRenderer(EntityRendererProvider.Context context) {
        super(context, new DarklingModel(context.bakeLayer(LAYER)), 0.5f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DarklingEntity bicho, State estado, float parcial) {
        super.extractRenderState(bicho, estado, parcial);
        estado.bravo = bicho.bravo();
        long hora = bicho.level().getOverworldClockTime() % 24000L;
        float alfa = hora > 12500L && hora < 23500L
                ? (float) Math.abs(Math.cos(Math.toRadians((hora - 12500.0f) / 11000.0f * 180.0f))) - 0.2f
                : 1.0f;
        if (bicho.hurtTime > 0 || bicho.isDeadOrDying()) alfa = 1.0f;
        var eu = Minecraft.getInstance().player;
        if (eu != null && eu.hasEffect(ArcanaEffects.TRUE_SIGHT)) alfa = 1.0f;
        estado.alfa = Math.max(alfa, 0.3f);
    }

    @Override
    protected int getModelTint(State estado) {
        return estado.alfa >= 1.0f ? -1 : ARGB.colorFromFloat(estado.alfa, 1.0f, 0.6f, 0.6f);
    }

    @Override
    public Identifier getTextureLocation(State estado) {
        return PELE;
    }
}
