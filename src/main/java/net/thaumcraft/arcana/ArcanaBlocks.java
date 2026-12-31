package net.thaumcraft.arcana;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.thaumcraft.Thaumcraft;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** Os blocos do Ars Arcana. */
public final class ArcanaBlocks {
    /**
     * A <b>Runa</b> desenhada no chão: um feitiço que espera quem pisar nela.
     *
     * <p>Ela não se parte a pico e não se empurra a pistão: ou dispara e se gasta, ou fica. É o que o original
     * faz, e é o que a torna uma armadilha e não um bloco.
     */
    public static final Block SPELL_RUNE = register("spell_rune", properties ->
            new SpellRuneBlock(properties
                    .mapColor(MapColor.NONE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .pushReaction(PushReaction.POPPED)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .lightLevel(estado -> 3)));

    public static final BlockEntityType<SpellRuneBlockEntity> SPELL_RUNE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("spell_rune"),
                    new BlockEntityType<>(SpellRuneBlockEntity::new, Set.of(SPELL_RUNE)));

    /** A <b>Barreira Mágica</b> das torres dos magos: não se quebra, e quem a põe e tira é o Coração da Torre. */
    public static final Block TOWER_WARD = register("tower_ward", properties ->
            new net.thaumcraft.arcana.tower.TowerWardBlock(properties
                    .mapColor(MapColor.NONE)
                    .strength(-1.0f, 3600000.0f)
                    .noLootTable()
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos, box) -> false)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.GLASS)));

    /** O <b>Coração da Torre</b>: de onde sai a defesa da torre de um mago. */
    public static final Block TOWER_HEART = register("tower_heart", properties ->
            new net.thaumcraft.arcana.tower.TowerHeartBlock(properties
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(5.0f, 3600000.0f)
                    .noLootTable()
                    .lightLevel(estado -> 15)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.AMETHYST_BLOCK)));

    public static final BlockEntityType<net.thaumcraft.arcana.tower.TowerHeartBlockEntity> TOWER_HEART_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("tower_heart"),
                    new BlockEntityType<>(net.thaumcraft.arcana.tower.TowerHeartBlockEntity::new, Set.of(TOWER_HEART)));

    /**
     * A <b>Mesa de Inscrição</b>: a bancada do arcanista, onde as peças viram frase.
     *
     * <p>De madeira e pedra, como no original, e com a resistência de uma bancada de verdade — quem a põe
     * quer que ela fique.
     */
    public static final Block INSCRIPTION_TABLE = register("inscription_table", properties ->
            new InscriptionTableBlock(properties
                    .mapColor(MapColor.WOOD)
                    .strength(2.5f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .noOcclusion()));

    public static final BlockEntityType<InscriptionTableBlockEntity> INSCRIPTION_TABLE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("inscription_table"),
                    new BlockEntityType<>(InscriptionTableBlockEntity::new, Set.of(INSCRIPTION_TABLE)));

    /**
     * O <b>Óculus</b>: o pedestal onde se olha para o que se pode aprender.
     *
     * <p>De pedra, e acende um pouco, porque o olho dele é de vidro e guarda luz.
     */
    public static final Block OCCULUS = register("occulus", properties ->
            new OcculusBlock(properties
                    .mapColor(MapColor.STONE)
                    .strength(3.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .lightLevel(estado -> 7)));

    /**
     * O <b>Giz de Mago</b>: o risco no chão com que se desenham as figuras do ramo.
     *
     * <p>Não tem corpo, não se empurra, parte-se num toque e não deixa nada.
     */
    public static final Block WIZARD_CHALK = register("wizard_chalk", properties ->
            new net.thaumcraft.arcana.machine.WizardChalkBlock(properties
                    .mapColor(MapColor.NONE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .pushReaction(PushReaction.POPPED)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)));

    /**
     * A <b>Cerublossom</b>: a florzinha azul que acende um pouco.
     *
     * <p>Nasce onde uma flor do jogo nasce, e é um dos dois ingredientes raros da Chave de Cristal.
     */
    public static final Block CERUBLOSSOM = register("cerublossom", properties ->
            new net.thaumcraft.arcana.machine.ArcanaFlowerBlock(properties
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .pushReaction(PushReaction.POPPED)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.GRASS)
                    .lightLevel(estado -> 5)));

    /** A <b>Nova do Deserto</b>: a flor da areia, que abre um anel de luz à sua volta. */
    public static final Block DESERT_NOVA = register("desert_nova", properties ->
            new net.thaumcraft.arcana.machine.DesertNovaBlock(properties
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .pushReaction(PushReaction.POPPED)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.GRASS)));

    /** O <b>Elo Partido</b>: a marca que a rede deixa onde um caminho se rompeu. Só os Óculos Magitécnicos o veem; não se parte. */
    public static final Block BROKEN_POWER_LINK = register("broken_power_link", properties ->
            new net.thaumcraft.arcana.machine.BrokenPowerLinkBlock(properties
                    .mapColor(MapColor.NONE)
                    .noCollision()
                    .noOcclusion()
                    .noLootTable()
                    .strength(-1.0f, 3600000.0f)
                    .pushReaction(PushReaction.POPPED)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.BrokenPowerLinkBlockEntity> BROKEN_POWER_LINK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("broken_power_link"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.BrokenPowerLinkBlockEntity::new, Set.of(BROKEN_POWER_LINK)));

    /** O <b>Conduto de Essência</b>: o degrau que leva a rede mais dez casas adiante. */
    public static final Block ESSENCE_CONDUIT = register("essence_conduit", properties ->
            new net.thaumcraft.arcana.machine.EssenceConduitBlock(properties
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOL)
                    .noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.EssenceConduitBlockEntity> ESSENCE_CONDUIT_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("essence_conduit"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.EssenceConduitBlockEntity::new, Set.of(ESSENCE_CONDUIT)));

    /** A <b>Bateria de Mana</b>: o depósito da rede, e o único. */
    public static final Block MANA_BATTERY = register("mana_battery", properties ->
            new net.thaumcraft.arcana.machine.ManaBatteryBlock(properties
                    .mapColor(MapColor.METAL)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.METAL)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.ManaBatteryBlockEntity> MANA_BATTERY_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("mana_battery"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.ManaBatteryBlockEntity::new, Set.of(MANA_BATTERY)));

    /**
     * O <b>Obelisco</b>: a primeira fonte de Etherium, que queima pó de vinteum e dá Neutro.
     *
     * <p>Dois blocos de altura num lugar só, e acende — luz <b>onze</b>, que é o 0,73 do original.
     */
    public static final Block OBELISK = register("obelisk", properties ->
            new net.thaumcraft.arcana.machine.ObeliskBlock(properties
                    .mapColor(MapColor.STONE)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .noOcclusion()
                    .lightLevel(estado -> 11)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.ObeliskBlockEntity> OBELISK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("obelisk"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.ObeliskBlockEntity::new, Set.of(OBELISK)));

    /**
     * A <b>Parede Mágica</b>: vidro que não se vê atravessar e que não volta para a mão.
     *
     * <p>Quebrada, <b>não deixa nada</b> — é material de obra, e faz-se dezesseis de cada vez.
     */
    public static final Block MAGIC_WALL = register("magic_wall", properties ->
            new Block(properties
                    .mapColor(MapColor.NONE)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.GLASS)
                    .noOcclusion()
                    .noLootTable()));

    /** O <b>Reconstrutor Arcano</b>: três anéis que consertam, um ponto de dano de cada vez. */
    public static final Block ARCANE_RECONSTRUCTOR = register("arcane_reconstructor", properties ->
            new net.thaumcraft.arcana.machine.ArcaneReconstructorBlock(properties
                    .mapColor(MapColor.STONE)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.ArcaneReconstructorBlockEntity> ARCANE_RECONSTRUCTOR_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("arcane_reconstructor"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.ArcaneReconstructorBlockEntity::new,
                            Set.of(ARCANE_RECONSTRUCTOR)));

    /** O <b>Desconstrutor Arcano</b>: desfaz o que foi feito, e só bebe Trevas. */
    public static final Block ARCANE_DECONSTRUCTOR = register("arcane_deconstructor", properties ->
            new net.thaumcraft.arcana.machine.ArcaneDeconstructorBlock(properties
                    .mapColor(MapColor.METAL)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.METAL)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.ArcaneDeconstructorBlockEntity> ARCANE_DECONSTRUCTOR_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("arcane_deconstructor"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.ArcaneDeconstructorBlockEntity::new,
                            Set.of(ARCANE_DECONSTRUCTOR)));

    /** O <b>Calefator</b>: o forno do arcanista, que gasta Etherium em vez de lenha. */
    public static final Block CALEFACTOR = register("calefactor", properties ->
            new net.thaumcraft.arcana.machine.CalefactorBlock(properties
                    .mapColor(MapColor.STONE)
                    .strength(3.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.CalefactorBlockEntity> CALEFACTOR_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("calefactor"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.CalefactorBlockEntity::new, Set.of(CALEFACTOR)));

    /** A <b>Mesa de Imbuir Armaduras</b>: um bloco de ferro, duro como ele. */
    public static final Block IMBUEMENT_TABLE = register("imbuement_table", properties ->
            new net.thaumcraft.arcana.armor.ImbuementTableBlock(properties
                    .mapColor(MapColor.METAL)
                    .strength(4.0f)
                    .requiresCorrectToolForDrops()
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.METAL)));

    public static final BlockEntityType<net.thaumcraft.arcana.armor.ImbuementTableBlockEntity> IMBUEMENT_TABLE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("imbuement_table"),
                    new BlockEntityType<>(net.thaumcraft.arcana.armor.ImbuementTableBlockEntity::new, Set.of(IMBUEMENT_TABLE)));

    // ------------------------------------------------------------------ as Pedras-Chave

    /** A <b>Porta de Pedra-Chave</b>: de madeira, com fechadura de runas. */
    public static final Block KEYSTONE_DOOR = register("keystone_door", properties ->
            new net.thaumcraft.arcana.keystone.KeystoneDoorBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.5f, 2.0f).sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD)
                    .noOcclusion().ignitedByLava()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE)));

    /** O <b>Alçapão de Pedra-Chave</b>. */
    public static final Block KEYSTONE_TRAPDOOR = register("keystone_trapdoor", properties ->
            new net.thaumcraft.arcana.keystone.KeystoneTrapdoorBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.5f, 2.0f).sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD)
                    .noOcclusion().ignitedByLava().isValidSpawn((s, l, p, t) -> false)));

    /** A fechadura das portas e do alçapão. */
    public static final BlockEntityType<net.thaumcraft.arcana.keystone.KeystoneLockBlockEntity> KEYSTONE_LOCK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("keystone_lock"),
                    new BlockEntityType<>(net.thaumcraft.arcana.keystone.KeystoneLockBlockEntity::new,
                            Set.of(KEYSTONE_DOOR, KEYSTONE_TRAPDOOR)));

    /** O <b>Baú de Pedra-Chave</b>: novecentos mil de resistência, como no original. */
    public static final Block KEYSTONE_CHEST = register("keystone_chest", properties ->
            new net.thaumcraft.arcana.keystone.KeystoneChestBlock(properties
                    .mapColor(MapColor.WOOD).strength(3.0f, 900000.0f).sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD)
                    .noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.keystone.KeystoneChestBlockEntity> KEYSTONE_CHEST_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("keystone_chest"),
                    new BlockEntityType<>(net.thaumcraft.arcana.keystone.KeystoneChestBlockEntity::new, Set.of(KEYSTONE_CHEST)));

    /** O <b>Receptáculo de Pedra-Chave</b>: o portal, de pedra. */
    public static final Block KEYSTONE_RECEPTACLE = register("keystone_receptacle", properties ->
            new net.thaumcraft.arcana.keystone.KeystoneReceptacleBlock(properties
                    .mapColor(MapColor.STONE).strength(4.5f, 10.0f).requiresCorrectToolForDrops().noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.keystone.KeystoneReceptacleBlockEntity> KEYSTONE_RECEPTACLE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("keystone_receptacle"),
                    new BlockEntityType<>(net.thaumcraft.arcana.keystone.KeystoneReceptacleBlockEntity::new, Set.of(KEYSTONE_RECEPTACLE)));

    /** A <b>Barreira Astral</b>. */
    public static final Block ASTRAL_BARRIER = register("astral_barrier", properties ->
            new net.thaumcraft.arcana.keystone.AstralBarrierBlock(properties
                    .mapColor(MapColor.STONE).strength(2.0f, 2.0f).requiresCorrectToolForDrops().noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.keystone.AstralBarrierBlockEntity> ASTRAL_BARRIER_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("astral_barrier"),
                    new BlockEntityType<>(net.thaumcraft.arcana.keystone.AstralBarrierBlockEntity::new, Set.of(ASTRAL_BARRIER)));

    /** A <b>Pedra-Vidente</b>. */
    public static final Block SEER_STONE = register("arcane_seer_stone", properties ->
            new net.thaumcraft.arcana.keystone.SeerStoneBlock(properties
                    .mapColor(MapColor.STONE).strength(2.0f, 2.0f).requiresCorrectToolForDrops().noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.keystone.SeerStoneBlockEntity> SEER_STONE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("arcane_seer_stone"),
                    new BlockEntityType<>(net.thaumcraft.arcana.keystone.SeerStoneBlockEntity::new, Set.of(SEER_STONE)));

    /** A <b>Bancada do Mago</b>: madeira, dureza 2, e uma fechadura de pedra-chave. */
    public static final Block MAGICIANS_WORKBENCH = register("magicians_workbench", properties ->
            new net.thaumcraft.arcana.utility.MagiciansWorkbenchBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.0f, 2.0f).sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD)
                    .noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.utility.MagiciansWorkbenchBlockEntity> MAGICIANS_WORKBENCH_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("magicians_workbench"),
                    new BlockEntityType<>(net.thaumcraft.arcana.utility.MagiciansWorkbenchBlockEntity::new, Set.of(MAGICIANS_WORKBENCH)));

    /** A <b>Tocha de Vinteum</b>: luz quatorze, de pé e na parede. */
    public static final Block VINTEUM_TORCH = register("vinteum_torch", properties ->
            new net.thaumcraft.arcana.utility.VinteumTorchBlock(properties.noCollision().instabreak().lightLevel(feitio -> 14)
                    .sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED)));

    public static final Block VINTEUM_WALL_TORCH = register("vinteum_wall_torch", properties ->
            new net.thaumcraft.arcana.utility.VinteumTorchBlock.Wall(properties.noCollision().instabreak().lightLevel(feitio -> 14)
                    .sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED)
                    .overrideLootTable(VINTEUM_TORCH.getLootTable()).overrideDescription(VINTEUM_TORCH.getDescriptionId())));

    /** A <b>Pedra Eterna</b>: quebra e se refaz. */
    public static final Block EVERSTONE = register("everstone", properties ->
            new net.thaumcraft.arcana.utility.EverstoneBlock(properties
                    .mapColor(MapColor.STONE).strength(3.0f, 3.0f).requiresCorrectToolForDrops().pushReaction(PushReaction.IMMOVEABLE)
                    .isSuffocating((feitio, nível, onde) -> feitio.getValue(net.thaumcraft.arcana.utility.EverstoneBlock.SOLID))
                    .isViewBlocking((feitio, nível, onde, caixa) -> feitio.getValue(net.thaumcraft.arcana.utility.EverstoneBlock.SOLID))));

    public static final BlockEntityType<net.thaumcraft.arcana.utility.EverstoneBlockEntity> EVERSTONE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("everstone"),
                    new BlockEntityType<>(net.thaumcraft.arcana.utility.EverstoneBlockEntity::new, Set.of(EVERSTONE)));

    /** O <b>Bloco de Ilusão</b> e o <b>etéreo</b>, que ninguém esbarra. */
    public static final Block ILLUSION_BLOCK = register("illusion_block", properties ->
            new net.thaumcraft.arcana.utility.IllusionBlock(false, illusion(properties)));

    public static final Block ETHEREAL_ILLUSION_BLOCK = register("ethereal_illusion_block", properties ->
            new net.thaumcraft.arcana.utility.IllusionBlock(true, illusion(properties)));

    /** O <b>Gerador de Corrente</b>. */
    public static final Block SLIPSTREAM_GENERATOR = register("slipstream_generator", properties ->
            new net.thaumcraft.arcana.utility.SlipstreamGeneratorBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.0f, 2.0f).sound(BlockSoundSets.WOOD).noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.utility.SlipstreamGeneratorBlockEntity> SLIPSTREAM_GENERATOR_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("slipstream_generator"),
                    new BlockEntityType<>(net.thaumcraft.arcana.utility.SlipstreamGeneratorBlockEntity::new, Set.of(SLIPSTREAM_GENERATOR)));

    /** O <b>Atril Arcano</b>: o pódio do arquimago. */
    public static final Block ARCANE_LECTERN = register("arcane_lectern", properties ->
            new net.thaumcraft.arcana.utility.ArcaneLecternBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.0f, 2.0f).sound(BlockSoundSets.WOOD).noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity> ARCANE_LECTERN_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("arcane_lectern"),
                    new BlockEntityType<>(net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity::new, Set.of(ARCANE_LECTERN)));

    /** O <b>Altar de Criação</b>: pedra, dureza 2, como o {@code BlockCraftingAltar}. */
    public static final Block CRAFTING_ALTAR = register("crafting_altar", properties ->
            new net.thaumcraft.arcana.altar.CraftingAltarBlock(properties
                    .mapColor(MapColor.STONE).strength(2.0f, 2.0f).sound(BlockSoundSets.STONE).noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.altar.CraftingAltarBlockEntity> CRAFTING_ALTAR_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("crafting_altar"),
                    new BlockEntityType<>(net.thaumcraft.arcana.altar.CraftingAltarBlockEntity::new, Set.of(CRAFTING_ALTAR)));

    /** A <b>Aura do Outro Mundo</b>: dureza 2, sem corpo, luz quinze, e quebrada não deixa nada. */
    public static final Block OTHERWORLD_AURA = register("otherworld_aura", properties ->
            new net.thaumcraft.arcana.altar.OtherworldAuraBlock(properties
                    .mapColor(MapColor.COLOR_MAGENTA).strength(2.0f, 2.0f).noCollision().noOcclusion()
                    .lightLevel(estado -> 15).noLootTable().sound(BlockSoundSets.GLASS)));

    public static final BlockEntityType<net.thaumcraft.arcana.altar.OtherworldAuraBlockEntity> OTHERWORLD_AURA_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("otherworld_aura"),
                    new BlockEntityType<>(net.thaumcraft.arcana.altar.OtherworldAuraBlockEntity::new, Set.of(OTHERWORLD_AURA)));

    /** A <b>Porta Selada por Feitiço</b>. */
    public static final Block SPELL_SEALED_DOOR = register("spell_sealed_door", properties ->
            new net.thaumcraft.arcana.keystone.SpellSealedDoorBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.5f, 2.0f).sound(BlockSoundSets.WOOD)
                    .noOcclusion().ignitedByLava().pushReaction(PushReaction.IMMOVEABLE)));

    public static final BlockEntityType<net.thaumcraft.arcana.keystone.SpellSealedDoorBlockEntity> SPELL_SEALED_DOOR_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("spell_sealed_door"),
                    new BlockEntityType<>(net.thaumcraft.arcana.keystone.SpellSealedDoorBlockEntity::new, Set.of(SPELL_SEALED_DOOR)));

    /** O Invocador: chama e mantém de pé o bicho do feitiço que leva, enquanto houver sinal e Etherium. */
    public static final Block SUMMONER = register("summoner", properties ->
            new net.thaumcraft.arcana.machine.SummonerBlock(properties
                    .mapColor(MapColor.WOOD).strength(2.0f, 2.0f).sound(BlockSoundSets.WOOD).noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.SummonerBlockEntity> SUMMONER_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("summoner"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.SummonerBlockEntity::new, Set.of(SUMMONER)));

    /** O Gerador Inerte: o gerador de monstros que um ritual esvaziou, e que a Filactéria enche de novo. */
    public static final Block INERT_SPAWNER = register("inert_spawner", properties ->
            new net.thaumcraft.arcana.machine.InertSpawnerBlock(properties
                    .mapColor(MapColor.STONE).strength(3.0f, 3.0f).sound(BlockSoundSets.SPAWNER).noOcclusion()));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.InertSpawnerBlockEntity> INERT_SPAWNER_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("inert_spawner"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.InertSpawnerBlockEntity::new, Set.of(INERT_SPAWNER)));

    private static BlockBehaviour.Properties illusion(BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.WOOD).strength(3.0f, 3.0f).sound(BlockSoundSets.WOOD).noOcclusion()
                .isSuffocating((feitio, nível, onde) -> false).isViewBlocking((feitio, nível, onde, caixa) -> false)
                .isRedstoneConductor((feitio, nível, onde) -> false);
    }

    /** O <b>Aurem Negro</b>: a fonte que come vida e dá Trevas. Sem corpo — atravessa-se. */
    public static final Block BLACK_AUREM = register("black_aurem", properties ->
            new net.thaumcraft.arcana.machine.BlackAuremBlock(properties
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .noOcclusion()
                    .noCollision()
                    .lightLevel(estado -> 11)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.BlackAuremBlockEntity> BLACK_AUREM_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("black_aurem"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.BlackAuremBlockEntity::new, Set.of(BLACK_AUREM)));

    /** O <b>Prisma Celeste</b>: a fonte que bebe do céu e dá Luz. */
    public static final Block CELESTIAL_PRISM = register("celestial_prism", properties ->
            new net.thaumcraft.arcana.machine.CelestialPrismBlock(properties
                    .mapColor(MapColor.QUARTZ)
                    .strength(2.0f, 2.0f)
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                    .noOcclusion()
                    .lightLevel(estado -> 11)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.CelestialPrismBlockEntity> CELESTIAL_PRISM_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("celestial_prism"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.CelestialPrismBlockEntity::new, Set.of(CELESTIAL_PRISM)));

    // ---------------------------------------------------------------- a madeira-de-bruxa

    /**
     * A <b>tora de madeira-de-bruxa</b>: o {@code WitchwoodLog} da 1.4.0.009.
     *
     * <p>Dureza <b>3</b> e resistência <b>3</b>. O original dizia que a tora pedia machado de <b>ferro</b>, mas o
     * machado de 2014 cortava qualquer coisa de madeira depressa, fosse de que nível fosse — e a tora cai com a
     * mão. Fica assim. <b>Não arde</b>: o original nunca a registou no fogo, e a madeira das bruxas fica de pé
     * num incêndio.
     */
    public static final Block WITCHWOOD_LOG = register("witchwood_log", properties ->
            new net.minecraft.world.level.block.RotatedPillarBlock(properties
                    .mapColor(MapColor.WOOD)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASS)
                    .strength(3.0f, 3.0f)
                    .sound(BlockSoundSets.WOOD)));

    /**
     * As <b>folhas de madeira-de-bruxa</b>: o {@code WitchwoodLeaves}.
     *
     * <p>Não tomam a cor do bioma — o verde-azulado é delas. De vez em quando largam uma folha que cai a
     * rodopiar. Partidas sem tesoura, dão uma muda <b>uma vez em trezentas</b> e nunca um pau.
     */
    public static final Block WITCHWOOD_LEAVES = register("witchwood_leaves", properties ->
            new net.thaumcraft.arcana.machine.WitchwoodLeavesBlock(properties
                    .mapColor(MapColor.PLANT)
                    .strength(0.2f)
                    .randomTicks()
                    .sound(BlockSoundSets.GRASS)
                    .noOcclusion()
                    .isValidSpawn(net.minecraft.world.level.block.Blocks::ocelotOrParrot)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p, caixa) -> false)
                    .pushReaction(PushReaction.POPPED)
                    .isRedstoneConductor((s, l, p) -> false)));

    /**
     * As <b>tábuas de madeira-de-bruxa</b>: o {@code WitchwoodPlanks}.
     *
     * <p>Dureza e resistência <b>2</b>, e <b>som de pedra</b>: as tábuas, a laje e a escada do original nunca
     * diziam que eram madeira, e o jogo de 2014 dava-lhes o som que um bloco tinha por omissão. Não ardem.
     */
    public static final Block WITCHWOOD_PLANKS = register("witchwood_planks", properties ->
            new Block(witchwoodProperties(properties)));

    /** A <b>laje</b>: a dupla, partida, dá <b>uma</b> laje só — o {@code getDrops} do original esquece a outra. */
    public static final Block WITCHWOOD_SLAB = register("witchwood_slab", properties ->
            new net.minecraft.world.level.block.SlabBlock(witchwoodProperties(properties)));

    public static final Block WITCHWOOD_STAIRS = register("witchwood_stairs", properties ->
            new net.minecraft.world.level.block.StairBlock(WITCHWOOD_PLANKS.defaultBlockState(),
                    witchwoodProperties(properties)));

    /**
     * A <b>muda de madeira-de-bruxa</b>: o {@code WitchwoodSapling}. Só cresce com <b>Etherium Líquido</b> por
     * baixo, à volta do pé, e não aceita farinha de osso.
     */
    public static final Block WITCHWOOD_SAPLING = register("witchwood_sapling", properties ->
            new net.thaumcraft.arcana.machine.WitchwoodSaplingBlock(properties
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(BlockSoundSets.GRASS)
                    .pushReaction(PushReaction.POPPED)));

    // ---------------------------------------------------------------- as outras flores

    /** O <b>Aum</b>: a flor que nasce à volta da madeira-de-bruxa grande, e só aí. */
    public static final Block AUM = register("aum", properties ->
            new net.thaumcraft.arcana.machine.ArcanaFlowerBlock(flowerProperties(properties, MapColor.COLOR_PURPLE)));

    /** A <b>Wakebloom</b>: o nenúfar que floresce, e só cresce em água parada. */
    public static final Block WAKEBLOOM = register("wakebloom", properties ->
            new net.thaumcraft.arcana.machine.WakebloomBlock(flowerProperties(properties, MapColor.COLOR_PINK)));

    /** A <b>Raiz de Tarma</b>: cresce na pedra das grutas, longe do céu. */
    public static final Block TARMA_ROOT = register("tarma_root", properties ->
            new net.thaumcraft.arcana.machine.TarmaRootBlock(flowerProperties(properties, MapColor.COLOR_LIGHT_GRAY)));

    // ---------------------------------------------------------------- o Etherium Líquido e o Refinador

    /**
     * O <b>Etherium Líquido</b> no chão: frio, azul e com <b>luz nove</b>. Corre devagar — uma vez em cada
     * quinze batidas — e não forma fontes novas: o que se tira de uma poça não volta.
     */
    public static final Block LIQUID_ETHERIUM = register("liquid_etherium", properties ->
            new net.thaumcraft.fluid.ThaumFluid.LiquidBlock(ArcanaFluids.LIQUID_ETHERIUM, properties
                    .mapColor(MapColor.ICE)
                    .replaceable()
                    .noCollision()
                    .strength(100.0f)
                    .pushReaction(PushReaction.POPPED)
                    .noLootTable()
                    .liquid()
                    .lightLevel(estado -> 9)
                    .sound(net.thaumcraft.registry.TCSoundSets.SILENT)));

    /** O <b>Refinador de Essência</b>: a caixa de madeira que faz as essências. Dureza 2 e som de pedra. */
    public static final Block ESSENCE_REFINER = register("essence_refiner", properties ->
            new net.thaumcraft.arcana.machine.EssenceRefinerBlock(properties
                    .mapColor(MapColor.WOOD)
                    .strength(2.0f, 2.0f)
                    .sound(BlockSoundSets.STONE)));

    public static final BlockEntityType<net.thaumcraft.arcana.machine.EssenceRefinerBlockEntity> ESSENCE_REFINER_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("essence_refiner"),
                    new BlockEntityType<>(net.thaumcraft.arcana.machine.EssenceRefinerBlockEntity::new,
                            Set.of(ESSENCE_REFINER)));

    // ---------------------------------------------------------------- os Flickers

    /**
     * A <b>barreira dos Flickers</b>: o {@code BlockInvisibleUtility}. Não se vê, não se pega, ninguém a quebra
     * com a mão. É a cerca da Contenção e da Interdição, e a luz do operador da Luz.
     */
    public static final Block FLICKER_WARD = register("flicker_ward", properties ->
            new net.thaumcraft.arcana.flicker.FlickerWardBlock(properties
                    .mapColor(MapColor.NONE)
                    .strength(-1.0f, 3600000.0f)
                    .noLootTable()
                    .noOcclusion()
                    .replaceable()
                    .pushReaction(PushReaction.POPPED)
                    .isValidSpawn((feitio, mundo, onde, tipo) -> false)
                    .lightLevel(feitio -> feitio.getValue(net.thaumcraft.arcana.flicker.FlickerWardBlock.KIND)
                            == net.thaumcraft.arcana.flicker.FlickerWardBlock.Kind.LIGHT ? 15 : 0)
                    .sound(net.thaumcraft.registry.TCSoundSets.SILENT)));

    /** O <b>Habitat de Flicker</b>: dureza 2, som de vidro, e mais nada. */
    public static final Block FLICKER_HABITAT = register("flicker_habitat", properties ->
            new net.thaumcraft.arcana.flicker.FlickerHabitatBlock(properties
                    .mapColor(MapColor.METAL)
                    .strength(2.0f, 2.0f)
                    .noOcclusion()
                    .sound(BlockSoundSets.GLASS)));

    public static final BlockEntityType<net.thaumcraft.arcana.flicker.FlickerHabitatBlockEntity> FLICKER_HABITAT_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("flicker_habitat"),
                    new BlockEntityType<>(net.thaumcraft.arcana.flicker.FlickerHabitatBlockEntity::new,
                            Set.of(FLICKER_HABITAT)));

    /** A <b>Isca de Flicker</b>: dureza 2, som de pedra. */
    public static final Block FLICKER_LURE = register("flicker_lure", properties ->
            new net.thaumcraft.arcana.flicker.FlickerLureBlock(properties
                    .mapColor(MapColor.STONE)
                    .strength(2.0f, 2.0f)
                    .sound(BlockSoundSets.STONE)));

    public static final BlockEntityType<net.thaumcraft.arcana.flicker.FlickerLureBlockEntity> FLICKER_LURE_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("flicker_lure"),
                    new BlockEntityType<>(net.thaumcraft.arcana.flicker.FlickerLureBlockEntity::new, Set.of(FLICKER_LURE)));

    /** Os nove <b>Cristais Marcadores</b>, na ordem dos metadados do original. Dureza 1, som de vidro. */
    public static final Map<net.thaumcraft.arcana.flicker.CrystalMarkerType, Block> CRYSTAL_MARKERS =
            new java.util.EnumMap<>(net.thaumcraft.arcana.flicker.CrystalMarkerType.class);

    static {
        for (net.thaumcraft.arcana.flicker.CrystalMarkerType qual : net.thaumcraft.arcana.flicker.CrystalMarkerType.values()) {
            CRYSTAL_MARKERS.put(qual, register("crystal_marker_" + qual.name, properties ->
                    new net.thaumcraft.arcana.flicker.CrystalMarkerBlock(properties
                            .mapColor(MapColor.QUARTZ)
                            .strength(1.0f, 1.0f)
                            .noOcclusion()
                            .noCollision()
                            .lightLevel(feitio -> qual.light())
                            .sound(BlockSoundSets.GLASS), qual)));
        }
    }

    public static final BlockEntityType<net.thaumcraft.arcana.flicker.CrystalMarkerBlockEntity> CRYSTAL_MARKER_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Thaumcraft.id("crystal_marker"),
                    new BlockEntityType<>(net.thaumcraft.arcana.flicker.CrystalMarkerBlockEntity::new,
                            Set.copyOf(CRYSTAL_MARKERS.values())));

    // ---------------------------------------------------------------- os Rituais

    /**
     * A <b>Vela de Proteção colocada</b>: madeira, dureza 1, luz catorze. Não tem item próprio — quem a põe
     * e quem cai dela quando se quebra é a {@link ArcanaItems#WARDING_CANDLE}.
     */
    public static final Block WARDING_CANDLE = register("warding_candle", properties ->
            new net.thaumcraft.arcana.machine.WardingCandleBlock(properties
                    .mapColor(MapColor.WOOD)
                    .strength(1.0f, 1.0f)
                    .lightLevel(feitio -> 14)
                    .noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .sound(BlockSoundSets.WOOD)));

    /**
     * A <b>Luz de Mago</b>: o {@code BlockMageLight}. Luz quinze, sem corpo, quebra num toque e não deixa
     * nada cair. Não se vê; quem a mostra são as faíscas da cor dela.
     */
    public static final Block MAGE_LIGHT = register("mage_light", properties ->
            new net.thaumcraft.arcana.utility.MageLightBlock(properties
                    .mapColor(MapColor.NONE)
                    .noCollision()
                    .noOcclusion()
                    .instabreak()
                    .noLootTable()
                    .lightLevel(feitio -> 15)
                    .pushReaction(PushReaction.POPPED)
                    .isValidSpawn((feitio, mundo, onde, tipo) -> false)));

    /** As três <b>incrustações</b> (fatia 19): dureza 1, sem corpo, e soltam-se se o chão lhes faltar, como trilho. */
    public static final Block REDSTONE_INLAY = inlay("redstone_inlay", net.thaumcraft.arcana.boss.InlayBlock.Kind.REDSTONE, MapColor.FIRE);
    public static final Block IRON_INLAY = inlay("iron_inlay", net.thaumcraft.arcana.boss.InlayBlock.Kind.IRON, MapColor.METAL);
    public static final Block GOLD_INLAY = inlay("gold_inlay", net.thaumcraft.arcana.boss.InlayBlock.Kind.GOLD, MapColor.GOLD);

    private static Block inlay(String nome, net.thaumcraft.arcana.boss.InlayBlock.Kind tipo, MapColor cor) {
        return register(nome, properties -> new net.thaumcraft.arcana.boss.InlayBlock(tipo, properties
                .mapColor(cor).noCollision().strength(1.0f).sound(BlockSoundSets.METAL)));
    }

    /**
     * Os <b>cinco minérios</b> do ramo: o {@code BlockAMOre} da 1.4.0.009, que eram cinco metadados de um
     * bloco só.
     *
     * <p>Dureza <b>3</b>, resistência <b>3</b>, picareta de <b>ferro</b> — o {@code getHarvestLevel} do
     * original devolve 2 para todos, sem olhar para o metadado.
     *
     * <p><b>Nenhum deles dá experiência.</b> O {@code BlockOre} de 2014 só dava a quem estivesse na lista
     * dele — carvão, diamante, lápis, esmeralda, quartzo —, e um minério de outro mod não estava. Quem
     * quebra um destes vê o que o original mostrava: nada de bolinhas verdes.
     */
    public static final Map<String, Block> ORES = new LinkedHashMap<>();

    /**
     * Os <b>cinco blocos de guardar</b>, que no original eram os metadados 5 a 9 do mesmo bloco.
     *
     * <p>Nove pedras fazem um bloco e um bloco desfaz-se em nove, como todo bloco de guardar do jogo.
     */
    public static final Map<String, Block> MATERIAL_BLOCKS = new LinkedHashMap<>();

    static {
        // a ordem é a dos metadados do original: vinteum, quimerita, topázio azul, pedra-da-lua, pedra-do-sol
        for (String qual : new String[]{"vinteum", "chimerite", "blue_topaz", "moonstone", "sunstone"}) {
            ORES.put(qual, register(qual + "_ore", properties -> new Block(properties
                    .mapColor(MapColor.STONE)
                    .strength(3.0f, 3.0f)
                    .requiresCorrectToolForDrops()
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE))));
            MATERIAL_BLOCKS.put(qual, register(qual + "_block", properties -> new Block(properties
                    .mapColor(MapColor.STONE)
                    .strength(3.0f, 3.0f)
                    .requiresCorrectToolForDrops()
                    .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE))));
        }
    }

    private ArcanaBlocks() {
    }

    /** As tábuas, a laje e a escada do original: dureza 2, resistência 2, som de pedra, e não ardem. */
    private static BlockBehaviour.Properties witchwoodProperties(BlockBehaviour.Properties properties) {
        return properties.mapColor(MapColor.WOOD)
                .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASS)
                .strength(2.0f, 2.0f)
                .sound(BlockSoundSets.STONE);
    }

    /** O {@code AMFlower}: sem corpo, parte-se com a mão, e solta-se se o chão lhe faltar. */
    private static BlockBehaviour.Properties flowerProperties(BlockBehaviour.Properties properties, MapColor cor) {
        return properties.mapColor(cor)
                .noCollision()
                .noOcclusion()
                .instabreak()
                .pushReaction(PushReaction.POPPED)
                .sound(BlockSoundSets.GRASS);
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
        Identifier id = Thaumcraft.id(name);
        Block block = factory.apply(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id)));
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    /** Sem uso fora do porte: obriga a classe a ser carregada, e com ela os blocos a se registrarem. */
    public static void init() {
    }
}
