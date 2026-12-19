package net.thaumcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.machine.ArcanaFlowerBlock;

/**
 * As flores do Ars Magica 2: o {@code generateFlowers} e o {@code AM2FlowerGen} da 1.4.0.009.
 *
 * <p>Uma tentativa por flor e por pedaço de mundo, e cada tentativa é uma <b>moita de oito</b>: sorteia-se
 * um ponto no pedaço, a uma altura qualquer entre zero e 128, e dali tentam-se oito lugares espalhados
 * oito casas para os lados e quatro para cima e para baixo. Onde houver ar e chão que sirva, nasce uma.
 *
 * <p>É por isso que estas flores aparecem em <b>grupos pequenos</b> e em qualquer altura — numa caverna,
 * numa encosta, no meio de um campo. O original nunca as leva à superfície de propósito.
 *
 * <p>São quatro, na ordem do original: a <b>Cerublossom</b>, a <b>Nova do Deserto</b> e a <b>Raiz de
 * Tarma</b> em todo pedaço de mundo, e a <b>Wakebloom</b> só nos biomas de água rasa — praia, pântano,
 * selva, planície, rio e mar —, sete vezes em dez, e nunca no gelo nem no mar comum. A quinta flor, a
 * <b>Aum</b>, não nasce aqui: ela vem com a madeira-de-bruxa, à volta de cada árvore grande.
 */
public class ArcanaFlowersFeature implements Feature {

    private final com.mojang.serialization.MapCodec<? extends Feature> codec = com.mojang.serialization.MapCodec.unit(this);

    @Override
    public com.mojang.serialization.MapCodec<? extends Feature> codec() {
        return codec;
    }
    /** Quantos lugares cada moita tenta. */
    public static final int TRIES = 8;
    /** O quanto a moita se espalha para os lados e para cima. */
    public static final int SPREAD_XZ = 8;
    public static final int SPREAD_Y = 4;
    /** Até que altura o original sorteia o ponto de partida. */
    public static final int MAX_Y = 128;
    /** Sete vezes em dez a Wakebloom tenta, onde o bioma deixa. */
    public static final int WAKEBLOOM_CHANCE = 7;

    /** Onde a Wakebloom nasce: o {@code BEACH}, {@code SWAMP}, {@code JUNGLE}, {@code PLAINS} e {@code WATER} do original. */
    public static final TagKey<Biome> HAS_WAKEBLOOM = TagKey.create(Registries.BIOME, Thaumcraft.id("has_wakebloom"));

    public ArcanaFlowersFeature() {
    }

    @Override
    public boolean place(net.minecraft.world.level.WorldGenLevel level, net.minecraft.world.level.chunk.ChunkGenerator generator, RandomSource random, BlockPos origin) {
        moita(level, random, origin, ArcanaBlocks.CERUBLOSSOM);
        moita(level, random, origin, ArcanaBlocks.DESERT_NOVA);
        moita(level, random, origin, ArcanaBlocks.TARMA_ROOT);
        BlockPos canto = new BlockPos(origin.getX() & ~15, generator.getSeaLevel(), origin.getZ() & ~15);
        if (level.getBiome(canto).is(HAS_WAKEBLOOM) && random.nextInt(10) < WAKEBLOOM_CHANCE) {
            moita(level, random, origin, ArcanaBlocks.WAKEBLOOM);
        }
        return true;
    }

    /** Uma moita sorteada dentro do pedaço de mundo. */
    private static void moita(LevelAccessor level, RandomSource sorte, BlockPos origem, Block qual) {
        int x = (origem.getX() & ~15) + sorte.nextInt(16) + 8;
        int y = sorte.nextInt(MAX_Y);
        int z = (origem.getZ() & ~15) + sorte.nextInt(16) + 8;
        clump(level, sorte, new BlockPos(x, y, z), qual);
    }

    /**
     * O {@code AM2FlowerGen.generate}: oito tentativas à volta de um ponto dado.
     *
     * <p>É também o que a madeira-de-bruxa chama ao nascer, para pôr Aum à volta do tronco.
     */
    public static void clump(LevelAccessor level, RandomSource sorte, BlockPos centro, Block qual) {
        BlockState flor = qual.defaultBlockState();
        for (int volta = 0; volta < TRIES; volta++) {
            BlockPos onde = new BlockPos(
                    centro.getX() + sorte.nextInt(SPREAD_XZ) - sorte.nextInt(SPREAD_XZ),
                    centro.getY() + sorte.nextInt(SPREAD_Y) - sorte.nextInt(SPREAD_Y),
                    centro.getZ() + sorte.nextInt(SPREAD_XZ) - sorte.nextInt(SPREAD_XZ));
            if (level.isOutsideBuildHeight(onde)) continue;
            if (!level.getBlockState(onde).isAir()) continue;
            boolean serve = qual instanceof ArcanaFlowerBlock arcana ? arcana.growsAt(level, onde) : flor.canSurvive(level, onde);
            if (!serve) continue;
            level.setBlock(onde, flor, 2);
        }
    }
}
