package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O <b>Baú de Pedra-Chave</b>: o {@code BlockKeystoneChest}. Duro de explodir — novecentos mil de
 * resistência, como no original —, e só abre e só quebra para quem tem a pedra.
 *
 * <p><b>Desvio declarado.</b> A tampa não se mexe: o baú é um modelo parado, e não o desenhista do baú do jogo.
 */
public class KeystoneChestBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 14, 15);

    public KeystoneChestBlock(Properties properties) {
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
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new KeystoneChestBlockEntity(onde, feitio);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(onde) instanceof KeystoneChestBlockEntity baú
                && Keystones.canAccess(quem, baú.runes(), Keystones.Access.USE, true)) {
            quem.openMenu(baú);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        if (level.getBlockEntity(onde) instanceof KeystoneChestBlockEntity baú
                && !Keystones.canAccess(quem, baú.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        if (level.getBlockEntity(onde) instanceof KeystoneChestBlockEntity baú) {
            Keystones.canAccess(quem, baú.runes(), Keystones.Access.BREAK, true);
        }
        super.attack(feitio, level, onde, quem);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, ServerLevel level, BlockPos onde, boolean moveu) {
        Containers.updateNeighboursAfterDestroy(feitio, level, onde);
    }
}
