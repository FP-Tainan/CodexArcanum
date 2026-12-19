package net.thaumcraft.arcana.client;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.armor.Imbuement;
import net.thaumcraft.arcana.armor.Imbuements;

import java.util.Locale;

/**
 * O que a dica de uma peça de vestir conta: a experiência que ela juntou, o nível, e as imbuições. É o
 * {@code onItemTooltip} do {@code AMClientEventHandler}, e como lá só aparece com o Shift apertado.
 *
 * <p><b>Desvio declarado.</b> O original escreve isso em <b>toda</b> peça de armadura, mesmo nunca usada; aqui
 * só nas que já juntaram alguma coisa.
 */
public final class ImbuementTooltip {
    private ImbuementTooltip() {
    }

    public static void init() {
        ItemTooltipCallback.EVENT.register((pilha, contexto, tipo, linhas) -> {
            if (!has(pilha)) return;
            if (!Minecraft.getInstance().hasShiftDown()) {
                linhas.add(Component.translatable("tc.imbuement.shift").withStyle(ChatFormatting.DARK_GRAY));
                return;
            }
            linhas.add(Component.translatable("tc.imbuement.xp", String.format(Locale.ROOT, "%.2f", Imbuements.xp(pilha)))
                    .withStyle(ChatFormatting.GRAY));
            linhas.add(Component.translatable("tc.imbuement.level", Imbuements.level(pilha)).withStyle(ChatFormatting.GRAY));
            for (String id : Imbuements.list(pilha)) {
                Imbuement qual = Imbuement.byId(id);
                if (qual != null) linhas.add(Component.translatable(qual.key()).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        });
    }

    private static boolean has(ItemStack pilha) {
        return Imbuements.slotOf(pilha) != null
                && (pilha.has(ArcanaComponents.ARMOR_XP) || pilha.has(ArcanaComponents.IMBUEMENTS));
    }
}
