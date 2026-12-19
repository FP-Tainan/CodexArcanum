package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaEffects;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Bloco de Ilusão</b>: o {@code IllusionBlock}.
 *
 * <p>Olha para onde quem o pôs olhava e veste a cara do primeiro bloco inteiro e opaco que achar até
 * {@value #SEARCH} blocos adiante; sem achar, mostra a própria figura. Tem a dureza do que imita. Quem está sob a
 * <b>Visão Verdadeira</b> o vê como ele é e passa através dele; os outros esbarram.
 *
 * <p>O <b>etéreo</b> (o {@code nobarrier} do original) não tem corpo para ninguém, e a Visão Verdadeira não o
 * desmascara.
 */
public class IllusionBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final int SEARCH = 8;

    private final boolean ethereal;

    public IllusionBlock(boolean ethereal, Properties properties) {
        super(properties);
        this.ethereal = ethereal;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public boolean ethereal() {
        return this.ethereal;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(FACING);
    }

    /** O {@code onBlockPlacedBy}: para onde se olhava; olhando muito para cima ou para baixo, para cima ou para baixo. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        Direction lado = contexto.getHorizontalDirection();
        Player quem = contexto.getPlayer();
        if (quem != null) {
            Vec3 olhar = quem.getViewVector(1.0f);
            int inclinação = (int) (Math.round(olhar.y * 0.6) + 1L) & 3;
            if (inclinação == 0) lado = Direction.DOWN;
            else if (inclinação == 2) lado = Direction.UP;
        }
        return this.defaultBlockState().setValue(FACING, lado);
    }

    /** O {@code getMimicLocation}: o primeiro bloco inteiro e opaco adiante, que não seja outra ilusão. */
    public static @Nullable BlockPos mimicPos(BlockGetter level, BlockPos onde, Direction lado) {
        BlockPos.MutableBlockPos aqui = onde.mutable();
        for (int i = 0; i < SEARCH; i++) {
            aqui.move(lado);
            BlockState feitio = level.getBlockState(aqui);
            if (!feitio.isAir() && feitio.isSolidRender() && !(feitio.getBlock() instanceof IllusionBlock)) return aqui.immutable();
        }
        return null;
    }

    public static boolean seesTruly(@Nullable net.minecraft.world.entity.Entity quem) {
        return quem instanceof LivingEntity vivo && vivo.hasEffect(ArcanaEffects.TRUE_SIGHT);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        if (this.ethereal) return Shapes.empty();
        if (contexto instanceof EntityCollisionContext daEntidade && seesTruly(daEntidade.getEntity())) return Shapes.empty();
        return Shapes.block();
    }

    @Override
    protected float getDestroyProgress(BlockState feitio, Player quem, BlockGetter level, BlockPos onde) {
        BlockPos imitado = mimicPos(level, onde, feitio.getValue(FACING));
        if (imitado != null) return level.getBlockState(imitado).getDestroyProgress(quem, level, imitado);
        return super.getDestroyProgress(feitio, quem, level, onde);
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState feitio) {
        return Shapes.empty();
    }

    /** Quem está sob a Visão Verdadeira, ali perto, vê faíscas em volta das ilusões. */
    @Override
    public void animateTick(BlockState feitio, Level level, BlockPos onde, RandomSource sorte) {
        Player perto = level.getNearestPlayer(onde.getX() + 0.5, onde.getY() + 0.5, onde.getZ() + 0.5, 5.0, false);
        if (perto == null || !seesTruly(perto) || sorte.nextInt(4) != 0) return;
        for (int i = 0; i < 3; i++) {
            int cor = net.minecraft.util.ARGB.colorFromFloat(1.0f, sorte.nextFloat() / 4.0f + 0.75f, 0.5f, sorte.nextFloat() / 2.0f + 0.5f);
            level.addParticle(new DustParticleOptions(cor, 1.0f), onde.getX() + 0.5 + (sorte.nextDouble() * 2.0 - 1.0) * 2.0,
                    onde.getY() + 0.5 + (sorte.nextDouble() * 2.0 - 1.0) * 2.0, onde.getZ() + 0.5 + (sorte.nextDouble() * 2.0 - 1.0) * 2.0,
                    0.0, 0.0, 0.0);
        }
    }
}
