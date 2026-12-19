package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.mob.ArcanaMobs;
import net.thaumcraft.arcana.mob.DarklingEntity;
import net.thaumcraft.arcana.mob.FireElementalEntity;
import net.thaumcraft.arcana.mob.ManaCreeperEntity;
import net.thaumcraft.arcana.mob.ManaElementalEntity;
import net.thaumcraft.arcana.mob.ManaVortexEntity;
import net.thaumcraft.arcana.mob.WaterElementalEntity;

import java.util.List;

/** Os bichos do mundo do Ars Magica: a Dríade, o Darkling, os quatro elementais, o Creeper de Mana e o Vórtice. */
public class ArcanaMobsGameTest {
    private static final BlockPos MEIO = new BlockPos(2, 2, 2);

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo, BlockPos onde) {
        T bicho = helper.spawn(tipo, onde);
        bicho.setNoAi(true);
        return bicho;
    }

    private static double atributo(LivingEntity quem, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> qual) {
        return quem.getAttributeValue(qual);
    }

    /** Vida e armadura como no original: o Darkling sete, a Terra doze e catorze, o Fogo quinze e cinco. */
    @GameTest
    public void theyHaveTheOriginalAttributes(GameTestHelper helper) {
        LivingEntity darkling = quieto(helper, ArcanaEntities.DARKLING, MEIO);
        LivingEntity terra = quieto(helper, ArcanaEntities.EARTH_ELEMENTAL, MEIO);
        LivingEntity fogo = quieto(helper, ArcanaEntities.FIRE_ELEMENTAL, MEIO);
        LivingEntity mana = quieto(helper, ArcanaEntities.MANA_ELEMENTAL, MEIO);
        LivingEntity dríade = quieto(helper, ArcanaEntities.DRYAD, MEIO);
        if (atributo(darkling, Attributes.MAX_HEALTH) != 7.0) helper.fail("o Darkling tem sete de vida");
        if (atributo(terra, Attributes.MAX_HEALTH) != 12.0 || atributo(terra, Attributes.ARMOR) != 14.0)
            helper.fail("o Elemental de Terra tem doze de vida e catorze de armadura");
        if (atributo(fogo, Attributes.MAX_HEALTH) != 15.0 || atributo(fogo, Attributes.ARMOR) != 5.0)
            helper.fail("o Elemental de Fogo tem quinze de vida e cinco de armadura");
        if (atributo(mana, Attributes.ARMOR) != 12.0) helper.fail("o Elemental de Mana tem doze de armadura");
        if (atributo(dríade, Attributes.MAX_HEALTH) != 20.0) helper.fail("a Dríade tem a vida de sempre");
        if (!ArcanaEntities.FIRE_ELEMENTAL.fireImmune()) helper.fail("e o de Fogo não queima");
        helper.succeed();
    }

    /** O Elemental de Fogo se fere na água, um ponto por batida. */
    @GameTest(maxTicks = 60)
    public void theFireElementalHurtsInWater(GameTestHelper helper) {
        FireElementalEntity fogo = quieto(helper, ArcanaEntities.FIRE_ELEMENTAL, MEIO);
        helper.setBlock(MEIO, Blocks.WATER);
        helper.succeedWhen(() -> helper.assertTrue(fogo.getHealth() < fogo.getMaxHealth() || !fogo.isAlive(),
                "a água devia ferir o Elemental de Fogo"));
    }

    /** O golpe do Elemental de Água joga o alvo para cima e para trás e lhe põe a Cova d'Água. */
    @GameTest
    public void theWaterElementalThrowsAndDrowns(GameTestHelper helper) {
        WaterElementalEntity água = quieto(helper, ArcanaEntities.WATER_ELEMENTAL, MEIO);
        LivingEntity porco = quieto(helper, EntityTypes.PIG, MEIO.east());
        porco.setDeltaMovement(Vec3.ZERO);
        WaterElementalEntity.joga(água, porco);
        Vec3 rumo = porco.getDeltaMovement();
        if (rumo.y <= 0.0) helper.fail("devia jogar para cima: " + rumo);
        if (rumo.x <= 0.0) helper.fail("e para longe dele, a leste: " + rumo);
        if (!porco.hasEffect(ArcanaEffects.WATERY_GRAVE)) helper.fail("e pôr a Cova d'Água");
        helper.succeed();
    }

    /** Sem mana, o Elemental de Mana se desfaz. */
    @GameTest(maxTicks = 40)
    public void theManaElementalDiesWithoutMana(GameTestHelper helper) {
        ManaElementalEntity bicho = quieto(helper, ArcanaEntities.MANA_ELEMENTAL, MEIO);
        if (bicho.mana() != Mana.maxManaFor(ManaElementalEntity.LEVEL)) helper.fail("ele nasce cheio: " + bicho.mana());
        bicho.setMana(0.0f);
        helper.succeedWhen(() -> helper.assertTrue(!bicho.isAlive(), "sem mana ele devia morrer"));
    }

    /** O Drenar Mana tira do Elemental de Mana e dá a quem lança. */
    @GameTest
    public void manaDrainDrainsTheManaElemental(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer ladrão = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        Mana.set(ladrão, new Mana(30, 0.0f, 0.0f));
        ManaElementalEntity bicho = quieto(helper, ArcanaEntities.MANA_ELEMENTAL, MEIO);
        float tinha = bicho.mana();
        boolean pegou = Essences.MANA_DRAIN.onEntity(level, Spell.of(Shapes.TOUCH, Essences.MANA_DRAIN), ladrão, bicho);
        if (!pegou) helper.fail("o dreno devia pegar no elemental");
        if (bicho.mana() >= tinha) helper.fail("o elemental perde mana");
        if (Mana.of(ladrão).mana() <= 0.0f) helper.fail("e quem lança a ganha");
        Mana.set(ladrão, Mana.NONE);
        helper.succeed();
    }

    /** O fogo do Elemental de Fogo é um feitiço de verdade, de graça para ele. */
    @GameTest
    public void theFireElementalCastsAFireBolt(GameTestHelper helper) {
        FireElementalEntity fogo = quieto(helper, ArcanaEntities.FIRE_ELEMENTAL, MEIO);
        LivingEntity porco = quieto(helper, EntityTypes.PIG, MEIO.east(3));
        SpellCast.Result deu = ArcanaMobs.cast(helper.getLevel(), fogo, porco, ArcanaMobs.fireBolt());
        if (deu != SpellCast.Result.SUCCESS) helper.fail("devia lançar: " + deu);
        helper.succeed();
    }

    /** Aceso, o Creeper de Mana não explode: some e deixa um Vórtice de Mana no lugar. */
    @GameTest(maxTicks = 60)
    public void theManaCreeperOpensAVortex(GameTestHelper helper) {
        ManaCreeperEntity creeper = helper.spawn(ArcanaEntities.MANA_CREEPER, MEIO);
        creeper.setNoAi(true);
        creeper.ignite();
        AABB volta = new AABB(helper.absolutePos(MEIO)).inflate(4.0);
        helper.succeedWhen(() -> {
            helper.assertTrue(creeper.isRemoved(), "o creeper devia sumir");
            helper.assertTrue(!helper.getLevel().getEntities(ArcanaEntities.MANA_VORTEX, volta, e -> true).isEmpty(),
                    "e deixar um vórtice");
        });
    }

    /** O Vórtice suga um centésimo da mana de quem vê, por batida, e no fim estoura em dano mágico. */
    @GameTest(maxTicks = 120)
    public void theVortexDrainsAndBursts(GameTestHelper helper) {
        ManaElementalEntity bicho = quieto(helper, ArcanaEntities.MANA_ELEMENTAL, MEIO.east());
        ManaVortexEntity vórtice = helper.spawn(ArcanaEntities.MANA_VORTEX, MEIO);
        vórtice.setVida(50);
        float cheia = bicho.mana();
        helper.runAfterDelay(15, () -> {
            if (bicho.mana() >= cheia) helper.fail("o vórtice devia sugar a mana do elemental");
            if (vórtice.roubou() <= 0.0f) helper.fail("e contar o que roubou");
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(vórtice.isRemoved(), "o vórtice acaba");
            helper.assertTrue(bicho.getHealth() < bicho.getMaxHealth(), "e estoura em quem está perto");
        });
    }

    /** O Darkling fica bravo quando tem alvo. */
    @GameTest(maxTicks = 40)
    public void theDarklingGetsAngry(GameTestHelper helper) {
        DarklingEntity darkling = quieto(helper, ArcanaEntities.DARKLING, MEIO);
        if (darkling.bravo()) helper.fail("ele nasce calmo");
        LivingEntity porco = quieto(helper, EntityTypes.PIG, MEIO.east());
        darkling.setTarget(porco);
        helper.succeedWhen(() -> helper.assertTrue(darkling.bravo(), "com alvo ele fica bravo"));
    }

    /** O Darkling não entra no Aurem: ele é uma sombra, como o dragão, o Wither e o Warden. */
    @GameTest
    public void theAuremIgnoresTheDarkling(GameTestHelper helper) {
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Thaumcraft.id("aurem_ignora"));
        if (!ArcanaEntities.DARKLING.builtInRegistryHolder().is(tag)) helper.fail("o Darkling devia estar no aurem_ignora");
        helper.succeed();
    }

    /** Os sete ovos existem e põem o bicho certo. */
    @GameTest
    public void theSpawnEggsSpawnTheRightMob(GameTestHelper helper) {
        for (EntityType<?> tipo : List.of(ArcanaEntities.MANA_CREEPER, ArcanaEntities.DRYAD, ArcanaEntities.MANA_ELEMENTAL,
                ArcanaEntities.WATER_ELEMENTAL, ArcanaEntities.EARTH_ELEMENTAL, ArcanaEntities.FIRE_ELEMENTAL,
                ArcanaEntities.DARKLING)) {
            String nome = BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg";
            var item = BuiltInRegistries.ITEM.getValue(Thaumcraft.id(nome));
            if (!(item instanceof SpawnEggItem)) {
                helper.fail("falta o ovo " + nome);
                return;
            }
            if (!SpawnEggItem.spawnsEntity(new ItemStack(item), tipo)) helper.fail("o ovo " + nome + " põe outro bicho");
        }
        helper.succeed();
    }

    /**
     * O que cada um larga morto por gente: a Dríade, às vezes essência de vida; o de Mana, de zero a dois bolos e
     * raramente essência arcana; o Creeper de Mana, bolo só para gente; os outros, nada.
     */
    @GameTest
    public void theyDropWhatTheOriginalDropped(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        int comVida = 0;
        for (int i = 0; i < 100; i++) {
            if (larga(level, quieto(helper, ArcanaEntities.DRYAD, MEIO), quem).stream()
                    .anyMatch(c -> c.is(ArcanaItems.ESSENCES.get("life_essence")))) comVida++;
        }
        if (comVida == 0 || comVida > 40) helper.fail("a Dríade larga essência de vida uma vez em dez, deu " + comVida + " em 100");
        boolean bolo = false;
        for (int i = 0; i < 20 && !bolo; i++) {
            bolo = larga(level, quieto(helper, ArcanaEntities.MANA_CREEPER, MEIO), quem).stream()
                    .anyMatch(c -> c.is(ArcanaItems.MANA_CAKE));
        }
        if (!bolo) helper.fail("o Creeper de Mana larga bolo de mana a quem o mata");
        if (!larga(level, quieto(helper, ArcanaEntities.MANA_CREEPER, MEIO), null).isEmpty())
            helper.fail("e não larga nada se ninguém o matou");
        java.util.Set<Integer> bolos = new java.util.HashSet<>();
        int arcana = 0;
        for (int i = 0; i < 60; i++) {
            List<ItemStack> saiu = larga(level, quieto(helper, ArcanaEntities.MANA_ELEMENTAL, MEIO), quem);
            bolos.add(saiu.stream().filter(c -> c.is(ArcanaItems.MANA_CAKE)).mapToInt(ItemStack::getCount).sum());
            if (saiu.stream().anyMatch(c -> c.is(ArcanaItems.ESSENCES.get("arcane_essence")))) arcana++;
        }
        if (!bolos.contains(0) || bolos.stream().noneMatch(n -> n >= 2)) helper.fail("o de Mana larga de zero a dois bolos: " + bolos);
        if (arcana > 15) helper.fail("e a essência arcana é rara, deu " + arcana + " em 60");
        for (EntityType<? extends Mob> nada : List.of(ArcanaEntities.DARKLING, ArcanaEntities.EARTH_ELEMENTAL,
                ArcanaEntities.FIRE_ELEMENTAL)) {
            if (!larga(level, quieto(helper, nada, MEIO), quem).isEmpty()) helper.fail(nada + " não larga nada");
        }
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
        List<ItemStack> saiu = tabela.getRandomItems(params);
        bicho.discard();
        return saiu;
    }
}
