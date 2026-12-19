package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * A <b>Porta de Pedra-Chave</b>: o {@code BlockKeystoneDoor}.
 *
 * <p>Abre como uma porta de madeira para quem leva a pedra certa — e abre junto as portas iguais encostadas,
 * que é como se faz uma porta dupla. Agachado e de mão vazia, abre-se a fechadura. Sem a pedra, não abre nem
 * quebra.
 *
 * <p>A redstone abre a porta sem pedra nenhuma, como abria a porta de madeira de que o original herdava.
 */
public class KeystoneDoorBlock extends DoorBlock implements EntityBlock {
    public KeystoneDoorBlock(Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return feitio.getValue(HALF) == DoubleBlockHalf.LOWER ? new KeystoneLockBlockEntity(onde, feitio) : null;
    }

    static @Nullable KeystoneLockBlockEntity lock(BlockGetter level, BlockPos onde, BlockState feitio) {
        BlockPos baixo = feitio.getValue(HALF) == DoubleBlockHalf.UPPER ? onde.below() : onde;
        return level.getBlockEntity(baixo) instanceof KeystoneLockBlockEntity fechadura ? fechadura : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        KeystoneLockBlockEntity fechadura = lock(level, onde, feitio);
        if (fechadura == null) return super.useWithoutItem(feitio, level, onde, quem, toque);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!Keystones.canAccess(quem, fechadura.runes(), Keystones.Access.USE, true)) return InteractionResult.CONSUME;
        if (quem.isShiftKeyDown()) {
            quem.openMenu(fechadura);
            return InteractionResult.CONSUME;
        }
        boolean abre = !this.isOpen(feitio);
        super.useWithoutItem(feitio, level, onde, quem, toque);
        BlockPos baixo = fechadura.getBlockPos();
        for (Direction lado : Direction.Plane.HORIZONTAL) {
            BlockPos vizinha = baixo.relative(lado);
            BlockState outra = level.getBlockState(vizinha);
            if (outra.is(this) && outra.getValue(HALF) == DoubleBlockHalf.LOWER && this.isOpen(outra) != abre) {
                this.setOpen(quem, level, outra, vizinha, abre);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        KeystoneLockBlockEntity fechadura = lock(level, onde, feitio);
        if (fechadura != null && !Keystones.canAccess(quem, fechadura.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        KeystoneLockBlockEntity fechadura = lock(level, onde, feitio);
        if (fechadura != null) Keystones.canAccess(quem, fechadura.runes(), Keystones.Access.BREAK, true);
        super.attack(feitio, level, onde, quem);
    }
}
