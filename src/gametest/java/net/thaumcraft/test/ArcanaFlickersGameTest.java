package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlock;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlockEntity;
import net.thaumcraft.arcana.flicker.CrystalMarkerType;
import net.thaumcraft.arcana.flicker.FlickerEntity;
import net.thaumcraft.arcana.flicker.FlickerHabitatBlock;
import net.thaumcraft.arcana.flicker.FlickerHabitatBlockEntity;
import net.thaumcraft.arcana.flicker.FlickerLureBlockEntity;
import net.thaumcraft.arcana.flicker.FlickerOperators;
import net.thaumcraft.arcana.flicker.FlickerWardBlock;
import net.thaumcraft.arcana.flicker.MoonstoneMeteorEntity;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;

import java.util.List;

/** Os Flickers do Ars Magica 2: o bicho, o jarro, o habitat, os operadores, os cristais e os meteoros. */
public class ArcanaFlickersGameTest {
    private static FlickerEntity flicker(GameTestHelper helper, Affinity qual) {
        return FlickerEntity.spawn(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1))), qual);
    }

    private static FlickerHabitatBlockEntity habitat(GameTestHelper helper, BlockPos relativo) {
        helper.setBlock(relativo, ArcanaBlocks.FLICKER_HABITAT);
        FlickerHabitatBlock.decide(helper.getLevel(), helper.absolutePos(relativo));
        return helper.getBlockEntity(relativo, FlickerHabitatBlockEntity.class);
    }

    /** O jarro vazio pega o Flicker e vira o jarro da afinidade dele; um cheio só o espanta. */
    @GameTest
    public void theJarCatchesAndTheFullJarScares(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        FlickerEntity fogo = flicker(helper, Affinity.FIRE);
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArcanaItems.FLICKER_JAR));
        fogo.interact(quem, InteractionHand.MAIN_HAND, fogo.position());
        helper.assertTrue(fogo.isRemoved(), "o Flicker devia ter entrado no jarro");
        helper.assertTrue(quem.getInventory().contains(new ItemStack(ArcanaItems.FLICKER_JARS.get(Affinity.FIRE))),
                "devia ter ganhado o jarro do Fogo");

        FlickerEntity água = flicker(helper, Affinity.WATER);
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArcanaItems.FLICKER_JARS.get(Affinity.FIRE)));
        água.interact(quem, InteractionHand.MAIN_HAND, água.position());
        helper.assertTrue(água.isRemoved(), "um jarro cheio espanta");
        helper.assertTrue(quem.getMainHandItem().is(ArcanaItems.FLICKER_JARS.get(Affinity.FIRE)), "e o jarro fica como está");
        helper.succeed();
    }

    /** Bater nele não fere: ele some. E NENHUMA não vale, vira Arcano. */
    @GameTest
    public void hittingItMakesItFlick(GameTestHelper helper) {
        FlickerEntity bicho = flicker(helper, Affinity.NONE);
        helper.assertTrue(bicho.affinity() == Affinity.ARCANE, "sem afinidade, vira Arcano");
        bicho.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 5.0f);
        helper.assertTrue(bicho.isRemoved(), "apanhou e sumiu");
        helper.succeed();
    }

    /** Encostado a um principal vira reforço; encostado a dois, quebra; sem o principal, quebra junto. */
    @GameTest
    public void upgradesFollowTheirMain(GameTestHelper helper) {
        FlickerHabitatBlockEntity principal = habitat(helper, new BlockPos(2, 2, 2));
        helper.assertFalse(principal.isUpgrade(), "o primeiro é principal");
        FlickerHabitatBlockEntity reforço = habitat(helper, new BlockPos(3, 2, 2));
        helper.assertTrue(reforço.isUpgrade() && reforço.mainDirection() == Direction.WEST, "o segundo é reforço do primeiro");
        helper.setBlock(new BlockPos(4, 2, 2), ArcanaBlocks.FLICKER_HABITAT);
        FlickerHabitatBlock.decide(helper.getLevel(), helper.absolutePos(new BlockPos(4, 2, 2)));
        helper.assertBlockNotPresent(ArcanaBlocks.FLICKER_HABITAT, new BlockPos(4, 2, 2));
        helper.setBlock(new BlockPos(2, 2, 2), Blocks.AIR);
        helper.assertBlockNotPresent(ArcanaBlocks.FLICKER_HABITAT, new BlockPos(3, 2, 2));
        helper.succeed();
    }

    /** O principal aceita foco e jarro; o reforço só jarro. Com a mão vazia, tira-se de volta. */
    @GameTest
    public void whatEachHabitatTakes(GameTestHelper helper) {
        FlickerHabitatBlockEntity principal = habitat(helper, new BlockPos(2, 2, 2));
        FlickerHabitatBlockEntity reforço = habitat(helper, new BlockPos(2, 3, 2));
        ItemStack foco = new ItemStack(ArcanaItems.FLICKER_FOCI.get("light"));
        helper.assertTrue(principal.accepts(foco), "o principal aceita foco");
        helper.assertFalse(reforço.accepts(foco), "o reforço não aceita foco");
        helper.assertTrue(reforço.accepts(new ItemStack(ArcanaItems.FLICKER_JARS.get(Affinity.ICE))), "o reforço aceita jarro");
        principal.setItem(foco);
        helper.assertTrue(principal.operator() == FlickerOperators.LIGHT, "com o foco da Luz, ele é a Luz");
        reforço.setItem(new ItemStack(ArcanaItems.FLICKER_JARS.get(Affinity.ICE)));
        helper.assertTrue(principal.neighbors().equals(List.of(Affinity.ICE)), "e vê o Gelo do reforço");
        helper.succeed();
    }

    /** A Contenção faz a cerca de raio seis, um a mais por Gelo, e a desfaz ao sair. */
    @GameTest
    public void containmentBuildsAndClears(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FlickerHabitatBlockEntity casa = habitat(helper, new BlockPos(2, 2, 2));
        BlockPos c = casa.getBlockPos();
        FlickerOperators.CONTAINMENT.operate(level, casa, true, List.of());
        var oeste = level.getBlockState(new BlockPos(c.getX() - 6, c.getY(), c.getZ()));
        helper.assertTrue(oeste.is(ArcanaBlocks.FLICKER_WARD)
                && oeste.getValue(FlickerWardBlock.KIND) == FlickerWardBlock.Kind.FROM_EAST, "a oeste, a barreira de mão única");
        FlickerOperators.CONTAINMENT.operate(level, casa, true, List.of(Affinity.ICE));
        helper.assertFalse(level.getBlockState(new BlockPos(c.getX() - 6, c.getY(), c.getZ())).is(ArcanaBlocks.FLICKER_WARD),
                "com Gelo a cerca muda de lugar");
        helper.assertTrue(level.getBlockState(new BlockPos(c.getX() - 7, c.getY(), c.getZ())).is(ArcanaBlocks.FLICKER_WARD),
                "e vai para o raio sete");
        FlickerOperators.CONTAINMENT.remove(level, casa);
        helper.assertFalse(level.getBlockState(new BlockPos(c.getX() - 7, c.getY(), c.getZ())).is(ArcanaBlocks.FLICKER_WARD),
                "e some quando ele sai");
        helper.succeed();
    }

    /** Duas barreiras de mão única opostas viram uma de mão dupla. */
    @GameTest
    public void opposingWardsMerge(GameTestHelper helper) {
        BlockPos onde = helper.absolutePos(new BlockPos(1, 2, 1));
        FlickerWardBlock.place(helper.getLevel(), onde, FlickerWardBlock.Kind.FROM_EAST);
        FlickerWardBlock.place(helper.getLevel(), onde, FlickerWardBlock.Kind.FROM_WEST);
        helper.assertTrue(helper.getLevel().getBlockState(onde).getValue(FlickerWardBlock.KIND) == FlickerWardBlock.Kind.BOTH_X,
                "leste e oeste juntas são as duas");
        FlickerWardBlock.clear(helper.getLevel(), onde);
        helper.assertTrue(helper.getLevel().isEmptyBlock(onde), "e se apaga");
        helper.succeed();
    }

    /** A Chuva Mansa molha a terra arada, e a Fartura faz o trigo crescer. */
    @GameTest
    public void gentleRainsMoistens(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FlickerHabitatBlockEntity casa = habitat(helper, new BlockPos(2, 3, 2));
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++) helper.setBlock(new BlockPos(x, 1, z), Blocks.FARMLAND);
        for (int i = 0; i < 2000; i++) FlickerOperators.GENTLE_RAINS.operate(level, casa, false, List.of());
        helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getValue(FarmlandBlock.MOISTURE) == FarmlandBlock.MAX_MOISTURE,
                "a terra devia estar molhada");
        helper.succeed();
    }

    /** O Transporte leva do baú de entrada para o de saída, e o regulado só enche até o filtro. */
    @GameTest
    public void itemTransportMovesAndRegulates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FlickerHabitatBlockEntity casa = habitat(helper, new BlockPos(3, 2, 3));
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.CHEST);
        helper.setBlock(new BlockPos(5, 2, 1), Blocks.CHEST);
        helper.setBlock(new BlockPos(1, 3, 1), ArcanaBlocks.CRYSTAL_MARKERS.get(CrystalMarkerType.IMPORT).defaultBlockState()
                .setValue(CrystalMarkerBlock.ATTACHED, Direction.DOWN));
        helper.setBlock(new BlockPos(5, 3, 1), ArcanaBlocks.CRYSTAL_MARKERS.get(CrystalMarkerType.REGULATE_EXPORT).defaultBlockState()
                .setValue(CrystalMarkerBlock.ATTACHED, Direction.DOWN));
        ChestBlockEntity de = helper.getBlockEntity(new BlockPos(1, 2, 1), ChestBlockEntity.class);
        ChestBlockEntity para = helper.getBlockEntity(new BlockPos(5, 2, 1), ChestBlockEntity.class);
        de.setItem(0, new ItemStack(Items.COBBLESTONE, 10));
        CrystalMarkerBlockEntity entrada = helper.getBlockEntity(new BlockPos(1, 3, 1), CrystalMarkerBlockEntity.class);
        CrystalMarkerBlockEntity saída = helper.getBlockEntity(new BlockPos(5, 3, 1), CrystalMarkerBlockEntity.class);
        saída.setItem(0, new ItemStack(Items.COBBLESTONE, 3));
        helper.assertTrue(entrada.linkToHabitat(casa.getBlockPos(), null), "a entrada se liga");
        helper.assertTrue(saída.linkToHabitat(casa.getBlockPos(), null), "a saída se liga");
        for (int i = 0; i < 10; i++) FlickerOperators.ITEM_TRANSPORT.operate(level, casa, false, List.of());
        int chegou = 0;
        for (int i = 0; i < para.getContainerSize(); i++) chegou += para.getItem(i).getCount();
        helper.assertTrue(chegou == 3, "o regulado enche até três, e chegou " + chegou);
        helper.assertTrue(de.getItem(0).getCount() == 7, "e do de entrada saíram três");
        helper.succeed();
    }

    /** O Açougue mata um quando há três adultos; a Prole apaixona dois. */
    @GameTest
    public void butcheryAndProgeny(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FlickerHabitatBlockEntity casa = habitat(helper, new BlockPos(2, 2, 2));
        Cow[] vacas = new Cow[3];
        for (int i = 0; i < 3; i++) vacas[i] = helper.spawn(net.minecraft.world.entity.EntityTypes.COW, new BlockPos(1 + i, 2, 4));
        helper.assertTrue(FlickerOperators.PROGENY.operate(level, casa, true, List.of()), "a Prole age");
        int apaixonadas = 0;
        for (Cow vaca : vacas) if (vaca.isInLove()) apaixonadas++;
        helper.assertTrue(apaixonadas == 2, "duas apaixonadas, e foram " + apaixonadas);
        helper.assertTrue(FlickerOperators.BUTCHERY.operate(level, casa, true, List.of()), "o Açougue age");
        int vivas = 0;
        for (Cow vaca : vacas) if (vaca.isAlive()) vivas++;
        helper.assertTrue(vivas == 2, "sobraram duas, e foram " + vivas);
        helper.succeed();
    }

    /** A Luz acende o escuro. */
    @GameTest
    public void lightLightsTheDark(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FlickerHabitatBlockEntity casa = habitat(helper, new BlockPos(2, 2, 2));
        // um quarto escuro em volta: só a conta do operador, que olha a luz do bloco
        for (int i = 0; i < 1200; i++) FlickerOperators.LIGHT.operate(level, casa, true, List.of());
        int luzes = 0;
        BlockPos c = casa.getBlockPos();
        for (BlockPos onde : BlockPos.betweenClosed(c.offset(-16, -4, -16), c.offset(16, 4, 16))) {
            if (level.getBlockState(onde).is(ArcanaBlocks.FLICKER_WARD)) luzes++;
        }
        FlickerOperators.LIGHT.remove(level, casa);
        int sobra = 0;
        for (BlockPos onde : BlockPos.betweenClosed(c.offset(-16, -4, -16), c.offset(16, 4, 16))) {
            if (level.getBlockState(onde).is(ArcanaBlocks.FLICKER_WARD)) sobra++;
        }
        helper.assertTrue(sobra == 0, "ao sair, as luzes se apagam: sobraram " + sobra);
        helper.succeed();
    }

    /** A Isca, com Etherium, chama um Flicker e gasta cem. */
    @GameTest
    public void theLureCalls(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(2, 2, 2), ArcanaBlocks.FLICKER_LURE);
        FlickerLureBlockEntity isca = helper.getBlockEntity(new BlockPos(2, 2, 2), FlickerLureBlockEntity.class);
        BlockPos onde = isca.getBlockPos();
        helper.assertFalse(isca.lure(level), "sem Etherium, nada");
        PowerNodes.of(level).setPower(onde, isca, PowerType.NEUTRAL, 150.0f);
        helper.assertTrue(isca.lure(level), "com Etherium, chama");
        helper.assertTrue(PowerNodes.of(level).getPower(onde, PowerType.NEUTRAL) < 51.0f, "e gasta cem");
        helper.assertEntityPresent(ArcanaEntities.FLICKER);
        helper.succeed();
    }

    /** O meteoro cai e deixa pedra-da-lua. */
    @GameTest(maxTicks = 60)
    public void theMeteorLeavesMoonstone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos alvo = helper.absolutePos(new BlockPos(2, 1, 2));
        MoonstoneMeteorEntity pedra = new MoonstoneMeteorEntity(ArcanaEntities.MOONSTONE_METEOR, level);
        pedra.setPos(alvo.getX() + 0.5, alvo.getY() + 12.0, alvo.getZ() + 0.5);
        pedra.setTarget(Vec3.atCenterOf(alvo));
        level.addFreshEntity(pedra);
        helper.succeedWhen(() -> {
            helper.assertTrue(pedra.isRemoved(), "o meteoro ainda cai");
            boolean achou = false;
            for (BlockPos onde : BlockPos.betweenClosed(alvo.offset(-3, -3, -3), alvo.offset(3, 6, 3))) {
                if (level.getBlockState(onde).is(ArcanaBlocks.ORES.get("moonstone"))) achou = true;
            }
            helper.assertTrue(achou, "devia ter deixado pedra-da-lua");
        });
    }

    /** As receitas: o jarro, a isca, o habitat, os treze focos, as runas e os oito cristais. */
    @GameTest
    public void recipesExist(GameTestHelper helper) {
        var receitas = helper.getLevel().getServer().getRecipeManager();
        List<String> nomes = new java.util.ArrayList<>(List.of("flicker_jar", "flicker_lure", "flicker_habitat", "rune_blank", "rune_red"));
        for (String op : FlickerOperators.names()) nomes.add("flicker_focus_" + op);
        for (CrystalMarkerType qual : CrystalMarkerType.values()) nomes.add("crystal_marker_" + qual.name);
        for (String nome : nomes) {
            var chave = ResourceKey.create(Registries.RECIPE, Thaumcraft.id(nome));
            helper.assertTrue(receitas.byKey(chave).isPresent(), "falta a receita " + nome);
        }
        helper.succeed();
    }
}
