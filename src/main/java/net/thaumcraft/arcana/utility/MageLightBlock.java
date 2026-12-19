package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.Modifiers;
import org.jetbrains.annotations.Nullable;

/**
 * A <b>Luz de Mago</b>: o {@code BlockMageLight} do original, registrado lá como {@code mageTorch}.
 *
 * <p>É o que a Luz deixa onde bate e o que as botas do Passo de Luz deixam pelo escuro. Não se vê: o original
 * não desenha nada no lugar dela, e quem a mostra são as <b>faíscas</b> na cor dela, que descem devagar e
 * encolhem. Ilumina com quinze, não tem colisão, quebra num toque e não deixa nada cair. Também não se
 * apaga: o original pede batidas ao acaso e não faz nada com elas.
 *
 * <p>A cor é a de uma das dezesseis tintas. Clicar nela com uma tinta troca a cor, sem gastar a tinta. O
 * original, ao fazer a conta, transformava a tinta branca em preta (o dano 15 dava 15 % 15 = 0); aqui cada
 * tinta dá a sua própria cor.
 */
public class MageLightBlock extends Block {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);

    /** A caixa de mira do original: de 0,35 a 0,65 em cada eixo, um cubinho no meio. */
    private static final VoxelShape CAIXA = Block.box(5.6, 5.6, 5.6, 10.4, 10.4, 10.4);

    public MageLightBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(COLOR, DyeColor.WHITE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(COLOR);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return CAIXA;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState feitio) {
        return true;
    }

    /** Uma faísca na cor dela, quase no meio, que desce e some: o {@code randomDisplayTick} do original. */
    @Override
    public void animateTick(BlockState feitio, Level nível, BlockPos onde, RandomSource sorte) {
        int tinta = Modifiers.tint(feitio.getValue(COLOR));
        double x = onde.getX() + 0.5 + sorte.nextDouble() * 0.2 - 0.1;
        double z = onde.getZ() + 0.5 + sorte.nextDouble() * 0.2 - 0.1;
        nível.addParticle(new DustParticleOptions(tinta, 0.6f + sorte.nextFloat() * 0.4f),
                x, onde.getY() + 0.5, z, 0.0, -0.01, 0.0);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack pilha, BlockState feitio, Level level, BlockPos onde, Player quem,
                                          InteractionHand mão, BlockHitResult toque) {
        Integer tinta = Modifiers.dye(pilha);
        DyeColor cor = tinta == null ? null : Modifiers.dyeOfTint(tinta);
        if (cor == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (feitio.getValue(COLOR) != cor && !level.isClientSide()) {
            level.setBlock(onde, feitio.setValue(COLOR, cor), Block.UPDATE_CLIENTS);
        }
        return InteractionResult.SUCCESS;
    }

    /** A Luz de Mago daquela cor. */
    public static BlockState of(DyeColor cor) {
        return ArcanaBlocks.MAGE_LIGHT.defaultBlockState().setValue(COLOR, cor);
    }

    /**
     * A cor que a Luz dá a quem a deixa: a da tinta da Cor, se ela for uma das dezesseis, e branca se não.
     * É a busca do original na tabela {@code dyeColors}.
     */
    public static DyeColor colorOf(@Nullable Integer tinta) {
        if (tinta == null) return DyeColor.WHITE;
        DyeColor cor = Modifiers.dyeOfTint(tinta);
        return cor == null ? DyeColor.WHITE : cor;
    }

    /**
     * Põe uma Luz de Mago ali, se ali for ar. O original só a põe em ar: não toma o lugar de água, de grama
     * alta, de nada.
     */
    public static boolean place(Level level, BlockPos onde, DyeColor cor) {
        if (!level.getBlockState(onde).isAir()) return false;
        return level.setBlock(onde, of(cor), Block.UPDATE_CLIENTS);
    }
}
