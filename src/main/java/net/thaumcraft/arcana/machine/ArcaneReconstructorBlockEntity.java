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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.joml.Vector3f;

/**
 * O <b>Reconstrutor Arcano</b>: o {@code TileEntityArcaneReconstructor} da 1.4.0.009.
 *
 * <p>Ele conserta, e conserta <b>um ponto de dano de cada vez</b>: de vinte em vinte batidas, a
 * <b>250</b> de Etherium por ponto. É caro e é lento de propósito — uma picareta de diamante gasta vale
 * uns trezentos mil de Etherium, e é por isso que ter um Reconstrutor a trabalhar é ter uma rede inteira
 * a alimentá-lo.
 *
 * <p>Ele <b>puxa sozinho</b> do que lhe põem nas casas da esquerda e da direita: a peça gasta vai para o
 * meio, conserta-se, e quando fica inteira passa para uma casa de saída. Não conserta bloco e não
 * conserta o que não é consertável.
 *
 * <p>E os <b>Focos</b> mexem nos números: cada <b>Foco de Carga</b> tira <b>cinco batidas</b> do passo —
 * três deles levam-no a cinco —, e cada <b>Foco de Mana</b> corta o preço, mas <b>cada vez menos</b>: o
 * primeiro tira 100, o segundo 50, o terceiro 25. É a conta do original, e ela faz o terceiro foco valer
 * um quarto do primeiro.
 */
public class ArcaneReconstructorBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    /** Quanto ele guarda: <b>500</b>. */
    public static final int CAPACITY = 500;
    /** Quanto custa consertar um ponto de dano. */
    public static final float REPAIR_COST = 250.0f;
    /** O quanto o primeiro Foco de Mana desconta, e que se reduz a metade a cada foco. */
    public static final float MANA_DEDUCTION = 100.0f;
    /** De quantas em quantas batidas ele dá um ponto. */
    public static final int REPAIR_RATE = 20;
    /** E quanto cada Foco de Carga tira desse passo. */
    public static final int CHARGE_STEP = 5;
    /** Quantas batidas ele espera sem energia antes de se apagar. */
    public static final int DEACTIVATION_DELAY = 100;

    /** As dezenove casas: três focos, a peça em conserto, seis de entrada, seis de saída e três runas. */
    public static final int SIZE = 19;
    public static final int SLOT_FOCUS_FIRST = 0;
    public static final int SLOT_WORKING = 3;
    public static final int SLOT_IN_FIRST = 4;
    public static final int SLOT_OUT_FIRST = 10;
    public static final int SLOT_RUNE_FIRST = 16;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private boolean active;
    private int repairCounter;
    private int deactivationDelayTicks;

    // o desenho: os três anéis, o quanto eles já subiram e o rasto deles
    private float ringOffset;
    private float rotateOffset;
    private final Vector3f outer = new Vector3f();
    private final Vector3f middle = new Vector3f();
    private final Vector3f inner = new Vector3f();
    private Vector3f outerSpeed;
    private Vector3f middleSpeed;
    private Vector3f innerSpeed;

    public ArcaneReconstructorBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.ARCANE_RECONSTRUCTOR_ENTITY, onde, feitio, CAPACITY);
    }

    /** Quantos focos daquele tipo ele leva: o original conta das <b>três primeiras</b> casas. */
    private int foci(net.minecraft.world.item.Item qual) {
        int quantos = 0;
        for (int i = SLOT_FOCUS_FIRST; i < SLOT_WORKING; i++) {
            if (this.items.get(i).is(qual)) quantos++;
        }
        return quantos;
    }

    /** De quantas em quantas batidas ele dá um ponto de conserto. */
    public int repairRate() {
        int focos = this.foci(ArcanaItems.FOCI.get("focus_charge"));
        return Math.max(1, REPAIR_RATE - CHARGE_STEP * focos);
    }

    /** E quanto custa cada ponto. */
    public float repairCost() {
        int focos = this.foci(ArcanaItems.FOCI.get("focus_mana"));
        float preço = REPAIR_COST;
        float desconto = MANA_DEDUCTION;
        for (int i = 0; i < focos; i++) {
            preço -= desconto;
            desconto /= 2.0f;
        }
        return preço;
    }

    /** Se ele está aceso: é o que faz os anéis subirem e girarem. */
    public boolean active() {
        return this.active;
    }

    public ItemStack working() {
        return this.items.get(SLOT_WORKING);
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        PowerNodes rede = PowerNodes.of(level);
        float preço = this.repairCost();
        if (rede.checkPower(this.getBlockPos(), preço)) {
            if (this.repairCounter++ % this.repairRate() == 0 && !this.queue(level) && this.repair(level)) {
                PowerType maior = rede.getHighestPowerType(this.getBlockPos());
                if (maior != null) rede.consumePower(this.getBlockPos(), this, maior, preço);
            }
            this.deactivationDelayTicks = 0;
        } else if (this.active && this.deactivationDelayTicks++ > DEACTIVATION_DELAY) {
            this.deactivationDelayTicks = 0;
            this.active = false;
            this.sync(level);
        }
    }

    /**
     * O {@code queueRepairableItem}: põe no meio a próxima peça gasta das casas de entrada.
     *
     * <p>Devolve <b>se puxou alguma</b> — e, tendo puxado, o original salta o conserto desta batida.
     */
    private boolean queue(ServerLevel level) {
        if (!this.items.get(SLOT_WORKING).isEmpty()) {
            if (!this.active) {
                this.active = true;
                this.sync(level);
            }
            return false;
        }
        for (int i = SLOT_IN_FIRST; i < SLOT_OUT_FIRST; i++) {
            if (!consertável(this.items.get(i))) continue;
            this.items.set(SLOT_WORKING, this.items.get(i).copy());
            this.items.set(i, ItemStack.EMPTY);
            this.active = true;
            this.sync(level);
            return true;
        }
        this.active = false;
        return false;
    }

    /** Só o que se gasta e não é bloco: é o {@code itemStackIsValid} do original. */
    private static boolean consertável(ItemStack pilha) {
        return !pilha.isEmpty() && !(pilha.getItem() instanceof BlockItem) && pilha.isDamageableItem();
    }

    /** Um ponto de dano de cada vez; pronta a peça, ela passa para uma casa de saída. */
    private boolean repair(ServerLevel level) {
        ItemStack peça = this.items.get(SLOT_WORKING);
        if (peça.isEmpty()) return false;
        if (peça.isDamaged()) {
            peça.setDamageValue(peça.getDamageValue() - 1);
            return true;
        }
        for (int i = SLOT_OUT_FIRST; i < SLOT_RUNE_FIRST; i++) {
            if (!this.items.get(i).isEmpty()) continue;
            this.items.set(i, peça.copy());
            this.items.set(SLOT_WORKING, ItemStack.EMPTY);
            this.sync(level);
            return false;
        }
        return false;
    }

    private void sync(ServerLevel level) {
        this.setChanged();
        level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    // ---------------------------------------------------------------- os três anéis, no cliente

    /** O quanto os anéis já subiram: meio bloco, e param. */
    public float ringOffset() {
        return this.ringOffset;
    }

    /** O rasto deles, que cresce até dez enquanto ele trabalha. */
    public float rotateOffset() {
        return this.rotateOffset;
    }

    public boolean showItem() {
        return this.active && this.ringOffset >= 0.5f;
    }

    public boolean showTrail() {
        return this.ringOffset >= 0.5f && this.rotateOffset > 0.0f;
    }

    public Vector3f outer() {
        return this.outer;
    }

    public Vector3f middle() {
        return this.middle;
    }

    public Vector3f inner() {
        return this.inner;
    }

    public Vector3f outerSpeed() {
        return this.outerSpeed;
    }

    public Vector3f middleSpeed() {
        return this.middleSpeed;
    }

    public Vector3f innerSpeed() {
        return this.innerSpeed;
    }

    /** O {@code updateRotations}: cada anel gira nos três eixos a uma velocidade sua, sorteada. */
    public void clientTick() {
        if (this.outerSpeed == null) {
            var sorte = this.level.getRandom();
            this.outerSpeed = sorteio(sorte);
            this.middleSpeed = sorteio(sorte);
            this.innerSpeed = sorteio(sorte);
        }
        if (this.active) {
            if (this.ringOffset < 0.5f) {
                this.ringOffset += 0.015f;
            } else {
                this.ringOffset = 0.51f;
                this.outer.add(this.outerSpeed);
                this.middle.add(this.middleSpeed);
                this.inner.add(this.innerSpeed);
            }
            if (this.rotateOffset < 10.0f) this.rotateOffset += 0.0625f;
        } else {
            if (this.rotateOffset > 0.0f) this.rotateOffset -= 0.025f;
            if (this.ringOffset > 0.0f) this.ringOffset -= 0.015f;
        }
    }

    /** Uma velocidade sorteada entre menos dois e mais dois em cada eixo. */
    private static Vector3f sorteio(net.minecraft.util.RandomSource sorte) {
        return new Vector3f(sorte.nextFloat() * 4.0f - 2.0f,
                sorte.nextFloat() * 4.0f - 2.0f,
                sorte.nextFloat() * 4.0f - 2.0f);
    }

    // ---------------------------------------------------------------- o que ele é na rede

    @Override
    public int chargeRate() {
        return (int) REPAIR_COST;
    }

    @Override
    public boolean canProvidePower(PowerType type) {
        return false;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    // ---------------------------------------------------------------- as casas

    /** As runas da tranca são fantasmas: funil nenhum as tira, senão viravam runas de verdade. */
    @Override
    public boolean canTakeItem(net.minecraft.world.Container destino, int qual, ItemStack pilha) {
        return qual < SLOT_RUNE_FIRST;
    }

    /** E o funil não põe nada onde não deve. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return qual >= SLOT_IN_FIRST && qual < SLOT_OUT_FIRST;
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
    public void clearContent() {
        this.items.clear();
    }

    // ---------------------------------------------------------------- a tela

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumcraft.arcane_reconstructor");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new ArcaneReconstructorMenu(id, mochila, this);
    }

    // ---------------------------------------------------------------- o que se guarda

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putBoolean("active", this.active);
        ContainerHelper.saveAllItems(saída, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.active = entrada.getBooleanOr("active", false);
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
