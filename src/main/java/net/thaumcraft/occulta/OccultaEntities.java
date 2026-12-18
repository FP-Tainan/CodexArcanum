package net.thaumcraft.occulta;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.thaumcraft.Thaumcraft;

/**
 * Os bichos do Ars Occulta.
 *
 * <p>Nenhum deles nasce do mundo: a mandrágora sai de uma raiz arrancada fora de hora, a de mina sai de um bulbo
 * largado no chão, e o Ent sai de uma tora do ofício quebrada. É assim no original, e é o que os põe no caminho
 * de quem mexe com o ofício sem cuidado.
 */
public final class OccultaEntities {
    /** A Mandrágora que anda e grita. */
    public static final EntityType<MandrakeEntity> MANDRAKE = register("mandrake",
            FabricEntityType.Builder.createMob(MandrakeEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(MandrakeEntity::attributes))
                    .sized(0.6f, 0.9f).eyeHeight(0.8f).clientTrackingRange(8));

    /** A Mandrágora-de-Mina, que estoura. */
    public static final EntityType<MinedrakeEntity> MINEDRAKE = register("minedrake",
            FabricEntityType.Builder.createMob(MinedrakeEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(MinedrakeEntity::attributes))
                    .sized(0.6f, 0.8f).eyeHeight(0.7f).clientTrackingRange(8));

    /** E o Ent, que é a árvore de pé. */
    public static final EntityType<EntEntity> ENT = register("ent",
            FabricEntityType.Builder.createMob(EntEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(EntEntity::attributes))
                    .sized(1.2f, 3.0f).eyeHeight(2.7f).clientTrackingRange(10));

    /**
     * O frasco de cozimento atirado.
     *
     * <p>Não é bicho: é o {@code EntityBrew}, que voa como uma poção de arremesso e arrebenta onde bate.
     */
    public static final EntityType<net.thaumcraft.occulta.brew.BrewProjectile> BREW = register("brew",
            EntityType.Builder.<net.thaumcraft.occulta.brew.BrewProjectile>of(
                            net.thaumcraft.occulta.brew.BrewProjectile::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    /**
     * A <b>bola de feitiço</b>, que é a mesma para todos os símbolos que atiram alguma coisa.
     *
     * <p>Não é bicho: é o {@code EntitySpellEffect}, que voa com aceleração própria e some onde bate.
     */
    public static final EntityType<net.thaumcraft.occulta.symbol.SpellEffectEntity> SPELL_EFFECT =
            register("witch_spell", EntityType.Builder
                    .<net.thaumcraft.occulta.symbol.SpellEffectEntity>of(
                            net.thaumcraft.occulta.symbol.SpellEffectEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f).clientTrackingRange(4).updateInterval(10));

    /** A cara que aparece no vidro de um espelho a quem lhe pergunta. */
    public static final EntityType<net.thaumcraft.occulta.mirror.MirrorFaceEntity> MIRROR_FACE =
            register("mirror_face", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.mirror.MirrorFaceEntity::new, MobCategory.MISC,
                            mob -> mob.defaultAttributes(net.thaumcraft.occulta.mirror.MirrorFaceEntity::attributes))
                    .sized(0.5f, 0.5f).eyeHeight(0.25f).clientTrackingRange(8).fireImmune());

    /** E o Reflexo, o demônio que guarda a cela de um espelho. */
    public static final EntityType<net.thaumcraft.occulta.mirror.ReflectionEntity> REFLECTION =
            register("reflection", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.mirror.ReflectionEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.occulta.mirror.ReflectionEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).fireImmune());

    /** O frasco do Caldeirão de Pote atirado. */
    public static final EntityType<net.thaumcraft.occulta.kettle.KettleBrewProjectile> KETTLE_BREW =
            register("kettle_brew", EntityType.Builder
                    .<net.thaumcraft.occulta.kettle.KettleBrewProjectile>of(
                            net.thaumcraft.occulta.kettle.KettleBrewProjectile::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    /**
     * O <b>Mog</b>, o arqueiro dos dois deuses goblins.
     *
     * <p>Oito décimos por um e oito, como no original, e <b>não pega fogo</b>.
     */
    public static final EntityType<net.thaumcraft.occulta.goblin.MogEntity> MOG =
            register("mog", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.goblin.MogEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.occulta.goblin.MogEntity::attributes))
                    .sized(0.8f, 1.8f).eyeHeight(1.62f).clientTrackingRange(16).fireImmune());

    /** E o <b>Gulg</b>, o murro. */
    public static final EntityType<net.thaumcraft.occulta.goblin.GulgEntity> GULG =
            register("gulg", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.goblin.GulgEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.occulta.goblin.GulgEntity::attributes))
                    .sized(0.8f, 1.8f).eyeHeight(1.62f).clientTrackingRange(16).fireImmune());

    /** A Rocha que a Infusão do Mundo arranca de uma parede e atira. */
    public static final EntityType<net.thaumcraft.occulta.infusion.RockEntity> ROCK =
            register("rock", EntityType.Builder
                    .<net.thaumcraft.occulta.infusion.RockEntity>of(
                            net.thaumcraft.occulta.infusion.RockEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    /** O corpo que fica deitado enquanto o espírito anda. */
    public static final EntityType<net.thaumcraft.occulta.spirit.CorpseEntity> CORPSE =
            register("corpse", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.spirit.CorpseEntity::new, MobCategory.MISC,
                            mob -> mob.defaultAttributes(net.thaumcraft.occulta.spirit.CorpseEntity::attributes))
                    .sized(0.6f, 0.6f).eyeHeight(0.4f).clientTrackingRange(10));

    /** E o Pesadelo, que mora do outro lado quando a noite corre mal. */
    public static final EntityType<net.thaumcraft.occulta.spirit.NightmareEntity> NIGHTMARE =
            register("nightmare", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.spirit.NightmareEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(net.thaumcraft.occulta.spirit.NightmareEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10));

    /**
     * A <b>Bruxa do Coven</b>: com quem se negocia para ter coven.
     *
     * <p>Trinta de vida, atira poções como a bruxa do jogo e não ataca quem não a ataca.
     */
    public static final EntityType<net.thaumcraft.occulta.coven.CovenWitchEntity> COVEN_WITCH =
            register("coven_witch", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.coven.CovenWitchEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.coven.CovenWitchEntity::attributes))
                    .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(8));

    /** O <b>Sapo</b>: o familiar do cozimento. */
    public static final EntityType<net.thaumcraft.occulta.familiar.ToadEntity> TOAD =
            register("toad", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.familiar.ToadEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.familiar.ToadEntity::attributes))
                    .sized(0.8f, 0.8f).eyeHeight(0.6f).clientTrackingRange(8));

    /**
     * A <b>Marca Negra</b>: a caveira de quatro blocos que o Morsmordre deixa no céu.
     *
     * <p>Ela é do tamanho de dois blocos para esbarrar, e o dobro disso para se ver — o desenho é ampliado
     * ao dobro, como no original.
     */
    public static final EntityType<net.thaumcraft.occulta.symbol.DarkMarkEntity> DARK_MARK =
            register("dark_mark", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.symbol.DarkMarkEntity::new, MobCategory.MISC,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.symbol.DarkMarkEntity::attributes))
                    .sized(2.0f, 2.0f).eyeHeight(1.0f).fireImmune().clientTrackingRange(16));

    /** E a <b>Coruja</b>: a da vassoura, que ainda não tem vassoura. */
    public static final EntityType<net.thaumcraft.occulta.familiar.OwlEntity> OWL =
            register("owl", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.familiar.OwlEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.familiar.OwlEntity::attributes))
                    .sized(0.6f, 0.8f).eyeHeight(0.6f).clientTrackingRange(8));

    /**
     * O <b>Familiar Espectral</b>: o porco azul que acha minério.
     *
     * <p>Oitenta por oitenta, que são os números do {@code setSize} do original — um porco quadrado, mais
     * baixo e mais largo do que o do jogo.
     */
    public static final EntityType<net.thaumcraft.occulta.familiar.SpectralFamiliarEntity>
            SPECTRAL_FAMILIAR = register("spectral_familiar", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.familiar.SpectralFamiliarEntity::new,
                            MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.familiar.SpectralFamiliarEntity::attributes))
                    .sized(0.8f, 0.8f).eyeHeight(0.6f).clientTrackingRange(8));

    /**
     * O <b>Macaco de Asas</b>: o táxi do ramo.
     *
     * <p>Sessenta por oitenta, que são os números do original — e são os de um bicho que cabe no colo de
     * quem o doma.
     */
    public static final EntityType<net.thaumcraft.occulta.familiar.WingedMonkeyEntity> WINGED_MONKEY =
            register("winged_monkey", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.familiar.WingedMonkeyEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.familiar.WingedMonkeyEntity::attributes))
                    .sized(0.6f, 0.8f).eyeHeight(0.6f).clientTrackingRange(8));

    private OccultaEntities() {
    }

    /**
     * A vassoura posta no chão: o {@code EntityBroom}.
     *
     * <p>Um metro e vinte de comprido por meio de alto, que são os números do original, e nada de bicho: ela
     * não nasce, não respira e não briga — é uma coisa do mod que voa.
     */
    public static final EntityType<net.thaumcraft.occulta.broom.BroomEntity> BROOM = register("broom",
            EntityType.Builder.<net.thaumcraft.occulta.broom.BroomEntity>of(
                            net.thaumcraft.occulta.broom.BroomEntity::new, MobCategory.MISC)
                    .sized(1.2f, 0.5f).clientTrackingRange(10));

    /**
     * As três <b>visões</b> da Loucura: um creeper, uma aranha e um zumbi que não existem.
     *
     * <p>Cada uma tem o tamanho do bicho que finge ser, porque é pelo tamanho que se acredita nela.
     */
    public static final EntityType<net.thaumcraft.occulta.curse.IllusionEntity> ILLUSION_CREEPER =
            register("illusion_creeper", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.curse.IllusionEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.curse.IllusionEntity::attributes))
                    .sized(0.6f, 1.7f).eyeHeight(1.45f).clientTrackingRange(8));

    public static final EntityType<net.thaumcraft.occulta.curse.IllusionEntity.Spider> ILLUSION_SPIDER =
            register("illusion_spider", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.curse.IllusionEntity.Spider::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.curse.IllusionEntity::attributes))
                    .sized(1.4f, 0.9f).eyeHeight(0.65f).clientTrackingRange(8));

    public static final EntityType<net.thaumcraft.occulta.curse.IllusionEntity.Zombie> ILLUSION_ZOMBIE =
            register("illusion_zombie", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.curse.IllusionEntity.Zombie::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.curse.IllusionEntity::attributes))
                    .sized(0.6f, 1.95f).eyeHeight(1.74f).clientTrackingRange(8));

    /**
     * O <b>Lobisomem</b>, que é um aldeão que virou — e que volta a ser aldeão quando a lua passar.
     */
    public static final EntityType<net.thaumcraft.occulta.wolf.WolfmanEntity> WOLFMAN =
            register("wolfman", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.wolf.WolfmanEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.wolf.WolfmanEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /**
     * O <b>Caçador Cornudo</b>, que vem quando se sopra o Chifre da Caça.
     *
     * <p>Um bloco e meio de largura por <b>três e um quinto de altura</b>: ele não passa por uma porta, e é
     * de propósito.
     */
    public static final EntityType<net.thaumcraft.occulta.wolf.HornedHuntsmanEntity> HORNED_HUNTSMAN =
            register("horned_huntsman", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.wolf.HornedHuntsmanEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.wolf.HornedHuntsmanEntity::attributes))
                    .fireImmune()
                    .sized(1.4f, 3.2f).eyeHeight(2.9f).clientTrackingRange(16));

    /** <b>Elle</b>, que o rito chama e que procura lava até virar Lilith. */
    public static final EntityType<net.thaumcraft.occulta.vampire.FollowerEntity> FOLLOWER =
            register("follower", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.vampire.FollowerEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.vampire.FollowerEntity::attributes))
                    .fireImmune()
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10));

    /** E <b>Lilith</b>, que não se pode matar. */
    public static final EntityType<net.thaumcraft.occulta.vampire.LilithEntity> LILITH =
            register("lilith", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.vampire.LilithEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.vampire.LilithEntity::attributes))
                    .fireImmune()
                    .sized(0.8f, 2.5f).eyeHeight(2.25f).clientTrackingRange(16));

    /**
     * <b>O morcego do enxame</b>, que vai ao que o dono está olhando e morre no primeiro que apanhar.
     *
     * <p>Não se gera no mundo: só o Supremo do Enxame o chama, quinze de cada vez.
     */
    public static final EntityType<net.thaumcraft.occulta.vampire.AttackBatEntity> ATTACK_BAT =
            register("attack_bat", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.vampire.AttackBatEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.minecraft.world.entity.ambient.Bat::createAttributes))
                    .sized(0.5f, 0.9f).eyeHeight(0.45f).clientTrackingRange(5));

    /**
     * A <b>Granada Solar</b> no ar: o {@code EntityGrenade} no modo zero.
     *
     * <p>Ela não é bicho — voa como uma bola de neve, para onde bate, e fica ali um minuto a alumiar.
     */
    /** A <b>Granada de Duplicação</b> em voo, que é a irmã simples da Solar. */
    public static final EntityType<net.thaumcraft.occulta.DupGrenadeEntity> DUP_GRENADE =
            register("dup_grenade", net.minecraft.world.entity.EntityType.Builder
                    .<net.thaumcraft.occulta.DupGrenadeEntity>of(
                            net.thaumcraft.occulta.DupGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    /**
     * Uma <b>gota de cozimento</b> a cair do céu: a chuva do rito de poça.
     *
     * <p>Um quarto de bloco, e vive o que leva a cair cem casas. Elas nascem às dezenas por batida, e por
     * isso vão com o passo de rede mais largo que há.
     */
    public static final EntityType<net.thaumcraft.occulta.brew.BrewDropletEntity> BREW_DROPLET =
            register("brew_droplet", net.minecraft.world.entity.EntityType.Builder
                    .<net.thaumcraft.occulta.brew.BrewDropletEntity>of(
                            net.thaumcraft.occulta.brew.BrewDropletEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(20));

    /** E o <b>Sósia</b> que ela larga: a Seguidora do tipo cinco do original. */
    public static final EntityType<net.thaumcraft.occulta.DecoyEntity> DECOY =
            register("decoy", net.minecraft.world.entity.EntityType.Builder
                    .<net.thaumcraft.occulta.DecoyEntity>of(
                            net.thaumcraft.occulta.DecoyEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.8f).clientTrackingRange(8));

    public static final EntityType<net.thaumcraft.occulta.vampire.SunGrenadeEntity> SUN_GRENADE =
            register("sun_grenade", net.minecraft.world.entity.EntityType.Builder
                    .<net.thaumcraft.occulta.vampire.SunGrenadeEntity>of(
                            net.thaumcraft.occulta.vampire.SunGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10));

    /**
     * O <b>Demônio</b>, que não é um monstro: é um mercador.
     *
     * <p>Cem de vida, imune ao fogo, com teto de quinze de dano por pancada — e uma lista de trocas em que
     * se compra o Coração dele.
     */
    public static final EntityType<net.thaumcraft.occulta.demon.DemonEntity> DEMON =
            register("demon", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.demon.DemonEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.demon.DemonEntity::attributes))
                    .fireImmune()
                    .sized(1.0f, 2.9f).eyeHeight(2.6f).clientTrackingRange(16));

    /** O feitiço que ela atira. */
    public static final EntityType<net.thaumcraft.occulta.vampire.LilithSpellEntity> LILITH_SPELL =
            register("lilith_spell", net.minecraft.world.entity.EntityType.Builder
                    .<net.thaumcraft.occulta.vampire.LilithSpellEntity>of(
                            net.thaumcraft.occulta.vampire.LilithSpellEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(10));

    /** E o <b>aldeão que vira</b>, que por fora não se distingue de um aldeão qualquer. */
    public static final EntityType<net.thaumcraft.occulta.wolf.WereVillagerEntity> WERE_VILLAGER =
            register("were_villager", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.wolf.WereVillagerEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.minecraft.world.entity.npc.villager.Villager::createAttributes))
                    .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10));

    /** O <b>Vampiro</b>, que tem casa, rotina e um plano. */
    public static final EntityType<net.thaumcraft.occulta.vampire.VampireEntity> VAMPIRE =
            register("vampire", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.vampire.VampireEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.vampire.VampireEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /** A <b>Baba Yaga</b>, que não se deixa alcançar. */
    public static final EntityType<net.thaumcraft.occulta.baba.BabaYagaEntity> BABA_YAGA =
            register("baba_yaga", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.baba.BabaYagaEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.baba.BabaYagaEntity::attributes))
                    .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(16));

    /**
     * O <b>goblin</b>: o {@code EntityGoblin} do original.
     *
     * <p>Mais baixo que um aldeão — um metro e meio — e é {@code CREATURE} e não {@code MONSTER}, porque ele
     * não é um monstro: é gente de outra espécie, que por acaso rouba.
     */
    public static final EntityType<net.thaumcraft.occulta.goblin.GoblinEntity> GOBLIN =
            register("goblin", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.goblin.GoblinEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.goblin.GoblinEntity::attributes))
                    .sized(0.6f, 1.5f).eyeHeight(1.35f).clientTrackingRange(8));

    /**
     * O <b>Caçador de Bruxas</b>: o {@code EntityWitchHunter} do original.
     *
     * <p>Ele <b>não nasce do mundo</b> — nasce de alguém ter feito magia negra. Por isso é
     * {@code MobCategory.MONSTER} para contar como monstro, mas quem o põe no mundo é o
     * {@link net.thaumcraft.occulta.hunter.WitchHunters}, e não o relógio de aparecimentos.
     */
    public static final EntityType<net.thaumcraft.occulta.hunter.WitchHunterEntity> WITCH_HUNTER =
            register("witch_hunter", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.hunter.WitchHunterEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.hunter.WitchHunterEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /**
     * O <b>virote</b>: o {@code EntityBolt} do original.
     *
     * <p>Mais pequeno que uma flecha, e por isso se vê de mais perto: o original o segue a sessenta e quatro
     * blocos, com atualização de vinte em vinte tiques, que é o que uma flecha tem.
     */
    public static final EntityType<net.thaumcraft.occulta.hunter.BoltEntity> BOLT = register("bolt",
            EntityType.Builder.<net.thaumcraft.occulta.hunter.BoltEntity>of(
                            net.thaumcraft.occulta.hunter.BoltEntity::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f).eyeHeight(0.0f).clientTrackingRange(4).updateInterval(20));

    /**
     * O <b>Espectro</b>, a <b>Banshee</b> e o <b>Poltergeist</b>: os três fantasmas do Braseiro.
     *
     * <p>Nenhum dos três tem tamanho próprio no original — ficam todos com o do {@code EntityMob}, que
     * é o de um jogador. E os três são {@code MONSTER} sem nascerem do mundo: quem os põe lá é a
     * fogueira, não o relógio de aparecimentos.
     */
    public static final EntityType<net.thaumcraft.occulta.ghost.SpectreEntity> SPECTRE =
            register("spectre", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.ghost.SpectreEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.ghost.SpectreEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /**
     * O <b>Treefyd</b>: a flor carnívora com pernas que aprende quem é de casa.
     *
     * <p>Dois terços de largura e um metro e oitenta de alto, como no original — um talo fino e alto.
     */
    public static final EntityType<net.thaumcraft.occulta.treefyd.TreefydEntity> TREEFYD =
            register("treefyd", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.treefyd.TreefydEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.treefyd.TreefydEntity::attributes))
                    .sized(0.4f, 1.8f).eyeHeight(1.6f).clientTrackingRange(8));

    /** A <b>Banshee</b>, que grita a seis blocos. */
    public static final EntityType<net.thaumcraft.occulta.ghost.BansheeEntity> BANSHEE =
            register("banshee", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.ghost.BansheeEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.ghost.BansheeEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /** E o <b>Poltergeist</b>, que não se vê: invisível por poção, e para sempre. */
    public static final EntityType<net.thaumcraft.occulta.ghost.PoltergeistEntity> POLTERGEIST =
            register("poltergeist", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.ghost.PoltergeistEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.ghost.PoltergeistEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8));

    /**
     * O <b>Espírito</b>: o {@code EntitySpirit} do original.
     *
     * <p>Um quarto de bloco de cada lado, e {@code AMBIENT} como lá — ele conta com os morcegos, não
     * com os bichos do campo, e some sozinho como eles.
     */
    public static final EntityType<net.thaumcraft.occulta.spirit.SpiritEntity> SPIRIT =
            register("spirit", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.spirit.SpiritEntity::new, MobCategory.AMBIENT,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.spirit.SpiritEntity::attributes))
                    .sized(0.25f, 0.25f).eyeHeight(0.125f).clientTrackingRange(8));

    /**
     * A <b>Morte</b>: o {@code EntityDeath} do original.
     *
     * <p>Do tamanho de uma pessoa, e com o alcance de rede largo que uma barra de chefe pede.
     */
    public static final EntityType<net.thaumcraft.occulta.death.DeathEntity> DEATH =
            register("death", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.death.DeathEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.death.DeathEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(16));

    /** E o <b>Cavalo da Morte</b>, o Binky: um cavalo que não dá experiência. */
    public static final EntityType<net.thaumcraft.occulta.death.DeathsHorseEntity> DEATHS_HORSE =
            register("deaths_horse", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.death.DeathsHorseEntity::new, MobCategory.CREATURE,
                            mob -> mob.defaultAttributes(
                                    net.minecraft.world.entity.animal.equine.AbstractHorse::createBaseHorseAttributes))
                    .sized(1.3964844f, 1.6f).clientTrackingRange(10));

    /**
     * O <b>Leonard</b>: o {@code EntityLeonard} do original, e o chefe do ramo.
     *
     * <p>Do tamanho de uma pessoa — seis décimos por um e oito —, e com um alcance de rede largo, que é o
     * que uma barra de chefe pede: quem a vê tem de o ver.
     */
    public static final EntityType<net.thaumcraft.occulta.leonard.LeonardEntity> LEONARD =
            register("leonard", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.leonard.LeonardEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.leonard.LeonardEntity::attributes))
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(16));

    /**
     * A <b>Alma Perdida</b>: o {@code EntityLostSoul} do original.
     *
     * <p>Do tamanho do Espírito de quem herda — um quarto de bloco —, e {@code MONSTER} porque ela caça
     * gente e porque o original nunca a põe a nascer sozinha: quem a traz é o <b>Leonard</b>.
     */
    public static final EntityType<net.thaumcraft.occulta.spirit.LostSoulEntity> LOST_SOUL =
            register("lost_soul", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.spirit.LostSoulEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.spirit.LostSoulEntity::attributes))
                    .sized(0.25f, 0.25f).eyeHeight(0.125f).clientTrackingRange(8));

    /**
     * O <b>Diabrete</b>: o {@code EntityImp} do original.
     *
     * <p>Pequeno e largo — quatro décimos por um e três —, e {@code MONSTER} porque é o que ele é
     * antes de alguém lhe comprar o contrato.
     */
    public static final EntityType<net.thaumcraft.occulta.imp.ImpEntity> IMP =
            register("imp", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.imp.ImpEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.imp.ImpEntity::attributes))
                    .sized(0.4f, 1.3f).eyeHeight(1.1f).clientTrackingRange(8));

    /**
     * O <b>Senhor do Tormento</b>: o chefe do Tormento, e o único bicho do mod que <b>foge da briga</b>
     * para a continuar noutro lugar.
     *
     * <p>Seis décimos por um e nove, como o Demônio, e {@code MONSTER}. Ele não nasce sozinho em lugar
     * nenhum: ou vem do Contrato do Tormento, ou já está à espera na sala do meio do labirinto.
     */
    public static final EntityType<net.thaumcraft.occulta.torment.LordOfTormentEntity> LORD_OF_TORMENT =
            register("lord_of_torment", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.torment.LordOfTormentEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.torment.LordOfTormentEntity::attributes))
                    .sized(0.6f, 1.9f).eyeHeight(1.6f).fireImmune().clientTrackingRange(10));

    /** E a <b>bola de fogo de alma</b> que ele atira. */
    public static final EntityType<net.thaumcraft.occulta.torment.SoulfireEntity> SOULFIRE =
            register("soulfire", EntityType.Builder
                    .<net.thaumcraft.occulta.torment.SoulfireEntity>of(
                            net.thaumcraft.occulta.torment.SoulfireEntity::new, MobCategory.MISC)
                    .sized(net.thaumcraft.occulta.torment.SoulfireEntity.LADO,
                            net.thaumcraft.occulta.torment.SoulfireEntity.LADO)
                    .clientTrackingRange(4).updateInterval(10));

    /** O <b>Piolho Parasita</b>: meio bloco de bicho que morde uma vez e passa a poção que traz dentro. */
    public static final EntityType<net.thaumcraft.occulta.louse.LouseEntity> LOUSE =
            register("louse", FabricEntityType.Builder.createMob(
                            net.thaumcraft.occulta.louse.LouseEntity::new, MobCategory.MONSTER,
                            mob -> mob.defaultAttributes(
                                    net.thaumcraft.occulta.louse.LouseEntity::attributes))
                    .sized(0.3f, 0.7f).eyeHeight(0.5f).clientTrackingRange(8));

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(
            String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Thaumcraft.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(BABA_YAGA, net.thaumcraft.occulta.baba.BabaYagaEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(VAMPIRE, net.thaumcraft.occulta.vampire.VampireEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(WOLFMAN, net.thaumcraft.occulta.wolf.WolfmanEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(HORNED_HUNTSMAN, net.thaumcraft.occulta.wolf.HornedHuntsmanEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(FOLLOWER, net.thaumcraft.occulta.vampire.FollowerEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(LILITH, net.thaumcraft.occulta.vampire.LilithEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(DEMON, net.thaumcraft.occulta.demon.DemonEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(ATTACK_BAT, net.minecraft.world.entity.ambient.Bat.createAttributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(WERE_VILLAGER, net.minecraft.world.entity.npc.villager.Villager.createAttributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(ILLUSION_CREEPER, net.thaumcraft.occulta.curse.IllusionEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(ILLUSION_SPIDER, net.thaumcraft.occulta.curse.IllusionEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(ILLUSION_ZOMBIE, net.thaumcraft.occulta.curse.IllusionEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(MANDRAKE, MandrakeEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(MINEDRAKE, MinedrakeEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(ENT, EntEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(MIRROR_FACE, net.thaumcraft.occulta.mirror.MirrorFaceEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(REFLECTION, net.thaumcraft.occulta.mirror.ReflectionEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(CORPSE, net.thaumcraft.occulta.spirit.CorpseEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(NIGHTMARE, net.thaumcraft.occulta.spirit.NightmareEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(COVEN_WITCH, net.thaumcraft.occulta.coven.CovenWitchEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(DECOY, net.thaumcraft.occulta.DecoyEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(TOAD, net.thaumcraft.occulta.familiar.ToadEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(OWL, net.thaumcraft.occulta.familiar.OwlEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(SPECTRAL_FAMILIAR,
                        net.thaumcraft.occulta.familiar.SpectralFamiliarEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(DARK_MARK, net.thaumcraft.occulta.symbol.DarkMarkEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(SPECTRE, net.thaumcraft.occulta.ghost.SpectreEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(BANSHEE, net.thaumcraft.occulta.ghost.BansheeEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(POLTERGEIST, net.thaumcraft.occulta.ghost.PoltergeistEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(SPIRIT, net.thaumcraft.occulta.spirit.SpiritEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(LOST_SOUL, net.thaumcraft.occulta.spirit.LostSoulEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(LEONARD, net.thaumcraft.occulta.leonard.LeonardEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(DEATH, net.thaumcraft.occulta.death.DeathEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(DEATHS_HORSE,
                        net.minecraft.world.entity.animal.equine.AbstractHorse.createBaseHorseAttributes());

        /*
         * <b>Onde o Espírito nasce.</b> O original põe-no nos nove tipos de bioma de terra do mundo de
         * cima, com peso um e de dois a cinco de cada vez — e depois <b>o recusa em todo lugar que não
         * seja o mundo dos sonhos</b>, numa linha do próprio bicho. São os dois lados da mesma conta, e
         * é por isso que a lista é larga: a tranca não está nela.
         *
         * <p>Aqui a lista é «o mundo de cima» inteiro, que inclui o mar — e o mar não o dá nunca, porque
         * ele pede grama ou areia por baixo.
         */
        net.fabricmc.fabric.api.biome.v1.BiomeModifications.addSpawn(
                net.fabricmc.fabric.api.biome.v1.BiomeSelectors.foundInOverworld(),
                MobCategory.AMBIENT, SPIRIT,
                net.thaumcraft.occulta.spirit.SpiritEntity.PESO,
                net.thaumcraft.occulta.spirit.SpiritEntity.DE_DOIS,
                net.thaumcraft.occulta.spirit.SpiritEntity.A_CINCO);
        net.minecraft.world.entity.SpawnPlacements.register(SPIRIT,
                net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.thaumcraft.occulta.spirit.SpiritEntity::podeNascer);

        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(IMP, net.thaumcraft.occulta.imp.ImpEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(LORD_OF_TORMENT,
                        net.thaumcraft.occulta.torment.LordOfTormentEntity.attributes());
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(LOUSE, net.thaumcraft.occulta.louse.LouseEntity.attributes());
        net.thaumcraft.occulta.coven.Coven.init();
        net.thaumcraft.occulta.familiar.FamiliarData.init();
    }
}
