package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** O <b>Alçapão de Pedra-Chave</b>: o {@code BlockKeystoneTrapdoor}, a mesma fechadura num alçapão. */
public class KeystoneTrapdoorBlock extends TrapDoorBlock implements EntityBlock {
    public KeystoneTrapdoorBlock(Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new KeystoneLockBlockEntity(onde, feitio);
    }

    private static @Nullable KeystoneLockBlockEntity lock(BlockGetter level, BlockPos onde) {
        return level.getBlockEntity(onde) instanceof KeystoneLockBlockEntity fechadura ? fechadura : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        KeystoneLockBlockEntity fechadura = lock(level, onde);
        if (fechadura == null) return super.useWithoutItem(feitio, level, onde, quem, toque);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!Keystones.canAccess(quem, fechadura.runes(), Keystones.Access.USE, true)) return InteractionResult.CONSUME;
        if (quem.isShiftKeyDown()) {
            quem.openMenu(fechadura);
            return InteractionResult.CONSUME;
        }
        return super.useWithoutItem(feitio, level, onde, quem, toque);
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        KeystoneLockBlockEntity fechadura = lock(level, onde);
        if (fechadura != null && !Keystones.canAccess(quem, fechadura.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        KeystoneLockBlockEntity fechadura = lock(level, onde);
        if (fechadura != null) Keystones.canAccess(quem, fechadura.runes(), Keystones.Access.BREAK, true);
        super.attack(feitio, level, onde, quem);
    }
}
