package net.thaumcraft.mortuorum;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.thaumcraft.occulta.vampire.Vampire;

/**
 * O <b>Pote de Sangue</b> do Necromancy, que um <b>vampiro</b> pode beber.
 *
 * <p>No original ele é só ingrediente. Aqui, quem é vampiro o bebe como bebe uma garrafa, e fica com o vidro.
 * O sangue do pote vem do balde, e o balde vem do chão: é sangue de bicho, e conta como sangue de bicho —
 * mantém vivo e não faz forte, então não passa de um quarto do teto ({@link Vampire#limiteDeBicho}). Com o
 * sangue já nesse ponto, o pote nem chega à boca.
 *
 * <p>Para quem não é vampiro, continua sendo só ingrediente.
 */
public class JarOfBloodItem extends Item {
    /** O que um pote dá: dez mordidas. */
    public static final int GOLE = 100;

    /** O tempo de beber, o de uma poção. */
    public static final int DEMORA = 32;

    public JarOfBloodItem(Properties properties) {
        super(properties);
    }

    /** Se este pode beber agora: é vampiro e ainda cabe sangue de bicho. */
    public static boolean podeBeber(Player quem) {
        return Vampire.é(quem) && Vampire.sangueDe(quem) < Vampire.limiteDeBicho(quem);
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (!podeBeber(quem)) return InteractionResult.PASS;
        quem.startUsingItem(mão);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pote, Level level, LivingEntity quemBebe) {
        if (!(quemBebe instanceof Player quem) || !(level instanceof ServerLevel)) return pote;
        if (!podeBeber(quem)) return pote;
        Vampire.bebeDeBicho(quem, GOLE);
        level.playSound(null, quem.getX(), quem.getY(), quem.getZ(), SoundEvents.GENERIC_DRINK.value(),
                SoundSource.PLAYERS, 0.5f, level.getRandom().nextFloat() * 0.1f + 0.9f);
        return net.minecraft.world.item.ItemUtils.createFilledResult(pote, quem, new ItemStack(Items.GLASS_BOTTLE));
    }

    @Override
    public int getUseDuration(ItemStack pote, LivingEntity quem) {
        return DEMORA;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack pote) {
        return ItemUseAnimation.DRINK;
    }
}
