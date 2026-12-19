package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

/** O <b>Gerador Inerte</b>: o {@code BlockInertSpawner}, com a figura da gaiola do gerador de monstros. */
public class InertSpawnerBlock extends BaseEntityBlock {
    public InertSpawnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new InertSpawnerBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.INERT_SPAWNER_ENTITY, (m, o, e, gerador) -> gerador.serverTick((ServerLevel) m));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(onde) instanceof InertSpawnerBlockEntity gerador) quem.openMenu(gerador);
        return InteractionResult.CONSUME;
    }
}
