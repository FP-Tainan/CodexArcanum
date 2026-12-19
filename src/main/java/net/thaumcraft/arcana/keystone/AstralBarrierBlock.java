package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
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

/**
 * A <b>Barreira Astral</b>: o {@code BlockAstralBarrier}. Usar abre a tela do foco e das runas; agachado,
 * liga e desliga a aura que mostra até onde ela vai. Sem a pedra, nem uma coisa nem outra, e não quebra.
 */
public class AstralBarrierBlock extends BaseEntityBlock {
    public AstralBarrierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new AstralBarrierBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.ASTRAL_BARRIER_ENTITY,
                (m, o, e, barreira) -> barreira.serverTick((ServerLevel) m));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(onde) instanceof AstralBarrierBlockEntity barreira)) return InteractionResult.PASS;
        if (!Keystones.canAccess(quem, barreira.runes(), Keystones.Access.USE, true)) return InteractionResult.CONSUME;
        if (quem.isShiftKeyDown()) {
            boolean liga = barreira.toggleAura();
            quem.sendOverlayMessage(Component.translatable("tc.astral_barrier.aura",
                    Component.translatable(liga ? "tc.on" : "tc.off")));
        } else {
            quem.openMenu(barreira);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        if (level.getBlockEntity(onde) instanceof AstralBarrierBlockEntity barreira
                && !Keystones.canAccess(quem, barreira.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        if (level.getBlockEntity(onde) instanceof AstralBarrierBlockEntity barreira) {
            Keystones.canAccess(quem, barreira.runes(), Keystones.Access.BREAK, true);
        }
        super.attack(feitio, level, onde, quem);
    }
}
