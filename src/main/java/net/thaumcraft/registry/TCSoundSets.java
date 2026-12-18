package net.thaumcraft.registry;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.Thaumcraft;

/**
 * Os sons de bloco próprios. No 26.4 o conjunto de sons de um bloco é um dado ({@code data/thaumcraft/block_sound_set}),
 * e o bloco guarda só a chave dele.
 */
public final class TCSoundSets {
    public static final ResourceKey<BlockSoundSet> CRYSTAL = key("crystal");
    public static final ResourceKey<BlockSoundSet> MIRROR = key("mirror");
    public static final ResourceKey<BlockSoundSet> GORE = key("gore");
    public static final ResourceKey<BlockSoundSet> GORE_LOUD = key("gore_loud");
    public static final ResourceKey<BlockSoundSet> URN = key("urn");
    /** Sem som nenhum: o antigo {@code net.thaumcraft.registry.TCSoundSets.SILENT}. */
    public static final ResourceKey<BlockSoundSet> SILENT = key("silent");

    private TCSoundSets() {
    }

    private static ResourceKey<BlockSoundSet> key(String name) {
        return ResourceKey.create(Registries.BLOCK_SOUND_SET, Thaumcraft.id(name));
    }

    /** O som de quebrar este bloco. */
    public static SoundEvent quebra(BlockState state, LevelReader level) {
        return som(state.getSounds(level).breakSound());
    }

    /** O som de pôr este bloco. */
    public static SoundEvent poe(BlockState state, LevelReader level) {
        return som(state.getSounds(level).placeSound());
    }

    /** O som do conjunto, ou o da pedra quando o conjunto não tem esse. */
    public static SoundEvent som(Optional<Holder<SoundEvent>> som) {
        return som.map(Holder::value).orElseGet(() -> SoundEvents.STONE.breakSound().orElseThrow().value());
    }
}
