package net.thaumcraft.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Os fluidos do Thaumcraft: os {@code BlockFluidClassic}/{@code BlockFluidFinite} do Forge que o original usa, feitos
 * com o fluido que corre do jogo de hoje. Cada um diz de quanto em quanto cai de nível por bloco, até onde procura
 * descida e de quantos em quantos tiques anda; nenhum forma fonte nova.
 *
 * <p>No 26.4 o fluido é um objeto só: parado e escorrendo são estados dele ({@link #SOURCE} e {@link #LEVEL}), e o
 * balde vem do {@code Fluid.Properties} montado no registro ({@link #properties}).
 */
public abstract class ThaumFluid extends FlowingFluid {
    protected ThaumFluid(Properties properties) {
        super(properties);
    }

    /** As propriedades de um fluido do Thaumcraft: o balde dele, pela chave, e o som de encher o balde. */
    public static Properties properties(Identifier bucket) {
        return Properties.of().bucketItem(ResourceKey.create(Registries.ITEM, bucket))
                .soundEvent(SoundEvents.BUCKET_FILL);
    }

    protected abstract Block block();

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity entity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, entity);
    }

    @Override
    public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        return false;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0f;
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        return this.block().defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    /** O metadado do jogo antigo: zero cheio, crescendo conforme baixa. */
    protected static int meta(FluidState state) {
        return state.isSource() ? 0 : 8 - state.getAmount();
    }

    /** O bloco do fluido: o {@code LiquidBlock} com o construtor aberto. */
    public static class LiquidBlock extends net.minecraft.world.level.block.LiquidBlock {
        public LiquidBlock(FlowingFluid fluid, Properties properties) {
            super(fluid, properties);
        }
    }

    /** As bolhas dos dois, do lado de quem vê. */
    public interface ClientEffects {
        void purifying(Level level, BlockPos pos, int meta, RandomSource random);

        void death(Level level, BlockPos pos, int meta, RandomSource random);
    }

    public static ClientEffects clientEffects = new ClientEffects() {
        @Override
        public void purifying(Level level, BlockPos pos, int meta, RandomSource random) {
        }

        @Override
        public void death(Level level, BlockPos pos, int meta, RandomSource random) {
        }
    };
}
