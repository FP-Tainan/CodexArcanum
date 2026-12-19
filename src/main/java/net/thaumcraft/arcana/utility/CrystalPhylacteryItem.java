package net.thaumcraft.arcana.utility;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.thaumcraft.arcana.ArcanaComponents;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Summons;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A <b>Filactéria de Cristal</b>: o {@code ItemCrystalPhylactery}.
 *
 * <p>Quem mata uma criatura com uma filactéria vazia (ou do mesmo bicho) no inventário guarda um pouco da essência
 * dela: até cinco por cento por morte, sorteados. Cheia, ela brilha, e serve para três coisas: ao lado da
 * Invocação na Mesa de Inscrição, escolhe o bicho que o feitiço chama; no Gerador Inerte, faz nascer mais
 * daquele bicho; e no Invocador, pelo feitiço que leva.
 *
 * <p>Só conta quem morre pela mão de alguém (o golpe direto, como no original: a flecha não conta), e nunca um
 * chefe nem uma invocação.
 */
public class CrystalPhylacteryItem extends Item {
    public static final float FULL = 100.0f;
    /** O {@code nextFloat() * 5} de cada morte. */
    public static final float PER_KILL = 5.0f;

    /**
     * O que está dentro.
     *
     * @param entity  o bicho
     * @param percent o quanto, de zero a cem
     */
    public record Contents(Identifier entity, float percent) {
        public static final Codec<Contents> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("entity").forGetter(Contents::entity),
                Codec.FLOAT.optionalFieldOf("percent", 0.0f).forGetter(Contents::percent))
                .apply(i, Contents::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Contents> STREAM_CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC, Contents::entity, ByteBufCodecs.FLOAT, Contents::percent, Contents::new);
    }

    private static Map<Integer, EntityType<?>> porSinal;

    public CrystalPhylacteryItem(Properties properties) {
        super(properties);
    }

    public static @Nullable Contents contents(ItemStack pilha) {
        return pilha.get(ArcanaComponents.PHYLACTERY);
    }

    public static boolean isFull(ItemStack pilha) {
        Contents dentro = contents(pilha);
        return pilha.getItem() instanceof CrystalPhylacteryItem && dentro != null && dentro.percent() >= FULL;
    }

    /** O bicho guardado, se o jogo ainda o conhece. */
    public static @Nullable EntityType<?> typeOf(ItemStack pilha) {
        Contents dentro = contents(pilha);
        return dentro == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(dentro.entity()).orElse(null);
    }

    /** O {@code canStore}: nem chefe nem cheia, e vazia ou do mesmo bicho. */
    public static boolean canStore(ItemStack pilha, LivingEntity bicho) {
        if (!(pilha.getItem() instanceof CrystalPhylacteryItem) || bicho.getType().builtInRegistryHolder().is(ConventionalEntityTypeTags.BOSSES)) return false;
        Contents dentro = contents(pilha);
        if (dentro == null) return true;
        return dentro.percent() < FULL && dentro.entity().equals(BuiltInRegistries.ENTITY_TYPE.getKey(bicho.getType()));
    }

    /** O {@code addFill}: soma, sem passar de cem, e acerta a figura e o brilho. */
    public static void addFill(ItemStack pilha, EntityType<?> tipo, float quanto) {
        Contents dentro = contents(pilha);
        float era = dentro == null ? 0.0f : dentro.percent();
        float agora = Math.min(FULL, era + quanto);
        pilha.set(ArcanaComponents.PHYLACTERY, new Contents(BuiltInRegistries.ENTITY_TYPE.getKey(tipo), agora));
        pilha.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(agora), List.of(), List.of(), List.of(color(tipo))));
        if (agora >= FULL) pilha.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        else pilha.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
    }

    /**
     * A cor do líquido. O original usava a cor do ovo do bicho, e os ovos de hoje não têm cor: a cor sai do nome do
     * bicho, sempre a mesma para o mesmo bicho.
     */
    public static int color(EntityType<?> tipo) {
        int sinal = BuiltInRegistries.ENTITY_TYPE.getKey(tipo).toString().hashCode();
        float matiz = (sinal & 0xFFFF) / 65535.0f;
        return Mth.hsvToRgb(matiz, 0.65f, 0.95f) | 0xFF000000;
    }

    /** O número que a Mesa de Inscrição guarda ao lado da Invocação: o sinal do nome do bicho. */
    public static int signal(EntityType<?> tipo) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(tipo).toString().hashCode();
    }

    /** E de volta: o bicho daquele sinal, ou nada. */
    public static @Nullable EntityType<?> resolve(@Nullable Integer sinal) {
        if (sinal == null) return null;
        if (porSinal == null) {
            Map<Integer, EntityType<?>> mapa = new HashMap<>();
            for (EntityType<?> tipo : BuiltInRegistries.ENTITY_TYPE) mapa.putIfAbsent(signal(tipo), tipo);
            porSinal = mapa;
        }
        return porSinal.get(sinal);
    }

    /** O {@code handleCrystalPhialAdd}: a primeira filactéria que aceita, e só ela. */
    public static void onDeath(LivingEntity morto, DamageSource fonte) {
        if (!(morto instanceof PathfinderMob) || Summons.éInvocado(morto)) return;
        if (!(fonte.getDirectEntity() instanceof Player quem)) return;
        var mochila = quem.getInventory();
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pilha = mochila.getItem(i);
            if (canStore(pilha, morto)) {
                addFill(pilha, morto.getType(), quem.getRandom().nextFloat() * PER_KILL);
                return;
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack pilha, TooltipContext contexto, TooltipDisplay mostra, Consumer<Component> linhas,
                                TooltipFlag marca) {
        Contents dentro = contents(pilha);
        EntityType<?> tipo = typeOf(pilha);
        if (dentro == null || tipo == null) {
            linhas.accept(Component.translatable("tc.phylactery.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        linhas.accept(Component.translatable("tc.phylactery.essence", tipo.getDescription()).withStyle(ChatFormatting.GRAY));
        linhas.accept(Component.translatable("tc.phylactery.percent", String.format(java.util.Locale.ROOT, "%.2f", dentro.percent()))
                .withStyle(ChatFormatting.GRAY));
    }

    /** As filactérias cheias de cada bicho que se pode guardar, para a aba do criativo. */
    public static List<ItemStack> creativeFull() {
        var cheias = new java.util.ArrayList<ItemStack>();
        for (EntityType<?> tipo : BuiltInRegistries.ENTITY_TYPE) {
            if (tipo.getCategory() == net.minecraft.world.entity.MobCategory.MISC || tipo.builtInRegistryHolder().is(ConventionalEntityTypeTags.BOSSES)) continue;
            ItemStack pilha = new ItemStack(ArcanaItems.CRYSTAL_PHYLACTERY);
            addFill(pilha, tipo, FULL);
            cheias.add(pilha);
        }
        return cheias;
    }
}
