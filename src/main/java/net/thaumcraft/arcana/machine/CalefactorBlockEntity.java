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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;

/**
 * O <b>Calefator</b>: o {@code TileEntityCalefactor} da 1.4.0.009.
 *
 * <p>O forno do arcanista. Ele cozinha o que um forno cozinha, <b>sem combustível</b> — gasta Etherium —,
 * e faz três coisas que um forno não faz.
 *
 * <p><b>A primeira:</b> uma vez em quatro ele deixa cair um <b>Pó de Vinteum</b> numa casa à parte. Não é
 * sobra de nada: é o próprio cozinhar que o produz, e é a razão de ter um Calefator a trabalhar mesmo
 * quando não há nada para cozinhar.
 *
 * <p><b>A segunda:</b> estando ligado às <b>três</b> fontes ao mesmo tempo — Luz, Neutro e Trevas —, ele
 * <b>dobra</b> o que sai de comida, de blocos e das pedras do ramo. É a recompensa de montar a rede
 * inteira em vez de só um obelisco.
 *
 * <p><b>A terceira:</b> comida tem ainda <b>quinze por cento</b> de sair dobrada por si, mesmo sem as três
 * fontes.
 *
 * <p>E os <b>Focos</b> mudam-lhe os números: cada <b>Foco de Carga</b> corta o tempo <b>a metade</b> e
 * multiplica o gasto por <b>2,25</b>; cada <b>Foco de Mana</b> corta o gasto <b>a metade</b>. Com os dois
 * juntos, cozinha depressa e sai barato.
 */
public class CalefactorBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    /** Quanto ele guarda: <b>cem</b>. */
    public static final int CAPACITY = 100;
    /** Quanto tempo leva um cozimento, sem focos: <b>220 batidas</b>. */
    public static final short BASE_COOK_TIME = 220;
    /** E quanto custa cada batida de cozimento. */
    public static final float BASE_POWER_PER_TICK = 0.85f;
    /** O que cada Foco de Carga faz ao tempo e ao gasto. */
    public static final double CHARGE_TIME = 0.5;
    public static final double CHARGE_COST = 2.25;
    /** E o que o Foco de Mana faz ao gasto. */
    public static final double MANA_COST = 0.5;
    /** De quantas em quantas vezes sai o Pó de Vinteum. */
    public static final double DUST_CHANCE = 0.25;
    /** E a chance de a comida sair dobrada por si. */
    public static final double FOOD_BONUS = 0.15;

    /** As nove casas: o que entra, o que sai, três focos, a sobra e três runas de tranca. */
    public static final int SIZE = 9;
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_FOCUS_FIRST = 2;
    public static final int SLOT_DUST = 5;
    public static final int SLOT_RUNE_FIRST = 6;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private short timeSpentCooking;
    private boolean cooking;

    public CalefactorBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.CALEFACTOR_ENTITY, onde, feitio, CAPACITY);
    }

    /** Quantos focos daquele feitio ele leva: o original conta das casas <b>2 a 8</b>. */
    private int foci(net.minecraft.world.item.Item qual) {
        int quantos = 0;
        for (int i = SLOT_FOCUS_FIRST; i < SIZE; i++) {
            if (this.items.get(i).is(qual)) quantos++;
        }
        return quantos;
    }

    /** O tempo de um cozimento, com os focos contados. */
    public short cookTime() {
        return (short) (BASE_COOK_TIME * Math.pow(CHARGE_TIME, this.foci(ArcanaItems.FOCI.get("focus_charge"))));
    }

    /** E o que ele gasta por batida. */
    public float powerPerTick() {
        return (float) (BASE_POWER_PER_TICK
                * Math.pow(CHARGE_COST, this.foci(ArcanaItems.FOCI.get("focus_charge")))
                * Math.pow(MANA_COST, this.foci(ArcanaItems.FOCI.get("focus_mana"))));
    }

    /** Se ele está a meio de um cozimento. */
    public boolean isSmelting() {
        return this.timeSpentCooking != 0;
    }

    /** O quanto o cozimento já andou, de zero a um. */
    public float cooked() {
        short total = this.cookTime();
        return total <= 0 ? 0.0f : Math.min(1.0f, this.timeSpentCooking / (float) total);
    }

    public ItemStack cooking() {
        return this.items.get(SLOT_INPUT);
    }

    /** O que sairia do que está lá dentro, ou nada. */
    private ItemStack result(ServerLevel level) {
        ItemStack entrada = this.items.get(SLOT_INPUT);
        if (entrada.isEmpty()) return ItemStack.EMPTY;
        var receita = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(entrada), level);
        return receita.map(qual -> qual.value().assemble(new SingleRecipeInput(entrada))).orElse(ItemStack.EMPTY);
    }

    private boolean canSmelt(ServerLevel level) {
        ItemStack sai = this.result(level);
        if (sai.isEmpty()) return false;
        ItemStack tem = this.items.get(SLOT_OUTPUT);
        if (tem.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(tem, sai)) return false;
        int junto = tem.getCount() + sai.getCount();
        return junto <= this.getMaxStackSize() && junto <= sai.getMaxStackSize();
    }

    /** Se as três fontes estão a dar, ao mesmo tempo, o que uma batida custa. */
    private boolean allThree(ServerLevel level) {
        float custo = this.powerPerTick();
        PowerNodes rede = PowerNodes.of(level);
        for (PowerType qual : PowerType.ALL) {
            if (!rede.checkPower(this.getBlockPos(), qual, custo)) return false;
        }
        return true;
    }

    private void smelt(ServerLevel level) {
        ItemStack sai = this.result(level).copy();
        if (sai.isEmpty()) return;
        ItemStack entrada = this.items.get(SLOT_INPUT);

        boolean dobra = (entrada.has(net.minecraft.core.component.DataComponents.FOOD)
                || entrada.getItem() instanceof BlockItem
                || ArcanaItems.MATERIALS.containsValue(entrada.getItem()))
                && this.allThree(level);
        if (dobra) sai.grow(1);
        // e comida ainda tem quinze por cento de sair dobrada por si
        if (!dobra && entrada.has(net.minecraft.core.component.DataComponents.FOOD)
                && level.getRandom().nextDouble() < FOOD_BONUS) {
            sai.grow(1);
        }

        ItemStack tem = this.items.get(SLOT_OUTPUT);
        if (tem.isEmpty()) this.items.set(SLOT_OUTPUT, sai);
        else if (ItemStack.isSameItemSameComponents(tem, sai)) {
            tem.setCount(Math.min(tem.getMaxStackSize(), tem.getCount() + sai.getCount()));
        }

        // o pó que o cozinhar deixa, uma vez em quatro
        if (level.getRandom().nextDouble() <= DUST_CHANCE) {
            ItemStack pó = this.items.get(SLOT_DUST);
            if (pó.isEmpty()) this.items.set(SLOT_DUST, new ItemStack(ArcanaItems.MATERIALS.get("vinteum_dust")));
            else if (pó.getCount() < pó.getMaxStackSize()) pó.grow(1);
        }

        entrada.shrink(1);
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        float custo = this.powerPerTick();
        PowerNodes rede = PowerNodes.of(level);
        boolean tem = rede.checkPower(this.getBlockPos(), custo);
        boolean pode = this.canSmelt(level);

        if (pode && this.isSmelting() && tem) {
            this.timeSpentCooking++;
            if (this.timeSpentCooking >= this.cookTime()) {
                this.smelt(level);
                this.timeSpentCooking = 0;
                this.sync(level, false);
            }
            // gasta dos três se os três derem; senão, do que tiver mais
            if (this.allThree(level)) {
                for (PowerType qual : PowerType.ALL) rede.consumePower(this.getBlockPos(), this, qual, custo);
            } else {
                PowerType maior = rede.getHighestPowerType(this.getBlockPos());
                if (maior != null) rede.consumePower(this.getBlockPos(), this, maior, custo);
            }
        } else if (!this.isSmelting() && pode && tem) {
            this.timeSpentCooking = 1;
            this.sync(level, true);
        } else if (!pode) {
            this.timeSpentCooking = 0;
        }
    }

    private void sync(ServerLevel level, boolean aCozinhar) {
        this.cooking = aCozinhar;
        this.setChanged();
        level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    /** Os dois números que a tela precisa: quanto já cozinhou e quanto é um cozimento. */
    private final net.minecraft.world.inventory.ContainerData dados = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int qual) {
            return qual == CalefactorMenu.DATA_COOK ? CalefactorBlockEntity.this.timeSpentCooking
                    : CalefactorBlockEntity.this.cookTime();
        }

        @Override
        public void set(int qual, int quanto) {
            if (qual == CalefactorMenu.DATA_COOK) CalefactorBlockEntity.this.timeSpentCooking = (short) quanto;
        }

        @Override
        public int getCount() {
            return CalefactorMenu.DATA_SIZE;
        }
    };

    public net.minecraft.world.inventory.ContainerData data() {
        return this.dados;
    }

    /**
     * O giro do cristal, que é do cliente.
     *
     * <p>Cada Calefator anda a um passo seu, sorteado quando ele nasce — <b>entre menos e mais quinze
     * milésimos</b> por quadro, de modo que metade deles gira ao contrário.
     */
    private float spin;
    private float passo;
    private boolean primeiraVolta = true;

    public void clientTick() {
        if (this.primeiraVolta) {
            this.passo = this.level.getRandom().nextFloat() * 0.03f - 0.015f;
            this.primeiraVolta = false;
        }
        this.spin += this.passo;
        if (this.spin > 359.0f) this.spin -= 360.0f;
        if (this.spin < 0.0f) this.spin += 360.0f;
    }

    public float spin() {
        return this.spin;
    }

    /** Se ele está a trabalhar: é o que faz as faíscas aparecerem. */
    public boolean busy() {
        return this.cooking;
    }

    // ---------------------------------------------------------------- o que ele é na rede

    @Override
    public int chargeRate() {
        return 1;
    }

    @Override
    public boolean canProvidePower(PowerType type) {
        return false;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    // ---------------------------------------------------------------- as nove casas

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

    /** Só a casa de entrada aceita o que vier de fora: é o {@code isItemValidForSlot} do original. */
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
        return Component.translatable("block.thaumcraft.calefactor");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new CalefactorMenu(id, mochila, this);
    }

    // ---------------------------------------------------------------- o que se guarda

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putShort("cooking", this.timeSpentCooking);
        ContainerHelper.saveAllItems(saída, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.timeSpentCooking = (short) entrada.getShortOr("cooking", (short) 0);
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
