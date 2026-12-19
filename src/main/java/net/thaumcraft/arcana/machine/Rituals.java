package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Os <b>Rituais</b>: o {@code RitualShapeHelper} e o {@code IRitualInteraction} da 1.4.0.009.
 *
 * <p>Um ritual é um feitiço comum lançado no <b>meio de uma figura de giz</b>, com os <b>reagentes</b>
 * jogados no chão em volta. Não há bloco de ritual nem máquina: quem confere é a própria essência, na hora
 * em que pega. Se a figura estiver desenhada e no chão estiverem exatamente os itens que ela pede, o feitiço
 * faz outra coisa — mais forte, ou de outro tipo.
 *
 * <p>São <b>quatro figuras</b>, todas no mesmo andar do meio:
 * <ul>
 *   <li>a <b>ampulheta</b> ({@link #HOURGLASS}), que se desenha virada para o norte ou para o leste, e dá
 *       <b>uma hora a mais por grau</b> às bênçãos;</li>
 *   <li>a <b>corrupção</b> ({@link #CORRUPTION}), com quatro <b>Velas de Proteção</b>, que transforma o
 *       Obelisco em <b>Aurem Negro</b> com o Dano de Fogo;</li>
 *   <li>a <b>purificação</b> ({@link #PURIFICATION}), também com quatro velas, que o transforma em
 *       <b>Prisma Celeste</b> com a Luz;</li>
 *   <li>e a <b>cruz no anel</b> ({@link #RINGED_CROSS}), a do Retorno e da Transposição, que fica desenhada
 *       mas sem rito nenhum por enquanto: os dois pedem peças que ainda não chegaram (veja o PORTE.md).</li>
 * </ul>
 *
 * <p><b>Os reagentes contam um por um, e não por quantidade.</b> O original conta os <i>montes</i> no chão,
 * e não os itens: um monte de sessenta e quatro pós de pedra-luminosa vale o mesmo que um pó só — e o rito
 * <b>come o monte inteiro</b>. E tem de haver exatamente tantos montes quanto reagentes: um item a mais
 * caído na roda, mesmo que seja lixo, e o rito não pega.
 */
public final class Rituals {
    /** O raio, em blocos, em que o rito procura os reagentes: um quadrado de sete por sete. */
    public static final int RADIUS = 3;
    /** A hora a mais que a ampulheta dá, por grau. */
    public static final int HOUR = 3600;

    /** A <b>cruz no anel</b>: dezesseis riscos, a do Retorno e da Transposição. */
    public static final Multiblock RINGED_CROSS = new Multiblock("ringedCross");
    /** A <b>ampulheta</b>, virada para o norte ou para o leste. */
    public static final Multiblock HOURGLASS = new Multiblock("hourglass");
    /** A <b>corrupção</b>: giz e quatro velas, virada para o norte ou para o leste. */
    public static final Multiblock CORRUPTION = new Multiblock("corruption");
    /** A <b>purificação</b>: giz em volta e uma vela em cada canto. */
    public static final Multiblock PURIFICATION = new Multiblock("purification");

    /**
     * Um rito: a figura e os reagentes que ela pede.
     *
     * @param figure   a figura de giz
     * @param reagents o que tem de estar no chão, um monte de cada
     */
    public record Rite(Multiblock figure, List<Supplier<ItemStack>> reagents) {
    }

    private static final Map<String, Rite> RITES = new HashMap<>();

    static {
        Block giz = ArcanaBlocks.WIZARD_CHALK;
        Block vela = ArcanaBlocks.WARDING_CANDLE;

        int[][] cruz = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 2}, {0, 2}, {-1, 2}, {1, -2}, {0, -2}, {-1, -2},
                {2, 1}, {2, 0}, {2, -1}, {-2, 1}, {-2, 0}, {-2, -1}};
        for (int[] c : cruz) RINGED_CROSS.add(c[0], 0, c[1], giz);

        var leste = HOURGLASS.createGroup("WE", 2);
        var norte = HOURGLASS.createGroup("NS", 2);
        int[][] ampulheta = {{0, 0}, {-1, 1}, {-1, -1}, {1, 1}, {1, -1}, {-2, 1}, {-2, 0}, {-2, -1},
                {2, 1}, {2, 0}, {2, -1}};
        for (int[] c : ampulheta) {
            HOURGLASS.add(leste, c[0], 0, c[1], giz);
            // a outra é a mesma virada um quarto de volta
            HOURGLASS.add(norte, c[1], 0, c[0], giz);
        }

        var ns = CORRUPTION.createGroup("NS", 2);
        var we = CORRUPTION.createGroup("WE", 2);
        int[][] corrupção = {{0, 1}, {0, -1}, {1, 2}, {1, -2}, {-1, 2}, {-1, -2}, {2, 2}, {2, 0}, {2, -2},
                {-2, 2}, {-2, 0}, {-2, -2}, {3, 1}, {3, -1}, {-3, 1}, {-3, -1}};
        int[][] velasCorrupção = {{2, 1}, {2, -1}, {-2, 1}, {-2, -1}};
        for (int[] c : corrupção) {
            CORRUPTION.add(ns, c[0], 0, c[1], giz);
            CORRUPTION.add(we, c[1], 0, c[0], giz);
        }
        for (int[] c : velasCorrupção) {
            CORRUPTION.add(ns, c[0], 0, c[1], vela);
            CORRUPTION.add(we, c[1], 0, c[0], vela);
        }

        int[][] purificação = {{-1, 1}, {-1, -1}, {1, 1}, {1, -1}, {-2, 1}, {-2, -1}, {2, 1}, {2, -1},
                {1, -2}, {-1, -2}, {1, 2}, {-1, 2}, {-3, 1}, {-3, 0}, {-3, -1}, {3, 1}, {3, 0}, {3, -1},
                {1, -3}, {0, -3}, {-1, -3}, {1, 3}, {0, 3}, {-1, 3}};
        for (int[] c : purificação) PURIFICATION.add(c[0], 0, c[1], giz);
        for (int[] c : new int[][]{{-2, 2}, {-2, -2}, {2, 2}, {2, -2}}) PURIFICATION.add(c[0], 0, c[1], vela);

        // as bênçãos da ampulheta: as mesmas vinte e uma do original
        ampulheta("blind", item(Items.CARROT), item(Items.POISONOUS_POTATO));
        ampulheta("charm", item(Items.WHEAT), item(Items.WHEAT_SEEDS), item(Items.CARROT));
        ampulheta("entangle", item(Items.SLIME_BALL), item(Items.COBWEB));
        ampulheta("flight", item(Items.FEATHER), () -> new ItemStack(ArcanaItems.ESSENCES.get("air_essence")),
                () -> new ItemStack(ArcanaBlocks.TARMA_ROOT));
        ampulheta("freeze", item(Items.ICE));
        ampulheta("fury", () -> PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS),
                () -> PotionContents.createItemStack(Items.POTION, Potions.STRENGTH));
        ampulheta("gravity_well", item(Items.BLAZE_POWDER));
        ampulheta("haste", item(Items.GLOWSTONE_DUST));
        ampulheta("invisibility", item(Items.ENDER_EYE));
        ampulheta("leap", item(Items.FERMENTED_SPIDER_EYE));
        ampulheta("levitation", item(Items.FEATHER), () -> new ItemStack(ArcanaBlocks.TARMA_ROOT));
        ampulheta("night_vision", item(Items.TORCH));
        ampulheta("shield", item(Items.IRON_INGOT));
        ampulheta("shrink", item(Items.BLAZE_ROD));
        ampulheta("slow", item(Items.SLIME_BALL));
        ampulheta("slowfall", item(Items.FEATHER));
        ampulheta("swift_swim", item(Items.COD));
        ampulheta("true_sight", () -> new ItemStack(ArcanaItems.MATERIALS.get("vinteum_dust")));
        ampulheta("water_breathing", item(Items.SUGAR_CANE));
        ampulheta("watery_grave", item(Items.STONE));
        ampulheta("mana_shield", () -> new ItemStack(ArcanaItems.ESSENCES.get("arcane_essence")),
                () -> new ItemStack(ArcanaItems.MANA_POTION_BUNDLES.get(net.thaumcraft.arcana.ManaPotionItem.Tier.LEGENDARY)));

        // o Banir Chuva ao contrário: na ampulheta, com um balde d'água e um bloco de neve, ele chama a chuva
        RITES.put("banish_rain", new Rite(HOURGLASS, List.of(item(Items.WATER_BUCKET), item(Items.SNOW_BLOCK))));
        // os dois do Obelisco
        RITES.put("fire_damage", new Rite(CORRUPTION, List.of(
                () -> new ItemStack(ArcanaItems.FOCI.get("focus_monster")),
                () -> new ItemStack(ArcanaItems.MATERIALS.get("sunstone")))));
        RITES.put("light", new Rite(PURIFICATION, List.of(
                () -> new ItemStack(ArcanaItems.MATERIALS.get("moonstone")),
                () -> new ItemStack(ArcanaItems.FOCI.get("focus_mana")))));
        // a Vida por Mana, a Distorção Astral e a Fenda, num gerador de monstros, o esvaziam: vira o Gerador Inerte
        for (String essência : new String[]{"life_tap", "astral_distortion", "rift"}) {
            RITES.put(essência, new Rite(CORRUPTION, List.of(
                    () -> new ItemStack(ArcanaItems.FOCI.get("focus_monster")),
                    () -> new ItemStack(ArcanaItems.ESSENCES.get("ender_essence")))));
        }
    }

    private Rituals() {
    }

    private static Supplier<ItemStack> item(Item qual) {
        return () -> new ItemStack(qual);
    }

    @SafeVarargs
    private static void ampulheta(String essência, Supplier<ItemStack>... reagentes) {
        RITES.put(essência, new Rite(HOURGLASS, List.of(reagentes)));
    }

    /** O rito de uma essência, pelo nome dela, ou {@code null} se ela não tiver nenhum. */
    public static Rite of(String essência) {
        return RITES.get(essência);
    }

    /** Todos os ritos, pelo nome da essência. */
    public static Map<String, Rite> all() {
        return java.util.Collections.unmodifiableMap(RITES);
    }

    /**
     * Se o rito está montado aqui: a figura desenhada em volta deste meio, e no chão exatamente os reagentes.
     */
    public static boolean check(Level level, Rite rito, BlockPos meio) {
        if (!rito.figure().checkStructure(level, meio)) return false;
        if (rito.reagents().isEmpty()) return true;
        return matches(onTheGround(level, meio), rito.reagents());
    }

    /** Os montes caídos na roda: sete por sete, no andar do meio. */
    public static List<ItemEntity> onTheGround(Level level, BlockPos meio) {
        AABB roda = new AABB(meio.getX() - RADIUS, meio.getY(), meio.getZ() - RADIUS,
                meio.getX() + RADIUS + 1, meio.getY() + 1, meio.getZ() + RADIUS + 1);
        return level.getEntitiesOfClass(ItemEntity.class, roda, ItemEntity::isAlive);
    }

    /** Um monte para cada reagente, e nenhum a mais. */
    static boolean matches(List<ItemEntity> montes, List<Supplier<ItemStack>> pede) {
        if (montes.size() != pede.size()) return false;
        List<ItemEntity> sobra = new ArrayList<>(montes);
        for (Supplier<ItemStack> quer : pede) {
            ItemStack modelo = quer.get();
            ItemEntity achou = null;
            for (ItemEntity monte : sobra) {
                if (ItemStack.isSameItemSameComponents(monte.getItem(), modelo)) {
                    achou = monte;
                    break;
                }
            }
            if (achou == null) return false;
            sobra.remove(achou);
        }
        return true;
    }

    /** Come os reagentes: todo monte que estiver na roda, inteiro. */
    public static void consumeReagents(Level level, BlockPos meio) {
        for (ItemEntity monte : onTheGround(level, meio)) monte.discard();
    }

    /**
     * Apaga a figura do chão. O original apaga as duas direções da figura, e o que mais estiver nesses
     * lugares; aqui só sai o que é da figura — giz e vela —, e o que mais houver ali fica.
     */
    public static void consumeFigure(Rite rito, Level level, BlockPos meio) {
        rito.figure().eraseOwn(level, meio);
    }

    /**
     * A ampulheta das bênçãos: se quem leva estiver no meio dela, com os reagentes no chão, o rito come os
     * reagentes e devolve as batidas a mais — <b>uma hora por grau</b>, contando o grau zero.
     *
     * @param essência o nome da essência que está pegando
     * @param alvo     quem leva o feitiço; o meio da figura é o bloco dos pés dele
     * @param grau     quantos Poderes de Bênção há no feitiço
     * @return as batidas a somar à duração, ou zero se não houver rito
     */
    public static int hourglass(ServerLevel level, String essência, Entity alvo, int grau) {
        Rite rito = RITES.get(essência);
        if (rito == null || rito.figure() != HOURGLASS) return 0;
        BlockPos meio = BlockPos.containing(alvo.getX(), alvo.getY(), alvo.getZ());
        if (!check(level, rito, meio)) return 0;
        consumeReagents(level, meio);
        return HOUR * (grau + 1);
    }


    /**
     * O rito do gerador de monstros: a Vida por Mana, a Distorção Astral ou a Fenda lançada num gerador no meio da
     * corrupção, com um foco de monstro e uma essência do Fim no chão. O gerador some, o rito come reagentes e
     * figura, e cai um Gerador Inerte no lugar.
     *
     * @return se o rito pegou
     */
    public static boolean spawner(ServerLevel level, String essência, BlockPos onde) {
        if (!level.getBlockState(onde).is(net.minecraft.world.level.block.Blocks.SPAWNER)) return false;
        Rite rito = RITES.get(essência);
        if (rito == null || rito.figure() != CORRUPTION || !check(level, rito, onde)) return false;
        level.removeBlock(onde, false);
        consumeReagents(level, onde);
        consumeFigure(rito, level, onde);
        net.minecraft.world.entity.item.ItemEntity cai = new net.minecraft.world.entity.item.ItemEntity(level,
                onde.getX() + 0.5, onde.getY() + 0.5, onde.getZ() + 0.5, new ItemStack(ArcanaBlocks.INERT_SPAWNER));
        level.addFreshEntity(cai);
        return true;
    }

    /**
     * Os ritos do Obelisco: se o feitiço bateu num Obelisco no meio da figura certa, com os reagentes no
     * chão, o rito come reagentes e figura e o Obelisco vira outra coisa.
     *
     * @return se o rito pegou
     */
    public static boolean obelisk(ServerLevel level, String essência, BlockPos onde, Block vira) {
        if (!level.getBlockState(onde).is(ArcanaBlocks.OBELISK)) return false;
        Rite rito = RITES.get(essência);
        if (rito == null || !check(level, rito, onde)) return false;
        consumeReagents(level, onde);
        consumeFigure(rito, level, onde);
        // o que estava dentro do Obelisco cai no chão, como quando ele se quebra
        if (level.getBlockEntity(onde) instanceof net.minecraft.world.Container dentro) {
            net.minecraft.world.Containers.dropContents(level, onde, dentro);
            dentro.clearContent();
        }
        // o nó de força novo se registra sozinho, quando a peça do bloco novo entra no mundo
        level.setBlockAndUpdate(onde, vira.defaultBlockState());
        return true;
    }
}
