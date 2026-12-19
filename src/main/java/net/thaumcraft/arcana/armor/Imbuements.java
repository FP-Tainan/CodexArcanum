package net.thaumcraft.arcana.armor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.flicker.CrystalMarkerBlockEntity;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * O que as imbuições fazem, e a experiência que as paga: o {@code ArmorHelper}, o {@code ArmorEventHandler} e
 * os pedaços do {@code AMEventHandler} que perguntam por elas.
 *
 * <p>As imbuições <b>agem em momentos</b>: a cada batida, quando quem veste apanha, quando pula, quando
 * morreria. Depois de agir, umas fazem a peça <b>descansar</b> um tanto — a Cura, por exemplo, só volta a curar
 * cinco minutos depois —, e o descanso é da peça, não da imbuição.
 *
 * <p>A <b>experiência</b> é de toda peça de vestir, do Ars Magica ou não: quem apanha divide um pouco entre o
 * que veste, e quem mata divide muito.
 */
public final class Imbuements {
    /** Quanto de dano cada peça com a resistência certa deixa passar. */
    public static final float RESISTANCE = 0.85f;

    public static final TagKey<DamageType> PHYSICAL =
            TagKey.create(Registries.DAMAGE_TYPE, Thaumcraft.id("is_physical"));
    public static final TagKey<DamageType> ARCANE_MAGIC =
            TagKey.create(Registries.DAMAGE_TYPE, Thaumcraft.id("is_arcane_magic"));
    public static final ResourceKey<Enchantment> SOULBOUND_ENCHANTMENT =
            ResourceKey.create(Registries.ENCHANTMENT, Thaumcraft.id("soulbound"));

    private static final Identifier STEP = Thaumcraft.id("imbued_step");
    private static final Identifier HASTE = Thaumcraft.id("imbued_haste");
    private static final Identifier MINING = Thaumcraft.id("imbued_mining");

    /** O descanso de cada peça, pela ordem do original: botas, calças, peito e elmo. */
    private static final WeakHashMap<Player, int[]> DESCANSO = new WeakHashMap<>();

    private Imbuements() {
    }

    // ------------------------------------------------------------------ o que a peça carrega

    /** A casa do corpo onde esta peça se veste, ou {@code null} se ela não for de vestir. */
    public static @Nullable EquipmentSlot slotOf(ItemStack peça) {
        Equippable veste = peça.get(DataComponents.EQUIPPABLE);
        if (veste == null || veste.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) return null;
        return veste.slot();
    }

    public static List<String> list(ItemStack peça) {
        return peça.getOrDefault(ArcanaComponents.IMBUEMENTS, List.of());
    }

    public static boolean has(ItemStack peça, Imbuement qual) {
        return !peça.isEmpty() && list(peça).contains(qual.id());
    }

    /** Se quem está ali veste, naquela casa, uma peça com aquela imbuição. */
    public static boolean wears(LivingEntity quem, EquipmentSlot casa, Imbuement qual) {
        return has(quem.getItemBySlot(casa), qual);
    }

    /** Em quantas peças vestidas há aquela imbuição. */
    public static int count(LivingEntity quem, Imbuement qual) {
        int quantas = 0;
        for (EquipmentSlot casa : MageArmor.SLOTS) {
            if (wears(quem, casa, qual)) quantas++;
        }
        return quantas;
    }

    /** A imbuição que a peça já tem naquele nível, ou {@code null}. */
    public static @Nullable Imbuement inTier(ItemStack peça, int tier) {
        for (String id : list(peça)) {
            Imbuement qual = Imbuement.byId(id);
            if (qual != null && qual.tier() == tier) return qual;
        }
        return null;
    }

    public static float xp(ItemStack peça) {
        return peça.getOrDefault(ArcanaComponents.ARMOR_XP, 0.0f);
    }

    public static int level(ItemStack peça) {
        return levelFromXp(xp(peça));
    }

    /** A régua do jogo de 2014: 17 por nível até o quinze, depois três a mais, e do trinta em diante sete. */
    public static int barCap(int nível) {
        return nível >= 30 ? 62 + (nível - 30) * 7 : nível >= 15 ? 17 + (nível - 15) * 3 : 17;
    }

    public static int levelFromXp(float total) {
        int nível = 0;
        int resta = (int) Math.floor(total);
        while (true) {
            resta -= barCap(nível);
            if (resta < 0) return nível;
            nível++;
        }
    }

    public static int xpForLevel(int nível) {
        int total = 0;
        for (int i = 0; i < nível; i++) total += barCap(i);
        return total;
    }

    public static void addXp(ItemStack peça, float quanto) {
        if (peça.isEmpty() || slotOf(peça) == null) return;
        peça.set(ArcanaComponents.ARMOR_XP, Math.max(0.0f, xp(peça) + quanto));
    }

    /**
     * Divide a experiência entre as peças vestidas: o {@code addXPToArmor} com o jogador.
     *
     * <p>O original divide por quantas casas estão ocupadas e dá a cada uma das quatro, e é o que se faz aqui.
     */
    public static void addXp(Player quem, float total) {
        int peças = 0;
        for (EquipmentSlot casa : MageArmor.SLOTS) {
            if (!quem.getItemBySlot(casa).isEmpty()) peças++;
        }
        if (peças == 0) return;
        for (EquipmentSlot casa : MageArmor.SLOTS) addXp(quem.getItemBySlot(casa), total / peças);
    }

    /** O {@code doXPInfusion}: um tanto ao acaso entre os dois números. */
    private static void infuse(Player quem, float mínimo, float máximo) {
        addXp(quem, quem.getRandom().nextFloat() * mínimo + (máximo - mínimo));
    }

    /**
     * Se a imbuição pode entrar nesta peça agora. A mesa do original só confere isto na tela; aqui o servidor
     * confere tudo de novo.
     *
     * <ul>
     *   <li>a peça é de vestir, e a imbuição cabe na casa dela;</li>
     *   <li>o nível dela ainda está vazio, e o de baixo já tem a sua;</li>
     *   <li>e a peça tem os níveis que ela pede — a não ser no criativo.</li>
     * </ul>
     */
    public static boolean canImbue(ItemStack peça, Imbuement qual, boolean criativo) {
        EquipmentSlot casa = slotOf(peça);
        if (casa == null || !qual.fits(casa)) return false;
        if (inTier(peça, qual.tier()) != null) return false;
        if (qual.tier() > 0 && inTier(peça, qual.tier() - 1) == null) return false;
        return criativo || level(peça) >= qual.cost();
    }

    /**
     * Imbui: o {@code imbueArmor}. Soma o nome e tira da peça a experiência dos níveis que custou.
     *
     * <p>As peças do Ars Magica passam a <b>brilhar</b>, que é o {@code hasEffect} do original.
     */
    public static boolean imbue(ItemStack peça, Imbuement qual, boolean criativo) {
        if (!canImbue(peça, qual, criativo)) return false;
        List<String> agora = new ArrayList<>(list(peça));
        agora.add(qual.id());
        peça.set(ArcanaComponents.IMBUEMENTS, List.copyOf(agora));
        peça.set(ArcanaComponents.ARMOR_XP, Math.max(0.0f, xp(peça) - xpForLevel(qual.cost())));
        if (MageArmor.of(peça) != null) peça.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return true;
    }

    // ------------------------------------------------------------------ os ganchos

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int agora = server.getTickCount();
            for (ServerPlayer quem : server.getPlayerList().getPlayers()) {
                tick(quem);
                if (agora % 20 == 0) MageArmor.repair(quem, 20);
                if (agora % 10 == 0) magitech(quem);
            }
        });

        // o Salva-Vidas: quem morreria fica com cinco corações
        ServerLivingEntityEvents.ALLOW_DEATH.register((quem, fonte, dano) ->
                !(quem instanceof ServerPlayer gente) || !lifeSave(gente));

        // quem mata ganha, e muito: até vinte, pela vida de quem morreu
        ServerLivingEntityEvents.AFTER_DEATH.register((quem, fonte) -> {
            if (fonte.getEntity() instanceof ServerPlayer matador && matador != quem) {
                infuse(matador, 1.0f, Math.min(20.0f, quem.getMaxHealth()));
            }
        });

        // e o que é preso à alma volta com quem acorda
        ServerPlayerEvents.COPY_FROM.register((velho, novo, vivo) -> {
            if (vivo) return;
            List<Kept> levou = velho.getAttached(KEPT);
            if (levou == null || levou.isEmpty()) return;
            for (Kept tem : levou) {
                ItemStack pilha = tem.stack().copy();
                if (novo.getInventory().getItem(tem.slot()).isEmpty()) novo.getInventory().setItem(tem.slot(), pilha);
                else if (!novo.getInventory().add(pilha)) novo.drop(pilha, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            velho.removeAttached(KEPT);
        });
    }

    private static int[] descanso(Player quem) {
        return DESCANSO.computeIfAbsent(quem, q -> new int[4]);
    }

    /** Quanto a peça daquela casa ainda descansa. */
    public static int resting(Player quem, EquipmentSlot casa) {
        return descanso(quem)[casa.getIndex()];
    }

    /** O que corre numa imbuição quando ela agiu, se agiu. */
    @FunctionalInterface
    private interface Ação {
        boolean age(ServerPlayer quem, ItemStack peça, EquipmentSlot casa, Imbuement qual);
    }

    /**
     * O {@code doInfusions}: passa por cada peça e por cada imbuição dela, e deixa agir quem não está
     * descansando — ou quem age mesmo assim. Quem agiu e tem descanso põe a peça para descansar.
     */
    private static void run(ServerPlayer quem, Ação ação) {
        int[] descanso = descanso(quem);
        for (EquipmentSlot casa : MageArmor.SLOTS) {
            ItemStack peça = quem.getItemBySlot(casa);
            if (peça.isEmpty()) continue;
            int índice = casa.getIndex();
            int estava = descanso[índice];
            for (String id : list(peça)) {
                Imbuement qual = Imbuement.byId(id);
                if (qual == null) continue;
                if (estava != 0 && !qual.actsOnCooldown()) continue;
                if (!ação.age(quem, peça, casa, qual)) continue;
                if (qual.cooldown() > 0 && descanso[índice] < qual.cooldown()) descanso[índice] = qual.cooldown();
            }
        }
    }

    /** A batida: o descanso anda, as imbuições de toda batida agem, e os números do corpo se acertam. */
    public static void tick(ServerPlayer quem) {
        int[] descanso = descanso(quem);
        for (int i = 0; i < descanso.length; i++) {
            if (descanso[i] > 0) descanso[i]--;
        }
        if (quem.isSpectator()) return;
        run(quem, Imbuements::eachTick);

        attribute(quem.getAttribute(Attributes.STEP_HEIGHT), STEP, 0.4111,
                AttributeModifier.Operation.ADD_VALUE, wears(quem, EquipmentSlot.LEGS, Imbuement.STEP_ASSIST));
        attribute(quem.getAttribute(Attributes.MOVEMENT_SPEED), HASTE, 0.2,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, wears(quem, EquipmentSlot.FEET, Imbuement.RUN_SPEED));
        attribute(quem.getAttribute(Attributes.BLOCK_BREAK_SPEED), MINING, 0.5,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, wears(quem, EquipmentSlot.HEAD, Imbuement.MINING_SPEED));
    }

    private static void attribute(@Nullable AttributeInstance atributo, Identifier id, double quanto,
                                  AttributeModifier.Operation como, boolean tem) {
        if (atributo == null) return;
        if (tem) {
            if (atributo.getModifier(id) == null) {
                atributo.addOrUpdateTransientModifier(new AttributeModifier(id, quanto, como));
            }
        } else if (atributo.getModifier(id) != null) {
            atributo.removeModifier(id);
        }
    }

    private static boolean eachTick(ServerPlayer quem, ItemStack peça, EquipmentSlot casa, Imbuement qual) {
        ServerLevel level = quem.level();
        return switch (qual) {
            case DISPELLING -> {
                List<Holder<MobEffect>> tira = new ArrayList<>();
                for (MobEffectInstance tem : quem.getActiveEffects()) {
                    if (!tem.isAmbient() && tem.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                        tira.add(tem.getEffect());
                    }
                }
                tira.forEach(quem::removeEffect);
                yield !tira.isEmpty();
            }
            case FALL_PROTECTION -> fallProtection(quem, peça);
            case FIRE_PROTECTION -> fireProtection(quem, level);
            case FREEDOM -> {
                AttributeInstance anda = quem.getAttribute(Attributes.MOVEMENT_SPEED);
                if (anda == null) yield false;
                List<Identifier> tira = new ArrayList<>();
                for (AttributeModifier modo : anda.getModifiers()) {
                    if (modo.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL && modo.amount() < 0.0) {
                        tira.add(modo.id());
                    }
                }
                tira.forEach(anda::removeModifier);
                yield !tira.isEmpty();
            }
            case HUNGER_BOOST -> {
                if (!quem.getFoodData().needsFood()) yield false;
                quem.getFoodData().eat(1, 1.0f);
                yield true;
            }
            case LIGHTSTEP -> {
                if (quem.isShiftKeyDown()) yield false;
                // na altura da cabeça, como o original (y + 1): uma Luz de Mago branca, onde estiver escuro
                BlockPos cabeça = quem.blockPosition().above();
                if (level.getMaxLocalRawBrightness(cabeça) >= 7) yield false;
                yield net.thaumcraft.arcana.utility.MageLightBlock.place(level, cabeça,
                        net.minecraft.world.item.DyeColor.WHITE);
            }
            case SWIM_SPEED -> {
                if (!quem.isEyeInFluid(FluidTags.WATER) || quem.hasEffect(ArcanaEffects.SWIFT_SWIM)) yield false;
                quem.addEffect(new MobEffectInstance(ArcanaEffects.SWIFT_SWIM, 10, 1));
                yield true;
            }
            case WATER_BREATHING -> {
                if (quem.getAirSupply() >= 10 || quem.hasEffect(MobEffects.WATER_BREATHING)) yield false;
                quem.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0));
                yield true;
            }
            default -> false;
        };
    }

    /**
     * A <b>Proteção contra Queda</b>: quem cai depressa e já perto do chão ganha a Queda de Pena, e a bota paga
     * seis pontos por bloco caído.
     *
     * <p><b>Desvio declarado.</b> O {@code getDistanceToGround} do original conta os blocos <i>cheios</i> para
     * baixo, e para no primeiro de ar — que é o dos pés de quem cai. Dá sempre zero, e a Queda de Pena durava
     * zero batidas: a bota só zerava a queda. Aqui a conta é a dos blocos <b>de ar</b> até o chão, até vinte,
     * que é o que o nome diz; e a Queda de Pena dura pelo menos um segundo.
     */
    private static boolean fallProtection(ServerPlayer quem, ItemStack bota) {
        float almofada = wears(quem, EquipmentSlot.LEGS, Imbuement.JUMP_BOOST) ? 20.0f : 0.0f;
        double desce = quem.getDeltaMovement().y;
        if (quem.fallDistance < almofada + 4.0f || quem.getAbilities().flying
                || quem.hasEffect(ArcanaEffects.SLOWFALL)) return false;
        int chão = 0;
        BlockPos.MutableBlockPos onde = quem.blockPosition().mutable();
        while (chão < 20 && quem.level().isEmptyBlock(onde)) {
            chão++;
            onde.move(0, -1, 0);
        }
        if (chão >= -8.0 * desce) return false;
        quem.addEffect(new MobEffectInstance(ArcanaEffects.SLOWFALL, Math.max(20, chão * 3), 1));
        bota.hurtAndBreak((int) (quem.fallDistance * 6.0), quem, EquipmentSlot.FEET);
        quem.resetFallDistance();
        return true;
    }

    /**
     * A <b>Proteção contra Fogo e Lava</b>: apaga quem pega fogo, e quem afunda na lava a vê endurecer em
     * volta — a fonte vira obsidiana, o que corre vira pedregulho, e a coluna do meio abre para se respirar.
     *
     * <p>Endurecer é que faz descansar; apagar o fogo não.
     */
    private static boolean fireProtection(ServerPlayer quem, ServerLevel level) {
        boolean agiu = false;
        if (resting(quem, EquipmentSlot.LEGS) == 0 && quem.isEyeInFluid(FluidTags.LAVA)) {
            Vec3 anda = quem.getDeltaMovement();
            quem.setDeltaMovement(anda.x, 0.0, anda.z);
            quem.resetFallDistance();
            BlockPos meio = BlockPos.containing(quem.getX(), quem.getY(), quem.getZ());
            for (int i = -1; i <= 1; i++) {
                for (int j = -2; j <= 2; j++) {
                    for (int k = -1; k <= 1; k++) {
                        BlockPos onde = meio.offset(i, j, k);
                        FluidState fluido = level.getFluidState(onde);
                        if (!fluido.is(FluidTags.LAVA)) continue;
                        if (i == 0 && k == 0 && j != -2) {
                            level.setBlockAndUpdate(onde, Blocks.AIR.defaultBlockState());
                        } else {
                            level.setBlockAndUpdate(onde, fluido.isSource()
                                    ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
                        }
                    }
                }
            }
            agiu = true;
        }
        if (quem.isOnFire()) quem.clearFire();
        return agiu;
    }

    /**
     * Quem veste apanhou: o {@code ON_HIT} das imbuições e a experiência de apanhar.
     *
     * @return o dano depois das resistências
     */
    public static float hurt(LivingEntity levou, DamageSource fonte, float dano) {
        if (!(levou instanceof ServerPlayer quem) || dano <= 0.0f) return dano;
        float[] fica = {dano};
        run(quem, (gente, peça, casa, qual) -> onHit(gente, qual, fonte, fica));
        infuse(quem, 0.01f, Math.max(0.05f, Math.min(fica[0], 5.0f)));
        return fica[0];
    }

    private static boolean onHit(ServerPlayer quem, Imbuement qual, DamageSource fonte, float[] dano) {
        return switch (qual) {
            case RESIST_PHYSICAL -> resist(fonte.is(PHYSICAL), dano);
            case RESIST_DROWN -> resist(fonte.is(DamageTypes.DROWN) || fonte.is(ArcanaDamage.DROWN), dano);
            case RESIST_FALL -> resist(fonte.is(DamageTypeTags.IS_FALL), dano);
            case RESIST_EXPLOSION -> resist(fonte.is(DamageTypeTags.IS_EXPLOSION), dano);
            case RESIST_FIRE -> resist(fonte.is(DamageTypeTags.IS_FIRE), dano);
            case RESIST_FROST -> resist(fonte.is(ArcanaDamage.FROST) || fonte.is(DamageTypeTags.IS_FREEZING), dano);
            case RESIST_MAGIC -> resist(fonte.is(ARCANE_MAGIC), dano);
            case RESIST_LIGHTNING -> resist(fonte.is(DamageTypeTags.IS_LIGHTNING) || fonte.is(ArcanaDamage.LIGHTNING), dano);
            case HEALING -> {
                if (quem.getHealth() >= quem.getMaxHealth() * 0.25f) yield false;
                quem.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
                yield true;
            }
            case RECOIL -> {
                // a força do original é sempre 0,4: o número que ele passa não é lido pelo jogo de 2014
                if (fonte.getEntity() instanceof LivingEntity bateu && bateu != quem) {
                    bateu.knockback(0.4, quem.getX() - bateu.getX(), quem.getZ() - bateu.getZ(), fonte, 0.0f);
                }
                yield true;
            }
            default -> false;
        };
    }

    private static boolean resist(boolean pega, float[] dano) {
        if (!pega) return false;
        dano[0] *= RESISTANCE;
        return true;
    }

    /** O <b>Salva-Vidas</b>: quem morreria fica de pé com cinco corações, e o peito descansa sete minutos. */
    private static boolean lifeSave(ServerPlayer quem) {
        boolean[] salvou = {false};
        run(quem, (gente, peça, casa, qual) -> {
            if (qual != Imbuement.LIFE_SAVING || salvou[0]) return false;
            gente.setHealth(10.0f);
            salvou[0] = true;
            return true;
        });
        return salvou[0];
    }

    /** A queda de quem pula alto: vinte blocos de almofada, que é o {@code setFallProtection(20)} do original. */
    public static float fall(LivingEntity quem, float distância) {
        if (!wears(quem, EquipmentSlot.LEGS, Imbuement.JUMP_BOOST)) return distância;
        return Math.max(0.0f, distância - 20.0f);
    }

    /**
     * O <b>Pulo Alto</b>: um de velocidade para cima, e três vezes e meia o que já se andava para o lado.
     *
     * <p>Corre onde o pulo acontece, que para o jogador é o cliente dele.
     */
    public static void jump(LivingEntity quem) {
        if (!(quem instanceof Player) || !wears(quem, EquipmentSlot.LEGS, Imbuement.JUMP_BOOST)) return;
        Vec3 rumo = quem.getLookAngle().normalize();
        Vec3 anda = quem.getDeltaMovement();
        quem.setDeltaMovement(anda.add(anda.x * 3.5 * Math.abs(rumo.x), 1.0, anda.z * 3.5 * Math.abs(rumo.z)));
    }

    /**
     * O <b>Andar sobre a Água</b>: a água parada fica firme debaixo de quem a calça, como a lava para o
     * lavagante. Quem se agacha afunda.
     */
    public static boolean walksOnWater(LivingEntity quem, FluidState fluido) {
        return quem instanceof Player && fluido.is(FluidTags.WATER) && !quem.isShiftKeyDown()
                && wears(quem, EquipmentSlot.FEET, Imbuement.WATER_WALKING);
    }

    /** A Experiência Mágica Extra no peito: um quarto a mais do que se aprende. */
    public static float magicXpFactor(LivingEntity quem) {
        return wears(quem, EquipmentSlot.CHEST, Imbuement.MAGIC_XP) ? 1.25f : 1.0f;
    }

    // ------------------------------------------------------------------ os Óculos

    /** Se quem está ali enxerga a energia: os Óculos Magitécnicos, ou um elmo com eles embutidos. */
    public static boolean seesPower(Player quem) {
        ItemStack elmo = quem.getItemBySlot(EquipmentSlot.HEAD);
        return elmo.is(ArcanaItems.MAGITECH_GOGGLES) || has(elmo, Imbuement.MAGITECH_GOGGLES);
    }

    /**
     * O que os Óculos mostram: a energia do bloco para onde se olha, e a prioridade de um cristal.
     *
     * <p><b>Desvio declarado.</b> O original escreve isso flutuando sobre o bloco; aqui vai na linha de cima da
     * barra, que é onde o jogo de hoje põe recados curtos, e não pede pacote nenhum.
     */
    private static void magitech(ServerPlayer quem) {
        if (!seesPower(quem)) return;
        HitResult olha = quem.pick(quem.blockInteractionRange(), 1.0f, false);
        if (!(olha instanceof BlockHitResult bloco) || olha.getType() != HitResult.Type.BLOCK) return;
        var lá = quem.level().getBlockEntity(bloco.getBlockPos());
        if (lá instanceof PoweredBlockEntity máquina) {
            MutableComponent linha = Component.empty();
            boolean algum = false;
            for (PowerType tipo : máquina.validPowerTypes()) {
                if (algum) linha.append("   ");
                linha.append(Component.translatable(tipo.key()).withStyle(tipo.color()))
                        .append(Component.literal(String.format(Locale.ROOT, ": %.1f / %.0f",
                                máquina.power(tipo), máquina.capacity())));
                algum = true;
            }
            quem.sendOverlayMessage(algum ? linha : Component.translatable("tc.magitech.empty"));
        } else if (lá instanceof CrystalMarkerBlockEntity cristal && cristal.type().output) {
            quem.sendOverlayMessage(Component.translatable("tc.magitech.priority", cristal.priority())
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    // ------------------------------------------------------------------ a alma presa

    /** Uma coisa guardada para quem acorda, e a casa de onde saiu. */
    public record Kept(int slot, ItemStack stack) {
        public static final Codec<Kept> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("slot").forGetter(Kept::slot),
                ItemStack.CODEC.fieldOf("item").forGetter(Kept::stack)
        ).apply(i, Kept::new));
    }

    /** O que atravessa a morte presa à alma. Persiste, porque quem sai do jogo morto acorda depois. */
    public static final AttachmentType<List<Kept>> KEPT = AttachmentRegistry.<List<Kept>>builder()
            .persistent(Kept.CODEC.listOf())
            .buildAndRegister(Thaumcraft.id("soulbound_items"));

    /** Se esta coisa é presa à alma: pelo encantamento, ou pela imbuição de uma peça. */
    public static boolean soulbound(ItemStack pilha) {
        if (pilha.isEmpty()) return false;
        if (has(pilha, Imbuement.SOULBOUND)) return true;
        for (var tem : pilha.getEnchantments().entrySet()) {
            if (tem.getKey().is(SOULBOUND_ENCHANTMENT) && tem.getIntValue() > 0) return true;
        }
        return false;
    }

    /**
     * Antes de largar tudo, tira da mochila o que é preso à alma: o {@code storeSoulboundItemsForRespawn}.
     *
     * <p>Com a regra de guardar o inventário ligada, nada cai, e não há o que separar.
     */
    public static void keepSoulbound(Player quem) {
        if (!(quem.level() instanceof ServerLevel level) || level.getGameRules().get(GameRules.KEEP_INVENTORY)) return;
        List<Kept> levou = new ArrayList<>();
        var mochila = quem.getInventory();
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pilha = mochila.getItem(i);
            if (!soulbound(pilha)) continue;
            levou.add(new Kept(i, pilha.copy()));
            mochila.removeItemNoUpdate(i);
        }
        if (!levou.isEmpty()) quem.setAttached(KEPT, List.copyOf(levou));
    }
}
