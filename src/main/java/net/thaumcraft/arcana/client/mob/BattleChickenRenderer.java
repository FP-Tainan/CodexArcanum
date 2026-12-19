package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.mob.BattleChickenEntity;

/** O {@code RenderBattleChicken}: o bater de asas, como na galinha. */
public class BattleChickenRenderer extends MobRenderer<BattleChickenEntity, BattleChickenRenderer.State, BattleChickenModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("battle_chicken"), "main");
    private static final Identifier PELE = Thaumcraft.id("textures/entity/battle_chicken.png");

    public static class State extends LivingEntityRenderState {
        float flap;
        float flapSpeed;
    }

    public BattleChickenRenderer(EntityRendererProvider.Context context) {
        super(context, new BattleChickenModel(context.bakeLayer(LAYER)), 0.3f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BattleChickenEntity bicho, State estado, float parcial) {
        super.extractRenderState(bicho, estado, parcial);
        estado.flap = Mth.lerp(parcial, bicho.oFlap, bicho.flap);
        estado.flapSpeed = Mth.lerp(parcial, bicho.oFlapSpeed, bicho.flapSpeed);
    }

    @Override
    public Identifier getTextureLocation(State estado) {
        return PELE;
    }
}
