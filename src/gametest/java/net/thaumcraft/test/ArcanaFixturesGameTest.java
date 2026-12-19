package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.keystone.SpellSealedDoorBlockEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;
import net.thaumcraft.arcana.utility.EverstoneBlock;
import net.thaumcraft.arcana.utility.EverstoneBlockEntity;
import net.thaumcraft.arcana.utility.IllusionBlock;
import net.thaumcraft.arcana.utility.SlipstreamGeneratorBlockEntity;
import net.thaumcraft.registry.TCItems;

import java.util.List;

/** Os blocos de casa do Ars Magica 2: a tocha, a Pedra Eterna, as ilusões, o gerador, o atril e a porta selada. */
public class ArcanaFixturesGameTest {
    private static ServerPlayer gente(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        return quem;
    }

    private static boolean inteira(GameTestHelper helper, BlockPos onde) {
        return helper.getBlockState(onde).getValue(EverstoneBlock.SOLID);
    }

    @GameTest
    public void theVinteumTorchShines(GameTestHelper helper) {
        helper.assertTrue(ArcanaBlocks.VINTEUM_TORCH.defaultBlockState().getLightEmission() == 14, "luz quatorze");
        helper.assertTrue(ArcanaBlocks.VINTEUM_WALL_TORCH.defaultBlockState().getLightEmission() == 14, "na parede também");
        helper.assertTrue(ArcanaBlocks.VINTEUM_TORCH.asItem() instanceof StandingAndWallBlockItem, "o item vai de pé e na parede");
        helper.assertTrue(ArcanaBlocks.VINTEUM_WALL_TORCH.asItem() == ArcanaBlocks.VINTEUM_TORCH.asItem(), "e é o mesmo item");
        helper.succeed();
    }

    /** Quebrada no modo de sobrevivência, fica sem corpo e volta inteira depois das 180 batidas. */
    @GameTest(maxTicks = 260)
    public void theEverstoneComesBack(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ArcanaBlocks.EVERSTONE);
        ServerPlayer quem = gente(helper);
        BlockPos abs = helper.absolutePos(onde);
        helper.assertFalse(EverstoneBlock.beforeBreak(helper.getLevel(), quem, abs, helper.getBlockState(onde)),
                "a quebra de verdade não acontece");
        helper.assertFalse(inteira(helper, onde), "mas ela perde o corpo");
        helper.assertTrue(helper.getBlockState(onde).getCollisionShape(helper.getLevel(), abs).isEmpty(), "e se atravessa");
        helper.assertTrue(Essences.DIG.onBlock(helper.getLevel(), Spell.of(Shapes.TOUCH, Essences.DIG), quem, abs, Direction.UP,
                Vec3.atCenterOf(abs)) == false, "o Cavar não a leva");
        helper.runAfterDelay(EverstoneBlockEntity.RECONSTRUCT - 20, () -> helper.assertFalse(inteira(helper, onde), "ainda se refazendo"));
        helper.runAfterDelay(EverstoneBlockEntity.RECONSTRUCT + 5, () -> {
            helper.assertTrue(inteira(helper, onde), "inteira de novo");
            helper.assertBlockPresent(ArcanaBlocks.EVERSTONE, onde);
            helper.succeed();
        });
    }

    /** A redstone abre a parede inteira, quinas inclusive, e ela só se refaz depois que o sinal some. */
    @GameTest(maxTicks = 460)
    public void theEverstoneWallOpensWithRedstone(GameTestHelper helper) {
        BlockPos a = new BlockPos(1, 2, 1), b = new BlockPos(2, 3, 2), sinal = new BlockPos(0, 2, 1);
        helper.setBlock(a, ArcanaBlocks.EVERSTONE);
        helper.setBlock(b, ArcanaBlocks.EVERSTONE);
        helper.runAfterDelay(2, () -> helper.setBlock(sinal, Blocks.REDSTONE_BLOCK));
        helper.runAfterDelay(6, () -> {
            helper.assertFalse(inteira(helper, a), "a do sinal abriu");
            helper.assertFalse(inteira(helper, b), "e a da quina também");
        });
        helper.runAfterDelay(200, () -> {
            helper.assertFalse(inteira(helper, a), "com o sinal, não se refaz");
            helper.assertFalse(inteira(helper, b), "nem a vizinha");
            helper.setBlock(sinal, Blocks.AIR);
        });
        helper.runAfterDelay(200 + EverstoneBlockEntity.RECONSTRUCT + 10, () -> {
            helper.assertTrue(inteira(helper, a) && inteira(helper, b), "sem o sinal, as duas voltaram");
            helper.succeed();
        });
    }

    /** A fachada: veste a pedra, fica com a dureza dela, e a Chave de Cristal a tira e depois arranca a Pedra Eterna. */
    @GameTest
    public void theEverstoneWearsAFacade(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ArcanaBlocks.EVERSTONE);
        ServerPlayer quem = gente(helper);
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
        helper.useBlock(onde, quem);
        EverstoneBlockEntity pedra = helper.getBlockEntity(onde, EverstoneBlockEntity.class);
        helper.assertTrue(pedra.facade() == null, "tocha não é fachada");
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OBSIDIAN));
        helper.useBlock(onde, quem);
        helper.assertTrue(pedra.facade() != null && pedra.facade().is(Blocks.OBSIDIAN), "vestiu a obsidiana");
        BlockPos abs = helper.absolutePos(onde);
        float dura = helper.getBlockState(onde).getDestroyProgress(quem, helper.getLevel(), abs);
        helper.assertTrue(dura == Blocks.OBSIDIAN.defaultBlockState().getDestroyProgress(quem, helper.getLevel(), abs),
                "e ficou dura como ela");
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArcanaItems.CRYSTAL_WRENCH));
        helper.useBlock(onde, quem);
        helper.assertTrue(pedra.facade() == null, "a chave tirou a fachada");
        helper.useBlock(onde, quem);
        helper.assertBlockNotPresent(ArcanaBlocks.EVERSTONE, onde);
        helper.assertItemEntityPresent(ArcanaBlocks.EVERSTONE.asItem());
        helper.succeed();
    }

    /** A explosão só a quebra. */
    @GameTest
    public void theEverstoneSurvivesExplosions(GameTestHelper helper) {
        BlockPos onde = new BlockPos(2, 2, 2);
        helper.setBlock(onde, ArcanaBlocks.EVERSTONE);
        Vec3 centro = helper.absoluteVec(Vec3.atCenterOf(onde));
        helper.getLevel().explode(null, centro.x, centro.y + 1.0, centro.z, 1.5f, Level.ExplosionInteraction.TNT);
        helper.assertBlockPresent(ArcanaBlocks.EVERSTONE, onde);
        helper.assertFalse(inteira(helper, onde), "quebrada, mas no lugar");
        helper.succeed();
    }

    /** A ilusão veste o primeiro bloco inteiro adiante, tem a dureza dele, e a Visão Verdadeira passa através. */
    @GameTest
    public void theIllusionBlockMimics(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1), longe = new BlockPos(1, 2, 4);
        helper.setBlock(onde, ArcanaBlocks.ILLUSION_BLOCK.defaultBlockState().setValue(IllusionBlock.FACING, Direction.SOUTH));
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.GLASS);
        helper.setBlock(longe, Blocks.OBSIDIAN);
        BlockPos abs = helper.absolutePos(onde);
        BlockPos imitado = IllusionBlock.mimicPos(helper.getLevel(), abs, Direction.SOUTH);
        helper.assertTrue(helper.absolutePos(longe).equals(imitado), "o vidro não serve; a obsidiana sim: " + imitado);
        ServerPlayer quem = gente(helper);
        BlockState ilusão = helper.getBlockState(onde);
        helper.assertTrue(ilusão.getDestroyProgress(quem, helper.getLevel(), abs)
                == Blocks.OBSIDIAN.defaultBlockState().getDestroyProgress(quem, helper.getLevel(), abs), "dura como a obsidiana");

        var zumbi = EntityTypes.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.COMMAND);
        helper.assertFalse(ilusão.getCollisionShape(helper.getLevel(), abs, CollisionContext.of(zumbi)).isEmpty(), "o zumbi esbarra");
        zumbi.addEffect(new MobEffectInstance(ArcanaEffects.TRUE_SIGHT, 200));
        helper.assertTrue(ilusão.getCollisionShape(helper.getLevel(), abs, CollisionContext.of(zumbi)).isEmpty(),
                "com a Visão Verdadeira, passa");
        BlockState etérea = ArcanaBlocks.ETHEREAL_ILLUSION_BLOCK.defaultBlockState();
        var outro = EntityTypes.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.COMMAND);
        helper.assertTrue(etérea.getCollisionShape(helper.getLevel(), abs, CollisionContext.of(outro)).isEmpty(),
                "a etérea não segura ninguém");
        helper.succeed();
    }

    /** O gerador: a coluna, o Etherium que gasta por pessoa, e o empurrão que para a queda. */
    @GameTest
    public void theSlipstreamGeneratorLifts(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 1, 1);
        helper.setBlock(onde, ArcanaBlocks.SLIPSTREAM_GENERATOR);
        SlipstreamGeneratorBlockEntity gerador = helper.getBlockEntity(onde, SlipstreamGeneratorBlockEntity.class);
        ServerPlayer quem = gente(helper);
        Vec3 acima = helper.absoluteVec(new Vec3(1.5, 4.0, 1.5));
        quem.snapTo(acima.x, acima.y, acima.z);
        helper.assertTrue(gerador.carries(quem), "quem está em cima é levado");
        ServerPlayer fora = gente(helper);
        Vec3 longe = helper.absoluteVec(new Vec3(4.5, 4.0, 4.5));
        fora.snapTo(longe.x, longe.y, longe.z);
        helper.assertFalse(gerador.carries(fora), "quem está ao lado não");

        BlockPos abs = helper.absolutePos(onde);
        PowerNodes.of(helper.getLevel()).setPower(abs, gerador, PowerType.NEUTRAL, 10.0f);
        quem.fallDistance = 5.0;
        gerador.serverTick(helper.getLevel());
        float sobrou = PowerNodes.of(helper.getLevel()).getPower(abs, PowerType.NEUTRAL);
        helper.assertTrue(Math.abs(sobrou - 9.75f) < 0.001f, "gastou um quarto: " + sobrou);
        helper.assertTrue(quem.fallDistance == 0.0, "e a queda não conta");
        helper.assertTrue(gerador.powered(), "e diz ao cliente que está ligado");

        quem.setDeltaMovement(0.0, -0.1, 0.0);
        SlipstreamGeneratorBlockEntity.lift(quem);
        helper.assertTrue(quem.getDeltaMovement().y == 0.0, "a queda devagar para");
        helper.succeed();
    }

    /** O atril: só livro escrito ou Thaumonomicon, e agachado o livro sai. */
    @GameTest
    public void theLecternHoldsABook(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ArcanaBlocks.ARCANE_LECTERN);
        ArcaneLecternBlockEntity atril = helper.getBlockEntity(onde, ArcaneLecternBlockEntity.class);
        ServerPlayer quem = gente(helper);
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
        helper.useBlock(onde, quem);
        helper.assertFalse(atril.hasBook(), "terra não é livro");
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(TCItems.THAUMONOMICON));
        helper.useBlock(onde, quem);
        helper.assertTrue(atril.book().is(TCItems.THAUMONOMICON), "o Thaumonomicon ficou em cima");
        helper.assertTrue(quem.getMainHandItem().isEmpty(), "e saiu da mão");
        quem.setShiftKeyDown(true);
        helper.useBlock(onde, quem);
        helper.assertFalse(atril.hasBook(), "agachado, o livro sai");
        helper.assertItemEntityPresent(TCItems.THAUMONOMICON);
        helper.assertTrue(ArcaneLecternBlockEntity.accepts(new ItemStack(Items.WRITTEN_BOOK)), "o livro escrito também serve");
        helper.succeed();
    }

    private static BlockPos porta(GameTestHelper helper) {
        BlockPos baixo = new BlockPos(1, 2, 1);
        BlockState feitio = ArcanaBlocks.SPELL_SEALED_DOOR.defaultBlockState();
        helper.setBlock(baixo, feitio.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        helper.setBlock(baixo.above(), feitio.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        SpellSealedDoorBlockEntity selo = helper.getBlockEntity(baixo, SpellSealedDoorBlockEntity.class);
        selo.setItem(SpellSealedDoorBlockEntity.SPELL, SpellItem.write(new ItemStack(ArcanaItems.SPELL),
                new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.LIGHT, Essences.HEAL), List.of())))));
        return baixo;
    }

    private static boolean aberta(GameTestHelper helper, BlockPos onde) {
        return helper.getBlockState(onde).getValue(DoorBlock.OPEN);
    }

    /** O feitiço certo, lançado na metade de cima, abre a porta por quarenta batidas; nem a mão nem a redstone a abrem. */
    @GameTest(maxTicks = 80)
    public void theSpellSealedDoorOpensWithTheSpell(GameTestHelper helper) {
        BlockPos baixo = porta(helper);
        ServerPlayer quem = gente(helper);
        helper.useBlock(baixo, quem);
        helper.assertFalse(aberta(helper, baixo), "a mão não abre");
        helper.setBlock(new BlockPos(0, 2, 1), Blocks.REDSTONE_BLOCK);
        helper.assertFalse(aberta(helper, baixo), "a redstone não abre");
        BlockPos cima = helper.absolutePos(baixo.above());
        SpellCast.onBlock(helper.getLevel(), new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.LIGHT, Essences.HEAL),
                List.of()))), quem, cima, Direction.NORTH, Vec3.atCenterOf(cima));
        helper.runAfterDelay(3, () -> helper.assertTrue(aberta(helper, baixo), "o feitiço abriu"));
        helper.runAfterDelay(3 + SpellSealedDoorBlockEntity.OPEN_TIME + 3, () -> {
            helper.assertFalse(aberta(helper, baixo), "e ela fechou sozinha");
            helper.succeed();
        });
    }

    /** Fora de ordem não serve. */
    @GameTest(maxTicks = 40)
    public void theSpellSealedDoorWantsTheOrder(GameTestHelper helper) {
        BlockPos baixo = porta(helper);
        SpellSealedDoorBlockEntity selo = helper.getBlockEntity(baixo, SpellSealedDoorBlockEntity.class);
        helper.assertTrue(selo.key().equals(List.of(Essences.LIGHT.name(), Essences.HEAL.name())), "a senha é a do feitiço");
        selo.hear(List.of(Essences.HEAL));
        selo.hear(List.of(Essences.LIGHT));
        helper.runAfterDelay(3, () -> helper.assertFalse(aberta(helper, baixo), "fora de ordem, fechada"));
        helper.runAfterDelay(20, () -> {
            selo.hear(List.of(Essences.LIGHT));
            selo.hear(List.of(Essences.HEAL));
        });
        helper.runAfterDelay(24, () -> {
            helper.assertTrue(aberta(helper, baixo), "depois da pausa, na ordem certa, abriu");
            helper.succeed();
        });
    }

    @GameTest
    public void theRecipesExist(GameTestHelper helper) {
        var receitas = helper.getLevel().getServer().getRecipeManager();
        for (String nome : List.of("vinteum_torch", "everstone", "illusion_block", "ethereal_illusion_block", "slipstream_generator",
                "arcane_lectern", "spell_sealed_door")) {
            var chave = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                    net.thaumcraft.Thaumcraft.id(nome));
            helper.assertTrue(receitas.byKey(chave).isPresent(), "falta a receita " + nome);
        }
        helper.succeed();
    }
}
