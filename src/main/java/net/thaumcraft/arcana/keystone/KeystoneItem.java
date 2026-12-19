package net.thaumcraft.arcana.keystone;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A <b>Pedra-Chave</b>: o {@code ItemKeystone}.
 *
 * <p>Guarda três runas. Agachado e usando, abre-se a pedra para trocá-las; a dica diz quais são.
 *
 * <p><b>Desvio declarado.</b> O original tinha uma lista de combinações com nome, salvas na pedra, e a bolsa de
 * runas encaixada na tela. A lista não veio: a pedra guarda uma combinação só, a que está nela.
 */
public class KeystoneItem extends Item {
    public KeystoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (!quem.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            int casa = mão == InteractionHand.MAIN_HAND ? quem.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
            quem.openMenu(new SimpleMenuProvider((id, mochila, gente) -> new KeystoneMenus.Stone(id, mochila, casa),
                    Component.translatable("container.thaumcraft.keystone")));
        }
        return InteractionResult.SUCCESS;
    }

    /** A dica conta como abrir, e as runas. */
    @Override
    public void appendHoverText(ItemStack pedra, TooltipContext contexto, net.minecraft.world.item.component.TooltipDisplay mostra,
                                java.util.function.Consumer<Component> linha, net.minecraft.world.item.TooltipFlag bandeira) {
        super.appendHoverText(pedra, contexto, mostra, linha, bandeira);
        linha.accept(Component.translatable("tc.keystone.open").withStyle(ChatFormatting.GRAY));
        linha.accept(Component.translatable("tc.keystone.runes", Keystones.describe(Keystones.runesOf(pedra)))
                .withStyle(ChatFormatting.GRAY));
    }
}
