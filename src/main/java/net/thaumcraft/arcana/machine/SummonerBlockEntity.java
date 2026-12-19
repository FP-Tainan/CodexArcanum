package net.thaumcraft.arcana.machine;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Necromancy;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellCast;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.Summons;
import net.thaumcraft.arcana.keystone.KeystoneMenus;
import net.thaumcraft.arcana.keystone.Keystones;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * O <b>Invocador</b>: o {@code TileEntitySummoner}.
 *
 * <p>Com sinal de redstone e um feitiço na casa do meio, ele chama o bicho do feitiço (o da Filactéria, se a
 * Invocação a levou na Mesa; senão, o esqueleto) e o mantém de pé guardando o lugar. Chamar custa 2000 de
 * Etherium, e ele só chama com 500 de folga; manter custa 7,5 por batida. Sem sinal ou sem Etherium, o bicho se
 * desfaz; e quando o sinal cai com o bicho de pé, o Invocador ganha mil de Etherium Neutro, como no original.
 *
 * <p>Os focos de mana tiram vinte por cento de cada custo, e os de carga sobem a recarga em cinquenta. As três
 * runas de cima trancam a tela e a quebra, como nas outras Pedras-Chave.
 */
public class SummonerBlockEntity extends PoweredBlockEntity implements Container, MenuProvider {
    public static final int CAPACITY = 2500;
    public static final float SUMMON_COST = 2000.0f;
    public static final float MAINTAIN_COST = 7.5f;
    public static final float PADDING = 500.0f;
    public static final int COOLDOWN = 200;
    public static final float REFUND = 1000.0f;
    public static final int SPELL = 3;
    public static final int RUNE_FIRST = 4;
    public static final int SIZE = 7;

    /** O que a tela mostra: o custo de chamar, o de manter por segundo (em centésimos), o Etherium e se está pronto. A tela recebe cada número em dezesseis bits, e por isso só o de manter vai em centésimos. */
    public static final int DATA_SIZE = 4;

    /** A cor do cristal: vermelho (não pode), verde (pronto) e azul (com o bicho de pé). */
    public enum Look {
        IDLE, READY, SUMMONED
    }

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private @Nullable UUID summon;
    private int cooldown;
    private Look look = Look.IDLE;

    private final ContainerData dados = new ContainerData() {
        @Override
        public int get(int qual) {
            return switch (qual) {
                case 0 -> Math.round(SummonerBlockEntity.this.summonCost());
                case 1 -> Math.round(SummonerBlockEntity.this.maintainCost() * 20.0f * 100.0f);
                case 2 -> SummonerBlockEntity.this.level instanceof ServerLevel servidor
                        ? (int) PowerNodes.of(servidor).getHighestPower(SummonerBlockEntity.this.worldPosition) : 0;
                case 3 -> SummonerBlockEntity.this.canSummon() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int qual, int valor) {
        }

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public SummonerBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.SUMMONER_ENTITY, onde, feitio, CAPACITY);
    }

    public ContainerData data() {
        return this.dados;
    }

    public List<ItemStack> runes() {
        return this.items.subList(RUNE_FIRST, SIZE);
    }

    public Look look() {
        return this.look;
    }

    private int fociOf(String nome) {
        int conta = 0;
        for (int i = 0; i < 3; i++) if (this.items.get(i).is(ArcanaItems.FOCI.get(nome))) conta++;
        return conta;
    }

    public float summonCost() {
        return SUMMON_COST * (1.0f - 0.2f * this.fociOf("focus_mana"));
    }

    public float maintainCost() {
        return MAINTAIN_COST * (1.0f - 0.2f * this.fociOf("focus_mana"));
    }

    @Override
    public int chargeRate() {
        return 100 + 50 * this.fociOf("focus_charge");
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    /**
     * O {@code canSummon}: sem espera, e com o custo de chamar mais a folga guardados.
     *
     * <p>No original a conta usa sempre os 2000 inteiros, mesmo com focos de mana; aqui ela usa o custo que a
     * tela mostra.
     */
    public boolean canSummon() {
        return this.level instanceof ServerLevel servidor && this.cooldown == 0
                && PowerNodes.of(servidor).checkPower(this.worldPosition, this.summonCost() + PADDING);
    }

    public boolean hasSummon() {
        return this.summon != null;
    }

    /** Se aquele bicho é o guardião deste Invocador. */
    public boolean owns(Entity bicho) {
        return this.summon != null && this.summon.equals(bicho.getUUID());
    }

    private @Nullable Entity creature(ServerLevel level) {
        if (this.summon == null) return null;
        Entity bicho = level.getEntity(this.summon);
        return bicho != null && bicho.isAlive() ? bicho : null;
    }

    @Override
    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        if (this.cooldown > 0) this.cooldown--;
        Entity bicho = this.creature(level);
        if (bicho == null && this.summon != null && level.isLoaded(this.worldPosition)) {
            this.summon = null;
            this.setChanged();
        }
        PowerNodes rede = PowerNodes.of(level);
        boolean sinal = level.hasNeighborSignal(this.worldPosition);
        if (sinal && !this.items.get(SPELL).isEmpty()) {
            if (rede.checkPower(this.worldPosition, this.maintainCost())) {
                if (bicho == null && this.canSummon()) {
                    this.summonCreature(level);
                } else if (bicho != null) {
                    PowerType tipo = rede.getHighestPowerType(this.worldPosition);
                    if (tipo != null) rede.consumePower(this.worldPosition, this, tipo, this.maintainCost());
                }
            } else {
                this.unsummon(level);
            }
        } else if (bicho != null) {
            this.unsummon(level);
            rede.insertPower(this.worldPosition, this, PowerType.NEUTRAL, REFUND);
        }

        Look agora = this.summon != null ? Look.SUMMONED : this.canSummon() ? Look.READY : Look.IDLE;
        if (agora != this.look) {
            this.look = agora;
            this.sync();
        }
    }

    /** O bicho do feitiço: o da Filactéria, se a Invocação o escolheu; senão, o esqueleto do original. */
    public static EntityType<?> creatureOf(Spell feitiço) {
        for (Spell.Stage etapa : feitiço.stages()) {
            EntityType<?> tipo = CrystalPhylacteryItem.resolve(etapa.data().get("summon"));
            if (tipo != null) return tipo;
        }
        return EntityTypes.SKELETON;
    }

    private void summonCreature(ServerLevel level) {
        Spell feitiço = SpellItem.spellOf(this.items.get(SPELL));
        if (feitiço == null) feitiço = Spell.EMPTY;
        EntityType<?> tipo = creatureOf(feitiço);
        Entity criado = tipo.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (!(criado instanceof Mob bicho)) {
            if (criado != null) criado.discard();
            return;
        }
        BlockPos lugar = this.freeSpot(level);
        bicho.snapTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, level.getRandom().nextFloat() * 360.0f, 0.0f);
        bicho.finalizeSpawn(level, level.getCurrentDifficultyAt(lugar), EntitySpawnReason.MOB_SUMMONED, null);
        if (tipo == EntityTypes.SKELETON) Necromancy.veste(bicho, Necromancy.Qual.ESQUELETO, 0);
        Summons.guard(level, bicho, this.worldPosition);
        level.addFreshEntity(bicho);
        // o resto da etapa cai nele, como na Invocação; quem lança é um jogador de mentira, como o DummyEntityPlayer
        if (!feitiço.isEmpty()) SpellCast.onEntity(level, feitiço, FakePlayer.get(level), bicho);

        this.summon = bicho.getUUID();
        PowerNodes rede = PowerNodes.of(level);
        PowerType quem = rede.getHighestPowerType(this.worldPosition);
        if (quem != null) rede.consumePower(this.worldPosition, this, quem, this.summonCost());
        this.cooldown = COOLDOWN;
        this.setChanged();
    }

    /** Um lugar livre do lado do Invocador; sem nenhum, em cima dele. */
    private BlockPos freeSpot(ServerLevel level) {
        for (Direction lado : Direction.Plane.HORIZONTAL) {
            BlockPos ali = this.worldPosition.relative(lado);
            if (level.getBlockState(ali).getCollisionShape(level, ali).isEmpty()
                    && level.getBlockState(ali.above()).getCollisionShape(level, ali.above()).isEmpty()) return ali;
        }
        return this.worldPosition.above();
    }

    private void unsummon(ServerLevel level) {
        Entity bicho = this.creature(level);
        if (bicho != null) Summons.unsummon(level, bicho);
        if (this.summon != null) {
            this.summon = null;
            this.setChanged();
        }
    }

    private void sync() {
        this.setChanged();
        if (this.level != null) this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    // ------------------------------------------------------------------ o inventário

    /** As runas da tranca são fantasmas: funil nenhum as tira, senão viravam runas de verdade. */
    @Override
    public boolean canTakeItem(net.minecraft.world.Container destino, int qual, ItemStack pilha) {
        return qual < RUNE_FIRST;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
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

    /** O {@code isItemValidForSlot} do original diz não a tudo: só a tela põe coisas aqui. */
    @Override
    public boolean canPlaceItem(int qual, ItemStack pilha) {
        return false;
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
        return Component.translatable("container.thaumcraft.summoner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory mochila, Player quem) {
        return new KeystoneMenus.Summoner(id, mochila, this, this.dados);
    }

    /** Quebrado, devolve os focos e o feitiço, e desfaz o bicho; as runas são fantasmas. */
    @Override
    public void preRemoveSideEffects(BlockPos onde, BlockState feitio) {
        if (this.level == null) return;
        for (int i = 0; i <= SPELL; i++) Containers.dropItemStack(this.level, onde.getX(), onde.getY(), onde.getZ(), this.items.get(i));
        if (this.level instanceof ServerLevel servidor) this.unsummon(servidor);
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        ContainerHelper.saveAllItems(saída, this.items);
        if (this.summon != null) saída.store("summon", UUIDUtil.CODEC, this.summon);
        saída.putInt("cooldown", this.cooldown);
        saída.putInt("look", this.look.ordinal());
    }

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.items.clear();
        ContainerHelper.loadAllItems(entrada, this.items);
        this.summon = entrada.read("summon", UUIDUtil.CODEC).orElse(null);
        this.cooldown = entrada.getIntOr("cooldown", 0);
        int qual = entrada.getIntOr("look", 0);
        this.look = Look.values()[Math.clamp(qual, 0, Look.values().length - 1)];
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registros) {
        return this.saveWithoutMetadata(registros);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
