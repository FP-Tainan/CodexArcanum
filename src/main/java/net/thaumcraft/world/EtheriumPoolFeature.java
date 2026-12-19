package net.thaumcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.thaumcraft.arcana.ArcanaBlocks;

/**
 * As <b>poças de Etherium Líquido</b>: o {@code AM2PoolGen} da 1.4.0.009.
 *
 * <p>Uma em cada vinte e cinco pedaços de mundo: <b>quatro fontes</b> num quadrado de dois por dois,
 * cavadas no chão, rente à relva. É a poça que a muda de madeira-de-bruxa quer ao pé de si, e a que o balde
 * vai buscar.
 *
 * <p>O lugar tem de servir: o quadrado de quatro por quatro à volta tem de ser do chão do bioma — relva,
 * terra ou areia — com pedra maciça por baixo, e nada que tape a poça por cima. Não nasce no mar, nos rios,
 * nem nos campos de cogumelos.
 *
 * <p><b>Desvio declarado:</b> o original pergunta ao bioma qual é o bloco de cima e o de enchimento dele;
 * os biomas de hoje não têm isso, e a pergunta virou "é terra ou areia?".
 */
public class EtheriumPoolFeature implements Feature {
    private final com.mojang.serialization.MapCodec<? extends Feature> codec = com.mojang.serialization.MapCodec.unit(this);

    @Override
    public com.mojang.serialization.MapCodec<? extends Feature> codec() {
        return this.codec;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        return pool(level, origin);
    }

    /** O {@code generate}: acha o chão, vê se serve e cava a poça. */
    public static boolean pool(LevelAccessor nível, BlockPos origem) {
        int x = origem.getX(), z = origem.getZ();
        int y = ground(nível, x, origem.getY(), z);
        if (y == Integer.MIN_VALUE || !fits(nível, x, y, z)) return false;
        BlockState etherium = ArcanaBlocks.LIQUID_ETHERIUM.defaultBlockState();
        for (int[] casa : new int[][]{{0, 0}, {-1, 0}, {0, -1}, {-1, -1}}) {
            nível.setBlock(new BlockPos(x + casa[0], y, z + casa[1]), etherium, Block.UPDATE_CLIENTS);
            nível.setBlock(new BlockPos(x + casa[0], y + 1, z + casa[1]), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        return true;
    }

    /** O {@code correctYCoord}: desce pelo ar até ao chão e sobe enquanto houver alguma coisa por cima. */
    private static int ground(LevelAccessor nível, int x, int y, int z) {
        while (y > nível.getMinY() && nível.isEmptyBlock(new BlockPos(x, y, z))) y--;
        if (y <= nível.getMinY()) return Integer.MIN_VALUE;
        while (y < nível.getMaxY() && !nível.isEmptyBlock(new BlockPos(x, y + 1, z))) y++;
        return y > nível.getMaxY() ? Integer.MIN_VALUE : y;
    }

    /** O {@code validPoolLocation}. */
    private static boolean fits(LevelAccessor nível, int x, int y, int z) {
        BlockState acima = nível.getBlockState(new BlockPos(x, y + 1, z));
        if (acima.isSolid()) return false;
        for (int i = -2; i < 2; i++) {
            for (int k = -2; k < 2; k++) {
                if (!nível.getBlockState(new BlockPos(x + i, y - 1, z + k)).isSolidRender()) return false;
                BlockState aí = nível.getBlockState(new BlockPos(x + i, y, z + k));
                if (!aí.is(BlockTags.DIRT) && !aí.is(BlockTags.SAND)) return false;
            }
        }
        return true;
    }
}
