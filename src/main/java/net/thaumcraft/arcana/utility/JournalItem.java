package net.thaumcraft.arcana.utility;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.thaumcraft.arcana.ArcanaComponents;

import java.util.function.Consumer;

/**
 * O <b>Diário</b>: o {@code ItemJournal}. Um livro que guarda experiência.
 *
 * <p>O primeiro a usá-lo escreve o nome na primeira página e ele passa a ser só dele. Agachado, o uso tira
 * <b>dez pontos</b> de experiência de quem usa e os guarda; de pé, devolve até dez. Ninguém mais consegue nem
 * guardar nem tirar.
 */
public class JournalItem extends Item {
    /** Os dez pontos de cada vez do original. */
    public static final int STEP = 10;

    public JournalItem(Properties properties) {
        super(properties);
    }

    public static String owner(ItemStack diário) {
        return diário.get(ArcanaComponents.JOURNAL_OWNER);
    }

    public static int stored(ItemStack diário) {
        return diário.getOrDefault(ArcanaComponents.JOURNAL_XP, 0);
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        ItemStack diário = quem.getItemInHand(mão);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        String dono = owner(diário);
        String eu = quem.getName().getString();
        if (dono == null) {
            diário.set(ArcanaComponents.JOURNAL_OWNER, eu);
        } else if (!dono.equals(eu)) {
            quem.sendSystemMessage(Component.translatable("tc.journal.not_yours"));
            return InteractionResult.CONSUME;
        }
        if (quem.isShiftKeyDown()) {
            int tirou = deduct(quem, STEP);
            diário.set(ArcanaComponents.JOURNAL_XP, stored(diário) + tirou);
        } else {
            int devolve = Math.min(stored(diário), STEP);
            if (devolve > 0) {
                quem.giveExperiencePoints(devolve);
                diário.set(ArcanaComponents.JOURNAL_XP, stored(diário) - devolve);
            }
        }
        return InteractionResult.CONSUME;
    }

    /** O {@code EntityUtilities.deductXP}: tira até tanto, e diz quanto tirou de fato. */
    public static int deduct(Player quem, int quanto) {
        int tem = points(quem);
        int tira = Math.min(tem, quanto);
        if (tira > 0) quem.giveExperiencePoints(-tira);
        return tira;
    }

    /** Toda a experiência que alguém tem, em pontos: os níveis inteiros e o pedaço da barra. */
    public static int points(Player quem) {
        int total = 0;
        for (int nível = 0; nível < quem.experienceLevel; nível++) total += barFor(nível);
        return total + Math.round(quem.experienceProgress * barFor(quem.experienceLevel));
    }

    /** O tamanho da barra de um nível, a régua do jogo. */
    private static int barFor(int nível) {
        if (nível >= 30) return 112 + (nível - 30) * 9;
        if (nível >= 15) return 37 + (nível - 15) * 5;
        return 7 + nível * 2;
    }

    @Override
    public void appendHoverText(ItemStack diário, TooltipContext contexto, TooltipDisplay mostra, Consumer<Component> linhas,
                                TooltipFlag marca) {
        String dono = owner(diário);
        if (dono == null) {
            linhas.accept(Component.translatable("tc.journal.unowned").withStyle(ChatFormatting.GRAY));
            linhas.accept(Component.translatable("tc.journal.use").withStyle(ChatFormatting.GRAY));
            return;
        }
        linhas.accept(Component.translatable("tc.journal.owner").withStyle(ChatFormatting.GRAY));
        linhas.accept(Component.translatable("tc.journal.owner2", dono).withStyle(ChatFormatting.GRAY));
        Player eu = net.thaumcraft.shattered.VeilSight.localPlayer.get();
        if (eu != null && dono.equals(eu.getName().getString())) {
            linhas.accept(Component.translatable("tc.journal.xp", stored(diário)).withStyle(ChatFormatting.GRAY));
            linhas.accept(Component.translatable("tc.journal.use").withStyle(ChatFormatting.GRAY));
        }
    }
}
