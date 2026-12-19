package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * O <b>Atril Arcano</b>: o {@code BlockLectern}, o pódio do arquimago.
 *
 * <p>Com um livro escrito ou o Thaumonomicon na mão, usar põe o livro em cima; com o livro lá, usar o abre para
 * ler, e agachado o tira (menos no modo aventura). O atril é o que o ritual do Guardião Arcano procura.
 */
public class ArcaneLecternBlock extends BaseEntityBlock {
    /** Para onde fica quem lê: o lado baixo do tampo. */
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0);

    /** Quem abre o livro na tela: o cliente põe aqui o que fazer, e o servidor não faz nada. */
    public static Consumer<ItemStack> reader = livro -> {
    };

    public ArcaneLecternBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        return this.defaultBlockState().setValue(FACING, contexto.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new ArcaneLecternBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (!level.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.ARCANE_LECTERN_ENTITY, (m, o, f, atril) -> atril.clientTick(m));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          InteractionHand mão, BlockHitResult toque) {
        if (!(level.getBlockEntity(onde) instanceof ArcaneLecternBlockEntity atril) || atril.hasBook()
                || !ArcaneLecternBlockEntity.accepts(pilha)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            atril.setBook(pilha.copyWithCount(1));
            pilha.consume(1, quem);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (!(level.getBlockEntity(onde) instanceof ArcaneLecternBlockEntity atril) || !atril.hasBook()) return InteractionResult.PASS;
        if (quem.isShiftKeyDown()) {
            if (!level.isClientSide() && quem instanceof ServerPlayer gente && gente.gameMode() != GameType.ADVENTURE) {
                Block.popResource(level, onde.above(), atril.book());
                atril.setBook(ItemStack.EMPTY);
            }
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide()) reader.accept(atril.book());
        return InteractionResult.SUCCESS;
    }
}
