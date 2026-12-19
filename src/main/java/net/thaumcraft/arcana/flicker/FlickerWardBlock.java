package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.ArcanaBlocks;

/**
 * O bloco que não se vê dos Flickers: as metades 3 a 10 do {@code BlockInvisibleUtility} do original.
 *
 * <p>Ou é <b>luz</b> (o Flicker da Luz espalha desses pelo escuro), ou é <b>parede</b> contra tudo o que não é
 * jogador. As paredes de mão única barram só quem está de um lado: é com elas que a Contenção prende os
 * bichos dentro do cercado sem impedir que outros entrem.
 *
 * <p>Ocupa o lugar como o ar: não aparece, não se mira, não cai nada dele, e um bloco posto ali o substitui.
 */
public class FlickerWardBlock extends Block {
    /** Os tipos, na ordem das metades do original. */
    public enum Kind implements StringRepresentable {
        /** Metade 3: barra quem está a leste. */
        FROM_EAST("from_east"),
        /** Metade 4: barra quem está a oeste. */
        FROM_WEST("from_west"),
        /** Metade 5: barra quem está ao sul. */
        FROM_SOUTH("from_south"),
        /** Metade 6: barra quem está ao norte. */
        FROM_NORTH("from_north"),
        /** Metade 7: leste e oeste juntos. */
        BOTH_X("both_x"),
        /** Metade 8: sul e norte juntos. */
        BOTH_Z("both_z"),
        /** Metade 9: barra sempre. */
        WALL("wall"),
        /** Metade 10: só luz. */
        LIGHT("light");

        private final String nome;

        Kind(String nome) {
            this.nome = nome;
        }

        @Override
        public String getSerializedName() {
            return this.nome;
        }
    }

    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);

    private static final VoxelShape BARREIRA = Block.box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0);

    public FlickerWardBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(KIND, Kind.WALL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
        construtor.add(KIND);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter level, BlockPos onde, CollisionContext contexto) {
        Kind qual = feitio.getValue(KIND);
        if (qual == Kind.LIGHT || !(contexto instanceof EntityCollisionContext daEntidade)) return Shapes.empty();
        Entity quem = daEntidade.getEntity();
        if (quem == null || quem instanceof Player) return Shapes.empty();
        return barra(qual, quem, onde) ? BARREIRA : Shapes.empty();
    }

    /** Se aquela parede barra aquele bicho, pela posição dele, como o {@code addCollisionBoxesToList} do original. */
    public static boolean barra(Kind qual, Entity quem, BlockPos onde) {
        double longe = 1.1;
        double perto = 0.1;
        if (quem.getBbWidth() < 0.5f || quem.getBbHeight() < 0.5f) {
            longe = 0.5;
            perto = -0.2;
        }
        double x = quem.getX();
        double z = quem.getZ();
        return switch (qual) {
            case FROM_EAST -> x > onde.getX() + longe;
            case FROM_WEST -> x < onde.getX() - perto;
            case FROM_SOUTH -> z > onde.getZ() + longe;
            case FROM_NORTH -> z < onde.getZ() - perto;
            case BOTH_X -> x > onde.getX() + longe || x < onde.getX() - perto;
            case BOTH_Z -> z > onde.getZ() + longe || z < onde.getZ() - perto;
            case WALL -> true;
            case LIGHT -> false;
        };
    }

    @Override
    protected boolean canBeReplaced(BlockState feitio, BlockPlaceContext contexto) {
        return true;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState feitio) {
        return true;
    }

    // ------------------------------------------------------------------ pôr e tirar

    /**
     * Põe uma parede, juntando com a que já estiver ali como o {@code setUtilityBlock} do original: duas de
     * mão única opostas viram uma de mão dupla, e uma de mão única não desfaz a dupla. Só ocupa ar.
     */
    public static void place(Level level, BlockPos onde, Kind qual) {
        BlockState lá = level.getBlockState(onde);
        if (lá.is(ArcanaBlocks.FLICKER_WARD)) {
            Kind era = lá.getValue(KIND);
            if (era == qual) return;
            if ((qual == Kind.FROM_EAST || qual == Kind.FROM_WEST) && era == Kind.BOTH_X) return;
            if ((qual == Kind.FROM_SOUTH || qual == Kind.FROM_NORTH) && era == Kind.BOTH_Z) return;
            if ((qual == Kind.FROM_EAST && era == Kind.FROM_WEST) || (qual == Kind.FROM_WEST && era == Kind.FROM_EAST)) {
                qual = Kind.BOTH_X;
            } else if ((qual == Kind.FROM_SOUTH && era == Kind.FROM_NORTH)
                    || (qual == Kind.FROM_NORTH && era == Kind.FROM_SOUTH)) {
                qual = Kind.BOTH_Z;
            }
            level.setBlock(onde, lá.setValue(KIND, qual), Block.UPDATE_CLIENTS);
        } else if (lá.isAir()) {
            level.setBlock(onde, ArcanaBlocks.FLICKER_WARD.defaultBlockState().setValue(KIND, qual), Block.UPDATE_CLIENTS);
        }
    }

    /** Tira uma parede ou luz, se for uma. */
    public static void clear(Level level, BlockPos onde) {
        if (level.getBlockState(onde).is(ArcanaBlocks.FLICKER_WARD)) {
            level.setBlock(onde, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Tira só uma luz. */
    public static void clearLight(Level level, BlockPos onde) {
        BlockState lá = level.getBlockState(onde);
        if (lá.is(ArcanaBlocks.FLICKER_WARD) && lá.getValue(KIND) == Kind.LIGHT) {
            level.setBlock(onde, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
