package net.thaumcraft.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.occulta.rite.PriorIncarnation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A outra metade do carimbo da morte ({@link PlayerDeathDropsMixin}): no 26.4 o inventário e a armadura de quem
 * morre caem pelo {@code createItemStackToDrop}, que é do {@code LivingEntity}; enquanto o jogador está morrendo,
 * cada coisa que cai leva o número dele.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDeathStampMixin {
    @Inject(method = "createItemStackToDrop", at = @At("HEAD"))
    private void thaumcraft$carimbaOQueCai(ItemStack oquê, boolean espalha, boolean jogou,
                                           CallbackInfoReturnable<ItemEntity> saída) {
        if (PriorIncarnation.morrendo != (Object) this) return;
        PriorIncarnation.carimba(oquê, PriorIncarnation.morrendo);
    }
}
