package net.thaumcraft.arcana.tower;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** A torre posta no mundo: o desenho da {@link TowerShape}, o alicerce até o chão firme e os degraus da porta. */
public class TowerPiece extends StructurePiece {
    /** Meia largura do terreno da torre: é o que o jogo aplaina em volta dela. */
    private static final int HALF = 13;
    private static final int FOUNDATION = 28;

    /** O chão do térreo. */
    private final BlockPos origin;
    private final Direction door;
    private final boolean dark;
    private final TowerShape.Style style;

    public TowerPiece(BlockPos origin, Direction door, boolean dark, TowerShape.Style style) {
        super(Towers.PIECE, 0, new BoundingBox(origin.getX() - HALF, origin.getY() + 1, origin.getZ() - HALF,
                origin.getX() + HALF, origin.getY() + TowerShape.TOP, origin.getZ() + HALF));
        this.origin = origin;
        this.door = door;
        this.dark = dark;
        this.style = style;
    }

    public TowerPiece(CompoundTag tag) {
        super(Towers.PIECE, tag);
        this.origin = new BlockPos(tag.getIntOr("X", 0), tag.getIntOr("Y", 0), tag.getIntOr("Z", 0));
        this.door = Direction.from2DDataValue(tag.getIntOr("Door", 0));
        this.dark = tag.getBooleanOr("Dark", false);
        this.style = TowerShape.Style.valueOf(tag.getStringOr("Style", "BLUE"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("X", this.origin.getX());
        tag.putInt("Y", this.origin.getY());
        tag.putInt("Z", this.origin.getZ());
        tag.putInt("Door", this.door.get2DDataValue());
        tag.putBoolean("Dark", this.dark);
        tag.putString("Style", this.style.name());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBox, ChunkPos chunk, BlockPos reference) {
        this.build(level, chunkBox);
    }

    /** Levanta a torre inteira de uma vez, fora da geração do mundo. Devolve o Coração. */
    public static BlockPos raise(LevelAccessor level, BlockPos origin, Direction door, boolean dark, TowerShape.Style style) {
        TowerPiece piece = new TowerPiece(origin, door, dark, style);
        piece.build(level, new BoundingBox(origin.getX() - 32, level.getMinY(), origin.getZ() - 32,
                origin.getX() + 32, level.getMaxY(), origin.getZ() + 32));
        return origin.above(TowerShape.HEART);
    }

    private void build(LevelAccessor level, BoundingBox box) {
        var rotation = TowerShape.rotation(this.door);
        boolean slate = this.style == TowerShape.Style.STONE;
        BlockState stone = (slate ? Blocks.DEEPSLATE_BRICKS : Blocks.COBBLESTONE).defaultBlockState();
        BlockState stair = (slate ? Blocks.DEEPSLATE_BRICK_STAIRS : Blocks.COBBLESTONE_STAIRS).defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).rotate(rotation);
        for (var entry : TowerShape.plan(this.style, this.dark).entrySet()) {
            BlockPos local = entry.getKey();
            BlockPos at = TowerShape.at(this.origin, this.door, local.getX(), local.getY(), local.getZ());
            if (!box.isInside(at)) continue;
            BlockState state = entry.getValue();
            level.setBlock(at, state.is(net.thaumcraft.arcana.ArcanaBlocks.TOWER_HEART)
                    ? state.setValue(BlockStateProperties.HORIZONTAL_FACING, this.door) : state.rotate(rotation), Block.UPDATE_CLIENTS);
            if (local.getY() == 0) this.fillDown(level, at.below(), stone);
        }
        // os degraus da porta, que descem até encontrar o chão
        int first = slate ? 8 : 10;
        for (int step = 0; step <= 3; step++) for (int x = -1; x <= 1; x++) {
            BlockPos at = TowerShape.at(this.origin, this.door, x, -step, first + step);
            if (!box.isInside(at)) continue;
            for (int up = 1; up <= 3; up++) level.setBlock(at.above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            if (!loose(level.getBlockState(at))) continue;
            level.setBlock(at, stair, Block.UPDATE_CLIENTS);
            this.fillDown(level, at.below(), stone);
        }
    }

    private void fillDown(LevelAccessor level, BlockPos from, BlockState stone) {
        BlockPos.MutableBlockPos at = from.mutable();
        for (int i = 0; i < FOUNDATION && at.getY() > level.getMinY() && loose(level.getBlockState(at)); i++) {
            level.setBlock(at, stone, Block.UPDATE_CLIENTS);
            at.move(Direction.DOWN);
        }
    }

    private static boolean loose(BlockState state) {
        return state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty();
    }
}
