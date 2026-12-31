package net.thaumcraft.arcana.tower;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.item.DyeColor;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.registry.TCBlocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * O <b>desenho das torres</b> e o da barreira que as cerca, em medidas da própria torre: o meio do chão do térreo é o
 * zero, e a porta dá para o sul. Quem põe a torre no mundo a gira.
 *
 * <p>Os três feitios saíram das referências que o Tainan escolheu. As duas redondas têm chapéu de bruxa de ponta
 * torta, escada em caracol por fora e varanda em volta do quarto do mago; a da montanha é quadrada, escura, de telhado
 * em degraus, e a escada dela sobe por dentro.
 */
public final class TowerShape {
    public enum Style implements net.minecraft.util.StringRepresentable {
        /** A da Floresta Mágica: reboco claro, chapéu roxo e uma torrinha ao lado. */
        VIOLET,
        /** A das florestas fechadas e das planícies: pedra com musgo, chapéu azul e chaminé. */
        BLUE,
        /** A das montanhas. */
        STONE;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Onde fica o Coração, acima do chão do térreo. */
    public static final int HEART = 19;
    /** A ponta mais alta. */
    public static final int TOP = 41;
    /** O raio da barreira e a altura em que a parede dela vira cúpula. */
    public static final int WARD_RADIUS = 15;
    public static final int WARD_WALL = 30;
    /** Até onde a barreira desce, para acompanhar a encosta de um morro. */
    public static final int WARD_DEPTH = 30;

    /** As oito casas em volta do pilar, na ordem em que a escada de dentro sobe. */
    private static final int[][] RING = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
    /** O raio do chapéu, da aba à ponta. */
    private static final double[] HAT = {9.5, 8.3, 7.3, 6.4, 5.6, 4.9, 4.3, 3.7, 3.2, 2.7, 2.3, 1.9, 1.6, 1.3};
    /** A ponta torta, depois do chapéu: x e y. */
    private static final int[][] CURL = {{3, 37}, {3, 38}, {4, 38}, {4, 39}, {5, 39}, {5, 40}, {6, 40}, {7, 40}, {8, 40}, {8, 39}, {9, 39}, {9, 38}, {9, 37}, {8, 36}};
    /** A meia largura do telhado em degraus da torre quadrada. */
    private static final int[] STEPS = {7, 6, 6, 5, 5, 4, 4, 3, 3, 2, 2, 1, 1, 1, 0, 0, 0};

    private static final Map<String, Map<BlockPos, BlockState>> PLANS = new HashMap<>();
    private static List<BlockPos> shell;

    private final Map<BlockPos, BlockState> plan = new HashMap<>();
    private final Style style;
    private final boolean dark;

    private TowerShape(Style style, boolean dark) {
        this.style = style;
        this.dark = dark;
    }

    /** O chão do térreo de uma torre, a partir do Coração dela. */
    public static BlockPos origin(BlockPos heart) {
        return heart.below(HEART);
    }

    /** Um ponto do desenho posto no mundo, com a porta virada para {@code door}. */
    public static BlockPos at(BlockPos origin, Direction door, int x, int y, int z) {
        return origin.offset(new BlockPos(x, y, z).rotate(rotation(door)));
    }

    public static Rotation rotation(Direction door) {
        return switch (door) {
            case WEST -> Rotation.CLOCKWISE_90;
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    /** O desenho inteiro. O que não está nele o terreno guarda como estava. */
    public static synchronized Map<BlockPos, BlockState> plan(Style style, boolean dark) {
        return PLANS.computeIfAbsent(style + "/" + dark, k -> {
            TowerShape shape = new TowerShape(style, dark);
            if (style == Style.STONE) shape.square();
            else shape.round();
            shape.joinFences();
            return Collections.unmodifiableMap(shape.plan);
        });
    }

    // ----------------------------------------------------------------- as redondas

    private void round() {
        for (int y = 0; y <= 22; y++) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            int d = x * x + z * z;
            if (d > 5.6 * 5.6) continue;
            if (d > 4.5 * 4.5) this.set(x, y, z, this.roundWall(x, y, z));
            else this.set(x, y, z, y % 6 == 0 ? planks() : air());
        }
        this.furnish(4, 24);
        this.hat();
        this.balcony();
        this.outerStairs();
        this.porch();
        if (this.style == Style.VIOLET) this.turret();
        else this.chimney();
        this.doorway(1);
        this.doorway(HEART);
    }

    private BlockState roundWall(int x, int y, int z) {
        boolean post = Math.abs(x) == 4 && Math.abs(z) == 3;
        boolean axis = x == 0 || z == 0;
        boolean pane = switch (y) {
            case 2, 3, 8, 9, 14, 15 -> axis;
            case 20, 21 -> !post;
            default -> false;
        };
        if (pane) return glass();
        if (y >= 18) return y == 18 || y == 22 ? darkPlanks() : post ? log() : this.style == Style.VIOLET ? plaster() : Blocks.SPRUCE_PLANKS.defaultBlockState();
        int dice = dice(x, y, z);
        if (this.style == Style.VIOLET) {
            if (y <= 2 || y <= 4 && dice < 45) return dice % 2 == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            if (y == 6 || y == 12 || y == 17) return darkPlanks();
            return post ? log() : plaster();
        }
        if (y == 12 || y == 17) return darkPlanks();
        if (y > 12) return (dice < 25 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
        return (dice < 35 ? Blocks.MOSSY_COBBLESTONE : dice < 60 ? Blocks.MOSSY_STONE_BRICKS : dice < 80 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS).defaultBlockState();
    }

    /** O chapéu: aba larga, copa que afina e a ponta que pende para um lado. */
    private void hat() {
        for (int i = 0; i < HAT.length; i++) {
            int y = 23 + i;
            // a copa vai entortando perto da ponta
            double lean = i < 7 ? 0.0 : (i - 6) * (i - 6) * 0.055;
            for (int x = -10; x <= 13; x++) for (int z = -10; z <= 10; z++) {
                double d = Math.sqrt((x - lean) * (x - lean) + z * z);
                if (d > HAT[i]) continue;
                boolean hollow = i > 0 && d <= HAT[i] - 1.8;
                this.set(x, y, z, hollow ? air() : i == 0 && d < 5.7 ? planks() : tile(x, y, z));
            }
        }
        for (int[] c : CURL) for (int z = 0; z <= (c[1] < 39 && c[0] < 6 ? 1 : 0); z++) this.set(c[0], c[1], z, tile(c[0], c[1], z));
        // lampiões pendurados na aba
        for (int[] c : new int[][] {{9, 0}, {-9, 0}, {0, -9}, {6, 6}, {-6, 6}, {6, -6}, {-6, -6}}) this.set(c[0], 22, c[1], lantern());
    }

    private void balcony() {
        for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
            int d = x * x + z * z;
            if (d <= 5.6 * 5.6 || d > 8.6 * 8.6) continue;
            this.set(x, 18, z, Blocks.SPRUCE_PLANKS.defaultBlockState());
            boolean edge = (Math.abs(x) + 1) * (Math.abs(x) + 1) + z * z > 8.6 * 8.6 || x * x + (Math.abs(z) + 1) * (Math.abs(z) + 1) > 8.6 * 8.6;
            if (edge) this.set(x, 19, z, Blocks.DARK_OAK_FENCE.defaultBlockState());
            // as mãos-francesas embaixo
            if (d <= 7.3 * 7.3 && (x == 0 || z == 0)) this.set(x, 17, z, log());
        }
    }

    /** A escada de fora: uma volta e um quarto, do lado da porta até a varanda. */
    private void outerStairs() {
        double start = Math.toRadians(42.0), sweep = Math.toRadians(450.0);
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            int d = x * x + z * z;
            if (d <= 5.6 * 5.6 || d > 7.4 * 7.4) continue;
            // o ângulo cresce da porta (sul) para o leste
            double angle = Math.atan2(x, z);
            for (double turn = angle; turn < start + sweep + 0.01; turn += Math.PI * 2.0) {
                if (turn < start) continue;
                int half = (int) Math.ceil((turn - start) / sweep * 36.0);
                half = Math.clamp(half, 1, 36);
                int y = 1 + (half - 1) / 2;
                BlockState step = (this.style == Style.VIOLET ? Blocks.DARK_OAK_SLAB : Blocks.STONE_BRICK_SLAB).defaultBlockState()
                        .setValue(BlockStateProperties.SLAB_TYPE, half % 2 == 0 ? SlabType.TOP : SlabType.BOTTOM);
                for (int up = 1; up <= 3; up++) this.set(x, y + up, z, y + up == 19 && half == 36 || y + up < 23 ? air() : tile(x, y + up, z));
                this.set(x, y, z, step);
                // o começo dela é maciço, até o chão
                for (int under = y - 1; under >= 0 && y <= 5; under--) this.set(x, under, z, rubble(x, under, z));
            }
        }
    }

    /** O alpendre da porta, com um telhadinho da cor do chapéu. */
    private void porch() {
        for (int z = 6; z <= 9; z++) for (int x = -3; x <= 3; x++) {
            if (Math.abs(x) <= 2) this.set(x, 0, z, rubble(x, 0, z));
            for (int y = 1; y <= 7; y++) {
                int slope = 7 - Math.abs(x);
                if (y < slope && Math.abs(x) <= 2) this.set(x, y, z, air());
                if (y == slope) this.set(x, y, z, tile(x, y, z));
            }
        }
        for (int side = -2; side <= 2; side += 4) {
            for (int y = 1; y <= 4; y++) {
                this.set(side, y, 9, log());
                if (y == 1) for (int z = 7; z <= 8; z++) this.set(side, y, z, Blocks.DARK_OAK_FENCE.defaultBlockState());
            }
        }
        this.set(0, 6, 8, lantern());
    }

    /** A torrinha do lado, presa por uma viga. */
    private void turret() {
        int mid = 10;
        for (int y = 7; y <= 18; y++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz);
            int x = mid + dx;
            if (y == 7) {
                if (d <= 1.0) this.set(x, y, dz, log());
            } else if (y == 8) {
                if (d <= 2.3) this.set(x, y, dz, darkPlanks());
            } else if (y <= 11) {
                if (d > 2.3) continue;
                boolean pane = y == 10 && (dx == 0 || dz == 0);
                this.set(x, y, dz, d <= 1.5 ? air() : pane ? glass() : plaster());
            } else if (d <= 3.2 - (y - 12) * 0.52) {
                this.set(x, y, dz, y == 12 && d <= 1.5 ? planks() : tile(x, y, dz));
            }
        }
        this.set(mid, 11, 0, lantern());
        for (int x = 6; x <= 8; x++) this.set(x, 8, 0, log());
    }

    private void chimney() {
        for (int y = 26; y <= 31; y++) for (int x = -6; x <= -5; x++) for (int z = -4; z <= -3; z++) this.set(x, y, z, rubble(x, y, z));
        this.set(-6, 32, -4, Blocks.CAMPFIRE.defaultBlockState());
    }

    // ----------------------------------------------------------------- a quadrada

    private void square() {
        for (int y = 0; y <= 23; y++) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            int far = Math.max(Math.abs(x), Math.abs(z)), near = Math.min(Math.abs(x), Math.abs(z));
            if (far <= 4) this.set(x, y, z, y % 6 == 0 ? planks() : air());
            else if (far == 5) this.set(x, y, z, squareWall(near, x, y, z));
            // as quinas grossas, que é o que lhe dá o peso
            else if (near >= 4 || y <= 1 || y == 23) this.set(x, y, z, slate(x, y, z));
        }
        for (int i = 0; i < STEPS.length; i++) for (int x = -STEPS[i]; x <= STEPS[i]; x++) for (int z = -STEPS[i]; z <= STEPS[i]; z++) {
            boolean hollow = i > 0 && Math.max(Math.abs(x), Math.abs(z)) < STEPS[i] - 1;
            this.set(x, 24 + i, z, hollow ? air() : slate(x, 24 + i, z));
        }
        this.furnish(4, 36);
        for (int x = -1; x <= 1; x++) this.set(x, 0, 7, slate(x, 0, 7));
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 4; y++) this.set(x, y, 6, x == 0 && y <= 3 ? air() : slate(x, y, 6));
        this.doorway(1);
        for (int side = -2; side <= 2; side += 4) {
            this.set(side, 4, 6, slate(side, 4, 6));
            this.set(side, 3, 6, lantern());
        }
    }

    private BlockState squareWall(int near, int x, int y, int z) {
        int up = y % 6;
        if (near >= 4 || up == 0 || up == 5) return slate(x, y, z);
        if (near == 0 && (up == 2 || up == 3) || y > 18 && near <= 1 && up >= 2) return glass();
        if (near == 3) return Blocks.DARK_OAK_LOG.defaultBlockState();
        // o andar do meio é de madeira; os outros, de pedra clara
        if (y > 12 && y < 18) return Blocks.SPRUCE_PLANKS.defaultBlockState();
        return (dice(x, y, z) < 40 ? Blocks.ANDESITE : dice(x, y, z) < 60 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
    }

    // ----------------------------------------------------------------- por dentro

    /** O pilar, a escada em volta dele, os lampiões e os móveis de cada andar. {@code steps} são meios degraus. */
    private void furnish(int half, int steps) {
        for (int y = 0; y < HEART; y++) this.set(0, y, 0, log());
        for (int floor = 6; floor <= steps / 2; floor += 6) for (int[] cell : RING) this.set(cell[0], floor, cell[1], air());
        for (int step = 1; step <= steps; step++) {
            int[] cell = RING[(step - 1) % RING.length];
            this.set(cell[0], 1 + (step - 1) / 2, cell[1], TCBlocks.GREATWOOD_SLAB.defaultBlockState()
                    .setValue(BlockStateProperties.SLAB_TYPE, step % 2 == 0 ? SlabType.TOP : SlabType.BOTTOM));
        }
        for (int y = 5; y <= 17; y += 6) {
            this.set(3, y, 3, lantern());
            this.set(-3, y, -3, lantern());
        }
        int ceiling = this.style == Style.STONE ? 23 : 22;
        this.set(2, ceiling, 2, lantern());
        this.set(-2, ceiling, -2, lantern());
        // térreo e biblioteca forrados de livros, longe das janelas e da porta
        for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) {
            if (Math.abs(x) < 2 || Math.abs(z) < 2 || !this.plan.getOrDefault(new BlockPos(x, 1, z), log()).isAir()) continue;
            if (this.style == Style.STONE ? Math.max(Math.abs(x), Math.abs(z)) < half : x * x + z * z <= 11) continue;
            for (int y = 1; y <= 3; y++) {
                if (z < 3) this.set(x, y, z, Blocks.BOOKSHELF.defaultBlockState());
                this.set(x, 12 + y, z, Blocks.BOOKSHELF.defaultBlockState());
            }
            if (z < 0) this.set(x, 19, z, Blocks.BOOKSHELF.defaultBlockState());
        }
        this.set(3, 7, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        this.set(-3, 7, 2, Blocks.BREWING_STAND.defaultBlockState());
        this.set(-3, 7, -2, Blocks.WATER_CAULDRON.defaultBlockState());
        this.set(3, 7, -2, Blocks.LECTERN.defaultBlockState());
        this.set(0, HEART, -4, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        this.set(0, HEART, 0, ArcanaBlocks.TOWER_HEART.defaultBlockState().setValue(TowerHeartBlock.DARK, this.dark).setValue(TowerHeartBlock.STYLE, this.style));
    }

    /** Uma porta na parede da frente, fechada pelo selo. */
    private void doorway(int floor) {
        for (int x = -1; x <= 1; x++) for (int y = floor; y <= floor + 3; y++) {
            this.set(x, y, 5, x != 0 || y == floor + 3 ? log() : ArcanaBlocks.TOWER_WARD.defaultBlockState());
        }
    }

    // ----------------------------------------------------------------- os materiais

    private void set(int x, int y, int z, BlockState state) {
        this.plan.put(new BlockPos(x, y, z), state);
    }

    private static int dice(int x, int y, int z) {
        return (int) Math.floorMod(net.minecraft.util.Mth.getSeed(x * 7, y * 5, z * 11) >> 4, 100L);
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static BlockState planks() {
        return TCBlocks.GREATWOOD_PLANKS.defaultBlockState();
    }

    private static BlockState darkPlanks() {
        return Blocks.DARK_OAK_PLANKS.defaultBlockState();
    }

    private static BlockState log() {
        return Blocks.DARK_OAK_LOG.defaultBlockState();
    }

    private static BlockState plaster() {
        return Blocks.CALCITE.defaultBlockState();
    }

    private static BlockState glass() {
        return Blocks.STAINED_GLASS.pick(DyeColor.ORANGE).defaultBlockState();
    }

    /** Lampião comum na torre de um Mago da Luz; de alma, na de um Mago das Trevas: dá para saber de fora. */
    private BlockState lantern() {
        return (this.dark ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState().setValue(BlockStateProperties.HANGING, true);
    }

    private BlockState tile(int x, int y, int z) {
        boolean odd = dice(x, y, z) < 18;
        if (this.style == Style.VIOLET) return odd ? Blocks.AMETHYST_BLOCK.defaultBlockState() : Blocks.CONCRETE.pick(DyeColor.PURPLE).defaultBlockState();
        return odd ? Blocks.LAPIS_BLOCK.defaultBlockState() : Blocks.CONCRETE.pick(DyeColor.BLUE).defaultBlockState();
    }

    private static BlockState rubble(int x, int y, int z) {
        int dice = dice(x, y, z);
        return (dice < 40 ? Blocks.MOSSY_COBBLESTONE : dice < 70 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS).defaultBlockState();
    }

    private static BlockState slate(int x, int y, int z) {
        int dice = dice(x, y, z);
        return (dice < 20 ? Blocks.CRACKED_DEEPSLATE_BRICKS : dice < 40 ? Blocks.DEEPSLATE_TILES : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
    }

    private void joinFences() {
        for (var entry : List.copyOf(this.plan.entrySet())) {
            if (!(entry.getValue().getBlock() instanceof FenceBlock)) continue;
            BlockState state = entry.getValue();
            BooleanProperty[] sides = {BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.EAST, BlockStateProperties.WEST};
            Direction[] ways = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            for (int i = 0; i < 4; i++) {
                BlockState beside = this.plan.get(entry.getKey().relative(ways[i]));
                state = state.setValue(sides[i], beside != null && (beside.getBlock() instanceof FenceBlock || beside.is(Blocks.DARK_OAK_LOG)));
            }
            this.plan.put(entry.getKey(), state);
        }
    }

    // ----------------------------------------------------------------- a barreira

    /** Se o ponto está do lado de dentro da barreira. As medidas são as da torre, sem giro: ela é redonda. */
    public static boolean insideWard(double x, double y, double z) {
        double r = WARD_RADIUS + 0.5;
        double over = Math.max(0.0, y - WARD_WALL);
        return x * x + z * z + over * over <= r * r;
    }

    /** As casas da barreira, de baixo para cima: é nessa ordem que ela se ergue. */
    public static synchronized List<BlockPos> shell() {
        if (shell != null) return shell;
        List<BlockPos> found = new ArrayList<>();
        int r = WARD_RADIUS + 1;
        for (int y = -WARD_DEPTH; y <= WARD_WALL + r; y++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            if (!insideWard(x, y, z)) continue;
            if (insideWard(x + 1, y, z) && insideWard(x - 1, y, z) && insideWard(x, y, z + 1) && insideWard(x, y, z - 1)
                    && insideWard(x, y + 1, z)) continue;
            found.add(new BlockPos(x, y, z));
        }
        found.sort(Comparator.comparingInt(BlockPos::getY));
        return shell = List.copyOf(found);
    }

    static boolean isWard(BlockState state) {
        Block block = state.getBlock();
        return block == ArcanaBlocks.TOWER_WARD;
    }
}
