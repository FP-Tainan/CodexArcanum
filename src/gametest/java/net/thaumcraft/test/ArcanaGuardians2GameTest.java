package net.thaumcraft.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.GuardianEntity;
import net.thaumcraft.arcana.boss.GuardianSummons;
import net.thaumcraft.arcana.boss.LightningCharmItem;
import net.thaumcraft.arcana.boss.LightningGuardianEntity;
import net.thaumcraft.arcana.boss.NatureGuardianEntity;
import net.thaumcraft.arcana.boss.ThrownRelicEntity;
import net.thaumcraft.arcana.boss.WinterGuardianEntity;

/** Os Guardiões da Natureza, do Inverno e do Raio, o que os chama e as relíquias que eles largam. */
public class ArcanaGuardians2GameTest {
    private static final BlockPos MEIO = new BlockPos(4, 2, 4);

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo, BlockPos onde) {
        T bicho = helper.spawn(tipo, onde);
        bicho.setNoAi(true);
        return bicho;
    }

    /** Um jogador de sobrevivência, fora da lista de jogadores, de pé no meio da prova. */
    private static ServerPlayer sobrevivente(GameTestHelper helper) {
        ServerPlayer quem = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        quem.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO)));
        return quem;
    }

    /** O jogador de mentira nasce no ponto de nascer do mundo: aqui ele vem para o meio da prova. */
    private static ServerPlayer noMeio(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO)));
        return quem;
    }

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo) {
        return quieto(helper, tipo, MEIO);
    }

    /** Vida e armadura como no original. */
    @GameTest
    public void theyHaveTheOriginalAttributes(GameTestHelper helper) {
        NatureGuardianEntity natureza = quieto(helper, ArcanaEntities.NATURE_GUARDIAN);
        WinterGuardianEntity inverno = quieto(helper, ArcanaEntities.WINTER_GUARDIAN);
        LightningGuardianEntity raio = quieto(helper, ArcanaEntities.LIGHTNING_GUARDIAN);
        if (natureza.getAttributeValue(Attributes.MAX_HEALTH) != 500.0 || natureza.getAttributeValue(Attributes.ARMOR) != 20.0)
            helper.fail("a Natureza tem quinhentos de vida e vinte de armadura");
        if (inverno.getAttributeValue(Attributes.MAX_HEALTH) != 290.0 || inverno.getAttributeValue(Attributes.ARMOR) != 23.0)
            helper.fail("o Inverno tem duzentos e noventa de vida e vinte e três de armadura");
        if (raio.getAttributeValue(Attributes.MAX_HEALTH) != 250.0 || raio.getAttributeValue(Attributes.ARMOR) != 18.0)
            helper.fail("o Raio tem duzentos e cinquenta de vida e dezoito de armadura");
        if (natureza.getBbHeight() != 4.75f || inverno.getBbHeight() != 3.25f || raio.getEyeHeight() != 2.0f)
            helper.fail("os tamanhos são os do original");
        helper.succeed();
    }

    /** A Natureza leva o dobro do fogo e uma vez e meia do gelo; o Inverno não leva gelo; o Raio se cura no raio. */
    @GameTest
    public void theDamageIsShaped(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        NatureGuardianEntity fogo = quieto(helper, ArcanaEntities.NATURE_GUARDIAN);
        fogo.hurtServer(level, ArcanaDamage.fire(level, quem), 3.0f);
        if (fogo.getHealth() != 494.0f) helper.fail("três de fogo viram seis na Natureza, ficou com " + fogo.getHealth());
        NatureGuardianEntity gelo = quieto(helper, ArcanaEntities.NATURE_GUARDIAN);
        gelo.hurtServer(level, ArcanaDamage.frost(level, quem), 4.0f);
        if (gelo.getHealth() != 494.0f) helper.fail("quatro de gelo viram seis na Natureza, ficou com " + gelo.getHealth());
        WinterGuardianEntity frio = quieto(helper, ArcanaEntities.WINTER_GUARDIAN);
        frio.hurtServer(level, ArcanaDamage.frost(level, quem), 5.0f);
        if (frio.getHealth() != 290.0f) helper.fail("o gelo não fere o Inverno");
        WinterGuardianEntity quente = quieto(helper, ArcanaEntities.WINTER_GUARDIAN);
        quente.hurtServer(level, ArcanaDamage.fire(level, quem), 2.0f);
        if (quente.getHealth() != 286.0f) helper.fail("dois de fogo viram quatro no Inverno, ficou com " + quente.getHealth());
        LightningGuardianEntity mágico = quieto(helper, ArcanaEntities.LIGHTNING_GUARDIAN);
        mágico.hurtServer(level, level.damageSources().magic(), 3.0f);
        if (mágico.getHealth() != 244.0f) helper.fail("três de magia viram seis no Raio, ficou com " + mágico.getHealth());
        mágico.hurtServer(level, ArcanaDamage.lightning(level, quem), 4.0f);
        if (mágico.getHealth() != 248.0f) helper.fail("o raio cura o Raio, ficou com " + mágico.getHealth());
        LightningGuardianEntity afoga = quieto(helper, ArcanaEntities.LIGHTNING_GUARDIAN);
        afoga.hurtServer(level, level.damageSources().drown(), 1.0f);
        if (afoga.getHealth() != 246.0f) helper.fail("um de afogamento vira quatro no Raio, ficou com " + afoga.getHealth());
        helper.succeed();
    }

    /** Sem a foice, a Natureza não golpeia, não gira e não atira; empurrar com o escudo ela pode. */
    @GameTest
    public void withoutTheSickleSomeActionsWait(GameTestHelper helper) {
        NatureGuardianEntity natureza = quieto(helper, ArcanaEntities.NATURE_GUARDIAN);
        if (!natureza.hasSickle() || !natureza.isActionValid(GuardianAction.STRIKE)) helper.fail("ela nasce com a foice");
        natureza.setHasSickle(false);
        for (GuardianAction ação : List.of(GuardianAction.STRIKE, GuardianAction.SPINNING, GuardianAction.THROWING_SICKLE)) {
            if (natureza.isActionValid(ação)) helper.fail("sem a foice, nada de " + ação);
        }
        if (!natureza.isActionValid(GuardianAction.SHIELD_BASH)) helper.fail("o escudo não precisa da foice");
        helper.succeed();
    }

    /** A foice voa, fere cada criatura uma vez com doze de espinho e volta para a mão do Guardião. */
    @GameTest(maxTicks = 200)
    public void theSickleFliesAndComesBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        NatureGuardianEntity natureza = quieto(helper, ArcanaEntities.NATURE_GUARDIAN, new BlockPos(1, 2, 1));
        IronGolem alvo = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.offset(2, 0, 2));
        ThrownRelicEntity foice = ThrownRelicEntity.sickle(level, natureza, 0.3);
        foice.setPos(alvo.getX(), alvo.getY() + 1.0, alvo.getZ() - 2.2);
        // devagar, para ela não sair da área da prova: num pedaço de mundo parado ela não anda e nunca volta
        foice.setDeltaMovement(0.0, 0.0, 0.15);
        level.addFreshEntity(foice);
        helper.runAfterDelay(25, () -> {
            if (natureza.hasSickle()) helper.fail("com a foice no ar, a mão fica vazia");
            if (alvo.getHealth() != 88.0f) helper.fail("doze de espinho no golem, uma vez só, ficou com " + alvo.getHealth());
        });
        helper.succeedWhen(() -> {
            if (!foice.isRemoved() || !natureza.hasSickle()) helper.fail("a foice ainda não voltou");
        });
    }

    /** O jogador atira a Foice com duzentos e cinquenta de mana; sem mana, ela fica na mão. */
    @GameTest
    public void thePlayerThrowsTheScythe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = sobrevivente(helper);
        ItemStack foice = ArcanaItems.soulbound(ArcanaItems.NATURE_GUARDIAN_SCYTHE, level.registryAccess());
        quem.setItemInHand(InteractionHand.MAIN_HAND, foice);
        Mana.set(quem, Mana.of(quem).withLevel(50).withMana(100.0f));
        if (foice.getItem().use(level, quem, InteractionHand.MAIN_HAND) != InteractionResult.FAIL) helper.fail("sem mana, não atira");
        if (quem.getMainHandItem().isEmpty()) helper.fail("e a foice fica na mão");
        Mana.set(quem, Mana.of(quem).withLevel(50).withMana(400.0f));
        foice.getItem().use(level, quem, InteractionHand.MAIN_HAND);
        if (!quem.getMainHandItem().isEmpty()) helper.fail("atirada, a mão fica vazia");
        if (Mana.of(quem).mana() != 150.0f) helper.fail("custa duzentos e cinquenta de mana, sobrou " + Mana.of(quem).mana());
        List<ThrownRelicEntity> voando = level.getEntitiesOfClass(ThrownRelicEntity.class, quem.getBoundingBox().inflate(4.0));
        if (voando.size() != 1 || voando.get(0).isArm()) helper.fail("a foice sai voando");
        voando.forEach(ThrownRelicEntity::discard);
        var ataque = foice.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, null);
        if (ataque == null || ataque.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND) != 8.0)
            helper.fail("a Foice dá sete de ataque a mais");
        helper.succeed();
    }

    /** A foice que volta ao jogador entra no inventário como saiu, com Alma Presa. */
    @GameTest(maxTicks = 200)
    public void theScytheReturnsToThePlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = noMeio(helper);
        // atira para o meio do pedaço de mundo em que se está: a foice vai uns sete blocos antes de voltar, e se
        // passasse para um pedaço vizinho sem bichos andando ela parava no ar e nunca voltava
        double cx = ((quem.getBlockX() >> 4) * 16 + 8) - quem.getX();
        double cz = ((quem.getBlockZ() >> 4) * 16 + 8) - quem.getZ();
        quem.setYRot((float) Math.toDegrees(Math.atan2(-cx, cz)));
        quem.setXRot(0.0f);
        ItemStack foice = ArcanaItems.soulbound(ArcanaItems.NATURE_GUARDIAN_SCYTHE, level.registryAccess());
        ThrownRelicEntity voa = ThrownRelicEntity.sickle(level, quem, 0.2).carrying(foice);
        level.addFreshEntity(voa);
        helper.succeedWhen(() -> {
            if (!voa.isRemoved()) helper.fail("a foice ainda está no ar");
            boolean voltou = false;
            for (ItemStack c : quem.getInventory()) voltou |= c.is(ArcanaItems.NATURE_GUARDIAN_SCYTHE) && Imbuements.soulbound(c);
            if (!voltou) helper.fail("a foice volta ao inventário com Alma Presa");
        });
    }

    /** O braço do Inverno agarra, fere três, congela e enfraquece, e volta trazendo a vítima. */
    @GameTest(maxTicks = 200)
    public void theWinterArmGrabsAndReturns(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WinterGuardianEntity inverno = quieto(helper, ArcanaEntities.WINTER_GUARDIAN, new BlockPos(1, 2, 1));
        IronGolem alvo = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.offset(3, 0, 3));
        ThrownRelicEntity braço = ThrownRelicEntity.arm(level, inverno, 0.3);
        braço.setPos(alvo.getX(), alvo.getY() + 1.0, alvo.getZ() - 2.2);
        braço.setDeltaMovement(0.0, 0.0, 0.5);
        level.addFreshEntity(braço);
        double longe = alvo.distanceToSqr(inverno);
        helper.runAfterDelay(6, () -> {
            if (inverno.hasLeftArm() || !inverno.hasRightArm()) helper.fail("sai o braço esquerdo");
            if (braço.held() != alvo) helper.fail("o braço agarra o golem");
            if (alvo.getHealth() != 97.0f) helper.fail("três de dano, ficou com " + alvo.getHealth());
            if (!alvo.hasEffect(ArcanaEffects.FROST_SLOW) || !alvo.hasEffect(MobEffects.WEAKNESS) || !alvo.hasEffect(MobEffects.MINING_FATIGUE))
                helper.fail("congela, enfraquece e cansa");
        });
        helper.succeedWhen(() -> {
            if (!braço.isRemoved() || !inverno.hasLeftArm()) helper.fail("o braço ainda não voltou");
            if (alvo.distanceToSqr(inverno) >= longe) helper.fail("o golem vem junto");
        });
    }

    /** De cinco em cinco segundos o Inverno congela quem está colado nele; na neve com chuva, ele se cura. */
    @GameTest(maxTicks = 150)
    public void theWinterAuraFreezesAndTheSnowHeals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        WinterGuardianEntity inverno = quieto(helper, ArcanaEntities.WINTER_GUARDIAN);
        Zombie colado = quieto(helper, EntityTypes.ZOMBIE, MEIO.east());
        inverno.setHealth(100.0f);
        BlockPos onde = helper.absolutePos(MEIO);
        Holder<Biome> antes = level.getBiome(onde);
        Holder<Biome> neve = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.SNOWY_PLAINS);
        var tempo = level.getWeatherData();
        boolean chovia = tempo.isRaining();
        float nível = level.getRainLevel(1.0f);
        float curou;
        try {
            tempo.setRaining(true);
            level.setRainLevel(1.0f);
            FillBiomeCommand.fill(level, onde.offset(-1, -1, -1), onde.offset(1, 3, 1), neve);
            inverno.tick();
            curou = inverno.getHealth();
        } finally {
            tempo.setRaining(chovia);
            level.setRainLevel(nível);
            FillBiomeCommand.fill(level, onde.offset(-1, -1, -1), onde.offset(1, 3, 1), antes);
        }
        if (Math.abs(curou - 100.1f) > 0.001f) helper.fail("na neve com chuva, cura um décimo por batida, ficou com " + curou);
        helper.succeedWhen(() -> {
            if (!colado.hasEffect(ArcanaEffects.FROST_SLOW) || !colado.hasEffect(MobEffects.MINING_FATIGUE))
                helper.fail("quem está colado congela e cansa");
        });
    }

    /** A Estática, ao fim, fere com oito de raio tudo a oito blocos, menos o próprio Guardião. */
    @GameTest
    public void theStaticHurtsAround(GameTestHelper helper) {
        LightningGuardianEntity raio = quieto(helper, ArcanaEntities.LIGHTNING_GUARDIAN);
        Zombie perto = quieto(helper, EntityTypes.ZOMBIE, MEIO.offset(3, 0, 0));
        raio.setTarget(perto);
        var estática = new LightningGuardianEntity.Static(raio);
        if (!estática.canUse()) helper.fail("com o alvo a oito blocos e à vista, a Estática começa");
        estática.start();
        if (raio.action() != GuardianAction.CHARGE) helper.fail("ele carrega");
        estática.stop();
        if (perto.getHealth() != 12.0f) helper.fail("oito de raio no zumbi, ficou com " + perto.getHealth());
        if (raio.getHealth() != raio.getMaxHealth()) helper.fail("o próprio Guardião não se fere");
        if (raio.action() != GuardianAction.IDLE) helper.fail("e volta a ficar parado");
        helper.succeed();
    }

    /** O Para-raios só com três quartos da vida: ergue o alvo seis blocos, segura-o e o castiga com raio. */
    @GameTest(maxTicks = 200)
    public void theLightningRodLiftsTheTarget(GameTestHelper helper) {
        LightningGuardianEntity raio = quieto(helper, ArcanaEntities.LIGHTNING_GUARDIAN);
        Zombie alvo = quieto(helper, EntityTypes.ZOMBIE, MEIO.offset(3, 0, 0));
        raio.setTarget(alvo);
        var vara = new LightningGuardianEntity.LightningRod(raio);
        if (vara.canUse()) helper.fail("com a vida cheia, nada de Para-raios");
        raio.setHealth(150.0f);
        if (!vara.canUse()) helper.fail("com três quartos da vida, o Para-raios começa");
        vara.start();
        double chão = alvo.getY();
        helper.onEachTick(() -> {
            if (raio.action() == GuardianAction.LONG_CASTING) vara.tick();
            int t = raio.ticksInAction();
            if (t == 120) {
                if (Math.abs(alvo.getY() - chão - 6.0) > 0.01) helper.fail("o alvo fica seis blocos acima, está a " + (alvo.getY() - chão));
                if (!alvo.isNoGravity()) helper.fail("lá em cima, sem gravidade");
                if (alvo.getHealth() >= 20.0f) helper.fail("e leva raio");
                vara.stop();
                if (alvo.isNoGravity()) helper.fail("ao parar, a gravidade volta");
                helper.succeed();
            }
        });
    }

    private static void matarDríade(GameTestHelper helper, ServerPlayer quem, BlockPos onde) {
        LivingEntity dríade = quieto(helper, ArcanaEntities.DRYAD, onde);
        dríade.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(quem), 1000.0f);
    }

    /** Cinco Dríades mortas por jogador, sem vinte segundos entre uma e outra, chamam o Guardião da Natureza. */
    @GameTest(maxTicks = 500)
    public void fiveDryadsCallTheNatureGuardian(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        for (int i = 0; i < 4; i++) matarDríade(helper, quem, MEIO.offset(i, 0, 0));
        LivingEntity outra = quieto(helper, ArcanaEntities.DRYAD, MEIO);
        outra.hurtServer(level, level.damageSources().generic(), 1000.0f);
        if (GuardianSummons.dryadsKilled(level) != 4) helper.fail("só conta quem um jogador matou: " + GuardianSummons.dryadsKilled(level));
        helper.runAfterDelay(401, () -> {
            matarDríade(helper, quem, MEIO);
            if (GuardianSummons.dryadsKilled(level) != 1) helper.fail("vinte segundos sem morte zeram a conta");
            for (int i = 0; i < 3; i++) matarDríade(helper, quem, MEIO);
            if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("quatro não bastam");
            BlockPos última = MEIO.offset(2, 0, 1);
            matarDríade(helper, quem, última);
            List<GuardianEntity> fila = GuardianSummons.takeQueued(level, helper.getBounds());
            if (fila.size() != 1 || !(fila.get(0) instanceof NatureGuardianEntity veio)) {
                helper.fail("na quinta, vem o Guardião da Natureza");
                return;
            }
            if (veio.distanceToSqr(helper.absoluteVec(Vec3.atBottomCenterOf(última))) > 0.01) helper.fail("onde caiu a última Dríade");
            if (GuardianSummons.dryadsKilled(level) != 0) helper.fail("e a conta zera");
            helper.succeed();
        });
    }

    private static BlockPos anel(GameTestHelper helper, Block incrustação) {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.STONE);
        }
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) helper.setBlock(MEIO.offset(i, 0, j), incrustação);
            }
        }
        return helper.absolutePos(MEIO.offset(-1, 0, -1));
    }

    /** A efígie de gelo consome três bonecos de neve e, no frio, chama o Guardião do Inverno. */
    @GameTest
    public void theIceEffigyCallsTheWinterGuardian(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos canto = anel(helper, ArcanaBlocks.GOLD_INLAY);
        if (level.getBlockState(canto).getValue(RailBlock.SHAPE) != RailShape.SOUTH_EAST) helper.fail("o canto do anel faz a curva para o sul e o leste");
        if (!level.getBlockTicks().hasScheduledTick(canto, ArcanaBlocks.GOLD_INLAY)) helper.fail("a incrustação olha de tempos em tempos");
        Block topázio = ArcanaBlocks.MATERIAL_BLOCKS.get("blue_topaz");
        helper.setBlock(MEIO, topázio);
        helper.setBlock(MEIO.above(), topázio);
        helper.setBlock(MEIO.above(2), Blocks.ICE);
        List<SnowGolem> bonecos = List.of(quieto(helper, EntityTypes.SNOW_GOLEM, MEIO.offset(3, 0, 0)),
                quieto(helper, EntityTypes.SNOW_GOLEM, MEIO.offset(0, 0, 3)), quieto(helper, EntityTypes.SNOW_GOLEM, MEIO.offset(-3, 0, 0)));
        BlockPos meio = helper.absolutePos(MEIO);
        Holder<Biome> antes = level.getBiome(meio);
        Holder<Biome> neve = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.SNOWY_PLAINS);
        List<GuardianEntity> quente, frio;
        try {
            for (int i = 0; i < 3; i++) GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.GOLD_INLAY);
            if (bonecos.stream().anyMatch(LivingEntity::isAlive)) helper.fail("a efígie consome os três bonecos");
            if (GuardianSummons.effigyCount(level, meio) != 3) helper.fail("e conta três");
            GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.GOLD_INLAY);
            quente = GuardianSummons.takeQueued(level, helper.getBounds());
            FillBiomeCommand.fill(level, meio.offset(-2, -2, -2), meio.offset(2, 4, 2), neve);
            GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.GOLD_INLAY);
            frio = GuardianSummons.takeQueued(level, helper.getBounds());
        } finally {
            FillBiomeCommand.fill(level, meio.offset(-2, -2, -2), meio.offset(2, 4, 2), antes);
        }
        if (!quente.isEmpty()) helper.fail("fora do frio, nada vem");
        if (frio.size() != 1 || !(frio.get(0) instanceof WinterGuardianEntity)) helper.fail("no frio, vem o Guardião do Inverno");
        helper.assertBlockPresent(Blocks.AIR, MEIO);
        helper.assertBlockPresent(Blocks.AIR, MEIO.above(2));
        helper.succeed();
    }

    /** A efígie de raio, na chuva, troveja três vezes e chama o Guardião do Raio. */
    @GameTest
    public void theLightningEffigyCallsTheLightningGuardian(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos canto = anel(helper, ArcanaBlocks.IRON_INLAY);
        helper.setBlock(MEIO, ArcanaBlocks.MANA_BATTERY);
        helper.setBlock(MEIO.above(), Blocks.IRON_BARS);
        helper.setBlock(MEIO.above(2), Blocks.IRON_BARS);
        BlockPos meio = helper.absolutePos(MEIO);
        var tempo = level.getWeatherData();
        boolean chovia = tempo.isRaining();
        float nível = level.getRainLevel(1.0f);
        int seco;
        List<GuardianEntity> veio;
        try {
            tempo.setRaining(false);
            level.setRainLevel(0.0f);
            GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.IRON_INLAY);
            seco = GuardianSummons.effigyCount(level, meio);
            tempo.setRaining(true);
            level.setRainLevel(1.0f);
            GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.IRON_INLAY);
            GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.IRON_INLAY);
            if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("duas vezes não bastam");
            GuardianSummons.checkEffigy(level, canto, ArcanaBlocks.IRON_INLAY);
            veio = GuardianSummons.takeQueued(level, helper.getBounds());
        } finally {
            tempo.setRaining(chovia);
            level.setRainLevel(nível);
        }
        if (seco != 0) helper.fail("sem chuva, a efígie de raio não conta");
        if (veio.size() != 1 || !(veio.get(0) instanceof LightningGuardianEntity)) helper.fail("na terceira, vem o Guardião do Raio");
        helper.assertBlockPresent(Blocks.AIR, MEIO);
        helper.succeed();
    }

    /** A Garra congela quem ela acerta; a Foice colhe as folhas em volta do bloco quebrado, cinco de mana cada. */
    @GameTest
    public void theRelicsWorkAsWeapons(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = sobrevivente(helper);
        Zombie alvo = quieto(helper, EntityTypes.ZOMBIE, MEIO);
        ItemStack garra = new ItemStack(ArcanaItems.WINTER_GUARDIAN_ARM);
        garra.getItem().hurtEnemy(garra, alvo, quem);
        if (!alvo.hasEffect(ArcanaEffects.FROST_SLOW)) helper.fail("a Garra congela");
        var ataque = garra.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (ataque == null || ataque.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND) != 7.0)
            helper.fail("a Garra dá seis de ataque a mais");
        for (int i = -1; i <= 1; i++) helper.setBlock(MEIO.offset(i, 3, 0), Blocks.OAK_LEAVES);
        Mana.set(quem, Mana.of(quem).withLevel(50).withMana(7.0f));
        ItemStack foice = new ItemStack(ArcanaItems.NATURE_GUARDIAN_SCYTHE);
        BlockPos quebrou = helper.absolutePos(MEIO.offset(0, 3, 0));
        foice.getItem().mineBlock(foice, level, Blocks.OAK_LEAVES.defaultBlockState(), quebrou, quem);
        int folhas = 0;
        for (int i = -1; i <= 1; i++) if (helper.getBlockState(MEIO.offset(i, 3, 0)).is(Blocks.OAK_LEAVES)) folhas++;
        if (folhas != 2) helper.fail("com sete de mana, só uma folha é colhida, ficaram " + folhas);
        if (Mana.of(quem).mana() != 2.0f) helper.fail("cinco de mana por folha, sobrou " + Mana.of(quem).mana());
        helper.succeed();
    }

    /** O Amuleto do Raio liga e desliga agachado e, ligado, puxa os itens soltos. */
    @GameTest
    public void theLightningCharmPullsItems(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = noMeio(helper);
        ItemStack amuleto = ArcanaItems.soulbound(ArcanaItems.LIGHTNING_CHARM, level.registryAccess());
        if (LightningCharmItem.isActive(amuleto)) helper.fail("começa desligado, sem brilho");
        quem.setItemInHand(InteractionHand.MAIN_HAND, amuleto);
        amuleto.getItem().use(level, quem, InteractionHand.MAIN_HAND);
        if (LightningCharmItem.isActive(amuleto)) helper.fail("de pé, o clique não liga");
        quem.setShiftKeyDown(true);
        amuleto.getItem().use(level, quem, InteractionHand.MAIN_HAND);
        if (!LightningCharmItem.isActive(amuleto)) helper.fail("agachado, liga");
        ItemEntity solto = new ItemEntity(level, quem.getX() + 6.0, quem.getY(), quem.getZ(), new ItemStack(net.minecraft.world.item.Items.STONE));
        solto.setNoGravity(true);
        level.addFreshEntity(solto);
        for (int i = 0; i < 10; i++) solto.tick();
        amuleto.getItem().inventoryTick(amuleto, level, quem, EquipmentSlot.MAINHAND);
        if (solto.getDeltaMovement().x >= 0.0) helper.fail("o item é puxado para quem leva o amuleto");
        solto.discard();
        quem.setShiftKeyDown(false);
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

    /** Os orbes vermelho, vermelho e verde; a Garra sai sem jogador; a Foice e o Amuleto, só com. */
    @GameTest
    public void theyDropTheirRelics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        record Caso(EntityType<? extends Mob> tipo, net.thaumcraft.arcana.SkillTree.Point orbe, String essência,
                    net.minecraft.world.item.Item relíquia, boolean exigeJogador) {
        }
        for (Caso c : List.of(
                new Caso(ArcanaEntities.NATURE_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.RED, "nature_essence", ArcanaItems.NATURE_GUARDIAN_SCYTHE, true),
                new Caso(ArcanaEntities.WINTER_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.RED, "ice_essence", ArcanaItems.WINTER_GUARDIAN_ARM, false),
                new Caso(ArcanaEntities.LIGHTNING_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.GREEN, "lightning_essence", ArcanaItems.LIGHTNING_CHARM, true))) {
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
            if (c.exigeJogador() && semJogador != 0) helper.fail(c.relíquia() + " só sai com jogador");
            if (!c.exigeJogador() && semJogador == 0) helper.fail(c.relíquia() + " não exige jogador");
            bicho.discard();
        }
        helper.succeed();
    }

    /** Os três ovos novos na aba. */
    @GameTest
    public void theTabShowsTheNewGuardians(GameTestHelper helper) {
        var aba = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.thaumcraft.Thaumcraft.id("arcana"));
        aba.buildContents(new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess()));
        var tudo = aba.getDisplayItems();
        for (String ovo : List.of("nature_guardian_spawn_egg", "winter_guardian_spawn_egg", "lightning_guardian_spawn_egg")) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.thaumcraft.Thaumcraft.id(ovo));
            if (tudo.stream().noneMatch(c -> c.is(item))) helper.fail("falta o " + ovo);
        }
        for (var relíquia : List.of(ArcanaItems.NATURE_GUARDIAN_SCYTHE, ArcanaItems.WINTER_GUARDIAN_ARM, ArcanaItems.LIGHTNING_CHARM)) {
            if (tudo.stream().noneMatch(c -> c.is(relíquia) && Imbuements.soulbound(c))) helper.fail("falta " + relíquia + " com Alma Presa");
        }
        helper.succeed();
    }
}
