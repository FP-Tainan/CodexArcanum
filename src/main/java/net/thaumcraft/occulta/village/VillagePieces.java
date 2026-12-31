package net.thaumcraft.occulta.village;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.mixin.StructureTemplatePoolAccessor;

import java.util.ArrayList;
import java.util.List;

/**
 * Os prédios que o Witchery põe dentro da aldeia do próprio jogo.
 *
 * <p>No jogo de 2014 isto era uma chamada — o {@code registerVillageCreationHandler} —, e a peça entrava na
 * tabela de pesos do gerador de aldeia. Hoje a aldeia é um <b>salto-de-encaixe</b>: as peças vivem em piscinas
 * carregadas do disco, e cada uma é um molde {@code .nbt} com um bloco de encaixe que diz por onde ela se
 * prende à rua.
 *
 * <p><b>Os pesos são os do original</b>, da tabela {@code townParts} do Config dele.
 *
 * <p><b>Quando isto corre.</b> Ao servidor arrancar, antes de se gerar qualquer trecho — as piscinas já estão
 * carregadas do disco e ninguém ainda lhes perguntou nada. Mais cedo não há piscina; mais tarde a aldeia já
 * estaria desenhada.
 *
 * <p><b>O que ficou aqui</b> é o que é do ofício: o Boticário, a Livraria e a Cabana da Bruxa. A Torre de
 * Vigia, o Forte e a Muralha — com o Guarda que os guarnece — mudaram-se para o mod <b>Villager
 * Civilization</b>.
 */
public final class VillagePieces {
    /**
     * O Boticário, com peso 15.
     *
     * <p>No original ele tem um <b>handler próprio</b> — o {@code WorldHandlerVillageApothecary} —, e não entra
     * pela tabela {@code townParts}. O peso dele vive nesse handler.
     */
    private static final int PESO_BOTICARIO = 15;

    /** E a Livraria, também com peso 15: o handler dela é gêmeo do do Boticário. */
    private static final int PESO_LIVRARIA = 15;

    /**
     * A Cabana da Bruxa, com peso 10.
     *
     * <p>É o do handler dela no original — {@code PieceWeight(classe, 10, sorteio(2))}: peso dez, e zero ou uma
     * por aldeia. O zero é de propósito, e é o que faz valer a pena procurar.
     */
    private static final int PESO_CABANA = 10;

    /** As cinco variantes de aldeia, que são as cinco piscinas de casas a mexer. */
    private static final List<String> VARIANTES =
            List.of("plains", "desert", "savanna", "snowy", "taiga");

    private VillagePieces() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(VillagePieces::junta);
    }

    private static void junta(MinecraftServer servidor) {
        var registros = servidor.registryAccess();
        var piscinas = registros.lookupOrThrow(Registries.TEMPLATE_POOL);
        // os moldes marcam com structure_void o que é para ficar como está: sem isto o jogo põe o bloco invisível na aldeia
        Holder<StructureProcessorList> guardaTerreno = registros.lookupOrThrow(Registries.PROCESSOR_LIST)
                .getOrThrow(ResourceKey.create(Registries.PROCESSOR_LIST, Thaumcraft.id("keep_terrain")));

        // um molde por variante: o material muda no deserto, e o encaixe aponta à rua da sua aldeia
        for (String variante : VARIANTES) {
            acrescenta(piscinas, variante, Thaumcraft.id("village/apothecary_" + variante),
                    PESO_BOTICARIO, guardaTerreno);
            acrescenta(piscinas, variante, Thaumcraft.id("village/bookshop_" + variante),
                    PESO_LIVRARIA, guardaTerreno);
            acrescenta(piscinas, variante, Thaumcraft.id("village/witch_hut_" + variante),
                    PESO_CABANA, guardaTerreno);
        }
    }

    /**
     * Soma uma peça à piscina de casas de uma variante.
     *
     * <p><b>As duas listas mudam.</b> A esticada pelo peso é de onde se sorteia; a de pares é a que o
     * {@code getMaxSize} lê para saber de quanto espaço a aldeia precisa. Mexer só na primeira faz a peça nascer
     * e ficar cortada ao meio.
     */
    private static void acrescenta(Registry<StructureTemplatePool> piscinas,
                                   String variante, Identifier molde, int peso,
                                   Holder<StructureProcessorList> processadores) {
        var chave = ResourceKey.create(Registries.TEMPLATE_POOL,
                Identifier.withDefaultNamespace("village/" + variante + "/houses"));
        StructureTemplatePool piscina = piscinas.getValueOrThrow(chave);

        StructurePoolElement peça = StructurePoolElement.single(molde.toString(), processadores)
                .apply(StructureTemplatePool.Projection.RIGID);

        var acesso = (StructureTemplatePoolAccessor) piscina;
        for (int i = 0; i < peso; i++) acesso.thaumcraft$templates().add(peça);

        List<Pair<StructurePoolElement, Integer>> pares =
                new ArrayList<>(acesso.thaumcraft$rawTemplates());
        pares.add(Pair.of(peça, peso));
        acesso.thaumcraft$setRawTemplates(pares);
    }

    /** Quantas vezes uma peça está numa piscina: serve às provas. */
    public static int quantas(StructureTemplatePool piscina, String molde) {
        return (int) ((StructureTemplatePoolAccessor) piscina).thaumcraft$templates().stream()
                .filter(peça -> peça.toString().contains(molde))
                .count();
    }
}
