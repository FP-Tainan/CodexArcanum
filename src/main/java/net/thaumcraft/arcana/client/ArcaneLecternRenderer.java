package net.thaumcraft.arcana.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.utility.ArcaneLecternBlock;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O {@code LecternRenderer} sem o pódio, que aqui é modelo de bloco: só o livro aberto em cima, virado para quem
 * lê, folheando como o da mesa de encantamento.
 */
public class ArcaneLecternRenderer implements BlockEntityRenderer<ArcaneLecternBlockEntity, ArcaneLecternRenderer.State> {
    public static class State extends BlockEntityRenderState {
        boolean book;
        float time;
        float flip;
        float open;
        float yRot;
    }

    private final SpriteGetter sprites;
    private final BookModel bookModel;

    public ArcaneLecternRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ArcaneLecternBlockEntity atril, State estado, float parcial, Vec3 câmara,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay migalhas) {
        BlockEntityRenderer.super.extractRenderState(atril, estado, parcial, câmara, migalhas);
        estado.book = atril.hasBook();
        estado.time = atril.time + parcial;
        estado.flip = Mth.lerp(parcial, atril.oFlip, atril.flip);
        estado.open = Mth.lerp(parcial, atril.oOpen, atril.open);
        Direction leitor = atril.getBlockState().hasProperty(ArcaneLecternBlock.FACING)
                ? atril.getBlockState().getValue(ArcaneLecternBlock.FACING) : Direction.NORTH;
        estado.yRot = (float) Math.atan2(leitor.getStepZ(), leitor.getStepX());
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        if (!estado.book) return;
        pose.pushPose();
        pose.translate(0.5f, 0.75f, 0.5f);
        pose.translate(0.0f, 0.1f + Mth.sin(estado.time * 0.01f) * 0.01f, 0.0f);
        pose.rotate(Axis.YP, -estado.yRot);
        pose.rotateDegrees(Axis.ZP, 80.0f);
        float f1 = Mth.frac(estado.flip + 0.25f) * 1.6f - 0.3f;
        float f2 = Mth.frac(estado.flip + 0.75f) * 1.6f - 0.3f;
        BookModel.State livro = BookModel.State.forAnimation(estado.time, Math.clamp(f1, 0.0f, 1.0f), Math.clamp(f2, 0.0f, 1.0f),
                estado.open);
        coletor.submitModel(this.bookModel, livro, pose, estado.lightCoords, OverlayTexture.NO_OVERLAY, -1,
                EnchantTableRenderer.BOOK_TEXTURE, this.sprites, 0);
        pose.popPose();
    }
}
