package net.thaumcraft.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Combustível no 26.4. O {@code level.fuelValues()} saiu: o tempo de queima virou o componente
 * {@link DataComponents#COOKING_FUEL} do item, que pode depender do bloco que queima (o carvão dura metade no
 * alto-forno). Aqui ele é resolvido como numa fornalha comum, com a máquina no papel do bloco.
 */
public final class Fuel {
    private Fuel() {
    }

    /** O componente de um combustível que arde sempre o mesmo tanto, na velocidade de sempre. */
    public static CookingFuel burning(int ticks) {
        return new CookingFuel(new ResolvableInt.Constant(ticks),
                ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER));
    }

    /** Se aquilo queima. Vale também no cliente, que não sabe resolver o tempo mas sabe se o item tem o componente. */
    public static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.COOKING_FUEL);
    }

    /** Batidas de queima de um item numa máquina; 0 se não for combustível ou se rodar no cliente. */
    public static int burnTime(Level level, BlockEntity machine, ItemStack stack) {
        if (!(level instanceof ServerLevel server)) return 0;
        return burnTime(server, machine.getBlockPos(), machine.getBlockState(), machine, stack);
    }

    /** Batidas de queima de um item como numa fornalha comum, sem máquina nenhuma (para as provas). */
    public static int burnTime(ServerLevel level, ItemStack stack) {
        BlockState furnace = Blocks.FURNACE.defaultBlockState();
        return burnTime(level, BlockPos.ZERO, furnace, new FurnaceBlockEntity(BlockPos.ZERO, furnace), stack);
    }

    private static int burnTime(ServerLevel level, BlockPos pos, BlockState state, BlockEntity machine, ItemStack stack) {
        CookingFuel fuel = stack.isEmpty() ? null : stack.get(DataComponents.COOKING_FUEL);
        if (fuel == null) return 0;
        LootContext context = new LootContext.Builder(new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.BLOCK_ENTITY, machine)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.CONTAINER, machine instanceof Container container ? container : new SimpleContainer(0))
                .create(LootContextParamSets.CONTAINER_PROCESS))
                .create(Optional.empty());
        return fuel.burnTime().get(context, 0);
    }
}
