package net.thaumcraft.arcana.boss;

/**
 * O que um Guardião está fazendo: o {@code BossActions} do original, com o tempo máximo de cada ação em batidas.
 *
 * <p>Menos um quer dizer "sem prazo": a ação dura enquanto a IA que a começou quiser. De qualquer jeito, passadas
 * duzentas batidas na mesma ação, a base volta o Guardião para o {@link #IDLE}.
 */
public enum GuardianAction {
    IDLE(-1),
    STRIKE(15),
    SMASH(20),
    THROWING_SICKLE(15),
    SHIELD_BASH(15),
    SPINNING(160),
    CASTING(-1),
    THROWING_ROCK(30),
    LONG_CASTING(-1),
    LAUNCHING(20),
    CLONE(30),
    CHARGE(-1);

    private final int maxTime;

    GuardianAction(int maxTime) {
        this.maxTime = maxTime;
    }

    /** O {@code getMaxActionTime}. */
    public int maxTime() {
        return this.maxTime;
    }

    private static final GuardianAction[] TODAS = values();

    public static GuardianAction of(int ordem) {
        return ordem >= 0 && ordem < TODAS.length ? TODAS[ordem] : IDLE;
    }
}
