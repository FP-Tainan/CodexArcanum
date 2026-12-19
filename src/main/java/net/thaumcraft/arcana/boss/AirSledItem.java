package net.thaumcraft.arcana.boss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEntities;

/**
 * O item do <b>Trenó do Ar</b> ({@code ItemAirSled}): clicado num bloco, põe o trenó ali, meio bloco acima de onde
 * se clicou, e sai da mão.
 */
public class AirSledItem extends GuardianRelicItem {
    public AirSledItem(String frase, Properties propriedades) {
        super(frase, propriedades.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext contexto) {
        if (!(contexto.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        AirSledEntity trenó = ArcanaEntities.AIR_SLED.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (trenó == null) return InteractionResult.FAIL;
        Vec3 onde = contexto.getClickLocation();
        trenó.snapTo(onde.x, onde.y + 0.5, onde.z, contexto.getRotation(), 0.0f);
        level.addFreshEntity(trenó);
        ItemStack pilha = contexto.getItemInHand();
        if (contexto.getPlayer() != null) contexto.getPlayer().setItemInHand(contexto.getHand(), ItemStack.EMPTY);
        else pilha.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
