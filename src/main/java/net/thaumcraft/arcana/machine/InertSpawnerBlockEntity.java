package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Gerador Inerte</b>: o {@code TileEntityInertSpawner}.
 *
 * <p>Com uma Filactéria cheia dentro e sem sinal de redstone, ele junta 6000 de Etherium Escuro, cem de cada vez,
 * e faz nascer um bicho daquela Filactéria do lado dele. A redstone o para. A Filactéria não se gasta.
 */
public class InertSpawnerBlockEntity extends PoweredBlockEntity implements WorldlyContainer, MenuProvider {
    public static final int CAPACITY = 500;
    public static final int CHARGE_RATE = 100;
    public static final float SUMMON_REQ = 6000.0f;
    private static final PowerType[] VALID = {PowerType.DARK};
    private static final int[] CASAS = {0};

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    private float powerConsumed;

    public InertSpawnerBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.INERT_SPAWNER_ENTITY, onde, feitio, CAPACITY);
    }

    public float powerConsumed() {
        return this.powerConsumed;
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    @Override
    public PowerType[] validPowerTypes() {
        return VALID;
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        ItemStack frasco = this.items.get(0);
        if (!CrystalPhylacteryItem.isFull(frasco) || level.hasNeighborSignal(this.worldPosition)) return;
        if (this.powerConsumed < SUMMON_REQ) {
            this.powerConsumed += PowerNodes.of(level).consumePower(this.worldPosition, this, PowerType.DARK,
                    Math.min(this.capacity, SUMMON_REQ - this.powerConsumed));
            this.setChanged();
            return;
        }
        this.powerConsumed = 0.0f;
        this.setChanged();
        EntityType<?> tipo = CrystalPhylacteryItem.typeOf(frasco);
        if (tipo == null) return;
        Entity criado = tipo.create(level, EntitySpawnReason.SPAWNER);
        if (criado == null) return;
        BlockPos lugar = this.spot(level);
        criado.snapTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, level.getRandom().nextFloat() * 360.0f, 0.0f);
        if (criado instanceof Mob bicho) bicho.finalizeSpawn(level, level.getCurrentDifficultyAt(lugar), EntitySpawnReason.SPAWNER, null);
        level.addFreshEntity(criado);
        level.levelEvent(2004, this.worldPosition, 0);
    }

    /** O {@code setEntityPosition}: a primeira face com ar, na ordem de sempre (baixo, cima, norte, sul, oeste, leste). */
    private BlockPos spot(ServerLevel level) {
        for (Direction lado : Direction.values()) {
            BlockPos ali = this.worldPosition.relative(lado);
            if (level.getBlockState(ali).isAir()) return ali;
        }
        return this.worldPosition;
    }

    // ------------------------------------------------------------------ o inventário

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.items.get(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int qual) {
        return this.items.get(qual);
    }

    @Override
    public ItemStack removeItem(int qual, int quantos) {
        ItemStack saiu = ContainerHelper.removeItem(this.items, qual, quantos);
        this.setChanged();
        return saiu;
    }

    @Override
    public ItemStack removeItemNoUpdate(int qual) {
        return ContainerHelper.takeItem(this.items, qual);
    }

    @Override
    public void setItem(int qual, ItemStack pilha) {
        this.items.set(qual, pilha);
        this.setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return pilha.getItem() instanceof CrystalPhylacteryItem;
    }

    @Override
    public int[] getSlotsForFace(Direction lado) {
        return CASAS;
    }

    /** O funil só põe uma Filactéria cheia, e só com a casa vazia. */
    @Override
    public boolean canPlaceItemThroughFace(int qual, ItemStack pilha, @Nullable Direction lado) {
        return this.items.get(0).isEmpty() && pilha.getCount() == 1 && CrystalPhylacteryItem.isFull(pilha);
    }

    @Override
    public boolean canTakeItemThroughFace(int qual, ItemStack pilha, Direction lado) {
        return true;
    }

    @Override
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.thaumcraft.inert_spawner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new InertSpawnerMenu(id, mochila, this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level != null) Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(), this.items.get(0));
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
        saída.putFloat("power_consumed", this.powerConsumed);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
        this.powerConsumed = entrada.getFloatOr("power_consumed", 0.0f);
    }
}
