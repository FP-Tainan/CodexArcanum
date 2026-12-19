package net.thaumcraft.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.thaumcraft.arcana.Talents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O <b>Movimento ao Conjurar</b>: o pedaço do {@code SpellBase.onUpdate} do Ars Magica 2 que multiplica o andar de
 * quem segura um feitiço por dois e meio.
 *
 * <p>O jogo deixa quem usa um item com um quinto da velocidade. O original desfazia isso multiplicando o andar
 * depois. Aqui se mexe direto no número que o jogo usa para a lentidão, que dá no mesmo.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerSpellMotionMixin {
    @Inject(method = "itemUseSpeedMultiplier", at = @At("RETURN"), cancellable = true)
    private void thaumcraft$andaConjurando(CallbackInfoReturnable<Float> info) {
        LocalPlayer quem = (LocalPlayer) (Object) this;
        info.setReturnValue(Talents.useSpeed(quem, quem.getUseItem(), info.getReturnValue()));
    }
}
