package net.thaumcraft.arcana.keystone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A <b>Barreira Astral</b>: o {@code TileEntityAstralBarrier}.
 *
 * <p>Com sinal de redstone e um foco de grau na casa de baixo, ninguém se teletransporta <b>para dentro</b> da
 * esfera dela: o raio é cinco blocos pelo Foco Menor, dez pelo comum e quinze pelo Maior. A pérola do Fim, o
 * fruto do coro, o enderman e os feitiços do Piscar e do Teletransporte esbarram nela. Quem leva a pedra com as
 * runas dela passa; barreira sem runa não deixa ninguém passar.
 *
 * <p>Gasta 0,35 por bloco de raio a cada batida, do Etherium mais farto, e só fica de pé enquanto houver isso
 * guardado. Com cinquenta de Etherium Escuro, quem esbarra ainda leva cinco de dano mágico.
 *
 * <p><b>Desvio declarado.</b> No original o dano era feito no cliente e não pegava; aqui pega. E a aura, que o
 * original desenhava só no cliente de quem a ligou, aqui é de partículas que todos veem.
 */
public class AstralBarrierBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    public static final int CAPACITY = 250;
    public static final int CHARGE_RATE = 50;
    public static final float COST_PER_BLOCK = 0.35f;
    public static final float DARK_COST = 50.0f;
    public static final float DARK_DAMAGE = 5.0f;

    /** As barreiras carregadas de cada mundo, para ninguém varrer quarenta blocos em roda a cada pulo. */
    private static final Map<ServerLevel, Set<BlockPos>> BARREIRAS = new WeakHashMap<>();

    private final NonNullList<ItemStack> items = NonNullList.withSize(1 + Keystones.RUNES, ItemStack.EMPTY);
    private boolean aura;
    private int relógio;

    public AstralBarrierBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.ASTRAL_BARRIER_ENTITY, onde, feitio, CAPACITY);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level instanceof ServerLevel servidor) {
            BARREIRAS.computeIfAbsent(servidor, m -> new LinkedHashSet<>()).add(this.getBlockPos().immutable());
        }
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel servidor) {
            Set<BlockPos> lista = BARREIRAS.get(servidor);
            if (lista != null) lista.remove(this.getBlockPos());
        }
        super.setRemoved();
    }

    public List<ItemStack> runes() {
        return this.items.subList(1, 1 + Keystones.RUNES);
    }

    /** O {@code getRadius}: (grau do foco + 1) × 5, ou zero sem foco. */
    public int radius() {
        int grau = KeystoneMenus.focusLevel(this.items.get(0));
        return grau < 0 ? 0 : (grau + 1) * 5;
    }

    /** O {@code IsActive}: redstone, raio, e Etherium para uma batida. */
    public boolean isActive() {
        if (!(this.level instanceof ServerLevel servidor)) return false;
        int raio = this.radius();
        return raio > 0 && servidor.hasNeighborSignal(this.getBlockPos())
                && PowerNodes.of(servidor).checkPower(this.getBlockPos(), COST_PER_BLOCK * raio);
    }

    public boolean toggleAura() {
        this.aura = !this.aura;
        this.setChanged();
        return this.aura;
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
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        if (!this.isActive()) return;
        PowerNodes rede = PowerNodes.of(level);
        PowerType tipo = rede.getHighestPowerType(this.getBlockPos());
        if (tipo != null) rede.consumePower(this.getBlockPos(), this, tipo, COST_PER_BLOCK * this.radius());
        this.relógio++;
        BlockPos p = this.getBlockPos();
        if (this.relógio % 15 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 0.3 + level.getRandom().nextDouble() * 0.5,
                    p.getZ() + 0.5, 1, 0.15, 0.1, 0.15, 0.0);
        }
        if (this.aura && this.relógio % 10 == 0) {
            int raio = this.radius();
            double giro = this.relógio * 0.03;
            for (int i = 0; i < 24; i++) {
                double a = giro + i * Math.PI * 2.0 / 24.0;
                level.sendParticles(ParticleTypes.PORTAL, p.getX() + 0.5 + Math.cos(a) * raio, p.getY() + 0.5,
                        p.getZ() + 0.5 + Math.sin(a) * raio, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    // ------------------------------------------------------------------ o bloqueio

    /**
     * A barreira que não deixa {@code quem} chegar em (x, y, z): o {@code GetBlockingAstralBarrier}. A conta da
     * distância é a do original, em blocos inteiros.
     */
    public static @Nullable AstralBarrierBlockEntity blocking(ServerLevel level, double x, double y, double z, LivingEntity quem) {
        Set<BlockPos> lista = BARREIRAS.get(level);
        if (lista == null || lista.isEmpty()) return null;
        BlockPos alvo = BlockPos.containing(x, y, z);
        List<Long> chaves = Keystones.keysOf(quem);
        for (BlockPos onde : List.copyOf(lista)) {
            if (!(level.getBlockEntity(onde) instanceof AstralBarrierBlockEntity barreira)) continue;
            long chave = Keystones.key(barreira.runes());
            if (chave != 0L && chaves.contains(chave)) continue;
            int raio = barreira.radius();
            if (raio <= 0 || onde.distSqr(alvo) >= raio * raio || !barreira.isActive()) continue;
            return barreira;
        }
        return null;
    }

    /**
     * O que a mixin e os feitiços perguntam: se {@code quem} não pode ir até lá. A Distorção Astral também
     * prende, como no evento do original. Se a barreira barrou, ela cobra o esbarrão.
     */
    public static boolean blocks(ServerLevel level, LivingEntity quem, double x, double y, double z) {
        if (ArcanaEffects.blocksTeleport(quem)) return true;
        AstralBarrierBlockEntity barreira = blocking(level, x, y, z, quem);
        if (barreira == null) return false;
        barreira.onEntityBlocked(level, quem);
        return true;
    }

    /** O {@code onEntityBlocked}: com cinquenta de Escuro, cinco de dano mágico. */
    public void onEntityBlocked(ServerLevel level, LivingEntity quem) {
        PowerNodes rede = PowerNodes.of(level);
        if (!rede.checkPower(this.getBlockPos(), PowerType.DARK, DARK_COST)) return;
        quem.hurtServer(level, level.damageSources().magic(), DARK_DAMAGE);
        rede.consumePower(this.getBlockPos(), this, PowerType.DARK, DARK_COST);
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
        return qual == 0 && KeystoneMenus.isSpellFocus(pilha);
    }

    @Override
    public boolean canTakeItem(Container para, int qual, ItemStack pilha) {
        return qual == 0;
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
        return Component.translatable("container.thaumcraft.astral_barrier");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Barrier(id, mochila, this);
    }

    /** Quebrada, devolve o foco; as runas são fantasmas. */
    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level != null) Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(), this.items.get(0));
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
        saída.putBoolean("aura", this.aura);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
        this.aura = entrada.getBooleanOr("aura", false);
    }
}
