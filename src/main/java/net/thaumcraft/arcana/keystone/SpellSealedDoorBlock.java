package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

/**
 * A <b>Porta Selada por Feitiço</b>: o {@code BlockSpellSealedDoor}.
 *
 * <p>Não abre com a mão nem com redstone: só com o feitiço certo lançado nela. Agachado, quem tem a pedra-chave
 * abre a tela da fechadura, com as runas e a casa do feitiço-senha. Sem a pedra, não quebra.
 */
public class SpellSealedDoorBlock extends DoorBlock implements EntityBlock {
    public SpellSealedDoorBlock(Properties properties) {
        super(BlockSetType.DEFAULT_WOOD, properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return feitio.getValue(HALF) == DoubleBlockHalf.LOWER ? new SpellSealedDoorBlockEntity(onde, feitio) : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState feitio, BlockEntityType<T> tipo) {
        if (level.isClientSide() || tipo != ArcanaBlocks.SPELL_SEALED_DOOR_ENTITY) return null;
        return (m, o, f, entidade) -> ((SpellSealedDoorBlockEntity) entidade).serverTick((ServerLevel) m);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem, BlockHitResult toque) {
        if (!quem.isShiftKeyDown()) return InteractionResult.PASS;
        SpellSealedDoorBlockEntity porta = SpellSealedDoorBlockEntity.at(level, onde);
        if (porta == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (Keystones.canAccess(quem, porta.runes(), Keystones.Access.USE, true)) quem.openMenu(porta);
        return InteractionResult.CONSUME;
    }

    /** A redstone não mexe nela. */
    @Override
    protected void neighborChanged(BlockState feitio, Level level, BlockPos onde, Block vizinho, @Nullable Orientation orientação,
                                   boolean pistão) {
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        SpellSealedDoorBlockEntity porta = SpellSealedDoorBlockEntity.at(level, onde);
        if (porta != null && !Keystones.canAccess(quem, porta.runes(), Keystones.Access.BREAK, false)) return 0.0f;
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected void attack(BlockState feitio, Level level, BlockPos onde, Player quem) {
        SpellSealedDoorBlockEntity porta = SpellSealedDoorBlockEntity.at(level, onde);
        if (porta != null) Keystones.canAccess(quem, porta.runes(), Keystones.Access.BREAK, true);
        super.attack(feitio, level, onde, quem);
    }
}
