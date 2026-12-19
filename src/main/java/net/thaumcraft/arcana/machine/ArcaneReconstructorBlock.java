package net.thaumcraft.arcana.machine;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;

/**
 * O <b>Reconstrutor Arcano</b>: o {@code BlockArcaneReconstructor} da 1.4.0.009.
 *
 * <p>Um pedestal baixo com <b>três anéis</b> a pairar por cima dele. Os anéis não têm corpo: a forma que
 * se mira é só a do pé.
 */
public class ArcaneReconstructorBlock extends BaseEntityBlock {

    private static final VoxelShape FORMA = Block.box(2.0, 0.0, 2.0, 14.0, 8.0, 14.0);

    public ArcaneReconstructorBlock(Properties properties) {
        super(properties);
    }


    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext quem) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new ArcaneReconstructorBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level nível, BlockState feitio, BlockEntityType<T> tipo) {
        if (nível.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.ARCANE_RECONSTRUCTOR_ENTITY,
                (mundo, onde, estado, máquina) -> máquina.serverTick((net.minecraft.server.level.ServerLevel) mundo));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level nível, BlockPos onde,
                                          Player quem, InteractionHand mão, BlockHitResult toque) {
        if (pilha.is(ArcanaItems.CRYSTAL_WRENCH)) return InteractionResult.PASS;
        return super.useItemOn(pilha, feitio, nível, onde, quem, mão, toque);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level nível, BlockPos onde, Player quem, BlockHitResult toque) {
        if (nível.isClientSide()) return InteractionResult.SUCCESS;
        if (nível.getBlockEntity(onde) instanceof ArcaneReconstructorBlockEntity máquina
                && net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                net.thaumcraft.arcana.keystone.Keystones.runes(máquina, ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST),
                net.thaumcraft.arcana.keystone.Keystones.Access.USE, true)) quem.openMenu(máquina);
        return InteractionResult.CONSUME;
    }

    /** Trancado com runas, só parte quem tem a chave-mestra delas, como no {@code IKeystoneLockable} do original. */
    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, net.minecraft.world.level.BlockGetter nível, BlockPos onde) {
        if (nível.getBlockEntity(onde) instanceof ArcaneReconstructorBlockEntity máquina && !net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                net.thaumcraft.arcana.keystone.Keystones.runes(máquina, ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST),
                net.thaumcraft.arcana.keystone.Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, nível, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level nível, BlockPos onde, Player quem) {
        if (nível.getBlockEntity(onde) instanceof ArcaneReconstructorBlockEntity máquina) {
            net.thaumcraft.arcana.keystone.Keystones.canAccess(quem,
                    net.thaumcraft.arcana.keystone.Keystones.runes(máquina, ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST),
                    net.thaumcraft.arcana.keystone.Keystones.Access.BREAK, true);
        }
        super.attack(feitio, nível, onde, quem);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState feitio, net.minecraft.server.level.ServerLevel nível,
                                               BlockPos onde, boolean moveu) {
        if (nível.getBlockEntity(onde) instanceof ArcaneReconstructorBlockEntity máquina) {
            var solta = new net.minecraft.world.SimpleContainer(ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST);
            for (int i = 0; i < ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST; i++) solta.setItem(i, máquina.getItem(i));
            net.minecraft.world.Containers.dropContents(nível, onde, solta);
        }
        super.affectNeighborsAfterRemoval(feitio, nível, onde, moveu);
    }
}
