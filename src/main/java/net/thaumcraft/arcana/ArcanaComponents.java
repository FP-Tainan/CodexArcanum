package net.thaumcraft.arcana;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.thaumcraft.Thaumcraft;

import java.util.function.UnaryOperator;

/** O que os itens do Ars Arcana carregam por dentro. */
public final class ArcanaComponents {
    /**
     * O feitiço escrito num item.
     *
     * <p>No Ars Magica 2 ele mora espalhado pelo NBT — {@code NumStages}, {@code ShapeOrdinal_0} e companhia.
     * Aqui é uma coisa só, e é a frase inteira.
     */
    public static final DataComponentType<Spell> SPELL = register("spell",
            builder -> builder.persistent(Spell.CODEC).networkSynchronized(Spell.STREAM_CODEC));

    /**
     * O feitiço de uma <b>Receita de Feitiço</b>: o livro que a Mesa de Inscrição escreve e o Altar de Criação
     * lê no púlpito. No original são os {@code spell_combo}, {@code output_combo} e companhia do NBT do livro;
     * aqui é a frase, e o altar tira dela o que pedir.
     */
    public static final DataComponentType<Spell> SPELL_RECIPE = register("spell_recipe",
            builder -> builder.persistent(Spell.CODEC).networkSynchronized(Spell.STREAM_CODEC));

    /**
     * O bloco que o <b>Colocar Bloco</b> aprendeu a pôr.
     *
     * <p>No original é um par de números no NBT da varinha ({@code PlaceBlockID} e {@code PlaceMeta}); aqui é
     * o feitio do bloco inteiro, que é o que o jogo de hoje tem no lugar da metadata.
     */
    public static final DataComponentType<net.minecraft.world.level.block.state.BlockState> PLACE_BLOCK =
            register("place_block", builder -> builder
                    .persistent(net.minecraft.world.level.block.state.BlockState.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodecWithRegistries(
                            net.minecraft.world.level.block.state.BlockState.CODEC)));

    /** E o que a <b>Apropriação</b> levou consigo: o {@code stored_data}. */
    public static final DataComponentType<Appropriated> APPROPRIATED = register("appropriated",
            builder -> builder.persistent(Appropriated.CODEC)
                    .networkSynchronized(Appropriated.STREAM_CODEC));

    /**
     * O lugar que a <b>Chave de Cristal</b> guardou: a fonte do par que ela está a fazer.
     *
     * <p>No original são três números no NBT, debaixo da chave {@code PAIRLOC}.
     */
    public static final DataComponentType<net.minecraft.core.BlockPos> WRENCH_PAIR = register("wrench_pair",
            builder -> builder.persistent(net.minecraft.core.BlockPos.CODEC)
                    .networkSynchronized(net.minecraft.core.BlockPos.STREAM_CODEC));

    /**
     * Se a chave <b>guarda</b> o lugar depois de ligar, para ligar a mesma fonte a muitas máquinas.
     *
     * <p>É o {@code KEEPBINDING}, que se liga guardando o lugar agachado.
     */
    public static final DataComponentType<net.minecraft.util.Unit> WRENCH_KEEP = register("wrench_keep",
            builder -> builder.persistent(net.minecraft.util.Unit.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE)));

    /** O Habitat de Flicker guardado pela chave, para ligar a ele os Cristais Marcadores: o {@code HAB_PAIRLOC}. */
    public static final DataComponentType<net.minecraft.core.BlockPos> WRENCH_HABITAT = register("wrench_habitat",
            builder -> builder.persistent(net.minecraft.core.BlockPos.CODEC)
                    .networkSynchronized(net.minecraft.core.BlockPos.STREAM_CODEC));

    /** Se a chave está no modo de <b>desligar</b> em vez de ligar: o {@code WRENCHMODE}. */
    public static final DataComponentType<net.minecraft.util.Unit> WRENCH_CUT = register("wrench_cut",
            builder -> builder.persistent(net.minecraft.util.Unit.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE)));

    /**
     * O bloco que a <b>Vela de Proteção</b> procura: o {@code search_block} do original. O metadado que o
     * original guardava junto saiu, como em todo o ramo.
     */
    public static final DataComponentType<net.minecraft.world.level.block.Block> CANDLE_SEARCH =
            register("candle_search", builder -> builder
                    .persistent(net.minecraft.core.registries.BuiltInRegistries.BLOCK.byNameCodec())
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.registry(
                            net.minecraft.core.registries.Registries.BLOCK)));

    private ArcanaComponents() {
    }

    /**
     * A experiência que uma peça de armadura juntou: o {@code infusedXP} do {@code AMArmorProperties}.
     *
     * <p>Vale para <b>qualquer</b> peça de vestir, como no original, e não só para as do Ars Magica. O nível
     * dela não se guarda: conta-se desta soma, com a régua de experiência do jogo de 2014.
     */
    public static final DataComponentType<Float> ARMOR_XP = register("armor_xp",
            builder -> builder.persistent(com.mojang.serialization.Codec.FLOAT)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.FLOAT));

    /** As imbuições de uma peça, pela ordem em que entraram: o {@code armorEffects} do original. */
    public static final DataComponentType<java.util.List<String>> IMBUEMENTS = register("imbuements",
            builder -> builder.persistent(com.mojang.serialization.Codec.STRING.listOf())
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8
                            .apply(net.minecraft.network.codec.ByteBufCodecs.list())));

    /** O dono do Diário, pelo nome que escreveu na primeira página. */
    public static final DataComponentType<String> JOURNAL_OWNER = register("journal_owner",
            builder -> builder.persistent(com.mojang.serialization.Codec.STRING)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8));

    /** Quanta experiência o Diário guarda, em pontos. */
    public static final DataComponentType<Integer> JOURNAL_XP = register("journal_xp",
            builder -> builder.persistent(com.mojang.serialization.Codec.INT)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    /** O que a Filactéria de Cristal guarda: de que bicho é a essência, e quanto dela já tem. */
    public static final DataComponentType<net.thaumcraft.arcana.utility.CrystalPhylacteryItem.Contents> PHYLACTERY = register("phylactery",
            builder -> builder.persistent(net.thaumcraft.arcana.utility.CrystalPhylacteryItem.Contents.CODEC)
                    .networkSynchronized(net.thaumcraft.arcana.utility.CrystalPhylacteryItem.Contents.STREAM_CODEC));

    private static <T> DataComponentType<T> register(String nome,
                                                     UnaryOperator<DataComponentType.Builder<T>> feitio) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Thaumcraft.id(nome),
                feitio.apply(DataComponentType.builder()).build());
    }

    /** Chamado ao carregar o ramo, para as classes acordarem na ordem certa. */
    public static void init() {
    }
}
