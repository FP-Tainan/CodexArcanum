package net.thaumcraft.arcana.keystone;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEffects;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * As runas de cada um, à <b>Visão Verdadeira</b>: quem está sob ela e olha para outro jogador vê, acima da barra,
 * as três runas que o Retorno pede para chamá-lo.
 */
public final class RuneSight {
    /** Quão longe se lê as runas de alguém. */
    public static final double RANGE = 32.0;

    private RuneSight() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 10 != 0) return;
            for (ServerPlayer quem : server.getPlayerList().getPlayers()) {
                if (!quem.hasEffect(ArcanaEffects.TRUE_SIGHT)) continue;
                ServerPlayer outro = lookedAt(quem);
                if (outro != null) quem.sendOverlayMessage(describe(outro));
            }
        });
    }

    /** O jogador para quem se está olhando, à vista e a até 32 blocos. */
    public static @Nullable ServerPlayer lookedAt(ServerPlayer quem) {
        Vec3 olho = quem.getEyePosition();
        Vec3 olhar = quem.getViewVector(1.0f);
        ServerPlayer melhor = null;
        double perto = Double.MAX_VALUE;
        for (ServerPlayer outro : quem.level().players()) {
            if (outro == quem || outro.isSpectator()) continue;
            Vec3 até = outro.getBoundingBox().getCenter().subtract(olho);
            double distância = até.length();
            if (distância > RANGE || distância < 0.01) continue;
            if (até.normalize().dot(olhar) < 0.985) continue;
            if (!quem.hasLineOfSight(outro)) continue;
            if (distância < perto) {
                perto = distância;
                melhor = outro;
            }
        }
        return melhor;
    }

    /** "As runas de Fulano: Vermelha, Azul, Verde". */
    public static Component describe(ServerPlayer outro) {
        List<ItemStack> runas = Keystones.playerRunes(outro.getUUID());
        return Component.translatable("tc.spell.rune_combo", outro.getDisplayName(), runas.get(0).getHoverName(),
                runas.get(1).getHoverName(), runas.get(2).getHoverName());
    }
}
