package net.thaumcraft.arcana.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.thaumcraft.arcana.boss.EarthGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianEntity;
import net.thaumcraft.arcana.boss.WaterGuardianEntity;

/**
 * O {@code RenderBoss}: o desenhista comum dos Guardiões, que leva ao modelo a ação e o tempo nela. A barra de
 * chefe, que o original ligava aqui, hoje é do servidor.
 */
public class GuardianRenderer<T extends GuardianEntity, M extends EntityModel<GuardianRenderState>>
        extends MobRenderer<T, GuardianRenderState, M> {
    private final Identifier pele;
    private final float escala;

    public GuardianRenderer(EntityRendererProvider.Context context, M modelo, Identifier pele, float escala) {
        super(context, modelo, 0.5f);
        this.pele = pele;
        this.escala = escala;
    }

    @Override
    public GuardianRenderState createRenderState() {
        return new GuardianRenderState();
    }

    @Override
    public void extractRenderState(T bicho, GuardianRenderState estado, float parcial) {
        super.extractRenderState(bicho, estado, parcial);
        estado.ação = bicho.action();
        estado.tempo = bicho.ticksInAction() + parcial;
        if (bicho instanceof EarthGuardianEntity terra) {
            estado.braçoEsquerdo = terra.leftArm();
            estado.pedra = terra.showsRock();
        }
        if (bicho instanceof WaterGuardianEntity água) estado.cópia = água.isClone();
        if (bicho instanceof net.thaumcraft.arcana.boss.NatureGuardianEntity natureza) estado.foice = natureza.hasSickle();
        if (bicho instanceof net.thaumcraft.arcana.boss.WinterGuardianEntity inverno) {
            estado.braçoE = inverno.hasLeftArm();
            estado.braçoD = inverno.hasRightArm();
        }
        if (bicho instanceof net.thaumcraft.arcana.boss.FireGuardianEntity fogo) estado.debaixo = fogo.isUnderground();
        if (bicho instanceof net.thaumcraft.arcana.boss.AirGuardianEntity ar) estado.braçoEsquerdo = ar.useLeftArm();
        if (bicho instanceof net.thaumcraft.arcana.boss.ArcaneGuardianEntity arcano) estado.runa = arcano.runeRotation();
        if (bicho instanceof net.thaumcraft.arcana.boss.EnderGuardianEntity fim) {
            estado.asas = fim.wingFlapTime() + parcial;
            estado.passoAsas = fim.wingFlapSpeed();
            estado.asasBatem = fim.shouldFlapWings();
        }
    }

    /** O Guardião da Terra é desenhado uma vez e meia maior, como o {@code glScalef(1.5)} do modelo dele. */
    @Override
    protected void scale(GuardianRenderState estado, PoseStack pose) {
        if (this.escala != 1.0f) pose.scale(this.escala, this.escala, this.escala);
    }

    @Override
    public Identifier getTextureLocation(GuardianRenderState estado) {
        return this.pele;
    }
}
