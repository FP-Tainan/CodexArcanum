package net.thaumcraft.arcana.mob;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaItems;

/**
 * O que os dois magos dividem: o livro na mão, que diz de que tamanho é o ataque, e a escolha do livro de quem
 * nasce sozinho, pela média dos níveis de quem joga perto.
 */
final class Mages {
    private Mages() {
    }

    /** O tomo de afinidade na mão, com a ordem de metadados do {@code ItemAffinityBook}. */
    static void segura(Mob mago, Affinity qual) {
        mago.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ArcanaItems.AFFINITY_TOMES.get(qual)));
        mago.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }

    /**
     * O livro de quem nasce sozinho: o sorteio do {@code getCanSpawnHere}. Acima de 60 o forte, acima de 30 o
     * normal, sobre o dobro da média.
     */
    static int livro(RandomSource sorte, int média) {
        if (média <= 0) return sorte.nextInt(100) < 10 ? 1 : 0;
        int dado = sorte.nextInt(média * 2);
        if (dado > 60) return 2;
        return dado > 30 ? 1 : 0;
    }
}
