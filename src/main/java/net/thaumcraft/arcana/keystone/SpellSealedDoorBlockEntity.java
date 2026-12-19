package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.SpellPart;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A <b>Porta Selada por Feitiço</b>: o {@code TileEntitySpellSealedDoor}.
 *
 * <p>Três runas-fantasma, como as outras fechaduras, e uma casa para um feitiço. As essências do feitiço, de todas
 * as etapas e na ordem, são a senha: quem lança na porta as mesmas essências, na mesma ordem e sem pausa de mais
 * de {@value #WINDOW} batidas entre uma e outra, a abre por {@value #OPEN_TIME} batidas.
 *
 * <p><b>Desvio declarado.</b> No original a senha era montada, mas nada chamava o {@code addPartToCurrentKey}: o
 * feitiço lançado na porta não chegava a ela, e a porta nunca abria. Aqui o feitiço que cai na porta entrega as
 * essências da etapa dele.
 */
public class SpellSealedDoorBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int SPELL = 3;
    public static final int WINDOW = 10;
    public static final int OPEN_TIME = 40;

    private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
    private final List<String> applied = new ArrayList<>();
    private int now;
    private int lastApplied = -1;
    private int closeAt = -1;

    public SpellSealedDoorBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.SPELL_SEALED_DOOR_ENTITY, onde, feitio);
    }

    /** A fechadura da porta em {@code onde}, de cima ou de baixo. */
    public static @Nullable SpellSealedDoorBlockEntity at(BlockGetter level, BlockPos onde) {
        BlockState feitio = level.getBlockState(onde);
        if (!(feitio.getBlock() instanceof SpellSealedDoorBlock)) return null;
        BlockPos baixo = feitio.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? onde.below() : onde;
        return level.getBlockEntity(baixo) instanceof SpellSealedDoorBlockEntity porta ? porta : null;
    }

    public List<ItemStack> runes() {
        return this.items.subList(0, Keystones.RUNES);
    }

    /** O {@code analyzeSpellForKey}: as essências do feitiço guardado, de todas as etapas, na ordem. */
    public List<String> key() {
        List<String> senha = new ArrayList<>();
        Spell feitiço = SpellItem.spellOf(this.items.get(SPELL));
        for (Spell.Stage etapa : feitiço.stages()) {
            for (SpellPart.Essence essência : etapa.essences()) senha.add(essência.name());
        }
        return senha;
    }

    /** O {@code addPartToCurrentKey}: um feitiço caiu na porta com estas essências. */
    public void hear(List<SpellPart.Essence> essências) {
        for (SpellPart.Essence essência : essências) this.applied.add(essência.name());
        this.lastApplied = this.now;
    }

    public boolean isOpenBySpell() {
        return this.closeAt != -1;
    }

    public void serverTick(ServerLevel level) {
        this.now++;
        if (this.closeAt == -1 && this.lastApplied != -1) {
            if (this.now > this.lastApplied + WINDOW) {
                this.clearApplied();
                return;
            }
            List<String> senha = this.key();
            if (!senha.isEmpty() && senha.equals(this.applied)) {
                this.clearApplied();
                this.setOpen(level, true);
                this.closeAt = this.now + OPEN_TIME;
            }
        }
        if (this.closeAt != -1 && this.now > this.closeAt) {
            this.clearApplied();
            this.setOpen(level, false);
            this.closeAt = -1;
        }
    }

    private void clearApplied() {
        this.applied.clear();
        this.lastApplied = -1;
    }

    private void setOpen(ServerLevel level, boolean aberta) {
        BlockState feitio = level.getBlockState(this.worldPosition);
        if (feitio.getBlock() instanceof DoorBlock porta) porta.setOpen(null, level, feitio, this.worldPosition, aberta);
    }

    /** As runas da tranca são fantasmas: funil nenhum as tira, senão viravam runas de verdade. */
    @Override
    public boolean canTakeItem(net.minecraft.world.Container destino, int qual, ItemStack pilha) {
        return false;
    }

    /** E o funil não põe nada onde não deve. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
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
    public boolean stillValid(Player quem) {
        return Container.stillValidBlockEntity(this, quem);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.thaumcraft.spell_sealed_door");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Sealed(id, mochila, this);
    }

    /** As runas são fantasmas; o feitiço é de verdade e cai. */
    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level != null && !this.items.get(SPELL).isEmpty()) Block.popResource(this.level, onde, this.items.get(SPELL));
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
    }
}
