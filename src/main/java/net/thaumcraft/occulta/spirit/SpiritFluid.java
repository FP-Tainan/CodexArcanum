package net.thaumcraft.occulta.spirit;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.thaumcraft.fluid.ThaumFluid;
import net.thaumcraft.occulta.OccultaBlocks;

/**
 * Os dois líquidos do outro lado: o {@code BlockFlowingSpirit} do Witchery, que serve aos dois.
 *
 * <p>O <b>Espírito Fluente</b> é o que se tira de um cozimento fervido no Mundo dos Espíritos. O que ele toca ou
 * sara ou definha, conforme o que for: quem é gente comum sai dele <b>curado</b>; quem é morto-vivo, coisa do
 * inferno ou Pesadelo sai dele <b>fraco</b>. E ele desfaz o pesadelo: o Algodão Perturbado largado nele volta a
 * ser Algodão Sonhador.
 *
 * <p>As <b>Lágrimas Ocas</b> são o contrário dele, e saem da Destilaria. O que nelas sara é o morto e o
 * demônio; a gente comum é que definha. Elas servem para uma coisa só, e é a que faz delas o fim da linha: uma
 * poça de Lágrimas Ocas <b>endurece</b> quando lhe atiram um dos Cozimentos Sólidos.
 *
 * <p><b>Desvio declarado:</b> o original conta cinco níveis por bloco ({@code quantaPerBlock = 5}), que é coisa
 * do fluido do Forge de 2014. O fluido do jogo de hoje conta oito, como a água, e não se lhe pode mudar isso sem
 * reescrever o motor do líquido. Corre um pouco mais longe do que corria; nada mais muda.
 */
public abstract class SpiritFluid extends ThaumFluid {
    /** Nenhum dos dois faz fonte nova, e os dois demoram o que a água demora. */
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
        return 5;
    }

    protected SpiritFluid(Properties properties) {
        super(properties);
    }

    /** O Espírito Fluente. */
    public static class Spirit extends SpiritFluid {
        public Spirit(Properties properties) {
            super(properties);
        }

        @Override
        protected Block block() {
            return OccultaBlocks.FLOWING_SPIRIT;
        }
    }

    /** E as Lágrimas Ocas. */
    public static class Tears extends SpiritFluid {
        public Tears(Properties properties) {
            super(properties);
        }

        @Override
        protected Block block() {
            return OccultaBlocks.HOLLOW_TEARS;
        }
    }
}
