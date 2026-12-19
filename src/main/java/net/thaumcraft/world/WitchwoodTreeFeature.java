package net.thaumcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.thaumcraft.arcana.ArcanaBlocks;

/**
 * A madeira-de-bruxa no mundo: as duas maneiras que o original tem de a pôr lá.
 *
 * <p><b>A solitária</b> é o {@code generateTree} do {@code AM2WorldDecorator}: uma árvore <b>grande</b> em
 * cada trinta e cinco pedaços de mundo, em qualquer bioma onde haja relva ou terra, e com <b>Aum</b> à volta
 * do tronco quando ela nasce.
 *
 * <p><b>A da floresta</b> é o {@code func_150567_a} do {@code BiomeWitchwoodForest}: dez árvores por pedaço
 * — onze, uma vez em dez, que é o que o decorador do jogo de 2014 fazia —, e cada uma é grande uma vez em
 * dez e pequena nas outras nove. Estas não trazem Aum.
 */
public class WitchwoodTreeFeature implements Feature {
    private final com.mojang.serialization.MapCodec<? extends Feature> codec = com.mojang.serialization.MapCodec.unit(this);
    /** Se é a da floresta, ou a solitária. */
    private final boolean forest;

    public WitchwoodTreeFeature(boolean forest) {
        this.forest = forest;
    }

    @Override
    public com.mojang.serialization.MapCodec<? extends Feature> codec() {
        return this.codec;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (this.forest) {
            return random.nextInt(10) == 0 ? WitchwoodTrees.huge(level, random, origin)
                    : WitchwoodTrees.small(level, random, origin);
        }
        if (!WitchwoodTrees.huge(level, random, origin)) return false;
        ArcanaFlowersFeature.clump(level, random, origin, ArcanaBlocks.AUM);
        return true;
    }
}
