package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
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

import java.util.EnumMap;
import java.util.Map;

/**
 * A <b>Pedra-Vidente</b>: o {@code BlockSeerStone}. Vai em qualquer face, como a vara do Fim, e olha para fora
 * dela. Usar abre a tela; agachado, inverte a detecção.
 */
public class SeerStoneBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;
    private static final Map<Direction, VoxelShape> FORMAS = new EnumMap<>(Direction.class);

    static {
        FORMAS.put(Direction.UP, Block.box(0, 0, 0, 16, 5, 16));
        FORMAS.put(Direction.DOWN, Block.box(0, 11, 0, 16, 16, 16));
        FORMAS.put(Direction.NORTH, Block.box(0, 0, 11, 16, 16, 16));
        FORMAS.put(Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 5));
        FORMAS.put(Direction.EAST, Block.box(0, 0, 0, 5, 16, 16));
        FORMAS.put(Direction.WEST, Block.box(11, 0, 0, 16, 16, 16));
    }

    public SeerStoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        return this.defaultBlockState().setValue(FACING, contexto.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return FORMAS.get(feitio.getValue(FACING));
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new SeerStoneBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) {
            return createTickerHelper(tipo, ArcanaBlocks.SEER_STONE_ENTITY, (m, o, e, pedra) -> pedra.clientTick(m));
        }
        return createTickerHelper(tipo, ArcanaBlocks.SEER_STONE_ENTITY, (m, o, e, pedra) -> pedra.serverTick((ServerLevel) m));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(onde) instanceof SeerStoneBlockEntity pedra)) return InteractionResult.PASS;
        if (!Keystones.canAccess(quem, pedra.runes(), Keystones.Access.USE, true)) return InteractionResult.CONSUME;
        if (quem.isShiftKeyDown()) {
            boolean inverte = pedra.invert();
            quem.sendOverlayMessage(Component.translatable("tc.seer_stone.invert",
                    Component.translatable(inverte ? "tc.on" : "tc.off")));
        } else {
            quem.openMenu(pedra);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean isSignalSource(BlockState feitio) {
        return true;
    }

    @Override
    protected int getSignal(BlockState feitio, BlockGetter level, BlockPos onde, Direction lado) {
        return level.getBlockEntity(onde) instanceof SeerStoneBlockEntity pedra && pedra.seeing() ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState feitio, BlockGetter level, BlockPos onde, Direction lado) {
        return this.getSignal(feitio, level, onde, lado);
    }
}
