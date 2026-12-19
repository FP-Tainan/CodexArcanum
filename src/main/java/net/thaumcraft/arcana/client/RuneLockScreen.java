package net.thaumcraft.arcana.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.keystone.KeystoneMenus;
import net.thaumcraft.arcana.keystone.RuneLockMenu;

/**
 * As telas das Pedras-Chave: a folha do original e mais nada. As cinco usam esta classe, cada uma com a sua
 * folha e o seu tamanho; nenhuma escreve rótulo, como no original.
 */
public class RuneLockScreen<M extends RuneLockMenu> extends AbstractContainerScreen<M> {
    public static final Identifier LOCK = Thaumcraft.id("textures/gui/keystone_lock.png");
    public static final Identifier CHEST = Thaumcraft.id("textures/gui/keystone_chest.png");
    public static final Identifier BARRIER = Thaumcraft.id("textures/gui/astral_barrier.png");
    public static final Identifier SEER = Thaumcraft.id("textures/gui/arcane_seer_stone.png");
    public static final Identifier STONE = Thaumcraft.id("textures/gui/keystone.png");

    private final Identifier folha;

    public RuneLockScreen(M menu, Inventory mochila, Component título, Identifier folha, int largura, int altura) {
        super(menu, mochila, título, largura, altura);
        this.folha = folha;
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, this.folha, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, 256, 256);
    }
    public static class Stone extends RuneLockScreen<KeystoneMenus.Stone> {
        public Stone(KeystoneMenus.Stone m, Inventory i, Component t) {
            super(m, i, t, STONE, 176, 203);
        }
    }

    public static class Lock extends RuneLockScreen<KeystoneMenus.Lock> {
        public Lock(KeystoneMenus.Lock m, Inventory i, Component t) {
            super(m, i, t, LOCK, 176, 134);
        }
    }

    public static class Chest extends RuneLockScreen<KeystoneMenus.Chest> {
        public Chest(KeystoneMenus.Chest m, Inventory i, Component t) {
            super(m, i, t, CHEST, 176, 180);
        }
    }

    public static class Barrier extends RuneLockScreen<KeystoneMenus.Barrier> {
        public Barrier(KeystoneMenus.Barrier m, Inventory i, Component t) {
            super(m, i, t, BARRIER, 176, 180);
        }
    }

    public static class Seer extends RuneLockScreen<KeystoneMenus.Seer> {
        public Seer(KeystoneMenus.Seer m, Inventory i, Component t) {
            super(m, i, t, SEER, 176, 180);
        }
    }
    public static class Sealed extends RuneLockScreen<KeystoneMenus.Sealed> {
        public Sealed(KeystoneMenus.Sealed m, Inventory i, Component t) {
            super(m, i, t, BARRIER, 176, 180);
        }
    }
    /** O Invocador: a folha dele e, no painel do meio, os custos e se está pronto, como o {@code GuiSummoner}. */
    public static class Summoner extends RuneLockScreen<KeystoneMenus.Summoner> {
        public static final Identifier SUMMONER = Thaumcraft.id("textures/gui/summoner.png");
        private static final int CINZA = 0xFF777777;
        private static final int VERDE = 0xFF007700;
        private static final int VERMELHO = 0xFF770000;

        public Summoner(KeystoneMenus.Summoner m, Inventory i, Component t) {
            super(m, i, t, SUMMONER, 176, 245);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g) {
            super.extractLabels(g);
            String chamar = Component.translatable("tc.summoner.summon_cost").getString() + ":";
            String manter = Component.translatable("tc.summoner.maintain_cost").getString() + ":";
            boolean dá = this.menu.summonCost() <= this.menu.power();
            int cor = dá ? VERDE : VERMELHO;
            int recuo = this.font.width(chamar) + 25;
            g.text(this.font, manter, this.imageWidth - recuo, this.imageHeight - 130, CINZA, false);
            g.text(this.font, String.format(java.util.Locale.ROOT, "%.2f/s", this.menu.maintainCost()),
                    this.imageWidth - recuo, this.imageHeight - 120, cor, false);
            g.text(this.font, chamar, 20, this.imageHeight - 130, CINZA, false);
            g.text(this.font, String.format(java.util.Locale.ROOT, "%.2f", this.menu.summonCost()), 20, this.imageHeight - 120, cor, false);
            boolean pronto = this.menu.ready();
            String fala = Component.translatable(pronto ? "tc.summoner.ready" : "tc.summoner.not_ready").getString();
            g.text(this.font, fala, this.imageWidth / 2 - this.font.width(fala) / 2, this.imageHeight - 107, pronto ? VERDE : VERMELHO, false);
        }
    }

    /** O Gerador Inerte: a folha do Habitat dos Flickers, como no original. */
    public static class InertSpawner extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<net.thaumcraft.arcana.machine.InertSpawnerMenu> {
        public static final Identifier FOLHA = Thaumcraft.id("textures/gui/inert_spawner.png");

        public InertSpawner(net.thaumcraft.arcana.machine.InertSpawnerMenu m, Inventory i, Component t) {
            super(m, i, t, 176, 166);
            this.titleLabelY = -1000;
            this.inventoryLabelY = -1000;
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor graphics) {
            super.extractBackground(graphics);
            graphics.blit(GuiPipeline.TEXTURED, FOLHA, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        }
    }
}
