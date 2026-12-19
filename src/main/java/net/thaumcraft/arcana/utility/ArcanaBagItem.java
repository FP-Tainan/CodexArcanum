package net.thaumcraft.arcana.utility;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.keystone.Keystones;

import java.util.List;
import java.util.function.Consumer;

/**
 * A <b>Bolsa de Runas</b> e a <b>Bolsa de Essências</b>: o {@code ItemRuneBag} e o {@code ItemEssenceBag}.
 *
 * <p>Uma bolsa que só aceita uma coisa: dezesseis runas, ou doze essências. Agachado, o uso abre; o que fica
 * dentro mora na própria bolsa e vai com ela para onde for.
 */
public class ArcanaBagItem extends Item {
    /** As duas bolsas, com quantas casas cada uma tem. */
    public enum Kind {
        RUNES(16),
        ESSENCES(12);

        public final int size;

        Kind(int size) {
            this.size = size;
        }

        /** O {@code SlotRuneOnly} e o {@code SlotEssenceOnly}. */
        public boolean accepts(ItemStack pilha) {
            return this == RUNES ? Keystones.isRune(pilha) : isEssence(pilha);
        }
    }

    private final Kind kind;

    public ArcanaBagItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return this.kind;
    }

    /** Qualquer uma das treze do {@code ItemEssence}, os dois núcleos inclusive. */
    public static boolean isEssence(ItemStack pilha) {
        return !pilha.isEmpty() && ArcanaItems.ESSENCES.containsValue(pilha.getItem());
    }

    /** O que a bolsa guarda, casa por casa. */
    public static NonNullList<ItemStack> contents(ItemStack bolsa, int casas) {
        NonNullList<ItemStack> lista = NonNullList.withSize(casas, ItemStack.EMPTY);
        bolsa.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(lista);
        return lista;
    }

    public static void setContents(ItemStack bolsa, List<ItemStack> lista) {
        bolsa.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(lista));
    }

    @Override
    public InteractionResult use(Level level, Player quem, InteractionHand mão) {
        if (!quem.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            int casa = mão == InteractionHand.MAIN_HAND ? quem.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
            Kind qual = this.kind;
            quem.openMenu(new SimpleMenuProvider((id, mochila, gente) -> qual == Kind.RUNES
                    ? new ArcanaBagMenu.Runes(id, mochila, casa)
                    : new ArcanaBagMenu.Essences(id, mochila, casa), this.getName(quem.getItemInHand(mão))));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack pilha, TooltipContext contexto, TooltipDisplay mostra, Consumer<Component> linhas,
                                TooltipFlag marca) {
        linhas.accept(Component.translatable("tc.keystone.open").withStyle(net.minecraft.ChatFormatting.GRAY));
        int quantas = 0;
        for (ItemStack dentro : contents(pilha, this.kind.size)) if (!dentro.isEmpty()) quantas++;
        linhas.accept(Component.translatable("tc.bag.filled", quantas, this.kind.size).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
