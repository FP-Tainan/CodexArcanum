package net.thaumcraft.arcana.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.Half;
import net.thaumcraft.arcana.ArcanaBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A figura do <b>Altar de Criação</b>: o {@code setupMultiblock} da {@code TileEntityCraftingAltar}.
 *
 * <p>São duas, a mesma virada um quarto de volta: a de pilares no eixo norte-sul ({@code craftingAltar_alt}) e a
 * de pilares no eixo leste-oeste ({@code craftingAltar}). Cada uma tem cinco andares, do altar (em cima) até o
 * piso de cinco por cinco, quatro blocos abaixo:
 * <ul>
 *   <li>o <b>material</b>: os blocos cheios e as escadas, todos de um material só — tijolo de pedra, carvalho,
 *       quartzo, tijolo do Nether, pedregulho, tijolo, arenito ou bruxamadeira —, e as Paredes Mágicas no meio
 *       dos pilares, que não mudam;
 *   <li>o <b>aumento</b>: cinco blocos iguais, quatro nos cantos de cima e um no meio do piso, de vidro a bloco
 *       de pedra-do-sol, que dizem quantas peças o feitiço pode ter;
 *   <li>o <b>púlpito</b> num canto do andar de baixo, com a <b>alavanca</b> presa no pilar do outro canto do
 *       mesmo lado.
 * </ul>
 *
 * <p>As escadas têm de estar viradas como no original, subindo para o meio; ligada ou não, a alavanca tem de
 * estar presa na parede certa. O que o original não confere (o ar do poço, onde se jogam os reagentes) também não
 * se confere aqui.
 */
public final class CraftingAltarStructure {
    private CraftingAltarStructure() {
    }

    /**
     * Um material da figura.
     *
     * @param solid  o bloco cheio
     * @param stairs a escada dele
     * @param bonus  quantas peças ele soma ao teto
     */
    public record Material(Supplier<Block> solid, Supplier<Block> stairs, int bonus) {
    }

    /** Os oito materiais, na ordem do original. */
    public static final List<Material> MATERIALS = List.of(
            new Material(() -> Blocks.STONE_BRICKS, () -> Blocks.STONE_BRICK_STAIRS, 2),
            new Material(() -> Blocks.OAK_PLANKS, () -> Blocks.OAK_STAIRS, 1),
            new Material(() -> Blocks.QUARTZ_BLOCK, () -> Blocks.QUARTZ_STAIRS, 3),
            new Material(() -> Blocks.NETHER_BRICKS, () -> Blocks.NETHER_BRICK_STAIRS, 3),
            new Material(() -> Blocks.COBBLESTONE, () -> Blocks.COBBLESTONE_STAIRS, 1),
            new Material(() -> Blocks.BRICKS, () -> Blocks.BRICK_STAIRS, 2),
            new Material(() -> Blocks.SANDSTONE, () -> Blocks.SANDSTONE_STAIRS, 1),
            new Material(() -> ArcanaBlocks.WITCHWOOD_PLANKS, () -> ArcanaBlocks.WITCHWOOD_STAIRS, 2));

    /** Os dez blocos de aumento: o de índice {@code i} dá {@code i + 1} peças. */
    public static final List<Supplier<Block>> AUGMENTS = List.of(
            () -> Blocks.GLASS, () -> Blocks.COAL_BLOCK, () -> Blocks.REDSTONE_BLOCK, () -> Blocks.IRON_BLOCK,
            () -> Blocks.LAPIS_BLOCK, () -> Blocks.GOLD_BLOCK, () -> Blocks.DIAMOND_BLOCK, () -> Blocks.EMERALD_BLOCK,
            () -> ArcanaBlocks.MATERIAL_BLOCKS.get("moonstone"), () -> ArcanaBlocks.MATERIAL_BLOCKS.get("sunstone"));

    /** O que se pede num lugar da figura. */
    private enum Kind { SOLID, WALL, STAIRS, AUGMENT }

    /** Um lugar: onde, o que, e para que lado a escada sobe e se ela é de cima. */
    private record Spot(BlockPos at, Kind kind, @Nullable Direction facing, boolean top) {
    }

    /** Um púlpito e a alavanca dele. */
    private record Lectern(BlockPos lectern, BlockPos lever, Direction facing) {
    }

    /** Uma das duas figuras. */
    private record Layout(String id, List<Spot> spots, List<Lectern> lecterns) {
    }

    /**
     * O que a conferência achou.
     *
     * @param valid     se a figura está montada
     * @param material  o material dela, ou {@code null}
     * @param maxParts  quantas peças o feitiço pode ter: o aumento mais o material, e zero sem figura
     * @param lectern   onde está o púlpito, ou {@code null}
     * @param lever     onde está a alavanca dele, ou {@code null}
     */
    public record Match(boolean valid, @Nullable Material material, int maxParts, @Nullable BlockPos lectern,
                        @Nullable BlockPos lever) {
        public static final Match NONE = new Match(false, null, 0, null, null);
    }

    static final Layout PRIMARY = primary();
    static final Layout SECONDARY = secondary();

    private static Layout primary() {
        List<Spot> s = new ArrayList<>();
        // o andar do altar: escadas subindo para o meio dos dois lados, e uma em cada ponta
        for (int z = -1; z <= 1; z++) {
            s.add(stairs(-1, 0, z, Direction.EAST, false));
            s.add(stairs(1, 0, z, Direction.WEST, false));
        }
        s.add(stairs(0, 0, -2, Direction.SOUTH, false));
        s.add(stairs(0, 0, 2, Direction.NORTH, false));
        s.add(spot(0, 0, -1, Kind.SOLID));
        s.add(spot(0, 0, 1, Kind.SOLID));
        for (int[] g : new int[][]{{-1, -2}, {-1, 2}, {1, -2}, {1, 2}}) s.add(spot(g[0], 0, g[1], Kind.AUGMENT));
        // o andar de baixo do altar: as escadas de cabeça para baixo sob as dele, e o topo dos pilares
        s.add(stairs(-1, -1, -1, Direction.NORTH, true));
        s.add(stairs(1, -1, -1, Direction.NORTH, true));
        s.add(stairs(-1, -1, 1, Direction.SOUTH, true));
        s.add(stairs(1, -1, 1, Direction.SOUTH, true));
        pilares(s, true);
        piso(s);
        return new Layout("craftingAltar_alt", List.copyOf(s), List.of(
                new Lectern(new BlockPos(-2, -3, -2), new BlockPos(-2, -2, 2), Direction.WEST),
                new Lectern(new BlockPos(-2, -3, 2), new BlockPos(-2, -2, -2), Direction.WEST),
                new Lectern(new BlockPos(2, -3, 2), new BlockPos(2, -2, -2), Direction.EAST),
                new Lectern(new BlockPos(2, -3, -2), new BlockPos(2, -2, 2), Direction.EAST)));
    }

    private static Layout secondary() {
        List<Spot> s = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            s.add(stairs(x, 0, -1, Direction.SOUTH, false));
            s.add(stairs(x, 0, 1, Direction.NORTH, false));
        }
        s.add(stairs(-2, 0, 0, Direction.EAST, false));
        s.add(stairs(2, 0, 0, Direction.WEST, false));
        s.add(spot(-1, 0, 0, Kind.SOLID));
        s.add(spot(1, 0, 0, Kind.SOLID));
        for (int[] g : new int[][]{{-2, -1}, {2, -1}, {-2, 1}, {2, 1}}) s.add(spot(g[0], 0, g[1], Kind.AUGMENT));
        s.add(stairs(-1, -1, -1, Direction.WEST, true));
        s.add(stairs(-1, -1, 1, Direction.WEST, true));
        s.add(stairs(1, -1, -1, Direction.EAST, true));
        s.add(stairs(1, -1, 1, Direction.EAST, true));
        pilares(s, false);
        piso(s);
        return new Layout("craftingAltar", List.copyOf(s), List.of(
                new Lectern(new BlockPos(-2, -3, -2), new BlockPos(2, -2, -2), Direction.NORTH),
                new Lectern(new BlockPos(2, -3, -2), new BlockPos(-2, -2, -2), Direction.NORTH),
                new Lectern(new BlockPos(2, -3, 2), new BlockPos(-2, -2, 2), Direction.SOUTH),
                new Lectern(new BlockPos(-2, -3, 2), new BlockPos(2, -2, 2), Direction.SOUTH)));
    }

    /** Os dois pilares, do andar -1 ao -3: blocos cheios dos lados e a Parede Mágica no meio. */
    private static void pilares(List<Spot> s, boolean emZ) {
        for (int y = -1; y >= -3; y--) {
            for (int lado : new int[]{-2, 2}) {
                for (int i = -1; i <= 1; i++) {
                    int x = emZ ? i : lado;
                    int z = emZ ? lado : i;
                    s.add(spot(x, y, z, i == 0 ? Kind.WALL : Kind.SOLID));
                }
            }
        }
    }

    /** O piso de cinco por cinco, com o bloco de aumento no meio. */
    private static void piso(List<Spot> s) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                s.add(spot(x, -4, z, x == 0 && z == 0 ? Kind.AUGMENT : Kind.SOLID));
            }
        }
    }

    private static Spot spot(int x, int y, int z, Kind qual) {
        return new Spot(new BlockPos(x, y, z), qual, null, false);
    }

    private static Spot stairs(int x, int y, int z, Direction sobe, boolean emCima) {
        return new Spot(new BlockPos(x, y, z), Kind.STAIRS, sobe, emCima);
    }

    // ------------------------------------------------------------------ conferir

    /** Confere as duas figuras em volta do altar; a de pilares norte-sul primeiro, como no original. */
    public static Match check(LevelAccessor level, BlockPos altar) {
        Match primeira = check(level, altar, PRIMARY);
        return primeira.valid() ? primeira : check(level, altar, SECONDARY);
    }

    private static Match check(LevelAccessor level, BlockPos altar, Layout figura) {
        Material material = null;
        for (Material qual : MATERIALS) {
            if (matches(level, altar, figura, qual)) {
                material = qual;
                break;
            }
        }
        if (material == null) return Match.NONE;

        int aumento = -1;
        for (int i = 0; i < AUGMENTS.size() && aumento < 0; i++) {
            Block qual = AUGMENTS.get(i).get();
            boolean todos = true;
            for (Spot lugar : figura.spots()) {
                if (lugar.kind() == Kind.AUGMENT && !level.getBlockState(altar.offset(lugar.at())).is(qual)) {
                    todos = false;
                    break;
                }
            }
            if (todos) aumento = i;
        }
        if (aumento < 0) return Match.NONE;

        for (Lectern púlpito : figura.lecterns()) {
            BlockPos onde = altar.offset(púlpito.lectern());
            BlockPos alavanca = altar.offset(púlpito.lever());
            if (!level.getBlockState(onde).is(ArcanaBlocks.ARCANE_LECTERN)) continue;
            BlockState dela = level.getBlockState(alavanca);
            if (!dela.is(Blocks.LEVER) || dela.getValue(LeverBlock.FACE) != AttachFace.WALL
                    || dela.getValue(LeverBlock.FACING) != púlpito.facing()) {
                continue;
            }
            return new Match(true, material, aumento + 1 + material.bonus(), onde, alavanca);
        }
        return Match.NONE;
    }

    private static boolean matches(LevelAccessor level, BlockPos altar, Layout figura, Material material) {
        for (Spot lugar : figura.spots()) {
            BlockState tem = level.getBlockState(altar.offset(lugar.at()));
            boolean certo = switch (lugar.kind()) {
                case SOLID -> tem.is(material.solid().get());
                case WALL -> tem.is(ArcanaBlocks.MAGIC_WALL);
                case STAIRS -> tem.is(material.stairs().get()) && tem.getValue(StairBlock.FACING) == lugar.facing()
                        && (tem.getValue(StairBlock.HALF) == Half.TOP) == lugar.top();
                case AUGMENT -> true;
            };
            if (!certo) return false;
        }
        return true;
    }

    /**
     * Monta a figura inteira em volta do altar, para as provas e para quem a quiser ver pronta.
     *
     * @param secondary a de pilares leste-oeste, em vez da norte-sul
     * @param lectern   qual dos quatro cantos leva o púlpito
     */
    public static void build(net.minecraft.world.level.Level level, BlockPos altar, boolean secondary, Material material,
                             Block augment, int lectern) {
        Layout figura = secondary ? SECONDARY : PRIMARY;
        for (Spot lugar : figura.spots()) {
            BlockState põe = switch (lugar.kind()) {
                case SOLID -> material.solid().get().defaultBlockState();
                case WALL -> ArcanaBlocks.MAGIC_WALL.defaultBlockState();
                case AUGMENT -> augment.defaultBlockState();
                case STAIRS -> material.stairs().get().defaultBlockState().setValue(StairBlock.FACING, lugar.facing())
                        .setValue(StairBlock.HALF, lugar.top() ? Half.TOP : Half.BOTTOM);
            };
            level.setBlock(altar.offset(lugar.at()), põe, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
        Lectern púlpito = figura.lecterns().get(lectern);
        level.setBlock(altar.offset(púlpito.lectern()), ArcanaBlocks.ARCANE_LECTERN.defaultBlockState(),
                net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        level.setBlock(altar.offset(púlpito.lever()), Blocks.LEVER.defaultBlockState()
                .setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING, púlpito.facing()),
                net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }
}
