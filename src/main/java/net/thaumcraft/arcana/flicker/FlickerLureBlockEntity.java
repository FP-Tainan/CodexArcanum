package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;

/**
 * A <b>Isca de Flicker</b>: o {@code TileEntityFlickerLure} do original.
 *
 * <p>Com sinal de redstone e cem de Etherium guardados, tem meio por cento de chance por batida de chamar um
 * Flicker, que aparece um bloco e meio acima dela. Cada chamada gasta os cem.
 */
public class FlickerLureBlockEntity extends PoweredBlockEntity {
    public static final int CAPACITY = 200;
    public static final int CHARGE_RATE = 5;
    public static final float COST = 100.0f;
    public static final double CHANCE = 0.005;

    public FlickerLureBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.FLICKER_LURE_ENTITY, onde, feitio, CAPACITY);
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        if (!level.hasNeighborSignal(this.getBlockPos()) || level.getRandom().nextDouble() >= CHANCE) return;
        this.lure(level);
    }

    /** Chama um Flicker, se houver Etherium. Diz se chamou. */
    public boolean lure(ServerLevel level) {
        PowerNodes rede = PowerNodes.of(level);
        if (!rede.checkPower(this.getBlockPos(), COST)) return false;
        BlockPos acima = this.getBlockPos().above();
        Affinity qual = FlickerEntity.affinityFor(level, acima, level.getRandom());
        if (qual == null) {
            // o construtor do original sorteava entre as nove primeiras afinidades
            qual = Affinity.values()[1 + level.getRandom().nextInt(Affinity.values().length - 2)];
        }
        FlickerEntity.spawn(level, Vec3.atBottomCenterOf(this.getBlockPos()).add(0.0, 1.5, 0.0), qual);
        PowerType maior = rede.getHighestPowerType(this.getBlockPos());
        if (maior != null) rede.consumePower(this.getBlockPos(), this, maior, COST);
        return true;
    }
}
