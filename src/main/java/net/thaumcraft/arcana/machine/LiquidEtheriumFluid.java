package net.thaumcraft.arcana.machine;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.fluid.ThaumFluid;

/**
 * O <b>Etherium Líquido</b>: o {@code BlockLiquidEssence} e o {@code FluidEssence} da 1.4.0.009.
 *
 * <p>É o Etherium que a terra guarda em poças, e é dele que a muda de madeira-de-bruxa precisa para crescer.
 * Ele <b>acende</b> — luz nove — e é <b>espesso</b>: a viscosidade do original é três mil, o triplo da água,
 * e o fluido do Forge de 2014 andava uma vez a cada {@code viscosidade / 200} batidas. São <b>quinze</b>, em
 * vez das cinco da água, e é por isso que ele escorre devagar.
 *
 * <p>Não faz fonte nova, como nenhum fluido do Forge daquele tempo fazia. E quem entra nele <b>não nada</b>:
 * o material dele é um líquido próprio, e o jogo antigo só fazia nadar na água e na lava.
 */
public class LiquidEtheriumFluid extends ThaumFluid {
    /** De quantas em quantas batidas ele anda: a viscosidade de três mil dividida por duzentos. */
    public static final int TICK_DELAY = 15;
    /** A luz que ele dá: o {@code getLightValue} do original. */
    public static final int LIGHT = 9;

    public LiquidEtheriumFluid(Properties properties) {
        super(properties);
    }

    @Override
    protected Block block() {
        return ArcanaBlocks.LIQUID_ETHERIUM;
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 4;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return 1;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return TICK_DELAY;
    }
}
