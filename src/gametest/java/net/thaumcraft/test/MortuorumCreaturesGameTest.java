package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.mortuorum.MortuorumEntities;
import net.thaumcraft.mortuorum.MortuorumEvents;
import net.thaumcraft.mortuorum.MortuorumItems;
import net.thaumcraft.mortuorum.NightCrawlerEntity;
import net.thaumcraft.mortuorum.TeddyEntity;

/** As criaturas do Ars Mortuorum: o Rastejador da Noite e o Ursinho Animado (o Isaac saiu do Codex). */
public class MortuorumCreaturesGameTest {
    /** A dentada do Rastejador da Noite apodrece quem a leva. */
    @GameTest
    public void theNightCrawlerBiteWithers(GameTestHelper helper) {
        NightCrawlerEntity bicho = helper.spawn(MortuorumEntities.NIGHT_CRAWLER, new BlockPos(2, 2, 2));
        if (Math.abs(bicho.getAttributeValue(Attributes.MAX_HEALTH) - 35.0) > 0.001) {
            helper.fail("ele tem trinta e cinco de vida");
        }
        var alvo = helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(2, 2, 3));
        bicho.doHurtTarget(helper.getLevel(), alvo);
        if (!alvo.hasEffect(net.minecraft.world.effect.MobEffects.WITHER)) {
            helper.fail("quem leva a dentada devia ficar a definhar");
        }
        bicho.discard();
        alvo.discard();
        helper.succeed();
    }

    /** O clique roda os três feitios do ursinho, e o terceiro volta ao primeiro. */
    @GameTest
    public void theTeddyCyclesItsThreeStates(GameTestHelper helper) {
        TeddyEntity ursinho = helper.spawn(MortuorumEntities.TEDDY, new BlockPos(2, 2, 2));
        var dono = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        if (ursinho.state() != TeddyEntity.State.WALKING) helper.fail("ele começa andando");
        ursinho.mobInteract(dono, net.minecraft.world.InteractionHand.MAIN_HAND);
        if (ursinho.state() != TeddyEntity.State.DEFENDING) helper.fail("o primeiro clique põe-no de guarda");
        ursinho.mobInteract(dono, net.minecraft.world.InteractionHand.MAIN_HAND);
        if (ursinho.state() != TeddyEntity.State.SITTING) helper.fail("o segundo o senta");
        if (!ursinho.isOrderedToSit()) helper.fail("e sentado ele fica mesmo sentado");
        ursinho.mobInteract(dono, net.minecraft.world.InteractionHand.MAIN_HAND);
        if (ursinho.state() != TeddyEntity.State.WALKING) helper.fail("e o terceiro põe-no a andar outra vez");
        ursinho.discard();
        helper.succeed();
    }

    /** O Isaac saiu do Codex: nenhuma das quatro formas, nem as lágrimas, nem a cabeça dele estão registradas. */
    @GameTest
    public void isaacIsGone(GameTestHelper helper) {
        for (String nome : new String[]{"isaac_normal", "isaac_blood", "isaac_body", "isaac_head", "tear", "tear_blood"}) {
            if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(net.thaumcraft.Thaumcraft.id(nome)))
                helper.fail("ainda há a criatura " + nome);
        }
        if (net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.thaumcraft.Thaumcraft.id("isaacs_head")))
            helper.fail("ainda há a Cabeça de Isaac");
        if (net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.containsKey(net.thaumcraft.Thaumcraft.id("tear")))
            helper.fail("ainda há o som da lágrima");
        helper.succeed();
    }

    /** A tabela dos órgãos que caem de quem morre é a do original: sete em cem, e quatro delas de músculo. */
    @GameTest
    public void theOrganDropTableMatches(GameTestHelper helper) {
        int quantos = 0;
        int músculo = 0;
        for (int sorte = 0; sorte < 100; sorte++) {
            String órgão = MortuorumEvents.organOf(sorte);
            if (órgão == null) continue;
            quantos++;
            if (órgão.equals("muscle")) músculo++;
            if (!MortuorumItems.ORGANS.containsKey(órgão)) helper.fail("não há órgão chamado " + órgão);
        }
        if (quantos != 7) helper.fail("são sete em cem; achei " + quantos);
        if (músculo != 4) helper.fail("e quatro delas são músculo; achei " + músculo);
        helper.succeed();
    }

    /** O Coração de Alma chama um dos dois, e se gasta. */
    @GameTest
    public void theSoulHeartCallsOneOfTwo(GameTestHelper helper) {
        BlockPos chão = new BlockPos(2, 1, 2);
        helper.setBlock(chão, net.minecraft.world.level.block.Blocks.STONE);
        var quemChama = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack coração = new ItemStack(MortuorumItems.SOUL_HEART);
        var alvo = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(chão)),
                net.minecraft.core.Direction.UP, helper.absolutePos(chão), false);
        MortuorumItems.SOUL_HEART.useOn(new net.minecraft.world.item.context.UseOnContext(
                helper.getLevel(), quemChama, net.minecraft.world.InteractionHand.MAIN_HAND, coração, alvo));

        var nascidos = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(chão)).inflate(3.0),
                bicho -> bicho.getType() == MortuorumEntities.TEDDY
                        || bicho.getType() == MortuorumEntities.NIGHT_CRAWLER);
        if (nascidos.size() != 1) helper.fail("devia nascer um dos dois; achei " + nascidos.size());
        if (!coração.isEmpty()) helper.fail("e o coração devia gastar-se");
        for (var bicho : nascidos) bicho.discard();
        helper.succeed();
    }
}
