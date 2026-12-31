package net.thaumcraft.arcana.tower;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.thaumcraft.Thaumcraft;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * As <b>Torres dos Magos</b>: o registro delas e a porta por onde a magia do mod inteiro fala com a barreira.
 *
 * <p><b>Isto não é porte.</b> No Ars Magica os magos andam soltos à noite. Aqui eles moram só nas torres, por decisão
 * do Tainan em 30/12/2026.
 */
public final class Towers {
    /** Os projéteis que são ataque de magia. Outro mod entra na lista pelo rótulo. */
    public static final TagKey<EntityType<?>> MAGIC = TagKey.create(Registries.ENTITY_TYPE, Thaumcraft.id("tower_ward_breakers"));

    public static final StructureType<TowerStructure> STRUCTURE =
            Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Thaumcraft.id("mage_tower"), () -> TowerStructure.CODEC);
    public static final StructurePieceType PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE,
            Thaumcraft.id("mage_tower"), (StructurePieceType.ContextlessType) TowerPiece::new);

    /** Os Corações que estão andando em cada mundo. */
    private static final Map<Level, Map<BlockPos, TowerHeartBlockEntity>> HEARTS = new WeakHashMap<>();

    private Towers() {
    }

    public static void init() {
        ForestHearts.init();
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> player.isCreative() || !guarded(level, pos));
    }

    static void track(ServerLevel level, TowerHeartBlockEntity heart) {
        HEARTS.computeIfAbsent(level, l -> new HashMap<>()).put(heart.getBlockPos(), heart);
    }

    static void forget(ServerLevel level, TowerHeartBlockEntity heart) {
        Map<BlockPos, TowerHeartBlockEntity> here = HEARTS.get(level);
        if (here != null) here.remove(heart.getBlockPos(), heart);
    }

    private static @Nullable TowerHeartBlockEntity over(Level level, BlockPos pos) {
        Map<BlockPos, TowerHeartBlockEntity> here = HEARTS.get(level);
        if (here == null) return null;
        for (TowerHeartBlockEntity heart : List.copyOf(here.values())) {
            if (heart.guards(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5)) return heart;
        }
        return null;
    }

    /** Se o bloco está numa torre cuja defesa ainda não foi vencida: ali ninguém quebra parede para entrar. */
    public static boolean guarded(Level level, BlockPos pos) {
        TowerHeartBlockEntity heart = over(level, pos);
        return heart != null && !heart.open();
    }

    /** Um ataque de magia acertou este bloco: se for a barreira, ela sente. */
    public static void magic(Level level, BlockPos at, @Nullable Entity who) {
        if (!(level instanceof ServerLevel server) || !(who instanceof ServerPlayer player)) return;
        if (!TowerShape.isWard(server.getBlockState(at))) return;
        TowerHeartBlockEntity heart = over(server, at);
        if (heart != null) heart.hit(server, at, player);
    }

    /** O mesmo, para um projétil, se ele for de magia. */
    public static void projectile(Projectile projectile, HitResult hit) {
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) return;
        if (projectile.typeHolder().is(MAGIC)) magic(projectile.level(), block.getBlockPos(), projectile.getOwner());
    }
}
