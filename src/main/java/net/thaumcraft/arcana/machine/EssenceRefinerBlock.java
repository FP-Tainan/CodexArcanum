package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;

/**
 * O <b>Refinador de Essência</b>: o {@code BlockEssenceRefiner} da 1.4.0.009.
 *
 * <p>Uma caixa de madeira com uma frente, que olha para quem a pôs, como um forno; a frente <b>acende</b>
 * enquanto ele refina. Partido, larga o que tinha dentro — <b>menos as três runas</b> da tranca, que não são
 * de quem partiu o bloco.
 */
public class EssenceRefinerBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public EssenceRefinerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    /** A frente vira para quem o põe: o {@code onBlockPlacedBy} do original. */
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
        return new EssenceRefinerBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level nível, BlockState feitio, BlockEntityType<T> tipo) {
        if (nível.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.ESSENCE_REFINER_ENTITY,
                (mundo, onde, estado, refinador) -> refinador.serverTick((net.minecraft.server.level.ServerLevel) mundo));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level nível, BlockPos onde,
                                          Player quem, InteractionHand mão, BlockHitResult toque) {
        if (pilha.is(ArcanaItems.CRYSTAL_WRENCH)) return InteractionResult.PASS;
        return super.useItemOn(pilha, feitio, nível, onde, quem, mão, toque);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level nível, BlockPos onde, Player quem, BlockHitResult toque) {
        if (nível.isClientSide()) return InteractionResult.SUCCESS;
        if (nível.getBlockEntity(onde) instanceof EssenceRefinerBlockEntity refinador
                && net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                net.thaumcraft.arcana.keystone.Keystones.runes(refinador, EssenceRefinerBlockEntity.SLOT_RUNE_FIRST),
                net.thaumcraft.arcana.keystone.Keystones.Access.USE, true)) quem.openMenu(refinador);
        return InteractionResult.CONSUME;
    }

    /** Trancado com runas, só parte quem tem a chave-mestra delas, como no {@code IKeystoneLockable} do original. */
    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, net.minecraft.world.level.BlockGetter nível, BlockPos onde) {
        if (nível.getBlockEntity(onde) instanceof EssenceRefinerBlockEntity refinador && !net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                net.thaumcraft.arcana.keystone.Keystones.runes(refinador, EssenceRefinerBlockEntity.SLOT_RUNE_FIRST),
                net.thaumcraft.arcana.keystone.Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, nível, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level nível, BlockPos onde, Player quem) {
        if (nível.getBlockEntity(onde) instanceof EssenceRefinerBlockEntity refinador) {
            net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                    net.thaumcraft.arcana.keystone.Keystones.runes(refinador, EssenceRefinerBlockEntity.SLOT_RUNE_FIRST),
                    net.thaumcraft.arcana.keystone.Keystones.Access.BREAK, true);
        }
        super.attack(feitio, nível, onde, quem);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, net.minecraft.server.level.ServerLevel nível,
                                               BlockPos onde, boolean moveu) {
        if (nível.getBlockEntity(onde) instanceof EssenceRefinerBlockEntity refinador) {
            var solta = new net.minecraft.world.SimpleContainer(EssenceRefinerBlockEntity.SLOT_RUNE_FIRST);
            for (int i = 0; i < EssenceRefinerBlockEntity.SLOT_RUNE_FIRST; i++) solta.setItem(i, refinador.getItem(i));
            net.minecraft.world.Containers.dropContents(nível, onde, solta);
        }
        super.affectNeighborsAfterRemoval(feitio, nível, onde, moveu);
    }
}
