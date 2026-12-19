package net.thaumcraft.arcana.utility;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.thaumcraft.arcana.power.PowerNode;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;

/**
 * O <b>Cajado do Magitécnico</b>: o {@code spellStaffMagitech}, o único dos cajados de feitiço do original que
 * chegou a ser registrado. Encostado num nó da rede de Etherium, diz quanto de cada tipo o nó tem.
 */
public class MagitechStaffItem extends Item {
    public MagitechStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext contexto) {
        if (!(contexto.getLevel().getBlockEntity(contexto.getClickedPos()) instanceof PowerNode nó)) return InteractionResult.PASS;
        if (!(contexto.getLevel() instanceof ServerLevel level) || contexto.getPlayer() == null) return InteractionResult.SUCCESS;
        PowerNodes rede = PowerNodes.of(level);
        for (PowerType tipo : nó.validPowerTypes()) {
            float quanto = rede.getPower(contexto.getClickedPos(), tipo);
            contexto.getPlayer().sendSystemMessage(Component.translatable("tc.magitech_staff.detected",
                    Component.translatable("tc.power." + tipo.getSerializedName()).withStyle(tipo.color()),
                    String.format(java.util.Locale.ROOT, "%.2f", quanto)));
        }
        return InteractionResult.CONSUME;
    }
}
