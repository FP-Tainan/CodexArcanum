package net.thaumcraft.arcana.flicker;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.Mana;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Os <b>meteoros de pedra-da-lua</b>: o {@code MeteorSpawnHelper} do Ars Magica 2.
 *
 * <p>De noite (entre as horas 14500 e 21500), uma vez a cada tanto, um meteoro cai perto de um jogador que já
 * tenha chegado ao nível mágico 10. A chance é de uma em 2500 por batida na lua cheia e cai mil a cada fase
 * que passa; depois de cair um, o céu descansa dois dias. O meteoro abre uma cratera e deixa de uma a seis
 * pedras, das quais pelo menos uma é minério de pedra-da-lua.
 *
 * <p>Um Habitat com o foco do <b>Atrator Lunar</b> e Etherium puxa os meteoros que cairiam a menos de 128
 * blocos dele: em vez de num raio de 32 blocos em volta do jogador, caem a dois blocos do habitat.
 */
public final class MoonstoneMeteors {
    public static final int MIN_MAGIC_LEVEL = 10;
    public static final int COOLDOWN = 48000;
    public static final double ATTRACT_DISTANCE_SQ = 16384.0;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ATRATORES = new HashMap<>();
    private static int descanso;

    private MoonstoneMeteors() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(MoonstoneMeteors::tick);
    }

    // ------------------------------------------------------------------ os atratores

    public static void attract(ServerLevel level, BlockPos onde) {
        ATRATORES.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(onde.immutable());
    }

    public static void release(ServerLevel level, BlockPos onde) {
        Set<BlockPos> lá = ATRATORES.get(level.dimension());
        if (lá != null) lá.remove(onde);
    }

    /** O atrator mais perto que puxa aquele lugar, conferindo que ainda está lá e com o foco certo. */
    public static @Nullable BlockPos attractorFor(ServerLevel level, BlockPos alvo) {
        Set<BlockPos> lá = ATRATORES.get(level.dimension());
        if (lá == null) return null;
        Iterator<BlockPos> cada = lá.iterator();
        while (cada.hasNext()) {
            BlockPos onde = cada.next();
            if (!level.isLoaded(onde) || !(level.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity casa)
                    || casa.operator() != FlickerOperators.MOONSTONE_ATTRACTOR) {
                cada.remove();
                continue;
            }
            if (onde.distSqr(alvo) <= ATTRACT_DISTANCE_SQ) return onde;
        }
        return null;
    }

    // ------------------------------------------------------------------ o céu

    private static void tick(MinecraftServer servidor) {
        if (descanso > 0) {
            descanso--;
            return;
        }
        ServerLevel mundo = servidor.overworld();
        int fase = mundo.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, Vec3.ZERO).index();
        if (mundo.getRandom().nextInt(2500 + 1000 * fase) != 0) return;
        descanso = COOLDOWN;
        long hora = mundo.getOverworldClockTime() % 24000L;
        if (hora <= 14500L || hora >= 21500L) return;
        List<ServerPlayer> gente = mundo.players();
        if (gente.isEmpty()) return;
        ServerPlayer quem = gente.get(mundo.getRandom().nextInt(gente.size()));
        if (Mana.of(quem).level() < MIN_MAGIC_LEVEL) return;
        spawnNear(mundo, quem.blockPosition());
    }

    /** Joga um meteoro perto daquele lugar, ou do atrator que o puxa. Diz onde vai cair. */
    public static @Nullable BlockPos spawnNear(ServerLevel level, BlockPos perto) {
        RandomSource sorte = level.getRandom();
        BlockPos centro = perto;
        int raio = 64;
        BlockPos atrator = attractorFor(level, perto);
        if (atrator != null) {
            centro = atrator;
            raio = 4;
        }
        BlockPos alvo = null;
        for (int i = 0; i < 10; i++) {
            BlockPos tenta = centro.offset(sorte.nextInt(raio) - raio / 2, 0, sorte.nextInt(raio) - raio / 2);
            BlockPos chão = surface(level, tenta);
            if (chão == null) return null;
            if (natural(level, chão)) {
                alvo = chão;
                break;
            }
        }
        if (alvo == null) return null;
        MoonstoneMeteorEntity pedra = new MoonstoneMeteorEntity(ArcanaEntities.MOONSTONE_METEOR, level);
        pedra.setPos(alvo.getX() + sorte.nextInt(raio) - raio / 2.0, level.getMaxY(), alvo.getZ() + sorte.nextInt(raio) - raio / 2.0);
        pedra.setTarget(Vec3.atCenterOf(alvo));
        level.addFreshEntity(pedra);
        return alvo;
    }

    /** O bloco de cima daquela coluna, como o {@code correctYCoord} do original. */
    static @Nullable BlockPos surface(ServerLevel level, BlockPos de) {
        BlockPos.MutableBlockPos onde = de.mutable();
        if (!level.isLoaded(onde)) return null;
        while (onde.getY() < level.getMaxY() && level.canSeeSky(onde) == false) onde.move(0, 1, 0);
        while (onde.getY() > level.getMinY() && level.isEmptyBlock(onde)) onde.move(0, -1, 0);
        return onde.getY() <= level.getMinY() ? null : onde.immutable();
    }

    /** Um chão natural a céu aberto: o original pedia o bloco de cima do bioma, ou obsidiana. */
    static boolean natural(ServerLevel level, BlockPos chão) {
        BlockState lá = level.getBlockState(chão);
        boolean deTerra = lá.is(BlockTags.DIRT) || lá.is(BlockTags.SAND) || lá.is(Blocks.OBSIDIAN)
                || lá.is(Blocks.SNOW_BLOCK) || lá.is(Blocks.GRAVEL) || lá.is(BlockTags.TERRACOTTA);
        return deTerra && level.canSeeSky(chão.above());
    }
}
