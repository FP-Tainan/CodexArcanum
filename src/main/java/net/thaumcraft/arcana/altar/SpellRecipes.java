package net.thaumcraft.arcana.altar;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Block;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.BoundToolItem;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellPart;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * O que cada peça de feitiço pede no <b>Altar de Criação</b>: o {@code getRecipeItems()} das 117 peças do Ars
 * Magica 2, na ordem do original.
 *
 * <p>As listas foram lidas do bytecode da 1.4.0.009, entrada por entrada, e cada coisa de 2014 virou a de hoje:
 * o peixe cru é o bacalhau, a laje de pedra é a de pedra lisa, a lã é a branca, a rosa é a papoula, o mapa é o
 * vazio, a garrafa d'água é a poção de água. Uma poção pedida vale em qualquer forma (de beber, de arremesso ou
 * persistente) e em qualquer grau, como o altar do original, que só olhava o efeito.
 *
 * <p>Três coisas não são itens:
 * <ul>
 *   <li>o <b>Etherium</b>: um par {@code "E:tipos", quantia} que o altar tira da rede quando se liga a alavanca;
 *   <li>a <b>tinta da Cor</b>: no original qualquer tinta servia e a cor era a da tinta jogada; aqui a cor já
 *       vem escolhida no livro, e o altar pede <i>aquela</i> tinta;
 *   <li>o <b>Catalisador de Vínculo</b>: no original qualquer um servia e escolhia a ferramenta; aqui cada
 *       ferramenta é uma Forma, e ela pede o catalisador dela.
 * </ul>
 *
 * <p>Duas peças do original não têm receita — o {@code ScrambleSynapses} e o {@code Nauseate} devolvem lista
 * vazia — e não se fazem no altar, como lá. As duas que este porte acrescentou, a Legião e o Levantar os Mortos,
 * ganharam uma receita no espírito das vizinhas.
 */
public final class SpellRecipes {
    private SpellRecipes() {
    }

    /** Um reagente: ou uma coisa que se joga, ou Etherium que a rede paga. */
    public sealed interface Reagent permits Thing, Power {
    }

    /**
     * Uma coisa que se joga no altar.
     *
     * @param icon    o que o livro mostra e o púlpito faz flutuar
     * @param accepts o que o altar aceita no lugar dela
     */
    public record Thing(Supplier<ItemStack> icon, Predicate<ItemStack> accepts) implements Reagent {
        public Component name() {
            return this.icon.get().getHoverName();
        }
    }

    /**
     * Etherium tirado da rede: o par {@code "E:..."} do original.
     *
     * @param flags  os tipos que servem, em bandeiras (Luz 1, Neutro 2, Trevas 4)
     * @param amount quanto
     */
    public record Power(int flags, int amount) implements Reagent {
        public boolean accepts(PowerType qual) {
            return (this.flags & qual.id()) != 0;
        }
    }

    /** Um passo do guia: o reagente e a peça que ele completa. */
    public record Step(SpellPart part, Reagent reagent, boolean last) {
    }

    /** A poção que se mostra para cada efeito pedido. */
    private static final Map<Holder<MobEffect>, Holder<net.minecraft.world.item.alchemy.Potion>> POÇÕES = Map.of(
            MobEffects.INSTANT_HEALTH, Potions.HEALING,
            MobEffects.NIGHT_VISION, Potions.NIGHT_VISION,
            MobEffects.INVISIBILITY, Potions.INVISIBILITY,
            MobEffects.SPEED, Potions.SWIFTNESS,
            MobEffects.INSTANT_DAMAGE, Potions.HARMING,
            MobEffects.WEAKNESS, Potions.WEAKNESS);

    /** As receitas, pelo nome do original em minúsculas e sem traços. */
    private static final Map<String, List<Reagent>> RECIPES = new HashMap<>();

    /** O lugar do catalisador na receita do Vínculo: trocado pelo de cada ferramenta. */
    private static final Reagent CATALYST = new Thing(() -> ItemStack.EMPTY, pilha -> false);
    /** O lugar da tinta na receita da Cor: trocado pela tinta escolhida. */
    private static final Reagent DYE = new Thing(() -> new ItemStack(Items.DYE.pick(DyeColor.WHITE)),
            pilha -> Modifiers.dye(pilha) != null);

    static {
        r("aoe",
                mat("moonstone"),
                ess("air_essence"),
                power(7, 1000),
                v(Items.TNT));
        r("beam",
                foco("focus_standard"),
                mat("blue_topaz"),
                mat("blue_topaz"),
                mat("purified_vinteum"),
                b(ArcanaBlocks.AUM),
                power(2, 500));
        r("binding",
                mat("chimerite"),
                v(Items.WOODEN_SWORD),
                v(Items.STONE_SHOVEL),
                v(Items.IRON_HOE),
                v(Items.GOLDEN_AXE),
                v(Items.DIAMOND_PICKAXE),
                CATALYST);
        r("chain",
                mat("sunstone"),
                v(Items.LEAD),
                v(Items.IRON_INGOT),
                v(Items.TRIPWIRE_HOOK),
                v(Items.STRING));
        r("channel",
                mat("arcane_ash"),
                ess("arcane_essence"),
                b(ArcanaBlocks.TARMA_ROOT),
                power(7, 500));
        r("projectile",
                mat("vinteum_dust"),
                v(Items.ARROW),
                v(Items.SNOWBALL));
        r("rune",
                rune(DyeColor.BLUE),
                rune(DyeColor.RED),
                rune(DyeColor.WHITE),
                rune(DyeColor.BLACK),
                rune(DyeColor.ORANGE),
                rune(DyeColor.PURPLE),
                rune(DyeColor.YELLOW));
        r("self",
                b(ArcanaBlocks.AUM),
                mat("vinteum_dust"),
                foco("focus_lesser"),
                power(2, 500));
        r("touch",
                mat("vinteum_dust"),
                v(Items.FEATHER),
                v(Items.COD),
                v(Items.CLAY_BALL));
        r("zone",
                b(ArcanaBlocks.TARMA_ROOT),
                mat("moonstone"),
                mat("sunstone"),
                v(Items.DIAMOND));
        r("contingency_fall",
                v(Items.CLOCK),
                v(Items.FEATHER),
                b(ArcanaBlocks.TARMA_ROOT),
                mat("purified_vinteum"),
                ess("air_essence"),
                power(7, 5000));
        r("contingency_damage",
                v(Items.CLOCK),
                ess("lightning_essence"),
                v(Items.DIAMOND_SWORD),
                b(ArcanaBlocks.TARMA_ROOT),
                mat("moonstone"),
                power(7, 5000));
        r("contingency_fire",
                v(Items.CLOCK),
                v(Items.MAGMA_CREAM),
                b(ArcanaBlocks.TARMA_ROOT),
                ess("fire_essence"),
                mat("sunstone"),
                power(7, 5000));
        r("contingency_health",
                v(Items.CLOCK),
                potion(MobEffects.INSTANT_HEALTH),
                b(ArcanaBlocks.TARMA_ROOT),
                mat("blue_topaz"),
                power(7, 5000),
                ess("life_essence"));
        r("contingency_death",
                v(Items.CLOCK),
                ess("ender_essence"),
                v(Items.STONE),
                v(Items.SMOOTH_STONE_SLAB),
                v(Items.SMOOTH_STONE_SLAB),
                v(Items.SMOOTH_STONE_SLAB),
                v(Items.BLAZE_POWDER),
                b(ArcanaBlocks.TARMA_ROOT),
                mat("arcane_ash"),
                power(4, 5000));
        r("wall",
                mat("vinteum_dust"),
                b(ArcanaBlocks.MAGIC_WALL),
                v(Items.COBBLESTONE_WALL),
                v(Items.OAK_FENCE),
                b(ArcanaBlocks.MAGIC_WALL),
                power(7, 2500));
        r("wave",
                mat("vinteum_dust"),
                b(ArcanaBlocks.MAGIC_WALL),
                power(7, 25000));
        r("summon",
                mat("chimerite"),
                mat("purified_vinteum"),
                b(ArcanaBlocks.CERUBLOSSOM),
                foco("focus_monster"),
                phylactery(true),
                power(4, 1500));
        r("accelerate",
                rune(DyeColor.YELLOW),
                v(Items.LEATHER_BOOTS),
                v(Items.REDSTONE));
        r("astraldistortion",
                rune(DyeColor.PURPLE),
                v(Items.ENDER_EYE));
        r("attract",
                rune(DyeColor.BLACK),
                v(Items.IRON_INGOT));
        r("banishrain",
                rune(DyeColor.BLUE),
                v(Items.GOLD_INGOT));
        r("blind",
                rune(DyeColor.BLACK),
                potion(MobEffects.WEAKNESS),
                potion(MobEffects.NIGHT_VISION));
        r("blink",
                rune(DyeColor.PURPLE),
                v(Items.ENDER_PEARL));
        r("chronoanchor",
                rune(DyeColor.WHITE),
                v(Items.CLOCK),
                v(Items.NETHER_STAR));
        r("createwater",
                rune(DyeColor.BLUE),
                v(Items.WATER_BUCKET));
        r("dig",
                rune(DyeColor.ORANGE),
                v(Items.IRON_SHOVEL),
                v(Items.IRON_PICKAXE));
        r("disarm",
                rune(DyeColor.ORANGE),
                v(Items.IRON_SWORD));
        r("dispel",
                rune(DyeColor.PURPLE),
                mat("arcane_ash"),
                mat("blue_topaz"),
                v(Items.MILK_BUCKET));
        r("divineintervention",
                rune(DyeColor.PURPLE),
                tag(ItemTags.BEDS, Items.BED.pick(DyeColor.RED)),
                v(Items.ENDER_PEARL));
        r("drought",
                rune(DyeColor.ORANGE),
                v(Items.SAND),
                v(Items.DEAD_BUSH));
        r("enderintervention",
                rune(DyeColor.PURPLE),
                v(Items.OBSIDIAN),
                v(Items.OBSIDIAN),
                v(Items.FLINT_AND_STEEL),
                v(Items.ENDER_PEARL));
        r("entangle",
                rune(DyeColor.GREEN),
                v(Items.VINE),
                v(Items.SLIME_BALL));
        r("firedamage",
                rune(DyeColor.RED),
                v(Items.FLINT_AND_STEEL),
                mat("vinteum_dust"));
        r("flight",
                rune(DyeColor.WHITE),
                v(Items.NETHER_STAR),
                v(Items.GHAST_TEAR));
        r("fling",
                rune(DyeColor.WHITE),
                v(Items.PISTON));
        r("forge",
                rune(DyeColor.RED),
                v(Items.FURNACE));
        r("freeze",
                rune(DyeColor.BLUE),
                v(Items.SNOW_BLOCK));
        r("frostdamage",
                rune(DyeColor.BLUE),
                v(Items.SNOWBALL),
                mat("blue_topaz"));
        r("gravitywell",
                rune(DyeColor.GREEN),
                v(Items.STRING),
                v(Items.STONE));
        r("grow",
                rune(DyeColor.GREEN),
                v(Items.BONE_MEAL),
                b(ArcanaBlocks.WITCHWOOD_LOG));
        r("harvestplants",
                rune(DyeColor.GREEN),
                v(Items.SHEARS));
        r("haste",
                rune(DyeColor.YELLOW),
                v(Items.REDSTONE),
                v(Items.GLOWSTONE_DUST));
        r("heal",
                rune(DyeColor.GREEN),
                b(ArcanaBlocks.AUM));
        r("ignition",
                rune(DyeColor.ORANGE),
                v(Items.FLINT_AND_STEEL));
        r("invisibility",
                rune(DyeColor.BLACK),
                mat("chimerite"),
                potion(MobEffects.INVISIBILITY));
        r("knockback",
                rune(DyeColor.YELLOW),
                v(Items.PISTON));
        r("leap",
                rune(DyeColor.WHITE),
                v(Items.HOPPER));
        r("levitate",
                rune(DyeColor.WHITE),
                b(ArcanaBlocks.TARMA_ROOT));
        r("lifedrain",
                rune(DyeColor.BLACK),
                mat("sunstone"),
                b(ArcanaBlocks.AUM));
        r("lifetap",
                rune(DyeColor.BLACK),
                b(ArcanaBlocks.AUM));
        r("light",
                rune(DyeColor.WHITE),
                b(ArcanaBlocks.CERUBLOSSOM),
                v(Items.TORCH),
                b(ArcanaBlocks.VINTEUM_TORCH));
        r("lightningdamage",
                rune(DyeColor.YELLOW),
                v(Items.IRON_INGOT),
                v(Items.STICK),
                mat("vinteum_dust"));
        r("magicdamage",
                rune(DyeColor.PURPLE),
                v(Items.LAPIS_LAZULI),
                v(Items.BOOK),
                v(Items.STONE_SWORD));
        r("manadrain",
                rune(DyeColor.BLACK),
                mat("moonstone"),
                mat("vinteum_dust"));
        r("mark",
                rune(DyeColor.RED),
                v(Items.MAP));
        r("nightvision",
                rune(DyeColor.GREEN),
                potion(MobEffects.NIGHT_VISION));
        r("physicaldamage",
                rune(DyeColor.RED),
                v(Items.IRON_SWORD));
        r("plant",
                rune(DyeColor.GREEN),
                v(Items.WHEAT_SEEDS),
                tag(ItemTags.SAPLINGS, Items.OAK_SAPLING),
                v(Items.WHEAT_SEEDS));
        r("plow",
                rune(DyeColor.GREEN),
                v(Items.STONE_HOE));
        r("randomteleport",
                rune(DyeColor.BLACK),
                v(Items.ENDER_PEARL));
        r("recall",
                rune(DyeColor.ORANGE),
                v(Items.COMPASS),
                v(Items.MAP),
                v(Items.ENDER_PEARL));
        r("reflect",
                rune(DyeColor.WHITE),
                v(Items.GLASS),
                v(Items.IRON_BLOCK),
                b(ArcanaBlocks.WITCHWOOD_LOG));
        r("regeneration",
                rune(DyeColor.BLUE),
                v(Items.GOLDEN_APPLE));
        r("repel",
                rune(DyeColor.WHITE),
                v(Items.WATER_BUCKET));
        r("rift",
                rune(DyeColor.WHITE),
                rune(DyeColor.PURPLE),
                v(Items.CHEST),
                v(Items.ENDER_EYE));
        r("shield",
                rune(DyeColor.BLUE),
                v(Items.IRON_CHESTPLATE));
        r("slow",
                rune(DyeColor.GREEN),
                v(Items.SLIME_BALL));
        r("slowfall",
                rune(DyeColor.WHITE),
                v(Items.FEATHER));
        r("storm",
                rune(DyeColor.YELLOW),
                mat("blue_topaz"),
                v(Items.GHAST_TEAR));
        r("swiftswim",
                rune(DyeColor.BLUE),
                v(Items.COD),
                v(Items.FISHING_ROD));
        r("telekinesis",
                rune(DyeColor.PURPLE),
                v(Items.STICKY_PISTON),
                v(Items.CHEST));
        r("transplace",
                rune(DyeColor.RED),
                v(Items.COMPASS),
                rune(DyeColor.BLUE),
                v(Items.ENDER_PEARL));
        r("truesight",
                rune(DyeColor.BLUE),
                mat("chimerite"),
                v(Items.GLASS_PANE));
        r("waterbreathing",
                rune(DyeColor.BLUE),
                b(ArcanaBlocks.WAKEBLOOM),
                v(Items.SUGAR_CANE));
        r("waterygrave",
                rune(DyeColor.BLUE),
                v(Items.STONE),
                v(Items.LEATHER_BOOTS));
        r("charm",
                rune(DyeColor.RED),
                ess("life_essence"),
                phylactery(false));
        r("meltarmor",
                v(Items.SPONGE));
        r("drown",
                rune(DyeColor.BLUE),
                rune(DyeColor.BLACK),
                v(Items.WATER_BUCKET),
                v(Items.STRING),
                mat("blue_topaz"));
        r("blizzard",
                ess("ice_essence"),
                mat("blue_topaz"),
                v(Items.ICE),
                ess("ice_essence"));
        r("daylight",
                mat("sunstone"),
                v(Items.CLOCK),
                ess("pure_essence"));
        r("fallingstar",
                ess("arcane_essence"),
                mat("arcane_ash"),
                ess("arcane_essence"),
                b(ArcanaBlocks.MANA_BATTERY),
                v(Items.LAVA_BUCKET));
        r("firerain",
                ess("fire_essence"),
                mat("arcane_ash"),
                v(Items.NETHERRACK),
                ess("fire_essence"),
                v(Items.LAVA_BUCKET));
        r("manalink",
                b(ArcanaBlocks.MANA_BATTERY),
                b(ArcanaBlocks.ESSENCE_CONDUIT),
                it(() -> ArcanaItems.CRYSTAL_WRENCH),
                foco("focus_mana"));
        r("manashield",
                foco("focus_mana"),
                it(() -> ArcanaItems.BATTLEMAGE_ARMOR),
                it(() -> ArcanaItems.MAGE_ROBES));
        r("moonrise",
                mat("moonstone"),
                v(Items.CLOCK),
                ess("pure_essence"));
        r("wizardsautumn",
                v(Items.OAK_SAPLING),
                rune(DyeColor.GREEN),
                v(Items.STICK),
                v(Items.IRON_INGOT));
        r("appropriation",
                v(Items.ENDER_PEARL),
                b(ArcanaBlocks.MATERIAL_BLOCKS.get("chimerite")),
                v(Items.CHEST));
        r("fury",
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                v(Items.COD),
                mat("sunstone"));
        r("silence",
                v(Items.WOOL.pick(DyeColor.WHITE)),
                mat("arcane_ash"),
                v(Items.JUKEBOX),
                v(Items.WOOL.pick(DyeColor.WHITE)));
        r("placeblock",
                v(Items.STONE_AXE),
                v(Items.STONE_PICKAXE),
                v(Items.STONE_SHOVEL),
                v(Items.CHEST));
        r("shrink",
                v(Items.BROWN_MUSHROOM),
                v(Items.STONE_BUTTON),
                v(Items.BONE),
                v(Items.GOLD_NUGGET),
                v(Items.SPIDER_EYE),
                it(() -> ArcanaItems.MANA_CAKE));
        r("bounce",
                ess("earth_essence"),
                v(Items.SLIME_BALL));
        r("speed",
                ess("lightning_essence"),
                v(Items.LEATHER_BOOTS),
                v(Items.CARROT),
                potion(MobEffects.SPEED));
        r("gravity",
                ess("earth_essence"),
                v(Items.COMPASS));
        r("damage",
                ess("ender_essence"),
                v(Items.IRON_SWORD),
                potion(MobEffects.INSTANT_DAMAGE));
        r("healing",
                ess("life_essence"),
                v(Items.EGG),
                potion(MobEffects.INSTANT_HEALTH));
        r("velocityadded",
                ess("ice_essence"),
                v(Items.FEATHER),
                v(Items.OAK_BOAT),
                v(Items.MINECART));
        r("radius",
                ess("fire_essence"),
                v(Items.GLOWSTONE_DUST),
                v(Items.TNT));
        r("duration",
                ess("air_essence"),
                v(Items.REDSTONE));
        r("runeprocs",
                ess("arcane_essence"),
                rune(DyeColor.BLUE),
                rune(DyeColor.WHITE),
                rune(DyeColor.PURPLE),
                rune(DyeColor.BLACK));
        r("range",
                ess("arcane_essence"),
                v(Items.ARROW),
                v(Items.SNOWBALL),
                v(Items.REDSTONE));
        r("lunar",
                ess("nature_essence"),
                mat("moonstone"),
                v(Items.CLOCK));
        r("targetnonsolid",
                ess("water_essence"),
                water(),
                v(Items.POPPY),
                v(Items.BROWN_MUSHROOM),
                b(ArcanaBlocks.CERUBLOSSOM));
        r("solar",
                ess("nature_essence"),
                mat("sunstone"),
                v(Items.CLOCK));
        r("piercing",
                ess("ice_essence"),
                v(Items.ARROW),
                v(Items.EMERALD));
        r("colour",
                mat("chimerite"),
                DYE);
        r("miningpower",
                ess("earth_essence"),
                v(Items.DIAMOND_PICKAXE));
        r("prosperity",
                v(Items.GOLD_INGOT),
                ess("base_essence_core"),
                v(Items.GOLD_INGOT));
        r("buffpower",
                v(Items.GLASS_BOTTLE),
                v(Items.REDSTONE),
                v(Items.GLOWSTONE_DUST),
                v(Items.GHAST_TEAR),
                v(Items.SPIDER_EYE),
                v(Items.NETHER_WART),
                v(Items.GUNPOWDER),
                v(Items.EMERALD));
        r("dismembering",
                ess("high_essence_core"),
                v(Items.WITHER_SKELETON_SKULL),
                v(Items.BONE));
        r("feathertouch",
                ess("air_essence"),
                v(Items.FEATHER),
                mat("chimerite"));

        // o que o porte acrescentou: a Legião (o ExtraSummon dos Talentos) e o Levantar os Mortos
        r("legion",
                mat("moonstone"),
                phylactery(false),
                v(Items.BONE),
                power(4, 1000));
        r("raisedead",
                v(Items.BONE),
                v(Items.ROTTEN_FLESH),
                ess("life_essence"),
                ess("ender_essence"),
                power(4, 1500));
    }

    // ------------------------------------------------------------------ montar a tabela

    private static void r(String nome, Reagent... quais) {
        RECIPES.put(chave(nome), List.of(quais));
    }

    private static String chave(String nome) {
        return nome.toLowerCase(Locale.ROOT).replace("_", "");
    }

    private static Reagent v(Item qual) {
        return new Thing(() -> new ItemStack(qual), pilha -> pilha.is(qual));
    }

    private static Reagent it(Supplier<Item> qual) {
        return new Thing(() -> new ItemStack(qual.get()), pilha -> pilha.is(qual.get()));
    }

    private static Reagent b(Block qual) {
        return v(qual.asItem());
    }

    private static Reagent mat(String nome) {
        return it(() -> ArcanaItems.MATERIALS.get(nome));
    }

    private static Reagent ess(String nome) {
        return it(() -> ArcanaItems.ESSENCES.get(nome));
    }

    private static Reagent foco(String nome) {
        return it(() -> ArcanaItems.FOCI.get(nome));
    }

    private static Reagent rune(DyeColor cor) {
        return it(() -> ArcanaItems.RUNES.get(cor));
    }

    private static Reagent tag(TagKey<Item> quais, Item mostra) {
        return new Thing(() -> new ItemStack(mostra), pilha -> pilha.is(quais));
    }

    private static Reagent power(int flags, int quanto) {
        return new Power(flags, quanto);
    }

    /** A garrafa d'água: a {@code potionitem} sem dano do original. */
    private static Reagent water() {
        return new Thing(() -> PotionContents.createItemStack(Items.POTION, Potions.WATER),
                pilha -> pilha.is(Items.POTION) && pilha.getOrDefault(DataComponents.POTION_CONTENTS,
                        PotionContents.EMPTY).is(Potions.WATER));
    }

    /** Qualquer poção com aquele efeito, de qualquer forma e grau: o {@code "P:..."} do original. */
    private static Reagent potion(Holder<MobEffect> efeito) {
        Holder<net.minecraft.world.item.alchemy.Potion> mostra = POÇÕES.getOrDefault(efeito, Potions.WATER);
        return new Thing(() -> PotionContents.createItemStack(Items.POTION, mostra), pilha -> {
            if (!pilha.is(Items.POTION) && !pilha.is(Items.SPLASH_POTION) && !pilha.is(Items.LINGERING_POTION)) {
                return false;
            }
            PotionContents dentro = pilha.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            for (var efeitoDela : dentro.getAllEffects()) {
                if (efeitoDela.getEffect().equals(efeito)) return true;
            }
            return false;
        });
    }

    /** A Filactéria de Cristal: a cheia é a do Invocar, a vazia é a da Legião. */
    private static Reagent phylactery(boolean cheia) {
        return new Thing(() -> {
            ItemStack mostra = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
            if (cheia) CrystalPhylacteryItem.addFill(mostra, net.minecraft.world.entity.EntityTypes.SKELETON, 100.0f);
            return mostra;
        }, pilha -> pilha.is(ArcanaItems.CRYSTAL_PHYLACTERY)
                && (cheia ? CrystalPhylacteryItem.isFull(pilha) : CrystalPhylacteryItem.contents(pilha) == null));
    }

    // ------------------------------------------------------------------ perguntar

    /**
     * O que aquela peça pede, já com o catalisador e a tinta no lugar, ou {@code null} se ela não se faz no
     * altar (as duas sem receita do original).
     *
     * @param tinta a tinta do original que a Cor escolheu, se for a Cor
     */
    public static @Nullable List<Reagent> of(SpellPart peça, @Nullable Integer tinta) {
        String nome = peça.name();
        BoundToolItem.Kind vínculo = null;
        if (nome.startsWith("binding_")) {
            vínculo = BoundToolItem.Kind.valueOf(nome.substring("binding_".length()).toUpperCase(Locale.ROOT));
            nome = "binding";
        }
        List<Reagent> lista = RECIPES.get(chave(ALIASES.getOrDefault(nome, nome)));
        if (lista == null || lista.isEmpty()) return null;
        List<Reagent> feita = new ArrayList<>(lista.size());
        for (Reagent qual : lista) {
            if (qual == CATALYST && vínculo != null) {
                BoundToolItem.Kind ferramenta = vínculo;
                feita.add(it(() -> ArcanaItems.BINDING_CATALYSTS.get(ferramenta)));
            } else if (qual == DYE && tinta != null && Modifiers.dyeOfTint(tinta) != null) {
                feita.add(v(Items.DYE.pick(Modifiers.dyeOfTint(tinta))));
            } else {
                feita.add(qual);
            }
        }
        return List.copyOf(feita);
    }

    /** Os nomes do porte que não batem com os do original. */
    private static final Map<String, String> ALIASES = Map.of(
            "levitation", "levitate",
            "target_nonsolid_blocks", "targetnonsolid",
            "procs", "runeprocs",
            "raise_dead", "raisedead");

    /** Se a peça se faz no altar. */
    public static boolean craftable(SpellPart peça) {
        return of(peça, null) != null;
    }

    /**
     * O guia do feitiço inteiro: o que se joga no altar, na ordem. É o {@code spell_combo} do livro: etapa por
     * etapa, a Forma e depois as Essências e os Modificadores dela, cada peça com os seus reagentes.
     *
     * @return o guia, ou {@code null} se alguma peça não se fizer no altar
     */
    public static @Nullable List<Step> guide(Spell feitiço) {
        List<Step> guia = new ArrayList<>();
        for (Spell.Stage etapa : feitiço.stages()) {
            List<SpellPart> peças = new ArrayList<>();
            peças.add(etapa.shape());
            peças.addAll(etapa.essences());
            peças.addAll(etapa.modifiers());
            for (SpellPart peça : peças) {
                List<Reagent> pede = of(peça, etapa.data().get(peça.name()));
                if (pede == null) return null;
                for (int i = 0; i < pede.size(); i++) guia.add(new Step(peça, pede.get(i), i == pede.size() - 1));
            }
        }
        return List.copyOf(guia);
    }

    /** O nome de um tipo de Etherium para o livro: "Etherium (Luz/Neutro)". */
    public static Component powerName(Power quanto) {
        var nomes = new ArrayList<Component>();
        for (PowerType qual : PowerType.ALL) if (quanto.accepts(qual)) nomes.add(Component.translatable(qual.key()));
        var texto = Component.translatable("tc.altar.etherium");
        texto.append(" (");
        for (int i = 0; i < nomes.size(); i++) {
            if (i > 0) texto.append("/");
            texto.append(nomes.get(i));
        }
        return texto.append(")");
    }

    /**
     * A lista de materiais do livro: cada coisa uma vez, com quantas vezes ela aparece, e o Etherium somado por
     * tipo. Começa com a Runa em Branco e acaba com o Pergaminho, que são o começo e o fim do altar.
     */
    public static Map<String, Integer> materials(List<Step> guia) {
        Map<String, Integer> lista = new LinkedHashMap<>();
        lista.put(new ItemStack(ArcanaItems.RUNE_BLANK).getHoverName().getString(), 1);
        for (Step passo : guia) {
            if (passo.reagent() instanceof Thing coisa) {
                lista.merge(coisa.name().getString(), 1, Integer::sum);
            } else if (passo.reagent() instanceof Power força) {
                lista.merge(powerName(força).getString(), força.amount(), Integer::sum);
            }
        }
        lista.merge(new ItemStack(ArcanaItems.SPELL_PARCHMENT).getHoverName().getString(), 1, Integer::sum);
        return lista;
    }
}
