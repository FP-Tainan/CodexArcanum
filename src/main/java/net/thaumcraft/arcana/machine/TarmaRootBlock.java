package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A <b>Raiz de Tarma</b>: o {@code BlockTarmaRoot} da 1.4.0.009.
 *
 * <p>Uma planta de caverna. Ela fica em <b>pedra</b> — a pedra, o pedregulho e tudo o que o dicionário de
 * minérios chamava de pedra —, e só <b>nasce no escuro</b>: o semeador do original pede luz menor que quatro.
 *
 * <p>É o ingrediente das duas receitas da <b>Essência de Ar</b> no Refinador.
 *
 * <p><b>Desvio declarado:</b> o semeador de hoje corre antes de a luz do mundo ser calculada, e não há luz
 * nenhuma para perguntar. O escuro vira "<b>debaixo de alguma coisa</b>": a raiz nasce onde há bloco por
 * cima, que é o que uma caverna é.
 */
public class TarmaRootBlock extends ArcanaFlowerBlock {
    /** O que o dicionário de minérios de 2014 chamava de pedra e de pedregulho. */
    private static final TagKey<Block> STONES = TagKey.create(net.minecraft.core.registries.Registries.BLOCK, 
            net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "stones"));
    private static final TagKey<Block> COBBLESTONES = TagKey.create(net.minecraft.core.registries.Registries.BLOCK, 
            net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "cobblestones"));

    public TarmaRootBlock(Properties properties) {
        super(properties);
    }

    /** Pedra ou pedregulho, com a face de cima inteira: o {@code EnumPlantType.Cave} do Forge. */
    @Override
    protected boolean mayPlaceOn(BlockState chão, BlockGetter nível, BlockPos onde) {
        boolean pedra = chão.is(Blocks.STONE) || chão.is(Blocks.COBBLESTONE) || chão.is(STONES) || chão.is(COBBLESTONES);
        return pedra && chão.isFaceSturdy(nível, onde, Direction.UP);
    }

    @Override
    protected boolean canSurvive(BlockState feitio, LevelReader nível, BlockPos onde) {
        BlockPos baixo = onde.below();
        return this.mayPlaceOn(nível.getBlockState(baixo), nível, baixo);
    }

    /** E só nasce no escuro, que aqui é ter alguma coisa por cima. */
    @Override
    public boolean growsAt(LevelReader nível, BlockPos onde) {
        return super.growsAt(nível, onde)
                && onde.getY() < nível.getHeight(Heightmap.Types.WORLD_SURFACE, onde.getX(), onde.getZ()) - 1;
    }
}
