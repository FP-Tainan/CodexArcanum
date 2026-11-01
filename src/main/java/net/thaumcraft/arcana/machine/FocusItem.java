package net.thaumcraft.arcana.machine;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

import java.util.function.Predicate;

/**
 * Um <b>Foco</b> do Ars Magica 2: o {@code ItemFocus} e os filhos dele, da 1.4.0.009.
 *
 * <p>Um foco é uma lente — uma coisa pequena que não faz nada sozinha e que, metida numa máquina, muda o
 * que ela faz. Eles são de três famílias.
 *
 * <p>Os de <b>grau</b> — Menor, Foco e Maior — dizem até onde a Mesa de Inscrição deixa escrever. Os de
 * <b>máquina</b> — de Mana e de Carga — mexem nos números de quem os leva: o de Carga faz o Calefator
 * cozinhar <b>ao dobro da velocidade</b> e gastar <b>2,25 vezes mais</b> por batida; o de Mana corta o
 * gasto <b>a metade</b>. E os de <b>mira</b> — de Monstro, de Criatura, de Item, de Gente, de Flicker —
 * dizem à Pedra do Vidente o que procurar, e servem de reagente aos Rituais de Obelisco.
 */
public class FocusItem extends Item {
    /** Que grau de escrita ele abre na Mesa de Inscrição: zero para quem não é de grau. */
    private final int level;

    /** O que ele faz a Pedra do Vidente procurar, ou nada se ele não é de mira. */
    private final Predicate<Entity> filter;

    public FocusItem(Properties properties, int level, Predicate<Entity> filter) {
        super(properties);
        this.level = level;
        this.filter = filter;
    }

    public FocusItem(Properties properties) {
        this(properties, 0, null);
    }

    public int level() {
        return this.level;
    }

    /** Se ele é de mira. */
    public boolean filters() {
        return this.filter != null;
    }

    /** Se aquele bicho é do que este foco procura. */
    public boolean matches(Entity quem) {
        return this.filter != null && this.filter.test(quem);
    }
}
