package net.thaumcraft.arcana.flicker;

import net.minecraft.server.level.ServerLevel;
import net.thaumcraft.arcana.Affinity;

import java.util.List;
import java.util.Set;

/**
 * O que um <b>Foco de Flicker</b> faz no Habitat: o {@code IFlickerFunctionality} do Ars Magica 2.
 *
 * <p>Os vizinhos são as afinidades dos Flickers nos habitats encostados ao principal que não estão
 * recebendo sinal de redstone. Alguns operadores mudam com eles: o Raio costuma encurtar o tempo, o Gelo
 * alarga as cercas, e assim por diante.
 */
public interface FlickerOperator {
    /** O nome, que é também o fim do nome do foco: {@code flicker_focus_<nome>}. */
    String name();

    /** As afinidades dos jarros da receita do foco, que dão a cor do cristal. */
    Set<Affinity> affinities();

    /** Se sem Etherium ele nem trabalha. */
    boolean requiresPower();

    /** Quanto Etherium cada operação gasta. */
    int powerPerOperation();

    /** Quantas batidas entre uma operação e a outra. */
    int timeBetween(boolean powered, List<Affinity> neighbors);

    /** Uma operação. Diz se fez alguma coisa. */
    boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors);

    /** Desfaz o que fica no mundo: quando o foco sai, ou quando o Etherium acaba num que precisa dele. */
    default void remove(ServerLevel level, FlickerHabitatBlockEntity habitat) {
    }

    /** Quantos vizinhos daquela afinidade. */
    static int count(List<Affinity> neighbors, Affinity qual) {
        int quantos = 0;
        for (Affinity a : neighbors) if (a == qual) quantos++;
        return quantos;
    }
}
