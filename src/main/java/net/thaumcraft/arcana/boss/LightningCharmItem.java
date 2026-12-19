package net.thaumcraft.arcana.boss;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Amuleto do Raio</b>: o {@code ItemLightningCharm}. Agachado, o clique direito liga e desliga; ligado, ele
 * brilha e, em qualquer canto do inventário, puxa os itens soltos até dezesseis blocos de distância (cinco para
 * cima ou para baixo), sem erguê-los.
 *
 * <p>O original guardava o estado numa marca e mostrava o brilho só quando ligado, por cima do brilho do
 * encantamento; aqui o próprio brilho é o estado.
 */
public class LightningCharmItem extends GuardianRelicItem {
    public LightningCharmItem(String frase, Properties propriedades) {
        super(frase, propriedades.stacksTo(1).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false));
    }

    public static boolean isActive(ItemStack coisa) {
        return Boolean.TRUE.equals(coisa.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE));
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (!quem.isShiftKeyDown()) return InteractionResult.PASS;
        ItemStack coisa = quem.getItemInHand(mão);
        coisa.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, !isActive(coisa));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack coisa, ServerLevel level, Entity dono, @Nullable EquipmentSlot lugar) {
        if (isActive(coisa)) attract(level, dono);
    }

    /** O {@code attractItems}: cada item com meio segundo de vida é puxado para quem leva o amuleto. */
    public static void attract(ServerLevel level, Entity dono) {
        AABB área = new AABB(dono.getX() - 16.0, dono.getY() - 5.0, dono.getZ() - 16.0, dono.getX() + 16.0, dono.getY() + 5.0, dono.getZ() + 16.0);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, área)) {
            if (item.getAge() < 10) continue;
            Vec3 rumo = dono.position().subtract(item.position()).normalize().scale(0.35);
            if (rumo.y > 0.0) rumo = new Vec3(rumo.x, 0.0, rumo.z);
            item.push(rumo.x, rumo.y, rumo.z);
            item.setNoPickUpDelay();
            Vec3 anda = item.getDeltaMovement();
            item.setDeltaMovement(trava(anda.x, rumo.x), trava(anda.y, rumo.y), trava(anda.z, rumo.z));
        }
    }

    /** O original não deixava a rapidez passar do dobro do puxão. */
    private static double trava(double anda, double puxa) {
        return Math.abs(anda) > Math.abs(puxa * 2.0) ? puxa : anda;
    }
}
