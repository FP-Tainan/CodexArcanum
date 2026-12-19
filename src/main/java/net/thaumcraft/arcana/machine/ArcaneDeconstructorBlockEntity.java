package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * O <b>Desconstrutor Arcano</b>: o {@code TileEntityArcaneDeconstructor} da 1.4.0.009.
 *
 * <p>Ele desfaz. Põe-se uma coisa dentro e ele devolve <b>os ingredientes da receita dela</b> —
 * duzentas batidas por peça, a <b>1,25</b> de Etherium por batida, e <b>só de Trevas</b>: é a única
 * máquina do mod que não aceita outro tipo.
 *
 * <p><b>Para onde vai o que ele devolve.</b> Ele procura, nos <b>vinte e seis</b> lugares à volta, uma
 * caixa que aceite o que saiu; achando, mete lá. Não achando, <b>atira ao chão</b>, um bloco e meio acima
 * de si. É assim no original, e vale saber: um Desconstrutor sem baú ao lado faz um monte no chão.
 *
 * <p><b>Três coisas dele não fazem nada, e é assim no original.</b> As nove casas de saída
 * <b>nunca se enchem</b> — o caminho que as encheria não existe, e até a variável que o original declara
 * para isso ({@code boolean eject}) fica por usar. E as três casas de Foco de Carga não mexem em nada: o
 * tempo e o gasto são números escritos à mão no código. Ficam como estão.
 */
public class ArcaneDeconstructorBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    /** Quanto ele puxa de cada vez: <b>250</b>. */
    public static final int CHARGE_RATE = 250;
    /** Quanto gasta por batida. */
    public static final float POWER_PER_TICK = 1.25f;
    /** E quanto leva a desfazer uma peça. */
    public static final int DECONSTRUCTION_TIME = 200;

    /** As dezesseis casas: o que entra, nove de saída que nunca enchem, três focos e três runas. */
    public static final int SIZE = 16;
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT_FIRST = 1;
    public static final int SLOT_FOCUS_FIRST = 10;
    public static final int SLOT_RUNE_FIRST = 13;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int time;
    private List<ItemStack> receita;

    public ArcaneDeconstructorBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.ARCANE_DECONSTRUCTOR_ENTITY, onde, feitio, CHARGE_RATE);
    }

    public boolean isActive() {
        return this.time > 0;
    }

    /** O quanto o desfazer já andou, de zero a um. */
    public float progress() {
        return Math.min(1.0f, this.time / (float) DECONSTRUCTION_TIME);
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        if (!this.isActive()) {
            if (!this.items.get(SLOT_INPUT).isEmpty()) this.time = 1;
            return;
        }
        if (this.items.get(SLOT_INPUT).isEmpty()) {
            this.time = 0;
            this.receita = null;
            this.sync(level);
            return;
        }
        PowerNodes rede = PowerNodes.of(level);
        if (!rede.checkPower(this.getBlockPos(), PowerType.DARK, POWER_PER_TICK)) return;

        if (this.receita == null) {
            this.receita = this.ingredients(level);
            if (this.receita == null) {
                // o que não se desfaz volta para o mundo e a casa fica vazia
                this.giveBack(level, this.items.get(SLOT_INPUT));
                this.items.set(SLOT_INPUT, ItemStack.EMPTY);
            }
        } else {
            if (this.time++ >= DECONSTRUCTION_TIME) {
                List<ItemStack> saiu = this.ingredients(level);
                if (saiu != null) {
                    for (ItemStack pedaço : saiu) this.giveBack(level, pedaço);
                }
                this.receita = null;
                this.items.get(SLOT_INPUT).shrink(1);
                this.time = 0;
            }
            if (this.time % 10 == 0) this.sync(level);
        }
        rede.consumePower(this.getBlockPos(), this, PowerType.DARK, POWER_PER_TICK);
    }

    /**
     * Os ingredientes da receita do que está lá dentro, ou nada se não há receita.
     *
     * <p>O original percorre as receitas de bancada à procura de uma que faça aquilo. Aqui faz-se o
     * mesmo pelo lado de hoje: pergunta-se ao livro de receitas quais fazem aquele item.
     */
    private List<ItemStack> ingredients(ServerLevel level) {
        ItemStack dentro = this.items.get(SLOT_INPUT);
        if (dentro.isEmpty()) return null;
        for (RecipeHolder<?> qual : level.recipeAccess().getRecipes()) {
            if (qual.value().getType() != RecipeType.CRAFTING) continue;
            // no 26.4 a receita não diz mais o que faz; o que ela mostra no livro de receitas diz
            var mostra = qual.value().display();
            ItemStack sai = mostra.isEmpty() ? ItemStack.EMPTY
                    : mostra.getFirst().result().resolveForFirstStack(SlotDisplayContext.fromLevel(level));
            if (sai.isEmpty() || !sai.is(dentro.getItem())) continue;
            List<ItemStack> pedaços = new ArrayList<>();
            for (var ingrediente : qual.value().placementInfo().ingredients()) {
                var primeiro = ingrediente.items().findFirst();
                if (primeiro.isEmpty()) continue;
                pedaços.add(new ItemStack(primeiro.get()));
            }
            if (!pedaços.isEmpty()) return pedaços;
        }
        return null;
    }

    /**
     * O {@code transferOrEjectItem}: procura uma caixa nos vinte e seis lugares à volta e, não achando,
     * atira ao chão.
     */
    private void giveBack(ServerLevel level, ItemStack pedaço) {
        if (pedaço.isEmpty()) return;
        BlockPos onde = this.getBlockPos();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -1; k <= 1; k++) {
                    if (i == 0 && j == 0 && k == 0) continue;
                    if (!(level.getBlockEntity(onde.offset(i, j, k)) instanceof Container caixa)) continue;
                    if (cabe(caixa, pedaço)) return;
                }
            }
        }
        net.minecraft.world.Containers.dropItemStack(level, onde.getX() + 0.5, onde.getY() + 1.5,
                onde.getZ() + 0.5, pedaço);
    }

    /** Tenta juntar aquilo àquela caixa; devolve se coube inteiro. */
    private static boolean cabe(Container caixa, ItemStack pedaço) {
        for (int casa = 0; casa < caixa.getContainerSize(); casa++) {
            ItemStack tem = caixa.getItem(casa);
            if (tem.isEmpty()) {
                if (!caixa.canPlaceItem(casa, pedaço)) continue;
                caixa.setItem(casa, pedaço.copy());
                pedaço.setCount(0);
                return true;
            }
            if (!ItemStack.isSameItemSameComponents(tem, pedaço)) continue;
            int cabe = Math.min(tem.getMaxStackSize(), caixa.getMaxStackSize()) - tem.getCount();
            if (cabe <= 0) continue;
            int leva = Math.min(cabe, pedaço.getCount());
            tem.grow(leva);
            pedaço.shrink(leva);
            if (pedaço.isEmpty()) return true;
        }
        return false;
    }

    private void sync(ServerLevel level) {
        this.setChanged();
        level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    // ---------------------------------------------------------------- o que ele é na rede

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canProvidePower(PowerType type) {
        return false;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    /** Ele só bebe Trevas. */
    @Override
    public PowerType[] validPowerTypes() {
        return new PowerType[]{PowerType.DARK};
    }

    // ---------------------------------------------------------------- as casas

    /** As runas da tranca são fantasmas: funil nenhum as tira, senão viravam runas de verdade. */
    @Override
    public boolean canTakeItem(net.minecraft.world.Container destino, int qual, ItemStack pilha) {
        return qual < SLOT_RUNE_FIRST;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack pilha : this.items) {
            if (!pilha.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int qual) {
        return this.items.get(qual);
    }

    @Override
    public ItemStack removeItem(int qual, int quantos) {
        return ContainerHelper.removeItem(this.items, qual, quantos);
    }

    @Override
    public ItemStack removeItemNoUpdate(int qual) {
        return ContainerHelper.takeItem(this.items, qual);
    }

    @Override
    public void setItem(int qual, ItemStack pilha) {
        this.items.set(qual, pilha);
        pilha.limitSize(this.getMaxStackSize());
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return qual == SLOT_INPUT;
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    // ---------------------------------------------------------------- a tela

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumcraft.arcane_deconstructor");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new ArcaneDeconstructorMenu(id, mochila, this);
    }

    /** Os números que a tela precisa. */
    private final net.minecraft.world.inventory.ContainerData dados = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int qual) {
            return ArcaneDeconstructorBlockEntity.this.time;
        }

        @Override
        public void set(int qual, int quanto) {
            ArcaneDeconstructorBlockEntity.this.time = quanto;
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public net.minecraft.world.inventory.ContainerData data() {
        return this.dados;
    }

    // ---------------------------------------------------------------- o que se guarda

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putInt("time", this.time);
        ContainerHelper.saveAllItems(saída, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.time = entrada.getIntOr("time", 0);
        ContainerHelper.loadAllItems(entrada, this.items);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registos) {
        return this.saveWithoutMetadata(registos);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
