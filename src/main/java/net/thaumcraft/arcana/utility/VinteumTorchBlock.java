package net.thaumcraft.arcana.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.registry.TCParticles;

/**
 * A <b>Tocha de Vinteum</b>: o {@code VinteumTorch}. Luz quatorze, sem fumaça, e no lugar da chama duas faíscas
 * azul-claras que sobem devagar.
 */
public class VinteumTorchBlock extends TorchBlock {
    public VinteumTorchBlock(Properties properties) {
        super(ParticleTypes.FLAME, properties);
    }

    /** A cor da faísca do original: 0,69 · 0,89 · 1,0. */
    static ColorParticleOption spark() {
        return ColorParticleOption.create(TCParticles.SPELL, 0.69f, 0.89f, 1.0f);
    }

    static void sparks(Level level, double x, double y, double z) {
        for (int i = 0; i < 2; i++) level.addParticle(spark(), x, y, z, 0.0, 0.01, 0.0);
    }

    @Override
    public void animateTick(BlockState feitio, Level level, BlockPos onde, RandomSource sorte) {
        sparks(level, onde.getX() + 0.5, onde.getY() + 0.6, onde.getZ() + 0.5);
    }

    /** A de parede. */
    public static class Wall extends WallTorchBlock {
        public Wall(Properties properties) {
            super(ParticleTypes.FLAME, properties);
        }

        @Override
        public void animateTick(BlockState feitio, Level level, BlockPos onde, RandomSource sorte) {
            Direction contra = feitio.getValue(FACING).getOpposite();
            sparks(level, onde.getX() + 0.5 + 0.27 * contra.getStepX(), onde.getY() + 0.6 + 0.22,
                    onde.getZ() + 0.5 + 0.27 * contra.getStepZ());
        }
    }
}
