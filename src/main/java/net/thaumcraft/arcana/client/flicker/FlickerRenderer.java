package net.thaumcraft.arcana.client.flicker;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.flicker.FlickerEntity;

/**
 * O {@code RenderFlicker}: a pele {@code flicker.png} tingida com a cor da afinidade, sem sombra e sem fogo.
 * Aqui ele também brilha no escuro, que é o que um Flicker é.
 */
public class FlickerRenderer extends MobRenderer<FlickerEntity, FlickerRenderer.State, FlickerModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("flicker"), "main");
    private static final Identifier PELE = Thaumcraft.id("textures/entity/flicker.png");

    public static class State extends LivingEntityRenderState {
        int color = 0xFFFFFF;
    }

    public FlickerRenderer(EntityRendererProvider.Context context) {
        super(context, new FlickerModel(context.bakeLayer(LAYER)), 0.0f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FlickerEntity flicker, State state, float partial) {
        super.extractRenderState(flicker, state, partial);
        state.color = flicker.affinity().color;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return PELE;
    }

    @Override
    protected int getModelTint(State state) {
        return 0xFF000000 | state.color;
    }

    @Override
    protected int getBlockLightLevel(FlickerEntity flicker, BlockPos pos) {
        return 15;
    }
}
