package net.thaumcraft.arcana.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.thaumcraft.arcana.altar.ShadowHelperEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O desenhista do <b>Ajudante das Sombras</b>: o {@code RenderShadowHelper}.
 *
 * <p>O bípede do jogo com a pele de quem fez a Aura, translúcido, a 35% — uma sombra da pessoa. A pele vem de
 * quem está no mundo, sem baixar nada; sem a pessoa por perto, fica a pele de reserva. Ele leva na mão o que
 * busca, e um papel quando não busca nada.
 */
public class ShadowHelperRenderer
        extends HumanoidMobRenderer<ShadowHelperEntity, ShadowHelperRenderer.Estado, ShadowHelperRenderer.Corpo> {
    /** A sombra: 35% de opacidade, como o original. */
    private static final int TINTA = 0x59FFFFFF;

    public static class Corpo extends HumanoidModel<Estado> {
        public Corpo(ModelPart root) {
            super(root);
        }
    }

    public static class Estado extends HumanoidRenderState {
        public String dono = "";
    }

    public ShadowHelperRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new Corpo(contexto.bakeLayer(ModelLayers.PLAYER)), 0.5f);
    }

    @Override
    public Estado createRenderState() {
        return new Estado();
    }

    @Override
    public void extractRenderState(ShadowHelperEntity sombra, Estado estado, float parcial) {
        super.extractRenderState(sombra, estado, parcial);
        estado.dono = sombra.owner();
    }

    @Override
    protected int getModelTint(Estado estado) {
        return TINTA;
    }

    @Override
    protected @Nullable RenderType getRenderType(Estado estado, boolean visível, boolean transparente, boolean brilha) {
        return RenderTypes.entityTranslucentCull(this.getTextureLocation(estado));
    }

    @Override
    public Identifier getTextureLocation(Estado estado) {
        if (estado.dono.isEmpty()) return DefaultPlayerSkin.getDefaultTexture();
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.level != null) {
            for (Player gente : minecraft.level.players()) {
                if (estado.dono.equals(gente.getGameProfile().name()) && gente instanceof AbstractClientPlayer quem) {
                    return quem.getSkin().body().texturePath();
                }
            }
        }
        return DefaultPlayerSkin.getDefaultTexture();
    }
}
