package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.mob.HecateEntity;

/** O {@code RenderHecate}: leva para o modelo a inclinação do tronco e o balanço dos braços. */
public class HecateRenderer extends MobRenderer<HecateEntity, HecateRenderer.State, HecateModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("hecate"), "main");
    private static final Identifier PELE = Thaumcraft.id("textures/entity/hecate.png");

    public static class State extends LivingEntityRenderState {
        float inclina;
        float braçoE;
        float braçoD;
    }

    public HecateRenderer(EntityRendererProvider.Context context) {
        super(context, new HecateModel(context.bakeLayer(LAYER)), 0.5f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HecateEntity bicho, State estado, float parcial) {
        super.extractRenderState(bicho, estado, parcial);
        estado.inclina = bicho.inclina();
        estado.braçoE = bicho.braçoEsquerdo();
        estado.braçoD = bicho.braçoDireito();
    }

    @Override
    public Identifier getTextureLocation(State estado) {
        return PELE;
    }
}
