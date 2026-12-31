package net.thaumcraft.arcana.mob;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.ManaLinks;
import net.thaumcraft.arcana.SummonFollowOwnerGoal;
import net.thaumcraft.arcana.Summons;
import net.thaumcraft.arcana.Talents;
import net.thaumcraft.arcana.mob.ArcanaMobs.MageSpell;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/**
 * O <b>Mago da Luz</b>: o {@code EntityLightMage}. Mora numa torre de mago, com o nível e o livro pela média de quem
 * joga por perto; briga com os Magos das Trevas, as gosmas e os monstros (menos creeper), e foge do Vórtice de Mana.
 *
 * <p>O livro na mão diz o ataque: o tomo de Água lança o fraco (Dano Físico), o de Gelo o normal (Gelo e
 * Lentidão), o de Ar o forte (Dano Mágico e Cegueira). Quem sabe o <b>Bando de Magos I</b> e tem cinco níveis a
 * mais que ele o chama para o bando com a mão; com o <b>Bando de Magos II</b>, ele faz elo de mana com o dono.
 */
public class LightMageEntity extends PathfinderMob implements ManaHolder {
    private static final EntityDataAccessor<Integer> PELE =
            SynchedEntityData.defineId(LightMageEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIVRO =
            SynchedEntityData.defineId(LightMageEntity.class, EntityDataSerializers.INT);
    private int nível;
    private float mana;

    public LightMageEntity(EntityType<? extends LightMageEntity> tipo, Level level) {
        super(tipo, level);
        if (!level.isClientSide()) this.entityData.set(PELE, this.random.nextInt(12) + 1);
        this.mana = this.maxMana();
        Mages.segura(this, Affinity.WATER);
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.ARMOR, 1.0);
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
        this.goalSelector.addGoal(2, new RangedSpellGoal(this, 0.4, 100, MageSpell.LIGHT_AUGMENTED.spell(), () -> this.livro() == 2));
        this.goalSelector.addGoal(3, new RangedSpellGoal(this, 0.4, 40, MageSpell.LIGHT_NORMAL.spell(), () -> this.livro() >= 1));
        this.goalSelector.addGoal(3, new AllyManaLinkGoal(this));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, 0.4, 20, MageSpell.LIGHT_DIMINISHED.spell()));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.4));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.alvos();
    }

    /** A lista de alvos do original; é ela que volta quando o mago deixa o bando. */
    private void alvos() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, DarkMageEntity.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Slime.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                (alvo, level) -> !(alvo instanceof Creeper) && !(alvo instanceof LightMageEntity)));
    }

    /** O número da pele, de 1 a 12. */
    public int pele() {
        return this.entityData.get(PELE);
    }

    /** O livro: 0 o fraco, 1 o normal, 2 o forte. */
    public int livro() {
        return this.entityData.get(LIVRO);
    }

    public void setLivro(int qual) {
        this.entityData.set(LIVRO, qual);
        Mages.segura(this, qual == 0 ? Affinity.WATER : qual == 1 ? Affinity.ICE : Affinity.AIR);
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

    /** Quem nasce sozinho ganha nível e livro pela média de quem joga perto. */
    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificuldade, EntitySpawnReason razão,
                                                  @Nullable SpawnGroupData grupo) {
        if (razão == EntitySpawnReason.NATURAL || razão == EntitySpawnReason.CHUNK_GENERATION || razão == EntitySpawnReason.STRUCTURE) {
            int média = ArcanaMobs.averageNearbyLevel(level, this.blockPosition());
            this.setMagicLevel(média == 0 ? 10 : 10 + this.random.nextInt(média));
            this.setLivro(Mages.livro(this.random, média));
        }
        return super.finalizeSpawn(level, dificuldade, razão, grupo);
    }

    /** A conversa do bando: o {@code interact} do original. A etiqueta de nome segue o caminho de sempre. */
    @Override
    protected InteractionResult mobInteract(Player quem, InteractionHand mão) {
        if (quem.getItemInHand(mão).is(Items.NAME_TAG)) return super.mobInteract(quem, mão);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (mão != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        String fala;
        if (!Talents.knows(quem, Talents.MAGE_BAND_1)) {
            fala = "no_party_skill";
        } else if (Summons.éInvocado(this)) {
            fala = "party_leave";
            this.leaveParty();
        } else if (Summons.cabeMais(level, quem)) {
            if (ArcanaMobs.magicLevel(quem) - 5 >= this.nível) {
                fala = "party_join";
                Summons.marca(level, this, quem, Integer.MAX_VALUE);
            } else {
                fala = "party_refuse";
            }
        } else {
            fala = "party_full";
        }
        quem.sendSystemMessage(Component.translatable("message.thaumcraft.mage." + fala).withStyle(ChatFormatting.ITALIC));
        return InteractionResult.SUCCESS_SERVER;
    }

    /** O {@code revertAI}: deixa o bando, volta aos alvos de antes e para de seguir o dono. */
    public void leaveParty() {
        this.removeAttached(Summons.DATA);
        this.goalSelector.removeAllGoals(g -> g instanceof SummonFollowOwnerGoal);
        this.targetSelector.removeAllGoals(g -> true);
        this.alvos();
        this.setTarget(null);
        if (this.level() instanceof ServerLevel level) {
            for (Player gente : level.players()) {
                if (ManaLinks.of(gente).tem(this.getUUID())) ManaLinks.set(gente, ManaLinks.of(gente).alterna(this.getUUID()));
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putInt("am2_lm_skin", this.pele());
        saída.putInt("am2_lm_book", this.livro());
        saída.putInt("magic_level", this.nível);
        saída.putFloat("mana", this.mana);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.entityData.set(PELE, entrada.getIntOr("am2_lm_skin", 1));
        this.setLivro(entrada.getIntOr("am2_lm_book", 0));
        this.nível = entrada.getIntOr("magic_level", 0);
        this.mana = entrada.getFloatOr("mana", this.maxMana());
    }

    /**
     * O {@code EntityAIAllyManaLink}: do bando de quem sabe o Bando de Magos II, o mago põe o elo de mana no dono
     * — e o dono passa a poder gastar a mana dele.
     */
    static final class AllyManaLinkGoal extends Goal {
        private final LightMageEntity mago;

        AllyManaLinkGoal(LightMageEntity mago) {
            this.mago = mago;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        private @Nullable Player dono() {
            if (!(this.mago.level() instanceof ServerLevel level)) return null;
            return Summons.donoDe(level, this.mago) instanceof Player gente ? gente : null;
        }

        @Override
        public boolean canUse() {
            Player dono = this.dono();
            return dono != null && Talents.knows(dono, Talents.MAGE_BAND_2) && !ManaLinks.of(dono).tem(this.mago.getUUID());
        }

        @Override
        public void tick() {
            Player dono = this.dono();
            if (dono == null || !(this.mago.level() instanceof ServerLevel level)) return;
            if (this.mago.distanceTo(dono) < 1.0f) {
                this.mago.getNavigation().stop();
            } else {
                Essences.MANA_LINK.onEntity(level, ArcanaMobs.spell(net.thaumcraft.arcana.Shapes.TOUCH, Essences.MANA_LINK), this.mago, dono);
            }
        }
    }
}
