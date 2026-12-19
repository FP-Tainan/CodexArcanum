package net.thaumcraft.arcana.client.flicker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/** O Habitat e os Cristais Marcadores na mão e no inventário: os mesmos modelos OBJ dos blocos. */
public final class FlickerItemRenderers {
    private FlickerItemRenderers() {
    }

    /** O habitat vazio: só a moldura. */
    public static class Habitat implements SpecialModelRenderer<Unit> {
        @Override
        public void submit(@Nullable Unit nada, PoseStack pose, SubmitNodeCollector coletor, int light, int overlay,
                           boolean foil, int tint) {
            pose.pushPose();
            pose.translate(0.5f, 0.0f, 0.5f);
            FlickerHabitatRenderer.frame(pose, coletor, light);
            pose.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> extents) {
            extents.accept(new Vector3f(0.0f, 0.0f, 0.0f));
            extents.accept(new Vector3f(1.0f, 1.0f, 1.0f));
        }

        @Override
        public Unit extractArgument(ItemStack pilha) {
            return Unit.INSTANCE;
        }

        public record Unbaked() implements SpecialModelRenderer.Unbaked<Unit> {
            public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

            @Override
            public SpecialModelRenderer<Unit> bake(SpecialModelRenderer.BakingContext contexto) {
                return new Habitat();
            }

            @Override
            public MapCodec<Unbaked> type() {
                return CODEC;
            }
        }
    }

    /** O cristal, de pé e um pouco maior: o {@code glScalef(1.4)} do original. */
    public static class Marker implements SpecialModelRenderer<Unit> {
        private final int color;

        Marker(int color) {
            this.color = color;
        }

        @Override
        public void submit(@Nullable Unit nada, PoseStack pose, SubmitNodeCollector coletor, int light, int overlay,
                           boolean foil, int tint) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1.4f, 1.4f, 1.4f);
            CrystalMarkerRenderer.draw(pose, coletor, light, this.color);
            pose.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> extents) {
            extents.accept(new Vector3f(0.0f, 0.0f, 0.0f));
            extents.accept(new Vector3f(1.0f, 1.0f, 1.0f));
        }

        @Override
        public Unit extractArgument(ItemStack pilha) {
            return Unit.INSTANCE;
        }

        public record Unbaked(int color) implements SpecialModelRenderer.Unbaked<Unit> {
            public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.INT.fieldOf("color").forGetter(Unbaked::color)).apply(instance, Unbaked::new));

            @Override
            public SpecialModelRenderer<Unit> bake(SpecialModelRenderer.BakingContext contexto) {
                return new Marker(this.color);
            }

            @Override
            public MapCodec<Unbaked> type() {
                return CODEC;
            }
        }
    }
}
