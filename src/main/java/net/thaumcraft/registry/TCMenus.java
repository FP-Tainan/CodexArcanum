package net.thaumcraft.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.inventory.ArcaneWorkbenchMenu;

/** As telas de bloco do mod. */
public final class TCMenus {
    public static final MenuType<ArcaneWorkbenchMenu> ARCANE_WORKBENCH = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("arcane_workbench"),
            new MenuType<>(ArcaneWorkbenchMenu::new, FeatureFlags.VANILLA_SET));

    /** O Baú Maligno do Magia Naturalis, que abre pelo número da criatura. */
    public static final MenuType<net.thaumcraft.inventory.EvilTrunkMenu> EVIL_TRUNK = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("evil_trunk"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.EvilTrunkMenu::new,
                    net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    /** A Máquina de Costura do Ars Mortuorum. */
    public static final MenuType<net.thaumcraft.mortuorum.SewingMenu> SEWING =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("sewing"),
                    new MenuType<>(net.thaumcraft.mortuorum.SewingMenu::new, FeatureFlags.VANILLA_SET));

    /** O Altar de Invocação do Ars Mortuorum. */
    public static final MenuType<net.thaumcraft.mortuorum.SummoningAltarMenu> SUMMONING_ALTAR =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("summoning_altar"),
                    new MenuType<>(net.thaumcraft.mortuorum.SummoningAltarMenu::new, FeatureFlags.VANILLA_SET));

    /** O Forno das Bruxas do Ars Occulta. */
    public static final MenuType<net.thaumcraft.occulta.WitchesOvenMenu> WITCHES_OVEN =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("witches_oven"),
                    new MenuType<>(net.thaumcraft.occulta.WitchesOvenMenu::new, FeatureFlags.VANILLA_SET));

    /** A Destilaria do Ars Occulta. */
    /** A Roca do Ars Occulta. */
    public static final MenuType<net.thaumcraft.occulta.spinning.SpinningWheelMenu> SPINNING_WHEEL =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("spinning_wheel"),
                    new MenuType<>(net.thaumcraft.occulta.spinning.SpinningWheelMenu::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.occulta.DistilleryMenu> DISTILLERY =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("distillery"),
                    new MenuType<>(net.thaumcraft.occulta.DistilleryMenu::new, FeatureFlags.VANILLA_SET));

    /**
     * A <b>Urna do Leonard</b>, do Ars Occulta — a única tela do mod cujo número de casas não é fixo, e
     * por isso o tamanho dela viaja com a abertura.
     */
    public static final MenuType<net.thaumcraft.occulta.leonard.UrnMenu> LEONARDS_URN =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("leonards_urn"),
                    new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(
                            net.thaumcraft.occulta.leonard.UrnMenu::new,
                            net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    /** A <b>Bolsa de Cozimentos</b> do Ars Occulta: oito casas numa fila, na ordem da roda. */
    public static final MenuType<net.thaumcraft.occulta.brew.BrewBagMenu> BREW_BAG =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("brew_bag"),
                    new MenuType<>(net.thaumcraft.occulta.brew.BrewBagMenu::new, FeatureFlags.VANILLA_SET));

    /** O Óculus do Ars Arcana, onde se gastam os pontos de perícia. */
    public static final MenuType<net.thaumcraft.arcana.OcculusMenu> OCCULUS =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("occulus"),
                    new MenuType<>(net.thaumcraft.arcana.OcculusMenu::new, FeatureFlags.VANILLA_SET));

    /** A Mesa de Inscrição do Ars Arcana, onde se escrevem os feitiços. */
    public static final MenuType<net.thaumcraft.arcana.InscriptionMenu> INSCRIPTION_TABLE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("inscription_table"),
                    new MenuType<>(net.thaumcraft.arcana.InscriptionMenu::new, FeatureFlags.VANILLA_SET));

    /** A Mesa de Transcrição do Magia Naturalis. */
    public static final MenuType<net.thaumcraft.inventory.TranscribingTableMenu> TRANSCRIBING_TABLE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("transcribing_table"),
                    new MenuType<>(net.thaumcraft.inventory.TranscribingTableMenu::new, FeatureFlags.VANILLA_SET));

    /** O Baú Arcano do Magia Naturalis, que tem duas grades. */
    public static final MenuType<net.thaumcraft.inventory.ArcaneChestMenu> ARCANE_CHEST =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("arcane_chest"),
                    new MenuType<>(net.thaumcraft.inventory.ArcaneChestMenu::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.inventory.FocusPouchMenu> FOCUS_POUCH =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("focus_pouch"),
                    new MenuType<>(net.thaumcraft.inventory.FocusPouchMenu::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.inventory.HandMirrorMenu> HAND_MIRROR =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("hand_mirror"),
                    new MenuType<>(net.thaumcraft.inventory.HandMirrorMenu::new, FeatureFlags.VANILLA_SET));

    /** O taumatório: a tela abre sabendo de qual é. */
    public static final MenuType<net.thaumcraft.inventory.ThaumatoriumMenu> THAUMATORIUM = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("thaumatorium"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.ThaumatoriumMenu::new,
                    net.minecraft.core.BlockPos.STREAM_CODEC));

    public static final MenuType<net.thaumcraft.inventory.HoverHarnessMenu> HOVER_HARNESS =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("hover_harness"),
                    new MenuType<>(net.thaumcraft.inventory.HoverHarnessMenu::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.inventory.DeconstructionTableMenu> DECONSTRUCTION_TABLE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("deconstruction_table"),
                    new MenuType<>(net.thaumcraft.inventory.DeconstructionTableMenu::new, FeatureFlags.VANILLA_SET));

    /** O manipulador focal: a tela abre sabendo de qual é. */
    public static final MenuType<net.thaumcraft.inventory.FocalManipulatorMenu> FOCAL_MANIPULATOR = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("focal_manipulator"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.FocalManipulatorMenu::new,
                    net.minecraft.core.BlockPos.STREAM_CODEC));

    /** A broca arcana: a tela abre sabendo de qual é. */
    public static final MenuType<net.thaumcraft.inventory.ArcaneBoreMenu> ARCANE_BORE = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("arcane_bore"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.ArcaneBoreMenu::new,
                    net.minecraft.core.BlockPos.STREAM_CODEC));

    /** O spa arcano: a tela abre sabendo de qual é. */
    public static final MenuType<net.thaumcraft.inventory.ArcaneSpaMenu> ARCANE_SPA = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("arcane_spa"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.ArcaneSpaMenu::new,
                    net.minecraft.core.BlockPos.STREAM_CODEC));

    /** As casas do Reconstrutor Arcano. */
    public static final MenuType<net.thaumcraft.arcana.machine.ArcaneReconstructorMenu> ARCANE_RECONSTRUCTOR =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("arcane_reconstructor"),
                    new MenuType<>(net.thaumcraft.arcana.machine.ArcaneReconstructorMenu::new, FeatureFlags.VANILLA_SET));

    /** E as do Desconstrutor. */
    public static final MenuType<net.thaumcraft.arcana.machine.ArcaneDeconstructorMenu> ARCANE_DECONSTRUCTOR =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("arcane_deconstructor"),
                    new MenuType<>(net.thaumcraft.arcana.machine.ArcaneDeconstructorMenu::new, FeatureFlags.VANILLA_SET));

    /** As casas da Mesa de Imbuir. */
    public static final MenuType<net.thaumcraft.arcana.armor.ImbuementTableMenu> IMBUEMENT_TABLE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("imbuement_table"),
                    new MenuType<>(net.thaumcraft.arcana.armor.ImbuementTableMenu::new,
                            FeatureFlags.VANILLA_SET));

    /** A Pedra-Chave aberta na mão. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Stone> KEYSTONE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("keystone"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Stone::new, FeatureFlags.VANILLA_SET));

    /** A fechadura das portas, do alçapão e do receptáculo. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Lock> KEYSTONE_LOCK =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("keystone_lock"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Lock::new, FeatureFlags.VANILLA_SET));

    /** O Baú de Pedra-Chave. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Chest> KEYSTONE_CHEST =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("keystone_chest"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Chest::new, FeatureFlags.VANILLA_SET));

    /** A Barreira Astral. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Barrier> ASTRAL_BARRIER =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("astral_barrier"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Barrier::new, FeatureFlags.VANILLA_SET));

    /** A Pedra-Vidente. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Seer> SEER_STONE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("arcane_seer_stone"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Seer::new, FeatureFlags.VANILLA_SET));

    /** O Invocador. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Summoner> SUMMONER =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("summoner"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Summoner::new, FeatureFlags.VANILLA_SET));

    /** O Gerador Inerte. */
    public static final MenuType<net.thaumcraft.arcana.machine.InertSpawnerMenu> INERT_SPAWNER =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("inert_spawner"),
                    new MenuType<>(net.thaumcraft.arcana.machine.InertSpawnerMenu::new, FeatureFlags.VANILLA_SET));

    /** A Porta Selada por Feitiço. */
    public static final MenuType<net.thaumcraft.arcana.keystone.KeystoneMenus.Sealed> SPELL_SEALED_DOOR =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("spell_sealed_door"),
                    new MenuType<>(net.thaumcraft.arcana.keystone.KeystoneMenus.Sealed::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.arcana.utility.ArcanaBagMenu.Runes> RUNE_BAG =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("rune_bag"),
                    new MenuType<>(net.thaumcraft.arcana.utility.ArcanaBagMenu.Runes::new, FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.arcana.utility.ArcanaBagMenu.Essences> ESSENCE_BAG =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("essence_bag"),
                    new MenuType<>(net.thaumcraft.arcana.utility.ArcanaBagMenu.Essences::new, FeatureFlags.VANILLA_SET));

    /** A Bancada do Mago: a tela abre sabendo de qual é, para ler a memória e a melhoria. */
    public static final MenuType<net.thaumcraft.arcana.utility.MagiciansWorkbenchMenu> MAGICIANS_WORKBENCH = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("magicians_workbench"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.arcana.utility.MagiciansWorkbenchMenu::new,
                    net.thaumcraft.arcana.utility.MagiciansWorkbenchBlockEntity.Opening.STREAM_CODEC));

    /** As casas do Calefator. */
    public static final MenuType<net.thaumcraft.arcana.machine.CalefactorMenu> CALEFACTOR =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("calefactor"),
                    new MenuType<>(net.thaumcraft.arcana.machine.CalefactorMenu::new,
                            FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.arcana.machine.EssenceRefinerMenu> ESSENCE_REFINER =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("essence_refiner"),
                    new MenuType<>(net.thaumcraft.arcana.machine.EssenceRefinerMenu::new,
                            FeatureFlags.VANILLA_SET));

    /** A casa do combustível do Obelisco. */
    public static final MenuType<net.thaumcraft.arcana.machine.ObeliskMenu> OBELISK =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("obelisk"),
                    new MenuType<>(net.thaumcraft.arcana.machine.ObeliskMenu::new,
                            FeatureFlags.VANILLA_SET));

    public static final MenuType<net.thaumcraft.inventory.AlchemicalFurnaceMenu> ALCHEMICAL_FURNACE =
            Registry.register(BuiltInRegistries.MENU, Thaumcraft.id("alchemical_furnace"),
                    new MenuType<>(net.thaumcraft.inventory.AlchemicalFurnaceMenu::new,
                            FeatureFlags.VANILLA_SET));

    /** A mesa de pesquisa: a tela abre sabendo de qual mesa é, para ler a nota e o bônus dela. */
    public static final MenuType<net.thaumcraft.inventory.ResearchTableMenu> RESEARCH_TABLE = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("research_table"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.ResearchTableMenu::new,
                    net.minecraft.core.BlockPos.STREAM_CODEC));

    /** A troca com o pech: a tela abre sabendo de qual pech é. */
    public static final MenuType<net.thaumcraft.inventory.PechMenu> PECH = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("pech"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.PechMenu::new,
                    net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    /** A tela do baú itinerante. */
    public static final MenuType<net.thaumcraft.inventory.TrunkMenu> TRUNK = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("traveling_trunk"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.TrunkMenu::new,
                    net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    /** A tela do golem: abre sabendo de qual golem é. */
    public static final MenuType<net.thaumcraft.inventory.GolemMenu> GOLEM = Registry.register(
            BuiltInRegistries.MENU, Thaumcraft.id("golem"),
            new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(net.thaumcraft.inventory.GolemMenu::new,
                    net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    private TCMenus() {
    }

    public static void init() {
    }
}
