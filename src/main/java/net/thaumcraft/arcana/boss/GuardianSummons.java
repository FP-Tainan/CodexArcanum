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
        ServerEntityEvents.ENTITY_LOAD.register((quem, level) -> {
            if (quem instanceof ItemEntity item && vigia(item.getItem())) VIGIADOS.add(item);
        });
        ServerTickEvents.END_LEVEL_TICK.register(GuardianSummons::tick);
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
            earth(level, onde);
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
    static void onSpawn(ServerLevel level, GuardianEntity quem) {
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

    /** Só para as provas: se este item ainda está sendo vigiado. */
    public static boolean watched(ItemEntity item) {
        return VIGIADOS.contains(item);
    }

}
