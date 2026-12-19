package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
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
 * O <b>Refinador de Essência</b>: o {@code TileEntityEssenceRefiner} da 1.4.0.009.
 *
 * <p>Ele faz as <b>Essências</b>. Põe-se uma cruz de cinco coisas nas casas dele — em cima, dos lados, no meio
 * e em baixo — e, se a cruz for uma das receitas, ele leva <b>quatrocentas batidas</b> a refiná-la, gastando
 * <b>12,5 de Etherium</b> em cada uma: <b>cinco mil</b> por essência, cinco vezes o que ele guarda.
 *
 * <p>Ele <b>só bebe Neutro e Trevas</b> — o Prisma Celeste não lhe serve — e puxa da rede depressa: até
 * <b>quinhentos</b> de cada vez, de vinte em vinte batidas, para um depósito de <b>mil</b>. Sem Etherium
 * bastante para uma batida, a refinação <b>para onde está</b> e espera; tirando-se uma peça da cruz, ela
 * volta ao início.
 *
 * <p>No fim, sai uma peça na casa da direita em baixo e <b>gasta-se uma de cada casa</b> da cruz.
 *
 * <p><b>A tranca de chave-mestra ainda não entrou</b>, como no Calefator: as três casas de runa existem no
 * inventário e ficam à espera dela.
 */
public class EssenceRefinerBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    /** Quanto ele guarda: <b>mil</b>. */
    public static final int CAPACITY = 1000;
    /** Quanto ele pede de cada vez: <b>quinhentos</b>. */
    public static final int CHARGE_RATE = 500;
    /** Quanto tempo leva uma refinação: <b>quatrocentas batidas</b>. */
    public static final int REFINE_TIME = 400;
    /** E quanto custa cada batida. */
    public static final float POWER_PER_TICK = 12.5f;

    /** As nove casas: a cruz de cinco, a saída e três runas de tranca. */
    public static final int SIZE = 9;
    public static final int SLOT_GRID_FIRST = 0;
    public static final int SLOT_OUTPUT = 5;
    public static final int SLOT_RUNE_FIRST = 6;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    /** Quanto falta da refinação em curso; zero se não há nenhuma. */
    private int remaining;
    /** Se a rede deu o bastante para a última batida: é o que pisca a tela de vermelho. */
    private boolean powered;

    public EssenceRefinerBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.ESSENCE_REFINER_ENTITY, onde, feitio, CAPACITY);
    }

    /** As cinco casas da cruz, na ordem das receitas. */
    public List<ItemStack> grid() {
        List<ItemStack> grade = new ArrayList<>(EssenceRefinerRecipes.SIZE);
        for (int i = 0; i < EssenceRefinerRecipes.SIZE; i++) grade.add(this.items.get(SLOT_GRID_FIRST + i));
        return grade;
    }

    public boolean isRefining() {
        return this.remaining > 0;
    }

    public int remaining() {
        return this.remaining;
    }

    /** O quanto a refinação já andou, de zero a um. */
    public float progress() {
        return this.isRefining() ? 1.0f - this.remaining / (float) REFINE_TIME : 0.0f;
    }

    /** O {@code canRefine}: há o que pôr no meio, a cruz é uma receita e a saída tem lugar. */
    private boolean canRefine() {
        if (this.items.get(SLOT_GRID_FIRST + EssenceRefinerRecipes.CENTRE).isEmpty()) return false;
        ItemStack sai = EssenceRefinerRecipes.result(this.grid());
        if (sai.isEmpty()) return false;
        ItemStack tem = this.items.get(SLOT_OUTPUT);
        if (tem.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(tem, sai)) return false;
        return tem.getCount() < this.getMaxStackSize() && tem.getCount() < tem.getMaxStackSize()
                || tem.getCount() < sai.getMaxStackSize();
    }

    /** O {@code refineItem}: a peça vai para a saída e a cruz perde uma de cada casa. */
    private void refine() {
        if (!this.canRefine()) return;
        ItemStack sai = EssenceRefinerRecipes.result(this.grid());
        ItemStack tem = this.items.get(SLOT_OUTPUT);
        if (tem.isEmpty()) this.items.set(SLOT_OUTPUT, sai.copy());
        else if (tem.is(sai.getItem())) tem.grow(sai.getCount());

        for (int i = 0; i < EssenceRefinerRecipes.SIZE; i++) {
            int casa = SLOT_GRID_FIRST + i;
            ItemStack aí = this.items.get(casa);
            var resto = aí.getItem().getCraftingRemainder();
            if (resto != null) this.items.set(casa, resto.create());
            else aí.shrink(1);
        }
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        boolean muda = false;
        if (this.canRefine()) {
            if (this.remaining <= 0) {
                this.remaining = REFINE_TIME;
                muda = true;
            }
        } else if (this.remaining != 0) {
            this.remaining = 0;
            muda = true;
        }

        PowerNodes rede = PowerNodes.of(level);
        this.powered = rede.checkPower(this.getBlockPos(), POWER_PER_TICK);
        if (this.isRefining() && this.powered) {
            this.remaining--;
            if (this.remaining % 10 == 0) muda = true;
            if (this.remaining <= 0) {
                this.remaining = 0;
                this.refine();
                muda = true;
            }
            PowerType maior = rede.getHighestPowerType(this.getBlockPos());
            if (maior != null) rede.consumePower(this.getBlockPos(), this, maior, POWER_PER_TICK);
        }

        // a frente acende enquanto há refinação, com ou sem Etherium: é o setActiveTexture do original
        BlockState feitio = this.getBlockState();
        if (feitio.hasProperty(EssenceRefinerBlock.LIT) && feitio.getValue(EssenceRefinerBlock.LIT) != this.isRefining()) {
            level.setBlock(this.getBlockPos(), feitio.setValue(EssenceRefinerBlock.LIT, this.isRefining()), 2);
        }
        if (muda) {
            this.setChanged();
            level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // ---------------------------------------------------------------- o que a tela precisa

    /** Dois números: quanto falta, e se a rede está a dar o bastante. */
    private final ContainerData dados = new ContainerData() {
        @Override
        public int get(int qual) {
            return qual == EssenceRefinerMenu.DATA_REMAINING ? EssenceRefinerBlockEntity.this.remaining
                    : EssenceRefinerBlockEntity.this.powered ? 1 : 0;
        }

        @Override
        public void set(int qual, int quanto) {
            if (qual == EssenceRefinerMenu.DATA_REMAINING) EssenceRefinerBlockEntity.this.remaining = quanto;
            else EssenceRefinerBlockEntity.this.powered = quanto != 0;
        }

        @Override
        public int getCount() {
            return EssenceRefinerMenu.DATA_SIZE;
        }
    };

    public ContainerData data() {
        return this.dados;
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

    /** Neutro e Trevas: o {@code getValidPowerTypes} do original. */
    @Override
    public PowerType[] validPowerTypes() {
        return new PowerType[]{PowerType.NEUTRAL, PowerType.DARK};
    }

    // ---------------------------------------------------------------- as nove casas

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

    /**
     * <b>Nada entra por fora</b>, e só a saída se tira por fora: é o {@code isItemValidForSlot}, que devolve
     * sempre falso, e o {@code canExtractItem}, que só deixa a casa cinco.
     */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return false;
    }

    @Override
    public boolean canTakeItem(Container destino, int qual, ItemStack pilha) {
        return qual == SLOT_OUTPUT;
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    // ---------------------------------------------------------------- a tela

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumcraft.essence_refiner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new EssenceRefinerMenu(id, mochila, this);
    }

    // ---------------------------------------------------------------- o que se guarda

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putInt("refine_time", this.remaining);
        ContainerHelper.saveAllItems(saída, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.remaining = entrada.getIntOr("refine_time", 0);
        this.items.clear();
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
