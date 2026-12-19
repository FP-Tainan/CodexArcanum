package net.thaumcraft.arcana.boss;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Uma relíquia de Guardião: um item comum com a frase do original embaixo do nome, em ciano escuro. */
public class GuardianRelicItem extends Item {
    private final String frase;

    public GuardianRelicItem(String frase, Properties propriedades) {
        super(propriedades);
        this.frase = frase;
    }

    @Override
    public void appendHoverText(ItemStack coisa, TooltipContext contexto, TooltipDisplay mostra, Consumer<Component> linha,
                                TooltipFlag bandeira) {
        super.appendHoverText(coisa, contexto, mostra, linha, bandeira);
        linha.accept(Component.translatable(this.frase).withStyle(ChatFormatting.DARK_AQUA));
    }
}
