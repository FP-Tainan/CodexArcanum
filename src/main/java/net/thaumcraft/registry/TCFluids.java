package net.thaumcraft.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.fluid.LiquidDeathFluid;
import net.thaumcraft.fluid.PurifyingFluid;
import net.thaumcraft.fluid.ThaumFluid;

/**
 * Os fluidos do Thaumcraft 4.2.3.5: o purificante e a morte líquida. No 26.4 cada um é um objeto só, e a fonte e a
 * parte que corre são estados dele.
 */
public final class TCFluids {
    public static final FlowingFluid PURIFYING = Registry.register(BuiltInRegistries.FLUID, Thaumcraft.id("purifying_fluid"),
            new PurifyingFluid(ThaumFluid.properties(Thaumcraft.id("bucket_pure"))));
    public static final FlowingFluid DEATH = Registry.register(BuiltInRegistries.FLUID, Thaumcraft.id("liquid_death"),
            new LiquidDeathFluid(ThaumFluid.properties(Thaumcraft.id("bucket_death"))));

    private TCFluids() {
    }

    public static void init() {
    }
}
