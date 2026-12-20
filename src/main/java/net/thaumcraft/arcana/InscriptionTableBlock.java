package net.thaumcraft.arcana;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * A <b>Mesa de Inscrição</b>: o {@code BlockInscriptionTable} do Ars Magica 2.
 *
 * <p>É a bancada do arcanista, e é o que separa o ramo de uma caixa de brinquedos: sem ela as peças de feitiço
 * são palavras soltas, e é aqui que elas viram frase.
 *
 * <h2>Dois blocos, como uma cama</h2>
 *
 * <p>No original ela ocupa <b>dois</b> blocos: a metade <b>esquerda</b> ({@code ModelInscriptionTableLeft}), com o
 * livro vermelho e a vela, e a <b>direita</b> ({@code ModelInscriptionTableRight}), com os outros livros; o pano roxo
 * pende no meio das duas. Põe-se a esquerda onde se clica, e a direita nasce à direita de quem a pôs. Se não houver
 * lugar para a direita, a mesa não se põe.
 *
 * <p>Só a esquerda guarda as casas ({@link InscriptionTableBlockEntity}); clicar na direita abre a esquerda. Quebrar
 * qualquer metade leva a outra junto, e a mesa cai uma vez só.
 *
 * <p>As mesas de antes, de um bloco só, ficam como estavam: são metades esquerdas sem a direita, e nada as apaga.
 */
public class InscriptionTableBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    /** Qual das duas metades este bloco é. */
    public static final EnumProperty<Metade> HALF = EnumProperty.create("half", Metade.class);

    /** As duas metades da mesa. */
    public enum Metade implements StringRepresentable {
        /** A do livro vermelho, onde se clicou, e a que guarda as casas. */
        LEFT("left"),
        /** A dos outros livros, que nasce à direita de quem pôs a mesa. */
        RIGHT("right");

        private final String nome;

        Metade(String nome) {
            this.nome = nome;
        }

        @Override
        public String getSerializedName() {
            return this.nome;
        }
    }

    public InscriptionTableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Metade.LEFT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    /**
     * Para que lado a metade direita fica, vista da esquerda.
     *
     * <p>Quem pôs a mesa olha para ela; a frente dela ({@link #FACING}) olha de volta. A direita de quem olha é a
     * esquerda da mesa, que é o giro anti-horário da frente.
     */
    public static Direction ladoDaDireita(Direction frente) {
        return frente.getCounterClockWise();
    }

    /** Onde está a outra metade deste bloco. */
    public static BlockPos outraMetade(BlockPos onde, BlockState state) {
        Direction lado = ladoDaDireita(state.getValue(FACING));
        return state.getValue(HALF) == Metade.LEFT ? onde.relative(lado) : onde.relative(lado.getOpposite());
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext contexto) {
        Direction frente = contexto.getHorizontalDirection().getOpposite();
        BlockPos direita = contexto.getClickedPos().relative(ladoDaDireita(frente));
        Level level = contexto.getLevel();
        if (!level.getWorldBorder().isWithinBounds(direita)) return null;
        if (!level.getBlockState(direita).canBeReplaced(contexto)) return null;
        return this.defaultBlockState().setValue(FACING, frente).setValue(HALF, Metade.LEFT);
    }

    /** Posta a esquerda, nasce a direita. */
    @Override
    public void setPlacedBy(Level level, BlockPos onde, BlockState state, @Nullable LivingEntity quem, ItemStack pilha) {
        super.setPlacedBy(level, onde, state, quem, pilha);
        if (level.isClientSide() || state.getValue(HALF) != Metade.LEFT) return;
        BlockPos direita = onde.relative(ladoDaDireita(state.getValue(FACING)));
        level.setBlock(direita, state.setValue(HALF, Metade.RIGHT), Block.UPDATE_ALL);
        level.updateNeighborsAt(onde, this);
        state.updateNeighbourShapes(level, onde, Block.UPDATE_ALL);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation giro) {
        return state.setValue(FACING, giro.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror espelho) {
        return state.rotate(espelho.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Só a esquerda guarda as casas. */
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos onde, BlockState state) {
        return state.getValue(HALF) == Metade.LEFT ? new InscriptionTableBlockEntity(onde, state) : null;
    }

    /** Onde ficam as casas desta mesa: na esquerda, seja qual for a metade clicada. */
    public static BlockPos esquerda(BlockPos onde, BlockState state) {
        return state.getValue(HALF) == Metade.LEFT ? onde : outraMetade(onde, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos onde, Player quem,
                                               BlockHitResult bateu) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(esquerda(onde, state)) instanceof InscriptionTableBlockEntity mesa) {
            quem.openMenu(mesa);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Quebrada, ela devolve o que estiver dentro — menos o feitiço, que se escreve outra vez — e leva a outra metade
     * junto, sem deixar cair uma segunda mesa.
     */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos onde, boolean mexeu) {
        if (level.getBlockEntity(onde) instanceof InscriptionTableBlockEntity mesa) {
            mesa.removeItemNoUpdate(InscriptionTableBlockEntity.RESULT);
            net.minecraft.world.Containers.dropContents(level, onde, mesa);
        }
        BlockPos outra = outraMetade(onde, state);
        BlockState ali = level.getBlockState(outra);
        if (ali.is(this) && ali.getValue(FACING) == state.getValue(FACING)
                && ali.getValue(HALF) != state.getValue(HALF)) {
            level.setBlock(outra, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
        super.affectNeighborsAfterRemoval(state, level, onde, mexeu);
    }
}
