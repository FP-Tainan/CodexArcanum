package net.thaumcraft.arcana.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

/**
 * A <b>Aura do Outro Mundo</b>: o {@code BlockOtherworldAura}.
 *
 * <p>Um brilho magenta que gira no ar, sem corpo, com luz quinze. Não se faz na bancada: sai do ritual da
 * Transposição num Gerador Inerte. Quebrada, some, e não deixa nada.
 *
 * <p>Perto de um Altar de Criação, com Etherium das trevas ou neutro, ela chama uma cópia em sombra de quem a fez,
 * que busca nos baús em volta o próximo reagente do altar e o joga no poço.
 */
public class OtherworldAuraBlock extends BaseEntityBlock {
    /** A mira do original: meio bloco no meio. */
    private static final VoxelShape MIRA = Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0);

    public OtherworldAuraBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext quem) {
        return MIRA;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext quem) {
        return Shapes.empty();
    }

    /** O brilho é do desenhista da peça. */
    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos onde, BlockState feitio, @Nullable LivingEntity quem, ItemStack pilha) {
        super.setPlacedBy(level, onde, feitio, quem, pilha);
        if (quem instanceof Player gente && level.getBlockEntity(onde) instanceof OtherworldAuraBlockEntity aura) {
            aura.setOwner(gente.getGameProfile().name());
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState feitio, Level level, BlockPos onde, Player quem,
                                               BlockHitResult toque) {
        if (quem.getMainHandItem().is(ArcanaItems.MAGITECH_STAFF) || quem.getMainHandItem().is(ArcanaItems.CRYSTAL_WRENCH)) {
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new OtherworldAuraBlockEntity(onde, feitio);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level nível, BlockState feitio,
                                                                            BlockEntityType<T> tipo) {
        if (nível.isClientSide()) return null;
        return createTickerHelper(tipo, ArcanaBlocks.OTHERWORLD_AURA_ENTITY,
                (mundo, onde, estado, aura) -> aura.serverTick((net.minecraft.server.level.ServerLevel) mundo));
    }
}
