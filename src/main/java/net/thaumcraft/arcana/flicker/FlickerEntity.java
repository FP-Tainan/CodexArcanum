package net.thaumcraft.arcana.flicker;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * O <b>Flicker</b>: o {@code EntityFlicker} do Ars Magica 2.
 *
 * <p>Um bichinho de uma afinidade só, que voa à toa perto de onde nasceu e some ao menor susto: quem chega a
 * cinco blocos dele faz ele piscar e sumir, a não ser que ele esteja sob dois efeitos ou mais (com um só,
 * ainda escapa em dez por cento das vezes). Quem bate nele também o espanta. Some sozinho no meio da noite.
 *
 * <p>Pega-se com o <b>Jarro de Flicker</b> vazio, clicando nele. Um jarro cheio só o espanta.
 *
 * <p>No original ele não nasce sozinho no mundo (a entrada de nascimento existe e nunca é usada). Vem da
 * <b>Isca de Flicker</b> e, uma vez em cem, de um Enderman que se teletransporta.
 */
public class FlickerEntity extends AmbientCreature {
    private static final EntityDataAccessor<Integer> AFFINITY =
            SynchedEntityData.defineId(FlickerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> STARTLED =
            SynchedEntityData.defineId(FlickerEntity.class, EntityDataSerializers.BOOLEAN);

    /** Quem chega mais perto que isso o assusta. */
    public static final double SCARE_DISTANCE_SQ = 25.0;
    /** Velocidade do voo, em blocos por batida. */
    public static final double SPEED = 0.2;
    /** A chance de um Enderman deixar um Flicker do Ender ao se teletransportar. */
    public static final double ENDER_CHANCE = 0.01;

    private @Nullable Vec3 target;
    private int startledTicks;

    public FlickerEntity(EntityType<? extends FlickerEntity> tipo, Level level) {
        super(tipo, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return AmbientCreature.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0);
    }

    /** Um Flicker daquela afinidade, onde se pede. */
    public static FlickerEntity spawn(ServerLevel level, Vec3 onde, Affinity qual) {
        FlickerEntity bicho = new FlickerEntity(ArcanaEntities.FLICKER, level);
        bicho.setAffinity(qual);
        bicho.snapTo(onde.x, onde.y, onde.z, level.getRandom().nextFloat() * 360.0f, 0.0f);
        level.addFreshEntity(bicho);
        return bicho;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder dados) {
        super.defineSynchedData(dados);
        dados.define(AFFINITY, Affinity.ARCANE.ordinal());
        dados.define(STARTLED, false);
    }

    public Affinity affinity() {
        int qual = this.entityData.get(AFFINITY);
        Affinity[] todas = Affinity.values();
        return qual > 0 && qual < todas.length ? todas[qual] : Affinity.ARCANE;
    }

    public void setAffinity(Affinity qual) {
        this.entityData.set(AFFINITY, (qual == null || qual == Affinity.NONE ? Affinity.ARCANE : qual).ordinal());
    }

    public boolean isStartled() {
        return this.entityData.get(STARTLED);
    }

    // ------------------------------------------------------------------ de onde ele é

    /**
     * A afinidade de um Flicker que nasce ali, pela conta do {@code getCanSpawnHere} do original: o bioma diz
     * algumas, abaixo da altura 55 vale Terra, debaixo do céu vale Ar, e a chuva, metade das vezes, troca tudo
     * por Raio. Em dez por cento das vezes sai Vida, seja onde for.
     *
     * @return {@code null} se o lugar não diz nenhuma
     */
    public static @Nullable Affinity affinityFor(ServerLevel level, BlockPos onde, RandomSource sorte) {
        List<Affinity> valem = new ArrayList<>();
        Holder<Biome> bioma = level.getBiome(onde);
        if (bioma.is(ConventionalBiomeTags.IS_END)) valem.add(Affinity.ENDER);
        if (bioma.is(ConventionalBiomeTags.IS_FOREST) || bioma.is(ConventionalBiomeTags.IS_CONIFEROUS_TREE)
                || bioma.is(ConventionalBiomeTags.IS_JUNGLE)) valem.add(Affinity.NATURE);
        if (bioma.is(ConventionalBiomeTags.IS_COLD) || bioma.is(ConventionalBiomeTags.IS_SNOWY)) valem.add(Affinity.ICE);
        if (bioma.is(ConventionalBiomeTags.IS_MAGICAL)) valem.add(Affinity.ARCANE);
        if (bioma.is(ConventionalBiomeTags.IS_NETHER)) valem.add(Affinity.FIRE);
        // no original o oceano cai direto no caso da água, sem parar: dá Raio e Água
        if (bioma.is(ConventionalBiomeTags.IS_OCEAN)) valem.add(Affinity.LIGHTNING);
        if (bioma.is(ConventionalBiomeTags.IS_OCEAN) || bioma.is(ConventionalBiomeTags.IS_SWAMP)
                || bioma.is(ConventionalBiomeTags.IS_RIVER) || bioma.is(ConventionalBiomeTags.IS_WET)
                || bioma.is(ConventionalBiomeTags.IS_BEACH)) valem.add(Affinity.WATER);
        if (onde.getY() < 55) valem.add(Affinity.EARTH);
        if (level.canSeeSky(onde)) valem.add(Affinity.AIR);
        if (level.isRainingAt(onde.above(2)) || (level.isRaining() && level.canSeeSky(onde))) {
            if (sorte.nextBoolean()) {
                valem.clear();
                valem.add(Affinity.LIGHTNING);
            }
        }
        if (valem.isEmpty()) return null;
        if (sorte.nextDouble() < 0.1) return Affinity.LIFE;
        return valem.get(sorte.nextInt(valem.size()));
    }

    // ------------------------------------------------------------------ o voo

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel servidor)) {
            this.clientParticles();
            return;
        }

        // some no meio da noite
        long hora = servidor.getOverworldClockTime() % 24000L;
        if (hora >= 18500L && hora <= 18600L) {
            this.discard();
            return;
        }

        if (this.isStartled()) {
            if (++this.startledTicks > 10) this.flick();
            return;
        }
        if (this.tickCount > 100 && this.playerClose(servidor)) {
            int efeitos = this.getActiveEffects().size();
            if (efeitos == 0 || (efeitos == 1 && this.random.nextDouble() < 0.1)) {
                this.entityData.set(STARTLED, true);
            }
        }
    }

    /** Alguém a cinco blocos, no original o primeiro jogador que estiver perto. */
    private boolean playerClose(ServerLevel level) {
        for (Player quem : level.players()) {
            if (quem.distanceToSqr(this) < SCARE_DISTANCE_SQ && !quem.isSpectator()) {
                // o primeiro que estiver perto decide; com a Isca de Flicker no peito, ele não assusta
                return !net.thaumcraft.arcana.armor.Imbuements.wears(quem, net.minecraft.world.entity.EquipmentSlot.CHEST,
                        net.thaumcraft.arcana.armor.Imbuement.FLICKER_LURE);
            }
        }
        return false;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if ((this.target == null || this.tickCount % 200 == 0) && this.random.nextDouble() < 0.1) {
            this.target = this.pickTarget(level);
        }
        if (this.target == null) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        Vec3 aqui = this.position();
        if (aqui.distanceToSqr(this.target) < 1.0) {
            this.target = null;
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        Vec3 rumo = this.target.subtract(aqui).normalize();
        float giro = (float) (Mth.atan2(rumo.z, rumo.x) * (180.0 / Math.PI)) - 90.0f;
        this.setYRot(giro);
        this.yBodyRot = giro;
        this.yHeadRot = giro;
        float inclina = rumo.y < 0.0 ? (float) (70.0 * rumo.y) : 0.0f;
        this.setXRot(Mth.approachDegrees(this.getXRot(), inclina, 30.0f));
        this.setDeltaMovement(rumo.scale(SPEED));
    }

    /** Para onde ir: cada afinidade tem o seu andar, como no {@code pickNewTargetPosition} do original. */
    private Vec3 pickTarget(ServerLevel level) {
        RandomSource sorte = this.random;
        double x = this.getX() - 5.0 + sorte.nextInt(10);
        double z = this.getZ() - 5.0 + sorte.nextInt(10);
        switch (this.affinity()) {
            case WATER -> {
                Vec3 ponto = null;
                for (int i = 0; i < 5; i++) {
                    ponto = new Vec3(this.getX() - 5.0 + sorte.nextInt(10), this.getY() - 5.0 + sorte.nextInt(10),
                            this.getZ() - 5.0 + sorte.nextInt(10));
                    if (level.getFluidState(BlockPos.containing(ponto)).is(FluidTags.WATER)) break;
                }
                return ponto;
            }
            case AIR -> {
                return new Vec3(x, this.groundBelow(level) + 10 + sorte.nextInt(15), z);
            }
            case EARTH -> {
                return new Vec3(x, this.groundBelow(level) + 1, z);
            }
            default -> {
                return new Vec3(x, this.groundBelow(level) + 3 + sorte.nextInt(5), z);
            }
        }
    }

    /** O primeiro ar acima do chão debaixo dele. */
    private int groundBelow(ServerLevel level) {
        BlockPos.MutableBlockPos onde = this.blockPosition().mutable();
        while (onde.getY() > level.getMinY() && level.isEmptyBlock(onde)) onde.move(0, -1, 0);
        while (onde.getY() < level.getMaxY() && !level.isEmptyBlock(onde)) onde.move(0, 1, 0);
        return onde.getY();
    }

    /** Pisca e some, numa nuvem da cor dele. */
    public void flick() {
        if (this.level() instanceof ServerLevel servidor && !this.isRemoved()) {
            servidor.sendParticles(new DustParticleOptions(this.affinity().color, 1.0f),
                    this.getX(), this.getY() + 0.25, this.getZ(), 20, 0.3, 0.3, 0.3, 0.05);
            this.discard();
        }
    }

    private void clientParticles() {
        if (this.random.nextInt(10) >= 3) return;
        float tamanho = this.affinity() == Affinity.EARTH ? 0.4f : 0.7f;
        this.level().addParticle(new DustParticleOptions(this.affinity().color, tamanho),
                this.getX() + (this.random.nextDouble() - 0.5) * 0.5,
                this.getY() + this.random.nextDouble() * 0.5,
                this.getZ() + (this.random.nextDouble() - 0.5) * 0.5, 0.0, 0.0, 0.0);
    }

    // ------------------------------------------------------------------ o jarro

    @Override
    protected InteractionResult mobInteract(Player quem, InteractionHand mão) {
        ItemStack jarro = quem.getItemInHand(mão);
        if (jarro.is(ArcanaItems.FLICKER_JAR)) {
            if (this.level() instanceof ServerLevel && !this.isRemoved()) {
                this.discard();
                jarro.consume(1, quem);
                ItemStack cheio = new ItemStack(ArcanaItems.FLICKER_JARS.get(this.affinity()));
                if (!quem.getInventory().add(cheio)) quem.drop(cheio, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            return InteractionResult.SUCCESS;
        }
        if (ArcanaItems.FLICKER_JARS.containsValue(jarro.getItem())) {
            this.flick();
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(quem, mão);
    }

    // ------------------------------------------------------------------ o resto

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource fonte, float quanto) {
        // bater nele não fere: espanta
        this.flick();
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity outro) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean causeFallDamage(double queda, float fator, DamageSource fonte) {
        return false;
    }

    @Override
    protected void checkFallDamage(boolean noChão, BlockState embaixo, BlockPos onde) {
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    /** No original ele morre quando o pedaço do mundo descarrega: não se guarda. */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putInt("flicker_type", this.entityData.get(AFFINITY));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.entityData.set(AFFINITY, entrada.getIntOr("flicker_type", Affinity.ARCANE.ordinal()));
    }

}
