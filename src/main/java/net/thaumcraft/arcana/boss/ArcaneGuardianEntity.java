package net.thaumcraft.arcana.boss;

import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Guardião Arcano</b> ({@code EntityArcaneGuardian}): um mago encapuzado com livro e varinha, 115 de vida e 9
 * de armadura, e uma runa grande que gira atrás dele.
 *
 * <p>Ele se cura quando está ferido, salta de um lugar a outro com o Piscar e atira projéteis de magia. A runa
 * vira devagar para o lado do alvo; quem bate nele a três blocos, do lado para onde a runa está virada, é jogado
 * longe e ferido em dois, e o Guardião leva só oito décimos do golpe.
 *
 * <p>Cai devagar e não se fere na queda.
 */
public class ArcaneGuardianEntity extends GuardianEntity {
    private static final EntityDataAccessor<Integer> ALVO = SynchedEntityData.defineId(ArcaneGuardianEntity.class, EntityDataSerializers.INT);

    private float runa;

    public ArcaneGuardianEntity(EntityType<? extends ArcaneGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(115.0, 9.0);
    }

    /** O {@code NPCSpells.healSelf}. */
    public static Spell healSelf() {
        return new Spell(List.of(new Spell.Stage(Shapes.SELF, List.of(Essences.HEAL), List.of())));
    }

    /** O {@code NPCSpells.blink}. */
    public static Spell blink() {
        return new Spell(List.of(new Spell.Stage(Shapes.SELF, List.of(Essences.BLINK), List.of())));
    }

    /** O {@code NPCSpells.arcaneBolt}. */
    public static Spell arcaneBolt() {
        return new Spell(List.of(new Spell.Stage(Shapes.PROJECTILE, List.of(Essences.MAGIC_DAMAGE), List.of())));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(ALVO, -1);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(1, new GuardianGoals.CastSpell(this, healSelf(), 16, 23, 60, GuardianAction.CASTING,
                quem -> quem.getHealth() < quem.getMaxHealth()));
        this.goalSelector.addGoal(2, new GuardianGoals.CastSpell(this, blink(), 16, 23, 20, GuardianAction.CASTING));
        this.goalSelector.addGoal(3, new GuardianGoals.CastSpell(this, arcaneBolt(), 12, 23, 5, GuardianAction.CASTING));
    }

    /** O alvo, também no cliente, para a runa virar para ele. */
    public @Nullable Entity runeTarget() {
        int id = this.entityData.get(ALVO);
        return id < 0 ? null : this.level().getEntity(id);
    }

    /** Para onde a runa está virada, em radianos. */
    public float runeRotation() {
        return this.runa;
    }

    /** O ângulo, no giro da runa, de onde está aquela posição. */
    private float ângulo(Vec3 onde) {
        double a = Math.atan2(onde.z - this.getZ(), onde.x - this.getX());
        return (float) (a - Math.toRadians(Mth.wrapDegrees(this.getYRot() + 90.0f) + 180.0f));
    }

    @Override
    public void tick() {
        Vec3 anda = this.getDeltaMovement();
        if (anda.y < 0.0) this.setDeltaMovement(anda.x, anda.y * 0.8, anda.z);
        this.viraRuna();
        if (!this.level().isClientSide()) {
            int id = this.getTarget() != null ? this.getTarget().getId() : -1;
            if (this.entityData.get(ALVO) != id) this.entityData.set(ALVO, id);
        }
        super.tick();
    }

    /** O {@code updateRotations}: sem alvo a runa volta ao meio; com alvo, vira devagar para ele. */
    private void viraRuna() {
        Entity alvo = this.runeTarget();
        float quer = 0.0f;
        float passo = 0.3f;
        if (alvo != null) {
            quer = this.ângulo(alvo.position());
            passo = 0.085f;
        }
        if (quer > this.runa) this.runa += passo;
        else if (quer < this.runa) this.runa -= passo;
        if (perto(this.runa, quer, 0.25f)) this.runa = quer;
    }

    private static boolean perto(float de, float para, float folga) {
        return de + folga > para && de - folga < para;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        Entity direto = fonte.getDirectEntity();
        if (direto == null || direto instanceof ArcaneGuardianEntity) return super.hurtServer(level, fonte, dano);
        if (perto(this.runa, this.ângulo(direto.position()), 0.5f) && this.distanceToSqr(direto) < 9.0) {
            // a runa devolve o golpe: fere quem bateu em dois e o joga longe (depois do golpe, que o recuo do
            // golpe não corte o arremesso pela metade)
            direto.hurtServer(level, level.damageSources().mobAttack(this), 2.0f);
            double a = Math.atan2(direto.getZ() - this.getZ(), direto.getX() - this.getX());
            direto.setDeltaMovement(2.5 * Math.cos(a), 0.325, 2.5 * Math.sin(a));
            direto.needsSync = true;
            return super.hurtServer(level, fonte, dano * 0.8f);
        }
        return super.hurtServer(level, fonte, dano);
    }

    @Override
    public boolean causeFallDamage(double distância, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.ARCANE_GUARDIAN_SPELL;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.ARCANE_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.ARCANE_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.ARCANE_GUARDIAN_DEATH;
    }
}
