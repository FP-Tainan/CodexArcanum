package net.thaumcraft.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.boss.EnderGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.GuardianEntity;
import net.thaumcraft.arcana.boss.GuardianRelics;
import net.thaumcraft.arcana.boss.GuardianSummons;
import net.thaumcraft.arcana.boss.LifeGuardianEntity;

/** Os Guardiões da Vida e do Fim, o que os chama e as relíquias que eles largam. */
public class ArcanaGuardians4GameTest {
    private static final BlockPos MEIO = new BlockPos(4, 2, 4);

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo, BlockPos onde) {
        T bicho = helper.spawn(tipo, onde);
        bicho.setNoAi(true);
        return bicho;
    }

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo) {
        return quieto(helper, tipo, MEIO);
    }

    /** Um jogador de sobrevivência na lista do mundo, de pé no meio da prova. */
    private static ServerPlayer noMeio(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        quem.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        quem.setInvulnerableTime(0);
        quem.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO)));
        return quem;
    }

    /** Um golem parado, chamado como aliado da Vida, ao lado dela. */
    private static IronGolem aliado(GameTestHelper helper, LifeGuardianEntity vida, BlockPos onde) {
        ServerLevel level = helper.getLevel();
        IronGolem golem = EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.TRIGGERED);
        golem.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(onde)));
        golem.setNoAi(true);
        vida.addMinion(level, golem);
        return golem;
    }

    /** Vida, armadura e tamanho como no original. */
    @GameTest
    public void theyHaveTheOriginalAttributes(GameTestHelper helper) {
        LifeGuardianEntity vida = quieto(helper, ArcanaEntities.LIFE_GUARDIAN);
        EnderGuardianEntity fim = quieto(helper, ArcanaEntities.ENDER_GUARDIAN);
        if (vida.getAttributeValue(Attributes.MAX_HEALTH) != 200.0 || vida.getAttributeValue(Attributes.ARMOR) != 0.0)
            helper.fail("a Vida tem duzentos de vida e nenhuma armadura");
        if (fim.getAttributeValue(Attributes.MAX_HEALTH) != 490.0 || fim.getAttributeValue(Attributes.ARMOR) != 16.0)
            helper.fail("o Fim tem quatrocentos e noventa de vida e dezesseis de armadura");
        if (vida.getBbHeight() != 2.0f || fim.getBbHeight() != 3.0f || vida.getBbWidth() != 1.0f || fim.getBbWidth() != 1.0f)
            helper.fail("os tamanhos são os do original");
        helper.succeed();
    }

    /** Com aliados de pé, o golpe na Vida cai num deles, e todos se voltam contra quem bateu. */
    @GameTest
    public void theAlliesTakeTheBlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = noMeio(helper);
        LifeGuardianEntity vida = quieto(helper, ArcanaEntities.LIFE_GUARDIAN);
        IronGolem um = aliado(helper, vida, MEIO.east(2));
        IronGolem outro = aliado(helper, vida, MEIO.west(2));
        if (vida.minionCount() != 2) helper.fail("dois aliados, deu " + vida.minionCount());
        if (!um.hasEffect(ArcanaEffects.MAGIC_SHIELD) || !um.hasEffect(MobEffects.REGENERATION) || !um.hasEffect(MobEffects.SPEED))
            helper.fail("o aliado vem com escudo, regeneração e velocidade");
        if (um.hasEffect(ArcanaEffects.SHRINK)) helper.fail("com a Vida inteira, ninguém encolhe");
        // no mundo das provas o jogador não é alvo válido; quem bate aqui é outro golem
        IronGolem bateu = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.south(3));
        vida.hurtServer(level, level.damageSources().mobAttack(bateu), 6.0f);
        if (vida.getHealth() != vida.getMaxHealth()) helper.fail("a Vida não sente nada, ficou com " + vida.getHealth());
        if (um.getHealth() == um.getMaxHealth() && outro.getHealth() == outro.getMaxHealth()) helper.fail("um dos aliados leva o golpe");
        if (um.getTarget() != bateu || outro.getTarget() != bateu) helper.fail("e os dois se voltam contra quem bateu");
        um.discard();
        outro.discard();
        LifeGuardianEntity sozinha = quieto(helper, ArcanaEntities.LIFE_GUARDIAN, MEIO.north(2));
        sozinha.hurtServer(level, level.damageSources().playerAttack(quem), 6.0f);
        if (sozinha.getHealth() != sozinha.getMaxHealth() - 6.0f) helper.fail("sem aliados, ela se fere, ficou com " + sozinha.getHealth());
        helper.succeed();
    }

    /** O aliado que se afasta mais de trinta blocos cai; e, quando a Vida morre, os que sobram caem com ela. */
    @GameTest
    public void theAlliesDieOnTheLeashAndWithHer(GameTestHelper helper) {
        LifeGuardianEntity vida = quieto(helper, ArcanaEntities.LIFE_GUARDIAN);
        IronGolem longe = aliado(helper, vida, MEIO.east(2));
        IronGolem perto = aliado(helper, vida, MEIO.west(2));
        longe.snapTo(longe.getX(), longe.getY() + 31.0, longe.getZ());
        helper.runAfterDelay(3, () -> {
            if (longe.isAlive()) helper.fail("a mais de trinta blocos, o aliado cai");
            if (!perto.isAlive()) helper.fail("o de perto continua");
            if (vida.minionCount() != 1) helper.fail("sobra um aliado, deu " + vida.minionCount());
            vida.die(helper.getLevel().damageSources().generic());
            if (perto.isAlive()) helper.fail("com a Vida morta, o aliado cai junto");
            vida.discard();
            for (ItemEntity item : helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds())) item.discard();
            helper.succeed();
        });
    }

    /** Parada, ela ergue as mãos e, na batida dezesseis, chama três aliados; ferida pela metade, eles vêm pequenos. */
    @GameTest
    public void sheSummonsThreeAllies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        LifeGuardianEntity vida = quieto(helper, ArcanaEntities.LIFE_GUARDIAN);
        vida.setHealth(90.0f);
        var chama = new LifeGuardianEntity.SummonAllies(vida);
        if (!chama.canUse()) helper.fail("parada, ela chama");
        chama.start();
        for (int i = 0; i < 15; i++) chama.tick();
        if (vida.action() != GuardianAction.CASTING) helper.fail("de mãos erguidas");
        if (vida.minionCount() != 0) helper.fail("antes da batida dezesseis, ninguém");
        chama.tick();
        List<Mob> vieram = vida.minions(level);
        if (vieram.size() != 3) helper.fail("vêm três, vieram " + vieram.size());
        for (Mob lacaio : vieram) {
            if (lacaio.distanceToSqr(vida) > 2.1) helper.fail("a até um bloco dela");
            if (!lacaio.hasEffect(ArcanaEffects.SHRINK)) helper.fail("com ela ferida pela metade, encolhidos");
            if (!lacaio.hasEffect(MobEffects.STRENGTH)) helper.fail("e fortes");
        }
        for (int i = 0; i < 7; i++) chama.tick();
        if (chama.canContinueToUse()) helper.fail("a ação dura vinte e três batidas");
        chama.stop();
        if (vida.action() != GuardianAction.IDLE) helper.fail("e ela baixa as mãos");
        if (chama.canUse()) helper.fail("e descansa antes de chamar de novo");
        vieram.forEach(Mob::discard);
        helper.succeed();
    }

    /** O Fim não sente o mesmo golpe do jogador duas vezes, e do sexto em diante até se cura; magia o fere em dobro. */
    @GameTest
    public void theEnderLearnsTheBlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = noMeio(helper);
        EnderGuardianEntity fim = quieto(helper, ArcanaEntities.ENDER_GUARDIAN, MEIO.east(2));
        fim.hurtServer(level, level.damageSources().playerAttack(quem), 5.0f);
        float depois = fim.getHealth();
        if (depois >= fim.getMaxHealth()) helper.fail("o primeiro golpe fere");
        for (int i = 0; i < 4; i++) {
            fim.damageCooldownTime = 0;
            fim.setInvulnerableTime(0);
            fim.hurtServer(level, level.damageSources().playerAttack(quem), 5.0f);
        }
        if (fim.getHealth() != depois) helper.fail("o mesmo golpe, de novo, não fere: " + fim.getHealth() + " depois de " + depois);
        fim.damageCooldownTime = 0;
        fim.setInvulnerableTime(0);
        fim.hurtServer(level, level.damageSources().playerAttack(quem), 8.0f);
        if (Math.abs(fim.getHealth() - (depois + 2.0f)) > 0.01f) helper.fail("o sexto igual o cura um quarto: " + fim.getHealth());
        // outro tipo de golpe volta a ferir, e magia fere em dobro: dois pontos viram quatro, menos a armadura
        EnderGuardianEntity outro = quieto(helper, ArcanaEntities.ENDER_GUARDIAN, MEIO.west(2));
        EnderGuardianEntity mágico = quieto(helper, ArcanaEntities.ENDER_GUARDIAN, MEIO.north(2));
        outro.hurtServer(level, level.damageSources().mobAttack(quieto(helper, EntityTypes.IRON_GOLEM, MEIO.south(3))), 2.0f);
        mágico.hurtServer(level, level.damageSources().indirectMagic(quem, quem), 2.0f);
        float comum = outro.getMaxHealth() - outro.getHealth();
        float magia = mágico.getMaxHealth() - mágico.getHealth();
        if (magia < 3.9f) helper.fail("magia fere em dobro e passa pela armadura: " + magia + " contra " + comum);
        helper.succeed();
    }

    /** Um enderman que bate no Fim morre e o cura; cair do mundo o leva de volta para onde nasceu. */
    @GameTest
    public void theEnderEatsEndermenAndComesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EnderGuardianEntity fim = quieto(helper, ArcanaEntities.ENDER_GUARDIAN);
        helper.runAfterDelay(2, () -> {
            Vec3 nasceu = fim.spawnPoint();
            if (nasceu == null) helper.fail("ele guarda onde nasceu");
            fim.setHealth(400.0f);
            var enderman = quieto(helper, EntityTypes.ENDERMAN, MEIO.east(2));
            fim.hurtServer(level, level.damageSources().mobAttack(enderman), 5.0f);
            if (enderman.isAlive()) helper.fail("o enderman morre");
            if (fim.getHealth() != 410.0f) helper.fail("e o Fim se cura dez, ficou com " + fim.getHealth());
            fim.setTarget(quieto(helper, EntityTypes.IRON_GOLEM, MEIO.west(2)));
            fim.setAction(GuardianAction.STRIKE);
            fim.teleportTo(nasceu.x, nasceu.y + 3.0, nasceu.z);
            fim.hurtServer(level, level.damageSources().fellOutOfWorld(), 4.0f);
            if (fim.position().distanceToSqr(nasceu) > 0.01) helper.fail("caindo do mundo, ele volta para onde nasceu");
            if (fim.getTarget() != null || fim.action() != GuardianAction.IDLE) helper.fail("e esquece a luta");
            if (fim.getHealth() != 410.0f) helper.fail("sem se ferir");
            helper.succeed();
        });
    }

    /** Ele se protege quando apanhou há pouco; protegido, tem Escudo Mágico sem ninguém pôr. */
    @GameTest(maxTicks = 100)
    public void theEnderShieldsAfterABlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EnderGuardianEntity fim = quieto(helper, ArcanaEntities.ENDER_GUARDIAN);
        fim.setTarget(quieto(helper, EntityTypes.IRON_GOLEM, MEIO.east(3)));
        var protege = new EnderGuardianEntity.Protect(fim);
        helper.runAfterDelay(45, () -> {
            if (protege.canUse()) helper.fail("sem apanhar, ele não se protege");
            fim.hurtServer(level, level.damageSources().generic(), 2.0f);
            if (!protege.canUse()) helper.fail("depois de um golpe, ele se protege");
            protege.start();
            if (fim.action() != GuardianAction.SHIELD_BASH || !fim.hasEffect(ArcanaEffects.MAGIC_SHIELD))
                helper.fail("protegido, com Escudo Mágico");
            if (fim.shouldFlapWings()) helper.fail("e as asas fechadas");
            fim.igniteForSeconds(5.0f);
            protege.stop();
            if (fim.isOnFire()) helper.fail("no fim, o fogo se apaga");
            if (fim.action() != GuardianAction.IDLE || fim.hasEffect(ArcanaEffects.MAGIC_SHIELD)) helper.fail("e o escudo sai");
            helper.succeed();
        });
    }

    /** Com o alvo perto, na sétima batida a onda do Fim fere e empurra. */
    @GameTest(maxTicks = 120)
    public void theEnderwaveHitsAhead(GameTestHelper helper) {
        EnderGuardianEntity fim = quieto(helper, ArcanaEntities.ENDER_GUARDIAN);
        IronGolem alvo = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.east(2));
        fim.setTarget(alvo);
        var onda = new EnderGuardianEntity.Enderwave(fim);
        helper.runAfterDelay(45, () -> {
            if (!onda.canUse()) helper.fail("com o alvo a dois blocos, a onda sai");
            onda.start();
            for (int i = 0; i < 8; i++) {
                fim.tick();
                onda.tick();
            }
            onda.stop();
        });
        // a onda é uma coisa que anda: dá tempo a ela de chegar
        helper.runAfterDelay(75, () -> {
            if (alvo.getLastHurtByMob() != fim) helper.fail("a onda pega o alvo");
            helper.succeed();
        });
    }

    /** O círculo da Vida: giz no quadrado de cinco, as quatro velas a três blocos e a criança morta dentro. */
    @GameTest
    public void theChalkCircleCallsTheLifeGuardian(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos meio = helper.absolutePos(MEIO);
        for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.STONE);
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (Math.abs(i) == 2 || Math.abs(j) == 2) helper.setBlock(MEIO.offset(i, 0, j), ArcanaBlocks.WIZARD_CHALK);
            }
        }
        if (GuardianSummons.chalkCircle(level, meio)) helper.fail("sem as velas, não");
        for (BlockPos vela : new BlockPos[]{MEIO.west(3), MEIO.east(3), MEIO.north(3), MEIO.south(3)}) {
            helper.setBlock(vela, ArcanaBlocks.WARDING_CANDLE);
        }
        if (!GuardianSummons.chalkCircle(level, meio)) helper.fail("o círculo está montado");
        // a criança caiu ao lado do giz: o meio é achado do mesmo jeito
        GuardianSummons.lifeRite(level, meio.offset(1, 0, 1));
        List<GuardianEntity> veio = GuardianSummons.takeQueued(level, helper.getBounds());
        if (veio.size() != 1 || !(veio.get(0) instanceof LifeGuardianEntity vida)) {
            helper.fail("vem o Guardião da Vida, veio " + veio);
            return;
        }
        if (vida.position().distanceToSqr(Vec3.atBottomCenterOf(meio)) > 0.01) helper.fail("no meio do círculo, deu " + vida.position());
        helper.setBlock(MEIO.south(3), Blocks.AIR);
        GuardianSummons.lifeRite(level, meio);
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("faltando uma vela, nada vem");
        // e, fora da lua cheia de noite, a criança morta não chama ninguém
        long hora = level.getOverworldClockTime() % 24000L;
        if (hora < 12500L || hora > 23500L || !net.thaumcraft.occulta.wolf.Moon.cheia(level)) {
            helper.setBlock(MEIO.south(3), ArcanaBlocks.WARDING_CANDLE);
            var criança = quieto(helper, EntityTypes.VILLAGER, MEIO);
            criança.setBaby(true);
            GuardianSummons.onVillagerChildKilled(level, criança);
            if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("fora da lua cheia, nada vem");
            criança.discard();
        }
        helper.succeed();
    }

    /** O altar do Fim: Aurem Negro sobre carvão, quatro fogos, o olho e a essência do Fim, e só no Fim. */
    @GameTest(maxTicks = 200)
    public void theEnderGuardianComesInTheEnd(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerLevel fim = level.getServer().getLevel(Level.END);
        BlockPos lá = new BlockPos(helper.absolutePos(MEIO).getX(), 200, helper.absolutePos(MEIO).getZ());
        int cx = lá.getX() >> 4, cz = lá.getZ() >> 4;
        fim.setChunkForced(cx, cz, true);
        boolean[] feito = {false};
        helper.onEachTick(() -> {
            if (feito[0] || !fim.isPositionEntityTicking(lá)) return;
            feito[0] = true;
            List<GuardianEntity> veio;
            AABB caixa = new AABB(lá).inflate(3.0);
            try {
                for (int i = -2; i <= 2; i++) {
                    for (int j = -2; j <= 2; j++) {
                        for (int k = -1; k <= 2; k++) fim.setBlock(lá.offset(i, k, j), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) fim.setBlock(lá.offset(i, -1, j), Blocks.COAL_BLOCK.defaultBlockState(), 2);
                for (BlockPos fogo : new BlockPos[]{lá.west(2), lá.east(2), lá.north(2), lá.south(2)}) {
                    fim.setBlock(fogo.below(), Blocks.NETHERRACK.defaultBlockState(), 2);
                    fim.setBlock(fogo, Blocks.FIRE.defaultBlockState(), 2);
                }
                if (GuardianSummons.enderAltar(fim, lá)) helper.fail("sem o Aurem, não é altar");
                fim.setBlock(lá, ArcanaBlocks.BLACK_AUREM.defaultBlockState(), 2);
                if (!GuardianSummons.enderAltar(fim, lá)) helper.fail("o altar do Fim está montado");
                ItemEntity olho = joga(fim, lá, new ItemStack(Items.ENDER_EYE));
                GuardianSummons.onItemInRing(fim, lá, ArcanaBlocks.GOLD_INLAY);
                if (!GuardianSummons.takeQueued(fim, caixa).isEmpty()) helper.fail("só o olho, nada vem");
                ItemEntity essência = joga(fim, lá, new ItemStack(ArcanaItems.ESSENCES.get("ender_essence")));
                GuardianSummons.onItemInRing(fim, lá, ArcanaBlocks.GOLD_INLAY);
                veio = GuardianSummons.takeQueued(fim, caixa);
                if (!olho.isRemoved() || !essência.isRemoved()) helper.fail("a oferenda some");
                if (fim.getBlockState(lá.east(2)).is(Blocks.FIRE) || fim.getBlockState(lá).is(ArcanaBlocks.BLACK_AUREM))
                    helper.fail("os fogos e o Aurem se apagam");
            } finally {
                for (var coisa : fim.getEntitiesOfClass(ItemEntity.class, caixa)) coisa.discard();
                for (int i = -2; i <= 2; i++) {
                    for (int j = -2; j <= 2; j++) {
                        for (int k = -1; k <= 2; k++) fim.setBlock(lá.offset(i, k, j), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                fim.setChunkForced(cx, cz, false);
            }
            if (veio.size() != 1 || !(veio.get(0) instanceof EnderGuardianEntity)) helper.fail("no Fim, vem o Guardião do Fim, veio " + veio);
            // fora do Fim, o mesmo altar não chama nada
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.COAL_BLOCK);
            for (BlockPos fogo : new BlockPos[]{MEIO.west(2), MEIO.east(2), MEIO.north(2), MEIO.south(2)}) {
                helper.setBlock(fogo.below(), Blocks.NETHERRACK);
                helper.setBlock(fogo, Blocks.FIRE);
            }
            helper.setBlock(MEIO, ArcanaBlocks.BLACK_AUREM);
            BlockPos aqui = helper.absolutePos(MEIO);
            joga(level, aqui, new ItemStack(Items.ENDER_EYE));
            joga(level, aqui, new ItemStack(ArcanaItems.ESSENCES.get("ender_essence")));
            GuardianSummons.onItemInRing(level, aqui, ArcanaBlocks.GOLD_INLAY);
            if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("fora do Fim, nada vem");
            for (BlockPos fogo : new BlockPos[]{MEIO.west(2), MEIO.east(2), MEIO.north(2), MEIO.south(2)}) helper.setBlock(fogo, Blocks.AIR);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, helper.getBounds())) item.discard();
            helper.succeed();
        });
    }

    private static ItemEntity joga(ServerLevel level, BlockPos onde, ItemStack coisa) {
        ItemEntity item = new ItemEntity(level, onde.getX() + 0.5, onde.getY() + 0.05, onde.getZ() + 0.5, coisa, 0.0, 0.0, 0.0);
        item.setNoGravity(true);
        level.addFreshEntity(item);
        return item;
    }

    /** A Guarda da Vida na barra dá um ponto de absorção a cada oitenta batidas, até vinte; fora dela, o teto fecha. */
    @GameTest
    public void theLifeWardGivesAbsorption(GameTestHelper helper) {
        ServerPlayer quem = noMeio(helper);
        quem.getInventory().setItem(3, new ItemStack(ArcanaItems.LIFE_WARD));
        quem.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ArcanaItems.LIFE_WARD));
        quem.tickCount = 79;
        GuardianRelics.tick(quem);
        if (quem.getAttributeValue(Attributes.MAX_ABSORPTION) < GuardianRelics.WARD_MAX) helper.fail("com a Guarda, o teto abre até vinte");
        if (quem.getAbsorptionAmount() != 0.0f) helper.fail("fora da batida oitenta, nada");
        quem.tickCount = 80;
        GuardianRelics.tick(quem);
        if (quem.getAbsorptionAmount() != 2.0f) helper.fail("duas Guardas, dois pontos, deu " + quem.getAbsorptionAmount());
        quem.setAbsorptionAmount(19.5f);
        quem.tickCount = 160;
        GuardianRelics.tick(quem);
        if (quem.getAbsorptionAmount() > 20.5f) helper.fail("não passa muito de vinte, deu " + quem.getAbsorptionAmount());
        quem.getInventory().setItem(3, ItemStack.EMPTY);
        quem.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        GuardianRelics.tick(quem);
        if (quem.getAttributeValue(Attributes.MAX_ABSORPTION) >= GuardianRelics.WARD_MAX) helper.fail("sem a Guarda, o teto fecha");
        if (quem.getAbsorptionAmount() != 0.0f) helper.fail("e a absorção vai embora, ficou " + quem.getAbsorptionAmount());
        helper.succeed();
    }

    /** As Botas do Fim: agachar vira a gravidade, e agachar de novo a desvira; sem as botas, tudo volta. */
    @GameTest
    public void theEnderBootsTurnTheWorld(GameTestHelper helper) {
        ServerPlayer quem = noMeio(helper);
        quem.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArcanaItems.ENDER_BOOTS));
        float olhos = quem.getEyeHeight();
        quem.setShiftKeyDown(true);
        GuardianRelics.tick(quem);
        if (!GuardianRelics.flipped(quem)) helper.fail("agachado com as botas, o mundo vira");
        if (quem.getAttributeValue(Attributes.GRAVITY) >= 0.0) helper.fail("a gravidade puxa para cima");
        GuardianRelics.tick(quem);
        if (!GuardianRelics.flipped(quem)) helper.fail("segurar o agachar não desvira");
        quem.setShiftKeyDown(false);
        GuardianRelics.tick(quem);
        quem.refreshDimensions();
        if (Math.abs(quem.getEyeHeight() - (quem.getBbHeight() - olhos)) > 0.01f)
            helper.fail("de ponta-cabeça, os olhos descem: " + quem.getEyeHeight());
        quem.setShiftKeyDown(true);
        GuardianRelics.tick(quem);
        if (GuardianRelics.flipped(quem)) helper.fail("agachar de novo desvira");
        quem.setShiftKeyDown(false);
        GuardianRelics.tick(quem);
        quem.setShiftKeyDown(true);
        GuardianRelics.tick(quem);
        quem.setShiftKeyDown(false);
        if (!GuardianRelics.flipped(quem)) helper.fail("e vira outra vez");
        quem.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        GuardianRelics.tick(quem);
        if (GuardianRelics.flipped(quem)) helper.fail("sem as botas, o mundo desvira");
        if (quem.getAttributeValue(Attributes.GRAVITY) <= 0.0) helper.fail("e a gravidade volta");
        var vestir = new ItemStack(ArcanaItems.ENDER_BOOTS).get(DataComponents.EQUIPPABLE);
        if (vestir == null || vestir.slot() != EquipmentSlot.FEET) helper.fail("as botas vão nos pés");
        helper.succeed();
    }

    private static List<ItemStack> larga(ServerLevel level, LivingEntity bicho, ServerPlayer quem) {
        var fonte = quem == null ? level.damageSources().generic() : level.damageSources().playerAttack(quem);
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, bicho)
                .withParameter(LootContextParams.ORIGIN, bicho.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, fonte)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, quem)
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, quem)
                .withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, quem)
                .create(LootContextParamSets.ENTITY);
        var tabela = level.getServer().reloadableRegistries().getLootTable(bicho.getType().getDefaultLootTable().orElseThrow());
        return tabela.getRandomItems(params);
    }

    /** O orbe verde da Vida e o vermelho do Fim; as relíquias só saem com jogador. */
    @GameTest
    public void theyDropTheirRelics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        record Caso(EntityType<? extends Mob> tipo, net.thaumcraft.arcana.SkillTree.Point orbe, String essência,
                    net.minecraft.world.item.Item relíquia) {
        }
        for (Caso c : List.of(
                new Caso(ArcanaEntities.LIFE_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.GREEN, "life_essence", ArcanaItems.LIFE_WARD),
                new Caso(ArcanaEntities.ENDER_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.RED, "ender_essence", ArcanaItems.ENDER_BOOTS))) {
            Mob bicho = quieto(helper, c.tipo());
            var orbe = ArcanaItems.INFINITY_ORBS.get(c.orbe());
            int orbes = 0, relíquias = 0, essências = 0;
            for (int i = 0; i < 100; i++) {
                for (ItemStack d : larga(level, bicho, quem)) {
                    if (d.is(orbe)) orbes++;
                    if (d.is(ArcanaItems.ESSENCES.get(c.essência()))) essências += d.getCount();
                    if (d.is(c.relíquia())) {
                        relíquias++;
                        if (!Imbuements.soulbound(d)) helper.fail("a relíquia vem com Alma Presa");
                    }
                }
            }
            if (orbes != 100) helper.fail("morto por jogador, sempre o orbe de " + c.tipo());
            if (relíquias < 10 || relíquias > 55) helper.fail(c.relíquia() + " sai três vezes em dez, deu " + relíquias);
            if (essências == 0) helper.fail("faltam as essências de " + c.tipo());
            int semJogador = 0;
            for (int i = 0; i < 100; i++) {
                for (ItemStack d : larga(level, bicho, null)) if (d.is(c.relíquia())) semJogador++;
            }
            if (semJogador != 0) helper.fail(c.relíquia() + " só sai com jogador");
        }
        helper.succeed();
    }

    /** A aba do Arcana mostra os ovos novos e as relíquias com Alma Presa. */
    @GameTest
    public void theTabShowsTheNewGuardians(GameTestHelper helper) {
        var aba = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.thaumcraft.Thaumcraft.id("arcana"));
        aba.buildContents(new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess()));
        var tudo = aba.getDisplayItems();
        for (String ovo : List.of("life_guardian_spawn_egg", "ender_guardian_spawn_egg")) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.thaumcraft.Thaumcraft.id(ovo));
            if (tudo.stream().noneMatch(c -> c.is(item))) helper.fail("falta o " + ovo);
        }
        for (var relíquia : List.of(ArcanaItems.LIFE_WARD, ArcanaItems.ENDER_BOOTS)) {
            if (tudo.stream().noneMatch(c -> c.is(relíquia) && Imbuements.soulbound(c))) helper.fail("falta " + relíquia + " com Alma Presa");
        }
        helper.succeed();
    }
}
