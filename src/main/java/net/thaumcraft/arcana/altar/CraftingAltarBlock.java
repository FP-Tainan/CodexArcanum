package net.thaumcraft.arcana.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Altar de Criação</b>: o {@code BlockCraftingAltar}, que o original registrava como {@code CraftingAltar}.
 *
 * <p>Pedra com runas que correm. Montada a figura em volta, ele se veste com o material dela e só as runas
 * ficam por cima, como o original, que copiava a cara do bloco vizinho. Clicar nele desfaz o feitiço em
 * andamento e devolve o que foi jogado — a não ser com o Cajado Magitec ou a Chave de Cristal na mão, que são
 * de outra conversa.
 */
public class CraftingAltarBlock extends BaseEntityBlock {
    /** Se a figura está montada: o altar se veste com o material dela. */
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    public CraftingAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FORMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(FORMED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem,
                                               BlockHitResult toque) {
        if (quem.getMainHandItem().is(ArcanaItems.MAGITECH_STAFF) || quem.getMainHandItem().is(ArcanaItems.CRYSTAL_WRENCH)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel servidor && level.getBlockEntity(onde) instanceof CraftingAltarBlockEntity altar) {
            altar.deactivate(servidor);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new CraftingAltarBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level nível, BlockState feitio,
                                                                            BlockEntityType<T> tipo) {
        if (nível.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.CRAFTING_ALTAR_ENTITY,
                (mundo, onde, estado, altar) -> altar.serverTick((ServerLevel) mundo));
    }
}
