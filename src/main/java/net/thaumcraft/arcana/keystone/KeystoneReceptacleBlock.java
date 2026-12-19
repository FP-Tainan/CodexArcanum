package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Receptáculo de Pedra-Chave</b>: o {@code BlockKeystoneReceptacle}. Ver o
 * {@link KeystoneReceptacleBlockEntity}.
 *
 * <p>Usar acende o portal (com a chave da pedra na mão) ou o apaga; agachado, abre a fechadura. Não quebra
 * enquanto tiver runas: é preciso tirá-las antes.
 */
public class KeystoneReceptacleBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public KeystoneReceptacleBlock(Properties properties) {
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
        return new KeystoneReceptacleBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.KEYSTONE_RECEPTACLE_ENTITY,
                (m, o, e, portal) -> portal.serverTick((ServerLevel) m));
    }

    @Override
    protected void onPlace(BlockState feitio, Level level, BlockPos onde, BlockState antes, boolean pistão) {
        super.onPlace(feitio, level, onde, antes, pistão);
        if (level instanceof ServerLevel servidor && !antes.is(this)) KeystoneReceptacleBlockEntity.force(servidor, onde);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(onde) instanceof KeystoneReceptacleBlockEntity portal)) return InteractionResult.PASS;
        if (quem.isShiftKeyDown()) {
            if (Keystones.canAccess(quem, portal.runes(), Keystones.Access.USE, true)) quem.openMenu(portal);
        } else if (portal.canActivate()) {
            ItemStack mão = quem.getMainHandItem();
            portal.setActive(mão.is(ArcanaItems.KEYSTONE) ? Keystones.keyOf(mão) : 0L);
        } else if (portal.isActive()) {
            portal.deactivate();
        }
        return InteractionResult.CONSUME;
    }

    /** A pedra na mão também acende: o uso com item cai no uso sem item. */
    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          net.minecraft.world.InteractionHand mão, BlockHitResult toque) {
        if (pilha.is(ArcanaItems.KEYSTONE)) return this.useWithoutItem(feitio, level, onde, quem, toque);
        return super.useItemOn(pilha, feitio, level, onde, quem, mão, toque);
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        if (level.getBlockEntity(onde) instanceof KeystoneReceptacleBlockEntity portal && Keystones.key(portal.runes()) != 0L) {
            return 0.0f;
        }
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        if (!level.isClientSide() && level.getBlockEntity(onde) instanceof KeystoneReceptacleBlockEntity portal
                && Keystones.key(portal.runes()) != 0L) {
            quem.sendSystemMessage(Component.translatable("tc.keystone.clear_key"));
        }
        super.attack(feitio, level, onde, quem);
    }
}
