package net.thaumcraft.arcana;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * O <b>Feixe de Poções de Mana</b>: o {@code ItemManaPotionBundle} do original.
 *
 * <p>Três poções iguais amarradas com um barbante. Cada gole é uma poção inteira e devolve um frasco; o terceiro
 * devolve também o barbante. O Escudo de Mana na ampulheta pede um feixe lendário cheio.
 */
public class ManaPotionBundleItem extends Item {
    /** Três poções por feixe. */
    public static final int USES = 3;

    private final ManaPotionItem.Tier tier;

    public ManaPotionBundleItem(Properties properties, ManaPotionItem.Tier tier) {
        super(properties);
        this.tier = tier;
    }

    public ManaPotionItem.Tier tier() {
        return this.tier;
    }

    /** Quantos goles sobram. */
    public static int uses(ItemStack feixe) {
        return USES - feixe.getDamageValue();
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (!ManaPotionItem.thirsty(quem)) return InteractionResult.FAIL;
        return super.use(level, quem, mão);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack feixe, Level level, LivingEntity quem) {
        ManaPotionItem.drink(quem, this.tier);
        if (level.isClientSide()) return feixe;

        int sobra = uses(feixe) - 1;
        if (quem instanceof Player gente) dá(gente, new ItemStack(Items.GLASS_BOTTLE));
        if (sobra <= 0) return new ItemStack(Items.STRING);
        feixe.setDamageValue(USES - sobra);
        return feixe;
    }

    private static void dá(Player quem, ItemStack coisa) {
        if (!quem.getInventory().add(coisa)) quem.drop(coisa, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    @Override
    public void appendHoverText(ItemStack feixe, TooltipContext contexto, TooltipDisplay mostra,
                                Consumer<Component> linha, TooltipFlag bandeira) {
        super.appendHoverText(feixe, contexto, mostra, linha, bandeira);
        linha.accept(Component.translatable("tc.mana_potion_bundle.uses", uses(feixe))
                .withStyle(ChatFormatting.GRAY));
    }
}
