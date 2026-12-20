package net.thaumcraft.mixin;

import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.Slot;
import net.thaumcraft.inventory.BaubleSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * O servidor aceita, no criativo, o que se põe nas <b>casas de bijuteria</b>.
 *
 * <p>No criativo é o cliente quem diz ao servidor o que ficou em cada casa, e o servidor só aceita as casas do
 * inventário do próprio jogo (da 1 à 45). As quatro nossas vêm depois: o que se vestia nelas no criativo não chegava
 * ao servidor, e o inventário ficava diferente dos dois lados — o item sumia ou voltava. Aqui elas passam também, com
 * a mesma regra de cada casa: só a peça certa entra.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerCreativeBaublesMixin {
    @Shadow
    public ServerPlayer player;

    @ModifyVariable(method = "handleSetCreativeModeSlot", at = @At("STORE"), ordinal = 1)
    private boolean thaumcraft$baubleSlotsToo(boolean valida, ServerboundSetCreativeModeSlotPacket recado) {
        if (valida) return true;
        int casa = recado.slotNum();
        var menu = this.player.inventoryMenu;
        if (casa <= 45 || casa >= menu.slots.size()) return false;
        Slot ali = menu.getSlot(casa);
        return ali instanceof BaubleSlot && (recado.itemStack().isEmpty() || ali.mayPlace(recado.itemStack()));
    }
}
