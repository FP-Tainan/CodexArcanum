package net.thaumcraft.arcana.flicker;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

/**
 * Um <b>Foco de Flicker</b>: o {@code ItemFlickerFocus}. Posto num Habitat, diz o que ele faz. A dica conta se
 * precisa de Etherium, quanto gasta e de quanto em quanto tempo trabalha.
 */
public class FlickerFocusItem extends Item {
    private final String operator;

    public FlickerFocusItem(Properties properties, String operator) {
        super(properties);
        this.operator = operator;
    }

    public FlickerOperator operator() {
        return FlickerOperators.byName(this.operator);
    }

    @Override
    public void appendHoverText(ItemStack foco, TooltipContext contexto, TooltipDisplay mostra,
                                Consumer<Component> linha, TooltipFlag bandeira) {
        super.appendHoverText(foco, contexto, mostra, linha, bandeira);
        FlickerOperator qual = this.operator();
        if (qual == null) return;
        linha.accept(Component.translatable(qual.requiresPower() ? "tc.flicker.needs_power" : "tc.flicker.doesnt_need_power")
                .withStyle(ChatFormatting.GRAY));
        linha.accept(Component.translatable("tc.flicker.power_per_op", qual.powerPerOperation())
                .withStyle(ChatFormatting.GRAY));
        float segundos = qual.timeBetween(true, List.of()) / 20.0f;
        linha.accept(Component.translatable("tc.flicker.op_time", String.format("%.2f", segundos))
                .withStyle(ChatFormatting.GRAY));
    }
}
