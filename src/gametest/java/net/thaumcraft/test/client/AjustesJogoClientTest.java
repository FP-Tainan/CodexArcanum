package net.thaumcraft.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.InscriptionTableBlock;
import net.thaumcraft.arcana.OcculusBlock;
import net.thaumcraft.registry.TCBlocks;

/**
 * As fotos dos <b>ajustes pedidos depois do primeiro jogo de verdade</b>: o que só se confere vendo.
 *
 * <ul>
 *   <li>a <b>catana</b> na mão, com o fio para baixo, e a <b>bainha</b> pendurada na cintura;</li>
 *   <li>o <b>Óculus</b> olhando para os quatro lados;</li>
 *   <li>a <b>Mesa de Inscrição</b> inteira, de dois blocos;</li>
 *   <li>o <b>Obelisco</b> de perto, com o céu por dentro;</li>
 *   <li>a <b>Foice da Natureza</b> segura pelo cabo;</li>
 *   <li>a <b>Mão da Morte</b>, fechada e aberta em foice;</li>
 *   <li>e as abas do <b>livro de biomas</b> em português, onde os nomes compridos saíam para fora.</li>
 * </ul>
 */
public class AjustesJogoClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            var server = singleplayer.getServer();
            server.runCommand("gamemode creative @p");
            server.runCommand("time set noon");

            server.runOnServer(s -> {
                var jogador = s.getPlayerList().getPlayers().getFirst();
                var level = (ServerLevel) jogador.level();
                for (int x = -4; x <= 12; x++) {
                    for (int z = -6; z <= 6; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -60, z), Blocks.SMOOTH_QUARTZ.defaultBlockState());
                        for (int y = -59; y <= -52; y++) {
                            level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                // os quatro Óculus, cada um olhando para um lado
                Direction[] lados = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
                for (int i = 0; i < 4; i++) {
                    level.setBlockAndUpdate(new BlockPos(4, -59, -4 + i),
                            ArcanaBlocks.OCCULUS.defaultBlockState().setValue(OcculusBlock.FACING, lados[i]));
                }
                // a Mesa inteira, olhando para quem vem do oeste: a esquerda e, à direita dela, a direita
                BlockPos esquerda = new BlockPos(4, -59, 2);
                var mesa = ArcanaBlocks.INSCRIPTION_TABLE.defaultBlockState()
                        .setValue(InscriptionTableBlock.FACING, Direction.WEST);
                level.setBlockAndUpdate(esquerda, mesa.setValue(InscriptionTableBlock.HALF, InscriptionTableBlock.Metade.LEFT));
                level.setBlockAndUpdate(InscriptionTableBlock.outraMetade(esquerda,
                                mesa.setValue(InscriptionTableBlock.HALF, InscriptionTableBlock.Metade.LEFT)),
                        mesa.setValue(InscriptionTableBlock.HALF, InscriptionTableBlock.Metade.RIGHT));
                // e o Obelisco, mais adiante
                level.setBlockAndUpdate(new BlockPos(10, -59, 0), TCBlocks.ELDRITCH_OBELISK.defaultBlockState());
            });

            // os blocos, de frente
            server.runCommand("tp @p 0 -59 0 -90 15");
            context.waitTicks(40);
            context.takeScreenshot("aj_blocos");
            server.runCommand("tp @p 4 -55 -1 -90 70");
            context.waitTicks(20);
            context.takeScreenshot("aj_blocos_de_cima");

            // o Obelisco de perto, onde o céu de dentro aparece
            server.runCommand("tp @p 6.5 -59 0.5 -90 -20");
            context.waitTicks(30);
            context.takeScreenshot("aj_obelisco");

            // as coisas na mão
            server.runCommand("clear @p");
            server.runCommand("give @p thaumcraft:shadowmetal_fortress_blade");
            server.runCommand("give @p thaumcraft:nature_guardian_scythe");
            server.runCommand("give @p minecraft:stick");
            server.runCommand("give @p thaumcraft:deaths_hand");
            server.runCommand("give @p thaumcraft:deaths_hand[thaumcraft:scythe_deployed=true]");
            server.runCommand("tp @p 0 -59 0 -90 0");
            context.runOnClient(minecraft -> {
                minecraft.options.fov().set(40);
                if (minecraft.player != null) minecraft.player.getInventory().setSelectedSlot(0);
            });
            context.waitTicks(20);
            context.takeScreenshot("aj_catana_1p");

            // de frente e de lado, em terceira pessoa, com a lente fechada para se ver o fio
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(20);
            endireita(context);
            context.takeScreenshot("aj_catana_3p_frente");
            server.runCommand("tp @p 0 -59 0 0 0");
            context.waitTicks(20);
            deLado(context, -75.0f);
            context.takeScreenshot("aj_catana_3p_lado");

            // a bainha, com a lâmina fora da mão
            context.runOnClient(minecraft -> {
                if (minecraft.player != null) minecraft.player.getInventory().setSelectedSlot(2);
            });
            context.waitTicks(20);
            deLado(context, 75.0f);
            context.takeScreenshot("aj_bainha_lado");
            server.runCommand("tp @p 0 -59 0 -90 0");
            context.waitTicks(20);
            endireita(context);
            context.takeScreenshot("aj_bainha_frente");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitTicks(20);
            endireita(context);
            context.takeScreenshot("aj_bainha_costas");

            // a Foice da Natureza
            context.runOnClient(minecraft -> {
                minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                if (minecraft.player != null) minecraft.player.getInventory().setSelectedSlot(1);
            });
            server.runCommand("tp @p 0 -59 0 0 0");
            context.waitTicks(20);
            deLado(context, -75.0f);
            context.takeScreenshot("aj_foice_3p");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.FIRST_PERSON));
            context.waitTicks(20);
            context.takeScreenshot("aj_foice_1p");

            // a Mão da Morte, fechada e aberta
            context.runOnClient(minecraft -> {
                if (minecraft.player != null) minecraft.player.getInventory().setSelectedSlot(3);
            });
            context.waitTicks(20);
            context.takeScreenshot("aj_mao_1p");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(20);
            deLado(context, -75.0f);
            context.takeScreenshot("aj_mao_3p");
            // aberta, ela só fica com as roupas da Morte vestidas
            server.runCommand("item replace entity @p armor.head with thaumcraft:deaths_hood");
            server.runCommand("item replace entity @p armor.chest with thaumcraft:deaths_robe");
            server.runCommand("item replace entity @p armor.feet with thaumcraft:deaths_boots");
            // e abre-se depois de vestidas: sem elas ela já se fechou sozinha
            server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(4)
                    .set(net.thaumcraft.occulta.OccultaComponents.SCYTHE_DEPLOYED, true));
            context.waitTicks(5);
            context.runOnClient(minecraft -> {
                if (minecraft.player != null) minecraft.player.getInventory().setSelectedSlot(4);
            });
            context.waitTicks(20);
            deLado(context, -75.0f);
            context.takeScreenshot("aj_mao_foice_3p");
            context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.FIRST_PERSON));
            context.waitTicks(20);
            context.takeScreenshot("aj_mao_foice_1p");

            // o inventário, com a Mesa e as catanas como ícone
            server.runCommand("give @p thaumcraft:inscription_table");
            context.runOnClient(minecraft -> {
                minecraft.options.fov().set(70);
                minecraft.setScreenAndShow(
                        new net.minecraft.client.gui.screens.inventory.InventoryScreen(minecraft.player));
            });
            context.waitTicks(20);
            context.takeScreenshot("aj_inventario");
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(null));

            // e a aba de inventário do criativo, onde as casas de bijuteria caíam em cima da barra de baixo
            server.runCommand("give @p thaumcraft:runic_amulet");
            context.runOnClient(minecraft -> {
                var tela = new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(minecraft.player,
                        minecraft.player.connection.enabledFeatures(), false);
                minecraft.setScreenAndShow(tela);
                try {
                    var escolhe = net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class
                            .getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class);
                    escolhe.setAccessible(true);
                    escolhe.invoke(tela, net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB
                            .getValueOrThrow(net.minecraft.world.item.CreativeModeTabs.INVENTORY));
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("aj_inventario_criativo");
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(null));

            // e o livro de biomas em português
            context.runOnClient(minecraft -> {
                minecraft.getLanguageManager().setSelected("pt_br");
                minecraft.reloadResourcePacks();
            });
            context.waitFor(minecraft -> minecraft.gui.overlay() == null, 1200);
            context.waitTicks(10);
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(new net.thaumcraft.occulta.client.BiomeBookScreen(
                    new net.minecraft.world.item.ItemStack(net.thaumcraft.occulta.OccultaItems.BIOME_BOOK))));
            context.waitTicks(20);
            context.takeScreenshot("aj_livro_biomas");
            context.runOnClient(minecraft -> minecraft.setScreenAndShow(null));
        }
    }

    /**
     * Põe o corpo de frente para onde a cabeça olha. Parado, o corpo só segue a cabeça quando ela vira mais de
     * cinquenta graus, e as fotos em terceira pessoa saíam com o corpo de viés: a lâmina e a foice pareciam
     * apontar para o lado.
     */
    /**
     * Vira o corpo de lado para a câmera de frente: o corpo fica a {@code graus} da cabeça, que é até onde o jogo
     * deixa os dois se afastarem. Assim a lente de frente vê o lado de quem segura.
     */
    private static void deLado(ClientGameTestContext context, float graus) {
        context.runOnClient(minecraft -> {
            var eu = minecraft.player;
            if (eu == null) return;
            eu.setYHeadRot(eu.getYRot());
            eu.yHeadRotO = eu.getYRot();
            eu.setYBodyRot(eu.getYRot() + graus);
            eu.yBodyRotO = eu.getYRot() + graus;
        });
        context.waitTicks(2);
    }

    private static void endireita(ClientGameTestContext context) {
        context.runOnClient(minecraft -> {
            var eu = minecraft.player;
            if (eu == null) return;
            eu.setYBodyRot(eu.getYRot());
            eu.yBodyRotO = eu.getYRot();
            eu.setYHeadRot(eu.getYRot());
            eu.yHeadRotO = eu.getYRot();
        });
        context.waitTicks(2);
    }
}
