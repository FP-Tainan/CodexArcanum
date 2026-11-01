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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.CalefactorBlock;
import net.thaumcraft.arcana.machine.CalefactorBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Calefator</b>: o {@code CalefactorRenderer} e o {@code ModelCalefactor} da 1.4.0.009.
 *
 * <p>Vinte e oito caixas: o fundo, dezoito aros em degrau que fazem a boca do braseiro, quatro pés,
 * quatro pilares, um pilar de dentro e o <b>cristal</b>, que gira sozinho — cada Calefator a um passo
 * diferente, sorteado quando ele nasce.
 *
 * <p>E, por cima de tudo, <b>o que está a cozinhar</b>: o original desenha o próprio item a pairar dentro
 * do braseiro, e é isso que faz olhar para um Calefator a trabalhar valer a pena.
 */
public class CalefactorRenderer implements BlockEntityRenderer<CalefactorBlockEntity, CalefactorRenderer.State> {
    private static final Identifier PELE = Thaumcraft.id("textures/block/calefactor.png");

    /** As vinte e sete caixas paradas do {@code ModelCalefactor}, em coordenadas de Techne. */
    private static final float[] CORPO = BoxMesh.join(
            BoxMesh.box(-5, 23, -5, 10, 1, 10, 0, 0, 64, 32),
            BoxMesh.box(-8, 11, -8, 16, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-5, 14, -5, 10, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(4, 14, -4, 1, 1, 8, 0, 0, 64, 32),
            BoxMesh.box(7, 11, -7, 1, 1, 14, 0, 0, 64, 32),
            BoxMesh.box(-7, 12, -7, 14, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-6, 13, -6, 12, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-5, 15, -5, 10, 2, 10, 24, 20, 64, 32),
            BoxMesh.box(-5, 14, 4, 10, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-6, 13, 5, 12, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-7, 12, 6, 14, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-8, 11, 7, 16, 1, 1, 0, 0, 64, 32),
            BoxMesh.box(-8, 11, -7, 1, 1, 14, 0, 0, 64, 32),
            BoxMesh.box(6, 12, -6, 1, 1, 12, 0, 0, 64, 32),
            BoxMesh.box(5, 13, -5, 1, 1, 10, 0, 0, 64, 32),
            BoxMesh.box(-5, 14, -4, 1, 1, 8, 0, 0, 64, 32),
            BoxMesh.box(-6, 13, -5, 1, 1, 10, 0, 0, 64, 32),
            BoxMesh.box(-7, 12, -6, 1, 1, 12, 0, 0, 64, 32),
            BoxMesh.box(-8, 6, -8, 1, 5, 1, 0, 26, 64, 32),
            BoxMesh.box(7, 6, -8, 1, 5, 1, 0, 26, 64, 32),
            BoxMesh.box(7, 6, 7, 1, 5, 1, 0, 26, 64, 32),
            BoxMesh.box(-8, 6, 7, 1, 5, 1, 0, 26, 64, 32),
            BoxMesh.box(-4, 17, -4, 1, 6, 1, 0, 0, 64, 32),
            BoxMesh.box(-4, 17, 3, 1, 6, 1, 0, 0, 64, 32),
            BoxMesh.box(3, 17, 3, 1, 6, 1, 0, 0, 64, 32),
            BoxMesh.box(3, 17, -4, 1, 6, 1, 0, 0, 64, 32),
            BoxMesh.box(-2, 13, -2, 4, 2, 4, 48, 0, 64, 32));

    /** E o cristal, que gira em torno do meio dele: o ponto (0, 20, 0) do original. */
    private static final float[] CRISTAL = BoxMesh.box(-1.5f, -1.5f, -1.5f, 3, 3, 3, 52, 6, 64, 32);

    /** O corpo parado, para o desenhista do item na mão. */
    public static float[] body() {
        return CORPO;
    }

    /** E o cristal já no lugar dele, para o item, que não gira. */
    public static float[] crystalAt() {
        return BoxMesh.box(-1.5f, 18.5f, -1.5f, 3, 3, 3, 52, 6, 64, 32);
    }

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.UP;
        float spin;
        final ItemStackRenderState cozinhando = new ItemStackRenderState();
        boolean temItem;
    }

    private final ItemModelResolver itens;

    public CalefactorRenderer(BlockEntityRendererProvider.Context context) {
        this.itens = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CalefactorBlockEntity calefator, State estado, float parcial, Vec3 câmara,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(calefator, estado, parcial, câmara, migalhas);
        estado.facing = calefator.getBlockState().getValue(CalefactorBlock.FACING);
        calefator.clientTick();
        estado.spin = calefator.spin();
        ItemStack dentro = calefator.cooking();
        estado.temItem = !dentro.isEmpty();
        if (estado.temItem) {
            this.itens.updateForTopItem(estado.cozinhando, dentro, ItemDisplayContext.GROUND, calefator.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        pose.pushPose();
        pousa(pose, estado.facing);

        pose.pushPose();
        pose.scale(0.0625f, -0.0625f, -0.0625f);
        coletor.submitCustomGeometry(pose, RenderTypes.entityCutout(PELE),
                (m, v) -> MeshDrawer.draw(CORPO, m, v, estado.lightCoords, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));
        // o cristal gira nos três eixos em torno do ponto dele
        pose.translate(0.0f, 20.0f, 0.0f);
        pose.mulPose(Axis.XP.rotation(estado.spin));
        pose.mulPose(Axis.YP.rotation(estado.spin));
        pose.mulPose(Axis.ZP.rotation(estado.spin));
        coletor.submitCustomGeometry(pose, RenderTypes.entityCutout(PELE),
                (m, v) -> MeshDrawer.draw(CRISTAL, m, v, estado.lightCoords, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF));
        pose.popPose();
        pose.popPose();

        if (!estado.temItem) return;
        // o que está a cozinhar paira sobre a boca do braseiro: é o (x+0,5; y+1; z+0,5) do original
        pose.pushPose();
        pose.translate(0.5f, 1.0f, 0.5f);
        estado.cozinhando.submit(pose, coletor, estado.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** As seis poses do original, uma por face em que o Calefator se pode pendurar. */
    private static void pousa(PoseStack pose, Direction onde) {
        switch (onde) {
            case DOWN -> {
                pose.translate(0.5f, -0.5f, 0.5f);
                pose.mulPose(Axis.XP.rotationDegrees(180.0f));
            }
            case NORTH -> {
                pose.translate(0.5f, 0.5f, -0.5f);
                pose.mulPose(Axis.XP.rotationDegrees(270.0f));
            }
            case SOUTH -> {
                pose.translate(0.5f, 0.5f, 1.5f);
                pose.mulPose(Axis.XP.rotationDegrees(90.0f));
            }
            case WEST -> {
                pose.translate(-0.5f, 0.5f, 0.5f);
                pose.mulPose(Axis.ZP.rotationDegrees(90.0f));
            }
            case EAST -> {
                pose.translate(1.5f, 0.5f, 0.5f);
                pose.mulPose(Axis.ZP.rotationDegrees(270.0f));
            }
            default -> pose.translate(0.5f, 1.5f, 0.5f);
        }
    }
}
