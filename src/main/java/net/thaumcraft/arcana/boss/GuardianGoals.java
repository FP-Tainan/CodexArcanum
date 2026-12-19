package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import java.util.function.BiFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Shapes;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.mob.ArcanaMobs;

/**
 * As IAs que mais de um Guardião usa: as {@code EntityAI*} do pacote {@code am2.bosses.ai}.
 *
 * <p>O jogo de 1.7.10 perguntava a cada IA parada se ela queria começar <b>de três em três batidas</b>, e a maioria
 * delas contava a espera justamente nessas perguntas. O de hoje pergunta de duas em duas; por isso a espera aqui é
 * contada no relógio do mundo, três batidas por pergunta, e o tempo de verdade entre um golpe e outro é o mesmo.
 */
public final class GuardianGoals {
    private GuardianGoals() {
    }

    /** Os tipos do {@code DamageSourceTypes} que as IAs usam. */
    public enum Kind {
        /** O físico que atravessa a armadura. */
        PHYSICAL(ArcanaDamage::crush),
        FROST(ArcanaDamage::frost),
        LIGHTNING(ArcanaDamage::lightning),
        FIRE(ArcanaDamage::fire),
        /** O do cacto, que a Foice e o golpe do Guardião da Natureza usam. */
        CACTUS((level, quem) -> level.damageSources().cactus());

        private final BiFunction<net.minecraft.world.level.Level, LivingEntity, DamageSource> fonte;

        Kind(BiFunction<net.minecraft.world.level.Level, LivingEntity, DamageSource> fonte) {
            this.fonte = fonte;
        }

        public DamageSource source(LivingEntity quem) {
            return this.fonte.apply(quem.level(), quem);
        }
    }

    /** O feitiço de Dissipar no próprio corpo: o {@code NPCSpells.dispel}. */
    public static Spell dispel() {
        return ArcanaMobs.spell(Shapes.SELF, Essences.DISPEL);
    }

    /** Toca o som de golpe do Guardião. */
    static void som(GuardianEntity quem) {
        tocar(quem, quem.attackSound());
    }

    static void tocar(GuardianEntity quem, @org.jetbrains.annotations.Nullable SoundEvent som) {
        if (som == null) return;
        quem.level().playSound(null, quem.getX(), quem.getY(), quem.getZ(), som, SoundSource.HOSTILE, 1.0f, 1.0f);
    }

    /** O que as IAs dos Guardiões têm em comum: o dono, a espera contada no relógio e o passo de cada batida. */
    public abstract static class Base extends Goal {
        protected final GuardianEntity dono;
        private long pronto;

        protected Base(GuardianEntity dono, EnumSet<Flag> bandeiras) {
            this.dono = dono;
            this.setFlags(bandeiras);
        }

        /** Põe a espera: tantas perguntas do jogo antigo, de três batidas cada. */
        protected void espera(int perguntas) {
            this.pronto = this.dono.level().getGameTime() + perguntas * 3L;
        }

        protected boolean esperando() {
            return this.dono.level().getGameTime() < this.pronto;
        }

        protected boolean alvoVivo() {
            LivingEntity alvo = this.dono.getTarget();
            return alvo != null && alvo.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    /**
     * O {@code EntityAIDispel}: parado, com algum efeito no corpo, o Guardião ergue as mãos e se limpa com um
     * Dissipar na décima sexta batida; descansa cinquenta perguntas.
     */
    public static class Dispel extends Base {
        private int batidas;
        private boolean feito;

        public Dispel(GuardianEntity dono) {
            super(dono, EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || this.dono.getActiveEffects().isEmpty()) return false;
            this.feito = false;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.feito && this.alvoVivo();
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(50);
            this.feito = true;
            this.batidas = 0;
        }

        @Override
        public void tick() {
            if (this.dono.action() != GuardianAction.CASTING) this.dono.setAction(GuardianAction.CASTING);
            this.batidas++;
            if (this.batidas == 16 && this.dono.level() instanceof ServerLevel level) {
                som(this.dono);
                SpellCast.cast(level, dispel(), this.dono, this.dono, this.dono.position());
            }
            if (this.batidas >= 23) this.feito = true;
        }
    }

    /**
     * O {@code EntityAICastSpell}: com alvo, o Guardião chega a oito blocos dele e onde o veja, entra na ação dada
     * e lança o feitiço numa batida certa; a ação dura tantas batidas e depois ele descansa.
     */
    public static class CastSpell extends Base {
        private final Spell feitiço;
        private final int momento;
        private final int duração;
        private final int descanso;
        private final GuardianAction ação;
        private final java.util.function.Predicate<GuardianEntity> quando;
        private boolean feito;
        private int batidas;

        public CastSpell(GuardianEntity dono, Spell feitiço, int momento, int duração, int descanso, GuardianAction ação) {
            this(dono, feitiço, momento, duração, descanso, ação, quem -> true);
        }

        /** @param quando o {@code ISpellCastCallback.shouldCast}: se pode lançar agora */
        public CastSpell(GuardianEntity dono, Spell feitiço, int momento, int duração, int descanso, GuardianAction ação,
                         java.util.function.Predicate<GuardianEntity> quando) {
            super(dono, EnumSet.of(Flag.MOVE, Flag.LOOK));
            this.feitiço = feitiço;
            this.momento = momento;
            this.duração = duração;
            this.descanso = descanso;
            this.ação = ação;
            this.quando = quando;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || this.dono.getTarget() == null) return false;
            if (!this.quando.test(this.dono)) return false;
            this.feito = false;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.feito && this.alvoVivo();
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(this.descanso);
            this.feito = true;
            this.batidas = 0;
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            this.dono.getLookControl().setLookAt(alvo, 30.0f, 30.0f);
            if (this.dono.distanceToSqr(alvo) > 64.0) {
                double ângulo = -Math.atan2(alvo.getZ() - this.dono.getZ(), alvo.getX() - this.dono.getX());
                this.dono.getNavigation().moveTo(alvo.getX() + Math.cos(ângulo) * 6.0, alvo.getY(),
                        alvo.getZ() + Math.sin(ângulo) * 6.0, 0.5);
            } else if (!this.dono.getSensing().hasLineOfSight(alvo)) {
                this.dono.getNavigation().moveTo(alvo, 0.5);
            } else {
                if (this.dono.action() != this.ação) this.dono.setAction(this.ação);
                this.batidas++;
                if (this.batidas == this.momento && this.dono.level() instanceof ServerLevel level) {
                    som(this.dono);
                    ArcanaMobs.cast(level, this.dono, alvo, this.feitiço);
                }
            }
            if (this.batidas >= this.duração) this.feito = true;
        }
    }

    /**
     * O {@code EntityAISmash}: o Guardião vai até o alvo e, a quatro blocos, ergue os braços e bate no chão. Na
     * décima oitava batida fere com oito tudo o que está a quatro blocos, joga para o alto e solta quatro ondas
     * de choque em cruz. Descansa cem perguntas.
     */
    public static class Smash extends Base {
        private final double passo;
        private final Kind tipo;
        private LivingEntity alvo;

        public Smash(GuardianEntity dono, double passo, Kind tipo) {
            super(dono, EnumSet.of(Flag.MOVE));
            this.passo = passo;
            this.tipo = tipo;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || !this.dono.isActionValid(GuardianAction.SMASH)) return false;
            LivingEntity quem = this.dono.getTarget();
            if (quem == null || !quem.isAlive()) return false;
            if (this.dono.distanceToSqr(quem) > 4.0 && !this.dono.getNavigation().moveTo(quem, this.passo)) return false;
            this.alvo = quem;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity quem = this.dono.getTarget();
            if (quem != null && this.dono.distanceToSqr(quem) > 4.0 && this.dono.onGround()
                    && this.dono.action() != GuardianAction.SMASH) {
                return this.dono.getNavigation().moveTo(quem, this.passo);
            }
            return quem != null && quem.isAlive()
                    && (this.dono.action() != GuardianAction.SMASH || this.dono.ticksInAction() <= GuardianAction.SMASH.maxTime());
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(100);
            this.alvo = null;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            this.dono.getNavigation().moveTo(this.alvo, this.passo);
            if (this.dono.distanceToSqr(this.alvo) < 16.0 && this.dono.action() != GuardianAction.SMASH) {
                this.dono.setAction(GuardianAction.SMASH);
            }
            if (this.dono.action() == GuardianAction.SMASH && this.dono.ticksInAction() == 18
                    && this.dono.level() instanceof ServerLevel level) {
                som(this.dono);
                for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, this.dono.getBoundingBox().inflate(4.0, 2.0, 4.0))) {
                    if (quem == this.dono) continue;
                    quem.hurtServer(level, this.tipo.source(this.dono), 8.0f);
                    quem.push(0.0, quem instanceof net.minecraft.world.entity.player.Player ? 1.3 : 1.4, 0.0);
                    quem.needsSync = true;
                }
                for (int i = 0; i < 4; i++) {
                    ShockwaveEntity onda = new ShockwaveEntity(level, this.dono);
                    onda.setPos(this.dono.getX(), this.dono.getY(), this.dono.getZ());
                    onda.mover(0.5f, Mth.wrapDegrees(this.dono.getYRot() + 90.0f * i));
                    level.addFreshEntity(onda);
                }
            }
        }
    }

    /**
     * O {@code EntityAIStrikeAttack}: o Guardião vai até o alvo e, a quatro blocos, gira o braço; da décima
     * terceira batida em diante fere tudo o que está na frente dele.
     */
    public static class Strike extends Base {
        private final double passo;
        private final float dano;
        private final Kind tipo;
        private LivingEntity alvo;

        public Strike(GuardianEntity dono, double passo, float dano, Kind tipo) {
            super(dono, EnumSet.of(Flag.MOVE));
            this.passo = passo;
            this.dano = dano;
            this.tipo = tipo;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || !this.dono.isActionValid(GuardianAction.STRIKE)) return false;
            LivingEntity quem = this.dono.getTarget();
            if (quem == null || !quem.isAlive()) return false;
            if (this.dono.distanceToSqr(quem) > 4.0 && !this.dono.getNavigation().moveTo(quem, this.passo)) return false;
            this.alvo = quem;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo()
                    && (this.dono.action() != GuardianAction.STRIKE || this.dono.ticksInAction() <= GuardianAction.STRIKE.maxTime());
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(5);
            this.alvo = null;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            this.dono.getNavigation().moveTo(this.alvo, this.passo);
            if (this.dono.distanceToSqr(this.alvo) < 16.0 && this.dono.action() != GuardianAction.STRIKE) {
                this.dono.setAction(GuardianAction.STRIKE);
            }
            if (this.dono.action() == GuardianAction.STRIKE && this.dono.ticksInAction() > 12
                    && this.dono.level() instanceof ServerLevel level) {
                som(this.dono);
                // o original somava o cosseno do ângulo em graus, como se fosse em radianos; aqui é a frente de fato
                Vec3 frente = Vec3.directionFromRotation(0.0f, this.dono.getYRot()).scale(2.0);
                AABB área = this.dono.getBoundingBox().move(frente.x, 0.0, frente.z).inflate(2.5, 2.0, 2.5);
                for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, área)) {
                    if (quem != this.dono) quem.hurtServer(level, this.tipo.source(this.dono), this.dano);
                }
            }
        }
    }

    /**
     * O {@code EntityAISpinAttack}: com o alvo a cinco blocos, o Guardião rodopia atrás dele por até oito
     * segundos, ferindo tudo o que chega a dois blocos, e descansa cento e cinquenta perguntas.
     */
    public static class Spin extends Base {
        private final double passo;
        private final float dano;
        private final SoundEvent giro;
        private LivingEntity alvo;

        public Spin(GuardianEntity dono, double passo, float dano, SoundEvent giro) {
            super(dono, EnumSet.of(Flag.MOVE));
            this.passo = passo;
            this.dano = dano;
            this.giro = giro;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || !this.dono.isActionValid(GuardianAction.SPINNING)) return false;
            LivingEntity quem = this.dono.getTarget();
            if (quem == null || !quem.isAlive() || quem.distanceToSqr(this.dono) > 25.0) return false;
            this.alvo = quem;
            this.dono.setAction(GuardianAction.SPINNING);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo() && this.dono.ticksInAction() <= GuardianAction.SPINNING.maxTime();
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(150);
            this.alvo = null;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            this.dono.getNavigation().moveTo(this.alvo, this.passo);
            if (!(this.dono.level() instanceof ServerLevel level)) return;
            for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, this.dono.getBoundingBox().inflate(2.0))) {
                if (quem != this.dono) quem.hurtServer(level, level.damageSources().mobAttack(this.dono), this.dano);
            }
            if (this.dono.ticksInAction() % 50 == 0) tocar(this.dono, this.giro);
        }
    }

    /**
     * O {@code EntityAIShieldBash}: o Guardião vai até o alvo e, a quatro blocos, bate com o escudo. Da décima
     * terceira batida em diante joga tudo o que está à frente dele quatro blocos para longe, com dois de dano.
     */
    public static class ShieldBash extends Base {
        private final double passo;
        private LivingEntity alvo;

        public ShieldBash(GuardianEntity dono, double passo) {
            super(dono, EnumSet.of(Flag.MOVE));
            this.passo = passo;
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || !this.dono.isActionValid(GuardianAction.SHIELD_BASH)) return false;
            LivingEntity quem = this.dono.getTarget();
            if (quem == null || !quem.isAlive()) return false;
            this.alvo = quem;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.alvoVivo()
                    && (this.dono.action() != GuardianAction.SHIELD_BASH || this.dono.ticksInAction() <= GuardianAction.SHIELD_BASH.maxTime());
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(10);
            this.alvo = null;
        }

        @Override
        public void tick() {
            if (this.alvo == null) return;
            this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            this.dono.getNavigation().moveTo(this.alvo, this.passo);
            if (this.dono.distanceToSqr(this.alvo) < 16.0 && this.dono.action() != GuardianAction.SHIELD_BASH) {
                this.dono.setAction(GuardianAction.SHIELD_BASH);
            }
            if (this.dono.action() == GuardianAction.SHIELD_BASH && this.dono.ticksInAction() > 12
                    && this.dono.level() instanceof ServerLevel level) {
                som(this.dono);
                Vec3 frente = Vec3.directionFromRotation(0.0f, this.dono.getYRot()).scale(2.0);
                AABB área = this.dono.getBoundingBox().move(frente.x, 0.0, frente.z).inflate(2.5, 2.0, 2.5);
                for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, área)) {
                    if (quem == this.dono) continue;
                    double ângulo = Math.atan2(quem.getZ() - this.dono.getZ(), quem.getX() - this.dono.getX());
                    quem.setDeltaMovement(4.0 * Math.cos(ângulo), 0.325, 4.0 * Math.sin(ângulo));
                    quem.needsSync = true;
                    quem.hurtServer(level, level.damageSources().mobAttack(this.dono), 2.0f);
                }
            }
        }
    }

    /**
     * O {@code AIAnimation} da biblioteca de animação que o Guardião do Raio usava: quando a IA pede, ele entra
     * na ação e fica nela um tanto de batidas; ao sair, volta a ficar parado.
     */
    public abstract static class Animated extends Base {
        private final GuardianAction ação;
        private final int duração;

        protected Animated(GuardianEntity dono, GuardianAction ação, int duração) {
            super(dono, EnumSet.of(Flag.MOVE, Flag.LOOK));
            this.ação = ação;
            this.duração = duração;
        }

        /** O {@code shouldAnimate}. */
        protected abstract boolean shouldAnimate();

        @Override
        public boolean canUse() {
            return this.dono.action() == GuardianAction.IDLE && this.shouldAnimate();
        }

        @Override
        public void start() {
            this.dono.setAction(this.ação);
        }

        @Override
        public boolean canContinueToUse() {
            return this.dono.action() == this.ação && this.dono.ticksInAction() < this.duração;
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
        }
    }
}
