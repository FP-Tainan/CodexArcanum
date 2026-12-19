package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.keystone.AstralBarrierBlockEntity;
import net.thaumcraft.arcana.keystone.KeystoneChestBlockEntity;
import net.thaumcraft.arcana.keystone.KeystoneLockBlockEntity;
import net.thaumcraft.arcana.keystone.KeystoneMenus;
import net.thaumcraft.arcana.keystone.KeystoneReceptacleBlock;
import net.thaumcraft.arcana.keystone.KeystoneReceptacleBlockEntity;
import net.thaumcraft.arcana.keystone.Keystones;
import net.thaumcraft.arcana.keystone.SeerStoneBlock;
import net.thaumcraft.arcana.keystone.SeerStoneBlockEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;

import java.util.List;

/** As fechaduras de runa do Ars Magica 2: a pedra, as portas, o baú, o portal, a barreira e a pedra-vidente. */
public class ArcanaKeystoneGameTest {
    private static ItemStack runa(DyeColor cor) {
        return new ItemStack(ArcanaItems.RUNES.get(cor));
    }

    private static ItemStack pedra(ItemStack... runas) {
        ItemStack pedra = new ItemStack(ArcanaItems.KEYSTONE);
        pedra.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(runas)));
        return pedra;
    }

    private static ServerPlayer gente(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        return quem;
    }

    /** A conta do original: um bit por runa, dezesseis adiante a cada casa, e as casas vazias não contam. */
    @GameTest
    public void theKeyIsTheOriginalSum(GameTestHelper helper) {
        helper.assertTrue(Keystones.key(List.of()) == 0L, "sem runa, sem chave");
        helper.assertTrue(Keystones.key(List.of(runa(DyeColor.BLACK))) == 1L, "a preta é o primeiro bit");
        helper.assertTrue(Keystones.key(List.of(new ItemStack(ArcanaItems.RUNE_BLANK))) == 2L, "a em branco é o segundo");
        long duas = Keystones.key(List.of(runa(DyeColor.BLACK), runa(DyeColor.BLUE)));
        helper.assertTrue(duas == (1L | (4L << 16)), "a segunda vai dezesseis bits adiante: " + duas);
        long comVão = Keystones.key(List.of(runa(DyeColor.BLACK), ItemStack.EMPTY, runa(DyeColor.BLUE)));
        helper.assertTrue(comVão == duas, "a casa vazia não conta");
        long trocada = Keystones.key(List.of(runa(DyeColor.BLUE), runa(DyeColor.BLACK)));
        helper.assertTrue(trocada != duas, "a ordem conta");
        helper.assertTrue(Keystones.keyOf(pedra(runa(DyeColor.BLACK), runa(DyeColor.BLUE))) == duas, "a pedra guarda as runas");
        helper.succeed();
    }

    /** A porta só abre para quem leva a pedra certa na mochila — e abre junto a vizinha. */
    @GameTest
    public void theDoorOpensWithTheRightKeystone(GameTestHelper helper) {
        BlockState baixo = ArcanaBlocks.KEYSTONE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
        helper.setBlock(new BlockPos(1, 2, 1), baixo.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
        helper.setBlock(new BlockPos(1, 3, 1), baixo.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        helper.setBlock(new BlockPos(2, 2, 1), baixo.setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT));
        helper.setBlock(new BlockPos(2, 3, 1), baixo.setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        KeystoneLockBlockEntity fechadura = helper.getBlockEntity(new BlockPos(1, 2, 1), KeystoneLockBlockEntity.class);
        fechadura.setItem(0, runa(DyeColor.RED));

        ServerPlayer quem = gente(helper);
        helper.useBlock(new BlockPos(1, 3, 1), quem);
        helper.assertBlockProperty(new BlockPos(1, 2, 1), DoorBlock.OPEN, false);

        quem.getInventory().setItem(5, pedra(runa(DyeColor.BLUE)));
        helper.useBlock(new BlockPos(1, 2, 1), quem);
        helper.assertBlockProperty(new BlockPos(1, 2, 1), DoorBlock.OPEN, false);

        quem.getInventory().setItem(6, pedra(runa(DyeColor.RED)));
        helper.useBlock(new BlockPos(1, 3, 1), quem);
        helper.assertBlockProperty(new BlockPos(1, 2, 1), DoorBlock.OPEN, true);
        helper.assertBlockProperty(new BlockPos(2, 2, 1), DoorBlock.OPEN, true);

        BlockState porta = helper.getBlockState(new BlockPos(1, 2, 1));
        ServerPlayer outro = gente(helper);
        helper.assertTrue(porta.getDestroyProgress(outro, helper.getLevel(), helper.absolutePos(new BlockPos(1, 2, 1))) == 0.0f,
                "sem a pedra, não quebra");
        helper.assertTrue(porta.getDestroyProgress(quem, helper.getLevel(), helper.absolutePos(new BlockPos(1, 2, 1))) > 0.0f,
                "com a pedra, quebra");
        helper.succeed();
    }

    /** A casa-fantasma grava uma cópia e deixa a runa na mão; de mão vazia, apaga. */
    @GameTest
    public void theGhostSlotCopies(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 2, 1), ArcanaBlocks.KEYSTONE_TRAPDOOR);
        KeystoneLockBlockEntity fechadura = helper.getBlockEntity(new BlockPos(1, 2, 1), KeystoneLockBlockEntity.class);
        ServerPlayer quem = gente(helper);
        KeystoneMenus.Lock tela = new KeystoneMenus.Lock(1, quem.getInventory(), fechadura);
        tela.setCarried(runa(DyeColor.GREEN).copyWithCount(4));
        tela.clicked(1, 0, ContainerInput.PICKUP, quem);
        helper.assertTrue(fechadura.getItem(1).is(ArcanaItems.RUNES.get(DyeColor.GREEN)), "a fechadura tem a runa");
        helper.assertTrue(tela.getCarried().getCount() == 4, "e a mão não perdeu nenhuma");
        tela.setCarried(new ItemStack(net.minecraft.world.item.Items.DIRT));
        tela.clicked(0, 0, ContainerInput.PICKUP, quem);
        helper.assertTrue(fechadura.getItem(0).isEmpty(), "terra não é runa");
        tela.setCarried(ItemStack.EMPTY);
        tela.clicked(1, 0, ContainerInput.PICKUP, quem);
        helper.assertTrue(fechadura.getItem(1).isEmpty(), "de mão vazia, apaga");
        helper.succeed();
    }

    /** A tela da pedra grava as runas nela ao fechar. */
    @GameTest
    public void theKeystoneKeepsItsRunes(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.getInventory().setItem(0, new ItemStack(ArcanaItems.KEYSTONE));
        quem.getInventory().setSelectedSlot(0);
        KeystoneMenus.Stone tela = new KeystoneMenus.Stone(1, quem.getInventory(), 0);
        tela.getSlot(0).set(runa(DyeColor.PURPLE));
        tela.getSlot(1).set(runa(DyeColor.ORANGE));
        tela.removed(quem);
        long chave = Keystones.keyOf(quem.getInventory().getItem(0));
        helper.assertTrue(chave == Keystones.key(List.of(runa(DyeColor.PURPLE), runa(DyeColor.ORANGE))), "a pedra guardou: " + chave);
        helper.assertFalse(tela.getSlot(30).mayPickup(quem), "a pedra aberta não sai do lugar");
        helper.succeed();
    }

    /** O baú: as runas não entram por funil, e sem a pedra não quebra. */
    @GameTest
    public void theChestIsLocked(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 2, 1), ArcanaBlocks.KEYSTONE_CHEST);
        KeystoneChestBlockEntity baú = helper.getBlockEntity(new BlockPos(1, 2, 1), KeystoneChestBlockEntity.class);
        helper.assertTrue(baú.canPlaceItem(0, new ItemStack(net.minecraft.world.item.Items.DIRT)), "o baú guarda");
        helper.assertFalse(baú.canPlaceItem(KeystoneChestBlockEntity.STORAGE, runa(DyeColor.RED)), "a fechadura não");
        baú.setItem(KeystoneChestBlockEntity.STORAGE, runa(DyeColor.WHITE));
        ServerPlayer quem = gente(helper);
        BlockState feitio = helper.getBlockState(new BlockPos(1, 2, 1));
        BlockPos onde = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.assertTrue(feitio.getDestroyProgress(quem, helper.getLevel(), onde) == 0.0f, "trancado, não quebra");
        quem.getInventory().setItem(3, pedra(runa(DyeColor.WHITE)));
        helper.assertTrue(feitio.getDestroyProgress(quem, helper.getLevel(), onde) > 0.0f, "com a pedra, quebra");
        helper.succeed();
    }

    /** Monta o arco do portal em volta de {@code topo}, que olha para o norte: o arco corre de leste a oeste. */
    private static void arco(GameTestHelper helper, BlockPos topo) {
        Direction lado = Direction.NORTH.getClockWise();
        BlockState tijolo = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState degrau = Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        for (int s = -1; s <= 1; s += 2) {
            helper.setBlock(topo.relative(lado, s), tijolo);
            helper.setBlock(topo.relative(lado, s).below(1), degrau);
            helper.setBlock(topo.relative(lado, 2 * s).below(1), tijolo);
            helper.setBlock(topo.relative(lado, 2 * s).below(2), tijolo);
            helper.setBlock(topo.relative(lado, 2 * s).below(3), tijolo);
            helper.setBlock(topo.relative(lado, s).below(3), degrau);
        }
        for (int l = -2; l <= 2; l++) helper.setBlock(topo.relative(lado, l).below(4), tijolo);
    }

    /** O arco, o Etherium e a chave: quem entra no vão sai no outro receptáculo de mesma chave. */
    @GameTest(maxTicks = 60)
    public void theGatewayTakesYouToTheMatchingReceptacle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos topo = new BlockPos(3, 5, 2);
        BlockState portalNorte = ArcanaBlocks.KEYSTONE_RECEPTACLE.defaultBlockState().setValue(KeystoneReceptacleBlock.FACING, Direction.NORTH);
        helper.setBlock(topo, portalNorte);
        KeystoneReceptacleBlockEntity portal = helper.getBlockEntity(topo, KeystoneReceptacleBlockEntity.class);
        helper.assertFalse(portal.checkStructure(), "sem arco, não acende");
        arco(helper, topo);
        helper.assertTrue(portal.checkStructure(), "o arco está de pé");
        helper.assertFalse(portal.canActivate(), "sem Etherium, não acende");
        PowerNodes.of(level).setPower(portal.getBlockPos(), portal, PowerType.NEUTRAL, 1000.0f);
        helper.assertTrue(portal.canActivate(), "com Etherium, acende");

        // o outro lado: só a chave dele importa, e é uma combinação que nenhum outro teste usa
        List<ItemStack> runas = List.of(runa(DyeColor.PURPLE), runa(DyeColor.LIME), runa(DyeColor.PINK));
        BlockPos lá = new BlockPos(6, 6, 6);
        helper.setBlock(lá, portalNorte.setValue(KeystoneReceptacleBlock.FACING, Direction.EAST));
        KeystoneReceptacleBlockEntity destino = helper.getBlockEntity(lá, KeystoneReceptacleBlockEntity.class);
        for (int i = 0; i < 3; i++) destino.setItem(i, runas.get(i).copy());
        long chave = Keystones.key(runas);
        helper.assertTrue(KeystoneReceptacleBlockEntity.next(level, portal.getBlockPos(), chave).equals(destino.getBlockPos()),
                "o próximo com a chave é o de lá");

        portal.setActive(chave);
        ArmorStand boneco = helper.spawn(EntityTypes.ARMOR_STAND, Vec3.atBottomCenterOf(topo.below(3)));
        helper.succeedWhen(() -> {
            BlockPos chegou = boneco.blockPosition();
            BlockPos alvo = helper.absolutePos(lá);
            helper.assertTrue(chegou.getX() == alvo.getX() && chegou.getZ() == alvo.getZ(), "o boneco não chegou: " + chegou);
            helper.assertFalse(portal.isActive(), "o portal se apagou");
        });
    }

    /** A barreira: ninguém pula para dentro dela, a não ser quem tem a pedra. Nem o fruto do coro. */
    @GameTest
    public void theAstralBarrierStopsTeleports(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos onde = new BlockPos(3, 2, 3);
        helper.setBlock(onde, ArcanaBlocks.ASTRAL_BARRIER);
        AstralBarrierBlockEntity barreira = helper.getBlockEntity(onde, AstralBarrierBlockEntity.class);
        barreira.setItem(0, new ItemStack(ArcanaItems.FOCI.get("focus_lesser")));
        helper.assertTrue(barreira.radius() == 5, "o Foco Menor dá cinco");
        PowerNodes.of(level).setPower(barreira.getBlockPos(), barreira, PowerType.NEUTRAL, 250.0f);
        Vec3 dentro = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        ArmorStand boneco = helper.spawn(EntityTypes.ARMOR_STAND, new Vec3(1.5, 2.0, 1.5));
        helper.assertTrue(AstralBarrierBlockEntity.blocking(level, dentro.x, dentro.y, dentro.z, boneco) == null, "sem redstone, dorme");
        helper.setBlock(onde.above(), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(barreira.isActive(), "com redstone e Etherium, está de pé");
        helper.assertTrue(AstralBarrierBlockEntity.blocking(level, dentro.x, dentro.y, dentro.z, boneco) == barreira, "barra quem vem para dentro");
        Vec3 longe = helper.absoluteVec(new Vec3(3.5, 2.0, 10.5));
        helper.assertTrue(AstralBarrierBlockEntity.blocking(level, longe.x, longe.y, longe.z, boneco) == null, "longe dela, não");
        helper.assertFalse(boneco.randomTeleport(dentro.x, dentro.y, dentro.z, false, s -> false), "o pulo do coro esbarra");

        barreira.setItem(1, runa(DyeColor.CYAN));
        ServerPlayer quem = gente(helper);
        helper.assertTrue(AstralBarrierBlockEntity.blocking(level, dentro.x, dentro.y, dentro.z, quem) == barreira, "sem a pedra, barra");
        quem.getInventory().setItem(2, pedra(runa(DyeColor.CYAN)));
        helper.assertTrue(AstralBarrierBlockEntity.blocking(level, dentro.x, dentro.y, dentro.z, quem) == null, "com a pedra, passa");
        helper.succeed();
    }

    /** A pedra-vidente: acha o monstro, abre o olho e dá quinze de redstone; quem tem a pedra passa despercebido. */
    @GameTest
    public void theSeerStoneSees(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ArcanaBlocks.SEER_STONE.defaultBlockState().setValue(SeerStoneBlock.FACING, Direction.UP));
        SeerStoneBlockEntity pedra = helper.getBlockEntity(onde, SeerStoneBlockEntity.class);
        pedra.setItem(0, new ItemStack(ArcanaItems.FOCI.get("focus_lesser")));
        pedra.setItem(1, new ItemStack(ArcanaItems.FOCI.get("focus_monster")));
        PowerNodes.of(level).setPower(pedra.getBlockPos(), pedra, PowerType.LIGHT, 100.0f);
        helper.assertFalse(pedra.look(level), "não há monstro");
        Zombie monstro = helper.spawn(EntityTypes.ZOMBIE, new Vec3(4.5, 2.0, 4.5));
        monstro.setNoAi(true);
        helper.assertTrue(pedra.look(level), "o zumbi está no cubo");
        for (int i = 0; i < SeerStoneBlockEntity.CHECK_INTERVAL + 1; i++) pedra.serverTick(level);
        helper.assertTrue(pedra.seeing(), "abriu o olho");
        BlockState feitio = helper.getBlockState(onde);
        helper.assertTrue(feitio.getSignal(level, helper.absolutePos(onde), Direction.UP) == 15, "e dá quinze");

        pedra.setItem(1, new ItemStack(ArcanaItems.FOCI.get("focus_player")));
        pedra.setItem(2, runa(DyeColor.MAGENTA));
        ServerPlayer quem = gente(helper);
        monstro.discard();
        quem.snapTo(helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(pedra.look(level), "vê a gente sem a pedra");
        quem.getInventory().setItem(4, pedra(runa(DyeColor.MAGENTA)));
        helper.assertFalse(pedra.look(level), "com a pedra, passa despercebida");
        pedra.invert();
        helper.assertTrue(pedra.look(level), "invertida, vê só quem tem a pedra");
        helper.succeed();
    }

    /**
     * As quatro máquinas trancáveis do original (Calefator, Refinador, Desconstrutor e Reconstrutor): a casa-fantasma
     * no alto da tela grava a runa sem comê-la, funil nenhum a tira, e trancada ela não abre nem quebra sem a pedra.
     */
    @GameTest
    public void theMachinesAreLockable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        record Máquina(net.minecraft.world.level.block.Block bloco, int runas) {}
        List<Máquina> máquinas = List.of(
                new Máquina(ArcanaBlocks.CALEFACTOR, net.thaumcraft.arcana.machine.CalefactorBlockEntity.SLOT_RUNE_FIRST),
                new Máquina(ArcanaBlocks.ESSENCE_REFINER, net.thaumcraft.arcana.machine.EssenceRefinerBlockEntity.SLOT_RUNE_FIRST),
                new Máquina(ArcanaBlocks.ARCANE_DECONSTRUCTOR, net.thaumcraft.arcana.machine.ArcaneDeconstructorBlockEntity.SLOT_RUNE_FIRST),
                new Máquina(ArcanaBlocks.ARCANE_RECONSTRUCTOR, net.thaumcraft.arcana.machine.ArcaneReconstructorBlockEntity.SLOT_RUNE_FIRST));
        int x = 1;
        for (Máquina m : máquinas) {
            BlockPos rel = new BlockPos(x, 2, 1);
            x += 2;
            helper.setBlock(rel, m.bloco());
            BlockPos onde = helper.absolutePos(rel);
            String nome = m.bloco().getName().getString();
            var caixa = (net.minecraft.world.Container) level.getBlockEntity(onde);
            var menu = (net.minecraft.world.MenuProvider) level.getBlockEntity(onde);
            ServerPlayer quem = gente(helper);

            // a casa-fantasma: a primeira, logo depois das casas de verdade
            var tela = menu.createMenu(1, quem.getInventory(), quem);
            int fantasma = -1;
            for (int i = 0; i < tela.slots.size(); i++) {
                if (tela.slots.get(i) instanceof net.thaumcraft.arcana.keystone.RuneLockMenu.GhostSlot) { fantasma = i; break; }
            }
            helper.assertTrue(fantasma >= 0, nome + ": a tela tem as casas de runa");
            helper.assertTrue(tela.slots.get(fantasma).x == 62 && tela.slots.get(fantasma).y == 8, nome + ": no alto, como no original");
            tela.setCarried(runa(DyeColor.CYAN).copyWithCount(4));
            tela.clicked(fantasma, 0, ContainerInput.PICKUP, quem);
            helper.assertTrue(caixa.getItem(m.runas()).is(ArcanaItems.RUNES.get(DyeColor.CYAN)), nome + ": a máquina tem a runa");
            helper.assertTrue(tela.getCarried().getCount() == 4, nome + ": e a mão não perdeu nenhuma");
            tela.setCarried(ItemStack.EMPTY);
            helper.assertFalse(caixa.canTakeItem(caixa, m.runas(), caixa.getItem(m.runas())), nome + ": funil não tira a runa");
            helper.assertFalse(caixa.canPlaceItem(m.runas(), runa(DyeColor.RED)), nome + ": nem põe");

            // trancada: não abre e não quebra
            BlockState feitio = level.getBlockState(onde);
            var toque = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(onde), Direction.UP, onde, false);
            feitio.useWithoutItem(level, quem, toque);
            helper.assertTrue(quem.containerMenu == quem.inventoryMenu, nome + ": trancada, não abre");
            helper.assertTrue(feitio.getDestroyProgress(quem, level, onde) == 0.0f, nome + ": trancada, não quebra");
            // com a pedra no bolso: abre e quebra
            quem.getInventory().setItem(5, pedra(runa(DyeColor.CYAN)));
            feitio.useWithoutItem(level, quem, toque);
            helper.assertTrue(quem.containerMenu != quem.inventoryMenu, nome + ": com a pedra, abre");
            quem.closeContainer();
            helper.assertTrue(feitio.getDestroyProgress(quem, level, onde) > 0.0f, nome + ": com a pedra, quebra");
        }
        // e o Invocador, que já tinha tranca, também não deixa o funil levar as runas
        helper.setBlock(new BlockPos(1, 2, 3), ArcanaBlocks.SUMMONER);
        var invocador = helper.getBlockEntity(new BlockPos(1, 2, 3), net.thaumcraft.arcana.machine.SummonerBlockEntity.class);
        int r = net.thaumcraft.arcana.machine.SummonerBlockEntity.RUNE_FIRST;
        invocador.setItem(r, runa(DyeColor.LIME));
        helper.assertFalse(invocador.canTakeItem(invocador, r, invocador.getItem(r)), "o funil não tira as runas do Invocador");
        helper.succeed();
    }

    /** As receitas e os blocos estão no jogo. */
    @GameTest
    public void theRecipesExist(GameTestHelper helper) {
        var receitas = helper.getLevel().getServer().getRecipeManager();
        for (String nome : List.of("keystone", "keystone_door", "keystone_trapdoor", "keystone_receptacle", "astral_barrier",
                "arcane_seer_stone", "keystone_chest")) {
            var chave = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                    net.thaumcraft.Thaumcraft.id(nome));
            helper.assertTrue(receitas.byKey(chave).isPresent(), "falta a receita " + nome);
        }
        helper.succeed();
    }
}
