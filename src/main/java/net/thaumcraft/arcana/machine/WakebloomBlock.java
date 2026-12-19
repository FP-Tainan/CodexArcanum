package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A <b>Wakebloom</b>: o {@code BlockWakebloom} da 1.4.0.009.
 *
 * <p>Uma flor que boia. Ela só fica em cima de <b>água parada</b> — a fonte, e não a água que corre —, e é
 * por isso que o semeador do mundo só a acha à tona dos rios, dos pântanos e das praias.
 *
 * <p>É o ingrediente das quatro receitas da <b>Essência de Água</b> no Refinador.
 */
public class WakebloomBlock extends ArcanaFlowerBlock {

    public WakebloomBlock(Properties properties) {
        super(properties);
    }

    /** Só água, e só a fonte: é o {@code material == water && meta == 0} do original. */
    @Override
    protected boolean mayPlaceOn(BlockState chão, BlockGetter nível, BlockPos onde) {
        return chão.is(Blocks.WATER) && chão.getFluidState().isSource();
    }

    @Override
    protected boolean canSurvive(BlockState feitio, LevelReader nível, BlockPos onde) {
        BlockPos baixo = onde.below();
        return this.mayPlaceOn(nível.getBlockState(baixo), nível, baixo);
    }
}
