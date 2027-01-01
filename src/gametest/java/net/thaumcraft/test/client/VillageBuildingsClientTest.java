package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.phys.AABB;

/** As casas que o mod põe na vila, vistas: telhado, placa, vidraças e degrau da porta. */
public class VillageBuildingsClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("gamerule spawn_mobs false");
            server.runCommand("gamemode spectator @a");
            server.runOnServer(s -> {
                build(s, "thaumcraft:village/apothecary_plains", new BlockPos(100, -60, 100));
                build(s, "thaumcraft:village/bookshop_plains", new BlockPos(116, -60, 100));
                build(s, "thaumcraft:village/witch_hut_plains", new BlockPos(133, -60, 100));
                build(s, "thaumcraft:swamp_coven", new BlockPos(160, -60, 100));
            });
            server.runCommand("tp @a 119 -54 85 facing 119 -57 104");
            context.waitTicks(60);
            world.getConnection().waitForChunksRender();
            context.takeScreenshot("vila_casas");
            server.runCommand("tp @a 103 -58 94 facing 103 -58 101");
            context.waitTicks(20);
            context.takeScreenshot("vila_boticario");
            server.runCommand("tp @a 174 -46 92 facing 174 -58 112");
            context.waitTicks(40);
            world.getConnection().waitForChunksRender();
            context.takeScreenshot("vila_coven");
        }
    }

    /** Monta a peça como a vila a monta: sem avisar os vizinhos, que é o que deixa à mostra o erro do molde. */
    private static void build(MinecraftServer server, String template, BlockPos at) {
        var level = server.overworld();
        var templates = server.getStructureTemplateManager();
        var piece = StructurePoolElement.single(template).apply(StructureTemplatePool.Projection.RIGID);
        var box = piece.getBoundingBox(templates, at, Rotation.NONE);
        piece.place(templates, level, level.structureManager(), level.getChunkSource().getGenerator(), at, at, Rotation.NONE, box, level.getRandom(), LiquidSettings.IGNORE_WATERLOGGING, false);
        level.getEntitiesOfClass(Mob.class, AABB.of(box).inflate(2.0)).forEach(Mob::discard);
    }
}
