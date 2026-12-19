package net.thaumcraft.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.keystone.AstralBarrierBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

/**
 * O pulo do enderman e o do fruto do coro passam pelo {@code randomTeleport}: é ali que a <b>Barreira Astral</b>
 * e a Distorção Astral os seguram, como o {@code onEndermanTeleport} do original segurava o
 * {@code EnderTeleportEvent}.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityAstralBarrierMixin {
    @Inject(method = "randomTeleport(DDDZLjava/util/function/Predicate;)Z", at = @At("HEAD"), cancellable = true)
    private void thaumcraft$astralBarrier(double x, double y, double z, boolean partículas, Predicate<BlockState> ruim,
                                          CallbackInfoReturnable<Boolean> cir) {
        LivingEntity quem = (LivingEntity) (Object) this;
        if (quem.level() instanceof ServerLevel servidor && AstralBarrierBlockEntity.blocks(servidor, quem, x, y, z)) {
            cir.setReturnValue(false);
        }
    }
}
