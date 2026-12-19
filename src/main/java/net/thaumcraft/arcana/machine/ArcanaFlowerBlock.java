package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Uma flor do Ars Magica 2: o {@code AMFlower} da 1.4.0.009.
 *
 * <p>Lá ela herda a flor do jogo e muda só o desenho; aqui faz o mesmo. O que cada uma tem de seu — onde
 * nasce, se acende, o que faz — está em quem a registra ou em quem a herda.
 *
 * <p>A caixa é a do {@code BlockFlower} de 2014: um palmo de largura e pouco mais de meio bloco de altura,
 * no meio da casa.
 */
public class ArcanaFlowerBlock extends VegetationBlock {
    /** O {@code setBlockBounds(0.3, 0, 0.3, 0.7, 0.6, 0.7)} do {@code BlockFlower}. */
    public static final VoxelShape SHAPE = Block.box(4.8, 0.0, 4.8, 11.2, 9.6, 11.2);

    public ArcanaFlowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext contexto) {
        return SHAPE;
    }

    /**
     * Se ela <b>nasce</b> ali sozinha: o {@code canGrowOn} do original, que é o que o semeador do mundo
     * pergunta. Para quase todas é o mesmo que poder ficar; a Raiz de Tarma pede ainda o escuro.
     */
    public boolean growsAt(LevelReader nível, BlockPos onde) {
        return this.defaultBlockState().canSurvive(nível, onde);
    }
}
