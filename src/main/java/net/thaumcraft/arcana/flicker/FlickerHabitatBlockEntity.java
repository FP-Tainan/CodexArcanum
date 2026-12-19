package net.thaumcraft.arcana.flicker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * O <b>Habitat de Flicker</b>: o {@code TileEntityFlickerHabitat} com o {@code TileEntityFlickerControllerBase}.
 *
 * <p>Guarda uma coisa só. O habitat <b>principal</b> guarda um Foco de Flicker, que diz o que ele faz, e
 * trabalha com a pausa do foco; um sinal de redstone o põe para dormir. Um habitat encostado a um principal
 * vira <b>reforço</b> dele: guarda um Jarro de Flicker, e a afinidade desse Flicker muda o trabalho do
 * principal, a não ser que o reforço esteja recebendo redstone.
 *
 * <p>Recebe Etherium pela rede, quinhentos de capacidade, cem por pedido.
 */
public class FlickerHabitatBlockEntity extends PoweredBlockEntity {
    public static final int CAPACITY = 500;
    public static final int CHARGE_RATE = 100;
    /** As prioridades dos cristais de saída vão de 0 a 9; o final é sempre o último. */
    public static final int PRIORITY_FINAL = 11;

    private ItemStack item = ItemStack.EMPTY;
    private @Nullable Direction main;
    private final Map<String, int[]> data = new HashMap<>();
    private int tickCounter;
    private boolean lastOpWasPowered;
    private @Nullable FlickerOperator running;

    private final List<BlockPos> in = new ArrayList<>();
    private final Map<Integer, List<BlockPos>> out = new HashMap<>();
    private final Map<Integer, Integer> outPositions = new HashMap<>();
    int inPosition;

    // só no cliente: o giro e o balanço do cristal
    private float rotation;
    private float bob;
    private boolean bobUp = true;

    public FlickerHabitatBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.FLICKER_HABITAT_ENTITY, onde, feitio, CAPACITY);
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    // ------------------------------------------------------------------ o que ele guarda

    public ItemStack item() {
        return this.item;
    }

    public boolean isUpgrade() {
        return this.main != null;
    }

    public @Nullable Direction mainDirection() {
        return this.main;
    }

    public void setUpgrade(@Nullable Direction paraOPrincipal) {
        this.main = paraOPrincipal;
        this.sync();
    }

    /** A afinidade do Flicker no jarro, se houver. */
    public @Nullable Affinity flicker() {
        for (var par : ArcanaItems.FLICKER_JARS.entrySet()) if (this.item.is(par.getValue())) return par.getKey();
        return null;
    }

    /** O operador do foco que ele guarda, se for o principal e guardar um. */
    public @Nullable FlickerOperator operator() {
        if (this.isUpgrade()) return null;
        for (var par : ArcanaItems.FLICKER_FOCI.entrySet()) {
            if (this.item.is(par.getValue())) return FlickerOperators.byName(par.getKey());
        }
        return null;
    }

    /** Se ele aceita aquela coisa: o reforço só jarros cheios; o principal, jarros cheios ou focos. */
    public boolean accepts(ItemStack pilha) {
        if (ArcanaItems.FLICKER_JARS.containsValue(pilha.getItem())) return true;
        return !this.isUpgrade() && ArcanaItems.FLICKER_FOCI.containsValue(pilha.getItem());
    }

    public void setItem(ItemStack pilha) {
        this.item = pilha.copyWithCount(pilha.isEmpty() ? 0 : 1);
        this.tickCounter = 0;
        this.checkOperator();
        this.sync();
    }

    /** Trocou o foco: o que estava desfaz o que deixou no mundo. */
    private void checkOperator() {
        FlickerOperator agora = this.operator();
        if (agora != this.running) {
            if (this.running != null && this.level instanceof ServerLevel servidor) this.running.remove(servidor, this);
            this.running = agora;
            this.lastOpWasPowered = false;
        }
    }

    /** Quebrou: o foco desfaz o que deixou. No original as paredes e as luzes ficavam para sempre. */
    public void onBroken(ServerLevel level) {
        if (this.running != null) this.running.remove(level, this);
        this.running = null;
    }

    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        super.preRemoveSideEffects(onde, feitio);
        if (!(this.level instanceof ServerLevel servidor)) return;
        this.onBroken(servidor);
        if (!this.item.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(servidor, onde.getX() + 0.5, onde.getY() + 0.5,
                    onde.getZ() + 0.5, this.item.copy());
            this.item = ItemStack.EMPTY;
        }
    }

    // ------------------------------------------------------------------ a batida

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        if (this.isUpgrade()) return;
        this.checkOperator();
        FlickerOperator qual = this.running;
        if (qual == null) return;
        if (level.hasNeighborSignal(this.getBlockPos())) {
            this.tickCounter++;
            return;
        }
        PowerNodes rede = PowerNodes.of(level);
        boolean comEtherium = rede.checkPower(this.getBlockPos(), qual.powerPerOperation());
        List<Affinity> vizinhos = this.neighbors();
        if (this.tickCounter++ < qual.timeBetween(comEtherium, vizinhos)) return;
        this.tickCounter = 0;
        if (qual.requiresPower() && !comEtherium) {
            if (this.lastOpWasPowered) {
                qual.remove(level, this);
                this.lastOpWasPowered = false;
            }
            return;
        }
        boolean fez = qual.operate(level, this, comEtherium, vizinhos);
        if (fez || qual.requiresPower()) {
            PowerType maior = rede.getHighestPowerType(this.getBlockPos());
            if (maior != null) rede.consumePower(this.getBlockPos(), this, maior, qual.powerPerOperation());
        }
        this.lastOpWasPowered = true;
        this.setChanged();
    }

    /** As afinidades dos reforços encostados que não estão recebendo redstone. */
    public List<Affinity> neighbors() {
        List<Affinity> vizinhos = new ArrayList<>();
        if (this.level == null) return vizinhos;
        for (Direction lado : Direction.values()) {
            BlockPos onde = this.getBlockPos().relative(lado);
            if (this.level.getBlockEntity(onde) instanceof FlickerHabitatBlockEntity reforço && reforço.isUpgrade()
                    && reforço.flicker() != null && !this.level.hasNeighborSignal(onde)) {
                vizinhos.add(reforço.flicker());
            }
        }
        return vizinhos;
    }

    // ------------------------------------------------------------------ a memória dos operadores

    public int[] data(FlickerOperator qual) {
        return this.data.getOrDefault(qual.name(), new int[0]);
    }

    public void setData(FlickerOperator qual, int[] valor) {
        this.data.put(qual.name(), valor.clone());
        this.setChanged();
    }

    public void clearData(FlickerOperator qual) {
        this.data.remove(qual.name());
        this.setChanged();
    }

    // ------------------------------------------------------------------ os cristais

    public List<BlockPos> inMarkers() {
        return this.in;
    }

    public List<BlockPos> outMarkers(int prioridade) {
        return this.out.getOrDefault(prioridade, List.of());
    }

    public int outPosition(int prioridade) {
        return this.outPositions.getOrDefault(prioridade, 0);
    }

    public void setOutPosition(int prioridade, int onde) {
        this.outPositions.put(prioridade, onde);
    }

    public void linkMarker(BlockPos onde, CrystalMarkerType tipo, int prioridade) {
        BlockPos fixo = onde.immutable();
        if (tipo.input && !this.in.contains(fixo)) this.in.add(fixo);
        if (tipo.output) {
            List<BlockPos> lista = this.out.computeIfAbsent(prioridade, k -> new ArrayList<>());
            if (!lista.contains(fixo)) lista.add(fixo);
        }
        this.setChanged();
    }

    public void unlinkMarker(BlockPos onde) {
        this.in.remove(onde);
        for (List<BlockPos> lista : this.out.values()) lista.remove(onde);
        this.setChanged();
    }

    public void moveMarker(BlockPos onde, int era, int agora) {
        List<BlockPos> velha = this.out.get(era);
        if (velha == null || !velha.remove(onde)) return;
        this.out.computeIfAbsent(agora, k -> new ArrayList<>()).add(onde.immutable());
        this.setChanged();
    }

    // ------------------------------------------------------------------ o cliente

    public void clientTick() {
        if (this.item.isEmpty()) return;
        this.rotation = (this.rotation + 1.0f) % 360.0f;
        if (this.bobUp) {
            this.bob += 0.001f;
            if (this.bob >= 0.1f) this.bobUp = false;
        } else {
            this.bob -= 0.001f;
            if (this.bob <= -0.04f) this.bobUp = true;
        }
    }

    public float rotation() {
        return this.rotation;
    }

    public float bob() {
        return this.bob;
    }

    /** A cor do cristal: a do Flicker no jarro, ou as do foco, passando de uma para a outra. */
    public int crystalColor(long tempo) {
        Affinity flicker = this.flicker();
        if (flicker != null) return flicker.color;
        FlickerOperator qual = this.operator();
        if (qual == null) {
            for (var par : ArcanaItems.FLICKER_FOCI.entrySet()) {
                if (this.item.is(par.getValue())) qual = FlickerOperators.byName(par.getKey());
            }
        }
        if (qual == null) return 0xFFFFFF;
        List<Affinity> cores = new ArrayList<>(qual.affinities());
        cores.sort(null);
        if (cores.size() == 1) return cores.getFirst().color;
        long volta = tempo / 30;
        float passo = Math.min((tempo % 30) / 20.0f, 1.0f);
        int de = cores.get((int) (volta % cores.size())).color;
        int para = cores.get((int) ((volta + 1) % cores.size())).color;
        return mistura(de, para, passo);
    }

    private static int mistura(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
        int g = (int) (((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
        int bl = (int) ((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    // ------------------------------------------------------------------ guardar

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        if (!this.item.isEmpty()) saída.store("item", ItemStack.CODEC, this.item);
        if (this.main != null) saída.putInt("main", this.main.get3DDataValue());
        saída.putInt("tick", this.tickCounter);
        saída.putBoolean("last_powered", this.lastOpWasPowered);
        ValueOutput.ValueOutputList memórias = saída.childrenList("data");
        for (var par : this.data.entrySet()) {
            ValueOutput uma = memórias.addChild();
            uma.putString("op", par.getKey());
            uma.putIntArray("value", par.getValue());
        }
        saída.store("in", BlockPos.CODEC.listOf(), List.copyOf(this.in));
        ValueOutput.ValueOutputList saídas = saída.childrenList("out");
        for (var par : this.out.entrySet()) {
            ValueOutput uma = saídas.addChild();
            uma.putInt("priority", par.getKey());
            uma.store("markers", BlockPos.CODEC.listOf(), List.copyOf(par.getValue()));
        }
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.item = entrada.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        int lado = entrada.getIntOr("main", -1);
        this.main = lado < 0 ? null : Direction.from3DDataValue(lado);
        this.tickCounter = entrada.getIntOr("tick", 0);
        this.lastOpWasPowered = entrada.getBooleanOr("last_powered", false);
        this.data.clear();
        for (ValueInput uma : entrada.childrenListOrEmpty("data")) {
            this.data.put(uma.getStringOr("op", ""), uma.getIntArray("value").orElse(new int[0]));
        }
        this.in.clear();
        this.in.addAll(entrada.read("in", BlockPos.CODEC.listOf()).orElse(List.of()));
        this.out.clear();
        for (ValueInput uma : entrada.childrenListOrEmpty("out")) {
            List<BlockPos> lista = new ArrayList<>(uma.read("markers", BlockPos.CODEC.listOf()).orElse(List.of()));
            this.out.put(uma.getIntOr("priority", 0), lista);
        }
        this.running = this.operator();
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
