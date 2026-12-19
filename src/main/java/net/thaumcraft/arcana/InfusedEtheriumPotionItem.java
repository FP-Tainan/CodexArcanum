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
 * A <b>Poção de Etherium Infundido</b>: o {@code ItemLiquidEssenceBottle} do original.
 *
 * <p>Dá a Mana Máxima II por cinco minutos, e o teto da mana sobe metade. Não se bebe outra enquanto a primeira
 * durar.
 */
public class InfusedEtheriumPotionItem extends Item {
    public static final int TICKS = 6000;
    public static final int LEVEL = 1;

    public InfusedEtheriumPotionItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (quem.hasEffect(ArcanaEffects.MANA_BOOST)) return InteractionResult.FAIL;
        return super.use(level, quem, mão);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack coisa, Level level, LivingEntity quem) {
        if (!level.isClientSide()) {
            quem.addEffect(new MobEffectInstance(ArcanaEffects.MANA_BOOST, TICKS, LEVEL));
            // o teto sobe na hora, sem esperar o relógio da mana
            if (quem instanceof Player gente) {
                Mana.set(gente, Mana.of(gente).withBoost(ArcanaEffects.manaBoost(gente)));
            }
        }
        return super.finishUsingItem(coisa, level, quem);
    }
}
