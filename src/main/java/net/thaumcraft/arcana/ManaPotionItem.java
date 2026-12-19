package net.thaumcraft.arcana;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * As <b>Poções de Mana</b>: o {@code ItemManaPotion} do Ars Magica 2.
 *
 * <p>Cinco, da menor à lendária. Cada uma devolve uma porção de mana na hora e deixa a Regeneração de Mana por um
 * tempo. Não se bebe com a mana cheia. Bebida, deixa o frasco vazio.
 */
public class ManaPotionItem extends Item {
    /** Os números do original, por poção. */
    public enum Tier {
        LESSER("lesser", 100.0f, 0, 600),
        STANDARD("standard", 250.0f, 0, 1200),
        GREATER("greater", 2000.0f, 1, 1800),
        EPIC("epic", 5000.0f, 1, 2400),
        LEGENDARY("legendary", 10000.0f, 2, 3000);

        public final String name;
        public final float mana;
        public final int regenLevel;
        public final int regenTicks;

        Tier(String name, float mana, int regenLevel, int regenTicks) {
            this.name = name;
            this.mana = mana;
            this.regenLevel = regenLevel;
            this.regenTicks = regenTicks;
        }
    }

    private final Tier tier;

    public ManaPotionItem(Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
    }

    public Tier tier() {
        return this.tier;
    }

    /** Só se bebe com a mana abaixo do teto, como no original. */
    static boolean thirsty(Player quem) {
        Mana conta = Mana.of(quem);
        return quem.hasInfiniteMaterials() || conta.mana() < conta.maxMana();
    }

    /** O que uma poção daquele grau faz em quem a bebe. */
    public static void drink(LivingEntity quem, Tier qual) {
        if (quem.level().isClientSide()) return;
        if (quem instanceof Player gente) {
            Mana conta = Mana.of(gente);
            Mana.set(gente, conta.withMana(conta.mana() + qual.mana));
        }
        quem.addEffect(new MobEffectInstance(ArcanaEffects.MANA_REGEN, qual.regenTicks, qual.regenLevel));
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (!thirsty(quem)) return InteractionResult.FAIL;
        return super.use(level, quem, mão);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack coisa, Level level, LivingEntity quem) {
        drink(quem, this.tier);
        return super.finishUsingItem(coisa, level, quem);
    }
}
