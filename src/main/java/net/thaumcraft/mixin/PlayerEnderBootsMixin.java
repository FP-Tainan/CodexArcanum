package net.thaumcraft.mixin;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.thaumcraft.arcana.boss.GuardianRelics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * <b>De ponta-cabeça, os olhos ficam embaixo</b>: pendurado no teto com as Botas do Fim, a cabeça do jogador está na
 * parte de baixo da caixa dele, e a câmera desce junto. A caixa não muda de tamanho.
 */
@Mixin(net.minecraft.world.entity.Avatar.class)
public abstract class PlayerEnderBootsMixin {
    @Inject(method = "getDefaultDimensions", at = @At("RETURN"), cancellable = true)
    private void thaumcraft$olhosEmbaixo(Pose pose, CallbackInfoReturnable<EntityDimensions> info) {
        if (!(((Object) this) instanceof Player self) || !GuardianRelics.flipped(self)) return;
        EntityDimensions tamanho = info.getReturnValue();
        info.setReturnValue(tamanho.withEyeHeight(tamanho.height() - tamanho.eyeHeight()));
    }
}
