package net.thaumcraft.occulta.spirit;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.fluid.ThaumFluid;

/** Os dois líquidos do Ars Occulta. No 26.4 a fonte e a parte que corre são estados do mesmo fluido. */
public final class SpiritFluids {
    public static final FlowingFluid FLOWING_SPIRIT = Registry.register(BuiltInRegistries.FLUID,
            Thaumcraft.id("flowing_spirit"), new SpiritFluid.Spirit(ThaumFluid.properties(Thaumcraft.id("bucket_flowing_spirit"))));

    public static final FlowingFluid HOLLOW_TEARS = Registry.register(BuiltInRegistries.FLUID,
            Thaumcraft.id("hollow_tears"), new SpiritFluid.Tears(ThaumFluid.properties(Thaumcraft.id("bucket_hollow_tears"))));

    private SpiritFluids() {
    }

    public static void init() {
    }
}
