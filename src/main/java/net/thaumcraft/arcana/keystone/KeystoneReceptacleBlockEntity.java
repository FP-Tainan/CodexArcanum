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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * O <b>Receptáculo de Pedra-Chave</b>: o {@code TileEntityKeystoneRecepticle}, o portal do Ars Magica.
 *
 * <p>Fica no alto de um arco de tijolos de pedra, com três blocos de ar embaixo. Usado com Etherium dentro,
 * acende o portal com a chave da pedra que está na mão (ou sem chave, de mão vazia). Quem entra sozinho no vão
 * vai parar no <b>próximo receptáculo</b> do mundo cuja fechadura tem aquela chave — na ordem em que foram
 * postos, dando a volta. O preço é o quadrado da distância vezes 0,00175 do Etherium mais farto; se não houver
 * tanto, a viagem fica pelo caminho, na direção certa e só até onde o Etherium deu. O portal se apaga em seguida.
 *
 * <p>E há o segredo do original: de portal apagado, debaixo do céu aberto, quem passa correndo com a Pressa e a
 * Velocidade é puxado por um raio, sem chave nenhuma.
 *
 * <p>Os receptáculos mantêm o pedaço de mundo carregado, para o portal do outro lado existir quando se chega.
 */
public class KeystoneReceptacleBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    public static final int CAPACITY = 250000;
    public static final int CHARGE_RATE = 5;
    public static final float COST_FACTOR = 0.00175f;

    /** Os receptáculos de cada mundo, na ordem em que apareceram: o {@code KeystonePortalLocations}. */
    private static final Map<ServerLevel, List<BlockPos>> PORTAIS = new WeakHashMap<>();

    private final NonNullList<ItemStack> runas = NonNullList.withSize(Keystones.RUNES, ItemStack.EMPTY);
    private boolean active;
    private long key;
    private int checagem = 20;

    public KeystoneReceptacleBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.KEYSTONE_RECEPTACLE_ENTITY, onde, feitio, CAPACITY);
    }

    public static List<BlockPos> portals(ServerLevel level) {
        return PORTAIS.computeIfAbsent(level, m -> new ArrayList<>());
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level instanceof ServerLevel servidor) {
            List<BlockPos> lista = portals(servidor);
            if (!lista.contains(this.getBlockPos())) lista.add(this.getBlockPos().immutable());
        }
    }

    /** Posto: o pedaço fica carregado, e o mundo guarda isso entre uma sessão e outra. */
    public static void force(ServerLevel level, BlockPos onde) {
        ChunkPos pedaço = ChunkPos.containing(onde);
        level.setChunkForced(pedaço.x(), pedaço.z(), true);
    }

    /** Quebrado: sai da lista e solta o pedaço, se nenhum outro receptáculo morar nele. */
    public void forget(ServerLevel level) {
        List<BlockPos> lista = portals(level);
        lista.remove(this.getBlockPos());
        ChunkPos pedaço = ChunkPos.containing(this.getBlockPos());
        boolean outro = lista.stream().anyMatch(p -> ChunkPos.containing(p).equals(pedaço));
        if (!outro) level.setChunkForced(pedaço.x(), pedaço.z(), false);
    }

    public List<ItemStack> runes() {
        return this.runas;
    }

    public boolean isActive() {
        return this.active;
    }

    public long activeKey() {
        return this.key;
    }

    public Direction facing() {
        return this.getBlockState().getValue(KeystoneReceptacleBlock.FACING);
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    // ------------------------------------------------------------------ o arco

    /** Se o arco de tijolos está de pé: o {@code checkStructure}, olhando só o tipo de cada bloco. */
    public boolean checkStructure() {
        if (this.level == null) return false;
        Direction lado = this.facing().getClockWise();
        for (int s = -1; s <= 1; s += 2) {
            if (!(tijolo(1 * s, 0, lado) || degrau(1 * s, 0, lado))) return false;
            if (!degrau(1 * s, -1, lado)) return false;
            if (!(tijolo(2 * s, -1, lado) || degrau(2 * s, -1, lado))) return false;
            if (!tijolo(2 * s, -2, lado) || !tijolo(2 * s, -3, lado)) return false;
            if (!degrau(1 * s, -3, lado)) return false;
        }
        for (int l = -2; l <= 2; l++) if (!tijolo(l, -4, lado)) return false;
        return true;
    }

    private BlockState at(int lateral, int altura, Direction lado) {
        return this.level.getBlockState(this.getBlockPos().relative(lado, lateral).above(altura));
    }

    private boolean tijolo(int lateral, int altura, Direction lado) {
        return this.at(lateral, altura, lado).is(BlockTags.STONE_BRICKS);
    }

    private boolean degrau(int lateral, int altura, Direction lado) {
        BlockState b = this.at(lateral, altura, lado);
        return b.is(Blocks.STONE_BRICK_STAIRS) || b.is(Blocks.MOSSY_STONE_BRICK_STAIRS);
    }

    /** O {@code canActivate}: três de ar embaixo, o arco, algum Etherium, e o portal apagado. */
    public boolean canActivate() {
        if (this.level == null || this.active) return false;
        for (int i = 1; i <= 3; i++) if (!this.level.isEmptyBlock(this.getBlockPos().below(i))) return false;
        return this.checkStructure() && this.level instanceof ServerLevel servidor
                && PowerNodes.of(servidor).checkPower(this.getBlockPos());
    }

    public void setActive(long chave) {
        this.active = true;
        this.key = chave;
        this.sync();
    }

    public void deactivate() {
        this.active = false;
        this.sync();
    }

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // ------------------------------------------------------------------ o relógio

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        BlockPos p = this.getBlockPos();
        AABB vão = new AABB(p.getX() + 0.3, p.getY() - 3, p.getZ() + 0.3, p.getX() + 0.7, p.getY(), p.getZ() + 0.7);
        List<LivingEntity> dentro = level.getEntitiesOfClass(LivingEntity.class, vão);
        if (this.active) {
            if (--this.checagem <= 0) {
                this.checagem = 20;
                if (!this.checkStructure()) this.deactivate();
            }
            if (this.active && dentro.size() == 1) this.teleport(level, dentro.getFirst());
        } else if (dentro.size() == 1 && level.canSeeSky(p) && dentro.getFirst() instanceof Player quem
                && quem.hasEffect(ArcanaEffects.HASTE) && quem.hasEffect(MobEffects.SPEED) && quem.isSprinting()) {
            this.key = 0L;
            var raio = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (raio != null) {
                raio.snapTo(p.getX(), p.getY(), p.getZ());
                level.addFreshEntity(raio);
            }
            this.teleport(level, quem);
        }
    }

    /** O próximo receptáculo deste mundo com a chave dada, dando a volta na lista; ou este mesmo. */
    public static BlockPos next(ServerLevel level, BlockPos daqui, long chave) {
        List<BlockPos> lista = portals(level);
        int i = lista.indexOf(daqui);
        if (lista.isEmpty()) return daqui;
        for (int passo = 1; passo < lista.size(); passo++) {
            BlockPos outro = lista.get(Math.floorMod(i + passo, lista.size()));
            if (outro.equals(daqui)) continue;
            if (level.getBlockEntity(outro) instanceof KeystoneReceptacleBlockEntity lá && Keystones.key(lá.runes()) == chave) {
                return outro;
            }
        }
        return daqui;
    }

    /** O {@code doTeleport}. */
    public void teleport(ServerLevel level, LivingEntity quem) {
        this.deactivate();
        BlockPos daqui = this.getBlockPos();
        BlockPos destino = next(level, daqui, this.key);
        double distância = Math.sqrt(daqui.distSqr(destino));
        float preço = (float) (distância * distância * COST_FACTOR);
        PowerNodes rede = PowerNodes.of(level);
        float tem = rede.getHighestPower(daqui);
        Direction olhar = destino.equals(daqui) ? this.facing()
                : level.getBlockEntity(destino) instanceof KeystoneReceptacleBlockEntity lá ? lá.facing() : this.facing();
        Vec3 chegada = new Vec3(destino.getX() + 0.5, destino.getY() - quem.getBbHeight(), destino.getZ() + 0.5);
        if (tem < preço) {
            // o portal perigoso, que é o padrão do original: vai até onde o Etherium dá
            preço = tem;
            double alcance = Math.sqrt(tem / COST_FACTOR);
            double ângulo = Math.atan2(destino.getZ() - daqui.getZ(), destino.getX() - daqui.getX());
            double x = daqui.getX() + Math.cos(ângulo) * alcance;
            double z = daqui.getZ() + Math.sin(ângulo) * alcance;
            BlockPos.MutableBlockPos pé = BlockPos.containing(x, daqui.getY() - 3, z).mutable();
            while (pé.getY() < level.getMaxY() && !(level.isEmptyBlock(pé) && level.isEmptyBlock(pé.above()))) {
                pé.move(Direction.UP);
            }
            chegada = new Vec3(x + 0.5, pé.getY(), z + 0.5);
        }
        level.playSound(null, daqui, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
        quem.teleportTo(level, chegada.x, chegada.y, chegada.z, java.util.Set.of(), olhar.toYRot(), quem.getXRot(), false);
        quem.resetFallDistance();
        PowerType tipo = rede.getHighestPowerType(daqui);
        if (tipo != null && preço > 0.0f) rede.consumePower(daqui, this, tipo, preço);
        level.playSound(null, BlockPos.containing(chegada), SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    // ------------------------------------------------------------------ a fechadura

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
        return Keystones.RUNES;
    }

    @Override
    public boolean isEmpty() {
        return this.runas.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int qual) {
        return this.runas.get(qual);
    }

    @Override
    public ItemStack removeItem(int qual, int quantos) {
        ItemStack saiu = ContainerHelper.removeItem(this.runas, qual, quantos);
        this.setChanged();
        return saiu;
    }

    @Override
    public ItemStack removeItemNoUpdate(int qual) {
        return ContainerHelper.takeItem(this.runas, qual);
    }

    @Override
    public void setItem(int qual, ItemStack pilha) {
        this.runas.set(qual, pilha);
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
        this.runas.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.thaumcraft.keystone_lock");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Lock(id, mochila, this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level instanceof ServerLevel servidor) this.forget(servidor);
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.runas);
        saída.putBoolean("active", this.active);
        saída.putLong("key", this.key);
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.runas.clear();
        ContainerHelper.loadAllItems(entrada, this.runas);
        this.active = entrada.getBooleanOr("active", false);
        this.key = entrada.getLongOr("key", 0L);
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
