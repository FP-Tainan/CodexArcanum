package net.thaumcraft.arcana;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.thaumcraft.Thaumcraft;

/**
 * O <b>depósito da Fenda</b>: o {@code RiftStorage} do Ars Magica 2.
 *
 * <p>São cinquenta e quatro casas guardadas no jogador, não na Fenda. A Fenda é só a porta: qualquer uma que o
 * jogador abrir mostra o mesmo depósito, e uma fraca mostra só as primeiras fileiras dele. O que está nas
 * fileiras de baixo continua lá, esperando uma Fenda mais forte. O depósito vai junto quando o jogador morre.
 */
public final class RiftStorage {
    /** As seis fileiras do original. */
    public static final int SIZE = 54;

    public static final AttachmentType<ItemContainerContents> DATA =
            AttachmentRegistry.<ItemContainerContents>builder()
                    .initializer(() -> ItemContainerContents.EMPTY)
                    .persistent(ItemContainerContents.CODEC)
                    .copyOnDeath()
                    .buildAndRegister(Thaumcraft.id("rift_storage"));

    private RiftStorage() {
    }

    /** O que está guardado, casa por casa. */
    public static NonNullList<ItemStack> of(Player quem) {
        NonNullList<ItemStack> casas = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        quem.getAttachedOrCreate(DATA).copyInto(casas);
        return casas;
    }

    public static void set(Player quem, NonNullList<ItemStack> casas) {
        quem.setAttached(DATA, ItemContainerContents.fromItems(casas));
    }

    /** Quantas fileiras uma Fenda daquele nível abre: uma, três ou seis. */
    public static int rows(int nível) {
        return switch (nível) {
            case 2 -> 3;
            case 3 -> 6;
            default -> 1;
        };
    }

    /**
     * O depósito aberto por uma Fenda. Ele escreve no jogador a cada mudança, e só vale enquanto a Fenda existir
     * e o jogador estiver a menos de oito blocos dela.
     */
    public static final class Open extends SimpleContainer {
        private final Player quem;
        private final RiftStorageEntity porta;

        public Open(Player quem, RiftStorageEntity porta) {
            super(SIZE);
            // enche antes de saber de quem é, para o setChanged não regravar o depósito cinquenta e quatro vezes
            NonNullList<ItemStack> casas = RiftStorage.of(quem);
            for (int i = 0; i < SIZE; i++) this.setItem(i, casas.get(i));
            this.quem = quem;
            this.porta = porta;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (this.quem == null) return;
            NonNullList<ItemStack> casas = NonNullList.withSize(SIZE, ItemStack.EMPTY);
            for (int i = 0; i < SIZE; i++) casas.set(i, this.getItem(i).copy());
            RiftStorage.set(this.quem, casas);
        }

        @Override
        public boolean stillValid(Player quem) {
            return this.porta.isAlive() && quem.distanceToSqr(this.porta) < 64.0;
        }
    }

    public static void init() {
    }
}
