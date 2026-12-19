package net.thaumcraft.arcana.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * A peça da <b>Aura do Outro Mundo</b>: a {@code TileEntityOtherworldAura}.
 *
 * <p>Quando um Altar de Criação a menos de dez blocos acorda, ele chama a primeira Aura que achar. Ela olha os
 * baús (e o que mais guardar coisas) a até seis blocos dela, e chama o <b>Ajudante das Sombras</b>, uma cópia
 * translúcida de quem a fez. A cada segundo ela vê o que o altar quer agora: se for um reagente, acha um baú que
 * o tenha e manda o Ajudante buscar; se for Etherium, manda ligar a alavanca; e no fim busca o Pergaminho.
 *
 * <p>Enquanto trabalha ela gasta <b>1,25 de Etherium por batida</b>, das trevas ou neutro. Sem ele, o Ajudante
 * some, e o que levava some com ele. Quando o altar dorme, ela também.
 *
 * <p><b>Desvios declarados</b>: o Ajudante que morre é chamado outra vez (no original a Aura parava até o altar
 * dormir); os baús são lidos pelo mesmo teste do altar, e não pela igualdade estrita do original, que nunca
 * achava o mapa vazio do Retorno; e o Ajudante tira do baú tudo o que entrega.
 */
public class OtherworldAuraBlockEntity extends PoweredBlockEntity {
    public static final int CAPACITY = 200;
    public static final int CHARGE_RATE = 100;
    public static final float COST = 1.25f;
    /** Quão longe ela procura os baús. */
    public static final int REACH = 6;
    /** E quão longe o altar a procura. */
    public static final int ALTAR_RANGE = 10;

    private static final PowerType[] TIPOS = {PowerType.DARK, PowerType.NEUTRAL};

    private String owner = "";
    /** Os baús em volta, achados quando ela acorda; {@code null} enquanto dorme. */
    private @Nullable List<BlockPos> inventories;
    private @Nullable BlockPos altar;
    private @Nullable UUID helper;
    private int delay;
    private boolean cantFind;

    public OtherworldAuraBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.OTHERWORLD_AURA_ENTITY, onde, feitio, CAPACITY);
    }

    @Override
    public PowerType[] validPowerTypes() {
        return TIPOS;
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    public String owner() {
        return this.owner;
    }

    public void setOwner(String nome) {
        this.owner = nome == null ? "" : nome;
        this.setChanged();
    }

    public boolean active() {
        return this.inventories != null;
    }

    /** Se ela procura e não acha o que o altar quer. */
    public boolean cantFindItem() {
        return this.cantFind;
    }

    public @Nullable ShadowHelperEntity helper(ServerLevel level) {
        if (this.helper == null) return null;
        return level.getEntity(this.helper) instanceof ShadowHelperEntity sombra && sombra.isAlive() ? sombra : null;
    }

    public List<BlockPos> inventories() {
        return this.inventories == null ? List.of() : List.copyOf(this.inventories);
    }

    // ------------------------------------------------------------------ acordar e dormir

    /** O altar acordou: chama a primeira Aura a até dez blocos dele. Só uma ajuda cada altar. */
    public static void activateNear(ServerLevel level, BlockPos altar) {
        for (BlockPos p : BlockPos.betweenClosed(altar.offset(-ALTAR_RANGE, -ALTAR_RANGE, -ALTAR_RANGE),
                altar.offset(ALTAR_RANGE, ALTAR_RANGE, ALTAR_RANGE))) {
            if (p.distSqr(altar) > ALTAR_RANGE * ALTAR_RANGE) continue;
            if (level.getBlockEntity(p) instanceof OtherworldAuraBlockEntity aura) {
                aura.setActive(level, altar.immutable());
                return;
            }
        }
    }

    public void setActive(ServerLevel level, BlockPos qual) {
        if (this.active()) return;
        this.refreshInventories(level);
        this.altar = qual;
        this.delay = 0;
    }

    public void deactivate(ServerLevel level) {
        this.inventories = null;
        this.altar = null;
        this.cantFind = false;
        ShadowHelperEntity sombra = this.helper(level);
        if (sombra != null) sombra.unSummon();
        this.helper = null;
    }

    /** O {@code refreshNearbyInventories}: tudo o que guarda coisas num cubo de seis para cada lado. */
    private void refreshInventories(ServerLevel level) {
        List<BlockPos> achados = new ArrayList<>();
        BlockPos aqui = this.worldPosition;
        for (BlockPos p : BlockPos.betweenClosed(aqui.offset(-REACH, -REACH, -REACH), aqui.offset(REACH, REACH, REACH))) {
            if (p.equals(aqui)) continue;
            if (level.getBlockEntity(p) instanceof Container) achados.add(p.immutable());
        }
        this.inventories = achados;
    }

    // ------------------------------------------------------------------ a batida

    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        if (this.inventories == null) return;
        if (this.altar == null || !(level.getBlockEntity(this.altar) instanceof CraftingAltarBlockEntity dele) || !dele.crafting()) {
            this.deactivate(level);
            return;
        }
        PowerNodes rede = PowerNodes.of(level);
        ShadowHelperEntity sombra = this.helper(level);
        if (!rede.checkPower(this.worldPosition, COST)) {
            // sem Etherium, o Ajudante some, e o que levava some com ele
            if (sombra != null) sombra.unSummon();
            this.helper = null;
            return;
        }
        if (this.delay-- <= 0) {
            if (sombra == null) sombra = this.spawnHelper(level, dele);
            if (sombra == null) return;
            List<SpellRecipes.Step> guia = dele.guide(level);
            if (guia == null) {
                this.deactivate(level);
                return;
            }
            if (dele.progress() < guia.size() && guia.get(dele.progress()).reagent() instanceof SpellRecipes.Power) {
                if (!sombra.hasTask() && dele.structure().lever() != null && !dele.leverOn(level)) {
                    sombra.setLeverTask(dele.structure().lever());
                }
                this.delay = 100;
            } else {
                Predicate<ItemStack> quer = dele.progress() < guia.size()
                        ? ((SpellRecipes.Thing) guia.get(dele.progress()).reagent()).accepts()
                        : pilha -> pilha.is(ArcanaItems.SPELL_PARCHMENT);
                Found achou = this.find(level, quer);
                if (achou == null) {
                    this.delay = 20;
                    this.cantFind = true;
                    return;
                }
                this.cantFind = false;
                if (!sombra.hasTask()) sombra.setFetchTask(achou.where(), achou.what());
                this.delay = 20;
            }
        }
        PowerType tipo = rede.getHighestPowerType(this.worldPosition);
        if (tipo != null) rede.consumePower(this.worldPosition, this, tipo, COST);
    }

    /** O que foi achado num baú: onde, e uma coisa igual à de lá. */
    public record Found(BlockPos where, ItemStack what) {
    }

    /** O {@code findInNearbyInventories}: o primeiro baú da lista que tenha o que se quer. */
    public @Nullable Found find(ServerLevel level, Predicate<ItemStack> quer) {
        if (this.inventories == null) return null;
        var it = this.inventories.iterator();
        while (it.hasNext()) {
            BlockPos p = it.next();
            if (!(level.getBlockEntity(p) instanceof Container baú)) {
                it.remove();
                continue;
            }
            for (int i = 0; i < baú.getContainerSize(); i++) {
                ItemStack pilha = baú.getItem(i);
                if (!pilha.isEmpty() && quer.test(pilha)) return new Found(p, pilha.copyWithCount(1));
            }
        }
        return null;
    }

    /** O {@code spawnHelper}: o Ajudante nasce em cima da Aura, com a cara de quem a fez. */
    private @Nullable ShadowHelperEntity spawnHelper(ServerLevel level, CraftingAltarBlockEntity dele) {
        ShadowHelperEntity sombra = ArcanaEntities.SHADOW_HELPER.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (sombra == null) return null;
        sombra.snapTo(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.0, this.worldPosition.getZ() + 0.5);
        sombra.setAltar(dele.getBlockPos());
        sombra.setOwner(this.owner);
        level.addFreshEntity(sombra);
        this.helper = sombra.getUUID();
        return sombra;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.owner = entrada.getStringOr("placedBy", "");
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        if (!this.owner.isEmpty()) saída.putString("placedBy", this.owner);
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel servidor && this.active()) this.deactivate(servidor);
        super.setRemoved();
    }
}
