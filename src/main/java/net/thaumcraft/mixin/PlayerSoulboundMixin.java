package net.thaumcraft.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.thaumcraft.arcana.armor.Imbuements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * <b>Presa à Alma</b>: antes de quem morre largar o que tem, sai da mochila o que é preso a ele — pelo
 * encantamento, ou pela imbuição de uma peça —, e volta com quem acorda.
 */
@Mixin(Player.class)
public abstract class PlayerSoulboundMixin {
    @Inject(method = "dropEquipment", at = @At("HEAD"))
    private void thaumcraft$soulbound(ServerLevel level, CallbackInfo info) {
        Imbuements.keepSoulbound((Player) (Object) this);
    }
}
