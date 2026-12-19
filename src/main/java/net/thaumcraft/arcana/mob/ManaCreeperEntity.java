package net.thaumcraft.arcana.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.thaumcraft.arcana.ArcanaEntities;

/**
 * O <b>Creeper de Mana</b>: o {@code EntityManaCreeper}. Um creeper azul com o pavio de meio segundo que, em vez
 * de explodir, abre um <b>Vórtice de Mana</b> um bloco acima de onde estava, e some.
 *
 * <p>Morto por gente, deixa um bolo de mana (mais um sorteado pela Pilhagem).
 */
public class ManaCreeperEntity extends Creeper {
    /** O pavio do original: dez batidas, um terço do creeper. */
    public static final int PAVIO = 10;
    private int aceso;

    public ManaCreeperEntity(EntityType<? extends ManaCreeperEntity> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            int rumo = this.getSwellDir();
            if (rumo > 0 && this.aceso == 0) this.playSound(SoundEvents.CREEPER_PRIMED, 1.0f, 0.5f);
            this.aceso = Math.max(0, this.aceso + rumo);
            if (this.aceso >= PAVIO) {
                this.aceso = PAVIO;
                if (this.level() instanceof ServerLevel level) {
                    ManaVortexEntity vórtice = new ManaVortexEntity(ArcanaEntities.MANA_VORTEX, level);
                    vórtice.snapTo(this.getX(), this.getY() + 1.0, this.getZ(), 0.0f, 0.0f);
                    level.addFreshEntity(vórtice);
                    this.discard();
                    return;
                }
            }
        }
        super.tick();
    }

    /**
     * O quanto ele já inchou: o {@code getCreeperFlashIntensity} do original, que divide pelo pavio de vinte
     * menos dois e por isso nunca passa de cinco nonos antes de o vórtice abrir.
     */
    public float inchaço() {
        return this.aceso / 18.0f;
    }
}
