package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

/** O <b>Gerador de Corrente</b>: o {@code BlockSlipstreamGenerator}, um bloco de madeira com o vento dentro. */
public class SlipstreamGeneratorBlock extends BaseEntityBlock {
    public SlipstreamGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new SlipstreamGeneratorBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) {
            return createTickerHelper(tipo, ArcanaBlocks.SLIPSTREAM_GENERATOR_ENTITY, (m, o, f, gerador) -> gerador.clientTick(m));
        }
        return createTickerHelper(tipo, ArcanaBlocks.SLIPSTREAM_GENERATOR_ENTITY, (m, o, f, gerador) -> gerador.serverTick((ServerLevel) m));
    }
}
