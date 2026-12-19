package net.thaumcraft.arcana.machine;

import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;

/**
 * O <b>Calefator</b>: o {@code BlockCalefactor} da 1.4.0.009.
 *
 * <p>Um braseiro de pedra sobre quatro pés, com um cristal a girar no meio. Pendura-se na face em que foi
 * posto, como o Conduto.
 *
 * <p><b>A tranca de chave-mestra</b>: como no original, que o faz {@code IKeystoneLockable}, três runas no alto
 * da tela trancam o abrir e o partir; sem runas, qualquer um o abre.
 */
public class CalefactorBlock extends BaseEntityBlock {

    /** A face em que ele está colado. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    public CalefactorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        return this.defaultBlockState().setValue(FACING, contexto.getClickedFace());
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new CalefactorBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level nível, BlockState feitio, BlockEntityType<T> tipo) {
        if (nível.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.CALEFACTOR_ENTITY,
                (mundo, onde, estado, calefator) -> calefator.serverTick((net.minecraft.server.level.ServerLevel) mundo));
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
        if (nível.getBlockEntity(onde) instanceof CalefactorBlockEntity calefator
                && net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                net.thaumcraft.arcana.keystone.Keystones.runes(calefator, CalefactorBlockEntity.SLOT_RUNE_FIRST),
                net.thaumcraft.arcana.keystone.Keystones.Access.USE, true)) quem.openMenu(calefator);
        return InteractionResult.CONSUME;
    }

    /** Trancado com runas, só parte quem tem a chave-mestra delas, como no {@code IKeystoneLockable} do original. */
    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, net.minecraft.world.level.BlockGetter nível, BlockPos onde) {
        if (nível.getBlockEntity(onde) instanceof CalefactorBlockEntity calefator && !net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                net.thaumcraft.arcana.keystone.Keystones.runes(calefator, CalefactorBlockEntity.SLOT_RUNE_FIRST),
                net.thaumcraft.arcana.keystone.Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, nível, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level nível, BlockPos onde, Player quem) {
        if (nível.getBlockEntity(onde) instanceof CalefactorBlockEntity calefator) {
            net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                    net.thaumcraft.arcana.keystone.Keystones.runes(calefator, CalefactorBlockEntity.SLOT_RUNE_FIRST),
                    net.thaumcraft.arcana.keystone.Keystones.Access.BREAK, true);
        }
        super.attack(feitio, nível, onde, quem);
    }

    /**
     * Partido, larga o que tinha dentro — <b>menos as três runas</b>.
     *
     * <p>É o {@code breakBlock} do original, que percorre as casas até ao tamanho <b>menos três</b>: as
     * runas da tranca não são coisa de quem partiu o bloco.
     */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, net.minecraft.server.level.ServerLevel nível,
                                               BlockPos onde, boolean moveu) {
        if (nível.getBlockEntity(onde) instanceof CalefactorBlockEntity calefator) {
            var solta = new net.minecraft.world.SimpleContainer(CalefactorBlockEntity.SLOT_RUNE_FIRST);
            for (int i = 0; i < CalefactorBlockEntity.SLOT_RUNE_FIRST; i++) solta.setItem(i, calefator.getItem(i));
            net.minecraft.world.Containers.dropContents(nível, onde, solta);
        }
        super.affectNeighborsAfterRemoval(feitio, nível, onde, moveu);
    }
}
