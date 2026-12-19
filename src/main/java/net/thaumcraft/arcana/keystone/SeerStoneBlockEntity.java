package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.machine.FocusItem;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A <b>Pedra-Vidente</b>: o {@code TileEntitySeerStone}.
 *
 * <p>Com Etherium Claro, um foco de grau (que diz o raio: cinco, dez ou quinze) e um foco de mira (monstro,
 * criatura, item ou gente), olha a cada segundo o cubo em volta. Achando o que procura, abre o olho e dá
 * <b>sinal de redstone quinze</b>, forte, para todos os lados. Gasta 0,125 de Claro por batida, e o dobro
 * enquanto vê.
 *
 * <p>Com runas na fechadura, quem leva a pedra certa passa despercebido. Agachado e usando, a detecção se
 * inverte: ela passa a ver <b>só</b> quem leva a pedra.
 */
public class SeerStoneBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    public static final int CAPACITY = 100;
    public static final int CHARGE_RATE = 20;
    public static final int CHECK_INTERVAL = 20;

    /** As sequências do olho no {@code eye_bw.png}: a primeira é abrir; as outras, sorteadas pelo peso. */
    public static final int[][] ANIMATIONS = {{50, 59}, {20, 29}, {30, 39}, {40, 49}, {0, 14}, {60, 74}, {80, 94}};
    private static final int[] PESOS = {0, 60, 11, 11, 6, 6, 6};
    public static final int SPEED = 2;

    private final NonNullList<ItemStack> items = NonNullList.withSize(2 + Keystones.RUNES, ItemStack.EMPTY);
    private boolean seeing;
    private boolean inverted;
    private int próxima = CHECK_INTERVAL;

    // o olho, só no cliente
    private boolean viaAntes;
    private int sequência = 0;
    private int quadro = ANIMATIONS[0][0];
    private boolean voltando;
    private boolean pronta = true;
    private int passo;

    public SeerStoneBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.SEER_STONE_ENTITY, onde, feitio, CAPACITY);
    }

    public List<ItemStack> runes() {
        return this.items.subList(2, 2 + Keystones.RUNES);
    }

    public Direction facing() {
        return this.getBlockState().getValue(SeerStoneBlock.FACING);
    }

    public int radius() {
        int grau = KeystoneMenus.focusLevel(this.items.get(0));
        return grau < 0 ? 0 : (grau + 1) * 5;
    }

    /** Se ela vê agora: o {@code HasSight}. É o que dá o sinal. */
    public boolean seeing() {
        return this.seeing;
    }

    public boolean inverted() {
        return this.inverted;
    }

    public boolean invert() {
        this.inverted = !this.inverted;
        this.setChanged();
        return this.inverted;
    }

    @Override
    public PowerType[] validPowerTypes() {
        return new PowerType[]{PowerType.LIGHT};
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    /** O feixe chega na base, que fica do lado da face em que ela foi posta. */
    @Override
    public float particleOffset(int axis) {
        Direction lado = this.facing();
        int n = axis == 0 ? lado.getStepX() : axis == 1 ? lado.getStepY() : lado.getStepZ();
        return 0.5f - 0.35f * n;
    }

    /** O {@code isActive}: Claro bastante (dois enquanto vê, um sem ver) e um foco de grau. */
    public boolean isActive(ServerLevel level) {
        return this.radius() > 0 && PowerNodes.of(level).checkPower(this.getBlockPos(), PowerType.LIGHT, this.seeing ? 2.0f : 1.0f);
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        boolean ativa = this.isActive(level);
        if (ativa) {
            PowerNodes.of(level).consumePower(this.getBlockPos(), this, PowerType.LIGHT, this.seeing ? 0.25f : 0.125f);
        }
        if (--this.próxima <= 0 && ativa) {
            this.próxima = CHECK_INTERVAL;
            this.setSeeing(level, this.look(level));
        } else if (this.seeing && !ativa) {
            this.setSeeing(level, false);
        }
    }

    /** Se há alguém no cubo que ela deve ver. */
    public boolean look(ServerLevel level) {
        ItemStack mira = this.items.get(1);
        if (!(mira.getItem() instanceof FocusItem foco) || !foco.filters()) return false;
        int raio = this.radius();
        AABB cubo = new AABB(this.getBlockPos()).inflate(raio);
        long chave = Keystones.key(this.runes());
        List<Entity> achados = level.getEntities((Entity) null, cubo, e -> {
            if (!foco.matches(e)) return false;
            if (chave == 0L) return true;
            boolean temPedra = e instanceof Player gente && Keystones.keysOf(gente).contains(chave);
            return this.inverted == temPedra;
        });
        return !achados.isEmpty();
    }

    private void setSeeing(ServerLevel level, boolean vê) {
        if (this.seeing == vê) return;
        this.seeing = vê;
        this.setChanged();
        BlockState feitio = this.getBlockState();
        level.sendBlockUpdated(this.getBlockPos(), feitio, feitio, 3);
        level.updateNeighborsAt(this.getBlockPos(), feitio.getBlock());
        level.updateNeighborsAt(this.getBlockPos().relative(this.facing().getOpposite()), feitio.getBlock());
    }

    // ------------------------------------------------------------------ o olho

    /** O relógio do cliente: abre, pisca e olha em volta enquanto vê; fecha quando para de ver. */
    public void clientTick(net.minecraft.world.level.Level level) {
        if (this.seeing != this.viaAntes) {
            this.viaAntes = this.seeing;
            this.sequência = 0;
            this.voltando = !this.seeing;
            this.quadro = this.voltando ? ANIMATIONS[0][1] : ANIMATIONS[0][0];
            this.pronta = false;
            this.passo = 0;
        }
        if (!this.pronta) {
            if (++this.passo >= SPEED) {
                this.passo = 0;
                int[] s = ANIMATIONS[this.sequência];
                if (this.voltando) {
                    if (--this.quadro <= s[0]) this.pronta = true;
                } else if (++this.quadro >= s[1]) {
                    this.pronta = true;
                }
            }
        } else if (this.seeing) {
            int sorte = level.getRandom().nextInt(100);
            int qual = 1;
            for (int i = 0; i < PESOS.length; i++) {
                if (sorte < PESOS[i]) {
                    qual = i;
                    break;
                }
                sorte -= PESOS[i];
            }
            this.sequência = qual == 0 ? 1 : qual;
            this.quadro = ANIMATIONS[this.sequência][0];
            this.voltando = false;
            this.pronta = false;
            this.passo = 0;
        }
    }

    /** O quadro do olho a desenhar, ou −1 se o olho está fechado. */
    public int eyeFrame() {
        return this.seeing || !this.pronta ? this.quadro : -1;
    }

    // ------------------------------------------------------------------ o inventário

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
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return qual == 0 ? KeystoneMenus.isSpellFocus(pilha) : qual == 1 && KeystoneMenus.isFilterFocus(pilha);
    }

    @Override
    public boolean canTakeItem(Container para, int qual, ItemStack pilha) {
        return qual < 2;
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
        return Component.translatable("container.thaumcraft.seer_stone");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Seer(id, mochila, this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level == null) return;
        for (int i = 0; i < 2; i++) Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(), this.items.get(i));
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
        saída.putBoolean("seeing", this.seeing);
        saída.putBoolean("inverted", this.inverted);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
        this.seeing = entrada.getBooleanOr("seeing", false);
        this.inverted = entrada.getBooleanOr("inverted", false);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registos) {
        return this.saveWithoutMetadata(registos);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
