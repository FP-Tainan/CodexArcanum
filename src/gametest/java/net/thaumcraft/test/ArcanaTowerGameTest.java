package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.tower.TowerHeartBlockEntity;
import net.thaumcraft.arcana.tower.TowerHeartBlockEntity.Stage;
import net.thaumcraft.arcana.tower.TowerPiece;
import net.thaumcraft.arcana.tower.TowerShape;
import net.thaumcraft.arcana.tower.Towers;
import net.thaumcraft.entity.FrostShardEntity;

/** As <b>Torres dos Magos</b>: a barreira, a porta selada, o mago em casa e o fim dos magos soltos. */
public class ArcanaTowerGameTest {
    private static final String FIELD = "thaumcraft-test:tower_field";
    private static final BlockPos MIDDLE = new BlockPos(23, 1, 23);

    private static TowerHeartBlockEntity raise(GameTestHelper helper, Direction door, TowerShape.Style style) {
        BlockPos heart = TowerPiece.raise(helper.getLevel(), helper.absolutePos(MIDDLE), door, false, style);
        return (TowerHeartBlockEntity) helper.getLevel().getBlockEntity(heart);
    }

    private static ServerPlayer visitor(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static void put(GameTestHelper helper, ServerPlayer player, double x, double y, double z) {
        Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(MIDDLE)).add(x, y, z);
        player.snapTo(at.x, at.y, at.z);
    }

    /**
     * Nos três feitios, nenhum vão por onde entrar com os selos no lugar. É conferido no próprio desenho, sem mundo.
     */
    @GameTest(maxTicks = 20)
    public void everyTowerIsShut(GameTestHelper helper) {
        var nowhere = net.minecraft.world.level.EmptyBlockGetter.INSTANCE;
        for (TowerShape.Style style : TowerShape.Style.values()) {
            var plan = TowerShape.plan(style, false);
            var seen = new java.util.HashSet<BlockPos>();
            var queue = new java.util.ArrayDeque<BlockPos>();
            queue.add(new BlockPos(0, TowerShape.HEART + 1, 0));
            queue.add(new BlockPos(0, 1, 4));
            while (!queue.isEmpty()) {
                BlockPos at = queue.poll();
                if (!seen.add(at)) continue;
                var state = plan.get(at);
                if (state != null && !state.getCollisionShape(nowhere, at).isEmpty()) continue;
                if (state == null || Math.max(Math.abs(at.getX()), Math.abs(at.getZ())) > 6 && at.getY() < 23) {
                    helper.fail("a torre " + style + " tem um vão para fora em " + at);
                    return;
                }
                for (Direction side : Direction.values()) queue.add(at.relative(side));
            }
            // a busca tem de ter andado pela torre toda
            if (seen.size() < 300) helper.fail("a busca na torre " + style + " mal andou: " + seen.size());
            for (int y = 1; y <= 3; y++) {
                if (!plan.get(new BlockPos(0, y, 5)).is(ArcanaBlocks.TOWER_WARD)) helper.fail("porta sem selo: " + style);
            }
        }
        helper.succeed();
    }

    /** A defesa inteira, do chegar perto ao abrir da porta. A luta com os fogos-fátuos fica para a de cliente. */
    @GameTest(structure = FIELD, skyAccess = true, maxTicks = 700)
    public void onlyMagicOpensTheTower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TowerHeartBlockEntity heart = raise(helper, Direction.SOUTH, TowerShape.Style.BLUE);
        ServerPlayer player = visitor(helper);
        BlockPos wall = heart.origin().offset(0, 3, TowerShape.WARD_RADIUS);
        put(helper, player, 0, 1, 30);
        helper.startSequence()
                .thenIdle(25)
                .thenExecute(() -> {
                    if (heart.stage() != Stage.QUIET) helper.fail("de longe a torre não devia acordar");
                    if (heart.mage() == null || level.getEntity(heart.mage()) == null) helper.fail("a torre devia ter um mago");
                    put(helper, player, 0, 1, TowerShape.WARD_RADIUS + 3);
                })
                .thenIdle(70)
                .thenExecute(() -> {
                    if (heart.stage() != Stage.BARRIER || !heart.settled()) helper.fail("a barreira devia estar de pé: " + heart.stage());
                    if (!level.getBlockState(wall).is(ArcanaBlocks.TOWER_WARD)) helper.fail("faltou barreira na frente da porta");
                    // a parede da torre não se quebra, nem a barreira
                    BlockPos brick = heart.origin().offset(5, 1, 0);
                    var was = level.getBlockState(brick);
                    // (o jogador das provas é sempre criativo, e o criativo pode: aqui vale um de sobrevivência)
                    var miner = helper.makeMockServerPlayer(GameType.SURVIVAL);
                    boolean may = net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level, miner, brick, was, null);
                    if (may || was.isAir()) helper.fail("deu para quebrar a parede com a defesa de pé");
                    if (level.getBlockState(wall).getDestroySpeed(level, wall) >= 0) helper.fail("a barreira não devia se quebrar à mão");
                    // flecha não conta
                    var arrow = net.minecraft.world.entity.EntityTypes.ARROW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    shoot(level, arrow, player, wall);
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    if (heart.hits() != 0) helper.fail("uma flecha feriu a barreira");
                    // um tiro de gelo de verdade
                    FrostShardEntity shard = new FrostShardEntity(level, player, 1.0f);
                    shoot(level, shard, player, wall);
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    if (heart.hits() < 1) helper.fail("o gelo da varinha devia ferir a barreira");
                    int before = heart.hits();
                    for (int i = 0; i < 5; i++) Towers.magic(level, wall, player);
                    if (heart.hits() > before + 1) helper.fail("cinco golpes no mesmo instante contaram " + (heart.hits() - before));
                })
                .thenExecuteFor(TowerHeartBlockEntity.HITS * (TowerHeartBlockEntity.HIT_PAUSE + 1), () -> Towers.magic(level, wall, player))
                .thenIdle(10)
                .thenExecute(() -> {
                    // fora do pacífico, saem os guardiões: aqui caem todos de uma vez
                    System.out.println("TORRE " + level.getDifficulty() + ", " + heart.stage() + ", guardioes: " + heart.wisps().size());
                    for (var id : java.util.List.copyOf(heart.wisps())) if (level.getEntity(id) != null) level.getEntity(id).kill(level);
                })
                .thenIdle(70)
                .thenExecute(() -> {
                    if (heart.stage() != Stage.OPEN || !heart.settled()) helper.fail("a torre devia estar aberta: " + heart.stage());
                    for (BlockPos at : TowerShape.shell()) {
                        if (level.getBlockState(heart.origin().offset(at)).is(ArcanaBlocks.TOWER_WARD)) helper.fail("sobrou barreira em " + at);
                    }
                    for (int y : new int[] {1, 2, 3, 19, 20, 21}) {
                        if (!level.getBlockState(heart.origin().offset(0, y, 5)).isAir()) helper.fail("a porta devia estar livre em " + y);
                    }
                    if (Towers.guarded(level, heart.origin().offset(5, 1, 0))) helper.fail("vencida a defesa, a torre se quebra como qualquer uma");
                })
                .thenSucceed();
    }

    /** Cada projétil do rótulo, atirado de verdade, fere a barreira. */
    @GameTest(structure = FIELD, skyAccess = true, maxTicks = 700)
    public void everyMagicProjectileHurtsTheBarrier(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TowerHeartBlockEntity heart = raise(helper, Direction.NORTH, TowerShape.Style.VIOLET);
        if (!helper.getLevel().getBlockState(TowerShape.at(heart.origin(), Direction.NORTH, 0, 2, 5)).is(ArcanaBlocks.TOWER_WARD)) helper.fail("porta sem selo");
        ServerPlayer player = visitor(helper);
        BlockPos wall = heart.origin().offset(0, 6, TowerShape.WARD_RADIUS);
        put(helper, player, 0, 1, TowerShape.WARD_RADIUS + 3);
        var types = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(Towers.MAGIC)).toList();
        if (types.size() < 10) helper.fail("o rótulo dos projéteis de magia veio com " + types.size());
        var missed = new java.util.ArrayList<String>();
        int[] before = new int[1];
        var sequence = helper.startSequence().thenIdle(70);
        for (var type : types) {
            sequence = sequence.thenExecute(() -> {
                before[0] = heart.hits();
                if (type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND) instanceof Projectile what) shoot(level, what, player, wall);
            }).thenIdle(25).thenExecute(() -> {
                if (heart.hits() == before[0]) missed.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
            });
        }
        sequence.thenExecute(() -> {
            if (!missed.isEmpty()) helper.fail("não ferem a barreira: " + missed);
        }).thenSucceed();
    }

    /** Quem desiste e vai embora encontra a defesa inteira de novo. */
    @GameTest(structure = FIELD, skyAccess = true, maxTicks = 900)
    public void theDefenceComesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TowerHeartBlockEntity heart = raise(helper, Direction.EAST, TowerShape.Style.STONE);
        if (!helper.getLevel().getBlockState(TowerShape.at(heart.origin(), Direction.EAST, 0, 2, 5)).is(ArcanaBlocks.TOWER_WARD)) helper.fail("porta sem selo");
        ServerPlayer player = visitor(helper);
        BlockPos wall = heart.origin().offset(TowerShape.WARD_RADIUS, 3, 0);
        put(helper, player, 18, 1, 0);
        helper.startSequence()
                .thenIdle(60)
                .thenExecute(() -> {
                    Towers.magic(level, wall, player);
                    if (heart.hits() != 1) helper.fail("o golpe devia contar");
                    put(helper, player, 0, 130, -120);
                })
                .thenIdle(700)
                .thenExecute(() -> {
                    if (heart.stage() != Stage.QUIET || !heart.settled() || heart.hits() != 0) helper.fail("a defesa devia ter voltado ao começo: " + heart.stage() + " " + heart.hits());
                    if (level.getBlockState(wall).is(ArcanaBlocks.TOWER_WARD)) helper.fail("sobrou barreira sem ninguém por perto");
                })
                .thenSucceed();
    }

    /** O fogo-fátuo que acaba de nascer longe do centro do mundo não trava o servidor (as provas rodam a milhões de blocos). */
    @GameTest(maxTicks = 40)
    public void aNewbornWispDoesNotStallTheServer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var wisp = net.thaumcraft.registry.TCEntities.WISP.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        Vec3 at = Vec3.atCenterOf(helper.absolutePos(new BlockPos(4, 5, 4)));
        wisp.snapTo(at.x, at.y, at.z);
        long start = System.nanoTime();
        for (int i = 0; i < 20; i++) wisp.tick();
        long ms = (System.nanoTime() - start) / 1_000_000L;
        wisp.discard();
        if (ms > 500) helper.fail("vinte batidas de um fogo-fátuo levaram " + ms + " ms");
        helper.succeed();
    }

    /** Nenhum bioma traz mais mago solto. */
    @GameTest(maxTicks = 20)
    public void noMageWandersTheWorld(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var mobs = level.getChunkSource().getGenerator().getMobsAt(level, level.structureManager(), MobCategory.MONSTER, helper.absolutePos(BlockPos.ZERO));
        boolean hecate = false;
        for (var entry : mobs.unwrap()) {
            var type = entry.value().type();
            if (type == ArcanaEntities.LIGHT_MAGE || type == ArcanaEntities.DARK_MAGE) helper.fail("ainda nasce mago solto");
            hecate |= type == ArcanaEntities.HECATE;
        }
        // a Hécate segue nascendo: é ela que prova que a lista é a certa
        if (!hecate) helper.fail("a lista de monstros do bioma veio sem a Hécate");
        helper.succeed();
    }

    private static void shoot(ServerLevel level, Projectile what, ServerPlayer who, BlockPos wall) {
        what.setOwner(who);
        Vec3 at = Vec3.atCenterOf(wall).add(0, 0, 1.4);
        what.snapTo(at.x, at.y, at.z);
        what.setDeltaMovement(0, 0, -1.2);
        level.addFreshEntity(what);
    }
}
