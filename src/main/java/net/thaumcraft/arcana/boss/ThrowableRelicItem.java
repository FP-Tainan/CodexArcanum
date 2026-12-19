package net.thaumcraft.arcana.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.mob.ArcanaMobs;

/**
 * As duas relíquias que se atiram: a <b>Foice da Natureza</b> ({@code ItemNatureGuardianSickle}) e o <b>Braço do
 * Inverno</b> ({@code ItemWinterGuardianArm}).
 *
 * <p>São armas (sete e seis de ataque a mais) e, com duzentos e cinquenta de mana (ou no criativo), o clique
 * direito as atira como o Guardião atirava: a arma sai da mão e volta sozinha. A foice, ao quebrar um bloco,
 * colhe as folhas em volta a cinco de mana cada; o braço congela quem ele acerta.
 */
public class ThrowableRelicItem extends GuardianRelicItem {
    /** A mana que custa atirar. */
    public static final float CUSTO = 250.0f;

    private final boolean braço;

    public ThrowableRelicItem(String frase, boolean braço, Properties propriedades) {
        super(frase, propriedades.stacksTo(1).attributes(ataque(braço ? 6.0 : 7.0)));
        this.braço = braço;
    }

    /** O {@code Weapon modifier} do original, mais o ritmo de espada de hoje. */
    private static ItemAttributeModifiers ataque(double dano) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, dano, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (ArcanaMobs.mana(quem) < CUSTO && !quem.isCreative()) return InteractionResult.FAIL;
        ItemStack coisa = quem.getItemInHand(mão);
        if (level instanceof ServerLevel servidor) {
            ThrownRelicEntity arma = this.braço ? ThrownRelicEntity.arm(servidor, quem, 1.25) : ThrownRelicEntity.sickle(servidor, quem, 1.25);
            servidor.addFreshEntity(arma.carrying(coisa));
            ArcanaMobs.setMana(quem, ArcanaMobs.mana(quem) - CUSTO);
        }
        quem.setItemInHand(mão, ItemStack.EMPTY);
        return InteractionResult.SUCCESS;
    }

    /** O braço: quem ele acerta fica congelado por três segundos. */
    @Override
    public void hurtEnemy(ItemStack coisa, LivingEntity alvo, LivingEntity quem) {
        if (this.braço) alvo.addEffect(new MobEffectInstance(ArcanaEffects.FROST_SLOW, 60, 3), quem);
    }

    /** A foice: quebrar um bloco colhe as folhas num cubo de três, a cinco de mana cada, até a mana acabar. */
    @Override
    public boolean mineBlock(ItemStack coisa, Level level, BlockState estado, BlockPos onde, LivingEntity quem) {
        if (this.braço || !(level instanceof ServerLevel servidor)) return false;
        for (BlockPos perto : BlockPos.betweenClosed(onde.offset(-1, -1, -1), onde.offset(1, 1, 1))) {
            if (ArcanaMobs.mana(quem) < 5.0f) return false;
            if (!servidor.getBlockState(perto).is(BlockTags.LEAVES)) continue;
            if (quem instanceof Player gente && !servidor.mayInteract(gente, perto)) continue;
            servidor.destroyBlock(perto, true, quem);
            ArcanaMobs.setMana(quem, ArcanaMobs.mana(quem) - 5.0f);
        }
        return false;
    }
}
