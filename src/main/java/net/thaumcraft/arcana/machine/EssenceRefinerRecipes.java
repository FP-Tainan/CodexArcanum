package net.thaumcraft.arcana.machine;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * As receitas do <b>Refinador de Essência</b>: o {@code RecipesEssenceRefiner} da 1.4.0.009.
 *
 * <p>Cada receita é uma <b>cruz de cinco</b>: em cima, à esquerda, no meio, à direita e em baixo — a ordem das
 * casas do Refinador. <b>A posição conta</b>: a mesma coisa noutra casa não serve, e é por isso que quase
 * todas as essências têm duas receitas, uma a espelhar a outra. No meio vai quase sempre <b>Cinza Arcana</b>.
 *
 * <p>São vinte e cinco, na ordem do original: dez essências dos elementos, dois núcleos, a Essência Pura e o
 * Cristal de Défice. As do meio servem às de cima — os núcleos pedem quatro essências cada, e a Pura pede
 * os dois núcleos.
 *
 * <p>Quando uma receita pede uma coisa que <b>volta vazia</b> — o balde de água —, o que fica na casa é o
 * balde, como na bancada.
 */
public final class EssenceRefinerRecipes {
    /** As cinco casas da cruz, na ordem do original. */
    public static final int TOP = 0, LEFT = 1, CENTRE = 2, RIGHT = 3, BOTTOM = 4;
    public static final int SIZE = 5;

    /** Uma receita: o que vai em cada casa, e o que sai. */
    public record Recipe(List<Predicate<ItemStack>> slots, Supplier<ItemStack> output) {
        public boolean matches(List<ItemStack> grade) {
            if (grade.size() != SIZE) return false;
            for (int i = 0; i < SIZE; i++) {
                ItemStack aí = grade.get(i);
                if (aí.isEmpty() || !this.slots.get(i).test(aí)) return false;
            }
            return true;
        }

        public ItemStack result() {
            return this.output.get().copy();
        }
    }

    private static final List<Recipe> RECEITAS = new ArrayList<>();

    private EssenceRefinerRecipes() {
    }

    /** O que sai daquela cruz, ou nada. */
    public static ItemStack result(List<ItemStack> grade) {
        for (Recipe receita : RECEITAS) {
            if (receita.matches(grade)) return receita.result();
        }
        return ItemStack.EMPTY;
    }

    public static List<Recipe> all() {
        return List.copyOf(RECEITAS);
    }

    // ---------------------------------------------------------------- o que cada casa aceita

    private static Predicate<ItemStack> of(ItemLike qual) {
        return pilha -> pilha.is(qual.asItem());
    }

    private static Predicate<ItemStack> essence(String qual) {
        return pilha -> pilha.is(ArcanaItems.ESSENCES.get(qual));
    }

    /** O frasco de água: a poção de metadado zero do original. */
    private static Predicate<ItemStack> waterBottle() {
        return pilha -> pilha.is(Items.POTION)
                && pilha.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
    }

    /** As folhas do bloco de folhas de 2014, com qualquer metadado: carvalho, abeto, bétula e selva. */
    private static Predicate<ItemStack> oldLeaves() {
        return pilha -> pilha.is(Items.OAK_LEAVES) || pilha.is(Items.SPRUCE_LEAVES)
                || pilha.is(Items.BIRCH_LEAVES) || pilha.is(Items.JUNGLE_LEAVES);
    }

    private static Predicate<ItemStack> ash() {
        return pilha -> pilha.is(ArcanaItems.MATERIALS.get("arcane_ash"));
    }

    @SafeVarargs
    private static void add(Supplier<ItemStack> sai, Predicate<ItemStack>... casas) {
        RECEITAS.add(new Recipe(List.of(casas), sai));
    }

    private static Supplier<ItemStack> essênciaSai(String qual) {
        return () -> new ItemStack(ArcanaItems.ESSENCES.get(qual));
    }

    /** As vinte e cinco, na ordem do {@code InitRecipes}. */
    public static void init() {
        RECEITAS.clear();
        Predicate<ItemStack> cinza = ash();
        Predicate<ItemStack> tarma = of(ArcanaBlocks.TARMA_ROOT);
        Predicate<ItemStack> wakebloom = of(ArcanaBlocks.WAKEBLOOM);

        add(essênciaSai("arcane_essence"), cinza, cinza, cinza, cinza, cinza);
        add(essênciaSai("earth_essence"), of(Items.DIRT), of(Items.STONE), cinza, of(Items.STONE), of(Items.OBSIDIAN));
        add(essênciaSai("air_essence"), of(Items.FEATHER), tarma, cinza, tarma, of(Items.FEATHER));
        add(essênciaSai("air_essence"), tarma, of(Items.FEATHER), cinza, of(Items.FEATHER), tarma);
        add(essênciaSai("fire_essence"), of(Items.COAL), of(Items.BLAZE_POWDER), cinza, of(Items.BLAZE_POWDER), of(Items.COAL));
        add(essênciaSai("fire_essence"), of(Items.BLAZE_POWDER), of(Items.COAL), cinza, of(Items.COAL), of(Items.BLAZE_POWDER));
        add(essênciaSai("water_essence"), wakebloom, of(Items.WATER_BUCKET), cinza, of(Items.WATER_BUCKET), wakebloom);
        add(essênciaSai("water_essence"), of(Items.WATER_BUCKET), wakebloom, cinza, wakebloom, of(Items.WATER_BUCKET));
        add(essênciaSai("water_essence"), waterBottle(), wakebloom, cinza, wakebloom, waterBottle());
        add(essênciaSai("water_essence"), wakebloom, waterBottle(), cinza, waterBottle(), wakebloom);
        add(essênciaSai("ice_essence"), of(Items.SNOW_BLOCK), of(Items.ICE), cinza, of(Items.ICE), of(Items.SNOW_BLOCK));
        add(essênciaSai("ice_essence"), of(Items.ICE), of(Items.SNOW_BLOCK), cinza, of(Items.SNOW_BLOCK), of(Items.ICE));
        add(essênciaSai("lightning_essence"), of(Items.REDSTONE), of(Items.GLOWSTONE_DUST), cinza, of(Items.GLOWSTONE_DUST), of(Items.REDSTONE));
        add(essênciaSai("lightning_essence"), of(Items.GLOWSTONE_DUST), of(Items.REDSTONE), cinza, of(Items.REDSTONE), of(Items.GLOWSTONE_DUST));
        add(essênciaSai("nature_essence"), oldLeaves(), of(Items.LILY_PAD), cinza, of(Items.CACTUS), of(Items.VINE));
        add(essênciaSai("life_essence"), of(Items.EGG), of(Items.GOLDEN_APPLE), cinza, of(Items.GOLDEN_APPLE), of(Items.EGG));
        add(essênciaSai("life_essence"), of(Items.GOLDEN_APPLE), of(Items.EGG), cinza, of(Items.EGG), of(Items.GOLDEN_APPLE));
        add(essênciaSai("ender_essence"), of(Items.ENDER_PEARL), of(Items.ENDER_EYE), cinza, of(Items.ENDER_EYE), of(Items.ENDER_PEARL));
        add(essênciaSai("ender_essence"), of(Items.ENDER_EYE), of(Items.ENDER_PEARL), cinza, of(Items.ENDER_PEARL), of(Items.ENDER_EYE));
        add(essênciaSai("base_essence_core"), essence("air_essence"), essence("water_essence"), cinza,
                essence("fire_essence"), essence("earth_essence"));
        add(essênciaSai("high_essence_core"), essence("lightning_essence"), essence("ice_essence"), cinza,
                essence("nature_essence"), essence("arcane_essence"));
        add(essênciaSai("pure_essence"), essence("high_essence_core"), essence("life_essence"), of(Items.DIAMOND),
                essence("ender_essence"), essence("base_essence_core"));
        add(essênciaSai("pure_essence"), essence("high_essence_core"), essence("ender_essence"), of(Items.DIAMOND),
                essence("life_essence"), essence("base_essence_core"));
        add(() -> new ItemStack(ArcanaItems.DEFICIT_CRYSTAL), essence("ender_essence"), of(Items.MAGMA_CREAM),
                of(Items.EMERALD), of(Items.OBSIDIAN), essence("ender_essence"));
        add(() -> new ItemStack(ArcanaItems.DEFICIT_CRYSTAL), essence("ender_essence"), of(Items.OBSIDIAN),
                of(Items.EMERALD), of(Items.MAGMA_CREAM), essence("ender_essence"));
    }
}
