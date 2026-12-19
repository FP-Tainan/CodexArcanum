package net.thaumcraft.arcana.mob;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.thaumcraft.Thaumcraft;

/** Os sons dos bichos do Ars Magica que tinham som próprio: a Hécate e a vaca do inferno (os arquivos do original). */
public final class ArcanaMobSounds {
    public static final SoundEvent HECATE_IDLE = register("arcana_hecate_idle");
    public static final SoundEvent HECATE_HIT = register("arcana_hecate_hit");
    public static final SoundEvent HECATE_DEATH = register("arcana_hecate_death");
    public static final SoundEvent HELL_COW_IDLE = register("arcana_hell_cow_idle");
    public static final SoundEvent HELL_COW_HIT = register("arcana_hell_cow_hit");
    public static final SoundEvent HELL_COW_DEATH = register("arcana_hell_cow_death");

    private ArcanaMobSounds() {
    }

    private static SoundEvent register(String nome) {
        Identifier id = Thaumcraft.id(nome);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    /** Sem uso fora do porte: obriga a classe a carregar, e com ela os sons a se registrarem. */
    public static void init() {
    }
}
