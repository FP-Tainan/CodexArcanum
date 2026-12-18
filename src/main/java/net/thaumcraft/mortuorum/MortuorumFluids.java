package net.thaumcraft.mortuorum;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.fluid.ThaumFluid;

/** O fluido do Ars Mortuorum: o sangue. No 26.4 a fonte e a parte que corre são estados do mesmo fluido. */
public final class MortuorumFluids {
    public static final FlowingFluid BLOOD = Registry.register(BuiltInRegistries.FLUID, Thaumcraft.id("blood"),
            new BloodFluid(ThaumFluid.properties(Thaumcraft.id("bucket_blood"))));

    private MortuorumFluids() {
    }

    public static void init() {
    }
}
