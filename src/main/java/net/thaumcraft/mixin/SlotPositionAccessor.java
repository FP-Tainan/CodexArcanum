package net.thaumcraft.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Muda o lugar de uma casa já montada: ver {@link CreativeInventoryBaublesMixin}. */
@Mixin(Slot.class)
public interface SlotPositionAccessor {
    @Mutable
    @Accessor("x")
    void thaumcraft$setX(int x);

    @Mutable
    @Accessor("y")
    void thaumcraft$setY(int y);
}
