package net.thaumcraft.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.thaumcraft.arcana.armor.Imbuements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Os quatro lugares por onde as imbuições de armadura mexem em quem as veste: o {@code ArmorEventHandler}.
 *
 * <p>O <b>dano</b> passa pelas resistências e dá experiência às peças; a <b>queda</b> e o <b>pulo</b> são do
 * Pulo Alto; e a <b>água</b> é do Andar sobre a Água, que a faz firme como a lava é para o lavagante.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityImbuementMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
    private float thaumcraft$imbuedHurt(float dano, ServerLevel level, DamageSource fonte) {
        return Imbuements.hurt((LivingEntity) (Object) this, fonte, dano);
    }

    @ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double thaumcraft$imbuedFall(double distância) {
        return Imbuements.fall((LivingEntity) (Object) this, (float) distância);
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void thaumcraft$imbuedJump(CallbackInfo ci) {
        Imbuements.jump((LivingEntity) (Object) this);
    }

    @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
    private void thaumcraft$waterWalking(FluidState fluido, CallbackInfoReturnable<Boolean> volta) {
        if (Imbuements.walksOnWater((LivingEntity) (Object) this, fluido)) volta.setReturnValue(true);
    }
}
