package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.keystone.Keystones;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Invocador</b>: o {@code BlockSummoner}. Usar abre a tela dos focos, do feitiço e das runas; sem a pedra,
 * nem abre nem quebra.
 */
public class SummonerBlock extends BaseEntityBlock {
    /** A caixa do original: meio bloco de largura e 1,2 de altura. */
    private static final VoxelShape SHAPE = box(4.0, 0.0, 4.0, 12.0, 19.2, 12.0);

    public SummonerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new SummonerBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.SUMMONER_ENTITY, (m, o, e, invocador) -> invocador.serverTick((ServerLevel) m));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(onde) instanceof SummonerBlockEntity invocador)) return InteractionResult.PASS;
        if (Keystones.canAccess(quem, invocador.runes(), Keystones.Access.USE, true)) quem.openMenu(invocador);
        return InteractionResult.CONSUME;
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        if (level.getBlockEntity(onde) instanceof SummonerBlockEntity invocador
                && !Keystones.canAccess(quem, invocador.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        if (level.getBlockEntity(onde) instanceof SummonerBlockEntity invocador) {
            Keystones.canAccess(quem, invocador.runes(), Keystones.Access.BREAK, true);
        }
        super.attack(feitio, level, onde, quem);
    }
}
