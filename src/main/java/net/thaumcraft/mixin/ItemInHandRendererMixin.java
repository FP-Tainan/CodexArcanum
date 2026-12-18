package net.thaumcraft.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.client.render.ThaumometerFirstPerson;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O thaumômetro na mão principal, em primeira pessoa: em vez do item comum, o desenhista do original
 * ({@link ThaumometerFirstPerson}), com as duas mãos na moldura e a mira escrita no vidro.
 *
 * <p>No 26.4 o {@code ItemInHandRenderer} virou {@code FirstPersonHandsAndItemsRenderer}, que desenha a partir dos
 * estados extraídos do jogador em vez do próprio jogador.
 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void thaumcraft$thaumometer(PlayerRenderState player, FirstPersonHandsAndItemsRenderState hands,
                                        float partial, float pitch, InteractionHand hand, float swing, ItemStack stack,
                                        float equip, PoseStack pose, SubmitNodeCollector collector,
                                        int light, CallbackInfo info) {
        if (hand != InteractionHand.MAIN_HAND || !ThaumometerFirstPerson.is(stack) || hands.isScoping) return;
        ThaumometerFirstPerson.submit(player, hands, partial, swing, equip, pose, collector, light);
        info.cancel();
    }
}
