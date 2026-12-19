package net.thaumcraft.arcana.boss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Trenó do Ar</b> ({@code EntityAirSled}): as duas bolas que o Guardião do Ar tinha no lugar das pernas, que
 * levam quem sobe nelas.
 *
 * <p>Com alguém em cima, ele vai para onde o montador olha, subindo e descendo com o olhar; de lado vai à metade
 * e para trás, a um quarto. Sozinho, ele desce devagar até o chão. Agachado, o clique o desfaz e devolve o item.
 * Nada o fere: um golpe só derruba quem está em cima.
 */
public class AirSledEntity extends Mob {
    public AirSledEntity(EntityType<? extends AirSledEntity> tipo, Level level) {
        super(tipo, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected InteractionResult mobInteract(Player quem, InteractionHand mão) {
        if (this.isVehicle() && this.getFirstPassenger() != quem) return InteractionResult.PASS;
        if (this.level() instanceof ServerLevel level) {
            if (quem.isSecondaryUseActive()) {
                this.discard();
                level.addFreshEntity(new ItemEntity(level, this.getX(), this.getY(), this.getZ(),
                        ArcanaItems.soulbound(ArcanaItems.AIR_SLED, level.registryAccess())));
            } else {
                quem.startRiding(this);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player quem ? quem : null;
    }

    @Override
    protected void tickRidden(Player quem, Vec3 entrada) {
        super.tickRidden(quem, entrada);
        this.setRot(quem.getYRot(), quem.getXRot() * 0.5f);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player quem, Vec3 entrada) {
        float frente = quem.zza <= 0.0f ? quem.zza * 0.25f : quem.zza;
        return new Vec3(quem.xxa * 0.5f, 0.0, frente);
    }

    /** O {@code moveEntityWithHeading} do original, com o montador ou sem ele. */
    @Override
    public void travel(Vec3 entrada) {
        Vec3 anda = this.getDeltaMovement();
        if (this.getControllingPassenger() instanceof Player) {
            double frente = entrada.z * 0.06;
            double lado = entrada.x;
            float giro = this.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD;
            float sobe = this.getXRot() * net.minecraft.util.Mth.DEG_TO_RAD;
            if (lado != 0.0) {
                double s = Math.sin(giro), c = Math.cos(giro);
                anda = anda.add((lado * c - frente * s) * 0.06, 0.0, (frente * c + lado * s) * 0.06);
            }
            anda = anda.add(-Math.sin(giro) * frente, -Math.sin(sobe) * frente, Math.cos(giro) * frente);
        } else {
            double cai = !this.onGround() && !this.isInWater() ? -0.1 : 0.0;
            anda = new Vec3(anda.x * 0.7, cai, anda.z * 0.7);
        }
        this.move(MoverType.SELF, anda);
        this.setDeltaMovement(anda.scale(0.91));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
        this.ejectPassengers();
        return false;
    }

    @Override
    public boolean causeFallDamage(double distância, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distância) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
