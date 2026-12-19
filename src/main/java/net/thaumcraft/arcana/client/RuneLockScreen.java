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
}
