package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.armor.Imbuement;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.utility.MageLightBlock;

import java.util.List;
import java.util.Map;

/** A Luz de Mago: o bloco que a Luz e o Passo de Luz deixam, e a Iluminação da Luz em quem leva. */
public class ArcanaMageLightGameTest {
    private static ServerPlayer gente(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        return quem;
    }

    /** A Luz num bloco deixa uma Luz de Mago branca na face em que bateu, que ilumina com quinze e não tem corpo. */
    @GameTest
    public void theLightLeavesAWhiteMageLight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
        BlockPos chão = helper.absolutePos(new BlockPos(2, 1, 2));
        if (!Essences.LIGHT.onBlock(level, Spell.of(Shapes.TOUCH, Essences.LIGHT), gente(helper), chão,
                Direction.UP, Vec3.ZERO)) {
            helper.fail("a Luz devia pôr uma Luz de Mago");
            return;
        }
        BlockState luz = level.getBlockState(chão.above());
        helper.assertTrue(luz.is(ArcanaBlocks.MAGE_LIGHT), "em cima da pedra, uma Luz de Mago: " + luz);
        helper.assertTrue(luz.getValue(MageLightBlock.COLOR) == DyeColor.WHITE, "branca, sem a Cor");
        helper.assertTrue(luz.getLightEmission() == 15, "ilumina com quinze");
        helper.assertTrue(luz.getCollisionShape(level, chão.above()).isEmpty(), "e não tem corpo");
        helper.assertTrue(luz.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(chão))
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY))
                .isEmpty(), "e não deixa nada cair");
        helper.succeed();
    }

    /** No ar ela fica no próprio lugar; num lugar ocupado (água), não fica. */
    @GameTest
    public void onlyIntoAir(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = gente(helper);
        BlockPos ar = helper.absolutePos(new BlockPos(1, 3, 1));
        helper.assertTrue(Essences.LIGHT.onBlock(level, Spell.of(Shapes.TOUCH, Essences.LIGHT), quem, ar,
                Direction.UP, Vec3.ZERO), "no ar, sim");
        helper.assertTrue(level.getBlockState(ar).is(ArcanaBlocks.MAGE_LIGHT), "e no próprio lugar");

        helper.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 2, 3), Blocks.WATER);
        BlockPos pedra = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.assertFalse(Essences.LIGHT.onBlock(level, Spell.of(Shapes.TOUCH, Essences.LIGHT), quem, pedra,
                Direction.UP, Vec3.ZERO), "em cima da água, não");
        helper.assertTrue(level.getBlockState(pedra.above()).is(Blocks.WATER), "e a água fica");
        helper.succeed();
    }

    /** A Cor tinge a Luz de Mago com a tinta que se pôs na Mesa; uma tinta que não é nenhuma das dezesseis dá branca. */
    @GameTest
    public void theColourTintsIt(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = gente(helper);
        Spell vermelha = new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.LIGHT),
                List.of(Modifiers.COLOUR), Map.of(Modifiers.COLOUR.name(), Modifiers.tint(DyeColor.RED)))));
        BlockPos ar = helper.absolutePos(new BlockPos(1, 2, 1));
        Essences.LIGHT.onBlock(level, vermelha, quem, ar, Direction.UP, Vec3.ZERO);
        helper.assertTrue(level.getBlockState(ar).getValue(MageLightBlock.COLOR) == DyeColor.RED, "vermelha");

        helper.assertTrue(MageLightBlock.colorOf(0x123456) == DyeColor.WHITE, "um número qualquer dá branca");
        helper.assertTrue(MageLightBlock.colorOf(null) == DyeColor.WHITE, "e sem a Cor também");
        for (DyeColor cor : DyeColor.values()) {
            helper.assertTrue(MageLightBlock.colorOf(Modifiers.tint(cor)) == cor, "a tinta volta à cor " + cor);
        }
        helper.succeed();
    }

    /** Clicar com uma tinta troca a cor, sem gastar a tinta; a branca dá branca (no original dava preta). */
    @GameTest
    public void aDyeRecolours(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos onde = new BlockPos(2, 2, 2);
        helper.setBlock(onde, MageLightBlock.of(DyeColor.BLACK));
        ServerPlayer quem = gente(helper);
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DYE.pick(DyeColor.WHITE), 3));
        helper.useBlock(onde, quem);
        helper.assertTrue(level.getBlockState(helper.absolutePos(onde)).getValue(MageLightBlock.COLOR) == DyeColor.WHITE,
                "a tinta branca deixa branca");
        helper.assertTrue(quem.getMainHandItem().getCount() == 3, "e a tinta não se gasta");
        quem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DYE.pick(DyeColor.LIME)));
        helper.useBlock(onde, quem);
        helper.assertTrue(level.getBlockState(helper.absolutePos(onde)).getValue(MageLightBlock.COLOR) == DyeColor.LIME,
                "a verde-limão deixa verde-limão");
        helper.succeed();
    }

    /** Em quem leva, a Luz dá Iluminado por seiscentas batidas, um grau a cada Reforço. */
    @GameTest
    public void onACreatureItIlluminates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = gente(helper);
        Cow vaca = helper.spawn(EntityTypes.COW, new BlockPos(2, 2, 2));
        Essences.LIGHT.onEntity(level, Spell.of(Shapes.TOUCH, Essences.LIGHT), quem, vaca);
        var efeito = vaca.getEffect(ArcanaEffects.ILLUMINATION);
        helper.assertTrue(efeito != null, "Iluminado");
        helper.assertTrue(efeito.getDuration() == 600, "por seiscentas batidas: " + efeito.getDuration());
        helper.assertTrue(efeito.getAmplifier() == 0, "grau zero sem Reforço");
        helper.assertFalse(vaca.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION), "e não é Visão Noturna");

        Cow outra = helper.spawn(EntityTypes.COW, new BlockPos(3, 2, 3));
        Spell forte = new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.LIGHT),
                List.of(Modifiers.BUFF_POWER, Modifiers.BUFF_POWER))));
        Essences.LIGHT.onEntity(level, forte, quem, outra);
        helper.assertTrue(outra.getEffect(ArcanaEffects.ILLUMINATION).getAmplifier() == 2, "dois Reforços, grau dois");
        helper.succeed();
    }

    /** A luz que anda com o Iluminado acende oito, doze ou quinze, pelo grau. */
    @GameTest(maxTicks = 20)
    public void theIlluminationGrowsWithThePower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = gente(helper);
        BlockPos meio = helper.absolutePos(new BlockPos(2, 2, 2));
        int[] esperado = {8, 12, 15};
        for (int grau = 0; grau < 3; grau++) {
            quem.snapTo(meio.getX() + 0.5 + grau, meio.getY(), meio.getZ() + 0.5, 0.0f, 0.0f);
            quem.removeEffect(ArcanaEffects.ILLUMINATION);
            quem.addEffect(new net.minecraft.world.effect.MobEffectInstance(ArcanaEffects.ILLUMINATION, 600, grau));
            quem.tickCount = 0;
            ArcanaEffects.tick(level, quem);
            BlockPos cabeça = BlockPos.containing(quem.getX(), quem.getEyeY(), quem.getZ());
            BlockState luz = level.getBlockState(cabeça);
            helper.assertTrue(luz.is(Blocks.LIGHT), "uma luz na cabeça, grau " + grau);
            helper.assertTrue(luz.getValue(net.minecraft.world.level.block.LightBlock.LEVEL) == esperado[grau],
                    "grau " + grau + " acende " + esperado[grau] + ", e acendeu " + luz.getValue(net.minecraft.world.level.block.LightBlock.LEVEL));
        }
        helper.succeed();
    }

    /** As botas do Passo de Luz deixam uma Luz de Mago branca na altura da cabeça, no escuro. */
    @GameTest(maxTicks = 1000)
    public void theLightStepLeavesMageLights(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // uma cela de pedra fechada: a luz das provas vizinhas não entra, e o escuro é certo
        for (int x = 1; x <= 3; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = 1; z <= 3; z++) {
                    boolean oco = x == 2 && z == 2 && (y == 1 || y == 2);
                    helper.setBlock(new BlockPos(x, y, z), oco ? Blocks.AIR : Blocks.STONE);
                }
            }
        }
        ServerPlayer quem = gente(helper);
        BlockPos onde = helper.absolutePos(new BlockPos(2, 1, 2));
        quem.snapTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 0.0f, 0.0f);
        ItemStack botas = new ItemStack(Items.IRON_BOOTS);
        botas.set(ArcanaComponents.IMBUEMENTS, List.of(Imbuement.LIGHTSTEP.id()));
        quem.setItemSlot(EquipmentSlot.FEET, botas);
        // espera a luz assentar na cela fechada: com a suíte inteira rodando, a luz do mundo pode levar mais de
        // dez segundos (ela anda numa fila só, atrás da de todas as outras provas); acaba assim que escurece
        helper.succeedWhen(() -> {
            helper.assertTrue(level.getMaxLocalRawBrightness(onde.above()) < 7, "a cela está escura");
            Imbuements.tick(quem);
            BlockState luz = level.getBlockState(onde.above());
            helper.assertTrue(luz.is(ArcanaBlocks.MAGE_LIGHT), "uma Luz de Mago na cabeça: " + luz);
            helper.assertTrue(luz.getValue(MageLightBlock.COLOR) == DyeColor.WHITE, "branca");
            helper.assertFalse(level.getBlockState(onde).is(Blocks.TORCH), "e nada de tocha no pé");
        });
    }
}
