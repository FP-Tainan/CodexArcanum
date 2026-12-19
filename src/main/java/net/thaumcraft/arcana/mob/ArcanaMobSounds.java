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
    // fatia 19: os Guardiões da Terra e da Água, e o rodopio que o da Água pega emprestado do da Natureza
    public static final SoundEvent EARTH_GUARDIAN_IDLE = register("arcana_earth_guardian_idle");
    public static final SoundEvent EARTH_GUARDIAN_HIT = register("arcana_earth_guardian_hit");
    public static final SoundEvent EARTH_GUARDIAN_DEATH = register("arcana_earth_guardian_death");
    public static final SoundEvent EARTH_GUARDIAN_ATTACK = register("arcana_earth_guardian_attack");
    public static final SoundEvent WATER_GUARDIAN_IDLE = register("arcana_water_guardian_idle");
    public static final SoundEvent WATER_GUARDIAN_DEATH = register("arcana_water_guardian_death");
    public static final SoundEvent NATURE_GUARDIAN_WHIRL = register("arcana_nature_guardian_whirl");
    public static final SoundEvent EARTH_ARMOR_PUNCH = register("arcana_earth_armor_punch");
    // fatia 20: os Guardiões da Natureza, do Inverno e do Raio
    public static final SoundEvent NATURE_GUARDIAN_IDLE = register("arcana_nature_guardian_idle");
    public static final SoundEvent NATURE_GUARDIAN_HIT = register("arcana_nature_guardian_hit");
    public static final SoundEvent NATURE_GUARDIAN_DEATH = register("arcana_nature_guardian_death");
    public static final SoundEvent NATURE_GUARDIAN_ATTACK = register("arcana_nature_guardian_attack");
    public static final SoundEvent WINTER_GUARDIAN_IDLE = register("arcana_winter_guardian_idle");
    public static final SoundEvent WINTER_GUARDIAN_HIT = register("arcana_winter_guardian_hit");
    public static final SoundEvent WINTER_GUARDIAN_DEATH = register("arcana_winter_guardian_death");
    public static final SoundEvent WINTER_GUARDIAN_ATTACK = register("arcana_winter_guardian_attack");
    public static final SoundEvent WINTER_GUARDIAN_LAUNCH_ARM = register("arcana_winter_guardian_launch_arm");
    public static final SoundEvent LIGHTNING_GUARDIAN_IDLE = register("arcana_lightning_guardian_idle");
    public static final SoundEvent LIGHTNING_GUARDIAN_HIT = register("arcana_lightning_guardian_hit");
    public static final SoundEvent LIGHTNING_GUARDIAN_DEATH = register("arcana_lightning_guardian_death");
    public static final SoundEvent LIGHTNING_GUARDIAN_ATTACK = register("arcana_lightning_guardian_attack");
    public static final SoundEvent LIGHTNING_GUARDIAN_STATIC = register("arcana_lightning_guardian_static");
    public static final SoundEvent LIGHTNING_GUARDIAN_ROD = register("arcana_lightning_guardian_rod");
    public static final SoundEvent LIGHTNING_GUARDIAN_ROD_START = register("arcana_lightning_guardian_rod_start");
    public static final SoundEvent FIRE_GUARDIAN_IDLE = register("arcana_fire_guardian_idle");
    public static final SoundEvent FIRE_GUARDIAN_HIT = register("arcana_fire_guardian_hit");
    public static final SoundEvent FIRE_GUARDIAN_DEATH = register("arcana_fire_guardian_death");
    public static final SoundEvent FIRE_GUARDIAN_ATTACK = register("arcana_fire_guardian_attack");
    public static final SoundEvent FIRE_GUARDIAN_NOVA = register("arcana_fire_guardian_nova");
    public static final SoundEvent FIRE_GUARDIAN_FLAMETHROWER = register("arcana_fire_guardian_flamethrower");
    public static final SoundEvent ARCANE_GUARDIAN_IDLE = register("arcana_arcane_guardian_idle");
    public static final SoundEvent ARCANE_GUARDIAN_HIT = register("arcana_arcane_guardian_hit");
    public static final SoundEvent ARCANE_GUARDIAN_DEATH = register("arcana_arcane_guardian_death");
    public static final SoundEvent ARCANE_GUARDIAN_SPELL = register("arcana_arcane_guardian_spell");
    public static final SoundEvent LIFE_GUARDIAN_IDLE = register("arcana_life_guardian_idle");
    public static final SoundEvent LIFE_GUARDIAN_HIT = register("arcana_life_guardian_hit");
    public static final SoundEvent LIFE_GUARDIAN_DEATH = register("arcana_life_guardian_death");
    public static final SoundEvent LIFE_GUARDIAN_HEAL = register("arcana_life_guardian_heal");
    public static final SoundEvent LIFE_GUARDIAN_SUMMON = register("arcana_life_guardian_summon");
    public static final SoundEvent ENDER_GUARDIAN_IDLE = register("arcana_ender_guardian_idle");
    public static final SoundEvent ENDER_GUARDIAN_HIT = register("arcana_ender_guardian_hit");
    public static final SoundEvent ENDER_GUARDIAN_DEATH = register("arcana_ender_guardian_death");
    public static final SoundEvent ENDER_GUARDIAN_ATTACK = register("arcana_ender_guardian_attack");
    public static final SoundEvent ENDER_GUARDIAN_ROAR = register("arcana_ender_guardian_roar");
    public static final SoundEvent ENDER_GUARDIAN_FLAP = register("arcana_ender_guardian_flap");

    // o Altar de Criação e a Mesa de Inscrição: os sons de misc/craftingaltar e misc/inscriptiontable
    public static final SoundEvent ALTAR_COMPONENT_ADDED = register("arcana_altar_component_added");
    public static final SoundEvent ALTAR_CREATE_SPELL = register("arcana_altar_create_spell");
    public static final SoundEvent INSCRIPTION_TAKE_BOOK = register("arcana_inscription_take_book");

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
