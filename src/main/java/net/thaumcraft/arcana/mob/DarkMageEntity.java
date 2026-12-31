package net.thaumcraft.arcana.mob;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.mob.ArcanaMobs.MageSpell;
import org.jspecify.annotations.Nullable;

/**
 * O <b>Mago das Trevas</b>: o {@code EntityDarkMage}. Nasce como o da Luz, mas é monstro: ataca quem joga, os
 * Magos da Luz e qualquer bicho vivo que não seja morto-vivo nem outro Mago das Trevas.
 *
 * <p>O livro na mão diz o ataque: o tomo de Raio lança o fraco (Dano Mágico), o de Fogo o normal (Fogo e
 * Ignição), o comum o forte (Raio e Repulsão). Feito do ovo, tem nível de 10 a 29; nascido sozinho, o original
 * o deixava no nível 5.
 */
public class DarkMageEntity extends Monster implements ManaHolder {
    private static final EntityDataAccessor<Integer> PELE =
            SynchedEntityData.defineId(DarkMageEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIVRO =
            SynchedEntityData.defineId(DarkMageEntity.class, EntityDataSerializers.INT);
    private int nível;
    private float mana;

    public DarkMageEntity(EntityType<? extends DarkMageEntity> tipo, Level level) {
        super(tipo, level);
        if (!level.isClientSide()) this.entityData.set(PELE, this.random.nextInt(10) + 1);
        this.setMagicLevel(10 + this.random.nextInt(20));
        Mages.segura(this, Affinity.LIGHTNING);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.ARMOR, 5.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PELE, 1);
        builder.define(LIVRO, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FleeVortexGoal(this, 10.0, 0.4, 0.5));
        this.goalSelector.addGoal(2, new RangedSpellGoal(this, 0.4, 160, MageSpell.DARK_AUGMENTED.spell(), () -> this.livro() == 2));
        this.goalSelector.addGoal(3, new RangedSpellGoal(this, 0.4, 80, MageSpell.DARK_NORMAL.spell(), () -> this.livro() == 1));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, 0.4, 40, MageSpell.DARK_DIMINISHED.spell()));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.4));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, LightMageEntity.class, 8.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LightMageEntity.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (alvo, level) -> !(alvo instanceof DarkMageEntity) && !alvo.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)));
    }

    public int pele() {
        return this.entityData.get(PELE);
    }

    public int livro() {
        return this.entityData.get(LIVRO);
    }

    public void setLivro(int qual) {
        this.entityData.set(LIVRO, qual);
        Mages.segura(this, qual == 0 ? Affinity.LIGHTNING : qual == 1 ? Affinity.FIRE : Affinity.NONE);
    }

    @Override
    public int magicLevel() {
        return this.nível;
    }

    public void setMagicLevel(int nível) {
        this.nível = nível;
        this.mana = this.maxMana();
    }

    @Override
    public float mana() {
        return this.mana;
    }

    @Override
    public void setMana(float quanto) {
        this.mana = Math.max(0.0f, Math.min(quanto, this.maxMana()));
    }

    /** Nascido sozinho: nível 5 e o livro pela média de quem joga perto, como no original. */
    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificuldade, EntitySpawnReason razão,
                                                  @Nullable SpawnGroupData grupo) {
        if (razão == EntitySpawnReason.NATURAL || razão == EntitySpawnReason.CHUNK_GENERATION || razão == EntitySpawnReason.STRUCTURE) {
            this.setMagicLevel(5);
            this.setLivro(Mages.livro(this.random, ArcanaMobs.averageNearbyLevel(level, this.blockPosition())));
        }
        return super.finalizeSpawn(level, dificuldade, razão, grupo);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putInt("am2_dm_skin", this.pele());
        saída.putInt("am2_dm_book", this.livro());
        saída.putInt("magic_level", this.nível);
        saída.putFloat("mana", this.mana);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.entityData.set(PELE, entrada.getIntOr("am2_dm_skin", 1));
        this.setLivro(entrada.getIntOr("am2_dm_book", 0));
        this.nível = entrada.getIntOr("magic_level", 10);
        this.mana = entrada.getFloatOr("mana", this.maxMana());
    }
}
