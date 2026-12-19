package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.ManaLinks;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.SkillData;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.Summons;
import net.thaumcraft.arcana.Talents;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.mob.ArcanaMobs;
import net.thaumcraft.arcana.mob.BattleChickenEntity;
import net.thaumcraft.arcana.mob.DarkMageEntity;
import net.thaumcraft.arcana.mob.HecateEntity;
import net.thaumcraft.arcana.mob.HellCowEntity;
import net.thaumcraft.arcana.mob.LightMageEntity;
import net.thaumcraft.arcana.mob.MageVillagerEntity;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Os magos, a Hécate, a galinha de batalha, a vaca do inferno e o Aldeão Mago. */
public class ArcanaMagesGameTest {
    private static final BlockPos MEIO = new BlockPos(2, 2, 2);

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo, BlockPos onde) {
        T bicho = helper.spawn(tipo, onde);
        bicho.setNoAi(true);
        return bicho;
    }

    private static void sabe(ServerPlayer quem, int nível, Talents.Talent... quais) {
        var nomes = new java.util.HashSet<String>();
        for (var qual : quais) nomes.add(qual.name());
        SkillData.set(quem, new SkillData(Set.copyOf(nomes), Map.of()));
        Mana.set(quem, Mana.of(quem).withLevel(nível));
    }

    private static boolean fala(LightMageEntity mago, ServerPlayer quem) {
        return mago.interact(quem, InteractionHand.MAIN_HAND, mago.position()).consumesAction();
    }

    /** Vida, armadura, golpe, nível e mana como no original. */
    @GameTest
    public void theyHaveTheOriginalAttributes(GameTestHelper helper) {
        LivingEntity luz = quieto(helper, ArcanaEntities.LIGHT_MAGE, MEIO);
        LivingEntity trevas = quieto(helper, ArcanaEntities.DARK_MAGE, MEIO);
        HecateEntity hécate = quieto(helper, ArcanaEntities.HECATE, MEIO);
        LivingEntity galinha = quieto(helper, ArcanaEntities.BATTLE_CHICKEN, MEIO);
        LivingEntity vaca = quieto(helper, ArcanaEntities.HELL_COW, MEIO);
        MageVillagerEntity aldeão = quieto(helper, ArcanaEntities.MAGE_VILLAGER, MEIO);
        if (luz.getAttributeValue(Attributes.MAX_HEALTH) != 22.0 || luz.getAttributeValue(Attributes.ARMOR) != 1.0)
            helper.fail("o Mago da Luz tem vinte e dois de vida e um de armadura");
        if (trevas.getAttributeValue(Attributes.MAX_HEALTH) != 20.0 || trevas.getAttributeValue(Attributes.ARMOR) != 5.0)
            helper.fail("o Mago das Trevas tem vinte de vida e cinco de armadura");
        if (hécate.getAttributeValue(Attributes.MAX_HEALTH) != 12.0 || hécate.getAttributeValue(Attributes.ATTACK_DAMAGE) != 5.0)
            helper.fail("a Hécate tem doze de vida e cinco de golpe");
        if (hécate.magicLevel() != 7 || hécate.maxMana() != 600.0f || ArcanaMobs.mana(hécate) != 600.0f)
            helper.fail("a Hécate é de nível sete, com seiscentos de mana");
        if (galinha.getAttributeValue(Attributes.MAX_HEALTH) != 40.0 || galinha.getAttributeValue(Attributes.ARMOR) != 20.0
                || galinha.getAttributeValue(Attributes.ATTACK_DAMAGE) != 6.0)
            helper.fail("a galinha de batalha tem quarenta de vida, vinte de armadura e seis de golpe");
        if (vaca.getAttributeValue(Attributes.MAX_HEALTH) != 50.0 || vaca.getAttributeValue(Attributes.ARMOR) != 15.0
                || vaca.getAttributeValue(Attributes.ATTACK_DAMAGE) != 10.0)
            helper.fail("a vaca do inferno tem cinquenta de vida, quinze de armadura e dez de golpe");
        if (ArcanaMobs.magicLevel(aldeão) != 37 || ArcanaMobs.mana(aldeão) != Mana.maxManaFor(37))
            helper.fail("o Aldeão Mago é de nível trinta e sete, de mana cheia");
        if (!ArcanaEntities.HECATE.builtInRegistryHolder().is(EntityTypeTags.BURN_IN_DAYLIGHT))
            helper.fail("a Hécate queima ao sol");
        helper.succeed();
    }

    /** O livro escolhe o tomo na mão: Água, Gelo e Ar para a Luz; Raio, Fogo e o neutro para as Trevas. */
    @GameTest
    public void theBookPicksTheTome(GameTestHelper helper) {
        LightMageEntity luz = quieto(helper, ArcanaEntities.LIGHT_MAGE, MEIO);
        DarkMageEntity trevas = quieto(helper, ArcanaEntities.DARK_MAGE, MEIO);
        Affinity[] daLuz = {Affinity.WATER, Affinity.ICE, Affinity.AIR};
        Affinity[] dasTrevas = {Affinity.LIGHTNING, Affinity.FIRE, Affinity.NONE};
        for (int livro = 0; livro < 3; livro++) {
            luz.setLivro(livro);
            trevas.setLivro(livro);
            if (!luz.getMainHandItem().is(ArcanaItems.AFFINITY_TOMES.get(daLuz[livro])))
                helper.fail("o Mago da Luz de livro " + livro + " segura o tomo de " + daLuz[livro]);
            if (!trevas.getMainHandItem().is(ArcanaItems.AFFINITY_TOMES.get(dasTrevas[livro])))
                helper.fail("o Mago das Trevas de livro " + livro + " segura o tomo de " + dasTrevas[livro]);
        }
        if (luz.pele() < 1 || luz.pele() > 12 || trevas.pele() < 1 || trevas.pele() > 10)
            helper.fail("as peles vão de 1 a 12 e de 1 a 10");
        helper.succeed();
    }

    /** O Bando de Magos: sem o Talento, nada; fraco demais, recusa; forte, entra; e falando de novo, sai. */
    @GameTest
    public void theLightMageJoinsAndLeavesTheParty(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        LightMageEntity mago = quieto(helper, ArcanaEntities.LIGHT_MAGE, MEIO);
        mago.setMagicLevel(10);
        sabe(quem, 30);
        fala(mago, quem);
        if (Summons.éInvocado(mago)) helper.fail("sem o Bando de Magos ele não entra");
        sabe(quem, 14, Talents.MAGE_BAND_1);
        fala(mago, quem);
        if (Summons.éInvocado(mago)) helper.fail("com nível 14 é fraco demais para um mago de nível 10");
        sabe(quem, 15, Talents.MAGE_BAND_1);
        fala(mago, quem);
        if (!Summons.éInvocado(mago) || Summons.donoDe(level, mago) != quem) helper.fail("com nível 15 ele entra no bando");
        fala(mago, quem);
        if (Summons.éInvocado(mago)) helper.fail("falando de novo, ele sai");
        if (!mago.isAlive()) helper.fail("e sai vivo");
        helper.succeed();
    }

    /** O Bando II: o mago faz elo de mana com o dono, e o elo paga com a mana dele; ao sair, o elo se desfaz. */
    @GameTest(maxTicks = 100)
    public void theSecondBandLinksTheMagesMana(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO).add(1.5, 0, 0)));
        LightMageEntity mago = helper.spawn(ArcanaEntities.LIGHT_MAGE, MEIO);
        mago.setMagicLevel(10);
        sabe(quem, 30, Talents.MAGE_BAND_1, Talents.MAGE_BAND_2);
        fala(mago, quem);
        helper.succeedWhen(() -> {
            helper.assertTrue(ManaLinks.of(quem).tem(mago.getUUID()), "o mago fez o elo");
            float tinha = mago.mana();
            helper.assertTrue(ManaLinks.extra(level, quem) == tinha, "o elo põe a mana do mago ao alcance");
            float falta = ManaLinks.paga(level, quem, 30.0f);
            helper.assertTrue(falta == 0.0f && mago.mana() == tinha - 30.0f, "e paga com ela: " + mago.mana());
            mago.leaveParty();
            helper.assertFalse(ManaLinks.of(quem).tem(mago.getUUID()), "ao sair do bando o elo se desfaz");
        });
    }

    /** Uma pessoa sem o Bando II não ganha elo, e um bicho sem mana não pode fazer elo. */
    @GameTest
    public void onlyManaHoldersLink(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        LivingEntity porco = quieto(helper, EntityTypes.PIG, MEIO);
        LightMageEntity mago = quieto(helper, ArcanaEntities.LIGHT_MAGE, MEIO);
        var elo = ArcanaMobs.spell(Shapes.TOUCH, Essences.MANA_LINK);
        if (Essences.MANA_LINK.onEntity(helper.getLevel(), elo, porco, quem)) helper.fail("um porco não tem mana para emprestar");
        if (!Essences.MANA_LINK.onEntity(helper.getLevel(), elo, mago, quem)) helper.fail("o mago tem");
        helper.succeed();
    }

    /**
     * A Invocação de galinha com Dano e Pressa chama a galinha de batalha; a de vaca com Dano e Distorção Astral,
     * a vaca do inferno; sem o Dano, o bicho de sempre.
     */
    @GameTest
    public void theInvocationSwapsChickenAndCow(GameTestHelper helper) {
        Spell galinha = new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.SUMMON, Essences.HASTE),
                List.of(Modifiers.DAMAGE), Map.of("summon", CrystalPhylacteryItem.signal(EntityTypes.CHICKEN)))));
        Spell vaca = new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.SUMMON, Essences.ASTRAL_DISTORTION),
                List.of(Modifiers.DAMAGE), Map.of())));
        Spell semDano = new Spell(List.of(new Spell.Stage(Shapes.TOUCH, List.of(Essences.SUMMON, Essences.HASTE), List.of(), Map.of())));
        if (Essences.especial(galinha, EntityTypes.CHICKEN) != ArcanaEntities.BATTLE_CHICKEN) helper.fail("galinha vira de batalha");
        if (Essences.especial(vaca, EntityTypes.COW) != ArcanaEntities.HELL_COW) helper.fail("vaca vira do inferno");
        if (Essences.especial(vaca, EntityTypes.CHICKEN) != EntityTypes.CHICKEN) helper.fail("galinha com Distorção fica galinha");
        if (Essences.especial(semDano, EntityTypes.CHICKEN) != EntityTypes.CHICKEN) helper.fail("sem o Dano fica galinha");

        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        BlockPos chão = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.assertTrue(Essences.SUMMON.onBlock(helper.getLevel(), galinha, quem, chão, Direction.UP,
                Vec3.atCenterOf(chão).add(0, 0.5, 0)), "a Invocação pegou");
        var veio = helper.getLevel().getEntitiesOfClass(BattleChickenEntity.class, new AABB(chão).inflate(3));
        helper.assertTrue(veio.size() == 1 && Summons.éInvocado(veio.getFirst()), "veio uma galinha de batalha invocada");
        helper.succeed();
    }

    /** Nenhum golpe tira mais de dez da vaca do inferno. */
    @GameTest
    public void theHellCowCapsTheDamage(GameTestHelper helper) {
        HellCowEntity vaca = quieto(helper, ArcanaEntities.HELL_COW, MEIO);
        vaca.hurtServer(helper.getLevel(), helper.getLevel().damageSources().magic(), 40.0f);
        if (vaca.getHealth() < 40.0f) helper.fail("tirou mais de dez: ficou com " + vaca.getHealth());
        if (vaca.getHealth() >= 50.0f) helper.fail("e algum tirou");
        helper.succeed();
    }

    /** A galinha de batalha nunca se fere na queda. */
    @GameTest
    public void theBattleChickenTakesNoFallDamage(GameTestHelper helper) {
        BattleChickenEntity galinha = quieto(helper, ArcanaEntities.BATTLE_CHICKEN, MEIO);
        galinha.causeFallDamage(30.0, 1.0f, helper.getLevel().damageSources().fall());
        if (galinha.getHealth() < galinha.getMaxHealth()) helper.fail("caiu e se feriu");
        helper.succeed();
    }

    /**
     * As ofertas do Aldeão Mago: sempre por esmeraldas, só o que a tabela do original tem, e no preço dela; ele
     * nasce com de uma a quatro.
     */
    @GameTest
    public void theMageVillagerSellsTheOriginalTable(GameTestHelper helper) {
        Map<Item, int[]> preços = new java.util.HashMap<>();
        preços.put(ArcanaItems.MATERIALS.get("arcane_ash"), new int[]{2, 4});
        for (var par : ArcanaItems.ESSENCES.entrySet()) {
            preços.put(par.getValue(), par.getKey().equals("high_essence_core") ? new int[]{11, 15} : new int[]{4, 6});
        }
        preços.put(ArcanaItems.FOCI.get("focus_lesser"), new int[]{2, 4});
        preços.put(ArcanaItems.FOCI.get("focus_greater"), new int[]{4, 10});
        for (String foco : List.of("focus_standard", "focus_charge", "focus_mana", "focus_player", "focus_item", "focus_creature",
                "focus_monster")) {
            preços.put(ArcanaItems.FOCI.get(foco), new int[]{4, 6});
        }
        for (Item peça : List.of(ArcanaItems.MAGE_HOOD, ArcanaItems.MAGE_ROBES, ArcanaItems.MAGE_LEGGINGS, ArcanaItems.MAGE_BOOTS))
            preços.put(peça, new int[]{4, 8});
        for (Item peça : List.of(ArcanaItems.BATTLEMAGE_HOOD, ArcanaItems.BATTLEMAGE_ARMOR, ArcanaItems.BATTLEMAGE_LEGGINGS,
                ArcanaItems.BATTLEMAGE_BOOTS))
            preços.put(peça, new int[]{8, 16});
        preços.put(ArcanaBlocks.SEER_STONE.asItem(), new int[]{1, 1});
        Set<Item> viu = new java.util.HashSet<>();
        var sorte = net.minecraft.util.RandomSource.create(18L);
        for (int i = 0; i < 600; i++) {
            MerchantOffer oferta = MageVillagerEntity.offer(sorte);
            if (oferta == null) {
                helper.fail("toda oferta sai");
                return;
            }
            Item item = oferta.getResult().getItem();
            int[] faixa = preços.get(item);
            if (faixa == null) {
                helper.fail("a tabela não vende " + item);
                return;
            }
            int preço = oferta.getBaseCostA().getCount();
            if (!oferta.getBaseCostA().is(Items.EMERALD) || preço < faixa[0] || preço > faixa[1])
                helper.fail(item + " custa de " + faixa[0] + " a " + faixa[1] + " esmeraldas, saiu " + preço);
            viu.add(item);
        }
        for (Item tem : List.of(ArcanaItems.MATERIALS.get("arcane_ash"), ArcanaItems.FOCI.get("focus_lesser"), ArcanaItems.MAGE_ROBES,
                ArcanaBlocks.SEER_STONE.asItem())) {
            if (!viu.contains(tem)) helper.fail("em seiscentas, a tabela sempre mostra " + tem);
        }
        MageVillagerEntity aldeão = quieto(helper, ArcanaEntities.MAGE_VILLAGER, MEIO);
        int quantas = aldeão.getOffers().size();
        if (quantas < 1 || quantas > 4) helper.fail("ele tem de uma a quatro ofertas, tem " + quantas);
        helper.succeed();
    }

    /** O chifre da aba já vem com Alma Presa e Aspecto Flamejante III. */
    @GameTest
    public void theHornComesEnchanted(GameTestHelper helper) {
        ItemStack chifre = ArcanaItems.hellCowHorn(helper.getLevel().registryAccess());
        var encantos = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        if (chifre.getEnchantments().getLevel(encantos.getOrThrow(Enchantments.FIRE_ASPECT)) != 3)
            helper.fail("Aspecto Flamejante III");
        if (!Imbuements.soulbound(chifre)) helper.fail("e Alma Presa");
        helper.succeed();
    }

    @GameTest
    public void theSpawnEggsSpawnTheRightMob(GameTestHelper helper) {
        for (EntityType<?> tipo : List.of(ArcanaEntities.HECATE, ArcanaEntities.MAGE_VILLAGER, ArcanaEntities.LIGHT_MAGE,
                ArcanaEntities.DARK_MAGE, ArcanaEntities.HELL_COW)) {
            String nome = BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg";
            var item = BuiltInRegistries.ITEM.getValue(Thaumcraft.id(nome));
            if (!(item instanceof SpawnEggItem)) {
                helper.fail("falta o ovo " + nome);
                return;
            }
            if (!SpawnEggItem.spawnsEntity(new ItemStack(item), tipo)) helper.fail("o ovo " + nome + " põe outro bicho");
        }
        if (BuiltInRegistries.ITEM.containsKey(Thaumcraft.id("battle_chicken_spawn_egg"))) helper.fail("a galinha de batalha não tinha ovo");
        helper.succeed();
    }

    /**
     * O que cada um larga morto por gente: os magos, runas, papel e às vezes um livro; a Hécate, rara essência do
     * Fim; a vaca, raro diamante ou esmeralda e, mais raro, o chifre encantado. Sem gente, os magos não largam nada.
     */
    @GameTest
    public void theyDropWhatTheOriginalDropped(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        for (EntityType<? extends Mob> tipo : List.of(ArcanaEntities.LIGHT_MAGE, ArcanaEntities.DARK_MAGE)) {
            Mob mago = quieto(helper, tipo, MEIO);
            int papel = 0, livro = 0, runa = 0;
            for (int i = 0; i < 200; i++) {
                for (ItemStack c : larga(level, mago, quem)) {
                    if (c.is(Items.PAPER)) papel++;
                    if (c.is(Items.BOOK)) livro++;
                    if (ArcanaItems.RUNES.containsValue(c.getItem())) runa++;
                }
            }
            if (papel < 15 || papel > 70) helper.fail(tipo + " larga papel uma vez em cinco, deu " + papel + " em 200");
            if (livro < 1 || livro > 30) helper.fail(tipo + " larga livro uma vez em vinte, deu " + livro + " em 200");
            if (runa == 0) helper.fail(tipo + " larga runas");
            for (int i = 0; i < 40; i++) {
                if (!larga(level, mago, null).isEmpty()) helper.fail(tipo + " não larga nada se ninguém o matou");
            }
        }
        Mob hécate = quieto(helper, ArcanaEntities.HECATE, MEIO);
        int ender = 0;
        for (int i = 0; i < 400; i++) {
            if (larga(level, hécate, quem).stream().anyMatch(c -> c.is(ArcanaItems.ESSENCES.get("ender_essence")))) ender++;
        }
        if (ender == 0 || ender > 40) helper.fail("a Hécate larga essência do Fim rara, deu " + ender + " em 400");
        Mob vaca = quieto(helper, ArcanaEntities.HELL_COW, MEIO);
        int pedras = 0, chifres = 0;
        var encantos = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (int i = 0; i < 400; i++) {
            for (ItemStack c : larga(level, vaca, quem)) {
                if (c.is(Items.DIAMOND) || c.is(Items.EMERALD)) pedras++;
                if (c.is(ArcanaItems.HELL_COW_HORN)) {
                    chifres++;
                    if (c.getEnchantments().getLevel(encantos.getOrThrow(Enchantments.FIRE_ASPECT)) != 3 || !Imbuements.soulbound(c))
                        helper.fail("o chifre sai encantado");
                }
            }
        }
        if (pedras == 0 || pedras > 40) helper.fail("a vaca larga diamante ou esmeralda rara, deu " + pedras + " em 400");
        if (chifres > 20) helper.fail("o chifre sai uma vez em cem, deu " + chifres + " em 400");
        for (EntityType<? extends Mob> nada : List.of(ArcanaEntities.BATTLE_CHICKEN, ArcanaEntities.MAGE_VILLAGER)) {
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
        return tabela.getRandomItems(params);
    }
}
