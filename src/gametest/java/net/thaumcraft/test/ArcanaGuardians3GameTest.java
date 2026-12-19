package net.thaumcraft.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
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
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.SpellEffectEntity;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.boss.AirGuardianEntity;
import net.thaumcraft.arcana.boss.AirSledEntity;
import net.thaumcraft.arcana.boss.ArcaneGuardianEntity;
import net.thaumcraft.arcana.boss.FireGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.GuardianEntity;
import net.thaumcraft.arcana.boss.GuardianSummons;
import net.thaumcraft.arcana.boss.WhirlwindEntity;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;
import net.thaumcraft.registry.TCItems;

/** Os Guardiões do Fogo, do Ar e do Arcano, o que os chama e as relíquias que eles largam. */
public class ArcanaGuardians3GameTest {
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
        // o jogador de mentira não se fere enquanto o cliente dele não avisa que carregou: aqui ele avisa
        quem.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        quem.setInvulnerableTime(0);
        quem.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO)));
        return quem;
    }

    /** Um bicho parado no alto, onde o Guardião do Ar pode viver: na coluna da prova, na altura 200. */
    private static <T extends Mob> T noAlto(GameTestHelper helper, EntityType<T> tipo, double dx, double dz) {
        ServerLevel level = helper.getLevel();
        T bicho = tipo.create(level, EntitySpawnReason.TRIGGERED);
        BlockPos meio = céu(helper);
        bicho.snapTo(meio.getX() + 0.5 + dx, 200.0, meio.getZ() + 0.5 + dz, 0.0f, 0.0f);
        bicho.setNoAi(true);
        level.addFreshEntity(bicho);
        return bicho;
    }

    /**
     * O meio do pedaço de mundo da prova, lá no alto: os bichos do céu ficam todos no mesmo pedaço (a até sete
     * blocos do meio dele). Perto da borda, um bicho caía no pedaço vizinho, que pode não estar carregado para
     * bichos, e aí ninguém o acha.
     */
    private static BlockPos céu(GameTestHelper helper) {
        BlockPos meio = helper.absolutePos(MEIO);
        return new BlockPos((meio.getX() >> 4) * 16 + 8, meio.getY(), (meio.getZ() >> 4) * 16 + 8);
    }

    private static AABB alto(GameTestHelper helper) {
        BlockPos meio = céu(helper);
        return new AABB(meio.getX() - 12, 190, meio.getZ() - 12, meio.getX() + 12, 215, meio.getZ() + 12);
    }

    private static void limpaAlto(GameTestHelper helper) {
        for (var quem : helper.getLevel().getEntities((net.minecraft.world.entity.Entity) null, alto(helper), e -> !(e instanceof ServerPlayer))) {
            quem.discard();
        }
    }

    /** Vida, armadura e tamanho como no original; o Fogo não arde. */
    @GameTest
    public void theyHaveTheOriginalAttributes(GameTestHelper helper) {
        FireGuardianEntity fogo = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        AirGuardianEntity ar = quieto(helper, ArcanaEntities.AIR_GUARDIAN);
        ArcaneGuardianEntity arcano = quieto(helper, ArcanaEntities.ARCANE_GUARDIAN);
        if (fogo.getAttributeValue(Attributes.MAX_HEALTH) != 250.0 || fogo.getAttributeValue(Attributes.ARMOR) != 17.0)
            helper.fail("o Fogo tem duzentos e cinquenta de vida e dezessete de armadura");
        if (ar.getAttributeValue(Attributes.MAX_HEALTH) != 220.0 || ar.getAttributeValue(Attributes.ARMOR) != 14.0)
            helper.fail("o Ar tem duzentos e vinte de vida e catorze de armadura");
        if (arcano.getAttributeValue(Attributes.MAX_HEALTH) != 115.0 || arcano.getAttributeValue(Attributes.ARMOR) != 9.0)
            helper.fail("o Arcano tem cento e quinze de vida e nove de armadura");
        if (fogo.getBbHeight() != 4.0f || ar.getBbHeight() != 2.5f || arcano.getBbHeight() != 3.0f)
            helper.fail("os tamanhos são os do original");
        if (!fogo.fireImmune()) helper.fail("o Fogo não arde");
        helper.succeed();
    }

    /** O fogo cura o Fogo; o afogamento fere o dobro e o gelo, um terço. O Ar leva meia magia e raio em dobro. */
    @GameTest
    public void theDamageIsShaped(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        FireGuardianEntity cura = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        cura.setHealth(240.0f);
        cura.hurtServer(level, ArcanaDamage.fire(level, quem), 5.0f);
        if (cura.getHealth() != 245.0f) helper.fail("cinco de fogo curam cinco, ficou com " + cura.getHealth());
        FireGuardianEntity afoga = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        afoga.hurtServer(level, level.damageSources().drown(), 2.0f);
        if (afoga.getHealth() != 246.0f) helper.fail("dois de afogamento viram quatro, ficou com " + afoga.getHealth());
        FireGuardianEntity gelo = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        gelo.hurtServer(level, ArcanaDamage.frost(level, quem), 6.0f);
        if (gelo.getHealth() != 248.0f) helper.fail("seis de gelo viram dois, ficou com " + gelo.getHealth());
        AirGuardianEntity mágico = quieto(helper, ArcanaEntities.AIR_GUARDIAN);
        mágico.hurtServer(level, level.damageSources().magic(), 4.0f);
        if (mágico.getHealth() != 218.0f) helper.fail("quatro de magia viram dois no Ar, ficou com " + mágico.getHealth());
        AirGuardianEntity raio = quieto(helper, ArcanaEntities.AIR_GUARDIAN);
        raio.hurtServer(level, ArcanaDamage.lightning(level, quem), 3.0f);
        if (raio.getHealth() != 214.0f) helper.fail("três de raio viram seis no Ar, ficou com " + raio.getHealth());
        helper.succeed();
    }

    /** O mergulho salta, entra na terra em vez de se ferir na queda, conta os golpes e sai numa explosão de fogo. */
    @GameTest(maxTicks = 60)
    public void theDiveJumpsBurrowsAndErupts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FireGuardianEntity fogo = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        IronGolem perto = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.east(2));
        perto.setNoGravity(true);
        fogo.setAction(GuardianAction.SPINNING);
        if (fogo.getDeltaMovement().y < 1.5) helper.fail("o mergulho começa com um salto");
        if (fogo.causeFallDamage(12.0, 1.0f, level.damageSources().fall())) helper.fail("caindo do salto, ele não se fere");
        if (!fogo.isUnderground()) helper.fail("e entra na terra");
        for (int i = 0; i < 3; i++) fogo.hurtServer(level, level.damageSources().generic(), 1.0f);
        if (fogo.hitsWhileDiving() != 3) helper.fail("cada golpe no mergulho conta, contou " + fogo.hitsWhileDiving());
        helper.runAfterDelay(32, () -> {
            if (perto.getLastHurtByMob() != fogo) helper.fail("na batida trinta, a explosão queima quem está em volta");
            fogo.setAction(GuardianAction.IDLE);
            if (fogo.isUnderground() || fogo.hitsWhileDiving() != 0) helper.fail("outra ação o traz de volta à superfície");
            helper.succeed();
        });
    }

    /** O lança-chamas queima à frente, até três blocos além do corpo, e não atrás. */
    @GameTest(maxTicks = 40)
    public void theFlamethrowerBurnsAhead(GameTestHelper helper) {
        FireGuardianEntity fogo = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        fogo.setYRot(0.0f);
        fogo.setXRot(0.0f);
        // o olhar do bicho segue a cabeça, que nasce virada ao acaso
        fogo.setYHeadRot(0.0f);
        IronGolem frente = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.south(4));
        IronGolem trás = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.north(4));
        fogo.setAction(GuardianAction.LONG_CASTING);
        helper.runAfterDelay(18, () -> {
            if (frente.getLastHurtByMob() != fogo) helper.fail("quem está à frente se queima");
            if (trás.getLastHurtByMob() == fogo) helper.fail("quem está atrás, não");
            helper.succeed();
        });
    }

    /** O escudo de chamas queima o jogador a três blocos; as Orelhas o deixam passar ileso. */
    @GameTest(maxTicks = 40)
    public void theFlameShieldBurnsWithoutTheEars(GameTestHelper helper) {
        ServerPlayer quem = noMeio(helper);
        quieto(helper, ArcanaEntities.FIRE_GUARDIAN, MEIO.east(2));
        helper.runAfterDelay(3, () -> {
            if (quem.getHealth() >= quem.getMaxHealth()) helper.fail("a dois blocos, o escudo de chamas queima");
            quem.setHealth(quem.getMaxHealth());
            quem.setItemSlot(EquipmentSlot.HEAD, ArcanaItems.soulbound(ArcanaItems.FIRE_GUARDIAN_EARS, helper.getLevel().registryAccess()));
            quem.damageCooldownTime = 0;
            helper.runAfterDelay(3, () -> {
                if (quem.getHealth() < quem.getMaxHealth()) helper.fail("com as Orelhas, o fogo não pega, ficou com " + quem.getHealth());
                quem.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lava(), 4.0f);
                if (quem.getHealth() < quem.getMaxHealth()) helper.fail("nem a lava");
                quem.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 4.0f);
                if (quem.getHealth() >= quem.getMaxHealth()) helper.fail("o resto ainda fere");
                helper.succeed();
            });
        });
    }

    /** A Chuva de Fogo cai em volta dele na batida doze de lançar. */
    @GameTest
    public void theFireRainFallsAroundHim(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FireGuardianEntity fogo = quieto(helper, ArcanaEntities.FIRE_GUARDIAN);
        fogo.setTarget(quieto(helper, EntityTypes.IRON_GOLEM, MEIO.east(3)));
        var chuva = new FireGuardianEntity.FireRain(fogo);
        if (!chuva.canUse()) helper.fail("com um alvo, ele lança a chuva");
        if (fogo.action() != GuardianAction.CASTING) helper.fail("lançando");
        for (int i = 0; i < 12; i++) chuva.tick();
        List<SpellEffectEntity> áreas = level.getEntitiesOfClass(SpellEffectEntity.class, fogo.getBoundingBox().inflate(3.0));
        if (áreas.size() != 1 || áreas.get(0).kind() != SpellEffectEntity.Kind.FIRE_RAIN) helper.fail("uma Chuva de Fogo, deu " + áreas);
        áreas.forEach(SpellEffectEntity::discard);
        helper.succeed();
    }

    /** Abaixo da altura 145 o Guardião do Ar se desfaz. */
    @GameTest
    public void theAirGuardianOnlyLivesHigh(GameTestHelper helper) {
        AirGuardianEntity ar = quieto(helper, ArcanaEntities.AIR_GUARDIAN);
        helper.runAfterDelay(2, () -> {
            if (!ar.isRemoved()) helper.fail("tão baixo, ele some");
            helper.succeed();
        });
    }

    /** O furacão puxa quem está a seis blocos e, no fim, joga longe quem está colado nele. */
    @GameTest
    public void theHurricanePullsAndThrows(GameTestHelper helper) {
        try {
            AirGuardianEntity ar = noAlto(helper, ArcanaEntities.AIR_GUARDIAN, 0.0, 0.0);
            IronGolem longe = noAlto(helper, EntityTypes.IRON_GOLEM, 4.0, 0.0);
            IronGolem colado = noAlto(helper, EntityTypes.IRON_GOLEM, 0.0, 1.2);
            ar.setTarget(longe);
            var furacão = new AirGuardianEntity.Hurricane(ar);
            if (!furacão.canUse()) helper.fail("com o alvo a quatro blocos, ele vira furacão");
            if (ar.action() != GuardianAction.SPINNING) helper.fail("girando");
            furacão.tick();
            if (longe.getDeltaMovement().x >= 0.0) helper.fail("o furacão puxa para ele, deu " + longe.getDeltaMovement());
            furacão.stop();
            if (colado.getHealth() > colado.getMaxHealth() - 10.0f) helper.fail("quem está colado leva doze de vento, ficou com " + colado.getHealth());
            if (colado.getDeltaMovement().y < 2.0) helper.fail("e é jogado para cima");
            if (longe.getHealth() < longe.getMaxHealth()) helper.fail("quem está longe só é puxado");
            if (ar.action() != GuardianAction.IDLE) helper.fail("e o furacão acaba");
        } finally {
            limpaAlto(helper);
        }
        helper.succeed();
    }

    /** Dez golpes durante o furacão o fazem parar, sem o arremesso. */
    @GameTest
    public void tenHitsStopTheHurricane(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        try {
            AirGuardianEntity ar = noAlto(helper, ArcanaEntities.AIR_GUARDIAN, 0.0, 0.0);
            IronGolem colado = noAlto(helper, EntityTypes.IRON_GOLEM, 1.2, 0.0);
            ar.setTarget(colado);
            var furacão = new AirGuardianEntity.Hurricane(ar);
            if (!furacão.canUse()) helper.fail("ele vira furacão");
            for (int i = 0; i < 9; i++) ar.hurtServer(level, level.damageSources().generic(), 1.0f);
            if (!furacão.canContinueToUse()) helper.fail("nove golpes não bastam");
            ar.hurtServer(level, level.damageSources().generic(), 1.0f);
            if (furacão.canContinueToUse()) helper.fail("o décimo golpe o faz parar");
            furacão.stop();
            if (colado.getHealth() < colado.getMaxHealth()) helper.fail("parado à força, ele não joga ninguém");
        } finally {
            limpaAlto(helper);
        }
        helper.succeed();
    }

    /** Com o alvo à vista, na batida doze de lançar, um redemoinho sai dos olhos dele. */
    @GameTest
    public void theAirGuardianSpawnsAWhirlwind(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        try {
            AirGuardianEntity ar = noAlto(helper, ArcanaEntities.AIR_GUARDIAN, 0.0, 0.0);
            ar.setTarget(noAlto(helper, EntityTypes.IRON_GOLEM, 5.0, 0.0));
            var vento = new AirGuardianEntity.SpawnWhirlwind(ar);
            if (!vento.canUse()) helper.fail("com um alvo, ele lança");
            for (int i = 0; i < 12; i++) vento.tick();
            if (ar.action() != GuardianAction.CASTING) helper.fail("lançando");
            List<WhirlwindEntity> redemoinhos = level.getEntitiesOfClass(WhirlwindEntity.class, alto(helper));
            if (redemoinhos.size() != 1) helper.fail("um redemoinho, deu " + redemoinhos.size());
            else if (Math.abs(redemoinhos.get(0).getY() - ar.getEyeY()) > 0.01) helper.fail("saindo dos olhos dele");
        } finally {
            limpaAlto(helper);
        }
        helper.succeed();
    }

    /** O redemoinho joga para cima e fere dois; de vez em quando arranca uma peça da armadura. */
    @GameTest
    public void theWhirlwindLiftsAndStrips(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = noMeio(helper);
        List<EquipmentSlot> peças = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
        List<ItemStack> couro = List.of(new ItemStack(Items.LEATHER_HELMET), new ItemStack(Items.LEATHER_CHESTPLATE),
                new ItemStack(Items.LEATHER_LEGGINGS), new ItemStack(Items.LEATHER_BOOTS));
        for (int i = 0; i < 4; i++) quem.setItemSlot(peças.get(i), couro.get(i));
        WhirlwindEntity primeiro = new WhirlwindEntity(ArcanaEntities.WHIRLWIND, level);
        primeiro.snapTo(quem.position());
        primeiro.playerTouch(quem);
        if (quem.getDeltaMovement().y < 0.8) helper.fail("o redemoinho joga para cima");
        if (quem.getHealth() >= quem.getMaxHealth()) helper.fail("e fere");
        primeiro.playerTouch(quem);
        for (int i = 0; i < 120; i++) {
            quem.setHealth(quem.getMaxHealth());
            quem.damageCooldownTime = 0;
            WhirlwindEntity vento = new WhirlwindEntity(ArcanaEntities.WHIRLWIND, level);
            vento.snapTo(quem.position());
            vento.playerTouch(quem);
        }
        int vestidas = 0, guardadas = 0;
        for (EquipmentSlot casa : peças) if (!quem.getItemBySlot(casa).isEmpty()) vestidas++;
        // só as 36 casas do inventário: as da armadura vestida também entram na conta do inventário
        for (int i = 0; i < net.minecraft.world.entity.player.Inventory.INVENTORY_SIZE; i++) {
            ItemStack coisa = quem.getInventory().getItem(i);
            if (couro.stream().anyMatch(c -> coisa.is(c.getItem()))) guardadas++;
        }
        if (guardadas == 0) helper.fail("uma vez em dez ele arranca uma peça");
        if (vestidas + guardadas != 4) helper.fail("as peças vão para o inventário, nada se perde: " + vestidas + " + " + guardadas);
        for (EquipmentSlot casa : peças) quem.setItemSlot(casa, ItemStack.EMPTY);
        quem.getInventory().clearContent();
        helper.succeed();
    }

    /** A runa vira devagar para o alvo e, do lado dela, devolve o golpe e segura dois décimos. */
    @GameTest(maxTicks = 80)
    public void theRuneTurnsAndReflects(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ArcaneGuardianEntity arcano = quieto(helper, ArcanaEntities.ARCANE_GUARDIAN);
        arcano.setYRot(180.0f);
        IronGolem alvo = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.east(2));
        arcano.setTarget(alvo);
        ArcaneGuardianEntity outro = quieto(helper, ArcanaEntities.ARCANE_GUARDIAN, MEIO.offset(0, 0, -3));
        outro.setYRot(180.0f);
        IronGolem atrás = quieto(helper, EntityTypes.IRON_GOLEM, MEIO.offset(2, 0, -3));
        helper.runAfterDelay(6, () -> {
            if (Math.abs(arcano.runeRotation()) < 0.05f || Math.abs(arcano.runeRotation()) > 1.0f) helper.fail("a runa vira devagar, está em " + arcano.runeRotation());
        });
        helper.runAfterDelay(40, () -> {
            // o alvo a leste, com o Guardião virado para o norte: a runa para em menos noventa graus
            if (Math.abs(arcano.runeRotation() + (float) (Math.PI / 2)) > 0.01f) helper.fail("a runa para no alvo, está em " + arcano.runeRotation());
            if (Math.abs(outro.runeRotation()) > 0.01f) helper.fail("sem alvo, a runa fica no meio");
            arcano.hurtServer(level, level.damageSources().mobAttack(alvo), 5.0f);
            outro.hurtServer(level, level.damageSources().mobAttack(atrás), 5.0f);
            if (alvo.getLastHurtByMob() != arcano) helper.fail("do lado da runa, quem bate se fere");
            if (alvo.getDeltaMovement().x < 2.0) helper.fail("e é jogado longe, deu " + alvo.getDeltaMovement());
            if (atrás.getLastHurtByMob() == outro) helper.fail("do outro lado, não");
            if (arcano.getHealth() <= outro.getHealth()) helper.fail("e a runa segura parte do golpe: " + arcano.getHealth() + " contra " + outro.getHealth());
            if (outro.getHealth() >= outro.getMaxHealth()) helper.fail("o golpe de fora da runa fere inteiro");
            helper.succeed();
        });
    }

    /** Ferido, o Arcano se cura antes de tudo. */
    @GameTest
    public void theArcaneGuardianHealsWhenHurt(GameTestHelper helper) {
        ArcaneGuardianEntity arcano = quieto(helper, ArcanaEntities.ARCANE_GUARDIAN);
        arcano.setTarget(quieto(helper, EntityTypes.IRON_GOLEM, MEIO.east(4)));
        var cura = new net.thaumcraft.arcana.boss.GuardianGoals.CastSpell(arcano, ArcaneGuardianEntity.healSelf(), 16, 23, 60,
                GuardianAction.CASTING, quem -> quem.getHealth() < quem.getMaxHealth());
        if (cura.canUse()) helper.fail("com a vida cheia, não há o que curar");
        arcano.setHealth(100.0f);
        if (!cura.canUse()) helper.fail("ferido, ele se cura");
        helper.succeed();
    }

    private static ItemEntity joga(ServerLevel level, BlockPos onde, ItemStack coisa) {
        ItemEntity item = new ItemEntity(level, onde.getX() + 0.5, onde.getY() + 0.05, onde.getZ() + 0.5, coisa, 0.0, 0.0, 0.0);
        level.addFreshEntity(item);
        return item;
    }

    /** O Arcano: anel de ferro, uma essência arcana e, a dois blocos, o atril com o Thaumonomicon entre as estantes. */
    @GameTest
    public void theLibraryCallsTheArcaneGuardian(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // a incrustação precisa de chão, senão cai e vira item dentro do anel
        for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.STONE);
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (i != 0 || j != 0) helper.setBlock(MEIO.offset(i, 0, j), ArcanaBlocks.IRON_INLAY);
        BlockPos meio = helper.absolutePos(MEIO);
        ItemEntity essência = joga(level, meio, new ItemStack(ArcanaItems.ESSENCES.get("arcane_essence")));
        GuardianSummons.onItemInRing(level, meio, GuardianSummons.ring(level, meio));
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("sem a biblioteca, nada vem");
        BlockPos atril = MEIO.south(2);
        for (int k = 0; k < 3; k++) {
            helper.setBlock(atril.west().above(k), Blocks.BOOKSHELF);
            helper.setBlock(atril.east().above(k), Blocks.BOOKSHELF);
        }
        helper.setBlock(atril, ArcanaBlocks.ARCANE_LECTERN);
        GuardianSummons.onItemInRing(level, meio, ArcanaBlocks.IRON_INLAY);
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("com o atril vazio, nada vem");
        ((ArcaneLecternBlockEntity) level.getBlockEntity(helper.absolutePos(atril))).setBook(new ItemStack(TCItems.THAUMONOMICON));
        if (!GuardianSummons.arcaneLibrary(level, meio)) helper.fail("a biblioteca está montada");
        if (!essência.isAlive()) helper.fail("a essência ainda está lá");
        ItemEntity outra = joga(level, meio, new ItemStack(Items.BOOK));
        GuardianSummons.onItemInRing(level, meio, ArcanaBlocks.IRON_INLAY);
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("só a essência, sozinha");
        outra.discard();
        GuardianSummons.onItemInRing(level, meio, ArcanaBlocks.IRON_INLAY);
        List<GuardianEntity> veio = GuardianSummons.takeQueued(level, helper.getBounds());
        if (veio.size() != 1 || !(veio.get(0) instanceof ArcaneGuardianEntity)) helper.fail("vem o Guardião Arcano, veio " + veio);
        if (!essência.isRemoved()) helper.fail("a essência some");
        helper.succeed();
    }

    /** O Ar: anel de ouro com só uma essência do ar, e só do alto da altura 150 para cima. */
    @GameTest
    public void theAirEssenceCallsTheAirGuardianHigh(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos baixo = helper.absolutePos(MEIO);
        ItemEntity aqui = joga(level, baixo, new ItemStack(ArcanaItems.ESSENCES.get("air_essence")));
        GuardianSummons.onItemInRing(level, baixo, ArcanaBlocks.GOLD_INLAY);
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("aqui embaixo, nada vem");
        aqui.discard();
        BlockPos cima = baixo.atY(200);
        List<GuardianEntity> veio;
        try {
            ItemEntity lá = joga(level, cima, new ItemStack(ArcanaItems.ESSENCES.get("air_essence")));
            GuardianSummons.onItemInRing(level, cima, ArcanaBlocks.GOLD_INLAY);
            veio = GuardianSummons.takeQueued(level, alto(helper));
            if (!lá.isRemoved()) helper.fail("a essência some");
        } finally {
            limpaAlto(helper);
        }
        if (veio.size() != 1 || !(veio.get(0) instanceof AirGuardianEntity)) helper.fail("no alto, vem o Guardião do Ar, veio " + veio);
        helper.succeed();
    }

    /** O altar do Fogo: carvão no meio de oito obsidianas, uma essência da água e o Nether; fora dele, nada. */
    @GameTest(maxTicks = 200)
    public void theFireGuardianComesInTheNether(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) helper.setBlock(MEIO.offset(i, -1, j), i == 0 && j == 0 ? Blocks.COAL_BLOCK : Blocks.OBSIDIAN);
        BlockPos meio = helper.absolutePos(MEIO);
        if (!GuardianSummons.fireAltar(level, meio)) helper.fail("o altar do Fogo está montado");
        joga(level, meio, new ItemStack(ArcanaItems.ESSENCES.get("water_essence")));
        GuardianSummons.onItemInRing(level, meio, ArcanaBlocks.GOLD_INLAY);
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("fora do Nether, nada vem");

        ServerLevel nether = level.getServer().getLevel(Level.NETHER);
        BlockPos lá = new BlockPos(meio.getX(), 100, meio.getZ());
        int cx = lá.getX() >> 4, cz = lá.getZ() >> 4;
        nether.setChunkForced(cx, cz, true);
        boolean[] feito = {false};
        helper.onEachTick(() -> {
            // espera o pedaço forçado chegar a ter entidades andando, para o item ser achado
            if (feito[0] || !nether.isPositionEntityTicking(lá)) return;
            feito[0] = true;
            List<GuardianEntity> veio;
            AABB caixa = new AABB(lá).inflate(3.0);
            try {
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        for (int k = 0; k <= 2; k++) nether.setBlock(lá.offset(i, k, j), Blocks.AIR.defaultBlockState(), 2);
                        nether.setBlock(lá.offset(i, -1, j), (i == 0 && j == 0 ? Blocks.COAL_BLOCK : Blocks.OBSIDIAN).defaultBlockState(), 2);
                    }
                }
                ItemEntity água = joga(nether, lá, new ItemStack(ArcanaItems.ESSENCES.get("water_essence")));
                GuardianSummons.onItemInRing(nether, lá, ArcanaBlocks.GOLD_INLAY);
                veio = GuardianSummons.takeQueued(nether, caixa);
                if (!água.isRemoved()) helper.fail("a essência some");
            } finally {
                for (var coisa : nether.getEntitiesOfClass(ItemEntity.class, caixa)) coisa.discard();
                nether.setChunkForced(cx, cz, false);
            }
            if (veio.size() != 1 || !(veio.get(0) instanceof FireGuardianEntity)) helper.fail("no Nether, vem o Guardião do Fogo, veio " + veio);
            helper.succeed();
        });
    }

    /** Quando o Fogo chega, a lava em volta, um bloco abaixo dos pés, vira netherrack. */
    @GameTest
    public void theFireGuardianCoolsTheLava(GameTestHelper helper) {
        FireGuardianEntity fogo = quieto(helper, ArcanaEntities.FIRE_GUARDIAN, MEIO);
        helper.setBlock(MEIO.offset(3, -1, 0), Blocks.LAVA);
        helper.setBlock(MEIO.offset(-2, -1, 2), Blocks.LAVA);
        helper.setBlock(MEIO.offset(1, 0, 0), Blocks.LAVA);
        GuardianSummons.onSpawn(helper.getLevel(), fogo);
        helper.assertBlockPresent(Blocks.NETHERRACK, MEIO.offset(3, -1, 0));
        helper.assertBlockPresent(Blocks.NETHERRACK, MEIO.offset(-2, -1, 2));
        helper.assertBlockPresent(Blocks.LAVA, MEIO.offset(1, 0, 0));
        helper.setBlock(MEIO.offset(1, 0, 0), Blocks.AIR);
        helper.succeed();
    }

    /** O Grimório Arcano, em qualquer mão, faz o feitiço custar três quartos da mana. */
    @GameTest
    public void theArcaneSpellbookSavesMana(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = noMeio(helper);
        Mana.set(quem, Mana.NONE.withLevel(40));
        Spell cura = Spell.of(Shapes.SELF, Essences.HEAL);
        float[] gasto = new float[3];
        for (int vez = 0; vez < 3; vez++) {
            quem.setItemInHand(InteractionHand.MAIN_HAND, vez == 1 ? new ItemStack(ArcanaItems.ARCANE_SPELLBOOK) : ItemStack.EMPTY);
            quem.setItemInHand(InteractionHand.OFF_HAND, vez == 2 ? new ItemStack(ArcanaItems.ARCANE_SPELLBOOK) : ItemStack.EMPTY);
            Mana.set(quem, Mana.of(quem).withMana(Mana.of(quem).maxMana()));
            float tinha = Mana.of(quem).mana();
            quem.setHealth(quem.getMaxHealth() - 4.0f);
            if (!SpellCast.cast(level, cura, quem, null, quem.getEyePosition()).ok()) helper.fail("a cura sai");
            gasto[vez] = tinha - Mana.of(quem).mana();
        }
        if (gasto[0] <= 0.0f) helper.fail("a cura custa mana");
        if (Math.abs(gasto[1] - gasto[0] * 0.75f) > 0.01f) helper.fail("na mão, três quartos: " + gasto[1] + " de " + gasto[0]);
        if (Math.abs(gasto[2] - gasto[0] * 0.75f) > 0.01f) helper.fail("na outra mão também: " + gasto[2] + " de " + gasto[0]);
        quem.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        quem.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        Mana.set(quem, Mana.NONE);
        helper.succeed();
    }

    /** O Trenó sai do item num clique, leva quem sobe e, agachado, volta a ser item. */
    @GameTest
    public void theAirSledCarriesAndPacks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(MEIO.below(), Blocks.STONE);
        ServerPlayer quem = noMeio(helper);
        quem.setItemInHand(InteractionHand.MAIN_HAND, ArcanaItems.soulbound(ArcanaItems.AIR_SLED, level.registryAccess()));
        BlockPos chão = helper.absolutePos(MEIO.below());
        var clique = new net.minecraft.world.item.context.UseOnContext(quem, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(chão).add(0.0, 0.5, 0.0), net.minecraft.core.Direction.UP, chão, false));
        quem.getMainHandItem().useOn(clique);
        if (!quem.getMainHandItem().isEmpty()) helper.fail("o trenó sai da mão");
        List<AirSledEntity> trenós = level.getEntitiesOfClass(AirSledEntity.class, new AABB(chão).inflate(2.0));
        if (trenós.size() != 1) {
            helper.fail("um trenó no chão, deu " + trenós.size());
            return;
        }
        AirSledEntity trenó = trenós.get(0);
        if (Math.abs(trenó.getY() - (chão.getY() + 1.5)) > 0.01) helper.fail("meio bloco acima do clique");
        trenó.interact(quem, InteractionHand.MAIN_HAND, trenó.position());
        if (quem.getVehicle() != trenó || trenó.getControllingPassenger() != quem) helper.fail("quem clica sobe e guia");
        trenó.hurtServer(level, level.damageSources().generic(), 5.0f);
        if (quem.getVehicle() != null) helper.fail("um golpe derruba quem está em cima");
        if (trenó.getHealth() < trenó.getMaxHealth()) helper.fail("e o trenó não se fere");
        quem.setShiftKeyDown(true);
        trenó.interact(quem, InteractionHand.MAIN_HAND, trenó.position());
        quem.setShiftKeyDown(false);
        if (!trenó.isRemoved()) helper.fail("agachado, o clique o desfaz");
        List<ItemEntity> itens = level.getEntitiesOfClass(ItemEntity.class, new AABB(chão).inflate(3.0), i -> i.getItem().is(ArcanaItems.AIR_SLED));
        if (itens.size() != 1 || !Imbuements.soulbound(itens.get(0).getItem())) helper.fail("e volta a ser item, com Alma Presa");
        itens.forEach(ItemEntity::discard);
        helper.succeed();
    }

    /** As Orelhas vão na cabeça e não protegem nada. */
    @GameTest
    public void theEarsAreAHelmetWithoutArmor(GameTestHelper helper) {
        ItemStack orelhas = new ItemStack(ArcanaItems.FIRE_GUARDIAN_EARS);
        var vestir = orelhas.get(DataComponents.EQUIPPABLE);
        if (vestir == null || vestir.slot() != EquipmentSlot.HEAD) helper.fail("vestem-se na cabeça");
        var mods = orelhas.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (mods != null && mods.compute(Attributes.ARMOR, 0.0, EquipmentSlot.HEAD) != 0.0) helper.fail("sem armadura nenhuma");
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

    /** O orbe vermelho do Fogo, os verdes do Ar e do Arcano; as relíquias só saem com jogador. */
    @GameTest
    public void theyDropTheirRelics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        record Caso(EntityType<? extends Mob> tipo, net.thaumcraft.arcana.SkillTree.Point orbe, String essência,
                    net.minecraft.world.item.Item relíquia) {
        }
        for (Caso c : List.of(
                new Caso(ArcanaEntities.FIRE_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.RED, "fire_essence", ArcanaItems.FIRE_GUARDIAN_EARS),
                new Caso(ArcanaEntities.AIR_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.GREEN, "air_essence", ArcanaItems.AIR_SLED),
                new Caso(ArcanaEntities.ARCANE_GUARDIAN, net.thaumcraft.arcana.SkillTree.Point.GREEN, "arcane_essence", ArcanaItems.ARCANE_SPELLBOOK))) {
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
        for (String ovo : List.of("fire_guardian_spawn_egg", "air_guardian_spawn_egg", "arcane_guardian_spawn_egg")) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.thaumcraft.Thaumcraft.id(ovo));
            if (tudo.stream().noneMatch(c -> c.is(item))) helper.fail("falta o " + ovo);
        }
        for (var relíquia : List.of(ArcanaItems.FIRE_GUARDIAN_EARS, ArcanaItems.AIR_SLED, ArcanaItems.ARCANE_SPELLBOOK)) {
            if (tudo.stream().noneMatch(c -> c.is(relíquia) && Imbuements.soulbound(c))) helper.fail("falta " + relíquia + " com Alma Presa");
        }
        helper.succeed();
    }
}
