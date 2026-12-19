package net.thaumcraft.arcana.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * O <b>Ajudante das Sombras</b>: o {@code EntityShadowHelper}.
 *
 * <p>Uma cópia de quem fez a Aura do Outro Mundo, translúcida. Ele não luta nem foge: anda até o baú que a Aura
 * mandou, abre, tira uma coisa, espera um segundo, leva ao poço do altar, joga, espera mais um segundo e pede a
 * próxima. Na vez do Etherium, vai até a alavanca e a liga. Na mão leva um papel quando não leva nada.
 *
 * <p>Ele <b>não se guarda</b>: o altar a que serve não vai junto, e ao carregar o mundo ele some. Some também
 * quando o altar dorme e quando a Aura fica sem Etherium — e o que levava some com ele, como no original.
 */
public class ShadowHelperEntity extends PathfinderMob {
    /** De quem é a cara: o nome, de que sai a pele. */
    private static final EntityDataAccessor<String> DONO =
            SynchedEntityData.defineId(ShadowHelperEntity.class, EntityDataSerializers.STRING);
    /** O passo: um pouco mais rápido do que um zumbi. */
    public static final double PASSO = 0.3;
    /** Quanto espera no baú, no poço e na alavanca. */
    public static final int WAIT = 20;

    private @Nullable BlockPos altar;
    private @Nullable BlockPos target;
    private ItemStack wanted = ItemStack.EMPTY;
    private boolean lever;

    public ShadowHelperEntity(EntityType<? extends ShadowHelperEntity> type, Level level) {
        super(type, level);
        this.getNavigation().setCanOpenDoors(true);
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.PAPER));
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, PASSO)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DONO, "");
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(2, new Spellmaking(this));
    }

    // ------------------------------------------------------------------ o que ele sabe

    public String owner() {
        return this.entityData.get(DONO);
    }

    public void setOwner(String nome) {
        this.entityData.set(DONO, nome == null ? "" : nome);
    }

    public @Nullable BlockPos altar() {
        return this.altar;
    }

    public void setAltar(BlockPos onde) {
        this.altar = onde.immutable();
    }

    /** Onde ele joga: dois blocos abaixo do altar, no meio do poço. */
    public @Nullable BlockPos dropoff() {
        return this.altar == null ? null : this.altar.below(2);
    }

    public boolean hasTask() {
        return this.target != null;
    }

    public @Nullable BlockPos target() {
        return this.target;
    }

    public ItemStack wanted() {
        return this.wanted;
    }

    public boolean leverTask() {
        return this.lever;
    }

    /** Buscar uma coisa num baú. */
    public void setFetchTask(BlockPos baú, ItemStack coisa) {
        this.target = baú.immutable();
        this.wanted = coisa.copyWithCount(1);
        this.lever = false;
    }

    /** Ligar a alavanca do altar. */
    public void setLeverTask(BlockPos alavanca) {
        this.target = alavanca.immutable();
        this.wanted = ItemStack.EMPTY;
        this.lever = true;
    }

    void clearTask() {
        this.target = null;
        this.wanted = ItemStack.EMPTY;
        this.lever = false;
        this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
    }

    // ------------------------------------------------------------------ viver e sumir

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel servidor) {
            if (this.altar == null || !(servidor.getBlockEntity(this.altar) instanceof CraftingAltarBlockEntity dele)
                    || !dele.crafting()) {
                this.unSummon();
            }
        } else if (this.tickCount == 1) {
            this.puff();
        }
    }

    /** O {@code unSummon}: some numa nuvem, e o que levava some junto. */
    public void unSummon() {
        if (this.isRemoved()) return;
        if (this.level() instanceof ServerLevel servidor) {
            servidor.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.0, this.getZ(), 25, 0.5, 0.5, 0.5, 0.02);
            servidor.playSound(null, this.blockPosition(), ArcanaMobSounds.ALTAR_CREATE_SPELL, SoundSource.NEUTRAL, 1.0f, 1.0f);
        }
        this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        this.discard();
    }

    private void puff() {
        for (int i = 0; i < 20; i++) {
            this.level().addParticle(ParticleTypes.WITCH, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5),
                    0.0, 0.05, 0.0);
        }
    }

    /** Morto, ele não deixa nada: nem o que levava. */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource fonte, boolean deJogador) {
    }

    @Override
    protected void dropEquipment(ServerLevel level) {
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource fonte) {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public boolean removeWhenFarAway(double distância) {
        return false;
    }

    // o altar dele não se guarda: carregado de novo, o Ajudante some na primeira batida
    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putString("mimic", this.owner());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.setOwner(entrada.getStringOr("mimic", ""));
    }

    // ------------------------------------------------------------------ o trabalho

    /** O {@code EntityAISpellmaking}. */
    static final class Spellmaking extends Goal {
        private static final double NEAR = 4.0;
        /** Se o caminho não leva a lugar nenhum, ele desiste e pede outra vez. */
        private static final int GIVE_UP = 600;

        private final ShadowHelperEntity sombra;
        private int state;
        private int wait;
        private int ticks;

        Spellmaking(ShadowHelperEntity sombra) {
            this.sombra = sombra;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.sombra.hasTask();
        }

        @Override
        public boolean canContinueToUse() {
            return this.sombra.hasTask();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.state = 0;
            this.wait = 0;
            this.ticks = 0;
        }

        @Override
        public void stop() {
            this.sombra.getNavigation().stop();
            this.state = 0;
            this.wait = 0;
        }

        private void done() {
            this.sombra.clearTask();
        }

        private boolean near(BlockPos onde) {
            return this.sombra.distanceToSqr(Vec3.atCenterOf(onde)) < NEAR;
        }

        private void walk(BlockPos onde) {
            if (this.sombra.getNavigation().isDone()) {
                this.sombra.getNavigation().moveTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 1.0);
            }
        }

        @Override
        public void tick() {
            if (!(this.sombra.level() instanceof ServerLevel level)) return;
            BlockPos alvo = this.sombra.target();
            if (alvo == null) return;
            if (++this.ticks > GIVE_UP) {
                // perdido: larga o que levava no chão e pede outra vez
                ItemStack mão = this.sombra.getMainHandItem();
                if (!mão.isEmpty() && !mão.is(Items.PAPER)) this.sombra.spawnAtLocation(level, mão.copy());
                this.done();
                return;
            }
            this.sombra.getLookControl().setLookAt(Vec3.atCenterOf(this.state == 1 && !this.sombra.leverTask()
                    && this.sombra.dropoff() != null ? this.sombra.dropoff() : alvo));
            if (this.sombra.leverTask()) {
                this.tickLever(level, alvo);
            } else {
                this.tickFetch(level, alvo);
            }
        }

        private void tickLever(ServerLevel level, BlockPos alavanca) {
            BlockState dela = level.getBlockState(alavanca);
            if (!(dela.getBlock() instanceof LeverBlock puxa)) {
                this.done();
                return;
            }
            if (this.state == 0) {
                if (dela.getValue(LeverBlock.POWERED)) {
                    this.done();
                    return;
                }
                if (this.near(alavanca)) {
                    this.sombra.getNavigation().stop();
                    puxa.pull(dela, level, alavanca, null);
                    this.sombra.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    this.state = 1;
                    this.wait = 0;
                } else {
                    this.walk(alavanca);
                }
            } else if (++this.wait >= WAIT) {
                this.done();
            }
        }

        private void tickFetch(ServerLevel level, BlockPos baúOnde) {
            BlockPos poço = this.sombra.dropoff();
            if (poço == null) {
                this.done();
                return;
            }
            switch (this.state) {
                case 0 -> {
                    if (!this.near(baúOnde)) {
                        this.walk(baúOnde);
                        return;
                    }
                    this.sombra.getNavigation().stop();
                    if (!(level.getBlockEntity(baúOnde) instanceof Container baú)) {
                        this.done();
                        return;
                    }
                    lid(level, baúOnde, true);
                    if (!take(baú, this.sombra.wanted())) {
                        lid(level, baúOnde, false);
                        this.done();
                        return;
                    }
                    this.sombra.setItemInHand(InteractionHand.MAIN_HAND, this.sombra.wanted().copy());
                    this.sombra.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    this.state = 1;
                    this.wait = 0;
                }
                case 1 -> {
                    if (this.wait < WAIT) {
                        if (++this.wait == WAIT) lid(level, baúOnde, false);
                        return;
                    }
                    if (!this.near(poço)) {
                        this.walk(poço);
                        return;
                    }
                    this.sombra.getNavigation().stop();
                    ItemEntity cai = new ItemEntity(level, this.sombra.getX(), this.sombra.getY() + 0.5, this.sombra.getZ(),
                            this.sombra.getMainHandItem().copy(), 0.0, 0.0, 0.0);
                    level.addFreshEntity(cai);
                    this.sombra.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
                    this.sombra.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                    this.state = 2;
                    this.wait = 0;
                }
                default -> {
                    if (++this.wait >= WAIT) this.done();
                }
            }
        }

        /** Tira uma coisa igual à pedida do baú. */
        private static boolean take(Container baú, ItemStack quer) {
            for (int i = 0; i < baú.getContainerSize(); i++) {
                ItemStack pilha = baú.getItem(i);
                if (!pilha.isEmpty() && ItemStack.isSameItemSameComponents(pilha, quer)) {
                    baú.removeItem(i, 1);
                    baú.setChanged();
                    return true;
                }
            }
            return false;
        }

        /** A tampa do baú: abre quando ele chega, fecha quando ele sai. */
        private static void lid(ServerLevel level, BlockPos onde, boolean abre) {
            BlockState feitio = level.getBlockState(onde);
            if (feitio.getBlock() instanceof ChestBlock) level.blockEvent(onde, feitio.getBlock(), 1, abre ? 1 : 0);
        }
    }
}
