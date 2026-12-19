package net.thaumcraft.arcana.client;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.utility.EverstoneBlockEntity;
import net.thaumcraft.arcana.utility.IllusionBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Os blocos que vestem a cara de outro: a <b>Pedra Eterna</b> com fachada e os <b>Blocos de Ilusão</b>.
 *
 * <p>O <b>Altar de Criação</b> montado também: desenha o bloco cheio do material da figura e as runas por cima.
 *
 * <p>O modelo de base (a figura própria do bloco) fica por baixo; quando há o que imitar, desenha-se o modelo do
 * outro bloco no lugar deste, com a tinta dele (a grama continua verde). A Pedra Eterna quebrada é desenhada
 * translúcida, na opacidade do relógio dela; a ilusão, para quem tem a Visão Verdadeira, mostra a figura própria.
 */
public class MimicModel implements BlockStateModel {
    /** Quem joga está sob a Visão Verdadeira? Mudar isto manda redesenhar os arredores. */
    public static volatile boolean trueSight;

    private final BlockStateModel parent;

    public MimicModel(BlockStateModel parent) {
        this.parent = parent;
    }

    public static void init() {
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register(ModelModifier.WRAP_PHASE,
                (model, modelContext) -> mimics(modelContext.state()) ? new MimicModel(model) : model));
        List<BlockTintSource> camadas = new ArrayList<>();
        for (int i = 0; i < 4; i++) camadas.add(new Tint(i));
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(camadas,
                ArcanaBlocks.EVERSTONE, ArcanaBlocks.ILLUSION_BLOCK, ArcanaBlocks.ETHEREAL_ILLUSION_BLOCK);
        EverstoneBlockEntity.redraw = onde -> {
            var nível = Minecraft.getInstance().level;
            if (nível == null) return;
            SectionPos pedaço = SectionPos.of(onde);
            nível.setSectionRangeDirty(pedaço.x(), pedaço.y(), pedaço.z(), pedaço.x(), pedaço.y(), pedaço.z());
        };
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            boolean agora = minecraft.player != null && minecraft.player.hasEffect(ArcanaEffects.TRUE_SIGHT);
            if (agora == trueSight) return;
            trueSight = agora;
            if (minecraft.level == null || minecraft.player == null) return;
            SectionPos aqui = SectionPos.of(minecraft.player.blockPosition());
            minecraft.level.setSectionRangeDirty(aqui.x() - 4, aqui.y() - 4, aqui.z() - 4, aqui.x() + 4, aqui.y() + 4, aqui.z() + 4);
        });
    }

    private static boolean mimics(BlockState feitio) {
        return feitio.is(ArcanaBlocks.EVERSTONE) || feitio.getBlock() instanceof IllusionBlock
                || feitio.is(ArcanaBlocks.CRAFTING_ALTAR);
    }

    private static BlockStateModel modelOf(BlockState feitio) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(feitio);
    }

    /** O que se desenha neste lugar, no lugar do próprio bloco; ou nada, para a figura própria. */
    static @Nullable BlockState drawn(BlockAndTintGetter level, BlockPos onde, BlockState feitio) {
        if (feitio.getBlock() instanceof IllusionBlock ilusão) {
            if (trueSight && !ilusão.ethereal()) return null;
            BlockPos imitado = IllusionBlock.mimicPos(level, onde, feitio.getValue(IllusionBlock.FACING));
            return imitado == null ? null : level.getBlockState(imitado);
        }
        return level.getBlockEntityRenderData(onde) instanceof EverstoneBlockEntity.Look olhar ? olhar.facade() : null;
    }

    private static int alpha(BlockAndTintGetter level, BlockPos onde, BlockState feitio) {
        if (!feitio.is(ArcanaBlocks.EVERSTONE)) return 255;
        return level.getBlockEntityRenderData(onde) instanceof EverstoneBlockEntity.Look olhar ? olhar.alpha() : 255;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos onde, BlockState feitio, RandomSource sorte,
                          Predicate<Direction> cullTest) {
        if (feitio.is(ArcanaBlocks.CRAFTING_ALTAR)) {
            // o altar montado: o bloco do material da figura por baixo, e as runas por cima
            if (level.getBlockEntityRenderData(onde) instanceof net.thaumcraft.arcana.altar.CraftingAltarBlockEntity.Look olhar
                    && olhar.material() != null) {
                modelOf(olhar.material()).emitQuads(emitter, level, onde, olhar.material(), sorte, cullTest);
            }
            this.parent.emitQuads(emitter, level, onde, feitio, sorte, cullTest);
            return;
        }
        BlockState outro = drawn(level, onde, feitio);
        BlockStateModel modelo = outro != null ? modelOf(outro) : this.parent;
        BlockState comoQuem = outro != null ? outro : feitio;
        int alfa = alpha(level, onde, feitio);
        if (alfa <= 0) return;
        if (alfa >= 255) {
            modelo.emitQuads(emitter, level, onde, comoQuem, sorte, cullTest);
            return;
        }
        emitter.pushTransform(quad -> {
            quad.chunkLayer(ChunkSectionLayer.TRANSLUCENT);
            for (int v = 0; v < 4; v++) {
                int cor = quad.color(v);
                quad.color(v, ARGB.color(ARGB.alpha(cor) * alfa / 255, cor));
            }
            return true;
        });
        try {
            modelo.emitQuads(emitter, level, onde, comoQuem, sorte, direção -> false);
        } finally {
            emitter.popTransform();
        }
    }

    @Override
    public void collectParts(RandomSource sorte, List<BlockStateModelPart> partes) {
        this.parent.collectParts(sorte, partes);
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
        return this.parent.particleMaterial();
    }

    /** As lascas de quem quebra são as do que se imita, para a ilusão não se entregar. */
    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos onde,
                                                                                       BlockState feitio) {
        BlockState outro = drawn(level, onde, feitio);
        return outro != null ? modelOf(outro).particleMaterial(level, onde, outro) : this.parent.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return this.parent.materialFlags();
    }

    /** A tinta de cada camada é a do bloco imitado, na mesma camada. */
    private record Tint(int camada) implements BlockTintSource {
        @Override
        public int color(BlockState feitio) {
            return -1;
        }

        @Override
        public int colorInWorld(BlockState feitio, BlockAndTintGetter level, BlockPos onde) {
            BlockState outro = drawn(level, onde, feitio);
            if (outro == null) return -1;
            List<BlockTintSource> dele = Minecraft.getInstance().getBlockColors().getTintSources(outro);
            return this.camada < dele.size() ? dele.get(this.camada).colorInWorld(outro, level, onde) : -1;
        }
    }
}
