package net.thaumcraft.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.world.NodeFeature;

/** O que o mod semeia pelo mundo. */
public final class TCFeatures {
    /** O nó de aura, que nasce sozinho pelo mundo como no original. */
    public static final NodeFeature NODE = feature("node", new NodeFeature());

    public static final ResourceKey<PlacedFeature> NODE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("node"));

    /** A grande-madeira e o pinheiro-de-prata. */
    public static final net.thaumcraft.world.MagicalTreeFeature GREATWOOD = feature("greatwood", new net.thaumcraft.world.MagicalTreeFeature(false));
    public static final net.thaumcraft.world.MagicalTreeFeature SILVERWOOD = feature("silverwood", new net.thaumcraft.world.MagicalTreeFeature(true));

    /** As pérolas de cinzas do deserto. */
    public static final net.thaumcraft.world.CinderpearlFeature CINDERPEARL = feature("cinderpearl", new net.thaumcraft.world.CinderpearlFeature());
    public static final ResourceKey<PlacedFeature> CINDERPEARL_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("cinderpearl"));

    public static final ResourceKey<PlacedFeature> GREATWOOD_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("greatwood"));
    public static final ResourceKey<PlacedFeature> SILVERWOOD_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("silverwood"));

    /** O que os biomas do mod semeiam: vagens de mana, cogumelos-vis, as árvores da Floresta Mágica e as fibras. */
    public static final net.thaumcraft.world.MagicalForestFeatures.ManaPods MANA_PODS = feature("mana_pods", new net.thaumcraft.world.MagicalForestFeatures.ManaPods());
    public static final net.thaumcraft.world.MagicalForestFeatures.Vishrooms VISHROOMS = feature("vishrooms", new net.thaumcraft.world.MagicalForestFeatures.Vishrooms());
    public static final net.thaumcraft.world.MagicalForestFeatures.TallSilverwood TALL_SILVERWOOD = feature("tall_silverwood", new net.thaumcraft.world.MagicalForestFeatures.TallSilverwood());
    public static final net.thaumcraft.world.MagicalForestFeatures.ForestGreatwood FOREST_GREATWOOD = feature("forest_greatwood", new net.thaumcraft.world.MagicalForestFeatures.ForestGreatwood());
    public static final net.thaumcraft.world.MagicalForestFeatures.TaintFibres TAINT_FIBRES = feature("taint_fibres", new net.thaumcraft.world.MagicalForestFeatures.TaintFibres());

    private TCFeatures() {
    }

    /** Registra o tipo da feature: o JSON {@code worldgen/feature} a chama pelo id, e o codec devolve esta mesma. */
    private static <F extends Feature> F feature(String id, F feature) {
        Registry.register(BuiltInRegistries.FEATURE_TYPE, Thaumcraft.id(id), feature.codec());
        return feature;
    }

    /** Os minérios do mod: cinábrio, âmbar e os veios de pedra infundida, como no generateOres. */
    public static final net.thaumcraft.world.ThaumOresFeature THAUM_ORES = feature("thaum_ores", new net.thaumcraft.world.ThaumOresFeature());
    public static final ResourceKey<PlacedFeature> THAUM_ORES_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("thaum_ores"));

    /** Os minérios do Ars Arcana: vinteum, quimerita e topázio na pedra, pedra-do-sol na lava. */
    public static final net.thaumcraft.world.ArcanaOresFeature ARCANA_ORES = feature("arcana_ores", new net.thaumcraft.world.ArcanaOresFeature());
    public static final ResourceKey<PlacedFeature> ARCANA_ORES_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("arcana_ores"));

    /** E a passagem do Nether, que no original é uma linha só: a mesma da pedra-do-sol. */
    public static final net.thaumcraft.world.ArcanaOresFeature.Nether ARCANA_ORES_NETHER = feature("arcana_ores_nether", new net.thaumcraft.world.ArcanaOresFeature.Nether());
    public static final ResourceKey<PlacedFeature> ARCANA_ORES_NETHER_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("arcana_ores_nether"));

    /** As flores do Ars Arcana: a Cerublossom, a Nova do Deserto, a Raiz de Tarma e a Wakebloom, em moitas de oito. */
    public static final net.thaumcraft.world.ArcanaFlowersFeature ARCANA_FLOWERS = feature("arcana_flowers", new net.thaumcraft.world.ArcanaFlowersFeature());
    public static final ResourceKey<PlacedFeature> ARCANA_FLOWERS_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("arcana_flowers"));

    /** A madeira-de-bruxa: a árvore grande e solitária, e as dez de cada pedaço da floresta dela. */
    public static final net.thaumcraft.world.WitchwoodTreeFeature WITCHWOOD_TREE = feature("witchwood_tree", new net.thaumcraft.world.WitchwoodTreeFeature(false));
    public static final ResourceKey<PlacedFeature> WITCHWOOD_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("witchwood_tree"));
    public static final net.thaumcraft.world.WitchwoodTreeFeature WITCHWOOD_FOREST_TREES = feature("witchwood_forest_trees", new net.thaumcraft.world.WitchwoodTreeFeature(true));

    /** As poças e os lagos de Etherium Líquido. */
    public static final net.thaumcraft.world.EtheriumPoolFeature ETHERIUM_POOL = feature("etherium_pool", new net.thaumcraft.world.EtheriumPoolFeature());
    public static final ResourceKey<PlacedFeature> ETHERIUM_POOL_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("etherium_pool"));
    public static final net.thaumcraft.world.EtheriumLakeFeature ETHERIUM_LAKE = feature("etherium_lake", new net.thaumcraft.world.EtheriumLakeFeature());
    public static final ResourceKey<PlacedFeature> ETHERIUM_LAKE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("etherium_lake"));
    /** Onde os lagos nascem: as florestas e os biomas mágicos do original. */
    public static final net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> HAS_ETHERIUM_LAKES =
            net.minecraft.tags.TagKey.create(Registries.BIOME, Thaumcraft.id("has_etherium_lakes"));

    /** As ruínas do mundo de cima: túmulos, anéis eldritch, pedras do topo e totens de obsidiana. */
    public static final net.thaumcraft.world.RuinsFeature RUINS = feature("ruins", new net.thaumcraft.world.RuinsFeature());
    public static final ResourceKey<PlacedFeature> RUINS_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("ruins"));

    /** As fendas que já estavam no mundo, raras, num oco debaixo da terra. */
    public static final net.thaumcraft.shattered.RiftFeature RIFT = feature("rift", new net.thaumcraft.shattered.RiftFeature());
    public static final ResourceKey<PlacedFeature> RIFT_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("rift"));

    /** As portas antigas do mundo de cima, dentro da ombreira de pedra delas. */
    public static final net.thaumcraft.shattered.AncientDoorFeature ANCIENT_DOOR = feature("ancient_door", new net.thaumcraft.shattered.AncientDoorFeature());
    public static final ResourceKey<PlacedFeature> ANCIENT_DOOR_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("ancient_door"));

    /** O gerador do Limbo: terra de tecido desfiado sobre um chão de tecido eterno. */
    public static final com.mojang.serialization.MapCodec<net.thaumcraft.shattered.LimboChunkGenerator> LIMBO_GENERATOR =
            Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Thaumcraft.id("limbo"),
                    net.thaumcraft.shattered.LimboChunkGenerator.CODEC);

    /** O altar antigo do Crimson Warfare: um disco de pedra arcana com o pedestal no meio. */
    public static final net.thaumcraft.crimson.AncientAltarFeature ANCIENT_ALTAR = feature("ancient_altar", new net.thaumcraft.crimson.AncientAltarFeature());
    public static final ResourceKey<PlacedFeature> ANCIENT_ALTAR_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, Thaumcraft.id("ancient_altar"));

    /** O gerador do Mundo do Espelho: a colmeia de celas forradas de superfície de espelho. */
    public static final com.mojang.serialization.MapCodec<net.thaumcraft.occulta.mirror.MirrorChunkGenerator>
            MIRROR_GENERATOR = Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Thaumcraft.id("mirror"),
            net.thaumcraft.occulta.mirror.MirrorChunkGenerator.CODEC);

    /** O gerador do Tormento: ar do fundo ao topo, e seis lajes de labirinto a flutuar nele. */
    public static final com.mojang.serialization.MapCodec<net.thaumcraft.occulta.torment.TormentChunkGenerator>
            TORMENT_GENERATOR = Registry.register(BuiltInRegistries.CHUNK_GENERATOR, Thaumcraft.id("torment"),
            net.thaumcraft.occulta.torment.TormentChunkGenerator.CODEC);

    /** O gerador das Terras de Fora: chunks vazios, com os recursos do bioma. */
    public static final com.mojang.serialization.MapCodec<net.thaumcraft.world.outer.OuterChunkGenerator> OUTER_GENERATOR = Registry.register(
            BuiltInRegistries.CHUNK_GENERATOR, Thaumcraft.id("outer"), net.thaumcraft.world.outer.OuterChunkGenerator.CODEC);

    /** O labirinto das Terras de Fora: cada chunk que é casa dele vira a sala da casa. */
    public static final net.thaumcraft.world.outer.MazeFeature MAZE = feature("maze", new net.thaumcraft.world.outer.MazeFeature());

    public static void init() {
        // as ruínas: uma tentativa por pedaço, como o generateSurface
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.SURFACE_STRUCTURES,
                RUINS_PLACED);
        // o altar antigo do Crimson Warfare: uma tentativa por pedaço, e uma em mil dá certo
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.SURFACE_STRUCTURES,
                ANCIENT_ALTAR_PLACED);
        // as fendas que já estavam lá
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_DECORATION,
                RIFT_PLACED);
        // e as portas que alguém abriu e já não está cá para as fechar
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.SURFACE_STRUCTURES,
                ANCIENT_DOOR_PLACED);
        // os minérios: cinábrio, âmbar e os veios de pedra infundida, de onde saem os fragmentos
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES,
                THAUM_ORES_PLACED);
        // e os do Ars Arcana, com as duas passagens do AM2WorldDecorator
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES,
                ARCANA_ORES_PLACED);
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInTheNether(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES,
                ARCANA_ORES_NETHER_PLACED);
        // e as flores dele, no passo das flores
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
                ARCANA_FLOWERS_PLACED);
        // um nó a cada trinta e seis pedaços de mundo, que é a raridade do original
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                NODE_PLACED);
        // as árvores mágicas; a folha-cintilante nasce em volta do pé do pinheiro-de-prata
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
                SILVERWOOD_PLACED);
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
                GREATWOOD_PLACED);
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
                CINDERPEARL_PLACED);
        // a madeira-de-bruxa grande, uma em cada trinta e cinco pedaços, com Aum à volta
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION,
                WITCHWOOD_TREE_PLACED);
        // as poças de Etherium Líquido, uma em cada vinte e cinco, fora da água e dos cogumelos
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld()
                        .and(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN).negate())
                        .and(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_RIVER).negate())
                        .and(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.includeByKey(
                                net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS).negate()),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.LAKES,
                ETHERIUM_POOL_PLACED);
        // e os lagos, uma vez em quatro, nas florestas e nos biomas mágicos
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addFeature(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld()
                        .and(net.fabricmc.fabric.api.biome.v1.BiomeSelectors.tag(HAS_ETHERIUM_LAKES)),
                net.minecraft.world.level.levelgen.GenerationStep.Decoration.LAKES,
                ETHERIUM_LAKE_PLACED);
    }
}
