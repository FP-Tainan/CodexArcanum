package net.thaumcraft.arcana.keystone;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.thaumcraft.arcana.ArcanaItems;

import java.util.ArrayList;
import java.util.List;

/**
 * As fechaduras de runa: o {@code KeystoneUtilities} e o {@code ItemKeystone} do original.
 *
 * <p>Uma fechadura guarda até <b>três runas</b>, numa ordem; uma Pedra-Chave também. Abre quem leva na mochila
 * uma pedra com as <b>mesmas runas, na mesma ordem</b> — as casas vazias não contam. Fechadura sem runa
 * nenhuma não tranca nada.
 *
 * <p>A conta é a do original, tal e qual: cada runa vale um bit (a preta o primeiro, a em branco o segundo, e
 * as outras pela ordem alfabética do inglês), e a segunda e a terceira runa vão dezesseis e trinta e dois bits
 * adiante. Por isso a <b>amarela</b>, que é o bit dezesseis, esbarra na casa seguinte — também lá.
 */
public final class Keystones {
    /** Quantas runas cabem numa fechadura e numa pedra. */
    public static final int RUNES = 3;

    /** A ordem das runas no original: o número de cada uma é o bit dela na chave. */
    private static final DyeColor[] ORDEM = {DyeColor.BLACK, null, DyeColor.BLUE, DyeColor.BROWN, DyeColor.CYAN,
            DyeColor.GRAY, DyeColor.GREEN, DyeColor.LIGHT_BLUE, DyeColor.LIGHT_GRAY, DyeColor.LIME, DyeColor.MAGENTA,
            DyeColor.ORANGE, DyeColor.PINK, DyeColor.PURPLE, DyeColor.RED, DyeColor.WHITE, DyeColor.YELLOW};

    /** Quem quer saber se pode: para usar, ou para quebrar. */
    public enum Access {
        USE("tc.keystone.wrong_use"),
        BREAK("tc.keystone.wrong_break");

        final String recado;

        Access(String recado) {
            this.recado = recado;
        }
    }

    private Keystones() {
    }

    /** O número de uma runa, ou −1 se não for runa. */
    public static int runeIndex(ItemStack pilha) {
        if (pilha.isEmpty()) return -1;
        if (pilha.is(ArcanaItems.RUNE_BLANK)) return 1;
        for (int i = 0; i < ORDEM.length; i++) {
            DyeColor cor = ORDEM[i];
            if (cor != null && pilha.is(ArcanaItems.RUNES.get(cor))) return i;
        }
        return -1;
    }

    public static boolean isRune(ItemStack pilha) {
        return runeIndex(pilha) >= 0;
    }

    /** A runa de um número. */
    public static Item rune(int índice) {
        DyeColor cor = ORDEM[índice];
        return cor == null ? ArcanaItems.RUNE_BLANK : ArcanaItems.RUNES.get(cor);
    }

    /** A chave de uma fileira de runas: o {@code getKeyFromRunes}. Zero é fechadura aberta. */
    public static long key(List<ItemStack> runas) {
        long chave = 0L;
        int casa = 0;
        for (ItemStack runa : runas) {
            int i = runeIndex(runa);
            if (i < 0) continue;
            chave |= (1L << i) << (casa * 16);
            casa++;
        }
        return chave;
    }

    /** As runas de uma fechadura que as guarda em casas seguidas de um inventário. */
    public static List<ItemStack> runes(Container onde, int primeira) {
        List<ItemStack> lista = new ArrayList<>(RUNES);
        for (int i = 0; i < RUNES; i++) lista.add(onde.getItem(primeira + i));
        return lista;
    }

    /** As runas gravadas numa Pedra-Chave. */
    public static List<ItemStack> runesOf(ItemStack pedra) {
        ItemContainerContents dentro = pedra.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        var lista = net.minecraft.core.NonNullList.withSize(RUNES, ItemStack.EMPTY);
        dentro.copyInto(lista);
        return lista;
    }

    /**
     * As <b>três runas de um jogador</b>, as que o Retorno pede para chamá-lo: tiradas do número dele, sempre as
     * mesmas, e só das dezesseis de cor. A Visão Verdadeira as mostra.
     *
     * <p>No original a conta saía do nome e só acertava combinações de uma runa, e o rito chamava quem lançava em
     * vez do chamado: aqui ele faz o que o compêndio diz.
     */
    public static List<ItemStack> playerRunes(java.util.UUID número) {
        long bits = número.getMostSignificantBits() ^ número.getLeastSignificantBits();
        List<ItemStack> runas = new ArrayList<>(RUNES);
        for (int casa = 0; casa < RUNES; casa++) {
            int i = (int) ((bits >>> (casa * 4)) & 15);
            runas.add(new ItemStack(ArcanaItems.RUNES.get(DyeColor.byId(i))));
        }
        return runas;
    }

    /** A chave das runas de um jogador. */
    public static long playerKey(java.util.UUID número) {
        return key(playerRunes(número));
    }

    public static long keyOf(ItemStack pedra) {
        return pedra.is(ArcanaItems.KEYSTONE) ? key(runesOf(pedra)) : 0L;
    }

    /** As chaves que alguém leva consigo: o {@code GetKeysInInvenory}. O zero está sempre. */
    public static List<Long> keysOf(LivingEntity quem) {
        List<Long> chaves = new ArrayList<>();
        chaves.add(0L);
        if (!(quem instanceof Player gente)) return chaves;
        var mochila = gente.getInventory();
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pilha = mochila.getItem(i);
            if (!pilha.is(ArcanaItems.KEYSTONE)) continue;
            long chave = keyOf(pilha);
            if (!chaves.contains(chave)) chaves.add(chave);
        }
        return chaves;
    }

    /**
     * Se a pessoa pode mexer na fechadura: o {@code canPlayerAccess}. Basta a pedra estar em qualquer lugar da
     * mochila — nenhuma fechadura do original pede que esteja na mão.
     */
    public static boolean canAccess(Player quem, List<ItemStack> fechadura, Access como, boolean avisa) {
        long chave = key(fechadura);
        if (chave == 0L || keysOf(quem).contains(chave)) return true;
        if (avisa && !quem.level().isClientSide()) quem.sendSystemMessage(Component.translatable(como.recado));
        return false;
    }

    /** O nome curto das runas, para a dica: "Vermelha Azul". */
    public static Component describe(List<ItemStack> runas) {
        var texto = Component.empty();
        boolean alguma = false;
        for (ItemStack runa : runas) {
            if (runeIndex(runa) < 0) continue;
            if (alguma) texto.append(" ");
            texto.append(runa.getHoverName());
            alguma = true;
        }
        return alguma ? texto : Component.translatable("tc.keystone.none");
    }
}
