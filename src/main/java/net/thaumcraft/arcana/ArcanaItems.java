package net.thaumcraft.arcana;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** As coisas do Ars Arcana. */
public final class ArcanaItems {
    private static final List<Item> ORDER = new ArrayList<>();

    public static final ResourceKey<CreativeModeTab> TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Thaumcraft.id("arcana"));

    /**
     * O <b>Feitiço</b>: a frase escrita, pronta a lançar.
     *
     * <p>Ele não empilha, porque não há dois iguais — o que ele é depende do que lhe escreveram dentro.
     */
    public static final Item SPELL = register("spell", properties ->
            new SpellItem(properties.stacksTo(1)));

    /**
     * <b>As peças de feitiço</b>: uma por palavra da gramática, as {@code ItemSpellPart} do original.
     *
     * <p>Elas não fazem nada na mão. O que elas servem é para ser escritas numa frase, na Mesa de Inscrição,
     * e é lá que viram feitiço. São elas que a árvore de perícias do original dá a quem aprende — e, até a
     * árvore existir, a aba do criativo as dá todas.
     *
     * <p>A ordem é a da gramática, e não a do alfabeto: primeiro as Formas, depois as Essências, depois os
     * Modificadores. É como se lê uma frase.
     */
    public static final java.util.Map<SpellPart, Item> PARTS = new java.util.LinkedHashMap<>();

    /** Uma peça pelo item, ou nada. */
    public static SpellPart partOf(Item qual) {
        return qual instanceof SpellPartItem peça ? peça.part() : null;
    }

    /** E o item de uma peça, ou nada. */
    public static Item itemOf(SpellPart qual) {
        if (qual instanceof Talents.Talent) return TALENTS.get(qual);
        return PARTS.get(qual);
    }

    /** O item da Mesa de Inscrição, para se poder pô-la no mundo. */
    public static final Item INSCRIPTION_TABLE = register("inscription_table", properties ->
            new net.minecraft.world.item.BlockItem(ArcanaBlocks.INSCRIPTION_TABLE, properties));

    /** O item do Óculus. */
    public static final Item OCCULUS = register("occulus", properties ->
            new net.minecraft.world.item.BlockItem(ArcanaBlocks.OCCULUS, properties));

    /**
     * Os <b>Focos</b>: as lentes que mudam o que uma máquina faz.
     *
     * <p>Três de <b>grau</b> — Menor (1), Foco (1) e Maior (2) —, dois de <b>máquina</b> — de Mana e de
     * Carga — e quatro de <b>mira</b> — de Monstro, de Criatura, de Item e de <b>Gente</b>.
     *
     * <p><b>Falta um, e é por dependência:</b> o <b>Foco de Flicker</b> pede os Flickers, e entra com eles. O
     * de Gente entrou com o Refinador, que faz a Essência de Vida que ele pede.
     */
    public static final java.util.Map<String, Item> FOCI = new java.util.LinkedHashMap<>();

    private static void registerFoci() {
        foco("focus_lesser", 1, null);
        foco("focus_standard", 1, null);
        foco("focus_greater", 2, null);
        foco("focus_mana", 0, null);
        foco("focus_charge", 0, null);
        // os de mira: o original filtra por classe de bicho, e a classe de 2014 vira uma pergunta
        foco("focus_monster", 0, quem -> quem instanceof net.minecraft.world.entity.monster.Enemy);
        foco("focus_creature", 0, quem -> quem instanceof net.minecraft.world.entity.PathfinderMob);
        foco("focus_item", 0, quem -> quem instanceof net.minecraft.world.entity.item.ItemEntity);
        foco("focus_player", 0, quem -> quem instanceof net.minecraft.world.entity.player.Player);
    }

    private static void foco(String nome, int grau,
                             java.util.function.Predicate<net.minecraft.world.entity.Entity> mira) {
        FOCI.put(nome, register(nome, properties ->
                new net.thaumcraft.arcana.machine.FocusItem(properties.stacksTo(1), grau, mira)));
    }

    /**
     * A <b>Chave de Cristal</b>: a única maneira de desenhar a rede de Etherium.
     *
     * <p>Toca-se na fonte e depois na máquina. Não empilha, porque leva um lugar guardado dentro.
     */
    public static final Item CRYSTAL_WRENCH = register("crystal_wrench", properties ->
            new net.thaumcraft.arcana.machine.CrystalWrenchItem(properties.stacksTo(1)));

    /**
     * A <b>Vela de Proteção</b>: vai nos cantos das figuras de corrupção e de purificação, e procura um bloco.
     * Dura dezoito mil batidas na mão.
     */
    public static final Item WARDING_CANDLE = register("warding_candle", properties ->
            new net.thaumcraft.arcana.machine.WardingCandleItem(properties
                    .durability(net.thaumcraft.arcana.machine.WardingCandleItem.DURATION)));

    /** O <b>Giz de Mago</b>: cinquenta riscos, e cada um deles sorteado entre dezesseis. */
    public static final Item WIZARD_CHALK = register("wizard_chalk", properties ->
            new net.thaumcraft.arcana.machine.ChalkItem(properties
                    .stacksTo(1)
                    .durability(net.thaumcraft.arcana.machine.ChalkItem.USES)));

    /**
     * Os <b>nove materiais</b> do ramo: o {@code ItemOre} da 1.4.0.009, que eram nove metadados de um item
     * só, na ordem em que ele os numera.
     *
     * <p>Quatro saem do chão — a <b>quimerita</b>, o <b>topázio azul</b>, a <b>pedra-da-lua</b> e a
     * <b>pedra-do-sol</b>. Dois saem do forno — o <b>pó de vinteum</b>, que é o minério fundido, e a
     * <b>cinza arcana</b>, duas de cada <b>composto arcano</b>, que por sua vez se fabrica. A <b>gordura
     * animal</b> cai de porco. E o <b>vinteum purificado</b>, veja-se o {@link #PURIFIED_VINTEUM}.
     */
    public static final java.util.Map<String, Item> MATERIALS = new java.util.LinkedHashMap<>();

    /**
     * O <b>Vinteum Purificado</b>, e o buraco que ele tem no original.
     *
     * <p>Ele é ingrediente de quatro coisas — o embutido de ouro, os óculos magitécnicos, a Poção de Mana
     * Lendária e o Catalisador de Vínculo — e <b>nada no 1.4.0.009 o produz</b>: não há receita, não há
     * fundição, não há queda, não há baú. Quem joga o Ars Magica 2 daquela versão só o tem em criativo ou
     * vindo de outro mod.
     *
     * <p>Fica como está. Inventar-lhe uma receita seria escrever um mod em vez de portar um, e o lugar de
     * dizer isto é aqui e no {@code PORTE.md} — não numa receita que o original não tem.
     */
    public static Item PURIFIED_VINTEUM;

    private static void registerMaterials() {
        for (String qual : new String[]{"vinteum_dust", "arcane_compound", "arcane_ash", "purified_vinteum",
                "chimerite", "blue_topaz", "sunstone", "moonstone", "animal_fat"}) {
            MATERIALS.put(qual, register(qual, Item::new));
        }
        PURIFIED_VINTEUM = MATERIALS.get("purified_vinteum");

        register("cerublossom", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.CERUBLOSSOM, properties.useBlockDescriptionPrefix()));
        register("desert_nova", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.DESERT_NOVA, properties.useBlockDescriptionPrefix()));
        register("magic_wall", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.MAGIC_WALL, properties.useBlockDescriptionPrefix()));
        register("arcane_reconstructor", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.ARCANE_RECONSTRUCTOR, properties.useBlockDescriptionPrefix()));
        register("arcane_deconstructor", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.ARCANE_DECONSTRUCTOR, properties.useBlockDescriptionPrefix()));
        register("calefactor", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.CALEFACTOR, properties.useBlockDescriptionPrefix()));
        register("black_aurem", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.BLACK_AUREM, properties.useBlockDescriptionPrefix()));
        register("celestial_prism", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.CELESTIAL_PRISM, properties.useBlockDescriptionPrefix()));
        register("essence_conduit", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.ESSENCE_CONDUIT, properties.useBlockDescriptionPrefix()));
        register("mana_battery", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.MANA_BATTERY, properties.useBlockDescriptionPrefix()));
        register("obelisk", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.OBELISK, properties.useBlockDescriptionPrefix()));

        for (var entrada : ArcanaBlocks.ORES.entrySet()) {
            register(entrada.getKey() + "_ore", properties -> new net.minecraft.world.item.BlockItem(
                    entrada.getValue(), properties.useBlockDescriptionPrefix()));
        }
        for (var entrada : ArcanaBlocks.MATERIAL_BLOCKS.entrySet()) {
            register(entrada.getKey() + "_block", properties -> new net.minecraft.world.item.BlockItem(
                    entrada.getValue(), properties.useBlockDescriptionPrefix()));
        }
    }

    /**
     * As <b>treze Essências</b>: o {@code ItemEssence} da 1.4.0.009, que eram treze metadados de um item só,
     * na ordem em que ele os numera.
     *
     * <p>Saem todas do <b>Refinador</b>. Dez são de um elemento — arcana, terra, ar, fogo, água, natureza,
     * gelo, relâmpago, vida e ender —, e as três de cima juntam-nas: o <b>Núcleo Base</b> junta as quatro
     * dos elementos antigos, o <b>Núcleo Superior</b> outras quatro, e a <b>Essência Pura</b> junta os dois
     * núcleos com vida, ender e um diamante.
     */
    public static final java.util.Map<String, Item> ESSENCES = new java.util.LinkedHashMap<>();

    /**
     * O <b>Cristal do Déficit</b>: o {@code ItemDeficitCrystal}. Faz-se na bancada — diamante, cinza arcana e
     * olho de ender — ou no Refinador; é a peça do meio do Desconstrutor Arcano.
     */
    public static Item DEFICIT_CRYSTAL;

    /** O <b>balde de Etherium Líquido</b>: devolve o balde e é combustível do Obelisco. */
    public static Item BUCKET_LIQUID_ETHERIUM;

    private static void registerEssences() {
        for (String qual : new String[]{"arcane_essence", "earth_essence", "air_essence", "fire_essence",
                "water_essence", "nature_essence", "ice_essence", "lightning_essence", "life_essence",
                "ender_essence", "pure_essence", "high_essence_core", "base_essence_core"}) {
            ESSENCES.put(qual, register(qual, Item::new));
        }
        DEFICIT_CRYSTAL = register("deficit_crystal", Item::new);
        BUCKET_LIQUID_ETHERIUM = register("bucket_liquid_etherium", properties ->
                new net.minecraft.world.item.BucketItem(ArcanaFluids.LIQUID_ETHERIUM, properties
                        .craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));

        // a madeira-de-bruxa e as flores
        for (net.minecraft.world.level.block.Block bloco : new net.minecraft.world.level.block.Block[]{
                ArcanaBlocks.WITCHWOOD_LOG, ArcanaBlocks.WITCHWOOD_LEAVES, ArcanaBlocks.WITCHWOOD_PLANKS,
                ArcanaBlocks.WITCHWOOD_SLAB, ArcanaBlocks.WITCHWOOD_STAIRS, ArcanaBlocks.WITCHWOOD_SAPLING,
                ArcanaBlocks.AUM, ArcanaBlocks.TARMA_ROOT, ArcanaBlocks.ESSENCE_REFINER}) {
            register(BuiltInRegistries.BLOCK.getKey(bloco).getPath(), properties ->
                    new net.minecraft.world.item.BlockItem(bloco, properties.useBlockDescriptionPrefix()));
        }
        // a Wakebloom põe-se em cima da água, como o nenúfar
        register("wakebloom", properties -> new net.minecraft.world.item.PlaceOnFluidBlockItem(
                ArcanaBlocks.WAKEBLOOM, properties.useBlockDescriptionPrefix()));
    }

    /**
     * As <b>ferramentas vinculadas</b>: um feitiço que virou ferramenta.
     *
     * <p>Elas não se fabricam — quem as faz é a Forma do Vínculo, e quem as desfaz é a mana acabar. Não
     * empilham, porque cada uma leva dentro de si o feitiço que era.
     */
    /**
     * Os <b>Catalisadores de Vínculo</b>: o {@code ItemBindingCatalyst}, que eram seis metadados de um item.
     * O Vínculo pede um no fim da receita, e é ele que escolhe a ferramenta.
     */
    public static final java.util.Map<BoundToolItem.Kind, Item> BINDING_CATALYSTS =
            new java.util.EnumMap<>(BoundToolItem.Kind.class);

    /** O <b>Pergaminho de Feitiço</b>: jogado no Altar de Criação, ele fecha o feitiço. */
    public static Item SPELL_PARCHMENT;

    public static final java.util.Map<BoundToolItem.Kind, Item> BOUND =
            new java.util.EnumMap<>(BoundToolItem.Kind.class);

    private static void registerBound() {
        for (BoundToolItem.Kind qual : BoundToolItem.Kind.values()) {
            // o arco é de outra classe, porque um arco do jogo tem de herdar o BowItem
            Item item = qual == BoundToolItem.Kind.BOW
                    ? register(qual.id(), properties -> new BoundBowItem(properties.stacksTo(1)))
                    : register(qual.id(), properties -> new BoundToolItem(feitio(qual, properties), qual));
            BOUND.put(qual, item);
        }
        // os Catalisadores de Vínculo: o último reagente do Vínculo no Altar de Criação, um por ferramenta
        for (BoundToolItem.Kind qual : BoundToolItem.Kind.values()) {
            BINDING_CATALYSTS.put(qual, register("binding_catalyst_" + qual.name().toLowerCase(java.util.Locale.ROOT), Item::new));
        }
        SPELL_PARCHMENT = register("spell_parchment", Item::new);
    }

    /**
     * O feitio de cada ferramenta vinculada: o metal, o que ela quebra e o quanto ela bate.
     *
     * <p>Os metais são os do original — diamante para a picareta, o machado e a espada, ferro para a pá, e
     * pedra para a enxada —, e é o metal que decide quanto ela custa de manter.
     *
     * <p>Quem monta isto é o {@code ToolMaterial} do jogo, e não uma peça escrita à mão: ele sabe esperar as
     * etiquetas de bloco carregarem, que na hora de registrar um item ainda não existem.
     */
    private static Item.Properties feitio(BoundToolItem.Kind qual, Item.Properties properties) {
        // ela não se gasta: o que a mantém é a mana, e por isso não tem durabilidade nenhuma
        Item.Properties nua = properties.stacksTo(1);

        return switch (qual) {
            case PICKAXE -> net.minecraft.world.item.ToolMaterial.DIAMOND.applyToolProperties(
                    nua, net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE, 1.0f, -2.8f, 0.0f);
            case AXE -> net.minecraft.world.item.ToolMaterial.DIAMOND.applyToolProperties(
                    nua, net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE, 5.0f, -3.0f, 0.0f);
            case SWORD -> net.minecraft.world.item.ToolMaterial.DIAMOND.applySwordProperties(
                    nua, 3.0f, -2.4f);
            case SHOVEL -> net.minecraft.world.item.ToolMaterial.IRON.applyToolProperties(
                    nua, net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL, 1.5f, -3.0f, 0.0f);
            case HOE -> net.minecraft.world.item.ToolMaterial.STONE.applyToolProperties(
                    nua, net.minecraft.tags.BlockTags.MINEABLE_WITH_HOE, -1.0f, -2.0f, 0.0f);
            // o arco não passa por aqui: ele é do BoundBowItem, e um arco não tem feitio de ferramenta
            case BOW -> nua;
        };
    }
    private static void registerParts() {
        for (SpellPart.Shape forma : SpellParts.shapes()) part(forma);
        for (SpellPart.Essence essência : SpellParts.essences()) part(essência);
        for (SpellPart.Modifier mod : SpellParts.modifiers()) part(mod);
    }

    // ------------------------------------------------------------------ a mana de beber e de comer

    /** As cinco <b>Poções de Mana</b>, da menor à lendária. */
    public static final java.util.Map<ManaPotionItem.Tier, Item> MANA_POTIONS =
            new java.util.EnumMap<>(ManaPotionItem.Tier.class);
    /** E os cinco <b>Feixes</b>, de três poções cada. */
    public static final java.util.Map<ManaPotionItem.Tier, Item> MANA_POTION_BUNDLES =
            new java.util.EnumMap<>(ManaPotionItem.Tier.class);
    /** O <b>Bolo de Mana</b>, o <b>Martini de Mana</b> e a <b>Poção de Etherium Infundido</b>. */
    public static Item MANA_CAKE;
    public static Item MANA_MARTINI;
    public static Item INFUSED_ETHERIUM_POTION;

    private static void registerMana() {
        var bebida = net.minecraft.world.item.component.Consumables.defaultDrink().build();
        for (ManaPotionItem.Tier qual : ManaPotionItem.Tier.values()) {
            MANA_POTIONS.put(qual, register("mana_potion_" + qual.name, properties ->
                    new ManaPotionItem(properties.stacksTo(1)
                            .component(net.minecraft.core.component.DataComponents.CONSUMABLE, bebida)
                            .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                            .usingConvertsTo(net.minecraft.world.item.Items.GLASS_BOTTLE), qual)));
        }
        for (ManaPotionItem.Tier qual : ManaPotionItem.Tier.values()) {
            MANA_POTION_BUNDLES.put(qual, register("mana_potion_bundle_" + qual.name, properties ->
                    new ManaPotionBundleItem(properties.durability(ManaPotionBundleItem.USES)
                            .component(net.minecraft.core.component.DataComponents.CONSUMABLE, bebida), qual)));
        }
        MANA_CAKE = register("mana_cake", properties -> new Item(properties.food(
                new net.minecraft.world.food.FoodProperties.Builder()
                        .nutrition(3).saturationModifier(0.6f).alwaysEdible().build(),
                net.minecraft.world.item.component.Consumables.defaultFood().onConsume(
                        new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
                                new net.minecraft.world.effect.MobEffectInstance(ArcanaEffects.MANA_REGEN, 600, 0)))
                        .build())));
        MANA_MARTINI = register("mana_martini", properties -> new ManaMartiniItem(properties.food(
                new net.minecraft.world.food.FoodProperties.Builder()
                        .nutrition(0).saturationModifier(0.0f).alwaysEdible().build(),
                net.minecraft.world.item.component.Consumables.defaultDrink().onConsume(
                        new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
                                new net.minecraft.world.effect.MobEffectInstance(
                                        ArcanaEffects.BURNOUT_REDUCTION, 300, 0)))
                        .build())));
        INFUSED_ETHERIUM_POTION = register("infused_etherium_potion", properties ->
                new InfusedEtheriumPotionItem(properties.stacksTo(1)
                        .component(net.minecraft.core.component.DataComponents.CONSUMABLE, bebida)
                        .usingConvertsTo(net.minecraft.world.item.Items.GLASS_BOTTLE)));
    }

    /** O <b>Jarro de Flicker</b> vazio, e um cheio para cada afinidade. */
    public static Item FLICKER_JAR;
    public static final java.util.Map<Affinity, Item> FLICKER_JARS = new java.util.EnumMap<>(Affinity.class);
    /** Os treze <b>Focos de Flicker</b>, pelo nome do operador. */
    public static final java.util.Map<String, Item> FLICKER_FOCI = new java.util.LinkedHashMap<>();
    /** A <b>Runa em branco</b> e as dezesseis <b>Runas</b> coloridas, que são de muitas receitas. */
    public static Item RUNE_BLANK;
    public static final java.util.Map<net.minecraft.world.item.DyeColor, Item> RUNES =
            new java.util.EnumMap<>(net.minecraft.world.item.DyeColor.class);

    private static void registerFlickers() {
        FLICKER_JAR = register("flicker_jar", Item::new);
        for (Affinity qual : Affinity.values()) {
            if (qual == Affinity.NONE) continue;
            FLICKER_JARS.put(qual, register("flicker_jar_" + qual.name().toLowerCase(java.util.Locale.ROOT),
                    properties -> new Item(properties.stacksTo(1))));
        }
        for (String qual : net.thaumcraft.arcana.flicker.FlickerOperators.names()) {
            FLICKER_FOCI.put(qual, register("flicker_focus_" + qual, properties ->
                    new net.thaumcraft.arcana.flicker.FlickerFocusItem(properties.stacksTo(1), qual)));
        }
        RUNE_BLANK = register("rune_blank", Item::new);
        for (net.minecraft.world.item.DyeColor cor : net.minecraft.world.item.DyeColor.values()) {
            RUNES.put(cor, register("rune_" + cor.getSerializedName(), Item::new));
        }
        register("flicker_habitat", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.FLICKER_HABITAT, properties.useBlockDescriptionPrefix()));
        register("flicker_lure", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.FLICKER_LURE, properties.useBlockDescriptionPrefix()));
        for (var entrada : ArcanaBlocks.CRYSTAL_MARKERS.entrySet()) {
            register("crystal_marker_" + entrada.getKey().name, properties -> new net.minecraft.world.item.BlockItem(
                    entrada.getValue(), properties.useBlockDescriptionPrefix()));
        }
    }

    /**
     * Os ícones dos <b>Talentos</b>, que só servem para a árvore os desenhar. Não vão para a aba do criativo e
     * ninguém os recebe: um Talento muda quem o aprende, e não há nada para segurar.
     */
    public static final java.util.Map<SpellPart, Item> TALENTS = new java.util.LinkedHashMap<>();

    private static void registerTalents() {
        for (Talents.Talent qual : Talents.all()) {
            Identifier id = Thaumcraft.id("talent_" + qual.name());
            Item item = new Item(new Item.Properties().stacksTo(1)
                    .setId(ResourceKey.create(Registries.ITEM, id)));
            Registry.register(BuiltInRegistries.ITEM, id, item);
            TALENTS.put(qual, item);
            net.thaumcraft.registry.TCItems.HIDDEN.add(item);
        }
    }

    private static void part(SpellPart qual) {
        Item item = register("spell_part_" + qual.name(), properties ->
                new SpellPartItem(properties, qual));
        PARTS.put(qual, item);
    }

    /** As peças do <b>mago</b> e do <b>mago guerreiro</b>, e os <b>Óculos Magitécnicos</b>. */
    public static Item MAGE_HOOD, MAGE_ROBES, MAGE_LEGGINGS, MAGE_BOOTS;
    public static Item BATTLEMAGE_HOOD, BATTLEMAGE_ARMOR, BATTLEMAGE_LEGGINGS, BATTLEMAGE_BOOTS;
    public static Item MAGITECH_GOGGLES;

    /** A <b>Pedra-Chave</b>, que abre as fechaduras de runas. */
    public static Item KEYSTONE;
    public static Item RUNE_BAG, ESSENCE_BAG, JOURNAL, MAGITECH_STAFF, WORKBENCH_UPGRADE, CRYSTAL_PHYLACTERY;
    /** O chifre da vaca do inferno: sai com Alma Presa e Aspecto Flamejante III. */
    public static Item HELL_COW_HORN;
    public static final java.util.Map<Affinity, Item> AFFINITY_TOMES = new java.util.EnumMap<>(Affinity.class);
    public static final java.util.Map<SkillTree.Point, Item> INFINITY_ORBS = new java.util.EnumMap<>(SkillTree.Point.class);

    private static Item armor(String nome, net.minecraft.world.item.equipment.ArmorMaterial material,
                              net.minecraft.world.item.equipment.ArmorType tipo,
                              net.thaumcraft.arcana.armor.MageArmor.Set conjunto) {
        return net.thaumcraft.arcana.armor.MageArmor.mark(
                register(nome, properties -> new Item(properties.humanoidArmor(material, tipo))), conjunto);
    }

    private static void registerArmor() {
        var M = net.thaumcraft.arcana.armor.MageArmor.Set.MAGE;
        var B = net.thaumcraft.arcana.armor.MageArmor.Set.BATTLEMAGE;
        var mago = net.thaumcraft.arcana.armor.MageArmor.MAGE;
        var guerreiro = net.thaumcraft.arcana.armor.MageArmor.BATTLEMAGE;
        MAGE_HOOD = armor("mage_hood", mago, net.minecraft.world.item.equipment.ArmorType.HELMET, M);
        MAGE_ROBES = armor("mage_robes", mago, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE, M);
        MAGE_LEGGINGS = armor("mage_leggings", mago, net.minecraft.world.item.equipment.ArmorType.LEGGINGS, M);
        MAGE_BOOTS = armor("mage_boots", mago, net.minecraft.world.item.equipment.ArmorType.BOOTS, M);
        BATTLEMAGE_HOOD = armor("battlemage_hood", guerreiro, net.minecraft.world.item.equipment.ArmorType.HELMET, B);
        BATTLEMAGE_ARMOR = armor("battlemage_armor", guerreiro, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE, B);
        BATTLEMAGE_LEGGINGS = armor("battlemage_leggings", guerreiro, net.minecraft.world.item.equipment.ArmorType.LEGGINGS, B);
        BATTLEMAGE_BOOTS = armor("battlemage_boots", guerreiro, net.minecraft.world.item.equipment.ArmorType.BOOTS, B);
        MAGITECH_GOGGLES = armor("magitech_goggles", net.thaumcraft.arcana.armor.MageArmor.MAGITECH,
                net.minecraft.world.item.equipment.ArmorType.HELMET, net.thaumcraft.arcana.armor.MageArmor.Set.UNIQUE);
        register("imbuement_table", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.IMBUEMENT_TABLE, properties.useBlockDescriptionPrefix()));
    }

    private static void registerKeystones() {
        KEYSTONE = register("keystone", properties -> new net.thaumcraft.arcana.keystone.KeystoneItem(properties.stacksTo(1)));
        register("keystone_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(
                ArcanaBlocks.KEYSTONE_DOOR, properties.useBlockDescriptionPrefix()));
        register("keystone_trapdoor", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.KEYSTONE_TRAPDOOR, properties.useBlockDescriptionPrefix()));
        register("keystone_chest", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.KEYSTONE_CHEST, properties.useBlockDescriptionPrefix()));
        register("keystone_receptacle", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.KEYSTONE_RECEPTACLE, properties.useBlockDescriptionPrefix()));
        register("astral_barrier", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.ASTRAL_BARRIER, properties.useBlockDescriptionPrefix()));
        register("arcane_seer_stone", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.SEER_STONE, properties.useBlockDescriptionPrefix()));
    }

    private static void registerUtility() {
        RUNE_BAG = register("rune_bag", properties -> new net.thaumcraft.arcana.utility.ArcanaBagItem(
                net.thaumcraft.arcana.utility.ArcanaBagItem.Kind.RUNES, properties.stacksTo(1)));
        ESSENCE_BAG = register("essence_bag", properties -> new net.thaumcraft.arcana.utility.ArcanaBagItem(
                net.thaumcraft.arcana.utility.ArcanaBagItem.Kind.ESSENCES, properties.stacksTo(1)));
        JOURNAL = register("journal", properties -> new net.thaumcraft.arcana.utility.JournalItem(properties.stacksTo(1)
                .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
        for (Affinity qual : Affinity.values()) {
            String nome = qual == Affinity.NONE ? "affinity_tome" : "affinity_tome_" + qual.name().toLowerCase(java.util.Locale.ROOT);
            AFFINITY_TOMES.put(qual, register(nome, properties -> new net.thaumcraft.arcana.utility.AffinityTomeItem(qual,
                    properties.stacksTo(16).rarity(net.minecraft.world.item.Rarity.UNCOMMON)
                            .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true))));
        }
        for (SkillTree.Point qual : new SkillTree.Point[]{SkillTree.Point.BLUE, SkillTree.Point.GREEN, SkillTree.Point.RED}) {
            INFINITY_ORBS.put(qual, register("infinity_orb_" + qual.name().toLowerCase(java.util.Locale.ROOT),
                    properties -> new net.thaumcraft.arcana.utility.InfinityOrbItem(qual, properties)));
        }
        MAGITECH_STAFF = register("magitech_staff", properties -> new net.thaumcraft.arcana.utility.MagitechStaffItem(
                properties.stacksTo(1).component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
        register("magicians_workbench", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.MAGICIANS_WORKBENCH, properties.useBlockDescriptionPrefix()));
        WORKBENCH_UPGRADE = register("workbench_upgrade", Item::new);
        register("vinteum_torch", properties -> new net.minecraft.world.item.StandingAndWallBlockItem(ArcanaBlocks.VINTEUM_TORCH,
                ArcanaBlocks.VINTEUM_WALL_TORCH, net.minecraft.core.Direction.DOWN, properties.useBlockDescriptionPrefix()));
        for (net.minecraft.world.level.block.Block bloco : new net.minecraft.world.level.block.Block[]{ArcanaBlocks.EVERSTONE, ArcanaBlocks.ILLUSION_BLOCK, ArcanaBlocks.ETHEREAL_ILLUSION_BLOCK,
                ArcanaBlocks.SLIPSTREAM_GENERATOR, ArcanaBlocks.ARCANE_LECTERN, ArcanaBlocks.CRAFTING_ALTAR,
                ArcanaBlocks.OTHERWORLD_AURA}) {
            register(BuiltInRegistries.BLOCK.getKey(bloco).getPath(), properties -> new net.minecraft.world.item.BlockItem(
                    bloco, properties.useBlockDescriptionPrefix()));
        }
        register("mage_light", properties -> new net.minecraft.world.item.BlockItem(
                ArcanaBlocks.MAGE_LIGHT, properties.useBlockDescriptionPrefix()));
        register("spell_sealed_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(
                ArcanaBlocks.SPELL_SEALED_DOOR, properties.useBlockDescriptionPrefix()));
        CRYSTAL_PHYLACTERY = register("crystal_phylactery", properties -> new net.thaumcraft.arcana.utility.CrystalPhylacteryItem(
                properties.stacksTo(1)));
        for (net.minecraft.world.level.block.Block bloco : new net.minecraft.world.level.block.Block[]{ArcanaBlocks.SUMMONER, ArcanaBlocks.INERT_SPAWNER}) {
            register(BuiltInRegistries.BLOCK.getKey(bloco).getPath(), properties -> new net.minecraft.world.item.BlockItem(
                    bloco, properties.useBlockDescriptionPrefix()));
        }
        // os ovos dos bichos do mundo (fatia 17), na ordem do AMSpawnEgg
        for (net.minecraft.world.entity.EntityType<?> tipo : java.util.List.of(ArcanaEntities.MANA_CREEPER, ArcanaEntities.DRYAD,
                ArcanaEntities.MANA_ELEMENTAL, ArcanaEntities.WATER_ELEMENTAL, ArcanaEntities.EARTH_ELEMENTAL,
                ArcanaEntities.FIRE_ELEMENTAL, ArcanaEntities.DARKLING)) {
            register(BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg",
                    properties -> new net.minecraft.world.item.SpawnEggItem(properties.spawns(tipo)));
        }
        // fatia 18: os magos, a Hécate, o Aldeão Mago e a vaca do inferno (a galinha de batalha não tinha ovo)
        for (net.minecraft.world.entity.EntityType<?> tipo : java.util.List.of(ArcanaEntities.HECATE, ArcanaEntities.MAGE_VILLAGER,
                ArcanaEntities.LIGHT_MAGE, ArcanaEntities.DARK_MAGE, ArcanaEntities.HELL_COW)) {
            register(BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg",
                    properties -> new net.minecraft.world.item.SpawnEggItem(properties.spawns(tipo)));
        }
        HELL_COW_HORN = register("hell_cow_horn", Item::new);
        ORDER.remove(HELL_COW_HORN);
    }

    /** As relíquias dos Guardiões, que entram na aba já com Alma Presa, fora da ORDER. */
    public static final List<Item> RELICS = new ArrayList<>();
    public static Item EARTH_GUARDIAN_ARMOR, WATER_GUARDIAN_ORBS;

    private static Item relic(String nome, String frase, Function<Item.Properties, Item.Properties> ajuste) {
        return relic(nome, properties -> new net.thaumcraft.arcana.boss.GuardianRelicItem(frase, ajuste.apply(properties)));
    }

    private static Item relic(String nome, Function<Item.Properties, Item> fábrica) {
        Item item = register(nome, fábrica);
        ORDER.remove(item);
        RELICS.add(item);
        return item;
    }

    /** Fatia 19: as incrustações, os ovos e as relíquias dos Guardiões. */
    private static void registerGuardians() {
        for (net.minecraft.world.level.block.Block bloco : new net.minecraft.world.level.block.Block[]{
                ArcanaBlocks.REDSTONE_INLAY, ArcanaBlocks.IRON_INLAY, ArcanaBlocks.GOLD_INLAY}) {
            register(BuiltInRegistries.BLOCK.getKey(bloco).getPath(), properties -> new net.minecraft.world.item.BlockItem(
                    bloco, properties.useBlockDescriptionPrefix()));
        }
        for (net.minecraft.world.entity.EntityType<?> tipo : java.util.List.of(ArcanaEntities.EARTH_GUARDIAN, ArcanaEntities.WATER_GUARDIAN)) {
            register(BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg",
                    properties -> new net.minecraft.world.item.SpawnEggItem(properties.spawns(tipo)));
        }
        EARTH_GUARDIAN_ARMOR = relic("earth_guardian_armor", "tc.arcana.relic.earth_guardian_armor",
                properties -> properties.humanoidArmor(net.thaumcraft.arcana.boss.GuardianRelics.EARTH_ARMOR,
                        net.minecraft.world.item.equipment.ArmorType.CHESTPLATE));
        WATER_GUARDIAN_ORBS = relic("water_guardian_orbs", "tc.arcana.relic.water_guardian_orbs",
                properties -> properties.humanoidArmor(net.thaumcraft.arcana.boss.GuardianRelics.WATER_ORBS,
                        net.minecraft.world.item.equipment.ArmorType.LEGGINGS));
        registerGuardians2();
    }

    public static Item NATURE_GUARDIAN_SCYTHE, WINTER_GUARDIAN_ARM, LIGHTNING_CHARM;

    /** Fatia 20: os ovos e as relíquias dos Guardiões da Natureza, do Inverno e do Raio. */
    private static void registerGuardians2() {
        for (net.minecraft.world.entity.EntityType<?> tipo : java.util.List.of(ArcanaEntities.NATURE_GUARDIAN,
                ArcanaEntities.WINTER_GUARDIAN, ArcanaEntities.LIGHTNING_GUARDIAN)) {
            register(BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg",
                    properties -> new net.minecraft.world.item.SpawnEggItem(properties.spawns(tipo)));
        }
        NATURE_GUARDIAN_SCYTHE = relic("nature_guardian_scythe", properties -> new net.thaumcraft.arcana.boss.ThrowableRelicItem(
                "tc.arcana.relic.nature_guardian_scythe", false, properties));
        WINTER_GUARDIAN_ARM = relic("winter_guardian_arm", properties -> new net.thaumcraft.arcana.boss.ThrowableRelicItem(
                "tc.arcana.relic.winter_guardian_arm", true, properties));
        LIGHTNING_CHARM = relic("lightning_charm", properties -> new net.thaumcraft.arcana.boss.LightningCharmItem(
                "tc.arcana.relic.lightning_charm", properties));
        registerGuardians3();
        registerGuardians4();
    }

    public static Item FIRE_GUARDIAN_EARS, AIR_SLED, ARCANE_SPELLBOOK;

    /** Fatia 21: os ovos e as relíquias dos Guardiões do Fogo, do Ar e do Arcano. */
    private static void registerGuardians3() {
        for (net.minecraft.world.entity.EntityType<?> tipo : java.util.List.of(ArcanaEntities.FIRE_GUARDIAN,
                ArcanaEntities.AIR_GUARDIAN, ArcanaEntities.ARCANE_GUARDIAN)) {
            register(BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg",
                    properties -> new net.minecraft.world.item.SpawnEggItem(properties.spawns(tipo)));
        }
        FIRE_GUARDIAN_EARS = relic("fire_guardian_ears", "tc.arcana.relic.fire_guardian_ears",
                properties -> properties.humanoidArmor(net.thaumcraft.arcana.boss.GuardianRelics.FIRE_EARS,
                        net.minecraft.world.item.equipment.ArmorType.HELMET));
        AIR_SLED = relic("air_sled", properties -> new net.thaumcraft.arcana.boss.AirSledItem("tc.arcana.relic.air_sled", properties));
        ARCANE_SPELLBOOK = relic("arcane_spellbook", "tc.arcana.relic.arcane_spellbook",
                properties -> properties.stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC));
    }

    public static Item LIFE_WARD, ENDER_BOOTS;

    /** Fatia 22: os ovos e as relíquias dos Guardiões da Vida e do Fim. */
    private static void registerGuardians4() {
        for (net.minecraft.world.entity.EntityType<?> tipo : java.util.List.of(ArcanaEntities.LIFE_GUARDIAN, ArcanaEntities.ENDER_GUARDIAN)) {
            register(BuiltInRegistries.ENTITY_TYPE.getKey(tipo).getPath() + "_spawn_egg",
                    properties -> new net.minecraft.world.item.SpawnEggItem(properties.spawns(tipo)));
        }
        LIFE_WARD = relic("life_ward", "tc.arcana.relic.life_ward",
                properties -> properties.rarity(net.minecraft.world.item.Rarity.EPIC));
        ENDER_BOOTS = relic("ender_boots", "tc.arcana.relic.ender_boots",
                properties -> properties.humanoidArmor(net.thaumcraft.arcana.boss.GuardianRelics.ENDER_BOOTS,
                        net.minecraft.world.item.equipment.ArmorType.BOOTS));
    }

    /** A relíquia como o {@code soulbindStack} do original: com Alma Presa. */
    public static ItemStack soulbound(Item qual, net.minecraft.core.HolderLookup.Provider registros) {
        ItemStack coisa = new ItemStack(qual);
        registros.lookupOrThrow(Registries.ENCHANTMENT).get(net.thaumcraft.arcana.armor.Imbuements.SOULBOUND_ENCHANTMENT)
                .ifPresent(e -> coisa.enchant(e, 1));
        return coisa;
    }

    private ArcanaItems() {
    }

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        Identifier id = Thaumcraft.id(name);
        Item item = factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
        Registry.register(BuiltInRegistries.ITEM, id, item);
        ORDER.add(item);
        return item;
    }

    /** O chifre como o {@code createItemStack} do original: com Alma Presa e Aspecto Flamejante III. */
    public static ItemStack hellCowHorn(net.minecraft.core.HolderLookup.Provider registros) {
        ItemStack chifre = new ItemStack(HELL_COW_HORN);
        var encantos = registros.lookupOrThrow(Registries.ENCHANTMENT);
        encantos.get(net.thaumcraft.arcana.armor.Imbuements.SOULBOUND_ENCHANTMENT).ifPresent(e -> chifre.enchant(e, 1));
        encantos.get(net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT).ifPresent(e -> chifre.enchant(e, 3));
        return chifre;
    }

    /** O que a aba do ramo mostra, para a prova da aba do mod saber que eles não são dela. */
    public static List<Item> shown() {
        // o chifre entra na aba encantado, fora da ORDER, mas é da aba do ramo do mesmo jeito
        var todos = new ArrayList<>(ORDER);
        todos.add(HELL_COW_HORN);
        todos.addAll(RELICS);
        return List.copyOf(todos);
    }

    public static int count() {
        return ORDER.size();
    }

    /** A aba do criativo do ramo, com um feitiço de cada Forma para se experimentar. */
    public static void init() {
        registerBound();
        registerParts();
        registerMaterials();
        registerEssences();
        registerFoci();
        registerTalents();
        registerMana();
        registerFlickers();
        registerArmor();
        registerKeystones();
        registerUtility();
        registerGuardians();

        CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.thaumcraft.arcana"))
                .icon(() -> new ItemStack(SPELL))
                .displayItems((parameters, output) -> {
                    ORDER.forEach(output::accept);
                    output.accept(hellCowHorn(parameters.holders()));
                    RELICS.forEach(relíquia -> output.accept(soulbound(relíquia, parameters.holders())));
                    net.thaumcraft.arcana.utility.CrystalPhylacteryItem.creativeFull().forEach(output::accept);
                    output.accept(SpellItem.write(new ItemStack(SPELL),
                            Spell.of(Shapes.SELF, Essences.HEAL)));
                    output.accept(SpellItem.write(new ItemStack(SPELL),
                            Spell.of(Shapes.TOUCH, Essences.FIRE_DAMAGE)));
                    output.accept(SpellItem.write(new ItemStack(SPELL),
                            Spell.of(Shapes.TOUCH, Essences.DIG)));
                    output.accept(SpellItem.write(new ItemStack(SPELL),
                            Spell.of(Shapes.AOE, Essences.FROST_DAMAGE)));
                })
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, tab);
    }
}
