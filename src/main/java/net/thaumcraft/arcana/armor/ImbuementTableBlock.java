package net.thaumcraft.arcana.armor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A Mesa de Imbuir Armaduras: o {@code BlockArmorInfuser}.
 *
 * <p>Um bloco cheio de ferro, duro como ele, com o tampo e os lados do original — os lados correm, numa
 * animação de trinta e dois quadros.
 *
 * <p><b>Desvio declarado.</b> No original ela é um nó da rede de Etherium, com cinco de capacidade, mas nada
 * nela gasta energia; aqui não é nó nenhum.
 */
public class ImbuementTableBlock extends BaseEntityBlock {
    public ImbuementTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new ImbuementTableBlockEntity(onde, feitio);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level nível, BlockPos onde, Player quem,
                                               BlockHitResult toque) {
        if (nível.isClientSide()) return InteractionResult.SUCCESS;
        if (nível.getBlockEntity(onde) instanceof ImbuementTableBlockEntity mesa) quem.openMenu(mesa);
        return InteractionResult.CONSUME;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, ServerLevel nível, BlockPos onde, boolean moveu) {
        Containers.updateNeighboursAfterDestroy(feitio, nível, onde);
    }
}
