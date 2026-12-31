package net.thaumcraft.arcana.tower;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;

/**
 * <b>Uma torre por floresta mágica, do tamanho que ela for.</b>
 *
 * <p>O sorteio do jogo espalha estruturas por distância, e aí uma floresta grande teria várias e uma pequena, nenhuma.
 * Aqui a floresta inteira é percorrida pelo mapa de biomas, sem gerar terreno, e o miolo dela é escolhido: sempre o
 * mesmo, de onde quer que se comece. Uma faixa estreita no meio, como um rio, não a divide em duas.
 */
final class ForestHearts {
    /** Quantos pedaços de outro bioma, de permeio, ainda contam como a mesma floresta. */
    private static final int GAP = 3;
    /** Um teto de segurança, muito acima de qualquer floresta de verdade: uns 7 km por 7 km. */
    private static final int LIMIT = 200_000;
    private static final int CANDIDATES = 24;
    /** O bioma se lê de bem alto, para não pegar o das cavernas. */
    private static final int HIGH = QuartPos.fromBlock(200);

    private record World(BiomeSource source, long seed) {
    }

    private static final Map<World, Long2LongOpenHashMap> KNOWN = new HashMap<>();

    private ForestHearts() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            synchronized (KNOWN) {
                KNOWN.clear();
            }
        });
    }

    static boolean isHeart(GenerationContext context) {
        long here = context.chunkPos().pack();
        NoiseBiomeResolver biomes = context.biomeSource().createUncachedResolver(context.randomState());
        if (!forest(context, biomes, here)) return false;
        synchronized (KNOWN) {
            Long2LongOpenHashMap hearts = KNOWN.computeIfAbsent(new World(context.biomeSource(), context.seed()), w -> new Long2LongOpenHashMap());
            if (!hearts.containsKey(here)) {
                LongOpenHashSet whole = walk(context, biomes, here);
                long heart = choose(context, whole);
                whole.forEach((long chunk) -> hearts.put(chunk, heart));
            }
            return hearts.get(here) == here;
        }
    }

    private static boolean forest(GenerationContext context, NoiseBiomeResolver biomes, long chunk) {
        return context.validBiome().test(biomes.getNoiseBiome(QuartPos.fromSection(ChunkPos.getX(chunk)) + 2, HIGH,
                QuartPos.fromSection(ChunkPos.getZ(chunk)) + 2));
    }

    /** A floresta inteira, pedaço a pedaço, a partir de um. */
    private static LongOpenHashSet walk(GenerationContext context, NoiseBiomeResolver biomes, long start) {
        LongOpenHashSet found = new LongOpenHashSet(), looked = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        found.add(start);
        looked.add(start);
        queue.enqueue(start);
        while (!queue.isEmpty() && found.size() < LIMIT) {
            long at = queue.dequeueLong();
            for (int dx = -GAP; dx <= GAP; dx++) for (int dz = -GAP; dz <= GAP; dz++) {
                long next = ChunkPos.pack(ChunkPos.getX(at) + dx, ChunkPos.getZ(at) + dz);
                if (!looked.add(next) || !forest(context, biomes, next)) continue;
                found.add(next);
                queue.enqueue(next);
            }
        }
        return found;
    }

    /** O miolo: o mais longe da borda e, entre os iguais, o de terreno mais plano e seco. */
    private static long choose(GenerationContext context, LongOpenHashSet whole) {
        Long2IntOpenHashMap depth = new Long2IntOpenHashMap();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        long sumX = 0L, sumZ = 0L;
        for (long chunk : whole) {
            sumX += ChunkPos.getX(chunk);
            sumZ += ChunkPos.getZ(chunk);
            if (around(chunk).allMatch(whole::contains)) continue;
            depth.put(chunk, 1);
            queue.enqueue(chunk);
        }
        while (!queue.isEmpty()) {
            long at = queue.dequeueLong();
            around(at).filter(next -> whole.contains(next) && !depth.containsKey(next)).forEach(next -> {
                depth.put(next, depth.get(at) + 1);
                queue.enqueue(next);
            });
        }
        double midX = (double) sumX / whole.size(), midZ = (double) sumZ / whole.size();
        LongArrayList order = new LongArrayList(whole);
        order.sort((a, b) -> {
            int deeper = Integer.compare(depth.get(b), depth.get(a));
            if (deeper != 0) return deeper;
            int nearer = Double.compare(far(a, midX, midZ), far(b, midX, midZ));
            return nearer != 0 ? nearer : Long.compare(a, b);
        });

        long best = order.getLong(0);
        int flattest = Integer.MAX_VALUE;
        List<Long> first = order.subList(0, Math.min(CANDIDATES, order.size()));
        for (long chunk : first) {
            BlockPos at = TowerStructure.surface(context, new ChunkPos(ChunkPos.getX(chunk), ChunkPos.getZ(chunk)));
            if (!TowerStructure.validBiome(context, at)) continue;
            int relief = TowerStructure.relief(context, at);
            // com água é o último recurso, mas ainda é melhor que floresta sem torre
            int cost = relief < 0 ? 1000 : relief;
            if (cost >= flattest) continue;
            flattest = cost;
            best = chunk;
        }
        return best;
    }

    private static double far(long chunk, double x, double z) {
        double dx = ChunkPos.getX(chunk) - x, dz = ChunkPos.getZ(chunk) - z;
        return dx * dx + dz * dz;
    }

    private static LongStream around(long chunk) {
        int x = ChunkPos.getX(chunk), z = ChunkPos.getZ(chunk);
        return LongStream.of(ChunkPos.pack(x + 1, z), ChunkPos.pack(x - 1, z), ChunkPos.pack(x, z + 1), ChunkPos.pack(x, z - 1));
    }
}
