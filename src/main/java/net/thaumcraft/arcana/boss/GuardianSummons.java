package net.thaumcraft.arcana.boss;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

/**
 * Como os Guardiões são chamados: o {@code EntityItemWatcher} e o {@code BossSpawnHelper} do original.
 *
 * <p>O jogo vigia os itens que servem de oferenda — barco, balde d'água, essências, os materiais do Ars Magica,
 * esmeralda e olho do Fim. Quando um deles para no chão (ou pega fogo), olha uma vez se ele está no meio de um
 * <b>anel</b>: as oito casas em volta, na mesma altura, uma acima ou uma abaixo, todas de incrustação do mesmo
 * metal. Se está, cada Guardião daquele metal confere a sua receita:
 * <ul>
 *   <li><b>redstone</b>, Guardião da Água: chovendo, num bioma de água, com o céu aberto em volta, só um barco
 *   e um balde d'água no anel;</li>
 *   <li><b>ferro</b>, Guardião da Terra: esmeralda, topázio azul e quimerita, sobre tijolo de pedra cinzelado
 *   cercado das oito obsidianas, e uma tocha de vinteum a dois blocos em cada um dos quatro rumos.</li>
 * </ul>
 * Dando certo, as oferendas somem e o Guardião aparece um bloco acima, na batida seguinte.
 */
public final class GuardianSummons {
    private static final Set<ItemEntity> VIGIADOS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ServerLevel, List<GuardianEntity>> FILA = new WeakHashMap<>();

    private GuardianSummons() {
    }

    public static void init() {
        GuardianRelics.init();
        ServerEntityEvents.ENTITY_LOAD.register((quem, level) -> {
            if (quem instanceof ItemEntity item && vigia(item.getItem())) VIGIADOS.add(item);
        });
        ServerTickEvents.END_LEVEL_TICK.register(GuardianSummons::tick);
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((quem, fonte) -> {
            if (quem instanceof net.thaumcraft.arcana.mob.DryadEntity && fonte.getEntity() instanceof net.minecraft.world.entity.player.Player
                    && quem.level() instanceof ServerLevel level) {
                onDryadKilled(level, quem);
            }
            if (quem instanceof net.minecraft.world.entity.npc.villager.Villager aldeão && aldeão.isBaby()
                    && quem.level() instanceof ServerLevel level) {
                onVillagerChildKilled(level, aldeão);
            }
        });
    }

    /** As oferendas que o original vigiava: barco, balde d'água, essência, material, esmeralda e olho do Fim. */
    public static boolean vigia(ItemStack coisa) {
        Item qual = coisa.getItem();
        return coisa.is(ItemTags.BOATS) || qual == Items.WATER_BUCKET || qual == Items.EMERALD || qual == Items.ENDER_EYE
                || ArcanaItems.ESSENCES.containsValue(qual) || ArcanaItems.MATERIALS.containsValue(qual);
    }

    private static void tick(ServerLevel level) {
        List<GuardianEntity> vêm = FILA.remove(level);
        if (vêm != null) {
            for (GuardianEntity quem : vêm) {
                level.addFreshEntity(quem);
                onSpawn(level, quem);
            }
        }
        if (VIGIADOS.isEmpty()) return;
        for (ItemEntity item : new ArrayList<>(VIGIADOS)) {
            if (item.level() != level) continue;
            if (item.isRemoved()) {
                VIGIADOS.remove(item);
                continue;
            }
            var anda = item.getDeltaMovement();
            boolean parado = Math.abs(anda.x) <= 0.01 && Math.abs(anda.z) <= 0.01 && (Math.abs(anda.y) <= 0.01 || item.onGround());
            if (!item.isOnFire() && !parado) continue;
            VIGIADOS.remove(item);
            BlockPos onde = BlockPos.containing(item.getX(), item.getY(), item.getZ());
            if (item.isOnFire()) onde = onde.above();
            Block anel = ring(level, onde);
            if (anel != null) onItemInRing(level, onde, anel);
        }
    }

    /**
     * O metal do anel em volta daquela casa, ou {@code null} se não há anel: cada uma das oito vizinhas tem de ter
     * incrustação na mesma altura, uma acima ou uma abaixo, e todas do mesmo metal.
     */
    public static @Nullable Block ring(ServerLevel level, BlockPos centro) {
        Block tipo = null;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                Block a = level.getBlockState(centro.offset(i, 0, j)).getBlock();
                Block b = level.getBlockState(centro.offset(i, 1, j)).getBlock();
                Block c = level.getBlockState(centro.offset(i, -1, j)).getBlock();
                if (!(a instanceof InlayBlock) && !(b instanceof InlayBlock) && !(c instanceof InlayBlock)) return null;
                if (tipo == null) tipo = a instanceof InlayBlock ? a : b instanceof InlayBlock ? b : c;
                else if (tipo != a && tipo != b && tipo != c) return null;
            }
        }
        return tipo;
    }

    /** O {@code onItemInRing}: cada Guardião daquele metal confere a sua receita. */
    public static void onItemInRing(ServerLevel level, BlockPos onde, Block anel) {
        if (anel == ArcanaBlocks.REDSTONE_INLAY) {
            water(level, onde);
        } else if (anel == ArcanaBlocks.IRON_INLAY) {
            arcane(level, onde);
            earth(level, onde);
        } else if (anel == ArcanaBlocks.GOLD_INLAY) {
            air(level, onde);
            fire(level, onde);
            ender(level, onde);
        }
    }

    /** Os itens na caixa do original: de um bloco antes a um bloco depois da casa, que pega a casa e as de trás. */
    private static List<ItemEntity> itens(ServerLevel level, BlockPos onde) {
        AABB caixa = new AABB(onde.getX() - 1, onde.getY() - 1, onde.getZ() - 1, onde.getX() + 1, onde.getY() + 1, onde.getZ() + 1);
        return level.getEntitiesOfClass(ItemEntity.class, caixa, ItemEntity::isAlive);
    }

    private static boolean molhado(Holder<Biome> bioma) {
        return bioma.is(BiomeTags.IS_OCEAN) || bioma.is(BiomeTags.IS_RIVER) || bioma.is(BiomeTags.IS_BEACH)
                || bioma.is(BiomeTags.IS_JUNGLE) || bioma.is(Biomes.SWAMP) || bioma.is(Biomes.MANGROVE_SWAMP);
    }

    /** O Guardião da Água: chuva, bioma de água, céu aberto e só um barco e um balde d'água. */
    static void water(ServerLevel level, BlockPos onde) {
        if (!level.isRaining() || !molhado(level.getBiome(onde))) return;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (!level.canSeeSky(onde.offset(i, 1, j))) return;
            }
        }
        List<ItemEntity> itens = itens(level, onde);
        if (itens.size() != 2) return;
        boolean barco = false, balde = false;
        for (ItemEntity item : itens) {
            if (item.getItem().is(ItemTags.BOATS)) barco = true;
            else if (item.getItem().is(Items.WATER_BUCKET)) balde = true;
        }
        if (!barco || !balde) return;
        itens.forEach(ItemEntity::discard);
        queue(level, new WaterGuardianEntity(ArcanaEntities.WATER_GUARDIAN, level), onde);
    }

    /** O Guardião da Terra: as três pedras, o tijolo cinzelado na obsidiana e as quatro tochas de vinteum. */
    static void earth(ServerLevel level, BlockPos onde) {
        List<ItemEntity> itens = itens(level, onde);
        if (itens.size() != 3) return;
        boolean esmeralda = false, topázio = false, quimerita = false;
        for (ItemEntity item : itens) {
            ItemStack coisa = item.getItem();
            if (coisa.is(Items.EMERALD)) esmeralda = true;
            else if (coisa.is(ArcanaItems.MATERIALS.get("blue_topaz"))) topázio = true;
            else if (coisa.is(ArcanaItems.MATERIALS.get("chimerite"))) quimerita = true;
        }
        if (!esmeralda || !topázio || !quimerita || !earthAltar(level, onde)) return;
        itens.forEach(ItemEntity::discard);
        queue(level, new EarthGuardianEntity(ArcanaEntities.EARTH_GUARDIAN, level), onde);
    }

    /** O altar da Terra em volta daquela casa. */
    public static boolean earthAltar(ServerLevel level, BlockPos onde) {
        BlockPos embaixo = onde.below();
        if (!level.getBlockState(embaixo).is(Blocks.CHISELED_STONE_BRICKS)) return false;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if ((i != 0 || j != 0) && !level.getBlockState(embaixo.offset(i, 0, j)).is(Blocks.OBSIDIAN)) return false;
            }
        }
        for (BlockPos tocha : new BlockPos[]{onde.west(2), onde.east(2), onde.north(2), onde.south(2)}) {
            if (!level.getBlockState(tocha).is(ArcanaBlocks.VINTEUM_TORCH)) return false;
        }
        return true;
    }

    /** Põe o Guardião na fila: ele aparece um bloco acima do anel, no meio da casa, na batida seguinte. */
    public static void queue(ServerLevel level, GuardianEntity quem, BlockPos onde) {
        quem.snapTo(onde.getX() + 0.5, onde.getY() + 1, onde.getZ() + 0.5, 0.0f, 0.0f);
        FILA.computeIfAbsent(level, l -> new ArrayList<>()).add(quem);
    }

    /**
     * O {@code onBossSpawn}: o Guardião da Terra abre espaço à força, quebrando tudo num quadrado de vinte e um
     * blocos e cinco de altura a partir dos pés dele, se o mundo deixa os bichos mexerem no chão. O original só
     * poupava a rocha-mãe; aqui fica de pé tudo o que não se quebra.
     */
    public static void onSpawn(ServerLevel level, GuardianEntity quem) {
        if (quem instanceof FireGuardianEntity) {
            // a lava em volta, num quadrado de quarenta e um, vira netherrack
            BlockPos pé = quem.blockPosition().below();
            for (BlockPos onde : BlockPos.betweenClosed(pé.offset(-20, 0, -20), pé.offset(20, 0, 20))) {
                if (level.getBlockState(onde).is(Blocks.LAVA)) level.setBlock(onde, Blocks.NETHERRACK.defaultBlockState(), 2);
            }
        }
        if (quem instanceof EarthGuardianEntity && level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            BlockPos pé = quem.blockPosition();
            for (BlockPos onde : BlockPos.betweenClosed(pé.offset(-10, 0, -10), pé.offset(10, 4, 10))) {
                BlockState estado = level.getBlockState(onde);
                if (!estado.isAir() && estado.getDestroySpeed(level, onde) >= 0.0f) level.destroyBlock(onde, true, quem);
            }
        }
    }

    /** Só para as provas: tira da fila os Guardiões que ainda esperam a vez de aparecer. */
    public static List<GuardianEntity> takeQueued(ServerLevel level) {
        List<GuardianEntity> fila = FILA.remove(level);
        return fila == null ? List.of() : fila;
    }

    /** Só para as provas: tira da fila só os Guardiões daquela área, sem mexer nos das outras provas. */
    public static List<GuardianEntity> takeQueued(ServerLevel level, AABB área) {
        List<GuardianEntity> fila = FILA.get(level);
        if (fila == null) return List.of();
        List<GuardianEntity> achou = new ArrayList<>();
        fila.removeIf(quem -> área.contains(quem.position()) && achou.add(quem));
        return achou;
    }

    /** Só para as provas: se este item ainda está sendo vigiado. */
    public static boolean watched(ItemEntity item) {
        return VIGIADOS.contains(item);
    }


    // ── fatia 21: o Fogo, o Ar e o Arcano ──

    /** Só uma oferenda no anel, e ela é aquela essência. */
    private static @Nullable ItemEntity única(ServerLevel level, BlockPos onde, String essência) {
        List<ItemEntity> itens = itens(level, onde);
        if (itens.size() != 1 || !itens.getFirst().getItem().is(ArcanaItems.ESSENCES.get(essência))) return null;
        return itens.getFirst();
    }

    /**
     * O Guardião do Ar: anel de ouro na altura 150 ou mais, e só uma essência do ar dentro.
     */
    static void air(ServerLevel level, BlockPos onde) {
        if (onde.getY() < 150) return;
        ItemEntity ar = única(level, onde, "air_essence");
        if (ar == null) return;
        ar.discard();
        queue(level, new AirGuardianEntity(ArcanaEntities.AIR_GUARDIAN, level), onde);
    }

    /**
     * O Guardião do Fogo: no Nether, anel de ouro com uma essência da <b>água</b> em cima de um bloco de carvão
     * cercado das oito obsidianas.
     */
    static void fire(ServerLevel level, BlockPos onde) {
        if (level.dimension() != net.minecraft.world.level.Level.NETHER) return;
        if (!fireAltar(level, onde)) return;
        ItemEntity água = única(level, onde, "water_essence");
        if (água == null) return;
        água.discard();
        queue(level, new FireGuardianEntity(ArcanaEntities.FIRE_GUARDIAN, level), onde);
    }

    /** O bloco de carvão debaixo da oferenda, e as oito obsidianas em volta dele. */
    public static boolean fireAltar(ServerLevel level, BlockPos onde) {
        BlockPos embaixo = onde.below();
        if (!level.getBlockState(embaixo).is(Blocks.COAL_BLOCK)) return false;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if ((i != 0 || j != 0) && !level.getBlockState(embaixo.offset(i, 0, j)).is(Blocks.OBSIDIAN)) return false;
            }
        }
        return true;
    }

    /**
     * O Guardião Arcano: anel de ferro com só uma essência arcana dentro, e a dois blocos, num dos quatro lados, um
     * atril arcano com o Thaumonomicon (o compêndio do original) entre duas colunas de três estantes.
     */
    static void arcane(ServerLevel level, BlockPos onde) {
        ItemEntity arcana = única(level, onde, "arcane_essence");
        if (arcana == null || !arcaneLibrary(level, onde)) return;
        arcana.discard();
        queue(level, new ArcaneGuardianEntity(ArcanaEntities.ARCANE_GUARDIAN, level), onde);
    }

    /** A biblioteca: o atril com o livro e as duas colunas de estantes, em qualquer um dos quatro lados. */
    public static boolean arcaneLibrary(ServerLevel level, BlockPos onde) {
        for (net.minecraft.core.Direction lado : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos atril = onde.relative(lado, 2);
            net.minecraft.core.Direction través = lado.getClockWise();
            boolean estantes = true;
            for (int k = 0; k < 3 && estantes; k++) {
                estantes = level.getBlockState(atril.relative(través).above(k)).is(Blocks.BOOKSHELF)
                        && level.getBlockState(atril.relative(través.getOpposite()).above(k)).is(Blocks.BOOKSHELF);
            }
            if (!estantes || !level.getBlockState(atril).is(ArcanaBlocks.ARCANE_LECTERN)) continue;
            if (level.getBlockEntity(atril) instanceof net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity livro
                    && livro.book().is(net.thaumcraft.registry.TCItems.THAUMONOMICON)) {
                return true;
            }
        }
        return false;
    }

    // ── fatia 20: as Dríades e as efígies ──

    /** Quantas Dríades morreram em seguida em cada mundo, e quando foi a última. */
    private static final Map<ServerLevel, long[]> DRÍADES = new WeakHashMap<>();
    /** As efígies em andamento: quantos bonecos de neve (ou trovões) cada uma já consumiu. */
    private static final Map<ServerLevel, Map<BlockPos, Integer>> EFÍGIES = new WeakHashMap<>();

    /**
     * O {@code onDryadKilled}: cada Dríade morta por um jogador conta uma; vinte segundos sem morte zeram a conta.
     * Na quinta, o Guardião da Natureza aparece onde caiu a última.
     */
    public static void onDryadKilled(ServerLevel level, net.minecraft.world.entity.LivingEntity dríade) {
        long agora = level.getGameTime();
        long[] conta = DRÍADES.computeIfAbsent(level, l -> new long[]{0L, agora});
        if (agora - conta[1] >= 400L) conta[0] = 0L;
        conta[1] = agora;
        conta[0]++;
        if (conta[0] >= 5L) {
            conta[0] = 0L;
            NatureGuardianEntity guardião = ArcanaEntities.NATURE_GUARDIAN.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (guardião == null) return;
            guardião.snapTo(dríade.getX(), dríade.getY(), dríade.getZ(), 0.0f, 0.0f);
            FILA.computeIfAbsent(level, l -> new ArrayList<>()).add(guardião);
        }
    }

    /** Só para as provas: quantas Dríades contam agora. */
    public static int dryadsKilled(ServerLevel level) {
        long[] conta = DRÍADES.get(level);
        return conta == null ? 0 : (int) conta[0];
    }

    /**
     * O {@code checkPattern} da incrustação: a do canto de cima à esquerda de um anel (a curva para o sul e o
     * leste) olha, de tempos em tempos, se o anel em volta está inteiro e se no meio há uma efígie.
     */
    public static void checkEffigy(ServerLevel level, BlockPos canto, Block anel) {
        for (int i = 0; i <= 2; i++) {
            for (int j = 0; j <= 2; j++) {
                if ((i != 1 || j != 1) && !level.getBlockState(canto.offset(i, 0, j)).is(anel)) return;
            }
        }
        BlockPos meio = canto.offset(1, 0, 1);
        if (!iceEffigy(level, meio)) lightningEffigy(level, meio);
    }

    /**
     * A <b>efígie de gelo</b>: dois blocos de topázio azul e um de gelo em cima. A cada vez, consome o boneco de neve
     * mais perto (a até nove blocos); no quarto olhar depois de três, se o bioma é frio e o céu está aberto em
     * volta, a efígie some e o Guardião do Inverno aparece.
     */
    static boolean iceEffigy(ServerLevel level, BlockPos meio) {
        Block topázio = ArcanaBlocks.MATERIAL_BLOCKS.get("blue_topaz");
        if (!level.getBlockState(meio).is(topázio) || !level.getBlockState(meio.above()).is(topázio)
                || !level.getBlockState(meio.above(2)).is(Blocks.ICE)) return false;
        Map<BlockPos, Integer> contas = EFÍGIES.computeIfAbsent(level, l -> new java.util.HashMap<>());
        int feitos = contas.getOrDefault(meio, 0);
        if (feitos >= 3) {
            Holder<Biome> bioma = level.getBiome(meio);
            if (!bioma.is(net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags.IS_COLD)
                    && !bioma.is(net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags.IS_SNOWY)) return true;
            if (!céuAberto(level, meio)) return true;
            contas.remove(meio);
            apaga(level, meio);
            WinterGuardianEntity guardião = ArcanaEntities.WINTER_GUARDIAN.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (guardião != null) queue(level, guardião, meio);
            return true;
        }
        AABB área = new AABB(meio.getX() - 10, meio.getY() - 2, meio.getZ() - 10, meio.getX() + 9, meio.getY() + 4, meio.getZ() + 9);
        List<net.minecraft.world.entity.animal.golem.SnowGolem> bonecos =
                level.getEntitiesOfClass(net.minecraft.world.entity.animal.golem.SnowGolem.class, área, net.minecraft.world.entity.LivingEntity::isAlive);
        if (!bonecos.isEmpty()) {
            net.minecraft.world.phys.Vec3 centro = net.minecraft.world.phys.Vec3.atBottomCenterOf(meio);
            bonecos.stream().min(java.util.Comparator.comparingDouble(b -> b.distanceToSqr(centro))).orElseThrow().kill(level);
            contas.put(meio.immutable(), feitos + 1);
        }
        return true;
    }

    /**
     * A <b>efígie de raio</b>: uma bateria de mana com duas grades de ferro em cima, na chuva. Cada olhar chama um
     * trovão a mais; no terceiro, se o céu está aberto em volta, a efígie some, o Guardião do Raio aparece e o céu
     * troveja.
     */
    static boolean lightningEffigy(ServerLevel level, BlockPos meio) {
        if (!level.isRaining()) return false;
        if (!level.getBlockState(meio).is(ArcanaBlocks.MANA_BATTERY) || !level.getBlockState(meio.above()).is(Blocks.IRON_BARS)
                || !level.getBlockState(meio.above(2)).is(Blocks.IRON_BARS)) return false;
        Map<BlockPos, Integer> contas = EFÍGIES.computeIfAbsent(level, l -> new java.util.HashMap<>());
        int feitos = contas.getOrDefault(meio, 0) + 1;
        contas.put(meio.immutable(), feitos);
        for (int i = 0; i < feitos; i++) {
            level.playSound(null, meio, net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER, net.minecraft.sounds.SoundSource.WEATHER,
                    1.0f, level.getRandom().nextFloat() + 0.5f);
        }
        if (feitos >= 3 && céuAberto(level, meio)) {
            contas.remove(meio);
            apaga(level, meio);
            LightningGuardianEntity guardião = ArcanaEntities.LIGHTNING_GUARDIAN.create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (guardião != null) queue(level, guardião, meio);
            level.setThunderLevel(1.0f);
        }
        return true;
    }

    /** As oito casas em volta, um bloco acima da base da efígie, veem o céu. */
    private static boolean céuAberto(ServerLevel level, BlockPos meio) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if ((i != 0 || j != 0) && !level.canSeeSky(meio.offset(i, 1, j))) return false;
            }
        }
        return true;
    }

    private static void apaga(ServerLevel level, BlockPos meio) {
        for (int k = 0; k <= 2; k++) level.removeBlock(meio.above(k), false);
    }

    /** Só para as provas: quantos bonecos ou trovões a efígie daquele meio já consumiu. */
    public static int effigyCount(ServerLevel level, BlockPos meio) {
        Map<BlockPos, Integer> contas = EFÍGIES.get(level);
        return contas == null ? 0 : contas.getOrDefault(meio, 0);
    }


    // ── fatia 22: a Vida e o Fim ──

    /**
     * O {@code onVillagerChildKilled}: um aldeão criança que morre <b>de noite, na lua cheia</b>, dentro de um círculo
     * de giz de cinco por cinco com uma vela de proteção a três blocos do meio em cada um dos quatro rumos, chama o
     * Guardião da Vida no meio do círculo. A criança pode morrer em qualquer casa de dentro do círculo.
     */
    public static void onVillagerChildKilled(ServerLevel level, net.minecraft.world.entity.LivingEntity criança) {
        long hora = level.getOverworldClockTime() % 24000L;
        if (hora < 12500L || hora > 23500L || !net.thaumcraft.occulta.wolf.Moon.cheia(level)) return;
        lifeRite(level, criança.blockPosition());
    }

    /** O resto do {@code onVillagerChildKilled}, já de noite e na lua cheia: a casa onde a criança caiu e o círculo. */
    public static void lifeRite(ServerLevel level, BlockPos onde) {
        if (!level.getBlockState(onde).isAir()) return;
        if (giz(level, onde.west())) onde = onde.east();
        if (giz(level, onde.east())) onde = onde.west();
        if (giz(level, onde.south())) onde = onde.north();
        if (giz(level, onde.north())) onde = onde.south();
        if (!chalkCircle(level, onde)) return;
        LifeGuardianEntity guardião = new LifeGuardianEntity(ArcanaEntities.LIFE_GUARDIAN, level);
        guardião.snapTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 0.0f, 0.0f);
        FILA.computeIfAbsent(level, l -> new ArrayList<>()).add(guardião);
    }

    private static boolean giz(ServerLevel level, BlockPos onde) {
        return level.getBlockState(onde).is(ArcanaBlocks.WIZARD_CHALK);
    }

    /** O círculo da Vida: as quatro velas a três blocos e o giz em toda a volta do quadrado de cinco. */
    public static boolean chalkCircle(ServerLevel level, BlockPos meio) {
        for (BlockPos vela : new BlockPos[]{meio.west(3), meio.east(3), meio.north(3), meio.south(3)}) {
            if (!level.getBlockState(vela).is(ArcanaBlocks.WARDING_CANDLE)) return false;
        }
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if ((Math.abs(i) == 2 || Math.abs(j) == 2) && !giz(level, meio.offset(i, 0, j))) return false;
            }
        }
        return true;
    }

    /**
     * O Guardião do Fim: no Fim, anel de ouro com um olho do Fim e uma essência do Fim, e mais nada. A oferenda fica
     * num Aurem Negro sobre nove blocos de carvão, com fogo a dois blocos em cada um dos quatro rumos e o céu aberto
     * em volta. O Aurem e os fogos se apagam, e ele aparece um bloco acima.
     */
    static void ender(ServerLevel level, BlockPos onde) {
        if (level.dimension() != net.minecraft.world.level.Level.END) return;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                // o Fim não tem luz do céu: o céu aberto é não haver nada por cima
                BlockPos cima = onde.offset(i, 1, j);
                if ((i != 0 || j != 0) && level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                        cima.getX(), cima.getZ()) > cima.getY()) {
                    return;
                }
            }
        }
        List<ItemEntity> itens = itens(level, onde);
        if (itens.size() != 2) return;
        boolean olho = false, essência = false;
        for (ItemEntity item : itens) {
            if (item.getItem().is(Items.ENDER_EYE)) olho = true;
            else if (item.getItem().is(ArcanaItems.ESSENCES.get("ender_essence"))) essência = true;
        }
        if (!olho || !essência || !enderAltar(level, onde)) return;
        for (BlockPos fogo : new BlockPos[]{onde.west(2), onde.east(2), onde.north(2), onde.south(2), onde}) {
            level.removeBlock(fogo, false);
        }
        itens.forEach(ItemEntity::discard);
        queue(level, new EnderGuardianEntity(ArcanaEntities.ENDER_GUARDIAN, level), onde);
    }

    /** O altar do Fim: o Aurem Negro na casa da oferenda, o carvão debaixo e os quatro fogos em volta. */
    public static boolean enderAltar(ServerLevel level, BlockPos onde) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (!level.getBlockState(onde.offset(i, -1, j)).is(Blocks.COAL_BLOCK)) return false;
            }
        }
        for (BlockPos fogo : new BlockPos[]{onde.west(2), onde.east(2), onde.north(2), onde.south(2)}) {
            if (!level.getBlockState(fogo).is(Blocks.FIRE)) return false;
        }
        return level.getBlockState(onde).is(ArcanaBlocks.BLACK_AUREM);
    }
}
