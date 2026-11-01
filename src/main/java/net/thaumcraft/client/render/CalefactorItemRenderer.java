package net.thaumcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * O Calefator na mão e no inventário, com a mesma malha do bloco e o cristal parado.
 *
 * <p>O original faz isto com um <b>se</b> dentro do desenhista: nas coordenadas {@code 0,0,0} ele sobe o
 * modelo dois décimos, para o braseiro caber na caixa do item.
 */
public class CalefactorItemRenderer implements SpecialModelRenderer<net.minecraft.util.Unit> {
    private static final Identifier PELE = Thaumcraft.id("textures/block/calefactor.png");
    /** O {@code glTranslatef(0, 0.2, 0)} do original, já com o espelho de fora contado. */
    private static final float SOBE = -0.2f;

    @Override
    public void submit(@Nullable net.minecraft.util.Unit nada, PoseStack pose, SubmitNodeCollector coletor,
                       int light, int overlay, boolean foil, int tint) {
        pose.pushPose();
        pose.translate(0.5f, 1.5f, 0.5f);
        pose.scale(0.0625f, -0.0625f, -0.0625f);
        pose.translate(0.0f, SOBE * 16.0f, 0.0f);
        coletor.submitCustomGeometry(pose, RenderTypes.entityCutout(PELE), (m, v) -> {
            MeshDrawer.draw(CalefactorRenderer.body(), m, v, light, overlay, 0xFFFFFFFF);
            MeshDrawer.draw(CalefactorRenderer.crystalAt(), m, v, light, overlay, 0xFFFFFFFF);
        });
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> extents) {
        extents.accept(new Vector3f(-0.5f, -0.1f, -0.5f));
        extents.accept(new Vector3f(0.5f, 0.9f, 0.5f));
    }

    @Override
    public net.minecraft.util.Unit extractArgument(ItemStack pilha) {
        return net.minecraft.util.Unit.INSTANCE;
    }

    /** O que o arquivo do item declara para pedir este desenhista. */
    public record Unbaked() implements SpecialModelRenderer.Unbaked<net.minecraft.util.Unit> {
        public static final MapCodec<Unbaked> CODEC =
                RecordCodecBuilder.mapCodec(instance -> instance.point(new Unbaked()));

        @Override
        public SpecialModelRenderer<net.minecraft.util.Unit> bake(SpecialModelRenderer.BakingContext contexto) {
            return new CalefactorItemRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
