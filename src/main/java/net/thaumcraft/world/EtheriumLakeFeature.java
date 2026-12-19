package net.thaumcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.thaumcraft.arcana.ArcanaBlocks;

/**
 * Os <b>lagos de Etherium Líquido</b>: o {@code WorldGenEssenceLakes} da 1.4.0.009.
 *
 * <p>É o lago do jogo de 2014 — quatro a sete bolhas sobrepostas num cubo de dezesseis por oito —, cheio
 * de Etherium até meio e com ar por cima. O original tenta um em cada <b>quatro</b> pedaços de mundo das
 * florestas e dos biomas mágicos, a uma altura sorteada entre zero e 128: a maioria cai debaixo da terra,
 * e muitos não cabem — o lago desiste se a borda de baixo não for maciça ou se a de cima tocar em água.
 *
 * <p>Ao contrário do lago do jogo, ele não muda a pedra da borda nem a relva à volta: é o que o original faz.
 */
public class EtheriumLakeFeature implements Feature {
    private final com.mojang.serialization.MapCodec<? extends Feature> codec = com.mojang.serialization.MapCodec.unit(this);

    @Override
    public com.mojang.serialization.MapCodec<? extends Feature> codec() {
        return this.codec;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        int x = origin.getX() - 8;
        int y = origin.getY();
        int z = origin.getZ() - 8;
        while (y > level.getMinY() + 5 && level.isEmptyBlock(new BlockPos(x, y, z))) y--;
        if (y <= level.getMinY() + 4) return false;
        y -= 4;

        boolean[] forma = new boolean[2048];
        int bolhas = random.nextInt(4) + 4;
        for (int b = 0; b < bolhas; b++) {
            double lx = random.nextDouble() * 6.0 + 3.0;
            double ly = random.nextDouble() * 4.0 + 2.0;
            double lz = random.nextDouble() * 6.0 + 3.0;
            double cx = random.nextDouble() * (16.0 - lx - 2.0) + 1.0 + lx / 2.0;
            double cy = random.nextDouble() * (8.0 - ly - 4.0) + 2.0 + ly / 2.0;
            double cz = random.nextDouble() * (16.0 - lz - 2.0) + 1.0 + lz / 2.0;
            for (int i = 1; i < 15; i++) {
                for (int k = 1; k < 15; k++) {
                    for (int j = 1; j < 7; j++) {
                        double dx = (i - cx) / (lx / 2.0);
                        double dy = (j - cy) / (ly / 2.0);
                        double dz = (k - cz) / (lz / 2.0);
                        if (dx * dx + dy * dy + dz * dz < 1.0) forma[(i * 16 + k) * 8 + j] = true;
                    }
                }
            }
        }

        BlockState etherium = ArcanaBlocks.LIQUID_ETHERIUM.defaultBlockState();
        for (int i = 0; i < 16; i++) {
            for (int k = 0; k < 16; k++) {
                for (int j = 0; j < 8; j++) {
                    boolean borda = !forma[(i * 16 + k) * 8 + j]
                            && (i < 15 && forma[((i + 1) * 16 + k) * 8 + j]
                            || i > 0 && forma[((i - 1) * 16 + k) * 8 + j]
                            || k < 15 && forma[(i * 16 + k + 1) * 8 + j]
                            || k > 0 && forma[(i * 16 + (k - 1)) * 8 + j]
                            || j < 7 && forma[(i * 16 + k) * 8 + j + 1]
                            || j > 0 && forma[(i * 16 + k) * 8 + (j - 1)]);
                    if (!borda) continue;
                    BlockState aí = level.getBlockState(new BlockPos(x + i, y + j, z + k));
                    if (j >= 4 && !aí.getFluidState().isEmpty()) return false;
                    if (j < 4 && !aí.isSolid() && !aí.is(ArcanaBlocks.LIQUID_ETHERIUM)) return false;
                }
            }
        }

        for (int i = 0; i < 16; i++) {
            for (int k = 0; k < 16; k++) {
                for (int j = 0; j < 8; j++) {
                    if (!forma[(i * 16 + k) * 8 + j]) continue;
                    level.setBlock(new BlockPos(x + i, y + j, z + k),
                            j >= 4 ? Blocks.AIR.defaultBlockState() : etherium, Block.UPDATE_CLIENTS);
                }
            }
        }
        return true;
    }
}
