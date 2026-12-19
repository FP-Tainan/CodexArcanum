package net.thaumcraft.arcana;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * A <b>Banha de Porco</b>: o pedaço do {@code onLivingDrops} do {@code AMEventHandler} que faz cair gordura
 * de quem é porco.
 *
 * <p>Três em dez, e <b>não precisa de ter sido gente a matar</b> — o original olha só para o bicho e para o
 * dado. Um porco que se afoga deixa banha na água.
 */
public final class ArcanaDrops {
    /** Três em dez, que é o {@code nextDouble() < 0.3F} do original. */
    public static final float BANHA = 0.3f;

    private ArcanaDrops() {
    }

    public static void init() {
        orbs();
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            if (!source.isBuiltin() || !key.identifier().getNamespace().equals("minecraft")) return;
            if (!key.identifier().getPath().equals("entities/pig")) return;
            table.withPool(net.minecraft.world.level.storage.loot.LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(BANHA))
                    .add(LootItem.lootTableItem(ArcanaItems.MATERIALS.get("animal_fat"))));
        });
    }
    /**
     * Os Orbes do Infinito nos baús do mundo: o {@code addItemStackToChestGen} do {@code ItemsCommonProxy}. O azul
     * pesa 3 e o verde 1 em masmorra, mina, pirâmide, templo e corredores da fortaleza; na biblioteca da fortaleza,
     * o azul pesa 5, o verde 1 e o vermelho 6. Entram no primeiro sorteio de cada baú, como as coisas do Thaumcraft.
     */
    public static final java.util.List<Object[]> ORBS = java.util.List.of(
            new Object[]{"chests/simple_dungeon", SkillTree.Point.BLUE, 3},
            new Object[]{"chests/abandoned_mineshaft", SkillTree.Point.BLUE, 3},
            new Object[]{"chests/desert_pyramid", SkillTree.Point.BLUE, 3},
            new Object[]{"chests/jungle_temple", SkillTree.Point.BLUE, 3},
            new Object[]{"chests/stronghold_corridor", SkillTree.Point.BLUE, 3},
            new Object[]{"chests/stronghold_crossing", SkillTree.Point.BLUE, 3},
            new Object[]{"chests/stronghold_library", SkillTree.Point.BLUE, 5},
            new Object[]{"chests/simple_dungeon", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/abandoned_mineshaft", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/desert_pyramid", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/jungle_temple", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/stronghold_corridor", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/stronghold_crossing", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/stronghold_library", SkillTree.Point.GREEN, 1},
            new Object[]{"chests/stronghold_library", SkillTree.Point.RED, 6});

    private static void orbs() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            if (!source.isBuiltin() || !key.identifier().getNamespace().equals("minecraft")) return;
            String caminho = key.identifier().getPath();
            var meus = ORBS.stream().filter(o -> o[0].equals(caminho)).toList();
            if (meus.isEmpty()) return;
            int[] sorteio = {0};
            table.modifyPools(construtor -> {
                if (sorteio[0]++ != 0) return;
                for (Object[] o : meus) {
                    construtor.add(LootItem.lootTableItem(ArcanaItems.INFINITY_ORBS.get((SkillTree.Point) o[1])).setWeight((Integer) o[2]));
                }
            });
        });
    }

}
