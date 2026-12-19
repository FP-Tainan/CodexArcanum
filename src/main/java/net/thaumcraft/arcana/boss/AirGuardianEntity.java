package net.thaumcraft.arcana.boss;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEntities;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Guardião do Ar</b> ({@code EntityAirGuardian}): 220 de vida e 14 de armadura, e só vive no alto do céu.
 *
 * <p>Abaixo da altura 145 ele se desfaz no ar. Ele guarda o lugar onde apareceu (volta para lá se for levado a
 * mais de dezesseis blocos), solta <b>redemoinhos</b> que caçam quem joga e, com o alvo perto, vira um
 * <b>furacão</b>: puxa tudo em volta por oito segundos e no fim joga longe quem está colado nele, ferindo doze, e
 * abre um poço até o céu. Dez golpes durante o furacão o fazem parar.
 *
 * <p>Cai devagar e não se fere na queda. A magia fere a metade e o raio, o dobro. O original não tinha sons para
 * ele.
 */
public class AirGuardianEntity extends GuardianEntity {
    /** Abaixo disto ele some. */
    public static final double ALTURA = 145.0;

    private boolean braçoEsquerdo;
    private int golpes;

    public AirGuardianEntity(EntityType<? extends AirGuardianEntity> tipo, Level level) {
        super(tipo, level, BossEvent.BossBarColor.WHITE);
    }

    public static AttributeSupplier.Builder attributes() {
        return GuardianEntity.base(220.0, 14.0);
    }

    @Override
    protected void registerGuardianGoals() {
        this.goalSelector.addGoal(0, new MoveTowardsRestrictionGoal(this, 0.5));
        this.goalSelector.addGoal(1, new GuardianGoals.Dispel(this));
        this.goalSelector.addGoal(1, new SpawnWhirlwind(this));
        this.goalSelector.addGoal(2, new Hurricane(this));
    }

    /** O braço do feitiço alterna a cada vez que ele lança. */
    public boolean useLeftArm() {
        return this.braçoEsquerdo;
    }

    public int hitsWhileSpinning() {
        return this.golpes;
    }

    @Override
    public void setAction(GuardianAction ação) {
        super.setAction(ação);
        this.golpes = 0;
    }

    /** Roda dos dois lados: no servidor pela troca do dado, no cliente quando ele chega. */
    @Override
    protected void onActionChanged(GuardianAction ação) {
        if (ação == GuardianAction.CASTING) this.braçoEsquerdo = !this.braçoEsquerdo;
    }

    @Override
    public void tick() {
        Vec3 anda = this.getDeltaMovement();
        if (anda.y < 0.0) this.setDeltaMovement(anda.x, anda.y * 0.9, anda.z);
        if (!this.level().isClientSide() && this.getY() < ALTURA) {
            this.discard();
            return;
        }
        // o {@code EntityAIGuardSpawnLocation}: o lugar onde ele aparece é a casa dele, num raio de dezesseis
        if (!this.level().isClientSide() && !this.hasHome()) this.setHomeTo(this.blockPosition(), 16);
        super.tick();
    }

    /** No furacão ninguém o empurra. */
    @Override
    public boolean isPushable() {
        return this.action() != GuardianAction.SPINNING && super.isPushable();
    }

    @Override
    public boolean causeFallDamage(double distância, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        this.golpes++;
        return super.hurtServer(level, fonte, dano);
    }

    @Override
    protected float modifyDamage(DamageSource fonte, float dano) {
        if (fonte.is(DamageTypeTags.WITCH_RESISTANT_TO) || fonte.is(DamageTypes.INDIRECT_MAGIC)) return dano / 2.0f;
        if (fonte.is(ArcanaDamage.LIGHTNING) || fonte.is(DamageTypes.LIGHTNING_BOLT)) return dano * 2.0f;
        return dano;
    }

    @Override
    public @Nullable SoundEvent attackSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource fonte) {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return null;
    }

    /** O {@code GetMovementVectorBetweenPoints}: o rumo de um ponto para o outro, já medido. */
    private static Vec3 rumo(Vec3 de, Vec3 para) {
        Vec3 r = de.subtract(para);
        return r.lengthSqr() < 1.0e-7 ? Vec3.ZERO : r.normalize();
    }

    /**
     * O <b>redemoinho</b> ({@code EntityAISpawnWhirlwind}): chega a seis blocos do alvo e, com ele à vista, lança;
     * na batida 12 o redemoinho sai dos olhos dele. Descansa 10 perguntas.
     */
    public static class SpawnWhirlwind extends GuardianGoals.Base {
        private boolean feito;
        private int batidas;

        public SpawnWhirlwind(GuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.esperando() || this.dono.action() != GuardianAction.IDLE || this.dono.getTarget() == null) return false;
            this.feito = false;
            this.batidas = 0;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.feito && this.alvoVivo();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity alvo = this.dono.getTarget();
            if (alvo == null) return;
            this.dono.getLookControl().setLookAt(alvo, 30.0f, 30.0f);
            if (this.dono.distanceToSqr(alvo) > 64.0) {
                Vec3 lado = rumo(this.dono.position(), alvo.position()).multiply(1.0, 0.0, 1.0).scale(6.0);
                this.dono.getNavigation().moveTo(alvo.getX() + lado.x, alvo.getY(), alvo.getZ() + lado.z, 0.5);
            } else if (!this.dono.hasLineOfSight(alvo)) {
                this.dono.getNavigation().moveTo(alvo, 0.5);
            } else {
                if (this.dono.action() != GuardianAction.CASTING) this.dono.setAction(GuardianAction.CASTING);
                this.batidas++;
                if (this.batidas == 12 && this.dono.level() instanceof ServerLevel level) {
                    WhirlwindEntity vento = new WhirlwindEntity(ArcanaEntities.WHIRLWIND, level);
                    vento.setOwner(this.dono);
                    vento.snapTo(this.dono.getX(), this.dono.getEyeY(), this.dono.getZ());
                    level.addFreshEntity(vento);
                }
            }
            if (this.batidas >= 23) this.feito = true;
        }

        @Override
        public void stop() {
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(10);
            this.feito = true;
            this.batidas = 0;
        }
    }

    /**
     * O <b>furacão</b> ({@code EntityAIHurricane}): com o alvo a cinco blocos, gira por oito segundos puxando para si
     * tudo a seis blocos (e desfazendo os redemoinhos que chegam). Ao fim, joga longe quem está a dois blocos com
     * doze de vento e, se o mundo deixa, abre um poço de três por três até o céu. Dez golpes o fazem parar antes,
     * sem o arremesso. Descansa 20 perguntas.
     */
    public static class Hurricane extends GuardianGoals.Base {
        private final AirGuardianEntity ar;
        private LivingEntity alvo;

        public Hurricane(AirGuardianEntity dono) {
            super(dono, EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
            this.ar = dono;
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
            if (this.ar.hitsWhileSpinning() >= 10) return false;
            return this.alvoVivo() && this.dono.action() == GuardianAction.SPINNING
                    && this.dono.ticksInAction() <= GuardianAction.SPINNING.maxTime();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.alvo != null) this.dono.getLookControl().setLookAt(this.alvo, 30.0f, 30.0f);
            if (!(this.dono.level() instanceof ServerLevel level)) return;
            Vec3 olhos = this.dono.position().add(0.0, this.dono.getEyeHeight(), 0.0);
            for (Entity quem : level.getEntities(this.dono, this.dono.getBoundingBox().inflate(6.0, 3.0, 6.0))) {
                if (quem instanceof WhirlwindEntity) {
                    quem.discard();
                    continue;
                }
                if (!(quem instanceof LivingEntity)) continue;
                Vec3 puxa = rumo(olhos, quem.position()).scale(0.18);
                quem.push(puxa.x, puxa.y, puxa.z);
                Vec3 anda = quem.getDeltaMovement();
                quem.setDeltaMovement(trava(anda.x, puxa.x), trava(anda.y, puxa.y), trava(anda.z, puxa.z));
                quem.needsSync = true;
                quem.resetFallDistance();
            }
        }

        /** O original não deixa a rapidez passar do dobro do puxão. */
        private static double trava(double anda, double puxa) {
            return Math.abs(anda) > Math.abs(puxa * 2.0) ? puxa : anda;
        }

        @Override
        public void stop() {
            boolean apanhou = this.ar.hitsWhileSpinning() >= 10;
            if (!apanhou && this.dono.level() instanceof ServerLevel level) {
                if (level.getGameRules().get(GameRules.MOB_GRIEFING)) poço(level, this.dono);
                for (LivingEntity quem : level.getEntitiesOfClass(LivingEntity.class, this.dono.getBoundingBox().inflate(2.0), e -> e != this.dono)) {
                    Vec3 sai = rumo(this.dono.position(), quem.position()).scale(-2.15);
                    quem.hurtServer(level, ArcanaDamage.wind(level, this.dono), 12.0f);
                    quem.push(sai.x, 2.5, sai.z);
                    quem.needsSync = true;
                    quem.resetFallDistance();
                }
            }
            this.dono.setAction(GuardianAction.IDLE);
            this.espera(20);
            this.alvo = null;
        }

        /** Três por três colunas acima dele, quebradas até verem o céu; a rocha-mãe fica. */
        static void poço(ServerLevel level, LivingEntity dono) {
            BlockPos pé = dono.blockPosition();
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos onde = pé.offset(x, x == -1 && z == -1 ? 1 : 2, z);
                    while (onde.getY() < level.getMaxY() && !level.canSeeSky(onde) && !level.getBlockState(onde).is(Blocks.BEDROCK)) {
                        level.destroyBlock(onde, true, dono);
                        onde = onde.above();
                    }
                }
            }
        }
    }
}
