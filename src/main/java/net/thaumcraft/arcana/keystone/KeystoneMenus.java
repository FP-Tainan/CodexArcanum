package net.thaumcraft.arcana.keystone;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.machine.FocusItem;
import net.thaumcraft.registry.TCMenus;

/**
 * As cinco telas da Pedra-Chave, com as casas onde o original as punha.
 */
public final class KeystoneMenus {
    private KeystoneMenus() {
    }

    /** Se é um foco de grau — o Menor, o comum ou o Maior —, que diz o raio da barreira e da pedra. */
    public static boolean isSpellFocus(ItemStack pilha) {
        return pilha.is(ArcanaItems.FOCI.get("focus_lesser")) || pilha.is(ArcanaItems.FOCI.get("focus_standard"))
                || pilha.is(ArcanaItems.FOCI.get("focus_greater"));
    }

    /** O grau do foco no original: Menor 0, comum 1, Maior 2; sem foco, −1. */
    public static int focusLevel(ItemStack pilha) {
        if (pilha.is(ArcanaItems.FOCI.get("focus_lesser"))) return 0;
        if (pilha.is(ArcanaItems.FOCI.get("focus_standard"))) return 1;
        if (pilha.is(ArcanaItems.FOCI.get("focus_greater"))) return 2;
        return -1;
    }

    /** Se é um foco de mira: de Monstro, de Criatura, de Item ou de Gente. */
    public static boolean isFilterFocus(ItemStack pilha) {
        return pilha.getItem() instanceof FocusItem foco && foco.filters();
    }

    /** A fechadura sozinha: portas, alçapões e o receptáculo. */
    public static class Lock extends RuneLockMenu {
        public Lock(int id, Inventory mochila) {
            this(id, mochila, new SimpleContainer(Keystones.RUNES));
        }

        public Lock(int id, Inventory mochila, Container fechadura) {
            super(TCMenus.KEYSTONE_LOCK, id, fechadura);
            this.ghosts(0, 62, 8);
            this.player(mochila, 40);
        }
    }

    /** O baú: vinte e sete casas, e as runas em cima. */
    public static class Chest extends RuneLockMenu {
        public Chest(int id, Inventory mochila) {
            this(id, mochila, new SimpleContainer(KeystoneChestBlockEntity.SIZE));
        }

        public Chest(int id, Inventory mochila, Container baú) {
            super(TCMenus.KEYSTONE_CHEST, id, baú);
            baú.startOpen(mochila.player);
            for (int linha = 0; linha < 3; linha++) {
                for (int coluna = 0; coluna < 9; coluna++) {
                    this.addSlot(new Slot(baú, coluna + linha * 9, 8 + 18 * coluna, 30 + linha * 18, Slot.Section.CONTAINER));
                }
            }
            this.ghosts(KeystoneChestBlockEntity.STORAGE, 62, 8);
            this.player(mochila, 98);
        }
    }

    /** A Barreira Astral: o foco que diz o raio, e as runas de quem passa. */
    public static class Barrier extends RuneLockMenu {
        public Barrier(int id, Inventory mochila) {
            this(id, mochila, new SimpleContainer(4));
        }

        public Barrier(int id, Inventory mochila, Container barreira) {
            super(TCMenus.ASTRAL_BARRIER, id, barreira);
            this.addSlot(new OnlySlot(barreira, 0, 80, 48, KeystoneMenus::isSpellFocus));
            this.ghosts(1, 62, 8);
            this.player(mochila, 98);
        }
    }

    /** A Porta Selada por Feitiço: o feitiço-senha embaixo, e as runas em cima. */
    public static class Sealed extends RuneLockMenu {
        public Sealed(int id, Inventory mochila) {
            this(id, mochila, new SimpleContainer(4));
        }

        public Sealed(int id, Inventory mochila, Container porta) {
            super(TCMenus.SPELL_SEALED_DOOR, id, porta);
            this.addSlot(new OnlySlot(porta, SpellSealedDoorBlockEntity.SPELL, 80, 48, pilha -> pilha.is(ArcanaItems.SPELL)));
            this.ghosts(0, 62, 8);
            this.player(mochila, 98);
        }
    }

    /**
     * O Invocador: os três focos, o feitiço no meio, as runas em cima e os números da tela.
     *
     * <p>O Shift leva os focos de mana e de carga para as casas de foco e o feitiço para a casa dele, como o
     * {@code mergeSpecialItems} do original.
     */
    public static class Summoner extends RuneLockMenu {
        private final net.minecraft.world.inventory.ContainerData dados;

        public Summoner(int id, Inventory mochila) {
            this(id, mochila, new SimpleContainer(net.thaumcraft.arcana.machine.SummonerBlockEntity.SIZE),
                    new net.minecraft.world.inventory.SimpleContainerData(net.thaumcraft.arcana.machine.SummonerBlockEntity.DATA_SIZE));
        }

        public Summoner(int id, Inventory mochila, Container invocador, net.minecraft.world.inventory.ContainerData dados) {
            super(TCMenus.SUMMONER, id, invocador);
            this.dados = dados;
            this.addDataSlots(dados);
            for (int i = 0; i < 3; i++) {
                this.addSlot(new OnlySlot(invocador, i, 62 + 18 * i, 28,
                        pilha -> net.thaumcraft.arcana.ArcanaItems.FOCI.containsValue(pilha.getItem())));
            }
            this.addSlot(new OnlySlot(invocador, net.thaumcraft.arcana.machine.SummonerBlockEntity.SPELL, 80, 68,
                    pilha -> pilha.is(ArcanaItems.SPELL)));
            this.ghosts(net.thaumcraft.arcana.machine.SummonerBlockEntity.RUNE_FIRST, 62, 8);
            this.player(mochila, 163);
        }

        /** O custo de chamar. */
        public float summonCost() {
            return this.dados.get(0);
        }

        /** O de manter, por segundo. */
        public float maintainCost() {
            return this.dados.get(1) / 100.0f;
        }

        /** O Etherium guardado. */
        public float power() {
            return this.dados.get(2);
        }

        public boolean ready() {
            return this.dados.get(3) != 0;
        }

        @Override
        protected boolean moveToBlock(ItemStack pilha) {
            // só os focos de mana e de carga vão sozinhos para as casas de foco, como no original
            boolean foco = pilha.is(ArcanaItems.FOCI.get("focus_mana")) || pilha.is(ArcanaItems.FOCI.get("focus_charge"));
            if (!foco && !pilha.is(ArcanaItems.SPELL)) return false;
            return super.moveToBlock(pilha);
        }
    }

    /** A Pedra-Vidente: o foco do raio, o foco do que ela procura, e as runas. */
    public static class Seer extends RuneLockMenu {
        public Seer(int id, Inventory mochila) {
            this(id, mochila, new SimpleContainer(5));
        }

        public Seer(int id, Inventory mochila, Container pedra) {
            super(TCMenus.SEER_STONE, id, pedra);
            this.addSlot(new OnlySlot(pedra, 0, 44, 48, KeystoneMenus::isSpellFocus));
            this.addSlot(new OnlySlot(pedra, 1, 116, 48, KeystoneMenus::isFilterFocus));
            this.ghosts(2, 62, 8);
            this.player(mochila, 98);
        }
    }

    /**
     * A Pedra-Chave na mão: três runas de verdade, em triângulo, que se gravam na pedra quando a tela fecha.
     *
     * <p>A pedra que está aberta não sai do lugar enquanto a tela estiver aberta.
     */
    public static class Stone extends RuneLockMenu {
        private final Player quem;
        private final int casaDaPedra;

        public Stone(int id, Inventory mochila) {
            this(id, mochila, mochila.getSelectedSlot());
        }

        public Stone(int id, Inventory mochila, int casaDaPedra) {
            super(TCMenus.KEYSTONE, id, new SimpleContainer(Keystones.RUNES));
            this.quem = mochila.player;
            this.casaDaPedra = casaDaPedra;
            ItemStack pedra = mochila.getItem(casaDaPedra);
            NonNullList<ItemStack> runas = NonNullList.withSize(Keystones.RUNES, ItemStack.EMPTY);
            if (pedra.is(ArcanaItems.KEYSTONE)) {
                pedra.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(runas);
            }
            for (int i = 0; i < Keystones.RUNES; i++) this.bloco.setItem(i, runas.get(i));
            this.addSlot(new OnlySlot(this.bloco, 0, 80, 18, Keystones::isRune));
            this.addSlot(new OnlySlot(this.bloco, 1, 91, 36, Keystones::isRune));
            this.addSlot(new OnlySlot(this.bloco, 2, 69, 36, Keystones::isRune));
            this.casasDoBloco = this.slots.size();
            for (int linha = 0; linha < 3; linha++) {
                for (int coluna = 0; coluna < 9; coluna++) {
                    this.addSlot(new Slot(mochila, coluna + linha * 9 + 9, 8 + coluna * 18, 121 + linha * 18, Slot.Section.INVENTORY));
                }
            }
            for (int coluna = 0; coluna < 9; coluna++) {
                if (coluna == casaDaPedra) {
                    this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 179, Slot.Section.HOTBAR) {
                        @Override
                        public boolean mayPickup(Player gente) {
                            return false;
                        }

                        @Override
                        public boolean mayPlace(ItemStack pilha) {
                            return false;
                        }
                    });
                } else {
                    this.addSlot(new Slot(mochila, coluna, 8 + coluna * 18, 179, Slot.Section.HOTBAR));
                }
            }
        }

        @Override
        public void clicked(int qual, int botão, net.minecraft.world.inventory.ContainerInput como, Player gente) {
            // nem a troca pelos números mexe na pedra aberta
            if (como == net.minecraft.world.inventory.ContainerInput.SWAP && botão == this.casaDaPedra) return;
            super.clicked(qual, botão, como, gente);
        }

        @Override
        public boolean stillValid(Player gente) {
            return gente.getInventory().getItem(this.casaDaPedra).is(ArcanaItems.KEYSTONE);
        }

        @Override
        public void removed(Player gente) {
            super.removed(gente);
            ItemStack pedra = gente.getInventory().getItem(this.casaDaPedra);
            if (pedra.is(ArcanaItems.KEYSTONE)) {
                java.util.List<ItemStack> runas = new java.util.ArrayList<>();
                for (int i = 0; i < Keystones.RUNES; i++) runas.add(this.bloco.getItem(i).copy());
                pedra.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(runas));
            } else if (!gente.level().isClientSide()) {
                // a pedra sumiu: as runas voltam para a mochila
                for (int i = 0; i < Keystones.RUNES; i++) {
                    ItemStack runa = this.bloco.removeItemNoUpdate(i);
                    if (!runa.isEmpty() && !gente.getInventory().add(runa)) gente.drop(runa, false, net.minecraft.util.Prediction.SERVER_ONLY);
                }
            }
        }

        public Player owner() {
            return this.quem;
        }
    }
}
