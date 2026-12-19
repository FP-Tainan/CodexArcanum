package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.altar.CraftingAltarBlockEntity;
import net.thaumcraft.arcana.altar.CraftingAltarStructure;
import net.thaumcraft.arcana.altar.OtherworldAuraBlockEntity;
import net.thaumcraft.arcana.altar.SpellRecipeBook;
import net.thaumcraft.arcana.altar.SpellRecipes;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlock;
import net.thaumcraft.arcana.flicker.CrystalMarkerType;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;

/**
 * O Altar de Criação visto: a figura de quartzo montada, com o altar vestido de quartzo e as runas por cima, ao
 * lado de um altar solto; o púlpito mostrando o próximo reagente; a Aura do Outro Mundo girando e o Ajudante das
 * Sombras a caminho do baú, com o Cristal de Exportação de Feitiço em cima.
 */
public class ArcanaAltarClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        BlockPos[] base = new BlockPos[1];
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");
            server.runCommand("gamerule doDaylightCycle false");
            server.runCommand("weather clear");
            server.runCommand("tp @p ~ ~40 ~ 180 10");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                jogador.getAbilities().flying = true;
                jogador.onUpdateAbilities();
                ServerLevel nível = (ServerLevel) jogador.level();
                BlockPos pé = jogador.blockPosition();
                base[0] = pé;
                for (int x = -9; x <= 9; x++) {
                    for (int z = -14; z <= 2; z++) {
                        nível.setBlock(pé.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                // a figura de quartzo com ouro, o altar no alto
                BlockPos altar = pé.offset(0, 3, -8);
                CraftingAltarStructure.build(nível, altar, true, CraftingAltarStructure.MATERIALS.get(2), Blocks.GOLD_BLOCK, 2);
                nível.setBlock(altar, ArcanaBlocks.CRAFTING_ALTAR.defaultBlockState(), Block.UPDATE_ALL);
                var dele = (CraftingAltarBlockEntity) nível.getBlockEntity(altar);
                dele.recheck(nível);
                var púlpito = (ArcaneLecternBlockEntity) nível.getBlockEntity(dele.structure().lectern());
                púlpito.setBook(SpellRecipeBook.write(Spell.of(Shapes.SELF, Essences.HEAL), jogador.getGameProfile().name()));
                // um altar solto, sem figura, para ver a pedra com as runas
                nível.setBlock(pé.offset(-5, 0, -3), ArcanaBlocks.CRAFTING_ALTAR.defaultBlockState(), Block.UPDATE_ALL);

                // a Aura, o baú com os reagentes e o Cristal de Exportação em cima dele
                BlockPos aura = pé.offset(5, 1, -6);
                nível.setBlock(aura, ArcanaBlocks.OTHERWORLD_AURA.defaultBlockState(), Block.UPDATE_ALL);
                var dela = (OtherworldAuraBlockEntity) nível.getBlockEntity(aura);
                dela.setOwner(jogador.getGameProfile().name());
                dela.setPower(PowerType.DARK, OtherworldAuraBlockEntity.CAPACITY);
                BlockPos baúOnde = pé.offset(6, 0, -3);
                nível.setBlock(baúOnde, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), Block.UPDATE_ALL);
                var baú = (ChestBlockEntity) nível.getBlockEntity(baúOnde);
                int casa = 0;
                for (var passo : SpellRecipes.guide(Spell.of(Shapes.SELF, Essences.HEAL))) {
                    if (passo.reagent() instanceof SpellRecipes.Thing coisa) baú.setItem(casa++, coisa.icon().get());
                }
                baú.setItem(casa, new ItemStack(ArcanaItems.SPELL_PARCHMENT));
                nível.setBlock(baúOnde.above(), ArcanaBlocks.CRYSTAL_MARKERS.get(CrystalMarkerType.SPELL_EXPORT).defaultBlockState()
                        .setValue(CrystalMarkerBlock.ATTACHED, Direction.DOWN), Block.UPDATE_ALL);

                // a Runa em Branco no poço acorda o altar
                nível.addFreshEntity(new ItemEntity(nível, altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5,
                        new ItemStack(ArcanaItems.RUNE_BLANK), 0.0, 0.0, 0.0));
            });
            server.runCommand("tp @p " + base[0].getX() + ".5 " + (base[0].getY() + 3) + " " + (base[0].getZ() + 1) + ".5 180 15");
            context.waitTicks(30);
            context.takeScreenshot("aa_altar_montado");

            // de perto: o púlpito com o Aum flutuando
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ServerLevel nível = (ServerLevel) jogador.level();
                var dele = (CraftingAltarBlockEntity) nível.getBlockEntity(base[0].offset(0, 3, -8));
                BlockPos lá = dele.structure().lectern();
                jogador.teleportTo(nível, lá.getX() + 0.5, lá.getY() + 1.0, lá.getZ() + 3.5, java.util.Set.of(), 180.0f, 25.0f, false);
                dela(nível, base[0]).setPower(PowerType.DARK, OtherworldAuraBlockEntity.CAPACITY);
            });
            context.waitTicks(20);
            context.takeScreenshot("aa_altar_pulpito");

            // a Aura e o Ajudante, vistos de lado
            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                ServerLevel nível = (ServerLevel) jogador.level();
                dela(nível, base[0]).setPower(PowerType.DARK, OtherworldAuraBlockEntity.CAPACITY);
                BlockPos pé = base[0];
                jogador.teleportTo(nível, pé.getX() - 2.5, pé.getY() + 2.0, pé.getZ() - 1.5, java.util.Set.of(), 235.0f, 20.0f, false);
            });
            context.waitTicks(25);
            context.takeScreenshot("aa_altar_aura_ajudante");
        }
    }

    private static OtherworldAuraBlockEntity dela(ServerLevel nível, BlockPos pé) {
        return (OtherworldAuraBlockEntity) nível.getBlockEntity(pé.offset(5, 1, -6));
    }
}
