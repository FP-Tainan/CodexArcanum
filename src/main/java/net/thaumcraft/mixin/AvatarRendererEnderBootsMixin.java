package net.thaumcraft.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import net.thaumcraft.arcana.boss.GuardianRelics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * <b>Quem anda no teto se desenha de ponta-cabeça</b>: o mesmo giro que o jogo dá a quem se chama Dinnerbone, para
 * quem calça as Botas do Fim e virou o mundo. A gravidade virada vai para todos os clientes que o veem.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererEnderBootsMixin {
    @Inject(method = "isEntityUpsideDown(Lnet/minecraft/world/entity/Avatar;)Z", at = @At("HEAD"), cancellable = true)
    private void thaumcraft$deCabeçaParaBaixo(Avatar quem, CallbackInfoReturnable<Boolean> info) {
        if (GuardianRelics.flipped(quem)) info.setReturnValue(true);
    }
}
