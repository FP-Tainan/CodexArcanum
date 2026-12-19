package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.InscriptionTableBlockEntity;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.Summons;
import net.thaumcraft.arcana.machine.InertSpawnerBlockEntity;
import net.thaumcraft.arcana.machine.Multiblock;
import net.thaumcraft.arcana.machine.Rituals;
import net.thaumcraft.arcana.machine.SummonerBlockEntity;
import net.thaumcraft.arcana.machine.WizardChalkBlock;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;

import java.util.List;

/** A Filactéria de Cristal, o Invocador, o Gerador Inerte e o rito que o faz. */
public class ArcanaSummonerGameTest {
    private static ItemStack cheia(net.minecraft.world.entity.EntityType<?> tipo) {
        ItemStack frasco = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
        CrystalPhylacteryItem.addFill(frasco, tipo, CrystalPhylacteryItem.FULL);
        return frasco;
    }

    private static <T extends Entity> List<T> perto(GameTestHelper helper, net.minecraft.world.entity.EntityType<T> tipo, BlockPos onde) {
        BlockPos abs = helper.absolutePos(onde);
        return helper.getLevel().getEntities(tipo, new AABB(abs).inflate(4.0), e -> true);
    }

    /** Matar enche a primeira filactéria que aceita, até cinco por cento; chefe e invocação não contam. */
    @GameTest
    public void thePhylacteryFillsOnKills(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        ItemStack dePorco = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
        CrystalPhylacteryItem.addFill(dePorco, EntityTypes.PIG, 10.0f);
        ItemStack vazia = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
        quem.getInventory().setItem(0, dePorco);
        quem.getInventory().setItem(1, vazia);

        var vaca = helper.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
        vaca.hurtServer(level, level.damageSources().playerAttack(quem), 1000.0f);
        helper.assertFalse(vaca.isAlive(), "a vaca morreu");
        ItemStack agora = quem.getInventory().getItem(1);
        helper.assertTrue(CrystalPhylacteryItem.typeOf(agora) == EntityTypes.COW, "a vazia ficou de vaca");
        float quanto = CrystalPhylacteryItem.contents(agora).percent();
        helper.assertTrue(quanto >= 0.0f && quanto <= 5.0f, "até cinco por cento: " + quanto);
        helper.assertTrue(CrystalPhylacteryItem.contents(quem.getInventory().getItem(0)).percent() == 10.0f, "a de porco não mexeu");

        var chefe = EntityTypes.WITHER.create(level, EntitySpawnReason.COMMAND);
        helper.assertFalse(CrystalPhylacteryItem.canStore(new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY), chefe), "chefe não cabe");

        var invocado = helper.spawn(EntityTypes.PIG, new BlockPos(2, 2, 2));
        Summons.marca(level, invocado, quem, 1000);
        float antes = CrystalPhylacteryItem.contents(quem.getInventory().getItem(0)).percent();
        invocado.hurtServer(level, level.damageSources().playerAttack(quem), 1000.0f);
        helper.assertTrue(CrystalPhylacteryItem.contents(quem.getInventory().getItem(0)).percent() == antes, "invocação não conta");

        ItemStack frasco = cheia(EntityTypes.COW);
        helper.assertTrue(CrystalPhylacteryItem.isFull(frasco), "cheia");
        helper.assertTrue(Boolean.TRUE.equals(frasco.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)), "cheia brilha");
        helper.assertFalse(CrystalPhylacteryItem.canStore(frasco, vaca), "cheia não guarda mais");
        helper.assertTrue(CrystalPhylacteryItem.resolve(CrystalPhylacteryItem.signal(EntityTypes.COW)) == EntityTypes.COW, "o sinal volta");
        helper.succeed();
    }

    /** Na Mesa, a filactéria cheia ao lado da Invocação escolhe o bicho, e a Invocação chama uma vaca. */
    @GameTest
    public void thePhylacteryPicksTheSummon(GameTestHelper helper) {
        BlockPos mesa = new BlockPos(1, 2, 1);
        helper.setBlock(mesa, ArcanaBlocks.INSCRIPTION_TABLE);
        InscriptionTableBlockEntity tábua = helper.getBlockEntity(mesa, InscriptionTableBlockEntity.class);
        tábua.setItem(InscriptionTableBlockEntity.BOOK, new ItemStack(net.minecraft.world.item.Items.WRITABLE_BOOK));
        tábua.setItem(0, new ItemStack(ArcanaItems.itemOf(Shapes.TOUCH)));
        tábua.setItem(1, new ItemStack(ArcanaItems.itemOf(Essences.SUMMON)));
        tábua.setItem(2, cheia(EntityTypes.COW));
        ItemStack saiu = tábua.getItem(InscriptionTableBlockEntity.RESULT);
        Spell feitiço = net.thaumcraft.arcana.altar.SpellRecipeBook.read(saiu);
        helper.assertTrue(feitiço != null && feitiço.data("summon") != null, "a frase guardou o bicho: " + tábua.reading());
        helper.assertTrue(SummonerBlockEntity.creatureOf(feitiço) == EntityTypes.COW, "e é a vaca");

        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        BlockPos chão = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.assertTrue(Essences.SUMMON.onBlock(helper.getLevel(), feitiço, quem, chão, Direction.UP, Vec3.atCenterOf(chão).add(0, 0.5, 0)),
                "a Invocação pegou");
        var vacas = perto(helper, EntityTypes.COW, new BlockPos(3, 2, 3));
        helper.assertTrue(vacas.size() == 1 && Summons.éInvocado(vacas.getFirst()), "veio uma vaca invocada");
        helper.succeed();
    }

    /** Com sinal, feitiço e Etherium, o Invocador chama; sem sinal, desfaz e ganha mil de Neutro. */
    @GameTest(maxTicks = 60)
    public void theSummonerKeepsAGuard(GameTestHelper helper) {
        BlockPos onde = new BlockPos(2, 2, 2);
        helper.setBlock(onde, ArcanaBlocks.SUMMONER);
        SummonerBlockEntity invocador = helper.getBlockEntity(onde, SummonerBlockEntity.class);
        invocador.setItem(SummonerBlockEntity.SPELL, SpellItem.write(new ItemStack(ArcanaItems.SPELL), Spell.of(Shapes.TOUCH, Essences.SUMMON)));
        invocador.setItem(0, new ItemStack(ArcanaItems.FOCI.get("focus_mana")));
        helper.assertTrue(invocador.summonCost() == 1600.0f, "um foco de mana tira vinte por cento: " + invocador.summonCost());
        BlockPos abs = helper.absolutePos(onde);
        PowerNodes rede = PowerNodes.of(helper.getLevel());
        rede.setPower(abs, invocador, PowerType.LIGHT, 2500.0f);
        helper.assertTrue(invocador.canSummon(), "pronto");
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(invocador.hasSummon(), "chamou");
            var esqueletos = perto(helper, EntityTypes.SKELETON, onde);
            helper.assertTrue(esqueletos.size() == 1, "um esqueleto: " + esqueletos.size());
            var guarda = esqueletos.getFirst();
            helper.assertTrue(invocador.owns(guarda) && Summons.éInvocado(guarda), "é o guardião dele");
            helper.assertTrue(guarda.getMainHandItem().is(net.minecraft.world.item.Items.BOW), "com o arco");
            float sobrou = rede.getPower(abs, PowerType.LIGHT);
            helper.assertTrue(sobrou < 2500.0f - 1600.0f, "gastou o chamado e a manutenção: " + sobrou);
            helper.assertTrue(invocador.look() == SummonerBlockEntity.Look.SUMMONED, "o cristal fica azul");
            helper.setBlock(new BlockPos(1, 2, 2), Blocks.AIR);
        });
        helper.runAfterDelay(6, () -> {
            helper.assertFalse(invocador.hasSummon(), "sem sinal, desfez");
            helper.assertTrue(perto(helper, EntityTypes.SKELETON, onde).stream().noneMatch(Entity::isAlive), "e o esqueleto se foi");
            helper.assertTrue(rede.getPower(abs, PowerType.NEUTRAL) == 1000.0f, "e ganhou mil de Neutro");
            helper.succeed();
        });
    }

    /** O Invocador chama o bicho da filactéria, se a frase o escolheu. */
    @GameTest(maxTicks = 40)
    public void theSummonerUsesThePhylactery(GameTestHelper helper) {
        BlockPos onde = new BlockPos(2, 2, 2);
        helper.setBlock(onde, ArcanaBlocks.SUMMONER);
        SummonerBlockEntity invocador = helper.getBlockEntity(onde, SummonerBlockEntity.class);
        Spell feitiço = new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.SUMMON), List.of(),
                java.util.Map.of("summon", CrystalPhylacteryItem.signal(EntityTypes.COW)))));
        invocador.setItem(SummonerBlockEntity.SPELL, SpellItem.write(new ItemStack(ArcanaItems.SPELL), feitiço));
        PowerNodes.of(helper.getLevel()).setPower(helper.absolutePos(onde), invocador, PowerType.DARK, 2500.0f);
        helper.setBlock(new BlockPos(2, 2, 1), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(3, () -> {
            var vacas = perto(helper, EntityTypes.COW, onde);
            helper.assertTrue(vacas.size() == 1 && invocador.owns(vacas.getFirst()), "veio a vaca da filactéria");
            // quebrado, o Invocador leva o guardião junto
            helper.setBlock(onde, Blocks.AIR);
        });
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(perto(helper, EntityTypes.COW, onde).stream().noneMatch(Entity::isAlive), "sem o Invocador, a vaca some");
            helper.succeed();
        });
    }

    /** O Gerador Inerte junta seis mil de Escuro e faz nascer o bicho da filactéria; a redstone o para. */
    @GameTest
    public void theInertSpawnerBreeds(GameTestHelper helper) {
        BlockPos onde = new BlockPos(2, 2, 2);
        helper.setBlock(onde, ArcanaBlocks.INERT_SPAWNER);
        InertSpawnerBlockEntity gerador = helper.getBlockEntity(onde, InertSpawnerBlockEntity.class);
        gerador.setItem(0, cheia(EntityTypes.COW));
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(onde);
        PowerNodes rede = PowerNodes.of(level);
        rede.setPower(abs, gerador, PowerType.LIGHT, 500.0f);
        gerador.serverTick(level);
        helper.assertTrue(gerador.powerConsumed() == 0.0f, "só o Escuro serve");
        for (int i = 0; i < 12; i++) {
            rede.setPower(abs, gerador, PowerType.DARK, 500.0f);
            gerador.serverTick(level);
        }
        helper.assertTrue(gerador.powerConsumed() == 6000.0f, "juntou seis mil: " + gerador.powerConsumed());
        helper.assertTrue(perto(helper, EntityTypes.COW, onde).isEmpty(), "ainda nada");
        gerador.serverTick(level);
        helper.assertTrue(perto(helper, EntityTypes.COW, onde).size() == 1, "nasceu uma vaca");
        helper.assertTrue(CrystalPhylacteryItem.isFull(gerador.getItem(0)), "e a filactéria não se gasta");

        helper.setBlock(new BlockPos(2, 2, 1), Blocks.REDSTONE_BLOCK);
        rede.setPower(abs, gerador, PowerType.DARK, 500.0f);
        gerador.serverTick(level);
        helper.assertTrue(gerador.powerConsumed() == 0.0f, "a redstone o para");
        helper.succeed();
    }

    /** O rito: a Vida por Mana num gerador de monstros no meio da corrupção dá o Gerador Inerte. */
    @GameTest(maxTicks = 40)
    public void theCorruptionEmptiesASpawner(GameTestHelper helper) {
        BlockPos meio = new BlockPos(4, 2, 4);
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) helper.setBlock(meio.offset(i, -1, j), Blocks.STONE);
        helper.setBlock(meio, Blocks.SPAWNER);
        Multiblock.Group grupo = Rituals.CORRUPTION.group("NS");
        for (var lugar : grupo.allowed().entrySet()) {
            Block qual = lugar.getValue().getFirst();
            var feitio = qual == ArcanaBlocks.WIZARD_CHALK
                    ? qual.defaultBlockState().setValue(WizardChalkBlock.VARIANT, 0) : qual.defaultBlockState();
            helper.setBlock(meio.offset(lugar.getKey()), feitio);
        }
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
        BlockPos abs = helper.absolutePos(meio);
        helper.assertFalse(Essences.LIFE_TAP.onBlock(level, Spell.of(Shapes.TOUCH, Essences.LIFE_TAP), quem, abs, Direction.UP,
                Vec3.atCenterOf(abs)), "sem os reagentes, nada");
        for (ItemStack coisa : List.of(new ItemStack(ArcanaItems.FOCI.get("focus_monster")), new ItemStack(ArcanaItems.ESSENCES.get("ender_essence")))) {
            ItemEntity monte = new ItemEntity(level, abs.getX() + 1.5, abs.getY() + 0.05, abs.getZ() + 1.5, coisa, 0.0, 0.0, 0.0);
            monte.setNoPickUpDelay();
            monte.setNeverPickUp();
            level.addFreshEntity(monte);
        }
        helper.assertTrue(Essences.LIFE_TAP.onBlock(level, Spell.of(Shapes.TOUCH, Essences.LIFE_TAP), quem, abs, Direction.UP,
                Vec3.atCenterOf(abs)), "o rito pegou");
        helper.assertBlockPresent(Blocks.AIR, meio);
        helper.assertItemEntityPresent(ArcanaBlocks.INERT_SPAWNER.asItem());
        helper.assertBlockPresent(Blocks.AIR, meio.offset(0, 0, 1));
        helper.succeed();
    }

    @GameTest
    public void theRecipesExist(GameTestHelper helper) {
        var receitas = helper.getLevel().getServer().getRecipeManager();
        for (String nome : List.of("crystal_phylactery", "summoner")) {
            var chave = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                    net.thaumcraft.Thaumcraft.id(nome));
            helper.assertTrue(receitas.byKey(chave).isPresent(), "falta a receita " + nome);
        }
        helper.succeed();
    }
}
