package net.thaumcraft.arcana.tower;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * A <b>Torre de Mago</b>. O que muda de uma para outra é o {@link Site}: no pico de uma montanha, no meio de uma
 * floresta fechada, numa planície vazia ou, uma só por floresta, no miolo da Floresta Mágica.
 */
public class TowerStructure extends Structure {
    public enum Site implements StringRepresentable {
        MOUNTAIN("mountain"), FOREST("forest"), PLAINS("plains"), FOREST_HEART("forest_heart");

        public static final Codec<Site> CODEC = StringRepresentable.fromEnum(Site::values);
        private final String name;

        Site(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final MapCodec<TowerStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Site.CODEC.fieldOf("site").forGetter(structure -> structure.site)
    ).apply(instance, TowerStructure::new));

    /** O quanto a montanha tem de cair em volta para o ponto valer como pico. */
    private static final int SUMMIT_DROP = 6;
    private static final int SUMMIT_REACH = 40;

    private final Site site;

    public TowerStructure(StructureSettings settings, Site site) {
        super(settings);
        this.site = site;
    }

    public Site site() {
        return this.site;
    }

    @Override
    public StructureType<?> type() {
        return Towers.STRUCTURE;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos ground = switch (this.site) {
            case MOUNTAIN -> summit(context);
            case FOREST -> level(context, 6);
            case PLAINS -> level(context, 3);
            case FOREST_HEART -> ForestHearts.isHeart(context) ? surface(context, context.chunkPos()) : null;
        };
        if (ground == null) return Optional.empty();
        StructurePiecesBuilder pieces = new StructurePiecesBuilder();
        TowerShape.Style style = switch (this.site) {
            case MOUNTAIN -> TowerShape.Style.STONE;
            case FOREST_HEART -> TowerShape.Style.VIOLET;
            case FOREST, PLAINS -> TowerShape.Style.BLUE;
        };
        Direction door = Direction.from2DDataValue(context.random().nextInt(4));
        pieces.addPiece(new TowerPiece(ground.below(), door, context.random().nextBoolean(), style));
        return Optional.of(new GenerationStub(ground, Either.right(pieces)));
    }

    static int height(GenerationContext context, int x, int z, Heightmap.Types type) {
        return context.chunkGenerator().getFirstFreeHeight(x, z, type, context.heightAccessor(), context.randomState());
    }

    static BlockPos surface(GenerationContext context, ChunkPos chunk) {
        int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
        return new BlockPos(x, height(context, x, z, Heightmap.Types.WORLD_SURFACE_WG), z);
    }

    static boolean validBiome(GenerationContext context, BlockPos at) {
        return context.validBiome().test(context.noiseBiomeResolver().getNoiseBiome(QuartPos.fromBlock(at.getX()),
                QuartPos.fromBlock(at.getY()), QuartPos.fromBlock(at.getZ())));
    }

    /** O desnível do terreno da torre, ou −1 se há água nele. */
    static int relief(GenerationContext context, BlockPos at) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int dx = -8; dx <= 8; dx += 8) for (int dz = -8; dz <= 8; dz += 8) {
            int top = height(context, at.getX() + dx, at.getZ() + dz, Heightmap.Types.WORLD_SURFACE_WG);
            if (top != height(context, at.getX() + dx, at.getZ() + dz, Heightmap.Types.OCEAN_FLOOR_WG)) return -1;
            low = Math.min(low, top);
            high = Math.max(high, top);
        }
        return high - low;
    }

    private static @Nullable BlockPos level(GenerationContext context, int tolerance) {
        BlockPos at = surface(context, context.chunkPos());
        if (!validBiome(context, at)) return null;
        int relief = relief(context, at);
        return relief >= 0 && relief <= tolerance ? at : null;
    }

    /** O ponto mais alto por perto, e só se o terreno cai para quase todos os lados. */
    private static @Nullable BlockPos summit(GenerationContext context) {
        BlockPos middle = surface(context, context.chunkPos());
        if (!validBiome(context, middle)) return null;
        BlockPos best = middle;
        for (int step = 8; step >= 2; step /= 2) {
            BlockPos from = best;
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                int x = from.getX() + dx * step, z = from.getZ() + dz * step;
                int y = height(context, x, z, Heightmap.Types.WORLD_SURFACE_WG);
                if (y > best.getY()) best = new BlockPos(x, y, z);
            }
        }
        int falls = 0;
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI / 4.0 * i;
            int x = best.getX() + (int) Math.round(Math.cos(angle) * SUMMIT_REACH), z = best.getZ() + (int) Math.round(Math.sin(angle) * SUMMIT_REACH);
            if (best.getY() - height(context, x, z, Heightmap.Types.WORLD_SURFACE_WG) >= SUMMIT_DROP) falls++;
        }
        // a ponta de um pico agudo não segura a torre: ela se assenta um pouco abaixo, sobre o alicerce
        int relief = relief(context, best);
        if (falls < 7 || relief < 0 || relief > 22 || !validBiome(context, best)) return null;
        return best.below(Math.min(3, relief / 4));
    }
}
