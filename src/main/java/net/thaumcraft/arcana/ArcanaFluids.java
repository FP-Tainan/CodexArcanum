package net.thaumcraft.arcana;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.machine.LiquidEtheriumFluid;
import net.thaumcraft.fluid.ThaumFluid;

/** O fluido do Ars Arcana: o Etherium Líquido. No 26.4 a fonte e a parte que corre são estados do mesmo fluido. */
public final class ArcanaFluids {
    public static final FlowingFluid LIQUID_ETHERIUM = Registry.register(BuiltInRegistries.FLUID,
            Thaumcraft.id("liquid_etherium"),
            new LiquidEtheriumFluid(ThaumFluid.properties(Thaumcraft.id("bucket_liquid_etherium"))));

    private ArcanaFluids() {
    }

    public static void init() {
    }
}
