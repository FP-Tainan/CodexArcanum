package net.thaumcraft.world;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseColumn;

/** No 26.4 a coluna do gerador não guarda mais os blocos: só se é cheia, ar ou líquido. */
public final class Colunas {
    private Colunas() {
    }

    /** A coluna a partir da lista de blocos de baixo para cima, começando em {@code minY}. */
    public static NoiseColumn de(int minY, BlockState[] blocos) {
        NoiseColumn coluna = new NoiseColumn(minY, blocos.length);
        for (int i = 0; i < blocos.length; i++) {
            BlockState bloco = blocos[i];
            if (bloco == null || bloco.isAir()) continue;
            if (bloco.getFluidState().isEmpty()) coluna.setSolid(minY + i);
            else coluna.setFluid(minY + i, bloco);
        }
        return coluna;
    }
}
