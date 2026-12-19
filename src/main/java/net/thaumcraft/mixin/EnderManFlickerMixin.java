package net.thaumcraft.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.flicker.FlickerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Quando um enderman se teletransporta, uma vez em cem fica para trás um <b>Flicker do Ender</b>: o
 * {@code onEnderTeleport} do {@code AMEventHandler}.
 */
@Mixin(Enderman.class)
public abstract class EnderManFlickerMixin {
    @Inject(method = "teleport(DDD)Z", at = @At("HEAD"))
    private void thaumcraft$leavesFlicker(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        Enderman ele = (Enderman) (Object) this;
        if (ele.level() instanceof ServerLevel servidor && servidor.getRandom().nextDouble() < FlickerEntity.ENDER_CHANCE
                && !net.thaumcraft.arcana.ArcanaEffects.blocksTeleport(ele)
                && net.thaumcraft.arcana.keystone.AstralBarrierBlockEntity.blocking(servidor, x, y, z, ele) == null) {
            FlickerEntity.spawn(servidor, new Vec3(ele.getX(), ele.getY(), ele.getZ()), Affinity.ENDER);
        }
    }
}
