package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.tower.TowerHeartBlockEntity;
import net.thaumcraft.arcana.tower.TowerHeartBlockEntity.Stage;
import net.thaumcraft.arcana.tower.TowerShape;
import net.thaumcraft.arcana.tower.Towers;
import net.thaumcraft.world.TCBiomes;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** As torres <b>geradas</b> num mundo comum, em cada lugar delas, e a defesa de uma do começo ao fim. */
public class ArcanaTowerClientTest implements FabricClientGameTest {
    private static final String[] PLACES = {"magical_forest", "forest", "plains", "mountain"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().adjustSettings(settings -> {
            var presets = settings.getSettings().worldgenLoadContext().lookupOrThrow(Registries.WORLD_PRESET);
            settings.setWorldType(new net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry(
                    presets.getOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL)));
            settings.setGenerateStructures(true);
            settings.setSeed("torre");
        }).create()) {
            var server = singleplayer.getServer();
            server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR));
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("difficulty normal");
            context.runOnClient(minecraft -> minecraft.options.renderDistance().set(10));

            BlockPos[] found = new BlockPos[PLACES.length];
            server.runOnServer(s -> {
                for (int i = 0; i < PLACES.length; i++) {
                    long start = System.currentTimeMillis();
                    found[i] = nearest(s.overworld(), PLACES[i]);
                    System.out.println("TORRE " + PLACES[i] + " em " + found[i] + " (" + (System.currentTimeMillis() - start) + " ms)");
                }
            });
            BlockPos[] heart = new BlockPos[1];
            BlockPos[] side = new BlockPos[1];
            for (int i = 0; i < PLACES.length; i++) {
                int place = i;
                if (found[i] == null) throw new AssertionError("nenhuma torre por perto em " + PLACES[i]);
                server.runCommand("tp @a " + found[i].getX() + " 200 " + found[i].getZ());
                context.waitTicks(60);
                server.runOnServer(s -> {
                    BlockPos here = heart(s, found[place]);
                    if (place == 0 || heart[0] == null) heart[0] = here;
                    found[place] = here;
                });
                server.runOnServer(s -> {
                    var door = s.overworld().getBlockState(found[place]).getValue(net.thaumcraft.arcana.tower.TowerHeartBlock.FACING);
                    side[0] = TowerShape.at(BlockPos.ZERO, door, 17, place < 2 ? 9 : -8, 31);
                });
                look(context, server, found[i], side[0].getX(), side[0].getY(), side[0].getZ(), 2);
                context.takeScreenshot("torre_" + PLACES[i]);
            }
            server.runOnServer(s -> oneTowerPerForest(s.overworld(), TowerShape.origin(found[0])));

            this.defence(context, singleplayer, found[0]);
        }
    }

    private static void look(ClientGameTestContext context, net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, BlockPos heart, int dx, int dy, int dz, int up) {
        server.runCommand("tp @a " + (heart.getX() + dx) + " " + (heart.getY() + dy) + " " + (heart.getZ() + dz)
                + " facing " + heart.getX() + " " + (heart.getY() + up) + " " + heart.getZ());
        context.waitTicks(60);
    }

    private static BlockPos nearest(ServerLevel level, String place) {
        var key = ResourceKey.create(Registries.STRUCTURE, Thaumcraft.id("mage_tower_" + place));
        var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key);
        var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), BlockPos.ZERO, 100, false);
        return hit == null ? null : hit.getFirst();
    }

    private static BlockPos heart(MinecraftServer s, BlockPos near) {
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            var chunk = s.overworld().getChunk((near.getX() >> 4) + dx, (near.getZ() >> 4) + dz);
            for (var entry : chunk.getBlockEntities().entrySet()) if (entry.getValue() instanceof TowerHeartBlockEntity) return entry.getKey();
        }
        throw new AssertionError("o jogo diz que há torre em " + near + ", mas não há Coração");
    }

    /** Percorre a floresta por conta própria e pede uma torre em cada pedaço dela: só um pode dizer que sim. */
    private static void oneTowerPerForest(ServerLevel level, BlockPos tower) {
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        var biomes = generator.getBiomeSource().createUncachedResolver(random);
        Structure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getValueOrThrow(ResourceKey.create(Registries.STRUCTURE, Thaumcraft.id("mage_tower_magical_forest")));
        Set<ChunkPos> seen = new HashSet<>();
        ArrayDeque<ChunkPos> queue = new ArrayDeque<>();
        queue.add(ChunkPos.containing(tower));
        int size = 0, towers = 0;
        while (!queue.isEmpty()) {
            ChunkPos at = queue.poll();
            if (!seen.add(at) || !biomes.getNoiseBiome(at.x() * 4 + 2, 50, at.z() * 4 + 2).is(TCBiomes.MAGICAL_FOREST)) continue;
            size++;
            var context = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(),
                    random.createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.EMPTY_UNCACHED), random, level.getServer().getStructureTemplateManager(), level.getSeed(), at, level, structure.biomes()::contains);
            if (structure.findValidGenerationPoint(context).isPresent()) towers++;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) queue.add(new ChunkPos(at.x() + d[0], at.z() + d[1]));
        }
        System.out.println("TORRE floresta de " + size + " pedacos, torres: " + towers);
        if (towers != 1) throw new AssertionError("a floresta de " + size + " pedaços tem " + towers + " torres");
    }

    private void defence(ClientGameTestContext context, TestSingleplayerContext singleplayer, BlockPos at) {
        var server = singleplayer.getServer();
        BlockPos origin = TowerShape.origin(at);
        look(context, server, at, 26, 4, 26, 0);
        // quem chega de verdade: em sobrevivência, com vida de sobra para a prova chegar ao fim
        server.runOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            int x = origin.getX() + 17, z = origin.getZ();
            int y = s.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            player.setGameMode(GameType.SURVIVAL);
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 6000, 4, false, false));
            player.teleportTo(x + 0.5, y, z + 0.5);
        });
        context.waitTicks(15);
        context.takeScreenshot("torre_barreira_subindo");
        context.waitTicks(60);
        server.runOnServer(s -> expect(s, at, Stage.BARRIER));
        // quem aparece lá dentro (com uma pérola, por exemplo) é posto para fora
        server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().teleportTo(origin.getX() + 9.5, origin.getY() + 6, origin.getZ() + 9.5));
        context.waitTicks(10);
        server.runOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            double far = Math.hypot(player.getX() - origin.getX() - 0.5, player.getZ() - origin.getZ() - 0.5);
            if (far < TowerShape.WARD_RADIUS) throw new AssertionError("a barreira devia pôr para fora quem entra, e ficou a " + far);
        });
        server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setGameMode(GameType.CREATIVE));
        context.waitTicks(2);
        server.runOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        });
        look(context, server, at, 32, 6, 34, 0);
        context.takeScreenshot("torre_barreira");
        server.runOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            int x = origin.getX() + 17, z = origin.getZ();
            player.setGameMode(GameType.SURVIVAL);
            player.teleportTo(x + 0.5, s.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5);
        });
        context.waitTicks(5);
        for (int i = 0; i < TowerHeartBlockEntity.HITS; i++) {
            server.runOnServer(s -> {
                for (BlockPos cell : TowerShape.shell()) {
                    BlockPos wall = origin.offset(cell);
                    if (s.overworld().getBlockState(wall).is(net.thaumcraft.arcana.ArcanaBlocks.TOWER_WARD)) {
                        Towers.magic(s.overworld(), wall, s.getPlayerList().getPlayers().getFirst());
                        break;
                    }
                }
            });
            context.waitTicks(12);
        }
        server.runOnServer(s -> {
            TowerHeartBlockEntity heart = expect(s, at, Stage.WISPS);
            if (heart.wisps().size() != 8) throw new AssertionError("na dificuldade normal saem oito, saíram " + heart.wisps().size());
        });
        server.runCommand("execute as @a at @s run tp @s ~ ~ ~ facing " + origin.getX() + " " + (origin.getY() + 6) + " " + origin.getZ());
        context.waitTicks(40);
        context.takeScreenshot("torre_guardioes");
        float[] hurt = new float[1];
        server.runOnServer(s -> {
            // sem a proteção, os guardiões ferem de verdade
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            player.removeAllEffects();
            hurt[0] = player.getHealth();
        });
        context.waitTicks(100);
        server.runOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
            System.out.println("TORRE vida em cinco segundos: " + hurt[0] + " -> " + player.getHealth());
            if (player.getHealth() >= hurt[0]) throw new AssertionError("os guardiões não atacaram ninguém");
            player.setHealth(20.0f);
            TowerHeartBlockEntity heart = expect(s, at, Stage.WISPS);
            for (var id : heart.wisps()) s.overworld().getEntity(id).kill(s.overworld());
        });
        context.waitTicks(60);
        server.runOnServer(s -> {
            TowerHeartBlockEntity heart = expect(s, at, Stage.OPEN);
            var mage = s.overworld().getEntity(heart.mage());
            if (mage == null || !mage.isAlive()) throw new AssertionError("o mago devia estar na torre");
            if (mage.distanceToSqr(at.getX() + 0.5, at.getY(), at.getZ() + 0.5) > 100.0) throw new AssertionError("o mago saiu de casa: " + mage.position());
            s.getPlayerList().getPlayers().getFirst().setGameMode(GameType.SPECTATOR);
        });
        server.runCommand("tp @a " + (at.getX() - 3.5) + " " + (at.getY() + 0.6) + " " + (at.getZ() - 2.5) + " facing " + at.getX() + " " + (at.getY() + 1) + " " + (at.getZ() + 4));
        context.waitTicks(40);
        context.takeScreenshot("torre_quarto");
        server.runCommand("tp @a " + (at.getX() - 3.2) + " " + (at.getY() - 17.5) + " " + (at.getZ() + 1.5) + " facing " + (at.getX() + 3) + " " + (at.getY() - 17) + " " + (at.getZ() - 2));
        context.waitTicks(40);
        context.takeScreenshot("torre_terreo");
        server.runCommand("time set midnight");
        look(context, server, at, 20, -6, 30, 0);
        context.takeScreenshot("torre_noite");
    }

    private static TowerHeartBlockEntity expect(MinecraftServer s, BlockPos at, Stage stage) {
        if (!(s.overworld().getBlockEntity(at) instanceof TowerHeartBlockEntity heart)) throw new AssertionError("sem Coração em " + at);
        if (heart.stage() != stage) throw new AssertionError("a defesa devia estar em " + stage + ", está em " + heart.stage() + " (golpes: " + heart.hits() + ", guardiões: " + heart.wisps().size() + ")");
        return heart;
    }
}
