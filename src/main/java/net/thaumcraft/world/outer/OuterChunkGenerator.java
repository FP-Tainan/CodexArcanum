package net.thaumcraft.world.outer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * O {@code ChunkProviderOuter} da 4.2.3.5: todo chunk nasce vazio, e o que houver nele vem dos recursos do bioma — que,
 * nas Terras de Fora, é só o labirinto. (O mundo plano sem camadas do jogo deixa de lado os recursos de todo bioma que
 * não seja o vazio dele, por isso este gerador.)
 */
public class OuterChunkGenerator extends ChunkGenerator {
    public static final MapCodec<OuterChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, OuterChunkGenerator::new));

    public OuterChunkGenerator(BiomeSource biomes) {
        super(biomes);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState random, StructureManager structures,
            net.minecraft.server.level.WorldGenRegion regiao, java.util.Set<net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome>> biomas) {
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    /** A altura do chão; o jogo agora a tira da coluna, e isto fica para as contas daqui. */
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return level.getMinY();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return net.thaumcraft.world.Colunas.de(level.getMinY(), new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(java.util.function.BiConsumer<String, String> info, RandomState random, BlockPos pos,
            net.minecraft.world.level.levelgen.densityfunction.SamplerContext amostra) {
    }
}
