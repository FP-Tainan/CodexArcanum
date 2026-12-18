package net.thaumcraft.naturalis.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.naturalis.BiomeSamplerItem;
import org.jetbrains.annotations.Nullable;


/**
 * A cor da terra que o Amostrador de Bioma guardou: o {@code getColorFromItemStack} dele, que pinta a segunda
 * camada da figura com a cor da folhagem daquela terra.
 */
public record BiomeTint() implements ItemTintSource {
    public static final MapCodec<BiomeTint> CODEC = MapCodec.unit(new BiomeTint());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
        return BiomeSamplerItem.colour(stack, 1);
    }

    @Override
    public MapCodec<BiomeTint> type() {
        return CODEC;
    }

    /** Põe no registro do cliente: no 26.4 essas listas viraram registros, e o campo que se abria sumiu. */
    public static void register() {
        net.minecraft.core.Registry.register(
                net.minecraft.client.core.registries.BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE,
                Thaumcraft.id("biome"), CODEC);
    }
}
