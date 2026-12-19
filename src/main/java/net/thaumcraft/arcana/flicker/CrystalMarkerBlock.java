package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaItems;

/**
 * Um <b>Cristal Marcador</b>: o {@code BlockCrystalMarker} do Ars Magica 2.
 *
 * <p>Gruda na face de um baú. A chave de cristal o liga a um Habitat (primeiro o habitat, depois o cristal),
 * e o Flicker do Ar do habitat passa a usar o baú dele. Os de filtro abrem uma fileira de nove casas.
 * Agachado e de mão vazia, troca a prioridade.
 */
public class CrystalMarkerBlock extends BaseEntityBlock {
    /** Para que lado está o baú a que ele gruda. */
    public static final EnumProperty<Direction> ATTACHED = BlockStateProperties.FACING;

    private final CrystalMarkerType type;

    public CrystalMarkerBlock(Properties properties, CrystalMarkerType type) {
        super(properties);
        this.type = type;
        this.registerDefaultState(this.stateDefinition.any().setValue(ATTACHED, Direction.DOWN));
    }

    public CrystalMarkerType type() {
        return this.type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(ATTACHED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        return this.defaultBlockState().setValue(ATTACHED, contexto.getClickedFace().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new CrystalMarkerBlockEntity(onde, feitio);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    // ------------------------------------------------------------------ a forma

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return shape(feitio.getValue(ATTACHED), level, onde);
    }

    /**
     * Uma lasca de um décimo de bloco encostada à face do baú. Se o baú for menor que um bloco (um baú de
     * madeira tem um dezesseis avos de folga), a lasca entra na folga, como no original.
     */
    public static VoxelShape shape(Direction lado, BlockGetter level, BlockPos onde) {
        AABB caixa = attachedBounds(lado, level, onde);
        double a = 0.35, b = 0.65, c = 0.32, d = 0.68;
        return switch (lado) {
            case UP -> Shapes.box(a, 1.0 + caixa.minY - 0.1, c, b, 1.0 + caixa.minY, d);
            case DOWN -> Shapes.box(a, caixa.maxY - 1.0, c, b, caixa.maxY - 1.0 + 0.1, d);
            case SOUTH -> Shapes.box(a, c, 1.0 + caixa.minZ - 0.1, b, d, 1.0 + caixa.minZ);
            case NORTH -> Shapes.box(a, c, caixa.maxZ - 1.0, b, d, caixa.maxZ - 1.0 + 0.1);
            case EAST -> Shapes.box(1.0 + caixa.minX - 0.1, c, a, 1.0 + caixa.minX, d, b);
            case WEST -> Shapes.box(caixa.maxX - 1.0, c, a, caixa.maxX - 1.0 + 0.1, d, b);
        };
    }

    /** A caixa do bloco a que o cristal gruda, nas medidas dele mesmo: o {@code GetConnectedBoundingBox}. */
    public static AABB attachedBounds(Direction lado, BlockGetter level, BlockPos onde) {
        BlockPos dele = onde.relative(lado);
        BlockState lá = level.getBlockState(dele);
        if (lá.getBlock() instanceof CrystalMarkerBlock) return Shapes.block().bounds();
        VoxelShape forma = lá.getShape(level, dele);
        return forma.isEmpty() ? Shapes.block().bounds() : forma.bounds();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return Shapes.empty();
    }

    // ------------------------------------------------------------------ o clique

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          InteractionHand mão, BlockHitResult toque) {
        if (pilha.is(ArcanaItems.CRYSTAL_WRENCH)) return InteractionResult.PASS;
        return super.useItemOn(pilha, feitio, level, onde, quem, mão, toque);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem,
                                               BlockHitResult toque) {
        if (!(level.getBlockEntity(onde) instanceof CrystalMarkerBlockEntity marca)) return InteractionResult.PASS;
        if (quem.isShiftKeyDown()) {
            if (!level.isClientSide()) marca.cyclePriority(quem);
            return InteractionResult.SUCCESS;
        }
        if (!this.type.filtered) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            quem.openMenu(new SimpleMenuProvider((id, mochila, gente) ->
                    new ChestMenu(MenuType.GENERIC_9x1, id, mochila, marca, 1),
                    Component.translatable(this.getDescriptionId())));
        }
        return InteractionResult.SUCCESS;
    }
}
