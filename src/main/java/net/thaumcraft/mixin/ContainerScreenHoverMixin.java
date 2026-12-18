package net.thaumcraft.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** A casa sob o cursor (no 26.4 um widget, com a casa dentro), que a tela guarda para si: é dela que sai o item cujos aspectos aparecem com o agachar. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenHoverMixin {
    @Invoker("getHoveredSlot")
    SlotWidget thaumcraft$hoveredSlot();

    @Accessor("leftPos")
    int thaumcraft$leftPos();

    @Accessor("topPos")
    int thaumcraft$topPos();
}
