package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaBlocks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Os treze <b>operadores</b> dos Flickers, com os números do Ars Magica 2.
 *
 * <p>O {@code FlickerOperatorRegistry} do original os guardava por uma máscara das afinidades. Aqui cada um tem
 * um nome, e o foco dele é um item próprio.
 */
public final class FlickerOperators {
    private static final Map<String, FlickerOperator> ALL = new LinkedHashMap<>();

    public static final FlickerOperator ITEM_TRANSPORT = add(new ItemTransport());
    public static final FlickerOperator BUTCHERY = add(new Butchery());
    public static final FlickerOperator CONTAINMENT = add(new Containment());
    public static final FlickerOperator FELLED_OAK = add(new FelledOak());
    public static final FlickerOperator FLAT_LANDS = add(new FlatLands());
    public static final FlickerOperator GENTLE_RAINS = add(new GentleRains());
    public static final FlickerOperator INTERDICTION = add(new Interdiction());
    public static final FlickerOperator LIGHT = add(new Light());
    public static final FlickerOperator MOONSTONE_ATTRACTOR = add(new MoonstoneAttractor());
    public static final FlickerOperator NATURES_BOUNTY = add(new NaturesBounty());
    public static final FlickerOperator PACKED_EARTH = add(new PackedEarth());
    public static final FlickerOperator PROGENY = add(new Progeny());
    public static final FlickerOperator FISHING = add(new Fishing());

    private FlickerOperators() {
    }

    private static FlickerOperator add(FlickerOperator qual) {
        ALL.put(qual.name(), qual);
        return qual;
    }

    public static List<FlickerOperator> all() {
        return List.copyOf(ALL.values());
    }

    public static FlickerOperator byName(String nome) {
        return ALL.get(nome);
    }

    private static Set<Affinity> of(Affinity... quais) {
        return Set.copyOf(EnumSet.of(quais[0], quais));
    }

    /** Uma casa ao acaso no quadrado de raio {@code r} em volta, na altura pedida. */
    private static BlockPos sorteia(BlockPos centro, RandomSource sorte, int r, int y) {
        return new BlockPos(centro.getX() - r + sorte.nextInt(r * 2 + 1), y, centro.getZ() - r + sorte.nextInt(r * 2 + 1));
    }

    /** O baú ou outro depósito que está ali. */
    static Container containerAt(ServerLevel level, BlockPos onde) {
        return HopperBlockEntity.getContainerAt(level, onde);
    }

    // ================================================================== Gentle Rains: a chuva mansa

    /** Molha a terra arada à volta, uma coluna por batida. */
    static final class GentleRains implements FlickerOperator {
        public static final int RADIUS = 6;

        @Override public String name() { return "gentle_rains"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.WATER); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 0; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return 1; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            BlockPos coluna = sorteia(habitat.getBlockPos(), level.getRandom(), RADIUS, habitat.getBlockPos().getY() - 1);
            BlockPos chão = chão(level, coluna);
            if (chão == null) return false;
            BlockState lá = level.getBlockState(chão);
            if (lá.getBlock() instanceof FarmlandBlock && lá.getValue(FarmlandBlock.MOISTURE) < FarmlandBlock.MAX_MOISTURE) {
                level.setBlock(chão, lá.setValue(FarmlandBlock.MOISTURE, FarmlandBlock.MAX_MOISTURE), 2);
                return true;
            }
            return false;
        }

        /** A terra arada daquela coluna: o primeiro bloco cheio abaixo, passando pelo ar e pelas plantas. */
        static BlockPos chão(ServerLevel level, BlockPos de) {
            BlockPos.MutableBlockPos onde = de.mutable();
            while (onde.getY() > level.getMinY()) {
                BlockState lá = level.getBlockState(onde);
                if (lá.getBlock() instanceof FarmlandBlock) return onde.immutable();
                if (!lá.isAir() && !(lá.getBlock() instanceof VegetationBlock)) return onde.immutable();
                onde.move(Direction.DOWN);
            }
            return null;
        }
    }

    // ================================================================== Nature's Bounty: a fartura

    /** Faz as plantas à volta crescerem: uma por batida com Etherium, de cinco em cinco segundos sem. */
    static final class NaturesBounty implements FlickerOperator {
        public static final int RADIUS = 6;

        @Override public String name() { return "natures_bounty"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.NATURE, Affinity.WATER, Affinity.LIFE); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 5; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return powered ? 1 : 100; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            boolean fez = false;
            BlockPos centro = habitat.getBlockPos();
            for (int i = 0; i < (powered ? 5 : 1); i++) {
                BlockPos.MutableBlockPos onde = sorteia(centro, level.getRandom(), RADIUS, centro.getY()).mutable();
                while (level.isEmptyBlock(onde) && onde.getY() > level.getMinY()) onde.move(Direction.DOWN);
                while (!level.isEmptyBlock(onde) && onde.getY() < level.getMaxY()) onde.move(Direction.UP);
                onde.move(Direction.DOWN);
                BlockState lá = level.getBlockState(onde);
                if ((lá.getBlock() instanceof BonemealableBlock || lá.getBlock() instanceof VegetationBlock)
                        && lá.isRandomlyTicking()) {
                    lá.randomTick(level, onde.immutable(), level.getRandom());
                    fez = true;
                }
            }
            // com um Flicker de Água ao lado e Etherium, ele também chove
            if (powered && neighbors.contains(Affinity.WATER)) GENTLE_RAINS.operate(level, habitat, true, neighbors);
            return fez;
        }
    }

    // ================================================================== Light: a luz

    /** Acende o que estiver escuro num cubo de 33 por 9 por 33, oito casas por vez. */
    static final class Light implements FlickerOperator {
        public static final int RADIUS = 16;
        public static final int CHECKS = 8;
        /** No original ele apaga num raio maior do que acende. */
        public static final int CLEAR_RADIUS = 28;

        @Override public String name() { return "light"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.FIRE, Affinity.LIGHTNING); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 0; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return 10; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            BlockPos c = habitat.getBlockPos();
            int ry = RADIUS / 4;
            int[] onde = habitat.data(this);
            int x = c.getX() - RADIUS, y = c.getY() - ry, z = c.getZ() - RADIUS;
            if (onde.length == 3) {
                x = onde[0];
                y = onde[1];
                z = onde[2];
            }
            for (int i = 0; i < CHECKS; i++) {
                BlockPos aqui = new BlockPos(x, y, z);
                if (level.isLoaded(aqui) && level.isEmptyBlock(aqui) && level.getMaxLocalRawBrightness(aqui) < 10) {
                    FlickerWardBlock.place(level, aqui, FlickerWardBlock.Kind.LIGHT);
                }
                if (++x > c.getX() + RADIUS) {
                    x = c.getX() - RADIUS;
                    if (++y > c.getY() + ry) {
                        y = c.getY() - ry;
                        if (++z > c.getZ() + RADIUS) z = c.getZ() - RADIUS;
                    }
                }
            }
            habitat.setData(this, new int[]{x, y, z});
            return true;
        }

        @Override
        public void remove(ServerLevel level, FlickerHabitatBlockEntity habitat) {
            habitat.clearData(this);
            BlockPos c = habitat.getBlockPos();
            int ry = CLEAR_RADIUS / 4;
            for (BlockPos onde : BlockPos.betweenClosed(c.offset(-CLEAR_RADIUS, -ry, -CLEAR_RADIUS),
                    c.offset(CLEAR_RADIUS, ry, CLEAR_RADIUS))) {
                if (level.isLoaded(onde)) FlickerWardBlock.clearLight(level, onde);
            }
        }
    }

    // ================================================================== Flat Lands: a terra rasa

    /** Arranca os blocos acima do habitat, num quadrado de 13 e seis de altura. */
    static final class FlatLands implements FlickerOperator {
        public static final int RADIUS = 6;
        public static final int TRIES = 12;

        @Override public String name() { return "flat_lands"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.EARTH, Affinity.ICE); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 10; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return powered ? 1 : 20; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            BlockPos c = habitat.getBlockPos();
            for (int i = 0; i < TRIES; i++) {
                BlockPos onde = sorteia(c, level.getRandom(), RADIUS, c.getY() + level.getRandom().nextInt(RADIUS));
                if (onde.equals(c)) return false;
                BlockState lá = level.getBlockState(onde);
                if (lá.isAir() || lá.is(ArcanaBlocks.FLICKER_WARD) || lá.hasBlockEntity()) continue;
                if (lá.getDestroySpeed(level, onde) < 0.0f || !lá.isSolidRender()) continue;
                level.destroyBlock(onde, true);
                return true;
            }
            return false;
        }
    }

    // ================================================================== Packed Earth: a terra batida

    /** Tapa os buracos abaixo do habitat com os blocos do baú que está debaixo dele. */
    static final class PackedEarth implements FlickerOperator {
        public static final int RADIUS = 6;
        public static final int TRIES = 12;

        @Override public String name() { return "packed_earth"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.EARTH); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 10; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return powered ? 1 : 20; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            BlockPos c = habitat.getBlockPos();
            Container baú = containerAt(level, c.below());
            if (baú == null) return false;
            for (int i = 0; i < TRIES; i++) {
                int y = Math.max(c.getY() - 1 - level.getRandom().nextInt(RADIUS), level.getMinY() + 3);
                BlockPos onde = sorteia(c, level.getRandom(), RADIUS, y);
                BlockState lá = level.getBlockState(onde);
                if (!lá.isAir() && !lá.canBeReplaced()) continue;
                for (int casa = 0; casa < baú.getContainerSize(); casa++) {
                    ItemStack pilha = baú.getItem(casa);
                    if (pilha.getItem() instanceof BlockItem bloco) {
                        level.setBlock(onde, bloco.getBlock().defaultBlockState(), 2);
                        baú.removeItem(casa, 1);
                        baú.setChanged();
                        return true;
                    }
                }
                return false;
            }
            return false;
        }
    }

    // ================================================================== Butchery: o açougue

    /** Onde houver mais de dois bichos adultos da mesma espécie, mata um. */
    static final class Butchery implements FlickerOperator {
        public static final int RADIUS = 6;

        @Override public String name() { return "butchery"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.FIRE, Affinity.LIFE); }
        @Override public boolean requiresPower() { return true; }
        @Override public int powerPerOperation() { return 500; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return 600; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            Map<EntityType<?>, Integer> contas = new HashMap<>();
            for (Animal bicho : level.getEntitiesOfClass(Animal.class, new AABB(habitat.getBlockPos()).inflate(RADIUS))) {
                int conta = contas.getOrDefault(bicho.getType(), 0);
                if (!bicho.isBaby()) conta++;
                contas.put(bicho.getType(), conta);
                if (conta > 2) {
                    bicho.hurtServer(level, level.damageSources().generic(), 500.0f);
                    return true;
                }
            }
            return false;
        }
    }

    // ================================================================== Progeny: a prole

    /** Onde houver dois bichos adultos da mesma espécie, prontos, faz os dois se apaixonarem. */
    static final class Progeny implements FlickerOperator {
        public static final int RADIUS = 8;

        @Override public String name() { return "progeny"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.LIFE); }
        @Override public boolean requiresPower() { return true; }
        @Override public int powerPerOperation() { return 500; }

        @Override
        public int timeBetween(boolean powered, List<Affinity> neighbors) {
            if (!powered) return 2000;
            float base = 2000.0f;
            for (int i = 0; i < FlickerOperator.count(neighbors, Affinity.LIGHTNING); i++) base *= 0.75f;
            return (int) Math.max(base, 600.0f);
        }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            AABB caixa = new AABB(habitat.getBlockPos()).inflate(RADIUS);
            Map<EntityType<?>, Integer> contas = new HashMap<>();
            for (Animal bicho : level.getEntitiesOfClass(Animal.class, caixa)) {
                int conta = contas.getOrDefault(bicho.getType(), 0);
                if (!bicho.isInLove() && bicho.getAge() == 0) conta++;
                contas.put(bicho.getType(), conta);
                if (conta == 2) {
                    int casou = 0;
                    for (Animal par : level.getEntitiesOfClass(Animal.class, caixa, a -> a.getType() == bicho.getType())) {
                        if (!par.isBaby()) {
                            par.setInLove(null);
                            if (++casou == 2) break;
                        }
                    }
                    return true;
                }
            }
            return false;
        }
    }

    // ================================================================== Fishing: a pesca

    /** Pesca num tanque de três por três e dois de fundo debaixo do habitat. */
    static final class Fishing implements FlickerOperator {
        @Override public String name() { return "fishing"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.WATER, Affinity.NATURE); }
        @Override public boolean requiresPower() { return true; }
        @Override public int powerPerOperation() { return 500; }

        @Override
        public int timeBetween(boolean powered, List<Affinity> neighbors) {
            int tempo = 2000;
            for (int i = 0; i < FlickerOperator.count(neighbors, Affinity.LIGHTNING); i++) tempo = (int) (tempo * 0.8);
            return tempo;
        }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            BlockPos c = habitat.getBlockPos();
            if (!powered || !tanque(level, c)) return false;
            LootParams parâmetros = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(c.below()))
                    .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
                    .create(LootContextParamSets.FISHING);
            LootTable tabela = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
            for (ItemStack pescado : tabela.getRandomItems(parâmetros)) entrega(level, c, pescado);
            return true;
        }

        static boolean tanque(ServerLevel level, BlockPos c) {
            for (int i = -1; i <= 1; i++)
                for (int j = -1; j >= -2; j--)
                    for (int k = -1; k <= 1; k++)
                        if (!level.getFluidState(c.offset(i, j, k)).is(FluidTags.WATER)) return false;
            return true;
        }

        /** Num depósito encostado, nos 26 lugares à volta; não cabendo, cai acima do habitat. */
        static void entrega(ServerLevel level, BlockPos c, ItemStack pilha) {
            for (BlockPos onde : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
                if (onde.equals(c) || pilha.isEmpty()) continue;
                Container lá = containerAt(level, onde);
                if (lá != null) pilha = HopperBlockEntity.addItem(null, lá, pilha, null);
            }
            if (!pilha.isEmpty()) {
                level.addFreshEntity(new ItemEntity(level, c.getX() + 0.5, c.getY() + 1.5, c.getZ() + 0.5, pilha));
            }
        }
    }

    // ================================================================== Containment: a contenção

    /**
     * Uma cerca que não se vê, de raio seis (mais um por Flicker de Gelo ao lado), que segura os bichos
     * <b>dentro</b>: quem está de fora entra, quem está dentro não sai. Com um Flicker Arcano ao lado vira
     * parede dos dois lados. Os jogadores passam sempre.
     */
    static class Containment implements FlickerOperator {
        public static final int BASE_RADIUS = 6;

        @Override public String name() { return "containment"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.AIR, Affinity.ENDER); }
        @Override public boolean requiresPower() { return true; }
        @Override public int powerPerOperation() { return 5; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return 200; }

        int radius(List<Affinity> neighbors) {
            return BASE_RADIUS + FlickerOperator.count(neighbors, Affinity.ICE);
        }

        int lastRadius(FlickerHabitatBlockEntity habitat) {
            int[] era = habitat.data(this);
            return era.length == 1 ? era[0] : BASE_RADIUS;
        }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            int r = this.radius(neighbors);
            if (this.lastRadius(habitat) != r) this.remove(level, habitat);
            this.build(level, habitat.getBlockPos(), r, neighbors.contains(Affinity.ARCANE));
            habitat.setData(this, new int[]{r});
            return true;
        }

        void build(ServerLevel level, BlockPos c, int r, boolean fechada) {
            int x = c.getX(), y = c.getY(), z = c.getZ();
            for (int i = 0; i < r * 2 + 1; i++) {
                FlickerWardBlock.Kind parede = FlickerWardBlock.Kind.WALL;
                FlickerWardBlock.place(level, new BlockPos(x - r, y, z + r + 1 - i),
                        fechada || i == 0 ? parede : FlickerWardBlock.Kind.FROM_EAST);
                FlickerWardBlock.place(level, new BlockPos(x + r + 1, y, z - r + i),
                        fechada || i == 0 ? parede : FlickerWardBlock.Kind.FROM_WEST);
                FlickerWardBlock.place(level, new BlockPos(x - r + i, y, z - r),
                        fechada || i == 0 ? parede : FlickerWardBlock.Kind.FROM_SOUTH);
                FlickerWardBlock.place(level, new BlockPos(x + r + 1 - i, y, z + r + 1),
                        fechada || i == 0 ? parede : FlickerWardBlock.Kind.FROM_NORTH);
            }
        }

        @Override
        public void remove(ServerLevel level, FlickerHabitatBlockEntity habitat) {
            int r = this.lastRadius(habitat);
            BlockPos c = habitat.getBlockPos();
            int x = c.getX(), y = c.getY(), z = c.getZ();
            for (int i = 0; i < r * 2 + 1; i++) {
                FlickerWardBlock.clear(level, new BlockPos(x - r, y, z + r + 1 - i));
                FlickerWardBlock.clear(level, new BlockPos(x + r + 1, y, z - r + i));
                FlickerWardBlock.clear(level, new BlockPos(x - r + i, y, z - r));
                FlickerWardBlock.clear(level, new BlockPos(x + r + 1 - i, y, z + r + 1));
            }
        }
    }

    // ================================================================== Interdiction: a interdição

    /** A mesma cerca, mas parede dos dois lados sempre: nenhum bicho entra nem sai. */
    static final class Interdiction extends Containment {
        @Override public String name() { return "interdiction"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.AIR, Affinity.ARCANE); }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            int r = this.radius(neighbors);
            if (this.lastRadius(habitat) != r) this.remove(level, habitat);
            this.build(level, habitat.getBlockPos(), r, true);
            habitat.setData(this, new int[]{r});
            return true;
        }
    }

    // ================================================================== Lunar Tides: o atrator de pedra-da-lua

    /**
     * Enquanto tiver Etherium, puxa para si os meteoros de pedra-da-lua que cairiam a menos de 128 blocos:
     * em vez de cair em qualquer lugar perto do jogador, o meteoro cai a dois blocos do habitat.
     */
    static final class MoonstoneAttractor implements FlickerOperator {
        @Override public String name() { return "moonstone_attractor"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.LIGHTNING, Affinity.ARCANE, Affinity.EARTH); }
        @Override public boolean requiresPower() { return true; }
        @Override public int powerPerOperation() { return 10; }
        @Override public int timeBetween(boolean powered, List<Affinity> neighbors) { return 100; }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            if (powered) {
                MoonstoneMeteors.attract(level, habitat.getBlockPos());
                return true;
            }
            MoonstoneMeteors.release(level, habitat.getBlockPos());
            return false;
        }

        @Override
        public void remove(ServerLevel level, FlickerHabitatBlockEntity habitat) {
            MoonstoneMeteors.release(level, habitat.getBlockPos());
        }
    }

    // ================================================================== Felled Oak: o carvalho tombado

    /**
     * Derruba as árvores à volta, na altura do habitat, num quadrado de 13. Com um Flicker da Natureza ao
     * lado e Etherium, também planta, com as mudas de um baú encostado.
     */
    static final class FelledOak implements FlickerOperator {
        public static final int RADIUS = 6;
        /** Um teto para a árvore, que no original era a recursão sem fim. */
        public static final int MAX_LOGS = 1024;

        @Override public String name() { return "felled_oak"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.NATURE, Affinity.LIGHTNING); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 100; }

        @Override
        public int timeBetween(boolean powered, List<Affinity> neighbors) {
            float base = powered ? 300 : 3600;
            for (int i = 0; i < FlickerOperator.count(neighbors, Affinity.LIGHTNING); i++) base *= 0.5f;
            return (int) Math.ceil(base);
        }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            if (powered && neighbors.contains(Affinity.NATURE)) this.plant(level, habitat);
            BlockPos c = habitat.getBlockPos();
            for (int i = -RADIUS; i <= RADIUS; i++) {
                for (int j = -RADIUS; j <= RADIUS; j++) {
                    BlockPos onde = c.offset(i, 0, j);
                    if (level.getBlockState(onde).is(BlockTags.LOGS)) {
                        fell(level, onde);
                        return true;
                    }
                }
            }
            return false;
        }

        /** Acha a base e o topo; com folhas no topo, é árvore e cai inteira. */
        static void fell(ServerLevel level, BlockPos de) {
            BlockPos.MutableBlockPos onde = de.mutable();
            while (level.getBlockState(onde).is(BlockTags.LOGS) && onde.getY() > level.getMinY()) onde.move(Direction.DOWN);
            onde.move(Direction.UP);
            BlockState tora = level.getBlockState(onde);
            if (!tora.is(BlockTags.LOGS)) return;
            BlockPos base = onde.immutable();
            int topo = base.getY();
            while (level.getBlockState(new BlockPos(base.getX(), topo + 1, base.getZ())).is(tora.getBlock())) topo++;
            if (topo - base.getY() >= 50) return;
            int folhas = 0;
            for (BlockPos perto : BlockPos.betweenClosed(base.getX() - 1, topo - 1, base.getZ() - 1,
                    base.getX() + 1, topo + 1, base.getZ() + 1)) {
                if (level.getBlockState(perto).is(BlockTags.LEAVES)) folhas++;
            }
            if (folhas <= 3) return;

            // derruba a tora e as iguais encostadas, subindo, como o destroyTree do original
            ArrayDeque<BlockPos> fila = new ArrayDeque<>();
            Set<BlockPos> vistos = new HashSet<>();
            fila.add(base);
            int caiu = 0;
            while (!fila.isEmpty() && caiu < MAX_LOGS) {
                BlockPos aqui = fila.poll();
                for (BlockPos perto : BlockPos.betweenClosed(aqui.getX() - 1, aqui.getY(), aqui.getZ() - 1,
                        aqui.getX() + 1, aqui.getY() + 1, aqui.getZ() + 1)) {
                    BlockPos fixo = perto.immutable();
                    if (vistos.add(fixo) && level.getBlockState(fixo).is(tora.getBlock())) {
                        level.destroyBlock(fixo, true);
                        caiu++;
                        fila.add(fixo);
                    }
                }
            }
        }

        private void plant(ServerLevel level, FlickerHabitatBlockEntity habitat) {
            BlockPos c = habitat.getBlockPos();
            for (Direction lado : Direction.values()) {
                Container baú = containerAt(level, c.relative(lado));
                if (baú == null) continue;
                for (int casa = 0; casa < baú.getContainerSize(); casa++) {
                    ItemStack muda = baú.getItem(casa);
                    if (!muda.is(ItemTags.SAPLINGS) || !(muda.getItem() instanceof BlockItem bloco)) continue;
                    BlockPos onde = this.spot(level, habitat, bloco.getBlock().defaultBlockState());
                    if (onde == null) return;
                    level.setBlock(onde, bloco.getBlock().defaultBlockState(), 3);
                    baú.removeItem(casa, 1);
                    baú.setChanged();
                    return;
                }
            }
        }

        /** O próximo lugar da grade de dois em dois onde a muda pega, guardando onde parou. */
        private BlockPos spot(ServerLevel level, FlickerHabitatBlockEntity habitat, BlockState muda) {
            BlockPos c = habitat.getBlockPos();
            int[] era = habitat.data(this);
            int x0 = era.length == 2 ? era[0] : c.getX() - RADIUS;
            int z0 = era.length == 2 ? era[1] : c.getZ() - RADIUS;
            for (int i = x0; i <= c.getX() + RADIUS; i += 2) {
                for (int k = (i == x0 ? z0 : c.getZ() - RADIUS); k <= c.getZ() + RADIUS; k += 2) {
                    for (int j = c.getY() - 1; j <= c.getY() + 1; j++) {
                        BlockPos onde = new BlockPos(i, j, k);
                        if (level.getBlockState(onde).canBeReplaced() && muda.canSurvive(level, onde)) {
                            habitat.setData(this, new int[]{i, k});
                            return onde;
                        }
                    }
                }
            }
            habitat.setData(this, new int[]{c.getX() - RADIUS, c.getZ() - RADIUS});
            return null;
        }
    }

    // ================================================================== Item Transport: o transporte

    /**
     * Leva itens dos baús marcados com cristais de entrada para os baús marcados com cristais de saída, pela
     * ordem de prioridade dos de saída. Com Etherium, de dez em dez batidas (um terço a menos por Flicker de
     * Raio ao lado); sem, uma vez por segundo. Move um item por vez, ou 32 por Flicker Arcano ao lado.
     */
    static final class ItemTransport implements FlickerOperator {
        @Override public String name() { return "item_transport"; }
        @Override public Set<Affinity> affinities() { return of(Affinity.AIR); }
        @Override public boolean requiresPower() { return false; }
        @Override public int powerPerOperation() { return 10; }

        @Override
        public int timeBetween(boolean powered, List<Affinity> neighbors) {
            if (!powered) return 20;
            float tempo = 10.0f;
            for (int i = 0; i < FlickerOperator.count(neighbors, Affinity.LIGHTNING); i++) tempo -= tempo * 0.33f;
            return Math.round(tempo);
        }

        @Override
        public boolean operate(ServerLevel level, FlickerHabitatBlockEntity habitat, boolean powered, List<Affinity> neighbors) {
            int leva = Math.max(32 * FlickerOperator.count(neighbors, Affinity.ARCANE), 1);
            List<BlockPos> entradas = habitat.inMarkers();
            if (habitat.inPosition >= entradas.size()) habitat.inPosition = 0;
            for (int i = habitat.inPosition; i < entradas.size(); i++) {
                BlockPos onde = entradas.get(i);
                if (!(level.getBlockEntity(onde) instanceof CrystalMarkerBlockEntity marca)) {
                    habitat.unlinkMarker(onde);
                    break;
                }
                Container baú = containerAt(level, marca.attachedPos());
                if (baú != null && this.move(level, baú, marca, habitat, leva)) {
                    habitat.inPosition = i + 1;
                    return true;
                }
            }
            habitat.inPosition = 0;
            return false;
        }

        private boolean move(ServerLevel level, Container baú, CrystalMarkerBlockEntity marca,
                             FlickerHabitatBlockEntity habitat, int leva) {
            Direction face = marca.face();
            for (int casa : CrystalMarkerBlockEntity.slots(baú, face)) {
                ItemStack pilha = baú.getItem(casa);
                if (pilha.isEmpty() || !CrystalMarkerBlockEntity.canTake(baú, casa, pilha, face)) continue;
                if (!marca.type().canExport(marca, pilha, baú)) continue;
                int quanto = Math.min(leva, pilha.getCount());
                int foi = this.output(level, habitat, pilha.copyWithCount(quanto), marca);
                if (foi > 0) {
                    baú.removeItem(casa, foi);
                    baú.setChanged();
                    return true;
                }
            }
            return false;
        }

        /** Procura onde pôr, da prioridade 0 à 11. Devolve quanto foi. */
        private int output(ServerLevel level, FlickerHabitatBlockEntity habitat, ItemStack pilha,
                           CrystalMarkerBlockEntity origem) {
            Set<BlockPos> daOrigem = CrystalMarkerBlockEntity.footprint(level, origem.attachedPos());
            for (int prioridade = 0; prioridade <= FlickerHabitatBlockEntity.PRIORITY_FINAL; prioridade++) {
                List<BlockPos> saídas = habitat.outMarkers(prioridade);
                if (saídas.isEmpty()) continue;
                int começo = habitat.outPosition(prioridade) % saídas.size();
                for (int passo = 0; passo < saídas.size(); passo++) {
                    int i = (começo + passo) % saídas.size();
                    BlockPos onde = saídas.get(i);
                    if (!(level.getBlockEntity(onde) instanceof CrystalMarkerBlockEntity marca)) {
                        habitat.unlinkMarker(onde);
                        return 0;
                    }
                    if (CrystalMarkerBlockEntity.footprint(level, marca.attachedPos()).stream().anyMatch(daOrigem::contains)) {
                        continue;
                    }
                    Container baú = containerAt(level, marca.attachedPos());
                    if (baú == null) continue;
                    int foi = marca.type().accept(marca, baú, pilha);
                    if (foi > 0) {
                        habitat.setOutPosition(prioridade, i + 1);
                        return foi;
                    }
                }
                habitat.setOutPosition(prioridade, 0);
            }
            return 0;
        }
    }

    /** Os nomes, na ordem do registro. */
    public static List<String> names() {
        return new ArrayList<>(ALL.keySet());
    }
}
