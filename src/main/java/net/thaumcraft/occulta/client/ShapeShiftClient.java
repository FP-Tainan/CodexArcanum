package net.thaumcraft.occulta.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.thaumcraft.occulta.shift.ShapeShift;

/**
 * A <b>tecla de mudar de forma</b>, do lado de quem joga: apertada, manda o recado; agachado, o recado diz que
 * está agachado. Quem decide o que acontece é o servidor ({@link ShapeShift}).
 */
public final class ShapeShiftClient {
    /** A tecla, no R de saída; muda-se nos controles, na parte de diversos. */
    public static final KeyMapping TECLA = new KeyMapping("key.thaumcraft.shape_shift",
            com.mojang.blaze3d.platform.InputConstants.KEY_R, KeyMapping.Category.MISC);

    private ShapeShiftClient() {
    }

    public static void init() {
        KeyMappingHelper.registerKeyMapping(TECLA);
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (TECLA.consumeClick()) {
                if (minecraft.player == null || minecraft.gui.screen() != null) continue;
                ClientPlayNetworking.send(new ShapeShift.Muda(minecraft.player.isShiftKeyDown()));
            }
        });
    }
}
