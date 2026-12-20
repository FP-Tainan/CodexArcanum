package net.thaumcraft.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.inventory.BaubleSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * As quatro casas de bijuteria na <b>aba de inventário do criativo</b>.
 *
 * <p>Essa aba monta as casas dela a partir das do inventário de sempre, e põe cada uma pela conta do número dela: as
 * nossas, que vêm no fim da lista, caíam pela conta <b>em cima da barra de baixo</b>, da segunda à quinta casa.
 * Desenhadas por cima dos itens da barra, elas embaralhavam o inventário do criativo. Aqui elas vão para o espaço
 * vazio à direita do boneco, duas a duas, nas mesmas alturas da armadura, com o mesmo quadro do inventário de sempre
 * ({@link InventoryScreenBaublesMixin}).
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryBaublesMixin {
    @org.spongepowered.asm.mixin.Unique
    private static final Identifier THAUMCRAFT$SHEET = Thaumcraft.id("textures/gui/expanded_inventory.png");

    /** Onde vão as quatro casas: duas colunas à direita do boneco, nas alturas da armadura. */
    @org.spongepowered.asm.mixin.Unique
    private static final int THAUMCRAFT$X = 136, THAUMCRAFT$Y = 6;

    @Shadow
    private static CreativeModeTab selectedTab;

    @org.spongepowered.asm.mixin.Unique
    private static int thaumcraft$x(int qual) {
        return THAUMCRAFT$X + qual % 2 * 18;
    }

    @org.spongepowered.asm.mixin.Unique
    private static int thaumcraft$y(int qual) {
        return THAUMCRAFT$Y + qual / 2 * 27;
    }

    /** Montada a aba, as quatro casas mudam de lugar. */
    @Inject(method = "selectTab", at = @At("TAIL"))
    private void thaumcraft$moveBaubles(CreativeModeTab aba, CallbackInfo info) {
        var menu = ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) (Object) this).getMenu();
        for (Slot casa : menu.slots) {
            if (!(casa instanceof CreativeSlotWrapperAccessor embrulho)) continue;
            if (!(embrulho.thaumcraft$target() instanceof BaubleSlot alvo)) continue;
            int qual = alvo.getContainerSlot();
            ((SlotPositionAccessor) casa).thaumcraft$setX(thaumcraft$x(qual));
            ((SlotPositionAccessor) casa).thaumcraft$setY(thaumcraft$y(qual));
        }
    }

    /** O quadro de cada casa, que a folha da aba não tem. */
    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void thaumcraft$baubleFrames(GuiGraphicsExtractor graphics, CallbackInfo info) {
        if (selectedTab == null || selectedTab.getType() != CreativeModeTab.Type.INVENTORY) return;
        int left = ((ContainerScreenHoverMixin) this).thaumcraft$leftPos();
        int top = ((ContainerScreenHoverMixin) this).thaumcraft$topPos();
        int[] folha = {7, 25, 25, 61};
        for (int qual = 0; qual < 4; qual++) {
            graphics.blit(GuiPipeline.TEXTURED, THAUMCRAFT$SHEET, left + thaumcraft$x(qual) - 1,
                    top + thaumcraft$y(qual) - 1, 79, folha[qual], 18, 18, 256, 256);
        }
    }
}
