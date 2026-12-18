package net.thaumcraft.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.api.aspects.AspectList;

/** O que os itens do mod carregam por dentro. */
public final class TCComponents {
    /** Que bicho um Cristal de Bicho do Forbidden Magic guarda. */
    public static final DataComponentType<String> CRYSTAL_MOB = register("crystal_mob",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O que a haste profana do Forbidden Magic ainda tem para dar, em centésimos de vis. */
    public static final DataComponentType<Integer> WAND_CONTRACT = register("wand_contract",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Em que cara está uma ferramenta camaleão do Forbidden Magic: zero, uma ou duas. */
    public static final DataComponentType<Integer> MORPH_PHASE = register("morph_phase",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** E as três caras que ela guarda: os encantamentos e o nome de cada uma. */
    public static final DataComponentType<java.util.List<net.thaumcraft.forbidden.MorphSlot>> MORPH_SLOTS =
            register("morph_slots", builder -> builder
                    .persistent(net.thaumcraft.forbidden.MorphSlot.CODEC.listOf())
                    .networkSynchronized(net.thaumcraft.forbidden.MorphSlot.STREAM_CODEC
                            .apply(ByteBufCodecs.list(3))));

    /** De que madeira a varinha é feita: manda em quanto ela guarda. */
    public static final DataComponentType<String> WAND_ROD = register("wand_rod",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** De que metal são as pontas: mandam em quanto cada uso custa. */
    public static final DataComponentType<String> WAND_CAP = register("wand_cap",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O cetro (a marca "sceptre" do original): guarda metade a mais e gasta um décimo a menos, sem foco. */
    public static final DataComponentType<net.minecraft.util.Unit> WAND_SCEPTRE = register("wand_sceptre",
            builder -> builder.persistent(net.minecraft.util.Unit.CODEC).networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE)));

    /** O vis guardado, em centésimos — que é como o original conta. */
    public static final DataComponentType<AspectList> WAND_VIS = register("wand_vis",
            builder -> builder.persistent(AspectList.CODEC).networkSynchronized(AspectList.STREAM_CODEC));

    /** O foco preso na varinha, se houver. */
    public static final DataComponentType<String> WAND_FOCUS = register("wand_focus",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /**
     * As melhorias de um foco: o {@code upgrade} da 4.2.3.5, cinco postos com o número do tipo (−1 vazio). A varinha
     * guarda também as do foco preso nela, para devolvê-lo igual.
     */
    public static final DataComponentType<java.util.List<Short>> FOCUS_UPGRADES = register("focus_upgrades",
            builder -> builder.persistent(Codec.SHORT.listOf())
                    .networkSynchronized(ByteBufCodecs.SHORT.apply(ByteBufCodecs.list())));

    /** A área do arquiteto na varinha: o {@code areax}, {@code areay}, {@code areaz} e {@code aread} do original. */
    public static final DataComponentType<java.util.List<Integer>> WAND_AREA = register("wand_area",
            builder -> builder.persistent(Codec.INT.listOf())
                    .networkSynchronized(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list())));

    /** O bloco que o foco de Troca Equivalente escolheu, guardado na varinha pelo id do item dele. */
    public static final DataComponentType<String> WAND_PICKED = register("wand_picked",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O aspecto que um frasco de essência guarda. */
    public static final DataComponentType<String> PHIAL_ASPECT = register("phial_aspect",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O aspecto de uma essência cristalizada. */
    public static final DataComponentType<String> CRYSTAL_ASPECT = register("crystal_aspect",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** A máscara presa num elmo de fortaleza: 0 o diabo sorridente, 1 o fantasma irado, 2 o demônio que bebe. */
    /** A cor (0 a 15) e o aspecto pintado do estandarte; sem cor, é o dos cultistas. */
    public static final DataComponentType<Integer> BANNER_COLOR = register("banner_color",
            builder -> builder.persistent(Codec.intRange(-1, 15)).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DataComponentType<String> BANNER_ASPECT = register("banner_aspect",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O {@code or} da pá elemental: de que jeito ela põe os blocos (0 a 2), trocado com a tecla G. */
    public static final DataComponentType<Integer> SHOVEL_ORIENTATION = register("shovel_orientation",
            builder -> builder.persistent(Codec.intRange(0, 2)).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DataComponentType<Integer> FORTRESS_MASK = register("fortress_mask",
            builder -> builder.persistent(Codec.intRange(0, 2)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Os óculos da revelação embutidos num elmo de fortaleza. */
    public static final DataComponentType<Boolean> FORTRESS_GOGGLES = register("fortress_goggles",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** O endurecimento da infusão rúnica ({@code RS.HARDEN}): cargas a mais no escudo rúnico. */
    public static final DataComponentType<Integer> RUNIC_HARDEN = register("runic_harden",
            builder -> builder.persistent(Codec.intRange(0, 127)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** O empurrão da faixa do caminhante do vazio, que se liga e desliga (o {@code mode} do Tainted Magic). */
    public static final DataComponentType<Boolean> SASH_SPEED = register("sash_speed",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** O jarro de Potentia preso no arreio taumostático (o {@code jar} do original). */
    public static final DataComponentType<net.minecraft.world.item.ItemStack> HARNESS_JAR = register("harness_jar",
            builder -> builder.persistent(net.minecraft.world.item.ItemStack.CODEC)
                    .networkSynchronized(net.minecraft.world.item.ItemStack.STREAM_CODEC));

    /** Se o arreio estava pairando (o {@code hover} do original): volta assim quando se entra de novo no mundo. */
    public static final DataComponentType<Boolean> HOVER = register("hover",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** O aspecto marcado num rótulo de jarro: o rótulo marcado, que o tubo filtro aceita. */
    public static final DataComponentType<String> LABEL_ASPECT = register("label_aspect",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O golem guardado é avançado (o {@code advanced} do {@code ItemGolemPlacer}): o cérebro no jarro. */
    /** A nota de conhecimento desconhecido: o metadado 42 do {@code ItemResearchNotes}, feita de nove fragmentos. */
    public static final DataComponentType<net.minecraft.util.Unit> UNKNOWN_NOTE = register("unknown_note",
            builder -> builder.persistent(net.minecraft.util.Unit.CODEC).networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE)));

    public static final DataComponentType<net.minecraft.util.Unit> GOLEM_ADVANCED = register("golem_advanced",
            builder -> builder.persistent(net.minecraft.util.Unit.CODEC).networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE)));

    /** O núcleo do golem guardado (o {@code core}). */
    public static final DataComponentType<Integer> GOLEM_CORE = register("golem_core",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** As melhorias do golem guardado (o {@code upgrades}, −1 é casa vazia). */
    public static final DataComponentType<java.util.List<Byte>> GOLEM_UPGRADES = register("golem_upgrades",
            builder -> builder.persistent(Codec.BYTE.listOf()).networkSynchronized(ByteBufCodecs.BYTE.apply(ByteBufCodecs.list())));

    /** Os enfeites do golem guardado (o {@code deco}: as letras H G B F R V P M). */
    public static final DataComponentType<String> GOLEM_DECO = register("golem_deco",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** As marcas do sino (e do golem guardado): o {@code markers}. */
    public static final DataComponentType<java.util.List<net.thaumcraft.entity.golem.Marker>> GOLEM_MARKERS = register("golem_markers",
            builder -> builder.persistent(net.thaumcraft.entity.golem.Marker.CODEC.listOf())
                    .networkSynchronized(net.thaumcraft.entity.golem.Marker.STREAM_CODEC.apply(ByteBufCodecs.list())));

    /** O que as casas fantasmas do golem guardado pedem (o {@code Inventory}). */
    public static final DataComponentType<java.util.List<net.thaumcraft.item.GolemPlacerItem.Ghost>> GOLEM_INVENTORY = register("golem_inventory",
            builder -> builder.persistent(net.thaumcraft.item.GolemPlacerItem.Ghost.CODEC.listOf())
                    .networkSynchronized(net.thaumcraft.item.GolemPlacerItem.Ghost.STREAM_CODEC.apply(ByteBufCodecs.list())));

    /** A melhoria do baú itinerante guardado (o {@code upgrade} do {@code ItemTrunkSpawner}). */
    public static final DataComponentType<Integer> TRUNK_UPGRADE = register("trunk_upgrade",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** O que o baú itinerante guardado leva dentro (só com a ordem). */
    public static final DataComponentType<java.util.List<net.minecraft.world.item.ItemStack>> TRUNK_INVENTORY = register("trunk_inventory",
            builder -> builder.persistent(net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.listOf())
                    .networkSynchronized(net.minecraft.world.item.ItemStack.OPTIONAL_LIST_STREAM_CODEC));

    /** A que golem o sino está ligado: o {@code golemid}, a casa e a face dela. */
    public static final DataComponentType<net.thaumcraft.item.GolemBellItem.Link> GOLEM_LINK = register("golem_link",
            builder -> builder.persistent(net.thaumcraft.item.GolemBellItem.Link.CODEC)
                    .networkSynchronized(net.thaumcraft.item.GolemBellItem.Link.STREAM_CODEC));

    /** O que um jarro quebrado leva dentro: a essência, quanto dela e o rótulo. */
    public static final DataComponentType<net.thaumcraft.item.JarContents> JAR_CONTENTS = register("jar_contents",
            builder -> builder.persistent(net.thaumcraft.item.JarContents.CODEC)
                    .networkSynchronized(net.thaumcraft.item.JarContents.STREAM_CODEC));

    /** O nó guardado no jarro: aspectos, tipo e feitio. */
    public static final DataComponentType<net.thaumcraft.item.JarredNode> JARRED_NODE = register("jarred_node",
            builder -> builder.persistent(net.thaumcraft.item.JarredNode.CODEC)
                    .networkSynchronized(net.thaumcraft.item.JarredNode.STREAM_CODEC));

    /** O que está escrito numa nota de pesquisa: a pesquisa e o tabuleiro de hexágonos. */
    public static final DataComponentType<net.thaumcraft.research.ResearchNote> RESEARCH_NOTE = register("research_note",
            builder -> builder.persistent(net.thaumcraft.research.ResearchNote.CODEC)
                    .networkSynchronized(net.thaumcraft.research.ResearchNote.STREAM_CODEC));

    /** A armadura tocada pelo vazio, do frasco de sangue do Maleficium: conserta-se sozinha. */
    public static final DataComponentType<Boolean> VOID_TOUCHED = register("void_touched",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** O modo do desmontador táumico (0 normal, 1 devagar, 2 depressa, 3 desligado). */
    public static final DataComponentType<Integer> DISASSEMBLER_MODE = register("disassembler_mode",
            builder -> builder.persistent(Codec.intRange(0, 3)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** A carga de entropia guardada no desmontador, em centésimos, como no original. */
    public static final DataComponentType<Integer> DISASSEMBLER_CHARGE = register("disassembler_charge",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** A inscrição gravada numa lâmina de fortaleza (0 demônio, 1 espírito, 2 deusa). */
    public static final DataComponentType<Integer> KATANA_INSCRIPTION = register("katana_inscription",
            builder -> builder.persistent(Codec.intRange(0, 2)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** O descanso da lâmina de fortaleza depois de um golpe de inscrição, em tiques. */
    public static final DataComponentType<Integer> KATANA_COOLDOWN = register("katana_cooldown",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Onde a chave do portão celeste está presa: o mundo e o lugar. */
    public static final DataComponentType<net.minecraft.core.GlobalPos> GATE_KEY_TARGET = register("gate_key_target",
            builder -> builder.persistent(net.minecraft.core.GlobalPos.CODEC)
                    .networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC));

    /** O que o Diário de Pesquisa do Magia Naturalis tem anotado. */
    public static final DataComponentType<AspectList> RESEARCH_LOG = register("research_log",
            builder -> builder.persistent(AspectList.CODEC).networkSynchronized(AspectList.STREAM_CODEC));

    /** O que o Foco de Construção do Magia Naturalis está construindo: forma, tamanho e bloco. */
    public static final DataComponentType<Integer> BUILDER_SHAPE = register("builder_shape",
            builder -> builder.persistent(Codec.intRange(0, 3)).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DataComponentType<Integer> BUILDER_SIZE = register("builder_size",
            builder -> builder.persistent(Codec.intRange(1, 32)).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** O jeito do Foco de Construção: zero é com o bloco marcado, um é com o bloco da mira. */
    public static final DataComponentType<Integer> BUILDER_MODE = register("builder_mode",
            builder -> builder.persistent(Codec.intRange(0, 1)).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DataComponentType<String> BUILDER_BLOCK = register("builder_block",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** O bicho que o jarro do Magia Naturalis guarda, do jeito que ele estava. */
    public static final DataComponentType<net.minecraft.nbt.CompoundTag> JARRED_MOB = register("jarred_mob",
            builder -> builder.persistent(net.minecraft.nbt.CompoundTag.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.COMPOUND_TAG));

    /** Quem podia abrir o Baú Arcano encolhido, com o nível de cada um. */
    public static final DataComponentType<java.util.List<net.thaumcraft.naturalis.ArcaneChestBlockEntity.Access>> CHEST_ACCESS =
            register("chest_access", builder -> builder
                    .persistent(net.thaumcraft.naturalis.ArcaneChestItem.ACCESS_CODEC)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodec(
                            net.thaumcraft.naturalis.ArcaneChestItem.ACCESS_CODEC, net.minecraft.nbt.NbtAccounter::defaultQuota)));

    /** O que uma chave de táumio do Magia Naturalis guarda: forjador, alma ligada e a lista que ela carrega. */
    public static final DataComponentType<net.thaumcraft.naturalis.ArcaneKeyItem.Bond> ARCANE_KEY =
            register("arcane_key", builder -> builder
                    .persistent(net.thaumcraft.naturalis.ArcaneKeyItem.Bond.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodec(
                            net.thaumcraft.naturalis.ArcaneKeyItem.Bond.CODEC, net.minecraft.nbt.NbtAccounter::defaultQuota)));

    /** A terra que o Amostrador de Bioma guardou: o nome dela, a cor da folhagem e o que ela cobraria. */
    public static final DataComponentType<String> SAMPLED_BIOME = register("sampled_biome",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    public static final DataComponentType<Integer> SAMPLED_COLOUR = register("sampled_colour",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));
    public static final DataComponentType<AspectList> SAMPLED_COST = register("sampled_cost",
            builder -> builder.persistent(AspectList.CODEC).networkSynchronized(AspectList.STREAM_CODEC));

    private TCComponents() {
    }

    private static <T> DataComponentType<T> register(String name,
            java.util.function.UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Thaumcraft.id(name),
                builder.apply(DataComponentType.builder()).build());
    }

    public static void init() {
    }
}
