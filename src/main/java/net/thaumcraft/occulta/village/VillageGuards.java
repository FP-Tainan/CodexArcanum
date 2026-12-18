package net.thaumcraft.occulta.village;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * Quem é <b>guarda de aldeia</b>, agora que o guarda não mora mais aqui.
 *
 * <p>O Guarda da Aldeia — com a Torre de Vigia, o Forte e a Muralha — mudou-se para o mod
 * <b>Villager Civilization</b>, que é onde ele faz mais sentido. O que ficou deste lado ainda lhe deve
 * respeito: o goblin foge dele, o caçador não apanha dele, o vampiro bebe dele e é denunciado por ele.
 *
 * <p>Por isso a pergunta se faz <b>pelo nome do tipo</b> e não pela classe: assim não se depende do outro mod
 * para compilar nem para correr. <b>Sem o Villager Civilization instalado ninguém é guarda</b>, e tudo o que
 * pergunta por ele simplesmente não acontece.
 */
public final class VillageGuards {
    /** O nome do guarda lá no Villager Civilization. */
    public static final Identifier GUARDA =
            Identifier.fromNamespaceAndPath("villagercivilization", "village_guard");

    private VillageGuards() {
    }

    /** Se este é um guarda de aldeia. Sem o Villager Civilization, nunca é. */
    public static boolean isGuard(@Nullable Entity quem) {
        return quem != null && GUARDA.equals(BuiltInRegistries.ENTITY_TYPE.getKey(quem.getType()));
    }
}
