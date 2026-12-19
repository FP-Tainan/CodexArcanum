package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaItems;

/**
 * A <b>Vela de Proteção colocada</b>: o {@code BlockCandle} da 1.4.0.009.
 *
 * <p>É o que se põe nos cantos das figuras de corrupção e de purificação. Luz <b>catorze</b>, uma chama na
 * ponta, dureza <b>1</b>. Não precisa de chão: o original não confere o que há embaixo, e ela fica no ar se
 * o bloco de baixo sair.
 *
 * <p><b>Quebrada, ela devolve uma vela nova.</b> A vela gasta enquanto se segura, e o original não guarda
 * no bloco quanto ela já tinha gasto: quem coloca e quebra a vela tem de volta uma inteira. É do original, e
 * fica.
 */
public class WardingCandleBlock extends Block {
    /** O {@code setBlockBounds} do original: 0,35 a 0,65 de lado e 0,45 de altura. */
    private static final VoxelShape SHAPE = Block.box(5.6, 0.0, 5.6, 10.4, 7.2, 10.4);

    public WardingCandleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext quem) {
        return SHAPE;
    }

    /** A chama: uma por quadro, na ponta do pavio. */
    @Override
    public void animateTick(BlockState feitio, Level nível, BlockPos onde, RandomSource sorte) {
        nível.addParticle(ParticleTypes.FLAME, onde.getX() + 0.5, onde.getY() + 0.65, onde.getZ() + 0.5,
                0.0, 0.0, 0.0);
    }

    /** O botão do meio dá a vela, e não o bloco: o bloco não tem item próprio. */
    @Override
    protected ItemStack getCloneItemStack(LevelReader nível, BlockPos onde, BlockState feitio, boolean incluirDados) {
        return new ItemStack(ArcanaItems.WARDING_CANDLE);
    }
}
