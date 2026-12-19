package net.thaumcraft.arcana.mob;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.mob.ArcanaMobs.MageSpell;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * O <b>Aldeão Mago</b>: o {@code EntityMageVillager}. Um aldeão de chapéu de bruxo e nível de magia 37, que só vem
 * do ovo. Defende-se dos monstros com cinco feitiços, abre portas e vende, por esmeraldas, o que a tabela do
 * {@code MageVillagerTrade} sorteia: essências e cinza arcana, focos, peças de armadura de mago e a Pedra-Vidente.
 */
public class MageVillagerEntity extends AbstractVillager implements ManaHolder {
    public static final int LEVEL = 37;
    private float mana = net.thaumcraft.arcana.Mana.maxManaFor(LEVEL);

    public MageVillagerEntity(EntityType<? extends MageVillagerEntity> tipo, Level level) {
        super(tipo, level);
        if (this.getNavigation() instanceof GroundPathNavigation chão) chão.setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    @Override
    protected void registerGoals() {
        double passo = 0.7;
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, passo, 60, MageSpell.DARK_DIMINISHED.spell()));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, passo, 140, ArcanaMobs.healSelf()));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, passo, 40, ArcanaMobs.fireBolt()));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, passo, 100, ArcanaMobs.arcaneBolt()));
        this.goalSelector.addGoal(4, new RangedSpellGoal(this, passo, 120, MageSpell.LIGHT_NORMAL.spell()));
        this.goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.3));
        this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0f, 1.0f));
        this.goalSelector.addGoal(9, new InteractGoal(this, AbstractVillager.class, 5.0f, 0.02f));
        this.goalSelector.addGoal(9, new RandomStrollGoal(this, 0.3));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 5, false, false, null));
    }

    @Override
    public int magicLevel() {
        return LEVEL;
    }

    @Override
    public float mana() {
        return this.mana;
    }

    @Override
    public void setMana(float quanto) {
        this.mana = Math.max(0.0f, Math.min(quanto, this.maxMana()));
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob outro) {
        return null;
    }

    /** A conversa: abre a troca, como o mercador ambulante. */
    @Override
    public InteractionResult mobInteract(Player quem, InteractionHand mão) {
        if (this.isAlive() && !this.isTrading() && !this.isBaby()) {
            if (mão == InteractionHand.MAIN_HAND) quem.awardStat(Stats.TALKED_TO_VILLAGER);
            if (!this.level().isClientSide()) {
                if (this.getOffers().isEmpty()) return InteractionResult.CONSUME;
                this.setTradingPlayer(quem);
                this.openTradingScreen(quem, this.getDisplayName(), 1);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return super.mobInteract(quem, mão);
    }

    /** De uma a quatro ofertas, cada uma sorteada pela tabela do original. */
    @Override
    protected void updateTrades(ServerLevel level) {
        MerchantOffers ofertas = this.getOffers();
        int quantas = this.random.nextInt(4) + 1;
        for (int i = 0; i < quantas; i++) {
            MerchantOffer oferta = offer(this.random);
            if (oferta != null) ofertas.add(oferta);
        }
    }

    /**
     * Uma oferta do {@code MageVillagerTrade}: o preço em esmeraldas depende do que sai. O livro de feitiços do
     * original não existe aqui, e o sorteio que caía nele cai de novo.
     */
    public static @Nullable MerchantOffer offer(RandomSource sorte) {
        while (true) {
            int dado = sorte.nextInt(1000);
            Map<Item, Integer> pesos = new LinkedHashMap<>();
            Item escolha;
            int mínimo, máximo;
            if (dado < 150) {
                pesos.put(ArcanaItems.MATERIALS.get("arcane_ash"), 1000);
                int i = 0;
                for (Item essência : ArcanaItems.ESSENCES.values()) pesos.put(essência, i++ == 11 ? 250 : 120);
                escolha = sorteia(sorte, pesos);
                if (escolha == ArcanaItems.ESSENCES.get("high_essence_core")) {
                    mínimo = 11;
                    máximo = 16;
                } else if (escolha == ArcanaItems.MATERIALS.get("arcane_ash")) {
                    mínimo = 2;
                    máximo = 5;
                } else {
                    mínimo = 4;
                    máximo = 7;
                }
            } else if (dado < 300) {
                continue;
            } else if (dado < 700) {
                pesos.put(ArcanaItems.FOCI.get("focus_lesser"), 500);
                pesos.put(ArcanaItems.FOCI.get("focus_standard"), 250);
                pesos.put(ArcanaItems.FOCI.get("focus_greater"), 50);
                for (String foco : new String[]{"focus_charge", "focus_mana", "focus_player", "focus_item", "focus_creature",
                        "focus_monster"}) {
                    pesos.put(ArcanaItems.FOCI.get(foco), 250);
                }
                escolha = sorteia(sorte, pesos);
                if (escolha == ArcanaItems.FOCI.get("focus_greater")) {
                    mínimo = 4;
                    máximo = 11;
                } else if (escolha == ArcanaItems.FOCI.get("focus_lesser")) {
                    mínimo = 2;
                    máximo = 5;
                } else {
                    mínimo = 4;
                    máximo = 7;
                }
            } else if (dado < 800) {
                for (Item peça : new Item[]{ArcanaItems.MAGE_HOOD, ArcanaItems.MAGE_ROBES, ArcanaItems.MAGE_LEGGINGS, ArcanaItems.MAGE_BOOTS}) {
                    pesos.put(peça, 750);
                }
                for (Item peça : new Item[]{ArcanaItems.BATTLEMAGE_HOOD, ArcanaItems.BATTLEMAGE_ARMOR, ArcanaItems.BATTLEMAGE_LEGGINGS,
                        ArcanaItems.BATTLEMAGE_BOOTS}) {
                    pesos.put(peça, 250);
                }
                escolha = sorteia(sorte, pesos);
                boolean guerreiro = escolha == ArcanaItems.BATTLEMAGE_HOOD || escolha == ArcanaItems.BATTLEMAGE_ARMOR
                        || escolha == ArcanaItems.BATTLEMAGE_LEGGINGS || escolha == ArcanaItems.BATTLEMAGE_BOOTS;
                mínimo = guerreiro ? 8 : 4;
                máximo = guerreiro ? 17 : 9;
            } else {
                // o original sorteava nextInt(0) aqui e caía; a Pedra-Vidente sai por uma esmeralda
                escolha = ArcanaBlocks.SEER_STONE.asItem();
                mínimo = 1;
                máximo = 2;
            }
            int preço = sorte.nextInt(máximo - mínimo) + mínimo;
            return new MerchantOffer(new ItemCost(Items.EMERALD, preço), new ItemStack(escolha), 7, 1, 0.05f);
        }
    }

    private static Item sorteia(RandomSource sorte, Map<Item, Integer> pesos) {
        int total = 0;
        for (int peso : pesos.values()) total += peso;
        int dado = sorte.nextInt(total);
        for (var par : pesos.entrySet()) {
            dado -= par.getValue();
            if (dado <= 0) return par.getKey();
        }
        return pesos.keySet().iterator().next();
    }

    @Override
    protected void rewardTradeXp(MerchantOffer oferta) {
        if (oferta.shouldRewardExp()) {
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(),
                    3 + this.random.nextInt(4)));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fonte) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean sim) {
        return sim ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saída) {
        super.addAdditionalSaveData(saída);
        saída.putFloat("mana", this.mana);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        this.mana = entrada.getFloatOr("mana", this.maxMana());
    }
}
