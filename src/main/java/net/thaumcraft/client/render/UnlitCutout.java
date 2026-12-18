package net.thaumcraft.client.render;

import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

/**
 * O {@code entity_cutout} do jogo sem o sombreamento das faces: o {@code glDisable(GL_LIGHTING)} com que o original
 * desenha alguns modelos .obj, como as costas do arreio taumostático. A luz do lugar continua valendo.
 */
public final class UnlitCutout {
    /**
     * A variante {@code cutout} do jogo sem a luz das faces e desenhando as duas faces. No 26.4 o jogo monta o
     * pipeline a partir dela, com o mesmo sombreador {@code core/entity}.
     */
    private static final EntityRenderPipelineVariant VARIANT = new EntityRenderPipelineVariant("thaumcraft_unlit_cutout",
            ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, EntityRenderPipelineVariant.Lighting.NONE,
            false, true, true, false, false, false, false, false, false);

    private static final Function<Identifier, RenderType> BY_TEXTURE = Util.memoize(texture ->
            RenderType.create("thaumcraft_unlit_cutout", RenderSetup.nonOitBuilder(
                    RenderPipelines.entity(new RenderPipelines.EntityParameters(VARIANT, null)))
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .createRenderSetup()));

    private UnlitCutout() {
    }

    public static RenderType of(Identifier texture) {
        return BY_TEXTURE.apply(texture);
    }
}
