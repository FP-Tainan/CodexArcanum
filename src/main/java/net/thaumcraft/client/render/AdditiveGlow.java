package net.thaumcraft.client.render;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.thaumcraft.Thaumcraft;

import java.util.function.Function;

/**
 * A luz que <strong>soma</strong>: a mistura com que o Thaumcraft desenha fachos, brilhos e faíscas.
 *
 * <p>O original desenha as partículas dele com {@code glBlendFunc(SRC_ALPHA, ONE)}: a cor do facho é
 * somada à do que está atrás, pesada pelo alfa. Dez fachos vermelhos um sobre o outro não dão um vermelho
 * mais forte — dão branco, porque o verde e o azul de cada um vão se acumulando até estourar. É isso que
 * faz o miolo do Nitor ser branco-amarelo e a borda ficar vermelha.
 *
 * <p>Eu vinha usando a porta {@code eyes} do jogo achando que ela somava, e no 26.2 ela não soma mais:
 * mistura como vidro ({@code TRANSLUCENT}). Com ela, empilhar fachos nunca passa da cor de um facho só,
 * e o Nitor saía um disco vermelho apagado por mais fachos que eu pusesse. Este pipeline é o {@code eyes}
 * do jogo, peça por peça, com a única troca que importa: a mistura do raio, {@code SRC_ALPHA, ONE}.
 */
public final class AdditiveGlow {
    /*
     * No 26.4 os pipelines de entidade deixaram de ser registrados um a um: o jogo monta cada um a partir de uma
     * variante ({@link EntityRenderPipelineVariant}), que diz a mistura, a profundidade, a luz e as faces. As variantes
     * daqui são a {@code eyes} do jogo peça por peça (o mesmo sombreador {@code core/entity}, emissivo, sem
     * sobreposição e sem luz de face), trocando só o que importa: a mistura do raio, {@code SRC_ALPHA, ONE}.
     */

    /** O {@code eyes} do jogo com a mistura aditiva do original, e sem escrever profundidade. */
    private static final EntityRenderPipelineVariant ADDITIVE = variant("thaumcraft_additive_glow",
            BlendFunction.LIGHTNING, new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false), true, true);

    /** O mesmo com a mistura comum ({@code SRC_ALPHA, ONE_MINUS_SRC_ALPHA}): os raios de tipo 5 e 6 do original. */
    private static final EntityRenderPipelineVariant BLENDED_VARIANT = variant("thaumcraft_blended_glow",
            BlendFunction.TRANSLUCENT, new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false), true, false);

    /** O mesmo, desenhando as duas faces: o {@code glDisable(GL_CULL_FACE)} de efeitos como o clarão do escudo rúnico. */
    private static final EntityRenderPipelineVariant TWO_SIDED_VARIANT = variant("thaumcraft_additive_glow_two_sided",
            BlendFunction.LIGHTNING, new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false), false, true);

    /**
     * O mesmo aditivo, nas duas faces e por cima de tudo ({@code glDisable(GL_DEPTH_TEST)}): o que se vê através das
     * paredes. Com a transparência melhorada (OIT) do 26.4 ligada, quem decide a profundidade é ela, e o brilho deixa
     * de atravessar as paredes; sem ela, fica como era.
     */
    private static final EntityRenderPipelineVariant XRAY_VARIANT = new EntityRenderPipelineVariant(
            "thaumcraft_additive_glow_xray", new ColorTargetState(BlendFunction.LIGHTNING),
            new DepthStencilState(CompareOp.ALWAYS_PASS, false), EntityRenderPipelineVariant.Lighting.NONE,
            true, false, false, false, false, true, false, false, true);

    private static EntityRenderPipelineVariant variant(String name, BlendFunction blend, DepthStencilState depth,
                                                       boolean cull, boolean additive) {
        return new EntityRenderPipelineVariant(name, new ColorTargetState(blend), depth,
                EntityRenderPipelineVariant.Lighting.NONE, true, false, false, cull, false, true, false, false, additive);
    }

    private static Function<OitStage, RenderPipeline> pipeline(EntityRenderPipelineVariant variant) {
        return oit -> RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, oit));
    }

    private static final Function<Identifier, RenderType> XRAY = Util.memoize(texture ->
            RenderType.create("thaumcraft_additive_glow_xray", RenderSetup.builder(pipeline(XRAY_VARIANT))
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    private static final Function<Identifier, RenderType> BY_TEXTURE = Util.memoize(texture ->
            RenderType.create("thaumcraft_additive_glow", RenderSetup.builder(pipeline(ADDITIVE))
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    private static final Function<Identifier, RenderType> TWO_SIDED = Util.memoize(texture ->
            RenderType.create("thaumcraft_additive_glow_two_sided", RenderSetup.builder(pipeline(TWO_SIDED_VARIANT))
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    private static final Function<Identifier, RenderType> BLENDED = Util.memoize(texture ->
            RenderType.create("thaumcraft_blended_glow", RenderSetup.builder(pipeline(BLENDED_VARIANT))
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    private AdditiveGlow() {
    }

    /** A porta aditiva com esta textura. */
    public static RenderType of(Identifier texture) {
        return BY_TEXTURE.apply(texture);
    }

    /** A mesma porta, misturando como vidro em vez de somar. */
    public static RenderType blended(Identifier texture) {
        return BLENDED.apply(texture);
    }

    /** A porta aditiva por cima de tudo, através das paredes. */
    public static RenderType xray(Identifier texture) {
        return XRAY.apply(texture);
    }

    /** A porta aditiva sem descartar as faces de trás. */
    public static RenderType twoSided(Identifier texture) {
        return TWO_SIDED.apply(texture);
    }
}
