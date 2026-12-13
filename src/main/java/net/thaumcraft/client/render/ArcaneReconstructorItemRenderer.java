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
 * O Reconstrutor Arcano na mão e no inventário: o pé e os três anéis parados, pousados sobre ele.
 *
 * <p>O original não desenha os anéis no item — o desenhista dele só os põe quando há mundo à volta. Aqui
 * entram, parados: um pedestal sozinho não se reconhece, e os anéis são o que ele é.
 */
public class ArcaneReconstructorItemRenderer implements SpecialModelRenderer<net.minecraft.util.Unit> {
    private static final Identifier PELE = Thaumcraft.id("textures/block/arcane_reconstructor.png");

    @Override
    public void submit(@Nullable net.minecraft.util.Unit nada, PoseStack pose, SubmitNodeCollector coletor,
                       int light, int overlay, boolean foil, int tint) {
        pose.pushPose();
        pose.translate(0.5f, 0.22f, 0.5f);
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PELE), (m, v) -> {
            for (String qual : new String[]{"Main", "Ring03", "Ring01", "Ring02"}) {
                float[] malha = ObjModel.part("arcane_reconstructor", qual);
                if (malha.length > 0) ObjMesh.draw(malha, m, v, light, overlay, 0xFFFFFFFF);
            }
        });
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> extents) {
        extents.accept(new Vector3f(-0.5f, 0.0f, -0.5f));
        extents.accept(new Vector3f(0.5f, 1.0f, 0.5f));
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
            return new ArcaneReconstructorItemRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
