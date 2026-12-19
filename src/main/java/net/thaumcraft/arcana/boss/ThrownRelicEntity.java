package net.thaumcraft.arcana.boss;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.mob.ArcanaMobs;
import org.jetbrains.annotations.Nullable;

/**
 * As armas que voltam para a mão: a <b>Foice da Natureza</b> ({@code EntityThrownSickle}) e o <b>Braço do
 * Inverno</b> ({@code EntityWinterGuardianArm}), atiradas pelo seu Guardião ou por quem tem a relíquia.
 *
 * <p>As duas saem dos olhos de quem atira, freiam depois de um segundo e meio e voltam sozinhas, cada vez mais
 * rápido, até chegar à mão. Enquanto estão no ar, o dono fica sem elas: o Guardião da Natureza sem a foice e o do
 * Inverno com um braço a menos; o jogador recebe a relíquia de volta quando ela chega.
 * <ul>
 *   <li>A <b>foice</b> fere cada criatura uma vez só, doze de dano de espinho (dez quando é do jogador), e, atirada
 *   por jogador, colhe as folhas, as flores e as plantações em volta de onde passa.</li>
 *   <li>O <b>braço</b> agarra a primeira criatura, fere três, tira um décimo da mana, enfraquece, cansa e congela,
 *   e a arrasta de volta consigo.</li>
 * </ul>
 */
public class ThrownRelicEntity extends Entity {
    private @Nullable UUID quem;
    private @Nullable LivingEntity dono;
    private double volta = 2.0;
    private final Set<Integer> feridos = new HashSet<>();
    private @Nullable Entity preso;
    private boolean levouBraço;
    private boolean doJogador;
    private ItemStack levando = ItemStack.EMPTY;

    public ThrownRelicEntity(EntityType<? extends ThrownRelicEntity> tipo, Level level) {
        super(tipo, level);
        this.noPhysics = true;
    }

    /** Dos olhos de quem atira, para onde ele olha, à rapidez dada; volta a duas por batida. */
    public ThrownRelicEntity(EntityType<? extends ThrownRelicEntity> tipo, Level level, LivingEntity quem, double rapidez) {
        this(tipo, level);
        this.dono = quem;
        this.quem = quem.getUUID();
        this.doJogador = quem instanceof Player;
        float yaw = quem.getYRot() * Mth.DEG_TO_RAD;
        float pitch = quem.getXRot() * Mth.DEG_TO_RAD;
        this.setPos(quem.getX() - Mth.cos(yaw) * 0.16, quem.getEyeY() - 0.1, quem.getZ() - Mth.sin(yaw) * 0.16);
        Vec3 rumo = new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch)).normalize();
        rumo = rumo.add(this.random.nextGaussian() * 0.0075 * rapidez, this.random.nextGaussian() * 0.0075 * rapidez,
                this.random.nextGaussian() * 0.0075 * rapidez).scale(rapidez);
        this.setDeltaMovement(rumo);
        this.vira(rumo);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    public static ThrownRelicEntity sickle(Level level, LivingEntity quem, double rapidez) {
        return new ThrownRelicEntity(ArcanaEntities.THROWN_SICKLE, level, quem, rapidez);
    }

    public static ThrownRelicEntity arm(Level level, LivingEntity quem, double rapidez) {
        return new ThrownRelicEntity(ArcanaEntities.WINTER_ARM, level, quem, rapidez);
    }

    /** A relíquia que o jogador atirou, que volta para ele como saiu, com nome e encantos. */
    public ThrownRelicEntity carrying(ItemStack coisa) {
        this.levando = coisa.copy();
        return this;
    }

    public boolean isArm() {
        return this.getType() == ArcanaEntities.WINTER_ARM;
    }

    private void vira(Vec3 rumo) {
        this.setYRot((float) (Mth.atan2(rumo.x, rumo.z) * Mth.RAD_TO_DEG));
        this.setXRot((float) (Mth.atan2(rumo.y, rumo.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    public @Nullable LivingEntity thrower() {
        if (this.dono == null && this.quem != null && this.level() instanceof ServerLevel level
                && level.getEntity(this.quem) instanceof LivingEntity achou) {
            this.dono = achou;
        }
        return this.dono;
    }

    /** Quando o braço agarra alguém, só para as provas. */
    public @Nullable Entity held() {
        return this.preso;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity dono = this.thrower();
        if (dono == null || dono.isRemoved()) {
            // quem atirou saiu do mundo: a relíquia cai onde a arma estava, para não se perder
            if (this.doJogador) level.addFreshEntity(new ItemEntity(level, this.getX(), this.getY(), this.getZ(), this.relíquia(level)));
            this.discard();
            return;
        }
        int fim = 120;
        if (this.tickCount >= fim) {
            this.chega(level, dono);
            return;
        }
        if (dono instanceof NatureGuardianEntity natureza) natureza.setHasSickle(false);
        if (!this.levouBraço && dono instanceof WinterGuardianEntity inverno) {
            inverno.launchOneArm();
            this.levouBraço = true;
        }

        Vec3 anda = this.getDeltaMovement();
        Vec3 de = this.position();
        Vec3 para = de.add(anda);
        int idade = this.tickCount;
        EntityHitResult bicho = ProjectileUtil.getEntityHitResult(level, this, de, para,
                this.getBoundingBox().expandTowards(anda).inflate(1.0),
                e -> e.isPickable() && (e != dono || idade >= 25), 0.3f);
        if (bicho != null) this.acerta(level, dono, bicho.getEntity());
        else if (!this.isArm() && dono instanceof Player) this.colhe(level, dono);

        this.setPos(para);
        this.vira(anda);
        this.setYRot(Mth.rotLerp(this.isArm() ? 0.4f : 0.2f, this.yRotO, this.getYRot()));
        this.setXRot(Mth.rotLerp(this.isArm() ? 0.4f : 0.2f, this.xRotO, this.getXRot()));

        int meia = this.isArm() ? 80 : 40;
        if (this.tickCount > 30 && this.tickCount < meia) {
            this.setDeltaMovement(anda.scale(0.8));
        } else if (this.tickCount > meia) {
            double alvoY = this.isArm() ? dono.getEyeY() : dono.getY();
            double dx = this.getX() - dono.getX(), dz = this.getZ() - dono.getZ(), dy = this.getY() - alvoY;
            double ângulo = Math.atan2(dz, dx);
            double rapidez = Math.min((this.tickCount - meia) / 10.0, this.volta);
            float sobe = (float) -Math.atan2(dy, Math.sqrt(dx * dx + dz * dz));
            this.setDeltaMovement(-Math.cos(ângulo) * rapidez, Math.sin(sobe) * rapidez, -Math.sin(ângulo) * rapidez);
            if (this.preso != null && this.preso.isAlive()) {
                this.preso.teleportTo(this.getX(), this.getY() - this.preso.getBbHeight() / 2.0 + 1.2, this.getZ());
                this.preso.setDeltaMovement(this.getDeltaMovement());
                this.preso.resetFallDistance();
            }
            if (this.distanceToSqr(dono) < (this.isArm() ? 9.0 : 1.2)) this.chega(level, dono);
        }
    }

    /** O {@code HitObject} das duas. */
    private void acerta(ServerLevel level, LivingEntity dono, Entity quem) {
        if (!(quem instanceof LivingEntity vivo) || vivo == dono) return;
        if (this.isArm()) {
            if (this.preso != null) return;
            vivo.hurtServer(level, level.damageSources().mobAttack(dono), 3.0f);
            this.preso = vivo;
            this.tickCount = 80;
            ArcanaMobs.setMana(vivo, ArcanaMobs.mana(vivo) - ArcanaMobs.maxMana(vivo) * 0.1f);
            vivo.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2), dono);
            vivo.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 2), dono);
            vivo.addEffect(new MobEffectInstance(ArcanaEffects.FROST_SLOW, 60, 2), dono);
            return;
        }
        if (!this.feridos.add(vivo.getId())) return;
        if (dono instanceof Player) {
            if (vivo instanceof Player outro && dono instanceof Player gente && !gente.canHarmPlayer(outro)) return;
            vivo.hurtServer(level, GuardianGoals.Kind.CACTUS.source(dono), 10.0f);
        } else {
            vivo.hurtServer(level, GuardianGoals.Kind.CACTUS.source(dono), 12.0f);
        }
    }

    /** A foice do jogador colhe as folhas, as flores e as plantações a um bloco de onde passa. */
    private void colhe(ServerLevel level, LivingEntity dono) {
        BlockPos aqui = this.blockPosition();
        for (BlockPos onde : BlockPos.betweenClosed(aqui.offset(-1, -1, -1), aqui.offset(1, 1, 1))) {
            BlockState estado = level.getBlockState(onde);
            if ((estado.is(BlockTags.LEAVES) || estado.is(BlockTags.FLOWERS) || estado.is(BlockTags.CROPS))
                    && (!(dono instanceof Player gente) || gente.mayBuild())) {
                level.destroyBlock(onde, true, dono);
            }
        }
    }

    private ItemStack relíquia(ServerLevel level) {
        if (!this.levando.isEmpty()) return this.levando.copy();
        Item qual = this.isArm() ? ArcanaItems.WINTER_GUARDIAN_ARM : ArcanaItems.NATURE_GUARDIAN_SCYTHE;
        return ArcanaItems.soulbound(qual, level.registryAccess());
    }

    /** O {@code setDead}: a arma volta para quem a atirou. */
    private void chega(ServerLevel level, LivingEntity dono) {
        if (dono instanceof NatureGuardianEntity natureza) {
            natureza.setHasSickle(true);
        } else if (dono instanceof WinterGuardianEntity inverno) {
            inverno.returnOneArm();
        } else if (dono instanceof Player gente) {
            ItemStack volta = this.relíquia(level);
            if (!gente.isAlive() || !gente.getInventory().add(volta)) {
                level.addFreshEntity(new ItemEntity(level, this.getX(), this.getY(), this.getZ(), volta));
            }
        }
        if (this.preso != null) this.preso.setDeltaMovement(Vec3.ZERO);
        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float quanto) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
    }
}
