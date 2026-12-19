package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaComponents;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A <b>Vela de Proteção</b>: o {@code ItemCandle} da 1.4.0.009.
 *
 * <p>Ela tem dois serviços. O primeiro é ir para o chão, nos cantos das figuras de <b>corrupção</b> e de
 * <b>purificação</b> dos Rituais. O segundo é <b>procurar um bloco</b>: agachado, você toca um bloco com ela,
 * e ela <b>leva o bloco</b> — ele some do mundo, sem cair nada — e passa a procurar outros iguais.
 * A chama diz o que ela achou:
 * <ul>
 *   <li><b>verde</b>: nada a dez blocos, num andar acima e num abaixo;</li>
 *   <li><b>azul</b>: tem, mas longe — entre seis e dez blocos;</li>
 *   <li><b>vermelha</b>: tem, a cinco blocos ou menos.</li>
 * </ul>
 *
 * <p>Ela procura a cada <b>quarenta batidas</b>, só enquanto está na mão, e <b>gasta enquanto se segura</b>:
 * dezoito mil batidas, um quarto de hora, e ela acaba. Na mão ela também <b>ilumina</b> por onde se anda — a
 * luz andante do original, que lá se podia desligar nas opções e vinha ligada.
 *
 * <p>Uma vela sintonizada não vai mais para o chão; só a nova.
 */
public class WardingCandleItem extends Item {
    /** Quanto ela dura na mão: dezoito mil batidas. */
    public static final int DURATION = 18000;
    /** Até onde ela procura, de cada lado. */
    public static final int FAR = 10;
    /** Até onde a chama fica vermelha. */
    public static final int NEAR = 5;
    /** De quantas em quantas batidas ela procura. */
    public static final int EVERY = 40;

    /** As cores da chama do original. */
    public static final int GREEN = 0x00FF00;
    public static final int BLUE = 0x0080FF;
    public static final int RED = 0xFF0000;
    /** A chama preta: com a imbuição de achar minério no elmo, o bloco está a dois passos. */
    public static final int BLACK = 0x000000;
    /** Até onde a chama fica preta. */
    public static final int PINPOINT = 2;

    public WardingCandleItem(Properties properties) {
        super(properties);
    }

    /** O bloco que esta vela procura, ou {@code null} se ela ainda não foi sintonizada. */
    public static @Nullable Block searching(ItemStack vela) {
        return vela.get(ArcanaComponents.CANDLE_SEARCH);
    }

    /** A cor da chama, ou {@code -1} se ela ainda não tem uma. */
    public static int flame(ItemStack vela) {
        CustomModelData cor = vela.get(DataComponents.CUSTOM_MODEL_DATA);
        return cor == null || cor.colors().isEmpty() ? -1 : cor.colors().getFirst();
    }

    /** Sintoniza a vela neste bloco. A chama começa verde, como no original. */
    public static void tune(ItemStack vela, Block bloco) {
        vela.set(ArcanaComponents.CANDLE_SEARCH, bloco);
        setFlame(vela, GREEN);
    }

    private static void setFlame(ItemStack vela, int cor) {
        if (flame(vela) == cor) return;
        vela.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(cor)));
    }

    @Override
    public InteractionResult useOn(UseOnContext uso) {
        ItemStack vela = uso.getItemInHand();
        Level nível = uso.getLevel();
        Player gente = uso.getPlayer();
        BlockPos onde = uso.getClickedPos();

        // agachado, numa vela nova: sintoniza e leva o bloco
        if (searching(vela) == null && gente != null && gente.isShiftKeyDown()) {
            BlockState feitio = nível.getBlockState(onde);
            if (!feitio.isAir() && feitio.getDestroySpeed(nível, onde) > 0.0f && nível.getBlockEntity(onde) == null) {
                if (nível instanceof ServerLevel servidor) {
                    tune(vela, feitio.getBlock());
                    nível.removeBlock(onde, false);
                    servidor.sendParticles(new net.minecraft.core.particles.DustParticleOptions(BLUE, 1.0f),
                            onde.getX() + 0.5, onde.getY() + 0.5, onde.getZ() + 0.5, 12, 0.25, 0.25, 0.25, 0.0);
                }
                return InteractionResult.SUCCESS;
            }
        }

        if (searching(vela) != null) {
            if (gente != null && !nível.isClientSide()) {
                gente.sendSystemMessage(Component.translatable("tc.candle.cant_place"));
            }
            return InteractionResult.FAIL;
        }

        BlockPos casa = onde.relative(uso.getClickedFace());
        if (!nível.getBlockState(casa).canBeReplaced()) return InteractionResult.PASS;
        if (!nível.isClientSide()) {
            nível.setBlockAndUpdate(casa, ArcanaBlocks.WARDING_CANDLE.defaultBlockState());
            if (gente == null || !gente.hasInfiniteMaterials()) vela.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    /** Na mão: procura de quarenta em quarenta batidas, e gasta uma batida de vela por batida. */
    @Override
    public void inventoryTick(ItemStack vela, ServerLevel nível, Entity quem, @Nullable EquipmentSlot casa) {
        if (!(quem instanceof Player gente) || gente.getMainHandItem() != vela) return;

        Block procura = searching(vela);
        if (procura != null && gente.tickCount % EVERY == 0) {
            // o original arredonda a posição, e não a corta
            BlockPos meio = new BlockPos((int) Math.round(gente.getX()), (int) Math.round(gente.getY()),
                    (int) Math.round(gente.getZ()));
            search(nível, vela, meio, procura, net.thaumcraft.arcana.armor.Imbuements.has(
                    gente.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD),
                    net.thaumcraft.arcana.armor.Imbuement.PINPOINT_ORES));
        }

        if (gente.hasInfiniteMaterials()) return;
        int gasto = vela.getDamageValue() + 1;
        if (gasto >= vela.getMaxDamage()) vela.shrink(1);
        else vela.setDamageValue(gasto);
    }

    /**
     * A busca: vinte e um por vinte e um, num andar acima e num abaixo. Achando um a cinco blocos ou menos a
     * chama fica vermelha e a busca para; achando só longe, azul; não achando, verde.
     */
    public static void search(Level nível, ItemStack vela, BlockPos meio, Block procura) {
        search(nível, vela, meio, procura, false);
    }

    /**
     * A busca, com ou sem o elmo de achar minério. Com ele, um bloco a dois passos ou menos deixa a chama
     * <b>preta</b>.
     *
     * <p><b>Desvio declarado.</b> No original a chama preta não para a busca, e um bloco achado depois a
     * pinta de vermelho de novo; aqui a preta vem antes de tudo, porque é a notícia mais perto que há.
     */
    public static void search(Level nível, ItemStack vela, BlockPos meio, Block procura, boolean acha) {
        boolean achou = false;
        BlockPos.MutableBlockPos onde = new BlockPos.MutableBlockPos();
        if (acha) {
            for (int i = -PINPOINT; i <= PINPOINT; i++) {
                for (int j = -1; j <= 1; j++) {
                    for (int k = -PINPOINT; k <= PINPOINT; k++) {
                        if (!nível.getBlockState(onde.setWithOffset(meio, i, j, k)).is(procura)) continue;
                        setFlame(vela, BLACK);
                        return;
                    }
                }
            }
        }
        for (int i = -FAR; i <= FAR; i++) {
            for (int j = -1; j <= 1; j++) {
                for (int k = -FAR; k <= FAR; k++) {
                    onde.setWithOffset(meio, i, j, k);
                    if (!nível.getBlockState(onde).is(procura)) continue;
                    if (Math.abs(i) <= NEAR && Math.abs(k) <= NEAR) {
                        setFlame(vela, RED);
                        return;
                    }
                    setFlame(vela, BLUE);
                    achou = true;
                }
            }
        }
        if (!achou) setFlame(vela, GREEN);
    }

    /** O nome diz o que ela procura: "Vela de Proteção (Pedra)", ou "(Não sintonizada)". */
    @Override
    public Component getName(ItemStack vela) {
        Block procura = searching(vela);
        Component entre = procura != null ? procura.getName()
                : Component.translatable("tc.candle.unattuned");
        return Component.empty().append(super.getName(vela)).append(" (").append(entre).append(")");
    }
}
