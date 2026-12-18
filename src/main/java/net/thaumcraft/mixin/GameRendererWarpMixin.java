package net.thaumcraft.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.thaumcraft.client.WarpClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Os filtros de tela da distorção (os {@code ShaderGroup} do {@code RenderEventHandler}): depois do mundo desenhado, cada
 * poção ativa passa o seu por cima, na ordem do original.
 *
 * <p>No 26.4 o jogo monta a cada quadro, no {@code update}, a lista dos efeitos de tela que quer (o do espectador, os
 * do jogador) e os aplica todos depois do mundo; aqui só se acrescentam os da distorção ao fim dessa lista.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererWarpMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void thaumcraft$warpShaders(DeltaTracker deltaTracker, CallbackInfo info) {
        ((GameRenderer) (Object) this).getRequestedPostEffects().addAll(WarpClient.activeShaders());
    }
}
