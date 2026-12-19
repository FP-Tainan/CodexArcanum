package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.keystone.Keystones;

/**
 * A <b>Bancada do Mago</b>: o {@code BlockMagiciansWorkbench}. Abre para quem tem a pedra-chave da fechadura;
 * com a melhoria de criação na mão, come a melhoria em vez de abrir.
 */
public class MagiciansWorkbenchBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public MagiciansWorkbenchBlock(Properties properties) {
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
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new MagiciansWorkbenchBlockEntity(onde, feitio);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          InteractionHand mão, BlockHitResult toque) {
        if (!pilha.is(ArcanaItems.WORKBENCH_UPGRADE)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level.getBlockEntity(onde) instanceof MagiciansWorkbenchBlockEntity bancada)) return InteractionResult.PASS;
        if (bancada.upgraded()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!Keystones.canAccess(quem, bancada.runes(), Keystones.Access.USE, true)) return InteractionResult.CONSUME;
        bancada.upgrade();
        pilha.consume(1, quem);
        return InteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(onde) instanceof MagiciansWorkbenchBlockEntity bancada
                && Keystones.canAccess(quem, bancada.runes(), Keystones.Access.USE, true)) {
            quem.openMenu(bancada);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        if (level.getBlockEntity(onde) instanceof MagiciansWorkbenchBlockEntity bancada
                && !Keystones.canAccess(quem, bancada.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        if (level.getBlockEntity(onde) instanceof MagiciansWorkbenchBlockEntity bancada) {
            Keystones.canAccess(quem, bancada.runes(), Keystones.Access.BREAK, true);
        }
        super.attack(feitio, level, onde, quem);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, ServerLevel level, BlockPos onde, boolean moveu) {
        net.minecraft.world.Containers.updateNeighboursAfterDestroy(feitio, level, onde);
    }
}
