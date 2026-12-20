package net.thaumcraft.occulta.shift;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.occulta.vampire.Vampire;
import net.thaumcraft.occulta.vampire.VampirePowers;
import net.thaumcraft.occulta.wolf.Werewolf;

/**
 * <b>A tecla de mudar de forma</b>: um atalho que o original não tinha.
 *
 * <p>No Witchery o lobisomem muda segurando o <b>Amuleto da Lua</b>, e o vampiro vira morcego escolhendo o poder com
 * a tecla e apertando o botão de usar. Aqui uma tecla só faz as duas coisas, pelas mesmas regras:
 *
 * <ul>
 *   <li><b>De morcego</b>, ela tira a forma de morcego, que é de graça;</li>
 *   <li><b>lobisomem</b> do segundo grau em diante (o que já manda na mudança) passa de gente a lobo e de lobo a
 *   gente; <b>agachado</b>, do quinto grau em diante, vai para o lobisomem e volta dele — a mesma conta do
 *   amuleto, sem precisar do amuleto e sem gastá-lo;</li>
 *   <li><b>vampiro</b> do sétimo grau em diante vira morcego, pagando o sangue de sempre.</li>
 * </ul>
 *
 * <p>O que segura a forma continua valendo: o <b>acônito</b> impede a mudança, e a <b>lua cheia</b> devolve o lobo a
 * quem tentar voltar a ser gente sem o amuleto na mochila.
 */
public final class ShapeShift {
    private ShapeShift() {
    }

    /** O recado de quem apertou a tecla, e se estava agachado. */
    public record Muda(boolean agachado) implements CustomPacketPayload {
        public static final Type<Muda> TYPE = new Type<>(Thaumcraft.id("shape_shift"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Muda> CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, Muda::agachado, Muda::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** O que a tecla fez: para a prova e para o recado na tela. */
    public enum Resultado {
        NADA, SAIU_DO_MORCEGO, VIROU_MORCEGO, SEM_SANGUE, MUDOU_DE_FORMA, ACÔNITO
    }

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(Muda.TYPE, Muda.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Muda.TYPE, (recado, quem) ->
                quem.server().execute(() -> {
                    Player gente = quem.player();
                    if (!(gente.level() instanceof ServerLevel mundo)) return;
                    Resultado deu = muda(mundo, gente, recado.agachado());
                    if (deu == Resultado.NADA) {
                        gente.sendOverlayMessage(Component.translatable("tc.shapeshift.none"));
                    } else if (deu == Resultado.ACÔNITO) {
                        gente.sendOverlayMessage(Component.translatable("tc.shapeshift.wolfsbane"));
                    } else if (deu == Resultado.SEM_SANGUE) {
                        gente.sendOverlayMessage(Component.translatable("tc.shapeshift.blood"));
                    }
                }));
    }

    /** A mudança, do lado do servidor. */
    public static Resultado muda(ServerLevel level, Player quem, boolean agachado) {
        if (VampirePowers.emMorcego(quem)) {
            VampirePowers.tiraOMorcego(quem);
            estouro(level, quem);
            return Resultado.SAIU_DO_MORCEGO;
        }

        if (Werewolf.mandaNaMudança(quem)) {
            if (Werewolf.temAcônito(quem)) return Resultado.ACÔNITO;
            Werewolf.Forma era = Werewolf.formaDe(quem);
            boolean querLobisomem = agachado && Werewolf.podeSerLobisomem(quem);
            Werewolf.Forma vai = switch (era) {
                case GENTE -> querLobisomem ? Werewolf.Forma.LOBISOMEM : Werewolf.Forma.LOBO;
                case LOBO -> querLobisomem ? Werewolf.Forma.LOBISOMEM : Werewolf.Forma.GENTE;
                case LOBISOMEM -> agachado ? Werewolf.Forma.GENTE : Werewolf.Forma.LOBO;
            };
            if (vai == era) return Resultado.NADA;
            Werewolf.forma(quem, vai);
            if (vai.éBicho()) Werewolf.vira(level, quem, vai);
            estouro(level, quem);
            return Resultado.MUDOU_DE_FORMA;
        }

        if (Vampire.é(quem) && Vampire.grauDe(quem) >= VampirePowers.Poder.MORCEGO.grau) {
            if (!VampirePowers.viraMorcego(quem)) return Resultado.SEM_SANGUE;
            estouro(level, quem);
            return Resultado.VIROU_MORCEGO;
        }
        return Resultado.NADA;
    }

    private static void estouro(ServerLevel level, Player quem) {
        level.playSound(null, quem.getX(), quem.getY(), quem.getZ(), SoundEvents.FIRE_EXTINGUISH,
                SoundSource.PLAYERS, 1.0f, 1.0f);
        level.sendParticles(ParticleTypes.EXPLOSION, quem.getX(), quem.getY() + 1.0, quem.getZ(),
                8, 0.5, 0.5, 0.5, 0.0);
    }
}
