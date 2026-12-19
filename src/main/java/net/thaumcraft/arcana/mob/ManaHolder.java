package net.thaumcraft.arcana.mob;

import net.thaumcraft.arcana.Mana;

/**
 * Um bicho com mana, como o {@code ExtendedProperties} dava a qualquer criatura do original: o Elemental de Mana,
 * os magos, a Hécate e o Aldeão Mago. É a mana que o Drenar Mana e o Vórtice tiram, e a que o elo de mana de
 * um mago do bando empresta ao dono.
 */
public interface ManaHolder {
    int magicLevel();

    float mana();

    void setMana(float quanto);

    /** O teto do nível, como o {@code setMagicLevelWithMana} do original. */
    default float maxMana() {
        return Mana.maxManaFor(this.magicLevel());
    }
}
