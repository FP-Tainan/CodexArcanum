package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaFluids;
import net.thaumcraft.world.ArcanaFlowersFeature;
import net.thaumcraft.world.WitchwoodTrees;

/**
 * A <b>Muda de Madeira-de-Bruxa</b>: o {@code WitchwoodSapling} da 1.4.0.009.
 *
 * <p>Ela <b>não cresce sozinha</b>. O que a faz crescer é o <b>Etherium Líquido</b>: a cada batida do
 * acaso, uma vez em sete, ela conta as <b>fontes</b> de Etherium Líquido nas nove casas da camada debaixo
 * dela — à volta do torrão em que está plantada — e soma esse número ao que já juntou. Quando passa de
 * <b>quinze</b>, vira árvore.
 *
 * <p>Sem Etherium por perto ela soma zero, para sempre. Com uma fonte só leva umas dezesseis batidas que
 * pegam; com oito à volta, duas bastam. Farinha de osso não serve: no original ela é uma flor, e as flores
 * de 2014 não aceitavam farinha.
 *
 * <p>A árvore que ela faz é sempre a <b>grande</b>, e com ela nascem <b>Aum</b> à volta, como no mundo.
 * Se a grande não couber, a muda volta ao lugar já cheia, e a próxima batida que pegar tenta outra vez.
 */
public class WitchwoodSaplingBlock extends VegetationBlock {
    /** O que ela já juntou: o metadado do original, de zero a quinze. */
    public static final IntegerProperty GROWTH = IntegerProperty.create("growth", 0, 15);
    /** Uma vez em sete o acaso mexe com ela. */
    public static final int CHANCE = 7;
    /** E passa de quinze, cresce. */
    public static final int MATURE = 15;

    public WitchwoodSaplingBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(GROWTH, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GROWTH);
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext contexto) {
        return ArcanaFlowerBlock.SHAPE;
    }

    @Override
    protected void randomTick(BlockState feitio, ServerLevel nível, BlockPos onde, RandomSource sorte) {
        if (sorte.nextInt(CHANCE) != 0) return;
        this.advance(nível, onde, feitio, sorte);
    }

    /** O {@code updateOrGrowTree}: soma as poças e, se passou de quinze, faz a árvore. */
    public void advance(ServerLevel nível, BlockPos onde, BlockState feitio, RandomSource sorte) {
        int juntou = feitio.getValue(GROWTH) + pools(nível, onde);
        if (juntou > MATURE) this.grow(nível, onde, feitio, sorte);
        else nível.setBlock(onde, feitio.setValue(GROWTH, juntou), Block.UPDATE_CLIENTS);
    }

    /** Quantas fontes de Etherium Líquido há nas nove casas debaixo dela. */
    public static int pools(LevelReader nível, BlockPos onde) {
        int quantas = 0;
        for (int i = -1; i <= 1; i++) {
            for (int k = -1; k <= 1; k++) {
                FluidState aí = nível.getFluidState(onde.offset(i, -1, k));
                if (aí.getType() == ArcanaFluids.LIQUID_ETHERIUM && aí.isSource()) quantas++;
            }
        }
        return quantas;
    }

    /** Tira a muda e tenta a árvore grande; se não couber, devolve-a cheia. */
    public boolean grow(ServerLevel nível, BlockPos onde, BlockState feitio, RandomSource sorte) {
        nível.setBlock(onde, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_INVISIBLE);
        if (!WitchwoodTrees.huge(nível, sorte, onde)) {
            nível.setBlock(onde, feitio.setValue(GROWTH, MATURE), Block.UPDATE_CLIENTS);
            return false;
        }
        ArcanaFlowersFeature.clump(nível, sorte, onde, ArcanaBlocks.AUM);
        return true;
    }
}
