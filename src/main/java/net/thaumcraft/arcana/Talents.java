package net.thaumcraft.arcana;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Os <b>Talentos</b>: o quarto ramo da árvore de perícias do Ars Magica 2.
 *
 * <p>No original eles são classes vazias ({@code am2.skills.*}), que só têm um número. O efeito de cada um fica
 * espalhado pelo código, no lugar em que ele é consultado. Aqui é igual: cada Talento é só um nome na árvore, e
 * os números que eles mudam ficam juntos nesta classe, para quem procura achar tudo num lugar só.
 *
 * <ul>
 *   <li><b>Regeneração de Mana I, II e III</b>: o tempo para encher a mana cai para 95%, 85% e 70%. Só vale o
 *       mais alto, como no original.</li>
 *   <li><b>Ganho de Afinidade</b>: a Afinidade se desloca 10% mais, e a experiência mágica vem 10% menos.</li>
 *   <li><b>Conjuração Aumentada</b>: todo número que os modificadores mexem sobe 10%: dano, duração, raio,
 *       alcance. Vale mesmo sem modificador nenhum na frase, como no original.</li>
 *   <li><b>Invocação Extra</b>: uma invocação a mais ao mesmo tempo.</li>
 *   <li><b>Movimento ao Conjurar</b>: quem segura um feitiço anda duas vezes e meia mais rápido do que o jogo
 *       deixaria.</li>
 *   <li><b>Bando de Magos I e II</b>: chamar um Mago da Luz para seguir quem o pede, e o Mago fazer elo de mana
 *       com o dono. Os dois dependem do Mago da Luz, que entra com os mobs.</li>
 * </ul>
 */
public final class Talents {
    /** Um Talento: só o nome, como no original. Ele mora na árvore como qualquer peça de feitiço. */
    public record Talent(String name) implements SpellPart {
    }

    private static final Map<String, Talent> ALL = new LinkedHashMap<>();

    private static Talent talent(String nome) {
        Talent qual = new Talent(nome);
        if (ALL.putIfAbsent(nome, qual) != null) throw new IllegalStateException("dois Talentos " + nome);
        return qual;
    }

    public static final Talent MANA_REGEN_1 = talent("mana_regen_1");
    public static final Talent MANA_REGEN_2 = talent("mana_regen_2");
    public static final Talent MANA_REGEN_3 = talent("mana_regen_3");
    public static final Talent AFFINITY_GAINS = talent("affinity_gains");
    public static final Talent AUGMENTED_CASTING = talent("augmented_casting");
    public static final Talent EXTRA_SUMMON = talent("extra_summon");
    public static final Talent MAGE_BAND_1 = talent("mage_band_1");
    public static final Talent MAGE_BAND_2 = talent("mage_band_2");
    public static final Talent SPELL_MOTION = talent("spell_motion");

    /** Os nove, na ordem do {@code SkillManager} do original. */
    public static List<Talent> all() {
        return List.copyOf(ALL.values());
    }

    public static Talent byName(String nome) {
        return ALL.get(nome);
    }

    private Talents() {
    }

    /** Se aquela criatura sabe aquele Talento. Só jogador aprende; o resto nunca sabe. */
    public static boolean knows(LivingEntity quem, Talent qual) {
        return quem instanceof Player gente && SkillData.of(gente).knows(qual);
    }

    // ------------------------------------------------------------------ a mana

    /** Os cortes no tempo de encher a mana, do {@code ExtendedProperties} do original. */
    public static final float MANA_REGEN_1_CUT = 0.95f;
    public static final float MANA_REGEN_2_CUT = 0.85f;
    public static final float MANA_REGEN_3_CUT = 0.7f;

    /** O quanto o tempo de encher a mana encolhe: só vale o Talento mais alto. */
    public static float regenFactor(LivingEntity quem) {
        if (knows(quem, MANA_REGEN_3)) return MANA_REGEN_3_CUT;
        if (knows(quem, MANA_REGEN_2)) return MANA_REGEN_2_CUT;
        if (knows(quem, MANA_REGEN_1)) return MANA_REGEN_1_CUT;
        return 1.0f;
    }

    // ------------------------------------------------------------------ a Afinidade

    /** O Ganho de Afinidade: mais Afinidade, menos experiência. */
    public static final float AFFINITY_BOOST = 1.1f;
    public static final float XP_CUT = 0.9f;

    public static float affinityFactor(LivingEntity quem) {
        return knows(quem, AFFINITY_GAINS) ? AFFINITY_BOOST : 1.0f;
    }

    public static float xpFactor(LivingEntity quem) {
        return knows(quem, AFFINITY_GAINS) ? XP_CUT : 1.0f;
    }

    // ------------------------------------------------------------------ as invocações

    /** Quantas invocações a mais aquele pode ter ao mesmo tempo. */
    public static int extraSummons(LivingEntity quem) {
        return knows(quem, EXTRA_SUMMON) ? 1 : 0;
    }

    // ------------------------------------------------------------------ a Conjuração Aumentada

    /**
     * A marca que a Conjuração Aumentada deixa em cada etapa do feitiço.
     *
     * <p>O original pergunta ao lançador cada vez que faz uma conta. Aqui a conta não conhece o lançador, então
     * a pergunta é feita uma vez só, quando o feitiço sai da mão, e a resposta vai escrita na própria frase. Ela
     * viaja junto com o projétil, a runa e a zona, que é onde as contas acontecem depois.
     */
    public static final String AUGMENTED = "#augmented";

    /** Os dez por cento do original. */
    public static final float AUGMENT = 1.1f;

    /** O feitiço com a marca, se quem o lança sabe a Conjuração Aumentada; senão ele mesmo. */
    public static Spell augment(LivingEntity quem, Spell feitiço) {
        if (feitiço.isEmpty() || !knows(quem, AUGMENTED_CASTING)) return feitiço;
        Spell.Stage primeira = feitiço.first();
        if (primeira != null && primeira.data().containsKey(AUGMENTED)) return feitiço;

        var etapas = new ArrayList<Spell.Stage>();
        for (Spell.Stage etapa : feitiço.stages()) {
            var dados = new HashMap<>(etapa.data());
            dados.put(AUGMENTED, 1);
            etapas.add(new Spell.Stage(etapa.shape(), etapa.essences(), etapa.modifiers(), Map.copyOf(dados)));
        }
        return new Spell(List.copyOf(etapas));
    }

    /** Se a etapa da frente foi lançada com a Conjuração Aumentada. */
    public static boolean augmented(Spell feitiço) {
        Spell.Stage etapa = feitiço.first();
        return etapa != null && etapa.data().containsKey(AUGMENTED);
    }

    // ------------------------------------------------------------------ o Movimento ao Conjurar

    /** O {@code *= 2.5F} do original, sobre a lentidão de quem usa um item. */
    public static final float SPELL_MOTION_BOOST = 2.5f;

    /** A velocidade de quem está usando aquele item, já com o Movimento ao Conjurar, se ele o souber. */
    public static float useSpeed(Player quem, ItemStack usando, float era) {
        if (!(usando.getItem() instanceof SpellItem) || !SkillData.of(quem).knows(SPELL_MOTION)) return era;
        return Math.min(1.0f, era * SPELL_MOTION_BOOST);
    }

    public static void init() {
    }
}
