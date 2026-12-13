package net.thaumcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.ArcaneReconstructorBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * O <b>Reconstrutor Arcano</b>: o {@code ArcaneReconstructorRenderer} da 1.4.0.009.
 *
 * <p>Um pé parado e <b>três anéis</b> que sobem meio bloco quando ele acorda e depois giram, cada um nos
 * três eixos e a uma velocidade sua, sorteada quando ele nasce. Nenhum deles repete o outro, e é isso que
 * faz um Reconstrutor a trabalhar parecer uma coisa viva.
 *
 * <p>E, enquanto trabalha, <b>o rasto</b>: cada anel desenha-se mais duas vezes, nas posições em que
 * esteve, com <b>quatro décimos</b> e <b>quinze centésimos</b> de opacidade. O rasto cresce até dez e
 * desaparece devagar quando ele para.
 */
public class ArcaneReconstructorRenderer
        implements BlockEntityRenderer<ArcaneReconstructorBlockEntity, ArcaneReconstructorRenderer.State> {
    private static final Identifier PELE = Thaumcraft.id("textures/block/arcane_reconstructor.png");

    /** A altura a que o pé se desenha, e a que os anéis sobem sobre ele. */
    private static final float BASE_Y = 0.22f;
    private static final float RINGS_Y = 0.22f;

    public static class State extends BlockEntityRenderState {
        float offset;
        float trail;
        boolean showTrail;
        boolean showItem;
        final Vector3f outer = new Vector3f();
        final Vector3f middle = new Vector3f();
        final Vector3f inner = new Vector3f();
        final Vector3f outerSpeed = new Vector3f();
        final Vector3f middleSpeed = new Vector3f();
        final Vector3f innerSpeed = new Vector3f();
        final ItemStackRenderState peça = new ItemStackRenderState();
    }

    private final ItemModelResolver itens;

    public ArcaneReconstructorRenderer(BlockEntityRendererProvider.Context context) {
        this.itens = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ArcaneReconstructorBlockEntity máquina, State estado, float parcial, Vec3 câmara,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(máquina, estado, parcial, câmara, migalhas);
        máquina.clientTick();
        estado.offset = máquina.ringOffset();
        estado.trail = máquina.rotateOffset();
        estado.showTrail = máquina.showTrail();
        estado.outer.set(máquina.outer());
        estado.middle.set(máquina.middle());
        estado.inner.set(máquina.inner());
        if (máquina.outerSpeed() != null) {
            estado.outerSpeed.set(máquina.outerSpeed());
            estado.middleSpeed.set(máquina.middleSpeed());
            estado.innerSpeed.set(máquina.innerSpeed());
        }
        ItemStack peça = máquina.working();
        estado.showItem = máquina.showItem() && !peça.isEmpty();
        if (estado.showItem) {
            this.itens.updateForTopItem(estado.peça, peça, ItemDisplayContext.GROUND, máquina.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        float[] pé = ObjModel.part("arcane_reconstructor", "Main");
        if (pé.length == 0) return;

        pose.pushPose();
        pose.translate(0.5f, BASE_Y, 0.5f);
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PELE),
                (m, v) -> ObjMesh.draw(pé, m, v, estado.lightCoords, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));

        pose.translate(0.0f, RINGS_Y + estado.offset, 0.0f);
        anel(pose, coletor, estado, "Ring03", estado.inner, 0xFFFFFFFF);
        anel(pose, coletor, estado, "Ring01", estado.middle, 0xFFFFFFFF);
        anel(pose, coletor, estado, "Ring02", estado.outer, 0xFFFFFFFF);

        if (estado.showTrail) {
            rasto(pose, coletor, estado, 1.0f, 0x66FFFFFF);
            rasto(pose, coletor, estado, 2.0f, 0x26FFFFFF);
        }
        pose.popPose();

        if (!estado.showItem) return;
        pose.pushPose();
        pose.translate(0.5f, 0.85f, 0.5f);
        estado.peça.submit(pose, coletor, estado.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** Os três anéis onde estiveram há tantas voltas, mais apagados. */
    private static void rasto(PoseStack pose, SubmitNodeCollector coletor, State estado, float atrás, int cor) {
        anel(pose, coletor, estado, "Ring03",
                new Vector3f(estado.inner).sub(new Vector3f(estado.innerSpeed).mul(estado.trail * atrás)), cor);
        anel(pose, coletor, estado, "Ring01",
                new Vector3f(estado.middle).sub(new Vector3f(estado.middleSpeed).mul(estado.trail * atrás)), cor);
        anel(pose, coletor, estado, "Ring02",
                new Vector3f(estado.outer).sub(new Vector3f(estado.outerSpeed).mul(estado.trail * atrás)), cor);
    }

    private static void anel(PoseStack pose, SubmitNodeCollector coletor, State estado,
                             String qual, Vector3f giro, int cor) {
        float[] malha = ObjModel.part("arcane_reconstructor", qual);
        if (malha.length == 0) return;
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(giro.x));
        pose.mulPose(Axis.YP.rotationDegrees(giro.y));
        pose.mulPose(Axis.ZP.rotationDegrees(giro.z));
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PELE),
                (m, v) -> ObjMesh.draw(malha, m, v, estado.lightCoords, OverlayTexture.NO_OVERLAY, cor));
        pose.popPose();
    }
}
