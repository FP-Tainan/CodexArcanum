package net.thaumcraft.arcana.boss;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

/**
 * As <b>incrustações</b> de redstone, de ferro e de ouro: o {@code BlockInlay}. São traços de metal pintados no
 * chão que se ligam como trilhos (no original elas eram trilhos de fato), e é com elas que se desenham os
 * <b>anéis</b> e as efígies que chamam os Guardiões.
 *
 * <p>Um carrinho que passa por um trecho reto sente o metal: a de <b>redstone</b> o acelera um décimo por batida,
 * até dois blocos por batida; a de <b>ferro</b> o devolve pelo mesmo caminho, à metade da rapidez; e a de
 * <b>ouro</b> o leva, num estalo de Enderman, até a próxima incrustação de ouro reta a até oito blocos à frente,
 * uma vez a cada cinco segundos.
 */
public class InlayBlock extends RailBlock {
    public enum Kind {
        REDSTONE, IRON, GOLD
    }

    /** A última vez que cada carrinho saltou por uma de ouro, no relógio do mundo. */
    private static final Map<Entity, Long> SALTOS = new WeakHashMap<>();

    private final Kind tipo;

    public InlayBlock(Kind tipo, Properties propriedades) {
        super(propriedades);
        this.tipo = tipo;
    }

    public Kind kind() {
        return this.tipo;
    }

    /** O {@code tickRate}: de três a sete segundos entre um olhar e outro. */
    private static int espera(net.minecraft.util.RandomSource sorte) {
        return 60 + sorte.nextInt(80);
    }

    @Override
    protected void onPlace(BlockState estado, Level level, BlockPos onde, BlockState antes, boolean pistão) {
        super.onPlace(estado, level, onde, antes, pistão);
        if (!level.isClientSide() && !antes.is(this)) level.scheduleTick(onde, this, espera(level.getRandom()));
    }

    /** A incrustação do canto de um anel olha, de tempos em tempos, se há uma efígie no meio. */
    @Override
    protected void tick(BlockState estado, net.minecraft.server.level.ServerLevel level, BlockPos onde, net.minecraft.util.RandomSource sorte) {
        super.tick(estado, level, onde, sorte);
        if (estado.getValue(SHAPE) == RailShape.SOUTH_EAST) GuardianSummons.checkEffigy(level, onde, this);
        level.scheduleTick(onde, this, espera(sorte));
    }

    @Override
    protected void entityInside(BlockState estado, Level level, BlockPos onde, Entity quem, InsideBlockEffectApplier efeitos,
                                boolean exato) {
        if (level.isClientSide() || !(quem instanceof AbstractMinecart carrinho) || !carrinho.getCurrentBlockPosOrRailBelow().equals(onde)) return;
        RailShape forma = estado.getValue(SHAPE);
        boolean x = forma == RailShape.EAST_WEST;
        if (!x && forma != RailShape.NORTH_SOUTH) return;
        Vec3 anda = carrinho.getDeltaMovement();
        double v = x ? anda.x : anda.z;
        switch (this.tipo) {
            case REDSTONE -> {
                if (v != 0.0 && Math.abs(v) < 2.0) carrinho.setDeltaMovement(x ? anda.multiply(1.1, 1.0, 1.0) : anda.multiply(1.0, 1.0, 1.1));
            }
            case IRON -> {
                if (v == 0.0) return;
                double volta = -v * 0.5;
                carrinho.setDeltaMovement(x ? new Vec3(volta, anda.y, anda.z) : new Vec3(anda.x, anda.y, volta));
                double fora = volta < 0.0 ? -0.02 : 1.02;
                if (x) carrinho.setPos(onde.getX() + fora, carrinho.getY(), carrinho.getZ());
                else carrinho.setPos(carrinho.getX(), carrinho.getY(), onde.getZ() + fora);
            }
            case GOLD -> this.salta(level, onde, carrinho, x, v);
        }
    }

    private void salta(Level level, BlockPos onde, AbstractMinecart carrinho, boolean x, double v) {
        if (v == 0.0) return;
        long agora = level.getGameTime();
        Long antes = SALTOS.get(carrinho);
        if (antes != null && agora - antes <= 100L) return;
        int passo = v > 0.0 ? 1 : -1;
        for (int i = 1; i <= 8; i++) {
            BlockPos lá = x ? onde.offset(passo * i, 0, 0) : onde.offset(0, 0, passo * i);
            BlockState aquele = level.getBlockState(lá);
            if (!(aquele.getBlock() instanceof InlayBlock outra) || outra.tipo != Kind.GOLD) continue;
            RailShape forma = aquele.getValue(SHAPE);
            // o original olhava o metadado num lugar trocado; o que ele queria era um trecho reto do outro lado
            if (forma != RailShape.EAST_WEST && forma != RailShape.NORTH_SOUTH) return;
            level.playSound(null, lá, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.playSound(null, carrinho.getX(), carrinho.getY(), carrinho.getZ(), SoundEvents.ENDERMAN_TELEPORT,
                    SoundSource.BLOCKS, 1.0f, 1.0f);
            carrinho.setPos(lá.getX() + 0.5, lá.getY(), lá.getZ() + 0.5);
            SALTOS.put(carrinho, agora);
            return;
        }
    }
}
