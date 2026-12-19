package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * A <b>Pedra Eterna</b>: o {@code BlockEverstone}.
 *
 * <p>Quem a quebra (sem ser no criativo) não a leva: ela só some por um tempo e volta, e não deixa nada cair. A
 * explosão faz o mesmo. Com um bloco inteiro e opaco na mão, ela veste a cara dele, e fica com a dureza dele; a
 * Chave de Cristal tira a fachada e, sem fachada, arranca a pedra e a devolve.
 */
public class EverstoneBlock extends BaseEntityBlock {
    /** Inteira (com corpo) ou quebrada, à espera de se refazer. */
    public static final BooleanProperty SOLID = BooleanProperty.create("solid");

    public EverstoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SOLID, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(SOLID);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new EverstoneBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) {
            return createTickerHelper(tipo, ArcanaBlocks.EVERSTONE_ENTITY, (m, o, f, pedra) -> pedra.clientTick(m, o, f));
        }
        return createTickerHelper(tipo, ArcanaBlocks.EVERSTONE_ENTITY, (m, o, f, pedra) -> pedra.serverTick((ServerLevel) m, o, f));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return feitio.getValue(SOLID) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState feitio) {
        return feitio.getValue(SOLID) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState feitio) {
        return !feitio.getValue(SOLID);
    }

    /** Um bloco serve de fachada se for inteiro, opaco, sem entidade, e não for outra Pedra Eterna. */
    public static boolean canWear(BlockState fachada) {
        return fachada.isSolidRender() && !(fachada.getBlock() instanceof EntityBlock) && !(fachada.getBlock() instanceof EverstoneBlock);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          InteractionHand mão, BlockHitResult toque) {
        if (!(level.getBlockEntity(onde) instanceof EverstoneBlockEntity pedra)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (pilha.is(ArcanaItems.CRYSTAL_WRENCH)) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (pedra.facade() != null) {
                pedra.setFacade(null);
            } else {
                level.removeBlock(onde, false);
                Block.popResource(level, onde, new ItemStack(this));
            }
            return InteractionResult.SUCCESS;
        }
        if (pilha.getItem() instanceof BlockItem bloco && pedra.facade() == null) {
            BlockState fachada = bloco.getBlock().defaultBlockState();
            if (!canWear(fachada)) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) pedra.setFacade(fachada);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** Vestida, ela é tão dura quanto o que veste. */
    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        if (level.getBlockEntity(onde) instanceof EverstoneBlockEntity pedra && pedra.facade() != null) {
            return pedra.facade().getDestroyProgress(quem, level, onde);
        }
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    /** A explosão a quebra e mais nada: ela não sai do lugar nem deixa cair coisa alguma. */
    @Override
    protected void onExplosionHit(BlockState feitio, ServerLevel level, BlockPos onde, Explosion explosão,
                                  BiConsumer<ItemStack, BlockPos> caiu) {
        if (level.getBlockEntity(onde) instanceof EverstoneBlockEntity pedra) pedra.crumble();
    }

    /**
     * O {@code removedByPlayer}: quem quebra no modo de sobrevivência só a faz sumir por um tempo. Chamado pelo
     * evento de antes de quebrar; devolve se a quebra de verdade pode seguir.
     */
    public static boolean beforeBreak(Level level, Player quem, BlockPos onde, BlockState feitio) {
        if (!(feitio.getBlock() instanceof EverstoneBlock) || quem.hasInfiniteMaterials()) return true;
        if (level.getBlockEntity(onde) instanceof EverstoneBlockEntity pedra) pedra.crumble();
        return false;
    }
}
