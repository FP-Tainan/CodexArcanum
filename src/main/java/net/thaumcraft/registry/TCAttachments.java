package net.thaumcraft.registry;

import java.util.List;

/**
 * Os <b>dados presos</b> do mod: as classes que registram um {@code AttachmentType} num campo estático.
 *
 * <p>Um campo estático só roda quando a classe é carregada. Se a classe só for tocada depois de o jogador entrar
 * no mundo, o jogo lê o arquivo dele antes de conhecer o tipo, joga fora o que estava gravado e escreve
 * «Skipping invalid attachments» no registro. Foi assim que a ordem do Tormento e o inventário de fantasma da
 * Caminhada Espiritual sumiam a cada vez que o mundo abria.
 *
 * <p>Por isso todas são carregadas na abertura do mod, antes de qualquer mundo. Uma classe nova com dado preso
 * entra nesta lista; a prova {@code AttachmentsGameTest} confere que cada nome daqui existe e registra pelo menos
 * um tipo.
 */
public final class TCAttachments {
    /** As classes com {@code AttachmentType} em campo estático. */
    public static final List<String> CLASSES = List.of(
            "net.thaumcraft.arcana.AffinityData",
            "net.thaumcraft.arcana.AffinityPools",
            "net.thaumcraft.arcana.Contingency",
            "net.thaumcraft.arcana.Mana",
            "net.thaumcraft.arcana.ManaLinks",
            "net.thaumcraft.arcana.MarkData",
            "net.thaumcraft.arcana.RiftStorage",
            "net.thaumcraft.arcana.SkillData",
            "net.thaumcraft.arcana.Summons",
            "net.thaumcraft.arcana.armor.Imbuements",
            "net.thaumcraft.baubles.Baubles",
            "net.thaumcraft.event.Champions",
            "net.thaumcraft.mortuorum.MortuorumEvents",
            "net.thaumcraft.occulta.ExtraDrops",
            "net.thaumcraft.occulta.NoDrops",
            "net.thaumcraft.occulta.OccultaEffects",
            "net.thaumcraft.occulta.OccultaEvents",
            "net.thaumcraft.occulta.brew.Bottling",
            "net.thaumcraft.occulta.brew.BrewBagChoice",
            "net.thaumcraft.occulta.charm.AnimalShop",
            "net.thaumcraft.occulta.clothes.RubySlippers",
            "net.thaumcraft.occulta.coven.Coven",
            "net.thaumcraft.occulta.curse.Curse",
            "net.thaumcraft.occulta.curse.Grotesque",
            "net.thaumcraft.occulta.divine.Predictions",
            "net.thaumcraft.occulta.enslave.Enslavement",
            "net.thaumcraft.occulta.familiar.FamiliarData",
            "net.thaumcraft.occulta.goblin.GoblinClothes",
            "net.thaumcraft.occulta.hunter.WitchHunters",
            "net.thaumcraft.occulta.infusion.InfusedBrews",
            "net.thaumcraft.occulta.infusion.Infusions",
            "net.thaumcraft.occulta.infusion.beast.CreaturePowers",
            "net.thaumcraft.occulta.mirror.MirrorTravel",
            "net.thaumcraft.occulta.rite.PriorIncarnation",
            "net.thaumcraft.occulta.spirit.SpiritManifest",
            "net.thaumcraft.occulta.spirit.SpiritWalk",
            "net.thaumcraft.occulta.symbol.Spells",
            "net.thaumcraft.occulta.symbol.SymbolKnowledge",
            "net.thaumcraft.occulta.torment.Torment",
            "net.thaumcraft.occulta.vampire.Blood",
            "net.thaumcraft.occulta.vampire.BloodReserve",
            "net.thaumcraft.occulta.vampire.Vampire",
            "net.thaumcraft.occulta.vampire.VampireLadder",
            "net.thaumcraft.occulta.vampire.VampirePowers",
            "net.thaumcraft.occulta.wolf.Werewolf",
            "net.thaumcraft.occulta.wolf.WerewolfPowers",
            "net.thaumcraft.occulta.wolf.WerewolfQuest",
            "net.thaumcraft.research.Incurable",
            "net.thaumcraft.research.Knowledges"
    );

    private TCAttachments() {
    }

    /** Carrega todas, o que registra os tipos delas. */
    public static void init() {
        ClassLoader loader = TCAttachments.class.getClassLoader();
        for (String nome : CLASSES) {
            try {
                Class.forName(nome, true, loader);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Classe com dado preso não encontrada: " + nome, e);
            }
        }
    }
}
