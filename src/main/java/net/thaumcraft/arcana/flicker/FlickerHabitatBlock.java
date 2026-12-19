package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

/**
 * O bloco do <b>Habitat de Flicker</b>: o {@code BlockFlickerHabitat} do Ars Magica 2.
 *
 * <p>Posto encostado a um habitat principal, vira reforço dele. Encostado a dois principais, ou a um reforço,
 * não para em pé: quebra. Quebrando o principal, os reforços dele quebram junto.
 *
 * <p>No original abria uma tela de uma casa só. Aqui se põe a coisa clicando com ela na mão e se tira com
 * a mão vazia.
 */
public class FlickerHabitatBlock extends BaseEntityBlock {    private static final VoxelShape FORMA = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public FlickerHabitatBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new FlickerHabitatBlockEntity(onde, feitio);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return FORMA;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio,
                                                                           BlockEntityType<T> tipo) {
        if (level.isClientSide()) {
            return createTickerHelper(tipo, ArcanaBlocks.FLICKER_HABITAT_ENTITY, (m, o, e, casa) -> casa.clientTick());
        }
        return createTickerHelper(tipo, ArcanaBlocks.FLICKER_HABITAT_ENTITY,
                (m, o, e, casa) -> casa.serverTick((ServerLevel) m));
    }

    // ------------------------------------------------------------------ principal ou reforço

    @Override
    public void setPlacedBy(Level level, BlockPos onde, BlockState feitio, @Nullable LivingEntity quem, ItemStack pilha) {
        super.setPlacedBy(level, onde, feitio, quem, pilha);
        if (level instanceof ServerLevel servidor) decide(servidor, onde);
    }

    /** Conta os habitats encostados e decide o que este é, como o {@code setBlockMode} do original. */
    public static void decide(ServerLevel level, BlockPos onde) {
        if (!(level.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity casa)) return;
        Direction principal = null;
        for (Direction lado : Direction.values()) {
            if (!(level.getBlockEntity(onde.relative(lado)) instanceof FlickerHabitatBlockEntity outra)) continue;
            if (outra.isUpgrade() || principal != null) {
                level.destroyBlock(onde, true);
                return;
            }
            principal = lado;
        }
        casa.setUpgrade(principal);
    }

    @Override
    protected void neighborChanged(BlockState feitio, Level level, BlockPos onde, Block bloco,
                                   @Nullable Orientation orientação, boolean pistão) {
        super.neighborChanged(feitio, level, onde, bloco, orientação, pistão);
        if (!(level instanceof ServerLevel servidor)) return;
        if (!(servidor.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity casa) || !casa.isUpgrade()) return;
        // o reforço só confere se o principal dele continua lá, como o onNeighborBlockChange do original
        Direction lado = casa.mainDirection();
        if (!(servidor.getBlockEntity(onde.relative(lado)) instanceof FlickerHabitatBlockEntity principal)
                || principal.isUpgrade()) {
            servidor.destroyBlock(onde, true);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, ServerLevel level, BlockPos onde, boolean pistão) {
        super.affectNeighborsAfterRemoval(feitio, level, onde, pistão);
        // o principal se foi: os reforços dele vão junto
        for (Direction lado : Direction.values()) {
            BlockPos perto = onde.relative(lado);
            if (level.getBlockEntity(perto) instanceof FlickerHabitatBlockEntity outra && outra.isUpgrade()
                    && outra.mainDirection() == lado.getOpposite()) {
                level.destroyBlock(perto, true);
            }
        }
    }

    // ------------------------------------------------------------------ pôr e tirar

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          InteractionHand mão, BlockHitResult toque) {
        if (pilha.is(ArcanaItems.CRYSTAL_WRENCH)) return InteractionResult.PASS;
        if (!(level.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity casa)) return InteractionResult.PASS;
        if (casa.item().isEmpty() && casa.accepts(pilha)) {
            if (!level.isClientSide()) {
                casa.setItem(pilha);
                pilha.consume(1, quem);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem,
                                               BlockHitResult toque) {
        if (!(level.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity casa) || casa.item().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            ItemStack tirou = casa.item().copy();
            casa.setItem(ItemStack.EMPTY);
            if (!quem.getInventory().add(tirou)) quem.drop(tirou, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS;
    }
}
