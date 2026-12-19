package net.thaumcraft.arcana.altar;

import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Essences;
import net.thaumcraft.arcana.Spell;
import net.thaumcraft.arcana.SpellItem;
import net.thaumcraft.arcana.mob.ArcanaMobSounds;
import net.thaumcraft.arcana.power.PowerNodes;
import net.thaumcraft.arcana.power.PowerType;
import net.thaumcraft.arcana.power.PoweredBlockEntity;
import net.thaumcraft.arcana.utility.ArcaneLecternBlockEntity;
import net.thaumcraft.arcana.utility.CrystalPhylacteryItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * O <b>Altar de Criação</b>: a {@code TileEntityCraftingAltar}, onde a Receita de Feitiço vira feitiço.
 *
 * <p>O caminho é o do original:
 * <ol>
 *   <li>monta-se a figura em volta do altar e põe-se a Receita no púlpito;
 *   <li>joga-se uma <b>Runa em Branco</b> no poço, sozinha: o altar acorda;
 *   <li>joga-se o que o livro pede, <b>na ordem</b>. O púlpito mostra, flutuando, o próximo; o que não é o
 *       próximo fica no chão. Quando a vez é de Etherium, liga-se a alavanca: o altar puxa da rede o quanto a
 *       peça pede e desliga a alavanca sozinho;
 *   <li>jogado tudo, joga-se o <b>Pergaminho de Feitiço</b>: o feitiço sai embaixo do altar.
 * </ol>
 *
 * <p>O teto de peças é o da figura (o aumento mais o material). Um feitiço que passe dele faz o altar
 * <b>explodir</b>, como no original — o púlpito avisa antes, tingindo o livro de vermelho. Clicar no altar
 * desfaz o que estiver em andamento e devolve as coisas jogadas.
 *
 * <p><b>Desvios declarados</b>, todos consertos de defeitos do original:
 * <ul>
 *   <li>o Etherium sai do tipo que a peça pede, e não do último tipo que houver na reserva; e só sai o que ela
 *       pede: o resto da reserva fica;
 *   <li>a Filactéria jogada vale só para o feitiço em que foi jogada, e não para os seguintes do mesmo altar;
 *   <li>o feitiço em andamento sobrevive a salvar e carregar o mundo (o original o lia corrompido);
 *   <li>o Pergaminho só fecha o feitiço quando o guia acaba, e não pela metade;
 *   <li>um monte com mais do que a peça pede dá só uma coisa, e o resto fica no chão; a Runa em Branco e o
 *       Pergaminho também gastam só um.
 * </ul>
 */
public class CraftingAltarBlockEntity extends PoweredBlockEntity implements RenderDataBlockEntity {
    /** A reserva de cada tipo de Etherium: o {@code TileEntityAMPower(500)}. */
    public static final int CAPACITY = 500;
    /** O quanto pede de cada vez. */
    public static final int CHARGE_RATE = 250;
    /** O quanto tira por batida quando a alavanca está ligada. */
    public static final int DRAIN = 100;

    private boolean crafting;
    private CraftingAltarStructure.Match figura = CraftingAltarStructure.Match.NONE;
    /** O índice do material, que o cliente usa para vestir o altar com ele; -1 sem figura. */
    private int material = -1;
    private int checkCounter;
    private int ticks;

    /** O feitiço em andamento, preso ao primeiro reagente aceito. */
    private @Nullable Spell spell;
    /** Quantos passos do guia já foram. */
    private int progress;
    /** E quantas peças já fecharam. */
    private int parts;
    /** As coisas jogadas, para devolver se o altar for desfeito. */
    private final List<ItemStack> added = new ArrayList<>();
    /** O Etherium do passo em andamento. */
    private @Nullable PowerType powerType;
    private float consumed;
    /** O bicho da Filactéria jogada na Invocação, se houve. */
    private @Nullable Integer summon;

    public CraftingAltarBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.CRAFTING_ALTAR_ENTITY, onde, feitio, CAPACITY);
    }

    @Override
    public int chargeRate() {
        return CHARGE_RATE;
    }

    /** O altar não passa Etherium adiante: só bebe. */
    @Override
    public boolean canRelayPower(PowerType type) {
        return false;
    }

    public boolean crafting() {
        return this.crafting;
    }

    public CraftingAltarStructure.Match structure() {
        return this.figura;
    }

    public int progress() {
        return this.progress;
    }

    public int partsAdded() {
        return this.parts;
    }

    public List<ItemStack> added() {
        return List.copyOf(this.added);
    }

    // ------------------------------------------------------------------ a batida

    public void serverTick(ServerLevel level) {
        super.serverTick(level);
        this.ticks++;
        int espera = this.crafting ? 50 : 200;
        if (this.ticks == 1 || this.checkCounter++ >= espera) {
            this.checkCounter = 0;
            this.recheck(level);
        }
        this.checkStart(level);
        List<SpellRecipes.Step> guia = this.updateLectern(level);
        if (!this.crafting) return;
        if (this.checkEnd(level, guia)) return;
        this.updatePower(level, guia);
        if (this.parts > this.figura.maxParts() && this.ticks > 100) {
            // passou do teto: o altar explode, como no original
            this.setCrafting(level, false);
            level.explode(null, this.worldPosition.getX() + 0.5, this.worldPosition.getY() - 1.5,
                    this.worldPosition.getZ() + 0.5, 5.0f, Level.ExplosionInteraction.BLOCK);
            return;
        }
        this.acceptItems(level, guia);
    }

    /** Confere a figura agora; o altar faz isso de tempos em tempos sozinho. */
    public void recheck(Level level) {
        CraftingAltarStructure.Match antes = this.figura;
        this.figura = CraftingAltarStructure.check(level, this.worldPosition);
        if (!this.figura.valid() && this.crafting && level instanceof ServerLevel servidor) this.setCrafting(servidor, false);
        int qual = this.figura.material() == null ? -1 : CraftingAltarStructure.MATERIALS.indexOf(this.figura.material());
        if (qual != this.material || antes.valid() != this.figura.valid()) {
            this.material = qual;
            BlockState feitio = this.getBlockState();
            if (feitio.hasProperty(CraftingAltarBlock.FORMED) && feitio.getValue(CraftingAltarBlock.FORMED) != this.figura.valid()) {
                level.setBlock(this.worldPosition, feitio.setValue(CraftingAltarBlock.FORMED, this.figura.valid()), Block.UPDATE_ALL);
            }
            this.sync();
        }
    }

    /** A caixa do poço, onde se jogam as coisas: cinco por cinco, os três andares abaixo do altar. */
    public AABB pit() {
        BlockPos p = this.worldPosition;
        return new AABB(p.getX() - 2, p.getY() - 3, p.getZ() - 2, p.getX() + 3, p.getY(), p.getZ() + 3);
    }

    private List<ItemEntity> inThePit(Level level) {
        return level.getEntitiesOfClass(ItemEntity.class, this.pit(), ItemEntity::isAlive);
    }

    /** A Runa em Branco, sozinha no poço, acorda o altar. */
    private void checkStart(ServerLevel level) {
        if (!this.figura.valid() || this.crafting) return;
        List<ItemEntity> montes = this.inThePit(level);
        if (montes.size() != 1 || !montes.getFirst().getItem().is(ArcanaItems.RUNE_BLANK)) return;
        take(montes.getFirst());
        this.setCrafting(level, true);
    }

    private void setCrafting(ServerLevel level, boolean liga) {
        this.crafting = liga;
        if (liga) {
            this.spell = null;
            this.progress = 0;
            this.parts = 0;
            this.added.clear();
            this.powerType = null;
            this.consumed = 0.0f;
            this.summon = null;
            // a Aura do Outro Mundo mais perto, se houver, acorda junto
            OtherworldAuraBlockEntity.activateNear(level, this.worldPosition);
        } else {
            this.powerType = null;
            this.consumed = 0.0f;
        }
        this.setChanged();
        this.sync();
    }

    // ------------------------------------------------------------------ o livro

    /** O livro do púlpito, se for uma Receita. */
    public @Nullable Spell bookSpell(Level level) {
        if (this.figura.lectern() == null) return null;
        if (!(level.getBlockEntity(this.figura.lectern()) instanceof ArcaneLecternBlockEntity púlpito)) return null;
        return SpellRecipeBook.read(púlpito.book());
    }

    private @Nullable String bookName(Level level) {
        if (this.figura.lectern() == null) return null;
        if (!(level.getBlockEntity(this.figura.lectern()) instanceof ArcaneLecternBlockEntity púlpito)) return null;
        Component nome = púlpito.book().get(DataComponents.CUSTOM_NAME);
        if (nome == null || nome.getContents() instanceof TranslatableContents) return null;
        return nome.getString();
    }

    /** O guia em andamento: o do feitiço preso, ou o do livro enquanto nada foi aceito. */
    public @Nullable List<SpellRecipes.Step> guide(Level level) {
        Spell qual = this.spell != null ? this.spell : this.bookSpell(level);
        return qual == null ? null : SpellRecipes.guide(qual);
    }

    /** O que o altar espera agora: o reagente do passo, a alavanca no Etherium, o Pergaminho no fim. */
    public ItemStack nextPlanned(@Nullable List<SpellRecipes.Step> guia) {
        if (guia == null) return ItemStack.EMPTY;
        if (this.progress >= guia.size()) return new ItemStack(ArcanaItems.SPELL_PARCHMENT);
        return switch (guia.get(this.progress).reagent()) {
            case SpellRecipes.Thing coisa -> coisa.icon().get();
            case SpellRecipes.Power força -> new ItemStack(Items.LEVER);
        };
    }

    /**
     * O que o altar aceita agora, para quem busca por ele (o Cristal de Exportação de Feitiço): o reagente do
     * passo, o Pergaminho no fim, e nada na vez do Etherium ou com o altar dormindo.
     */
    public @Nullable java.util.function.Predicate<ItemStack> nextWanted(Level level) {
        if (!this.crafting) return null;
        List<SpellRecipes.Step> guia = this.guide(level);
        if (guia == null) return null;
        if (this.progress >= guia.size()) return pilha -> pilha.is(ArcanaItems.SPELL_PARCHMENT);
        return guia.get(this.progress).reagent() instanceof SpellRecipes.Thing coisa ? coisa.accepts() : null;
    }

    /** O {@code updateLecternInformation}: o que o púlpito mostra. */
    private @Nullable List<SpellRecipes.Step> updateLectern(ServerLevel level) {
        List<SpellRecipes.Step> guia = this.guide(level);
        if (this.figura.lectern() == null) return guia;
        if (!(level.getBlockEntity(this.figura.lectern()) instanceof ArcaneLecternBlockEntity púlpito)) return guia;
        Spell doLivro = SpellRecipeBook.read(púlpito.book());
        boolean demais = doLivro != null && countParts(doLivro) > this.figura.maxParts();
        boolean semLivro = this.crafting && this.spell == null && doLivro == null;
        púlpito.setAltarDisplay(this.crafting ? this.nextPlanned(guia) : ItemStack.EMPTY, semLivro, demais);
        return guia;
    }

    /** Quantas peças tem o feitiço: a Forma, as Essências e os Modificadores de cada etapa. */
    public static int countParts(Spell feitiço) {
        int quantas = 0;
        for (Spell.Stage etapa : feitiço.stages()) quantas += 1 + etapa.essences().size() + etapa.modifiers().size();
        return quantas;
    }

    // ------------------------------------------------------------------ os reagentes

    private void acceptItems(ServerLevel level, @Nullable List<SpellRecipes.Step> guia) {
        if (guia == null || this.progress >= guia.size()) return;
        SpellRecipes.Step passo = guia.get(this.progress);
        if (!(passo.reagent() instanceof SpellRecipes.Thing coisa)) return;
        for (ItemEntity monte : this.inThePit(level)) {
            if (!coisa.accepts().test(monte.getItem())) continue;
            if (this.spell == null) this.spell = this.bookSpell(level);
            ItemStack uma = take(monte);
            this.added.add(uma);
            // a Filactéria cheia da Invocação escolhe o bicho, como no original
            if (passo.part() == Essences.SUMMON && CrystalPhylacteryItem.isFull(uma)) {
                var bicho = CrystalPhylacteryItem.typeOf(uma);
                if (bicho != null) this.summon = CrystalPhylacteryItem.signal(bicho);
            }
            this.advance(passo);
            level.playSound(null, this.worldPosition, ArcanaMobSounds.ALTAR_COMPONENT_ADDED, SoundSource.BLOCKS,
                    1.0f, 0.4f + level.getRandom().nextFloat() * 0.6f);
            level.sendParticles(ParticleTypes.END_ROD, monte.getX(), monte.getY() + 0.3, monte.getZ(),
                    8, 0.2, 0.2, 0.2, 0.02);
            return;
        }
    }

    private void advance(SpellRecipes.Step passo) {
        this.progress++;
        if (passo.last()) this.parts++;
        this.setChanged();
    }

    /** Tira uma coisa do monte; o resto fica no chão. */
    private static ItemStack take(ItemEntity monte) {
        ItemStack pilha = monte.getItem();
        ItemStack uma = pilha.copyWithCount(1);
        if (pilha.getCount() <= 1) {
            monte.discard();
        } else {
            ItemStack sobra = pilha.copy();
            sobra.shrink(1);
            monte.setItem(sobra);
        }
        return uma;
    }

    // ------------------------------------------------------------------ o Etherium

    /** Se a alavanca do púlpito está ligada. */
    public boolean leverOn(Level level) {
        if (this.figura.lever() == null) return false;
        BlockState alavanca = level.getBlockState(this.figura.lever());
        return alavanca.hasProperty(LeverBlock.POWERED) && alavanca.getValue(LeverBlock.POWERED);
    }

    private void updatePower(ServerLevel level, @Nullable List<SpellRecipes.Step> guia) {
        if (guia == null || this.progress >= guia.size()
                || !(guia.get(this.progress).reagent() instanceof SpellRecipes.Power força)) {
            this.powerType = null;
            this.consumed = 0.0f;
            return;
        }
        SpellRecipes.Step passo = guia.get(this.progress);
        if (!this.leverOn(level)) {
            // desligar no meio perde o que já foi puxado, como no original
            this.powerType = null;
            this.consumed = 0.0f;
            return;
        }
        if (this.powerType == null) {
            float melhor = 0.0f;
            for (PowerType qual : PowerType.ALL) {
                if (força.accepts(qual) && this.power(qual) > melhor) {
                    melhor = this.power(qual);
                    this.powerType = qual;
                }
            }
            if (this.powerType == null) return;
        }
        float falta = força.amount() - this.consumed;
        float agora = Math.min(DRAIN, falta);
        if (this.power(this.powerType) >= agora) {
            this.consumed += PowerNodes.of(level).consumePower(this.worldPosition, this, this.powerType, agora);
        } else if (this.power(this.powerType) <= 0.0f) {
            this.powerType = null;
        }
        if (this.consumed >= força.amount()) {
            this.powerType = null;
            this.consumed = 0.0f;
            if (this.spell == null) this.spell = this.bookSpell(level);
            this.advance(passo);
            // o altar desliga a alavanca sozinho
            BlockState alavanca = level.getBlockState(this.figura.lever());
            if (alavanca.getBlock() instanceof LeverBlock dela && alavanca.getValue(LeverBlock.POWERED)) {
                dela.pull(alavanca, level, this.figura.lever(), null);
            }
            level.playSound(null, this.worldPosition, ArcanaMobSounds.ALTAR_COMPONENT_ADDED, SoundSource.BLOCKS, 1.0f, 0.7f);
        }
    }

    // ------------------------------------------------------------------ o fim

    /** O Pergaminho, depois de tudo jogado, fecha o feitiço. */
    private boolean checkEnd(ServerLevel level, @Nullable List<SpellRecipes.Step> guia) {
        if (!this.figura.valid() || guia == null || this.progress < guia.size() || this.spell == null) return false;
        for (ItemEntity monte : this.inThePit(level)) {
            if (!monte.getItem().is(ArcanaItems.SPELL_PARCHMENT)) continue;
            take(monte);
            ItemStack feitiço = SpellItem.write(new ItemStack(ArcanaItems.SPELL), this.finished());
            String nome = this.bookName(level);
            if (nome != null) feitiço.set(DataComponents.CUSTOM_NAME, Component.literal(nome));
            ItemEntity sai = new ItemEntity(level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() - 1.5,
                    this.worldPosition.getZ() + 0.5, feitiço, 0.0, 0.0, 0.0);
            level.addFreshEntity(sai);
            level.playSound(null, this.worldPosition, ArcanaMobSounds.ALTAR_CREATE_SPELL, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.sendParticles(ParticleTypes.ENCHANT, sai.getX(), sai.getY() + 0.5, sai.getZ(), 40, 0.5, 0.5, 0.5, 0.5);
            this.added.clear();
            this.setCrafting(level, false);
            return true;
        }
        return false;
    }

    /** O feitiço pronto: o do livro, com o bicho da Filactéria jogada na Invocação. */
    private Spell finished() {
        if (this.spell == null || this.summon == null) return this.spell == null ? Spell.EMPTY : this.spell;
        List<Spell.Stage> etapas = new ArrayList<>();
        for (Spell.Stage etapa : this.spell.stages()) {
            if (etapa.essences().contains(Essences.SUMMON)) {
                Map<String, Integer> dados = new HashMap<>(etapa.data());
                dados.put(Essences.SUMMON.name(), this.summon);
                etapa = new Spell.Stage(etapa.shape(), etapa.essences(), etapa.modifiers(), Map.copyOf(dados));
            }
            etapas.add(etapa);
        }
        return new Spell(List.copyOf(etapas));
    }

    /**
     * O {@code deactivate}: clicar no altar desfaz o que estiver em andamento e devolve o que foi jogado, embaixo
     * dele. O Etherium não volta. Vale também depois de a figura quebrar.
     */
    public void deactivate(ServerLevel level) {
        if (this.crafting) this.setCrafting(level, false);
        for (ItemStack coisa : this.added) {
            level.addFreshEntity(new ItemEntity(level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() - 1.5,
                    this.worldPosition.getZ() + 0.5, coisa.copy()));
        }
        this.added.clear();
        this.spell = null;
        this.progress = 0;
        this.parts = 0;
        this.setChanged();
    }

    // ------------------------------------------------------------------ guardar e mandar

    @Override
    protected void loadAdditional(ValueInput entrada) {
        super.loadAdditional(entrada);
        this.crafting = entrada.getBooleanOr("crafting", false);
        int antes = this.material;
        this.material = entrada.getIntOr("material", -1);
        // no cliente, o material novo pede o pedaço redesenhado: o estado do bloco pode ter chegado antes
        if (antes != this.material && this.level != null && this.level.isClientSide()) {
            net.thaumcraft.arcana.utility.EverstoneBlockEntity.redraw.accept(this.worldPosition);
        }
        this.progress = entrada.getIntOr("progress", 0);
        this.parts = entrada.getIntOr("parts", 0);
        this.spell = entrada.read("spell", Spell.CODEC).orElse(null);
        this.summon = entrada.read("summon", com.mojang.serialization.Codec.INT).orElse(null);
        this.added.clear();
        entrada.read("added", ItemStack.CODEC.listOf()).ifPresent(this.added::addAll);
    }

    @Override
    protected void saveAdditional(ValueOutput saída) {
        super.saveAdditional(saída);
        saída.putBoolean("crafting", this.crafting);
        saída.putInt("material", this.material);
        saída.putInt("progress", this.progress);
        saída.putInt("parts", this.parts);
        if (this.spell != null) saída.store("spell", Spell.CODEC, this.spell);
        if (this.summon != null) saída.store("summon", com.mojang.serialization.Codec.INT, this.summon);
        if (!this.added.isEmpty()) saída.store("added", ItemStack.CODEC.listOf(), List.copyOf(this.added));
    }

    private void sync() {
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registros) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("crafting", this.crafting);
        tag.putInt("material", this.material);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Do que o altar se veste: o bloco cheio do material da figura, ou nada sem figura. */
    @Override
    public Object getRenderData() {
        if (this.material < 0 || this.material >= CraftingAltarStructure.MATERIALS.size()) return Look.NONE;
        return new Look(CraftingAltarStructure.MATERIALS.get(this.material).solid().get().defaultBlockState());
    }

    /** O que o cliente desenha no lugar do altar, por baixo das runas. */
    public record Look(@Nullable BlockState material) {
        public static final Look NONE = new Look(null);
    }
}
