package net.thaumcraft.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.boss.GuardianRelics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** <b>De ponta-cabeça, o pulo é para baixo</b>: quem anda no teto com as Botas do Fim pula para longe dele. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEnderBootsMixin {
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void thaumcraft$puloAoContrário(CallbackInfo info) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!GuardianRelics.flipped(self)) return;
        Vec3 anda = self.getDeltaMovement();
        self.setDeltaMovement(anda.x, -Math.abs(anda.y), anda.z);
    }
}
