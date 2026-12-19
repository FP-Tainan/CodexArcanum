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
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.utility.ArcaneLecternBlock;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * O {@code LecternRenderer} sem o pódio, que aqui é modelo de bloco: só o livro aberto em cima, virado para quem
 * lê, folheando como o da mesa de encantamento.
 *
 * <p>Quando o púlpito serve a um <b>Altar de Criação</b>, ele mostra o que o altar pede: o próximo reagente gira
 * no ar acima do livro, como o {@code tooltipStack} do original; um feitiço grande demais para o altar tinge o
 * livro de vermelho; e o altar acordado sem livro nenhum põe ali um livro fantasma, vermelho e piscando.
 */
public class ArcaneLecternRenderer implements BlockEntityRenderer<ArcaneLecternBlockEntity, ArcaneLecternRenderer.State> {
    /** O vermelho do aviso. */
    private static final int RED = 0xFFFF5050;

    public static class State extends BlockEntityRenderState {
        boolean book;
        boolean ghost;
        boolean overpowered;
        float time;
        float flip;
        float open;
        float yRot;
        final ItemStackRenderState next = new ItemStackRenderState();
        boolean hasNext;
    }

    private final SpriteGetter sprites;
    private final BookModel bookModel;
    private final ItemModelResolver itens;

    public ArcaneLecternRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
        this.itens = context.itemModelResolver();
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
        estado.ghost = !atril.hasBook() && atril.needsBook();
        estado.overpowered = atril.overpowered();
        estado.time = atril.time + parcial;
        estado.flip = Mth.lerp(parcial, atril.oFlip, atril.flip);
        estado.open = Mth.lerp(parcial, atril.oOpen, atril.open);
        Direction leitor = atril.getBlockState().hasProperty(ArcaneLecternBlock.FACING)
                ? atril.getBlockState().getValue(ArcaneLecternBlock.FACING) : Direction.NORTH;
        estado.yRot = (float) Math.atan2(leitor.getStepZ(), leitor.getStepX());
        estado.hasNext = !atril.next().isEmpty();
        if (estado.hasNext) {
            this.itens.updateForTopItem(estado.next, atril.next(), ItemDisplayContext.GROUND, atril.getLevel(), null, 0);
        } else {
            estado.next.clear();
        }
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        if (estado.hasNext) {
            pose.pushPose();
            pose.translate(0.5f, 1.4f + Mth.sin(estado.time * 0.1f) * 0.05f, 0.5f);
            pose.rotateDegrees(Axis.YP, estado.time * 3.0f);
            estado.next.submit(pose, coletor, estado.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        // o fantasma pisca: some num terço do tempo
        boolean pisca = estado.ghost && (int) (estado.time / 10.0f) % 3 == 0;
        if (!estado.book && (!estado.ghost || pisca)) return;
        pose.pushPose();
        pose.translate(0.5f, 0.75f, 0.5f);
        pose.translate(0.0f, 0.1f + Mth.sin(estado.time * 0.01f) * 0.01f, 0.0f);
        pose.rotate(Axis.YP, -estado.yRot);
        pose.rotateDegrees(Axis.ZP, 80.0f);
        float f1 = Mth.frac(estado.flip + 0.25f) * 1.6f - 0.3f;
        float f2 = Mth.frac(estado.flip + 0.75f) * 1.6f - 0.3f;
        BookModel.State livro = BookModel.State.forAnimation(estado.time, Math.clamp(f1, 0.0f, 1.0f), Math.clamp(f2, 0.0f, 1.0f),
                estado.ghost ? 1.0f : estado.open);
        int tinta = estado.ghost || estado.overpowered ? RED : -1;
        coletor.submitModel(this.bookModel, livro, pose, estado.lightCoords, OverlayTexture.NO_OVERLAY, tinta,
                EnchantTableRenderer.BOOK_TEXTURE, this.sprites, 0);
        pose.popPose();
    }
}
