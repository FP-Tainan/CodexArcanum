package net.thaumcraft.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.keystone.AstralBarrierBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A pérola do Fim que cai dentro de uma <b>Barreira Astral</b> se desfaz sem levar ninguém: o
 * {@code EnderTeleportEvent} da pérola, que o original cancelava.
 */
@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlBarrierMixin {
    @Inject(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", at = @At("HEAD"), cancellable = true)
    private void thaumcraft$astralBarrier(HitResult acerto, CallbackInfo ci) {
        ThrownEnderpearl pérola = (ThrownEnderpearl) (Object) this;
        if (!(pérola.level() instanceof ServerLevel servidor) || pérola.isRemoved()) return;
        if (!(pérola.getOwner() instanceof LivingEntity dono)) return;
        Vec3 onde = pérola.oldPosition();
        if (AstralBarrierBlockEntity.blocks(servidor, dono, onde.x, onde.y, onde.z)) {
            pérola.discard();
            ci.cancel();
        }
    }
}
