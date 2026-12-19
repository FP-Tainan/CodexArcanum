package net.thaumcraft.arcana.boss;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Modifiers;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import net.thaumcraft.arcana.mob.ArcanaMobs;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Guardião do Fim</b> ({@code EntityEnderGuardian}): o maior dos dez, um esqueleto alado de três blocos, com 490
 * de vida e 16 de armadura. Cai devagar e não se fere na queda.
 *
 * <p>Tem sete golpes, todos da mesma prioridade, que ele escolhe na ordem: some e aparece três blocos atrás do alvo;
 * solta uma onda que fere e empurra; ruge, cegando, calando e empurrando quem está perto; se protege quando apanha
 * (e enquanto se protege, ou ruge, tem Escudo Mágico e Reflexo de Feitiço); investe voando e fere quinze, curando-se
 * de duzentos se mata; derrama uma torrente de projéteis que calam e drenam; e atira raios que ferem e teleportam.
 *
 * <p>E apanha de um jeito próprio: o Enderman que o fere morre e o cura; cair do mundo o devolve ao lugar onde
 * nasceu; magia o fere em dobro; e <b>o mesmo tipo de golpe, dado em seguida por quem joga, não pega</b> — passado o
 * sexto, ainda o cura de um quarto do golpe. Quem quer derrubá-lo tem de variar.
 */
public class EnderGuardianEntity extends GuardianEntity {
    private int asas;
    private int desdeOÚltimo;
    private String últimoTipo = "";
    private int golpes;
    private @Nullable Vec3 nasceu;

    public EnderGuardianEntity(EntityType<? extends EnderGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.PURPLE);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(490.0, 16.0);
    }

    /** O {@code enderGuardian_enderWave}: Onda de raio dois que leva um Toque de Dano Mágico e Empurrão. */
    public static Spell enderWave() {
        return new Spell(List.of(
                new Spell.Stage(Shapes.WAVE, List.of(), List.of(Modifiers.RADIUS, Modifiers.RADIUS)),
                new Spell.Stage(Shapes.TOUCH, List.of(Essences.MAGIC_DAMAGE, Essences.KNOCKBACK), List.of())));
    }

    /** O {@code enderGuardian_enderBolt}: projétil de Dano Mágico reforçado que teleporta ao acaso. */
    public static Spell enderBolt() {
        return new Spell(List.of(new Spell.Stage(Shapes.PROJECTILE,
                List.of(Essences.MAGIC_DAMAGE, Essences.RANDOM_TELEPORT), List.of(Modifiers.DAMAGE))));
    }

    /** O {@code enderGuardian_otherworldlyRoar}: Área de cinco raios que cega, cala e empurra. */
    public static Spell otherworldlyRoar() {
        return new Spell(List.of(new Spell.Stage(Shapes.AOE,
                List.of(Essences.BLIND, Essences.SILENCE, Essences.KNOCKBACK),
                List.of(Modifiers.RADIUS, Modifiers.RADIUS, Modifiers.RADIUS, Modifiers.RADIUS, Modifiers.RADIUS))));
    }

    /** O {@code enderGuardian_enderTorrent}: projétil rápido que cala e empurra, e explode drenando mana e vida. */
    public static Spell enderTorrent() {
        return new Spell(List.of(
                new Spell.Stage(Shapes.PROJECTILE, List.of(Essences.SILENCE, Essences.KNOCKBACK), List.of(Modifiers.SPEED)),
                new Spell.Stage(Shapes.AOE, List.of(Essences.MANA_DRAIN, Essences.LIFE_DRAIN), List.of())));
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(2, new Shadowstep(this));
        this.goalSelector.addGoal(2, new Enderwave(this));
        this.goalSelector.addGoal(2, new OtherworldlyRoar(this));
        this.goalSelector.addGoal(2, new Protect(this));
        this.goalSelector.addGoal(2, new EnderRush(this));
        this.goalSelector.addGoal(2, new Endertorrent(this));
        this.goalSelector.addGoal(2, new Enderbolt(this));
    }

    /** Há quantas batidas ele não apanha. */
    public int ticksSinceLastAttack() {
        return this.desdeOÚltimo;
    }

    /** Se as asas batem: não enquanto ruge nem enquanto se protege. */
    public boolean shouldFlapWings() {
        GuardianAction ação = this.action();
        return ação != GuardianAction.LONG_CASTING && ação != GuardianAction.SHIELD_BASH;
    }

    /** O passo das asas em cada ação. */
    public float wingFlapSpeed() {
        return switch (this.action()) {
            case CHARGE -> this.ticksInAction() < 15 ? 0.25f : 0.75f;
            case CASTING -> 0.5f;
            case STRIKE -> 0.4f;
            default -> 0.25f;
        };
    }

    /** Onde ele apareceu, para onde volta se cair do mundo; nulo antes da primeira batida. */
    public @Nullable Vec3 spawnPoint() {
        return this.nasceu;
    }

    /** O relógio das asas, que volta a zero quando ele começa a rugir. */
    public int wingFlapTime() {
        return this.asas;
    }

    @Override
    public void setAction(GuardianAction ação) {
        super.setAction(ação);
        // a investida começa com um salto para o alto
        if (ação == GuardianAction.CHARGE && !this.level().isClientSide()) this.push(0.0, 1.5, 0.0);
    }

    @Override
    protected void onActionChanged(GuardianAction ação) {
        if (ação == GuardianAction.LONG_CASTING) this.asas = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.nasceu == null) this.nasceu = this.position();
        this.asas++;
        this.desdeOÚltimo++;
        Vec3 anda = this.getDeltaMovement();
        if (anda.y < 0.0) this.setDeltaMovement(anda.x, anda.y * 0.8, anda.z);
        if (this.level().isClientSide()) return;
        if (this.action() == GuardianAction.LONG_CASTING && this.ticksInAction() == 32) {
            this.playSound(ArcanaMobSounds.ENDER_GUARDIAN_ROAR, 1.0f, 1.0f);
        }
        if (this.shouldFlapWings() && this.asas % (50.0f * this.wingFlapSpeed()) == 0.0f) {
            this.playSound(ArcanaMobSounds.ENDER_GUARDIAN_FLAP, 1.0f, 1.0f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        if (fonte.getDirectEntity() instanceof Enderman enderman) {
            enderman.hurtServer(level, level.damageSources().genericKill(), 5000.0f);
            this.heal(10.0f);
            return false;
        }
        if (fonte.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            if (this.nasceu != null) {
                this.teleportTo(this.nasceu.x, this.nasceu.y, this.nasceu.z);
                this.setAction(GuardianAction.IDLE);
                this.setTarget(null);
            } else {
                this.discard();
            }
            return false;
        }
        this.desdeOÚltimo = 0;
        if (fonte.getDirectEntity() instanceof Player) {
            String tipo = fonte.type().msgId();
            if (tipo.equals(this.últimoTipo)) {
                this.golpes++;
                if (this.golpes > 5) this.heal(dano / 4.0f);
                return false;
            }
            this.últimoTipo = tipo;
            this.golpes = 1;
        }
        return super.hurtServer(level, fonte, dano);
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(DamageTypeTags.WITCH_RESISTANT_TO) || fonte.is(DamageTypes.INDIRECT_MAGIC)) return dano * 2.0f;
        return dano;
    }

    /** Enquanto se protege ou ruge, ele tem Escudo Mágico e Reflexo de Feitiço sem que ninguém os ponha. */
    @Override
    public boolean hasEffect(Holder<MobEffect> efeito) {
        GuardianAction ação = this.action();
        if ((ação == GuardianAction.SHIELD_BASH || ação == GuardianAction.LONG_CASTING)
                && (efeito.equals(ArcanaEffects.MAGIC_SHIELD) || efeito.equals(ArcanaEffects.SPELL_REFLECT))) {
            return true;
        }
        return super.hasEffect(efeito);
    }

    @Override
    public boolean causeFallDamage(double distância, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    public SoundEvent attackSound() {
        return ArcanaMobSounds.ENDER_GUARDIAN_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ArcanaMobSounds.ENDER_GUARDIAN_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return ArcanaMobSounds.ENDER_GUARDIAN_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ArcanaMobSounds.ENDER_GUARDIAN_DEATH;
    }

    /** O som de golpe com o tom ao acaso do original, entre meio e um. */
    static void golpe(GuardianEntity quem) {
        quem.level().playSound(null, quem.getX(), quem.getY(), quem.getZ(), ArcanaMobSounds.ENDER_GUARDIAN_ATTACK,
                SoundSource.HOSTILE, 1.0f, (float) (0.5 + quem.getRandom().nextDouble() * 0.5));
    }

    /** Lança um dos feitiços dele a meio bloco acima dos pés, como o {@code applyStackStage} do original. */
    static void lança(ServerLevel level, GuardianEntity quem, Spell feitiço) {
        SpellCast.cast(level, feitiço, quem, null, quem.position().add(0.0, 0.5, 0.0));
    }

    /** O que as sete IAs dele têm em comum: precisam de alvo, e esperam a vez delas. */
    abstract static class Golpe extends GuardianGoals.Animated {
        private final int descanso;

        Golpe(EnderGuardianEntity dono, GuardianAction ação, int duração, int descanso) {
            super(dono, ação, duração);
            this.descanso = descanso;
        }

        @Override
        protected boolean shouldAnimate() {
            return !this.esperando() && this.dono.getTarget() != null && this.quer();
        }

        /** O resto do {@code shouldAnimate} de cada uma. */
        protected boolean quer() {
            return true;
        }

        @Override
        public void stop() {
            super.stop();
            this.espera(this.descanso);
        }

        /** Olha para o alvo devagar, como o {@code getLookHelper().setLookPositionWithEntity(alvo, 30, 30)}. */
        protected @Nullable LivingEntity olha() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo != null) this.dono.getLookControl().setLookAt(alvo, 30.0f, 30.0f);
            return alvo;
        }
    }

    /** O {@code EntityAIShadowstep}: gira nove batidas e aparece três blocos atrás do alvo. */
    public static class Shadowstep extends Golpe {
        public Shadowstep(EnderGuardianEntity dono) {
            super(dono, GuardianAction.SPINNING, 9, 30);
        }

        @Override
        public void tick() {
            this.olha();
        }

        @Override
        public void stop() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo != null) {
                Vec3 olhar = alvo.getViewVector(1.0f);
                this.dono.teleportTo(alvo.getX() - olhar.x * 3.0, alvo.getY(), alvo.getZ() - olhar.z * 3.0);
                golpe(this.dono);
            }
            super.stop();
        }
    }

    /** O {@code EntityAIEnderwave}: com o alvo a dez blocos, solta a onda na sétima batida. */
    public static class Enderwave extends Golpe {
        public Enderwave(EnderGuardianEntity dono) {
            super(dono, GuardianAction.STRIKE, 30, 20);
        }

        @Override
        protected boolean quer() {
            return this.dono.distanceToSqr(this.dono.getTarget()) <= 100.0;
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.olha();
            if (alvo == null) return;
            this.dono.lookAt(alvo, 180.0f, 180.0f);
            if (this.dono.ticksInAction() == 7 && this.dono.level() instanceof ServerLevel level) {
                golpe(this.dono);
                lança(level, this.dono, enderWave());
            }
        }
    }

    /** O {@code EntityAIOtherworldlyRoar}: com mais alguém a nove blocos, ruge na batida 33. */
    public static class OtherworldlyRoar extends Golpe {
        public OtherworldlyRoar(EnderGuardianEntity dono) {
            super(dono, GuardianAction.LONG_CASTING, 63, 100);
        }

        @Override
        protected boolean quer() {
            // a caixa do original pega o próprio Guardião: são dois, ele e mais alguém
            return this.dono.level().getEntitiesOfClass(LivingEntity.class, this.dono.getBoundingBox().inflate(9.0, 3.0, 9.0)).size() >= 2;
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            this.dono.lookAt(alvo, 180.0f, 180.0f);
            if (this.dono.ticksInAction() == 33 && this.dono.level() instanceof ServerLevel level) {
                lança(level, this.dono, otherworldlyRoar());
            }
        }
    }

    /** O {@code EntityAIProtect}: atacado há pouco, se fecha nas asas e, no fim, apaga o fogo e se dissipa. */
    public static class Protect extends Golpe {
        public Protect(EnderGuardianEntity dono) {
            super(dono, GuardianAction.SHIELD_BASH, 35, 20);
        }

        @Override
        protected boolean quer() {
            return ((EnderGuardianEntity) this.dono).ticksSinceLastAttack() <= 40;
        }

        @Override
        public void tick() {
            this.olha();
        }

        @Override
        public void stop() {
            this.dono.clearFire();
            if (this.dono.level() instanceof ServerLevel level) {
                SpellCast.cast(level, GuardianGoals.dispel(), this.dono, null, this.dono.position());
            }
            super.stop();
        }
    }

    /** O {@code EntityAIEnderRush}: salta, e das batidas 18 a 30 voa cinco blocos por batida até o alvo e o fere. */
    public static class EnderRush extends Golpe {
        public EnderRush(EnderGuardianEntity dono) {
            super(dono, GuardianAction.CHARGE, 30, 60);
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.olha();
            int t = this.dono.ticksInAction();
            if (alvo == null || t < 18 || t > 30 || !(this.dono.level() instanceof ServerLevel level)) return;
            if (this.dono.distanceToSqr(alvo) > 4.0) {
                Vec3 rumo = alvo.position().subtract(this.dono.position()).normalize();
                this.dono.move(MoverType.SELF, rumo.scale(5.0));
            } else {
                golpe(this.dono);
                if (alvo.hurtServer(level, level.damageSources().mobAttack(this.dono), 15.0f) && alvo.getHealth() <= 0.0f) {
                    this.dono.heal(200.0f);
                }
            }
        }
    }

    /** O {@code EntityAIEndertorrent}: ruge na batida 15 e depois, a cada dez, solta um projétil da torrente. */
    public static class Endertorrent extends Golpe {
        public Endertorrent(EnderGuardianEntity dono) {
            super(dono, GuardianAction.SMASH, 155, 100);
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.olha();
            if (alvo == null || !(this.dono.level() instanceof ServerLevel level)) return;
            int t = this.dono.ticksInAction();
            if (t > 15) {
                if ((t - 15) % 10 == 0) {
                    SpellCast.cast(level, enderTorrent(), this.dono, null, this.dono.position(), t);
                }
                this.dono.lookAt(alvo, 15.0f, 180.0f);
            } else if (t == 15) {
                level.playSound(null, this.dono.getX(), this.dono.getY(), this.dono.getZ(), ArcanaMobSounds.ENDER_GUARDIAN_ROAR,
                        SoundSource.HOSTILE, 1.0f, (float) (0.5 + this.dono.getRandom().nextDouble() * 0.5));
            } else {
                this.dono.lookAt(alvo, 180.0f, 180.0f);
            }
        }
    }

    /** O {@code EntityAIEnderbolt}: na sétima batida, atira o raio do Fim. */
    public static class Enderbolt extends Golpe {
        public Enderbolt(EnderGuardianEntity dono) {
            super(dono, GuardianAction.STRIKE, 30, 20);
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.olha();
            if (alvo == null) return;
            this.dono.lookAt(alvo, 180.0f, 180.0f);
            if (this.dono.ticksInAction() == 7 && this.dono.level() instanceof ServerLevel level) {
                golpe(this.dono);
                ArcanaMobs.cast(level, this.dono, alvo, enderBolt());
            }
        }
    }
}
