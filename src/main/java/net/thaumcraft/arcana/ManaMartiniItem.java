package net.thaumcraft.arcana;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** O <b>Martini de Mana</b>: quinze segundos de Redução de Esgotamento. Batido, não mexido. */
public class ManaMartiniItem extends Item {
    public ManaMartiniItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack coisa, TooltipContext contexto, TooltipDisplay mostra,
                                Consumer<Component> linha, TooltipFlag bandeira) {
        super.appendHoverText(coisa, contexto, mostra, linha, bandeira);
        linha.accept(Component.translatable("tc.mana_martini.shaken").withStyle(ChatFormatting.GRAY));
    }
}
