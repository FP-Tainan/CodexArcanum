package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.InscriptionTableBlock;
import net.thaumcraft.arcana.InscriptionTableBlockEntity;
import net.thaumcraft.arcana.OcculusBlock;
import net.thaumcraft.mortuorum.JarOfBloodItem;
import net.thaumcraft.mortuorum.MortuorumItems;
import net.thaumcraft.occulta.OccultaItems;
import net.thaumcraft.occulta.shift.ShapeShift;
import net.thaumcraft.occulta.vampire.Vampire;
import net.thaumcraft.occulta.vampire.VampirePowers;
import net.thaumcraft.occulta.wolf.Werewolf;
import net.thaumcraft.registry.TCAttachments;

/**
 * Os <b>ajustes pedidos depois do primeiro jogo de verdade</b>, no que se confere sem olhar: a Mesa de dois blocos,
 * o Óculus que olha para quem o põe, o Pote de Sangue que o vampiro bebe, as botas da Morte que andam sobre a água,
 * a tecla de mudar de forma, e os dados que se perdiam a cada vez que se entrava no mundo.
 */
public class AjustesJogoGameTest {
    private static void piso(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, 1, z)), Blocks.STONE.defaultBlockState());
                for (int y = 2; y < 5; y++) {
                    level.setBlockAndUpdate(helper.absolutePos(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    /** Põe um bloco do jeito de quem joga: pela mão, olhando para o sul. */
    private static InteractionResult põe(GameTestHelper helper, net.minecraft.server.level.ServerPlayer quem,
                                         ItemStack pilha, BlockPos onde) {
        quem.setYRot(0.0f);
        quem.setXRot(30.0f);
        quem.setItemInHand(InteractionHand.MAIN_HAND, pilha);
        BlockPos abs = helper.absolutePos(onde);
        var bateu = new BlockHitResult(Vec3.atCenterOf(abs.below()).add(0, 0.5, 0), Direction.UP, abs.below(), false);
        return ((BlockItem) pilha.getItem()).place(new BlockPlaceContext(quem, InteractionHand.MAIN_HAND, pilha, bateu));
    }

    /** <b>A Mesa de Inscrição tem dois blocos</b>, e a segunda metade nasce à direita de quem a pôs. */
    @GameTest(maxTicks = 40)
    public void theInscriptionTableIsTwoBlocksWide(GameTestHelper helper) {
        piso(helper);
        ServerLevel level = helper.getLevel();
        var quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);

        BlockPos onde = new BlockPos(4, 2, 4);
        var deu = põe(helper, quem, new ItemStack(ArcanaBlocks.INSCRIPTION_TABLE), onde);
        if (!deu.consumesAction()) helper.fail("a mesa se põe: " + deu);

        var esquerda = level.getBlockState(helper.absolutePos(onde));
        if (!esquerda.is(ArcanaBlocks.INSCRIPTION_TABLE)) helper.fail("a metade esquerda fica onde se clicou");
        if (esquerda.getValue(InscriptionTableBlock.HALF) != InscriptionTableBlock.Metade.LEFT) {
            helper.fail("e é a esquerda");
        }
        if (esquerda.getValue(InscriptionTableBlock.FACING) != Direction.NORTH) {
            helper.fail("olhando de volta para quem a pôs, que olhava para o sul");
        }
        // quem olha para o sul tem o oeste à direita
        BlockPos direita = onde.west();
        var outra = level.getBlockState(helper.absolutePos(direita));
        if (!outra.is(ArcanaBlocks.INSCRIPTION_TABLE)
                || outra.getValue(InscriptionTableBlock.HALF) != InscriptionTableBlock.Metade.RIGHT) {
            helper.fail("a metade direita nasce à direita de quem a pôs: " + outra);
        }
        if (outra.getValue(InscriptionTableBlock.FACING) != Direction.NORTH) helper.fail("olhando para o mesmo lado");

        // só a esquerda guarda as casas, e a direita aponta para ela
        if (!(level.getBlockEntity(helper.absolutePos(onde)) instanceof InscriptionTableBlockEntity)) {
            helper.fail("a esquerda guarda as casas");
        }
        if (level.getBlockEntity(helper.absolutePos(direita)) != null) helper.fail("a direita não");
        if (!InscriptionTableBlock.esquerda(helper.absolutePos(direita), outra).equals(helper.absolutePos(onde))) {
            helper.fail("clicar na direita abre a esquerda");
        }

        // quebrar a direita leva a esquerda, e a mesa cai uma vez só
        level.destroyBlock(helper.absolutePos(direita), true);
        if (!level.getBlockState(helper.absolutePos(onde)).isAir()) helper.fail("a esquerda vai junto");
        helper.runAfterDelay(2, () -> {
            int mesas = 0;
            for (ItemEntity coisa : level.getEntitiesOfClass(ItemEntity.class,
                    new net.minecraft.world.phys.AABB(helper.absolutePos(onde)).inflate(3.0))) {
                if (coisa.getItem().is(ArcanaBlocks.INSCRIPTION_TABLE.asItem())) mesas += coisa.getItem().getCount();
                coisa.discard();
            }
            if (mesas != 1) helper.fail("cai uma mesa só, não duas: " + mesas);
            helper.succeed();
        });
    }

    /** <b>Sem lugar para a direita, a mesa não se põe</b> — e quebrar a esquerda também leva a direita. */
    @GameTest(maxTicks = 40)
    public void theTableNeedsRoomForBothHalves(GameTestHelper helper) {
        piso(helper);
        ServerLevel level = helper.getLevel();
        var quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);

        BlockPos onde = new BlockPos(4, 2, 4);
        level.setBlockAndUpdate(helper.absolutePos(onde.west()), Blocks.STONE.defaultBlockState());
        põe(helper, quem, new ItemStack(ArcanaBlocks.INSCRIPTION_TABLE), onde);
        if (!level.getBlockState(helper.absolutePos(onde)).isAir()) helper.fail("sem lugar para a direita, nada");

        level.setBlockAndUpdate(helper.absolutePos(onde.west()), Blocks.AIR.defaultBlockState());
        põe(helper, quem, new ItemStack(ArcanaBlocks.INSCRIPTION_TABLE), onde);
        level.setBlockAndUpdate(helper.absolutePos(onde), Blocks.AIR.defaultBlockState());
        if (!level.getBlockState(helper.absolutePos(onde.west())).isAir()) helper.fail("tirar a esquerda leva a direita");
        helper.succeed();
    }

    /** <b>O Óculus olha para quem o põe</b>, como a fornalha e o baú. */
    @GameTest(maxTicks = 40)
    public void theOcculusFacesWhoPlacesIt(GameTestHelper helper) {
        piso(helper);
        var quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        BlockPos onde = new BlockPos(2, 2, 2);
        põe(helper, quem, new ItemStack(ArcanaBlocks.OCCULUS), onde);
        var olho = helper.getLevel().getBlockState(helper.absolutePos(onde));
        if (!olho.is(ArcanaBlocks.OCCULUS)) helper.fail("o Óculus se põe");
        if (olho.getValue(OcculusBlock.FACING) != Direction.NORTH) {
            helper.fail("quem olha para o sul o vê olhando para o norte, de volta para si: " + olho);
        }
        helper.succeed();
    }

    /** <b>O vampiro bebe o Pote de Sangue</b>, até onde o sangue de bicho o deixa ir, e fica com o vidro. */
    @GameTest(maxTicks = 40)
    public void vampiresDrinkTheJarOfBlood(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        quem.getInventory().clearContent();

        // quem não é vampiro não bebe
        ItemStack pote = new ItemStack(MortuorumItems.JAR_OF_BLOOD);
        quem.setItemInHand(InteractionHand.MAIN_HAND, pote);
        if (pote.getItem().use(level, quem, InteractionHand.MAIN_HAND).consumesAction()) {
            helper.fail("quem não é vampiro não bebe sangue");
        }

        Vampire.grau(quem, 1);
        Vampire.sangue(quem, 0);
        if (!JarOfBloodItem.podeBeber(quem)) helper.fail("o vampiro com sede bebe");
        if (!pote.getItem().use(level, quem, InteractionHand.MAIN_HAND).consumesAction()) helper.fail("e começa a beber");
        ItemStack sobra = pote.getItem().finishUsingItem(pote, level, quem);
        if (Vampire.sangueDe(quem) != JarOfBloodItem.GOLE) {
            helper.fail("um pote é um gole de " + JarOfBloodItem.GOLE + ": " + Vampire.sangueDe(quem));
        }
        boolean temVidro = sobra.is(Items.GLASS_BOTTLE) || quem.getInventory().countItem(Items.GLASS_BOTTLE) == 1;
        if (!temVidro) helper.fail("e fica o vidro");

        // sangue de bicho não enche o vampiro além de um quarto
        Vampire.sangue(quem, Vampire.limiteDeBicho(quem));
        if (JarOfBloodItem.podeBeber(quem)) helper.fail("cheio do que o sangue de bicho dá, não bebe mais");

        Vampire.grau(quem, 0);
        helper.succeed();
    }

    /** <b>As botas da Morte congelam a água</b>: Passos Gelados escondidos, sem o brilho de encantado. */
    @GameTest(maxTicks = 40)
    public void deathsBootsWalkOnFrozenWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var quem = helper.makeMockServerPlayerInLevel();
        ItemStack botas = new ItemStack(OccultaItems.DEATHS_BOOTS);
        quem.setItemSlot(EquipmentSlot.FEET, botas);
        botas.getItem().inventoryTick(botas, level, quem, EquipmentSlot.FEET);

        var gelo = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FROST_WALKER);
        if (EnchantmentHelper.getItemEnchantmentLevel(gelo, botas) < 2) helper.fail("as botas ganham Passos Gelados II");
        if (Boolean.TRUE.equals(botas.get(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE))) {
            helper.fail("sem o brilho de encantado");
        }
        TooltipDisplay mostra = botas.getOrDefault(net.minecraft.core.component.DataComponents.TOOLTIP_DISPLAY,
                TooltipDisplay.DEFAULT);
        if (mostra.shows(net.minecraft.core.component.DataComponents.ENCHANTMENTS)) {
            helper.fail("e sem a linha do encantamento na descrição");
        }
        quem.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        helper.succeed();
    }

    /** <b>A tecla de mudar de forma</b> faz o que o amuleto e o poder escolhido faziam, pelas mesmas regras. */
    @GameTest(maxTicks = 60)
    public void theShapeShiftKeyFollowsTheRules(GameTestHelper helper) {
        piso(helper);
        ServerLevel level = helper.getLevel();
        var quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        quem.snapTo(helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
        quem.getInventory().clearContent();

        // ninguém: nada acontece
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.NADA) helper.fail("quem não é nada não muda");

        // o lobisomem do primeiro grau ainda não manda na mudança
        Werewolf.grau(quem, 1);
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.NADA) helper.fail("no primeiro grau, não");

        Werewolf.grau(quem, 3);
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.MUDOU_DE_FORMA
                || Werewolf.formaDe(quem) != Werewolf.Forma.LOBO) {
            helper.fail("do segundo em diante, gente vira lobo: " + Werewolf.formaDe(quem));
        }
        ShapeShift.muda(level, quem, true);
        if (Werewolf.formaDe(quem) != Werewolf.Forma.GENTE) {
            helper.fail("agachado, antes do quinto grau, o lobo só volta a ser gente: " + Werewolf.formaDe(quem));
        }
        Werewolf.grau(quem, 5);
        ShapeShift.muda(level, quem, true);
        if (Werewolf.formaDe(quem) != Werewolf.Forma.LOBISOMEM) {
            helper.fail("e do quinto em diante, agachado, vira lobisomem: " + Werewolf.formaDe(quem));
        }
        ShapeShift.muda(level, quem, true);
        if (Werewolf.formaDe(quem) != Werewolf.Forma.GENTE) helper.fail("e agachado de novo, volta a ser gente");
        Werewolf.forma(quem, Werewolf.Forma.GENTE);
        Werewolf.grau(quem, 0);

        // o vampiro do sétimo grau vira morcego, pagando o sangue de entrar
        Vampire.grau(quem, 7);
        Vampire.sangue(quem, 0);
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.SEM_SANGUE) helper.fail("sem sangue, não vira");
        Vampire.sangue(quem, 200);
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.VIROU_MORCEGO
                || !VampirePowers.emMorcego(quem)) {
            helper.fail("com sangue, vira morcego");
        }
        if (Vampire.sangueDe(quem) != 200 - VampirePowers.Poder.MORCEGO.custa) helper.fail("e paga para entrar");
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.SAIU_DO_MORCEGO
                || VampirePowers.emMorcego(quem)) {
            helper.fail("e a mesma tecla o tira de morcego");
        }

        // antes do sétimo grau, o vampiro não tem morcego para virar
        Vampire.grau(quem, 6);
        if (ShapeShift.muda(level, quem, false) != ShapeShift.Resultado.NADA) helper.fail("antes do sétimo, nada");
        Vampire.grau(quem, 0);
        helper.succeed();
    }

    /**
     * <b>Os dados que se guardam no jogador e no mundo se registram logo ao abrir o jogo</b>. Antes, os de algumas
     * coisas só se registravam quando elas eram usadas pela primeira vez, e o que estava salvo se perdia ao entrar
     * no mundo: o jogo dizia que não conhecia {@code thaumcraft:torment_order} nem {@code thaumcraft:spirit_walk}.
     */
    @GameTest(maxTicks = 20)
    public void savedDataIsRegisteredAtStart(GameTestHelper helper) {
        for (String nome : TCAttachments.CLASSES) {
            try {
                Class.forName(nome, false, AjustesJogoGameTest.class.getClassLoader());
            } catch (ClassNotFoundException e) {
                helper.fail("a lista dos dados aponta para uma classe que não existe: " + nome);
            }
        }
        for (String id : new String[]{"torment_order", "spirit_walk", "vampire", "werewolf"}) {
            var tipo = net.fabricmc.fabric.impl.attachment.AttachmentRegistryImpl.get(net.thaumcraft.Thaumcraft.id(id));
            if (tipo == null) helper.fail("thaumcraft:" + id + " se registra logo ao abrir");
        }
        helper.succeed();
    }
    /**
     * <b>No criativo, o servidor aceita o que se veste nas casas de bijuteria</b>. Ele só aceitava as casas do jogo
     * (da 1 à 45); as nossas vêm depois, e o que se punha nelas não chegava a ele.
     */
    @GameTest(maxTicks = 20)
    public void creativeModeCanWearBaubles(GameTestHelper helper) {
        var quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.CREATIVE);
        int primeira = -1;
        for (int i = 0; i < quem.inventoryMenu.slots.size(); i++) {
            if (quem.inventoryMenu.getSlot(i) instanceof net.thaumcraft.inventory.BaubleSlot) {
                primeira = i;
                break;
            }
        }
        if (primeira <= 45) helper.fail("as casas de bijuteria vêm depois das do jogo: " + primeira);

        ItemStack amuleto = new ItemStack(net.thaumcraft.registry.TCItems.RUNIC_AMULET);
        quem.connection.handleSetCreativeModeSlot(
                new net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket(primeira, amuleto));
        if (!quem.inventoryMenu.getSlot(primeira).getItem().is(net.thaumcraft.registry.TCItems.RUNIC_AMULET)) {
            helper.fail("o amuleto posto no criativo chega ao servidor");
        }
        // e só a peça certa entra: uma espada não vai na casa do anel
        quem.connection.handleSetCreativeModeSlot(new net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket(
                primeira + 1, new ItemStack(Items.IRON_SWORD)));
        if (!quem.inventoryMenu.getSlot(primeira + 1).getItem().isEmpty()) helper.fail("a espada não entra no anel");
        // e tirar também chega
        quem.connection.handleSetCreativeModeSlot(
                new net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket(primeira, ItemStack.EMPTY));
        if (!quem.inventoryMenu.getSlot(primeira).getItem().isEmpty()) helper.fail("tirar o amuleto chega também");
        helper.succeed();
    }
}
