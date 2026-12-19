package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.altar.CraftingAltarBlockEntity;
import net.thaumcraft.arcana.altar.OtherworldAuraBlockEntity;
import net.thaumcraft.arcana.altar.ShadowHelperEntity;
import net.thaumcraft.arcana.altar.SpellRecipes;
import net.thaumcraft.arcana.keystone.KeystoneReceptacleBlockEntity;
import net.thaumcraft.arcana.keystone.Keystones;
import net.thaumcraft.arcana.keystone.RuneSight;
import net.thaumcraft.arcana.machine.Rituals;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.machine.WizardChalkBlock;

import java.util.List;

/**
 * O que esperava pelo Altar: a <b>Aura do Outro Mundo</b>, o <b>Ajudante das Sombras</b> e os rituais da cruz no
 * anel — a Transposição que faz a Aura e o Retorno ao Portal ou chamando alguém.
 */
public class ArcanaOtherworldGameTest {
    private static final BlockPos MEIO = new BlockPos(4, 2, 4);

    private static void chão(GameTestHelper helper) {
        for (int i = -4; i <= 4; i++) {
            for (int j = -4; j <= 4; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.STONE);
        }
    }

    /** A cruz no anel, de giz. */
    private static void cruz(GameTestHelper helper) {
        for (var lugar : Rituals.RINGED_CROSS.group("main").allowed().entrySet()) {
            Block qual = lugar.getValue().getFirst();
            helper.setBlock(MEIO.offset(lugar.getKey()), qual.defaultBlockState().setValue(WizardChalkBlock.VARIANT, 0));
        }
    }

    /** Joga um item no chão da roda, parado; quanto mais velho, mais cedo foi jogado. */
    private static ItemEntity joga(GameTestHelper helper, ItemStack coisa, int dx, int dz, int idade) {
        BlockPos onde = helper.absolutePos(MEIO.offset(dx, 0, dz));
        ItemEntity monte = new ItemEntity(helper.getLevel(), onde.getX() + 0.5, onde.getY() + 0.05,
                onde.getZ() + 0.5, coisa, 0.0, 0.0, 0.0);
        monte.setNeverPickUp();
        monte.setUnlimitedLifetime();
        monte.tickCount = idade;
        helper.getLevel().addFreshEntity(monte);
        return monte;
    }

    private static int gizes(GameTestHelper helper) {
        int quantos = 0;
        for (var lugar : Rituals.RINGED_CROSS.group("main").allowed().keySet()) {
            if (helper.getBlockState(MEIO.offset(lugar)).is(ArcanaBlocks.WIZARD_CHALK)) quantos++;
        }
        return quantos;
    }

    // ------------------------------------------------------------------ a Transposição

    private static void reagentesDoOutroMundo(GameTestHelper helper, boolean comBotas) {
        joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("purified_vinteum")), 1, 1, 10);
        joga(helper, new ItemStack(ArcanaItems.MAGE_HOOD), -1, 1, 10);
        joga(helper, new ItemStack(ArcanaItems.MAGE_ROBES), 1, -1, 10);
        joga(helper, new ItemStack(ArcanaItems.MAGE_LEGGINGS), -1, -1, 10);
        if (comBotas) joga(helper, new ItemStack(ArcanaItems.MAGE_BOOTS), 2, 2, 10);
        joga(helper, new ItemStack(ArcanaItems.FOCI.get("focus_player")), -2, 2, 10);
    }

    /** A Transposição num Gerador Inerte, na cruz e com os seis reagentes: vira a Aura de quem lançou. */
    @GameTest
    public void theTransplaceRitualMakesTheAura(GameTestHelper helper) {
        chão(helper);
        cruz(helper);
        helper.setBlock(MEIO, ArcanaBlocks.INERT_SPAWNER);
        reagentesDoOutroMundo(helper, true);
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        BlockPos onde = helper.absolutePos(MEIO);
        boolean pegou = Essences.TRANSPLACE.onBlock(helper.getLevel(), Spell.of(Shapes.TOUCH, Essences.TRANSPLACE), quem,
                onde, Direction.UP, Vec3.atCenterOf(onde));
        helper.assertTrue(pegou, "o rito pegou");
        helper.assertBlockPresent(ArcanaBlocks.OTHERWORLD_AURA, MEIO);
        var aura = helper.getBlockEntity(MEIO, OtherworldAuraBlockEntity.class);
        helper.assertTrue(quem.getGameProfile().name().equals(aura.owner()), "a Aura é de quem lançou: " + aura.owner());
        helper.assertTrue(Rituals.onTheGround(helper.getLevel(), onde).isEmpty(), "os reagentes foram comidos");
        helper.assertTrue(gizes(helper) == 0, "e o giz apagado");
        helper.succeed();
    }

    /** Sem as botas de mago, não pega: o gerador fica, e os reagentes também. */
    @GameTest
    public void theTransplaceNeedsEveryReagent(GameTestHelper helper) {
        chão(helper);
        cruz(helper);
        helper.setBlock(MEIO, ArcanaBlocks.INERT_SPAWNER);
        reagentesDoOutroMundo(helper, false);
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        BlockPos onde = helper.absolutePos(MEIO);
        boolean pegou = Essences.TRANSPLACE.onBlock(helper.getLevel(), Spell.of(Shapes.TOUCH, Essences.TRANSPLACE), quem,
                onde, Direction.UP, Vec3.atCenterOf(onde));
        helper.assertFalse(pegou, "sem as botas não pega");
        helper.assertBlockPresent(ArcanaBlocks.INERT_SPAWNER, MEIO);
        helper.assertTrue(Rituals.onTheGround(helper.getLevel(), onde).size() == 5, "e nada foi comido");
        helper.succeed();
    }

    // ------------------------------------------------------------------ a Aura e o Ajudante

    /** Monta o altar de Si Mesmo com Cura, a Aura ao lado e um baú com tudo o que o feitiço pede. */
    private static OtherworldAuraBlockEntity auraComBaú(GameTestHelper helper, boolean encheBaú) {
        for (int x = 0; x <= 7; x++) {
            for (int z = 0; z <= 7; z++) helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
        }
        ArcanaAltarGameTest.montar(helper, Spell.of(Shapes.SELF, Essences.HEAL), "Teste");
        helper.setBlock(new BlockPos(6, 3, 5), ArcanaBlocks.OTHERWORLD_AURA);
        var aura = helper.getBlockEntity(new BlockPos(6, 3, 5), OtherworldAuraBlockEntity.class);
        aura.setOwner("Sombra");
        helper.setBlock(new BlockPos(7, 2, 7), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        if (encheBaú) {
            var baú = helper.getBlockEntity(new BlockPos(7, 2, 7), ChestBlockEntity.class);
            var guia = SpellRecipes.guide(Spell.of(Shapes.SELF, Essences.HEAL));
            int casa = 0;
            for (var passo : guia) {
                if (passo.reagent() instanceof SpellRecipes.Thing coisa) baú.setItem(casa++, coisa.icon().get());
            }
            baú.setItem(casa, new ItemStack(ArcanaItems.SPELL_PARCHMENT));
        }
        return aura;
    }

    /**
     * O caminho inteiro sem mão nenhuma: a Runa acorda o altar, o altar acorda a Aura, e o Ajudante busca cada
     * reagente no baú, liga a alavanca na vez do Etherium e traz o Pergaminho no fim.
     */
    @GameTest(maxTicks = 3000)
    public void theHelperFetchesEverything(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        OtherworldAuraBlockEntity aura = auraComBaú(helper, true);
        BlockPos altar = helper.absolutePos(new BlockPos(3, 5, 3));
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        level.addFreshEntity(new ItemEntity(level, altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5,
                new ItemStack(ArcanaItems.RUNE_BLANK), 0.0, 0.0, 0.0));
        helper.onEachTick(() -> {
            aura.setPower(PowerType.DARK, OtherworldAuraBlockEntity.CAPACITY);
            dele.setPower(PowerType.NEUTRAL, CraftingAltarBlockEntity.CAPACITY);
        });
        helper.succeedWhen(() -> {
            AABB embaixo = new AABB(altar).move(0, -3, 0).inflate(2, 2, 2);
            var feitiços = level.getEntitiesOfClass(ItemEntity.class, embaixo, e -> e.getItem().is(ArcanaItems.SPELL));
            helper.assertTrue(feitiços.size() == 1, "o Ajudante trouxe tudo e o feitiço saiu: passo "
                    + dele.progress() + ", não acha " + aura.cantFindItem());
            var baú = helper.getBlockEntity(new BlockPos(7, 2, 7), ChestBlockEntity.class);
            helper.assertTrue(baú.isEmpty(), "e o baú ficou vazio");
            helper.assertFalse(aura.active(), "a Aura dorme com o altar");
        });
    }

    /** O altar acordado chama a Aura, que chama o Ajudante; o altar desfeito o manda embora. */
    @GameTest(maxTicks = 200)
    public void theHelperComesAndGoesWithTheAltar(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        OtherworldAuraBlockEntity aura = auraComBaú(helper, false);
        BlockPos altar = helper.absolutePos(new BlockPos(3, 5, 3));
        CraftingAltarBlockEntity dele = (CraftingAltarBlockEntity) level.getBlockEntity(altar);
        level.addFreshEntity(new ItemEntity(level, altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5,
                new ItemStack(ArcanaItems.RUNE_BLANK), 0.0, 0.0, 0.0));
        helper.onEachTick(() -> aura.setPower(PowerType.DARK, OtherworldAuraBlockEntity.CAPACITY));
        boolean[] desfeito = {false};
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(dele.crafting() && aura.active(), "o altar acordou a Aura");
            ShadowHelperEntity sombra = aura.helper(level);
            helper.assertTrue(sombra != null && "Sombra".equals(sombra.owner()), "e ela chamou o Ajudante com a cara do dono");
            helper.assertTrue(aura.cantFindItem(), "o baú está vazio: ela procura e não acha");
            dele.deactivate(level);
            desfeito[0] = true;
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(desfeito[0], "esperando o altar ser desfeito");
            helper.assertTrue(level.getEntitiesOfClass(ShadowHelperEntity.class, new AABB(altar).inflate(12)).isEmpty(),
                    "e o Ajudante sumiu");
            helper.assertFalse(aura.active(), "e a Aura dorme");
        });
    }

    /** Sem Etherium a Aura não trabalha, e o Ajudante não vem. */
    @GameTest(maxTicks = 100)
    public void noEtheriumNoHelper(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        OtherworldAuraBlockEntity aura = auraComBaú(helper, true);
        BlockPos altar = helper.absolutePos(new BlockPos(3, 5, 3));
        level.addFreshEntity(new ItemEntity(level, altar.getX() + 0.5, altar.getY() - 2.5, altar.getZ() + 0.5,
                new ItemStack(ArcanaItems.RUNE_BLANK), 0.0, 0.0, 0.0));
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(aura.active(), "a Aura acordou com o altar");
            helper.assertTrue(aura.helper(level) == null, "mas sem Etherium não chama ninguém");
            helper.succeed();
        });
    }

    // ------------------------------------------------------------------ o Retorno

    /** Três runas na cruz levam ao Portal que tem as mesmas, e o rito come runas e giz. */
    @GameTest
    public void recallToTheGate(GameTestHelper helper) {
        chão(helper);
        cruz(helper);
        BlockPos portal = new BlockPos(1, 5, 7);
        helper.setBlock(portal, ArcanaBlocks.KEYSTONE_RECEPTACLE);
        var receptáculo = helper.getBlockEntity(portal, KeystoneReceptacleBlockEntity.class);
        List<DyeColor> cores = List.of(DyeColor.PINK, DyeColor.LIME, DyeColor.MAGENTA);
        for (int i = 0; i < 3; i++) receptáculo.setItem(i, new ItemStack(ArcanaItems.RUNES.get(cores.get(i))));
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        BlockPos meio = helper.absolutePos(MEIO);
        quem.snapTo(meio.getX() + 0.5, meio.getY(), meio.getZ() + 0.5, 0.0f, 0.0f);
        for (int i = 0; i < 3; i++) joga(helper, new ItemStack(ArcanaItems.RUNES.get(cores.get(i))), i - 1, 2, 30 - i * 10);
        boolean pegou = Essences.RECALL.onEntity(helper.getLevel(), Spell.of(Shapes.SELF, Essences.RECALL), quem, quem);
        helper.assertTrue(pegou, "o Retorno ao Portal pegou");
        BlockPos lá = helper.absolutePos(portal);
        helper.assertTrue(Math.abs(quem.getX() - (lá.getX() + 0.5)) < 0.01 && Math.abs(quem.getZ() - (lá.getZ() + 0.5)) < 0.01,
                "e levou ao Portal: " + quem.position());
        helper.assertTrue(Rituals.onTheGround(helper.getLevel(), meio, Rituals.RECALL_RADIUS).isEmpty(), "comeu as runas");
        helper.assertTrue(gizes(helper) == 0, "e o giz");
        helper.succeed();
    }

    /** As mesmas runas em outra ordem são outra chave: não há Portal, e nada se gasta. */
    @GameTest
    public void recallInTheWrongOrderFindsNoGate(GameTestHelper helper) {
        chão(helper);
        cruz(helper);
        BlockPos portal = new BlockPos(1, 5, 7);
        helper.setBlock(portal, ArcanaBlocks.KEYSTONE_RECEPTACLE);
        var receptáculo = helper.getBlockEntity(portal, KeystoneReceptacleBlockEntity.class);
        List<DyeColor> cores = List.of(DyeColor.BROWN, DyeColor.CYAN, DyeColor.ORANGE);
        for (int i = 0; i < 3; i++) receptáculo.setItem(i, new ItemStack(ArcanaItems.RUNES.get(cores.get(i))));
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        BlockPos meio = helper.absolutePos(MEIO);
        quem.snapTo(meio.getX() + 0.5, meio.getY(), meio.getZ() + 0.5, 0.0f, 0.0f);
        // de trás para a frente
        for (int i = 0; i < 3; i++) joga(helper, new ItemStack(ArcanaItems.RUNES.get(cores.get(2 - i))), i - 1, 2, 30 - i * 10);
        boolean pegou = Essences.RECALL.onEntity(helper.getLevel(), Spell.of(Shapes.SELF, Essences.RECALL), quem, quem);
        helper.assertFalse(pegou, "fora de ordem não acha Portal");
        helper.assertTrue(quem.blockPosition().equals(meio), "e quem lançou ficou");
        helper.assertTrue(Rituals.onTheGround(helper.getLevel(), meio, Rituals.RECALL_RADIUS).size() == 3, "e as runas também");
        helper.assertTrue(gizes(helper) == 16, "e o giz");
        helper.succeed();
    }

    /** Pó de vinteum e as runas de alguém chamam essa pessoa ao meio da cruz; o giz fica. */
    @GameTest
    public void recallOtherBringsThePlayer(GameTestHelper helper) {
        chão(helper);
        cruz(helper);
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        ServerPlayer chamado = helper.makeMockServerPlayerInLevel();
        BlockPos meio = helper.absolutePos(MEIO);
        quem.snapTo(meio.getX() + 0.5, meio.getY(), meio.getZ() + 0.5, 0.0f, 0.0f);
        chamado.snapTo(meio.getX() + 40.5, meio.getY() + 5, meio.getZ() + 0.5, 0.0f, 0.0f);
        List<ItemStack> runas = Keystones.playerRunes(chamado.getUUID());
        joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("vinteum_dust")), 0, 2, 40);
        for (int i = 0; i < 3; i++) joga(helper, runas.get(i).copy(), i - 1, -2, 30 - i * 10);
        boolean pegou = Essences.RECALL.onEntity(helper.getLevel(), Spell.of(Shapes.SELF, Essences.RECALL), quem, quem);
        helper.assertTrue(pegou, "o chamado pegou");
        helper.assertTrue(chamado.distanceToSqr(meio.getX() + 0.5, meio.getY(), meio.getZ() + 0.5) < 0.01,
                "e o chamado veio ao meio da cruz: " + chamado.position());
        helper.assertTrue(Rituals.onTheGround(helper.getLevel(), meio, Rituals.RECALL_RADIUS).isEmpty(), "comeu o que estava no chão");
        helper.assertTrue(gizes(helper) == 16, "e deixou o giz");
        helper.succeed();
    }

    /** As runas de cada um são sempre as mesmas, e a Visão Verdadeira as diz. */
    @GameTest
    public void everyoneHasTheirRunes(GameTestHelper helper) {
        ServerPlayer alguém = helper.makeMockServerPlayerInLevel();
        List<ItemStack> runas = Keystones.playerRunes(alguém.getUUID());
        helper.assertTrue(runas.size() == 3 && runas.stream().allMatch(Keystones::isRune), "três runas");
        helper.assertTrue(Keystones.playerKey(alguém.getUUID()) == Keystones.key(Keystones.playerRunes(alguém.getUUID())),
                "e sempre as mesmas");
        String texto = RuneSight.describe(alguém).getString();
        for (ItemStack runa : runas) {
            helper.assertTrue(texto.contains(runa.getHoverName().getString()), "a Visão diz cada uma: " + texto);
        }
        helper.succeed();
    }
}
