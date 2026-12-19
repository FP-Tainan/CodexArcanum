package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.RiftStorage;
import net.thaumcraft.arcana.RiftStorageEntity;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.SkillTree;
import net.thaumcraft.arcana.Spell;

import java.util.ArrayList;
import java.util.List;

/** A Fenda do Ars Magica 2: o redemoinho que abre o depósito do jogador. */
public class ArcanaRiftGameTest {
    private static Spell fenda(int forças) {
        var mods = new ArrayList<net.thaumcraft.arcana.SpellPart.Modifier>();
        for (int i = 0; i < forças; i++) mods.add(Modifiers.BUFF_POWER);
        return new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.RIFT), List.copyOf(mods))));
    }

    private static List<RiftStorageEntity> fendas(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(RiftStorageEntity.class,
                helper.getBounds());
    }

    /** Ela abre na face atingida, na posição do original. */
    @GameTest
    public void itOpensOnTheFaceHit(GameTestHelper helper) {
        Player quem = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pedra = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlockAndUpdate(pedra, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());

        if (!Essences.RIFT.onBlock(helper.getLevel(), fenda(0), quem, pedra, Direction.UP, Vec3.atCenterOf(pedra))) {
            helper.fail("a Fenda devia pegar no bloco");
        }
        var achadas = fendas(helper);
        if (achadas.size() != 1) {
            helper.fail("devia haver uma Fenda, e há " + achadas.size());
            return;
        }
        var ela = achadas.getFirst();
        if (Math.abs(ela.getY() - (pedra.getY() + 1.5)) > 1.0e-6 || Math.abs(ela.getX() - (pedra.getX() + 0.5)) > 1.0e-6) {
            helper.fail("em cima do bloco ela fica a um bloco e meio: " + ela.position());
        }
        if (ela.storageLevel() != 1) helper.fail("sem Força ela é de nível um");
        if (ela.ticksToLive() != RiftStorageEntity.LIFE) helper.fail("e dura um minuto");

        // e no norte ela fica um bloco mais longe, como no original
        Essences.RIFT.onBlock(helper.getLevel(), fenda(0), quem, pedra, Direction.NORTH, Vec3.atCenterOf(pedra));
        boolean norte = fendas(helper).stream().anyMatch(f -> Math.abs(f.getZ() - (pedra.getZ() - 1.5)) < 1.0e-6);
        if (!norte) helper.fail("no norte ela fica em z - 1,5");
        helper.succeed();
    }

    /** Cada Força soma um nível, até três. */
    @GameTest
    public void buffPowerRaisesTheLevel(GameTestHelper helper) {
        Player quem = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pedra = helper.absolutePos(new BlockPos(2, 2, 2));
        Essences.RIFT.onBlock(helper.getLevel(), fenda(1), quem, pedra, Direction.UP, Vec3.atCenterOf(pedra));
        Essences.RIFT.onBlock(helper.getLevel(), fenda(5), quem, pedra, Direction.EAST, Vec3.atCenterOf(pedra));
        var níveis = fendas(helper).stream().map(RiftStorageEntity::storageLevel).sorted().toList();
        if (!níveis.equals(List.of(2, 3))) helper.fail("uma Força dá dois, cinco dão três: " + níveis);
        if (RiftStorage.rows(1) != 1 || RiftStorage.rows(2) != 3 || RiftStorage.rows(3) != 6) {
            helper.fail("as fileiras são uma, três e seis");
        }
        helper.succeed();
    }

    /** Em bicho ela não faz nada. */
    @GameTest
    public void notOnCreatures(GameTestHelper helper) {
        Player quem = helper.makeMockPlayer(GameType.SURVIVAL);
        var porco = helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(2, 2, 2));
        if (Essences.RIFT.onEntity(helper.getLevel(), fenda(0), quem, porco)) helper.fail("não pega em bicho");
        if (!fendas(helper).isEmpty()) helper.fail("e não abre nada");
        helper.succeed();
    }

    /** O depósito é do jogador: o que se guarda numa Fenda aparece na outra. */
    @GameTest
    public void theStorageBelongsToThePlayer(GameTestHelper helper) {
        Player quem = helper.makeMockPlayer(GameType.SURVIVAL);
        var uma = RiftStorageEntity.open(helper.getLevel(), helper.absoluteVec(new Vec3(2, 3, 2)), 1);
        var outra = RiftStorageEntity.open(helper.getLevel(), helper.absoluteVec(new Vec3(4, 3, 4)), 3);

        var aberto = new RiftStorage.Open(quem, uma);
        aberto.setItem(0, new ItemStack(Items.DIAMOND, 5));
        if (!RiftStorage.of(quem).get(0).is(Items.DIAMOND)) helper.fail("guardar escreve no jogador");

        var deNovo = new RiftStorage.Open(quem, outra);
        if (deNovo.getItem(0).getCount() != 5) helper.fail("e a outra Fenda mostra o mesmo");

        // o que está nas fileiras de baixo fica, mesmo que uma Fenda fraca não as mostre
        deNovo.setItem(50, new ItemStack(Items.EMERALD));
        var fraca = new RiftStorage.Open(quem, uma);
        if (!fraca.getItem(50).is(Items.EMERALD)) helper.fail("a última fileira continua guardada");
        helper.succeed();
    }

    /** O depósito só vale perto da Fenda, e enquanto ela existir. */
    @GameTest
    public void onlyNearAndWhileOpen(GameTestHelper helper) {
        Player quem = helper.makeMockPlayer(GameType.SURVIVAL);
        var ela = RiftStorageEntity.open(helper.getLevel(), helper.absoluteVec(new Vec3(2, 3, 2)), 1);
        quem.setPos(ela.getX() + 2, ela.getY(), ela.getZ());
        var aberto = new RiftStorage.Open(quem, ela);
        if (!aberto.stillValid(quem)) helper.fail("a dois blocos vale");
        quem.setPos(ela.getX() + 9, ela.getY(), ela.getZ());
        if (aberto.stillValid(quem)) helper.fail("a nove não vale");
        quem.setPos(ela.getX() + 2, ela.getY(), ela.getZ());
        ela.discard();
        if (aberto.stillValid(quem)) helper.fail("e com ela fechada não vale");
        helper.succeed();
    }

    /** Agachado, clicar fecha a Fenda em um segundo. E ela não se fere. */
    @GameTest(maxTicks = 80)
    public void sneakingClosesIt(GameTestHelper helper) {
        Player quem = helper.makeMockPlayer(GameType.SURVIVAL);
        var ela = RiftStorageEntity.open(helper.getLevel(), helper.absoluteVec(new Vec3(2, 3, 2)), 1);
        if (ela.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 100.0f)) {
            helper.fail("ela não se fere");
        }
        quem.setShiftKeyDown(true);
        ela.interact(quem, InteractionHand.MAIN_HAND, ela.position());
        if (ela.ticksToLive() > ela.tickCount + RiftStorageEntity.CLOSING) helper.fail("devia fechar em um segundo");
        helper.runAfterDelay(RiftStorageEntity.CLOSING + 5, () -> {
            if (ela.isAlive()) helper.fail("e fechou");
            else helper.succeed();
        });
    }

    /** Na árvore, ela volta ao lugar dela, e o Atrair e a Telecinese pendem dela de novo. */
    @GameTest
    public void itIsBackInTheTree(GameTestHelper helper) {
        var ela = SkillTree.of(Essences.RIFT);
        if (ela == null || ela.branch() != SkillTree.Branch.UTILITY || ela.x() != 275 || ela.y() != 255
                || ela.point() != SkillTree.Point.GREEN) {
            helper.fail("a Fenda é verde, da Utilidade, em 275,255");
            return;
        }
        if (!ela.needs().equals(List.of(Shapes.BINDING_PICKAXE))) helper.fail("e pede o Vínculo");
        for (var filho : List.of(Essences.ATTRACT, Essences.TELEKINESIS)) {
            if (!SkillTree.of(filho).needs().equals(List.of(Essences.RIFT))) {
                helper.fail(filho.name() + " pende da Fenda no original");
            }
        }
        helper.succeed();
    }
}
