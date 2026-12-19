package net.thaumcraft.arcana.boss;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaDamage;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>redemoinho</b> do Guardião do Ar ({@code EntityWhirlwind}): voa atrás do jogador mais perto (a até oito
 * blocos; sem ninguém, vagueia) e some em sete segundos.
 *
 * <p>Quem ele toca leva dois de vento e é jogado para cima; e uma vez em dez ele arranca uma peça da armadura, que
 * vai para o inventário ou cai no chão. Cada jogador só é tocado uma vez por segundo. Nada o fere.
 */
public class WhirlwindEntity extends Entity {
    /** O quanto ele anda por batida. */
    private static final double PASSO = 0.25;

    private final Map<UUID, Integer> esperas = new HashMap<>();
    private @Nullable Vec3 rumo;
    private @Nullable LivingEntity dono;

    public WhirlwindEntity(EntityType<? extends WhirlwindEntity> tipo, Level level) {
        super(tipo, level);
        this.setNoGravity(true);
    }

    public void setOwner(LivingEntity quem) {
        this.dono = quem;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getX() + this.random.nextGaussian() * 0.4,
                        this.getY() + this.random.nextDouble() * 1.5, this.getZ() + this.random.nextGaussian() * 0.4, 0.0, 0.05, 0.0);
            }
            return;
        }
        if (this.tickCount > 140) {
            this.discard();
            return;
        }
        if (this.rumo == null || this.position().distanceToSqr(this.rumo) < 2.0) this.novoRumo();
        Vec3 falta = this.rumo.subtract(this.position());
        Vec3 anda = falta.lengthSqr() > PASSO * PASSO ? falta.normalize().scale(PASSO) : falta;
        this.setDeltaMovement(anda);
        this.move(MoverType.SELF, anda);
        this.esperas.replaceAll((quem, falta2) -> Math.max(0, falta2 - 1));
    }

    /** O jogador mais perto, se estiver a oito blocos; senão, um ponto qualquer a cinco blocos. */
    private void novoRumo() {
        Player perto = this.level().getNearestPlayer(this, 8.0);
        if (perto != null && !perto.isSpectator()) {
            this.rumo = perto.position();
        } else {
            this.rumo = this.position().add(this.random.nextInt(10) - 5, 0.0, this.random.nextInt(10) - 5);
        }
    }

    @Override
    public void playerTouch(Player quem) {
        if (!(this.level() instanceof ServerLevel level) || quem.isSpectator()) return;
        if (this.esperas.getOrDefault(quem.getUUID(), 0) > 0) return;
        if (this.random.nextInt(100) < 10) this.arranca(level, quem);
        DamageSource vento = this.dono != null ? ArcanaDamage.wind(level, this.dono) : level.damageSources().generic();
        quem.hurtServer(level, vento, 2.0f);
        quem.push(this.random.nextFloat() * 0.2, 0.8, this.random.nextFloat() * 0.2);
        quem.needsSync = true;
        quem.resetFallDistance();
        this.esperas.put(quem.getUUID(), 20);
    }

    /** Uma das quatro peças da armadura, ao acaso: vai para o inventário, ou para o chão se não couber. */
    private void arranca(ServerLevel level, Player quem) {
        EquipmentSlot[] peças = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        EquipmentSlot qual = peças[this.random.nextInt(4)];
        ItemStack peça = quem.getItemBySlot(qual);
        if (peça.isEmpty()) return;
        ItemStack copia = peça.copy();
        quem.setItemSlot(qual, ItemStack.EMPTY);
        if (!quem.getInventory().add(copia)) {
            ItemEntity cai = new ItemEntity(level, quem.getX(), quem.getY(), quem.getZ(), copia);
            cai.setDeltaMovement(this.random.nextDouble() * 0.2 - 0.1, this.random.nextDouble() * 0.2 - 0.1, this.random.nextDouble() * 0.2 - 0.1);
            level.addFreshEntity(cai);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        return false;
    }

    @Override
    public boolean isPushable() {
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
