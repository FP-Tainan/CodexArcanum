package net.thaumcraft.arcana.tower;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jspecify.annotations.Nullable;

/**
 * O <b>Coração da Torre</b>, no quarto do mago: é dele que saem a barreira e os fogos-fátuos.
 *
 * <p>Enquanto a defesa está de pé ele não se quebra. Vencida ela, quem o quebrar fica com a torre: sem Coração não
 * volta defesa nem mago.
 */
public class TowerHeartBlock extends BaseEntityBlock {
    /** Para onde dá a porta da torre. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Se quem mora ali é um Mago das Trevas. */
    public static final BooleanProperty DARK = BooleanProperty.create("dark");
    public static final EnumProperty<TowerShape.Style> STYLE = EnumProperty.create("style", TowerShape.Style.class);

    public TowerHeartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(DARK, false).setValue(STYLE, TowerShape.Style.BLUE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DARK, STYLE);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TowerHeartBlockEntity heart && !heart.open()) return 0.0f;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TowerHeartBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ArcanaBlocks.TOWER_HEART_ENTITY, (l, pos, s, heart) -> heart.tick((ServerLevel) l));
    }
}
