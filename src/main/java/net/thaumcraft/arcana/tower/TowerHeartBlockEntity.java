package net.thaumcraft.arcana.tower;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.Summons;
import net.thaumcraft.entity.WispEntity;
import net.thaumcraft.registry.TCEntities;
import net.thaumcraft.registry.TCSounds;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A <b>defesa da torre</b>, em ordem: alguém chega perto e a barreira se ergue; a magia a derruba; os fogos-fátuos
 * saem; vencidos eles, a porta se abre e dá para subir até o mago.
 *
 * <p>Quem desiste e vai embora encontra tudo de pé de novo. E, se o mago morre ou sai com alguém, outro toma a torre
 * dias depois, e a defesa volta com ele.
 */
public class TowerHeartBlockEntity extends BlockEntity {
    public enum Stage {
        /** Tudo quieto: ninguém por perto. */
        QUIET,
        /** A barreira está de pé. */
        BARRIER,
        /** A barreira caiu e os fogos-fátuos atacam. */
        WISPS,
        /** A defesa foi vencida. */
        OPEN
    }

    /** Quantos ataques de magia derrubam a barreira. */
    public static final int HITS = 20;
    /** O tempo entre dois ataques da mesma pessoa que contam: um jato contínuo não vale por dez. */
    public static final int HIT_PAUSE = 10;
    /** A que distância da torre a barreira percebe alguém. */
    public static final int NOTICE = TowerShape.WARD_RADIUS + 4;
    /** Sem ninguém a esta distância, por este tempo, a defesa se refaz. */
    private static final int GIVE_UP_RANGE = 48;
    private static final int GIVE_UP_TICKS = 600;
    /** Quanto um mago demora a tomar uma torre vazia: três dias. */
    public static final int NEW_MAGE = 72000;
    /** Quantas casas da barreira se erguem e se desfazem por tique. */
    private static final int RISE = 160;
    private static final int FALL = 320;
    /** Depois de carregar, os bichos demoram um pouco a aparecer: até lá, não dar ninguém por morto. */
    private static final int SETTLE = 200;
    /** O raio da clareira: a barreira e mais um passo. */
    private static final int CLEARING = TowerShape.WARD_RADIUS + 2;

    private Stage stage = Stage.QUIET;
    private int hits;
    private int raised;
    private Set<UUID> wisps = new HashSet<>();
    private int wispsBorn;
    private @Nullable UUID mage;
    /** Desde quando a torre está sem mago; −1 com ele em casa. Começa vaga desde sempre, e o primeiro já nasce. */
    private long vacantSince = Long.MIN_VALUE;

    private boolean cleared;
    private int age;
    private int alone;
    private int missing;
    private final Map<UUID, Long> lastHit = new HashMap<>();
    private @Nullable ServerBossEvent bar;

    public TowerHeartBlockEntity(BlockPos pos, BlockState state) {
        super(ArcanaBlocks.TOWER_HEART_ENTITY, pos, state);
    }

    public Stage stage() {
        return this.stage;
    }

    public boolean open() {
        return this.stage == Stage.OPEN;
    }

    public int hits() {
        return this.hits;
    }

    public Set<UUID> wisps() {
        return Set.copyOf(this.wisps);
    }

    public @Nullable UUID mage() {
        return this.mage;
    }

    /** Se a barreira está toda erguida, ou toda desfeita quando não devia haver nenhuma. */
    public boolean settled() {
        return this.raised == (this.stage == Stage.BARRIER ? TowerShape.shell().size() : 0);
    }

    public BlockPos origin() {
        return TowerShape.origin(this.worldPosition);
    }

    private Direction door() {
        return this.getBlockState().getValue(TowerHeartBlock.FACING);
    }

    /** Se o ponto está na área que a defesa guarda. */
    public boolean guards(double x, double y, double z) {
        BlockPos origin = this.origin();
        double dy = y - origin.getY();
        return dy >= -12.0 && TowerShape.insideWard(x - origin.getX() - 0.5, dy, z - origin.getZ() - 0.5);
    }

    // ----------------------------------------------------------------- o tique

    void tick(ServerLevel level) {
        Towers.track(level, this);
        this.age++;
        if (!this.cleared) {
            this.cleared = true;
            this.clearTrees(level);
            this.setChanged();
        }
        this.moveBarrier(level);
        if (this.stage == Stage.BARRIER || this.stage == Stage.WISPS) this.keepOut(level);
        if (level.getGameTime() % 10L != 0L) return;

        this.keepMage(level);
        switch (this.stage) {
            case QUIET -> {
                if (level.players().stream().anyMatch(this::noticed)) this.raise(level);
            }
            case BARRIER -> this.maybeGiveUp(level);
            case WISPS -> {
                this.driveWisps(level);
                if (this.stage == Stage.WISPS) this.maybeGiveUp(level);
            }
            case OPEN -> {
            }
        }
        this.updateBar(level);
    }

    private boolean noticed(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) return false;
        BlockPos origin = this.origin();
        double dx = player.getX() - origin.getX() - 0.5, dz = player.getZ() - origin.getZ() - 0.5, dy = player.getY() - origin.getY();
        // quem passa numa caverna lá embaixo não acorda nada; quem sobe a encosta, sim
        return dx * dx + dz * dz <= NOTICE * NOTICE && dy >= -12.0 && dy <= TowerShape.WARD_WALL + NOTICE;
    }

    private void change(Stage stage) {
        this.stage = stage;
        this.alone = 0;
        this.missing = 0;
        this.setChanged();
        if (this.level != null) this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    private void raise(ServerLevel level) {
        this.hits = 0;
        this.lastHit.clear();
        this.change(Stage.BARRIER);
        level.playSound(null, this.origin(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3.0f, 0.7f);
        this.tell(level, "message.thaumcraft.tower.raised");
    }

    private void tell(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) {
            if (this.near(player, GIVE_UP_RANGE)) player.sendOverlayMessage(Component.translatable(key));
        }
    }

    private boolean near(Entity entity, double range) {
        BlockPos origin = this.origin();
        double dx = entity.getX() - origin.getX() - 0.5, dz = entity.getZ() - origin.getZ() - 0.5;
        return dx * dx + dz * dz <= range * range;
    }

    /** Ninguém por perto há meio minuto: a defesa volta ao começo. */
    private void maybeGiveUp(ServerLevel level) {
        if (level.players().stream().anyMatch(p -> !p.isSpectator() && p.isAlive() && this.near(p, GIVE_UP_RANGE))) {
            this.alone = 0;
            return;
        }
        this.alone += 10;
        if (this.alone < GIVE_UP_TICKS) return;
        this.dismissWisps(level);
        this.hits = 0;
        this.change(Stage.QUIET);
    }

    // ----------------------------------------------------------------- a clareira

    /**
     * Abre uma clareira em volta da torre, uma vez só. As árvores nascem depois dela, e as dos pedaços vizinhos ainda
     * mais tarde: numa floresta fechada, a torre acabava embrulhada em folhas.
     */
    private void clearTrees(ServerLevel level) {
        BlockPos origin = this.origin();
        Set<BlockPos> tower = new HashSet<>();
        for (var entry : TowerShape.plan(this.getBlockState().getValue(TowerHeartBlock.STYLE), this.getBlockState().getValue(TowerHeartBlock.DARK)).entrySet()) {
            BlockPos local = entry.getKey();
            if (!entry.getValue().isAir()) tower.add(TowerShape.at(origin, this.door(), local.getX(), local.getY(), local.getZ()));
        }
        java.util.ArrayDeque<BlockPos> trunks = new java.util.ArrayDeque<>();
        for (int x = -CLEARING; x <= CLEARING; x++) for (int z = -CLEARING; z <= CLEARING; z++) {
            if (x * x + z * z > CLEARING * CLEARING) continue;
            for (int y = -12; y <= TowerShape.TOP + 12; y++) {
                BlockPos at = origin.offset(x, y, z);
                BlockState there = level.getBlockState(at);
                if (there.isAir() || tower.contains(at)) continue;
                if (there.is(BlockTags.LOGS)) trunks.add(at);
                else if (tree(there)) level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        // a árvore cortada vai inteira, para não sobrar tronco no ar; as folhas de fora caem sozinhas
        while (!trunks.isEmpty()) {
            BlockPos at = trunks.poll();
            if (tower.contains(at) || !level.getBlockState(at).is(BlockTags.LOGS)) continue;
            level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            for (BlockPos next : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
                int dx = next.getX() - origin.getX(), dz = next.getZ() - origin.getZ();
                if (dx * dx + dz * dz <= 26 * 26 && level.getBlockState(next).is(BlockTags.LOGS)) trunks.add(next.immutable());
            }
        }
    }

    private static boolean tree(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(Blocks.VINE) || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || state.is(Blocks.RED_MUSHROOM_BLOCK) || state.is(Blocks.MUSHROOM_STEM);
    }

    // ----------------------------------------------------------------- a barreira

    /** Ergue ou desfaz mais um pedaço, conforme a hora. */
    private void moveBarrier(ServerLevel level) {
        List<BlockPos> shell = TowerShape.shell();
        BlockPos origin = this.origin();
        if (this.stage == Stage.BARRIER) {
            for (int i = 0; i < RISE && this.raised < shell.size(); i++, this.raised++) {
                BlockPos at = origin.offset(shell.get(this.raised));
                if (level.isOutsideBuildHeight(at)) continue;
                // na encosta, abaixo do pé da torre, só do chão para cima: quem cava por ali é posto para fora
                if (at.getY() < origin.getY() && at.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ())) continue;
                BlockState there = level.getBlockState(at);
                if (!there.isAir() && !(there.canBeReplaced() && there.getFluidState().isEmpty())) continue;
                level.setBlock(at, ArcanaBlocks.TOWER_WARD.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        } else {
            for (int i = 0; i < FALL && this.raised > 0; i++) {
                BlockPos at = origin.offset(shell.get(--this.raised));
                if (!level.isOutsideBuildHeight(at) && TowerShape.isWard(level.getBlockState(at))) {
                    level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    if (level.getRandom().nextInt(12) == 0) {
                        level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0.02);
                    }
                }
            }
        }
        if (!this.settled()) this.setChanged();
    }

    /** Um ataque de magia acertou a barreira naquele bloco. */
    void hit(ServerLevel level, BlockPos at, ServerPlayer who) {
        if (this.stage != Stage.BARRIER) return;
        long now = level.getGameTime();
        Long last = this.lastHit.get(who.getUUID());
        if (last != null && now - last < HIT_PAUSE) return;
        this.lastHit.put(who.getUUID(), now);
        this.hits++;
        this.setChanged();
        level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0f, 0.6f + 0.8f * this.hits / HITS);
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 24, 0.8, 0.8, 0.8, 0.2);
        if (this.hits >= HITS) this.shatter(level);
        this.updateBar(level);
    }

    private void shatter(ServerLevel level) {
        this.change(Stage.WISPS);
        for (ServerPlayer player : level.players()) {
            if (this.near(player, GIVE_UP_RANGE)) level.playSound(null, player.blockPosition(), SoundEvents.GLASS.breakSound().orElseThrow().value(), SoundSource.BLOCKS, 2.0f, 0.5f);
        }
        this.releaseWisps(level);
        this.tell(level, "message.thaumcraft.tower.wisps");
    }

    /**
     * Põe para fora quem está onde não devia: dentro da barreira, com ela de pé, ou dentro da torre, com os
     * fogos-fátuos ainda soltos. Vale para quem cavou, voou por cima ou jogou uma pérola.
     */
    private void keepOut(ServerLevel level) {
        BlockPos origin = this.origin();
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (player.isSpectator() || player.isCreative() || !player.isAlive()) continue;
            double dx = player.getX() - origin.getX() - 0.5, dz = player.getZ() - origin.getZ() - 0.5, dy = player.getY() - origin.getY();
            double x, z;
            if (this.stage == Stage.BARRIER) {
                if (!this.guards(player.getX(), player.getY(), player.getZ())) continue;
                double far = Math.sqrt(dx * dx + dz * dz);
                if (far < 0.5) {
                    dx = this.door().getStepX();
                    dz = this.door().getStepZ();
                    far = 1.0;
                }
                double out = (TowerShape.WARD_RADIUS + 2.5) / far;
                x = origin.getX() + 0.5 + dx * out;
                z = origin.getZ() + 0.5 + dz * out;
            } else {
                if (dx * dx + dz * dz > 5.0 * 5.0 || dy < -12.0 || dy > TowerShape.TOP) continue;
                BlockPos front = TowerShape.at(origin, this.door(), 0, 0, 12);
                x = front.getX() + 0.5;
                z = front.getZ() + 0.5;
            }
            player.stopRiding();
            player.resetFallDistance();
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            player.teleportTo(x, y, z);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 0.5f);
            player.sendOverlayMessage(Component.translatable("message.thaumcraft.tower.pushed"));
        }
    }

    // ----------------------------------------------------------------- os fogos-fátuos

    private void releaseWisps(ServerLevel level) {
        int count = switch (level.getDifficulty()) {
            case PEACEFUL -> 0;
            case EASY -> 6;
            case NORMAL -> 8;
            case HARD -> 10;
        };
        // mais dois por pessoa além da primeira
        long people = level.players().stream().filter(p -> !p.isSpectator() && this.near(p, NOTICE + 12)).count();
        if (count > 0) count += (int) Math.max(0L, people - 1L) * 2;
        BlockPos origin = this.origin();
        for (int i = 0; i < count; i++) {
            WispEntity wisp = TCEntities.WISP.create(level, EntitySpawnReason.TRIGGERED);
            if (wisp == null) continue;
            double angle = Math.PI * 2.0 * i / count;
            double x = origin.getX() + 0.5 + Math.cos(angle) * 12.0, z = origin.getZ() + 0.5 + Math.sin(angle) * 12.0;
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            wisp.snapTo(x, Math.max(ground, origin.getY()) + 3.0 + i % 3, z, level.getRandom().nextFloat() * 360.0f, 0.0f);
            wisp.setPersistenceRequired();
            level.addFreshEntity(wisp);
            this.wisps.add(wisp.getUUID());
        }
        this.wispsBorn = this.wisps.size();
        this.setChanged();
        this.driveWisps(level);
    }

    /** Aponta cada um para quem está mais perto, traz de volta o que se perdeu e abre a porta quando acabam. */
    private void driveWisps(ServerLevel level) {
        BlockPos origin = this.origin();
        boolean unseen = false;
        for (UUID id : Set.copyOf(this.wisps)) {
            Entity entity = level.getEntity(id);
            if (entity == null) {
                unseen = true;
                continue;
            }
            if (!(entity instanceof WispEntity wisp) || !wisp.isAlive()) {
                this.wisps.remove(id);
                continue;
            }
            if (!this.near(wisp, 32.0) || Math.abs(wisp.getY() - origin.getY()) > 40.0) {
                wisp.snapTo(TowerShape.at(origin, this.door(), 0, 6, 12), 0.0f, 0.0f);
            }
            ServerPlayer target = null;
            for (ServerPlayer player : level.players()) {
                if (player.isSpectator() || player.isCreative() || !player.isAlive() || !this.near(player, GIVE_UP_RANGE)) continue;
                if (target == null || wisp.distanceToSqr(player) < wisp.distanceToSqr(target)) target = player;
            }
            if (target != null) wisp.defend(target);
        }
        // sumido não é o mesmo que morto: logo depois de o mundo carregar, os bichos ainda estão chegando
        this.missing = unseen ? this.missing + 10 : 0;
        if (unseen && this.missing >= 40 && this.age >= SETTLE) {
            this.wisps.removeIf(id -> level.getEntity(id) == null);
        }
        if (this.wisps.isEmpty()) this.unlock(level);
    }

    private void dismissWisps(ServerLevel level) {
        for (UUID id : this.wisps) {
            Entity entity = level.getEntity(id);
            if (entity != null) entity.discard();
        }
        this.wisps.clear();
    }

    private void unlock(ServerLevel level) {
        this.change(Stage.OPEN);
        this.seal(level, false);
        level.playSound(null, TowerShape.at(this.origin(), this.door(), 0, 2, 5), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0f, 1.2f);
        this.tell(level, "message.thaumcraft.tower.open");
    }

    /** O selo da porta. */
    private void seal(ServerLevel level, boolean shut) {
        // a do térreo e a da varanda, que a torre da montanha não tem
        for (int y : new int[] {1, 2, 3, TowerShape.HEART, TowerShape.HEART + 1, TowerShape.HEART + 2}) {
            BlockPos at = TowerShape.at(this.origin(), this.door(), 0, y, 5);
            BlockState there = level.getBlockState(at);
            if (shut && there.isAir()) level.setBlock(at, ArcanaBlocks.TOWER_WARD.defaultBlockState(), Block.UPDATE_ALL);
            else if (!shut && TowerShape.isWard(there)) level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    // ----------------------------------------------------------------- o mago

    /** Mantém o mago em casa, repara quando ele se foi e, passados os dias, traz outro. */
    private void keepMage(ServerLevel level) {
        long now = level.getGameTime();
        if (this.mage != null) {
            Entity entity = level.getEntity(this.mage);
            if (entity instanceof Mob mob && mob.isAlive()) {
                if (Summons.éInvocado(mob)) {
                    // saiu com alguém: a torre fica vaga
                    mob.clearHome();
                    this.mage = null;
                    this.vacantSince = now;
                } else {
                    this.vacantSince = -1L;
                    mob.setHomeTo(this.worldPosition, 7);
                    boolean lost = mob.blockPosition().distSqr(this.worldPosition) > 24 * 24;
                    boolean downstairs = mob.getY() < this.worldPosition.getY() - 1.5 && mob.getTarget() == null
                            && level.getNearestPlayer(mob, 16.0) == null;
                    if (lost || downstairs) this.sendHome(mob);
                    return;
                }
            } else if (this.age < SETTLE) {
                return;
            } else if (entity != null || this.vacantSince == -1L) {
                this.vacantSince = now;
                if (entity != null) this.mage = null;
            }
            this.setChanged();
        }
        boolean first = this.vacantSince == Long.MIN_VALUE;
        if (!first && (now - this.vacantSince < NEW_MAGE || level.players().stream().anyMatch(p -> this.near(p, 64.0)))) return;
        this.moveIn(level, first);
    }

    private void sendHome(Mob mob) {
        mob.stopRiding();
        mob.snapTo(this.worldPosition.getX() + 0.5, this.worldPosition.getY(), this.worldPosition.getZ() + 3.5, mob.getYRot(), 0.0f);
        mob.getNavigation().stop();
    }

    private void moveIn(ServerLevel level, boolean first) {
        // no pacífico o Mago das Trevas não dura: espera a dificuldade mudar
        boolean dark = this.getBlockState().getValue(TowerHeartBlock.DARK);
        if (dark && level.getDifficulty() == Difficulty.PEACEFUL) return;
        Mob mob = dark ? ArcanaEntities.DARK_MAGE.create(level, EntitySpawnReason.STRUCTURE) : ArcanaEntities.LIGHT_MAGE.create(level, EntitySpawnReason.STRUCTURE);
        if (mob == null) return;
        this.sendHome(mob);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(this.worldPosition), EntitySpawnReason.STRUCTURE, null);
        mob.setPersistenceRequired();
        mob.setHomeTo(this.worldPosition, 7);
        level.addFreshEntity(mob);
        this.mage = mob.getUUID();
        this.vacantSince = -1L;
        this.setChanged();
        if (first) return;
        this.seal(level, true);
        this.hits = 0;
        this.change(Stage.QUIET);
    }

    // ----------------------------------------------------------------- a barra no alto da tela

    private void updateBar(ServerLevel level) {
        boolean shown = this.stage == Stage.BARRIER || this.stage == Stage.WISPS;
        if (!shown) {
            this.hideBar();
            return;
        }
        boolean barrier = this.stage == Stage.BARRIER;
        if (this.bar == null) {
            this.bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
        }
        this.bar.setName(Component.translatable(barrier ? "bossbar.thaumcraft.tower_barrier" : "bossbar.thaumcraft.tower_wisps"));
        this.bar.setColor(barrier ? BossEvent.BossBarColor.BLUE : BossEvent.BossBarColor.PURPLE);
        this.bar.setProgress(barrier ? 1.0f - (float) this.hits / HITS : this.wispsBorn == 0 ? 0.0f : Math.min(1.0f, (float) this.wisps.size() / this.wispsBorn));
        for (ServerPlayer player : List.copyOf(this.bar.getPlayers())) {
            if (player.isRemoved() || player.level() != level || !this.near(player, GIVE_UP_RANGE)) this.bar.removePlayer(player);
        }
        for (ServerPlayer player : level.players()) if (this.near(player, GIVE_UP_RANGE)) this.bar.addPlayer(player);
    }

    private void hideBar() {
        if (this.bar == null) return;
        this.bar.removeAllPlayers();
        this.bar = null;
    }

    // ----------------------------------------------------------------- guardar e sair

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.hideBar();
        if (this.level instanceof ServerLevel server) Towers.forget(server, this);
    }

    /** Sem Coração não há barreira, selo nem fogos-fátuos. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (!(this.level instanceof ServerLevel server)) return;
        this.stage = Stage.OPEN;
        while (this.raised > 0) this.moveBarrier(server);
        this.dismissWisps(server);
        this.seal(server, false);
        if (this.mage != null && server.getEntity(this.mage) instanceof Mob mob) mob.clearHome();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("stage", this.stage.name());
        output.putInt("hits", this.hits);
        output.putBoolean("cleared", this.cleared);
        output.putInt("raised", this.raised);
        output.putInt("wisps_born", this.wispsBorn);
        output.store("wisps", UUIDUtil.CODEC_SET, this.wisps);
        output.storeNullable("mage", UUIDUtil.CODEC, this.mage);
        output.putLong("vacant_since", this.vacantSince);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String name = input.getStringOr("stage", Stage.QUIET.name());
        this.stage = Stage.QUIET;
        for (Stage each : Stage.values()) if (each.name().equals(name)) this.stage = each;
        this.hits = input.getIntOr("hits", 0);
        this.cleared = input.getBooleanOr("cleared", false);
        this.raised = Math.clamp(input.getIntOr("raised", 0), 0, TowerShape.shell().size());
        this.wispsBorn = input.getIntOr("wisps_born", 0);
        this.wisps = new HashSet<>(input.read("wisps", UUIDUtil.CODEC_SET).orElse(Set.of()));
        this.mage = input.read("mage", UUIDUtil.CODEC).orElse(null);
        this.vacantSince = input.getLongOr("vacant_since", Long.MIN_VALUE);
    }

    /** Quem olha precisa saber se já dá para quebrar o Coração. */
    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
