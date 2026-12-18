package net.thaumcraft.client.render;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.item.SinisterStoneItem;
import org.jetbrains.annotations.Nullable;


/** A pedra sinistra acesa: a condição do modelo do item ({@code thaumcraft:sinister_active}). */
public record SinisterActive() implements ConditionalItemModelProperty {
    public static final MapCodec<SinisterActive> CODEC = MapCodec.unit(new SinisterActive());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext context) {
        return level != null && entity != null && SinisterStoneItem.active(level, entity);
    }

    @Override
    public MapCodec<SinisterActive> type() {
        return CODEC;
    }

    /** Põe no registro do cliente: no 26.4 essas listas viraram registros, e o campo que se abria sumiu. */
    public static void register() {
        net.minecraft.core.Registry.register(
                net.minecraft.client.core.registries.BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
                Thaumcraft.id("sinister_active"), CODEC);
    }
}
