package net.thaumcraft.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.boss.GuardianRelics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * <b>Com as Botas do Fim, o teto é chão</b>: quem anda de ponta-cabeça bate no teto subindo, e é essa batida que o
 * jogo tem de contar como pisar. Sem isto ele ficaria colado no teto sem conseguir andar nem pular, escorregando
 * como no ar.
 */
@Mixin(Entity.class)
public abstract class EntityEnderBootsMixin {
    @Unique
    private double thaumcraft$sobe;

    @Inject(method = "move", at = @At("HEAD"))
    private void thaumcraft$guardaORumo(MoverType tipo, Vec3 rumo, CallbackInfo info) {
        this.thaumcraft$sobe = rumo.y;
    }

    @ModifyArg(method = "move", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;setOnGroundWithMovement(ZZLnet/minecraft/world/phys/Vec3;)V"), index = 0)
    private boolean thaumcraft$tetoÉChão(boolean noChão) {
        Entity self = (Entity) (Object) this;
        if (!GuardianRelics.flipped(self)) return noChão;
        return self.verticalCollision && this.thaumcraft$sobe > 0.0;
    }
}
