package net.thaumcraft.arcana.utility;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.SkillData;
import net.thaumcraft.arcana.SkillTree;

/**
 * Os <b>Orbes do Infinito</b>: as metas 17, 18 e 19 do {@code ItemRune}. Cada um é um ponto de perícia de
 * presente, da cor dele, que se soma aos que o nível dá.
 *
 * <p>Só funciona em quem já é mago — nível um para cima. Quem ainda não é fica vesgo de tanto olhar para o orbe,
 * e o orbe continua na mão.
 *
 * <p>Os azuis e os verdes saem dos baús de masmorra, mina, pirâmide, templo e fortaleza; os vermelhos, só da
 * biblioteca da fortaleza. E os guardiões deixam cair um de cada cor quando morrem.
 */
public class InfinityOrbItem extends Item {
    /** As dez falas de quem ainda não é mago. */
    public static final int FAILS = 10;

    private final SkillTree.Point point;

    public InfinityOrbItem(SkillTree.Point point, Properties properties) {
        super(properties);
        this.point = point;
    }

    public SkillTree.Point point() {
        return this.point;
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        ItemStack orbe = quem.getItemInHand(mão);
        if (Mana.of(quem).level() <= 0) {
            if (level.isClientSide()) {
                quem.sendSystemMessage(Component.translatable("tc.infinity_orb.fail" + level.getRandom().nextInt(FAILS)));
            }
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            SkillData.set(quem, SkillData.of(quem).withBonus(this.point));
            quem.sendSystemMessage(Component.translatable("tc.infinity_orb." + this.point.name().toLowerCase(java.util.Locale.ROOT)));
            orbe.consume(1, quem);
        }
        return InteractionResult.SUCCESS;
    }
}
