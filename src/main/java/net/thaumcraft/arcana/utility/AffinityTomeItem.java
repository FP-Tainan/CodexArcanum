package net.thaumcraft.arcana.utility;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.AffinityData;

import java.util.EnumMap;
import java.util.Map;

/**
 * Os <b>Tomos de Afinidade</b>: o {@code ItemAffinityBook}, onze metadados que aqui são onze itens.
 *
 * <p>O de uma Afinidade dá <b>vinte</b> nela — e tira das vizinhas e da oposta, como qualquer feitiço faria. O
 * geral faz o contrário: <b>destranca</b> quem já tinha trancado e tira vinte de todas. Gasta-se um por uso.
 *
 * <p>No original eles não têm receita nem saem de baú nenhum: só se acham no criativo. Aqui também.
 */
public class AffinityTomeItem extends Item {
    /** Os vinte do original, de uma escala que vai a cem. */
    public static final float AMOUNT = 20.0f;

    private final Affinity affinity;

    public AffinityTomeItem(Affinity affinity, Properties properties) {
        super(properties);
        this.affinity = affinity;
    }

    public Affinity affinity() {
        return this.affinity;
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        ItemStack tomo = quem.getItemInHand(mão);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        AffinityData agora = AffinityData.of(quem);
        if (this.affinity == Affinity.NONE) {
            var novas = new EnumMap<Affinity, Float>(Affinity.class);
            for (Affinity qual : Affinity.values()) {
                if (qual == Affinity.NONE) continue;
                novas.put(qual, Math.max(0.0f, agora.raw(qual) - AMOUNT));
            }
            AffinityData.set(quem, new AffinityData(Map.copyOf(novas), agora.falloff(), false));
        } else {
            AffinityData.set(quem, agora.increment(this.affinity, AMOUNT));
        }
        tomo.consume(1, quem);
        return InteractionResult.CONSUME;
    }

}
