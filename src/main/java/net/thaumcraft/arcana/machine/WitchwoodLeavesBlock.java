package net.thaumcraft.arcana.machine;

import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.thaumcraft.registry.TCParticles;

import java.util.Optional;

/**
 * A <b>Folhagem de Madeira-de-Bruxa</b>: o {@code BlockWitchwoodLeaves} da 1.4.0.009.
 *
 * <p>Ela <b>não larga quase nada</b>: nem pau, nem maçã, e a muda só <b>uma vez em trezentas</b> — o
 * original esvazia o {@code getDrops} e põe a conta à mão, sem Fortuna que a melhore. Com tesoura ou Toque
 * Suave sai a própria folhagem. Está tudo na tabela de saque dela.
 *
 * <p>A cor é a da figura, sem a tinta do bioma: o original devolve branco nas três perguntas de cor. E,
 * <b>uma vez em trezentas</b> batidas de desenho, com ar por baixo, cai dela uma <b>folha</b> que desce
 * balançando — a partícula {@code leaf} do Ars Magica 2.
 */
public class WitchwoodLeavesBlock extends UntintedParticleLeavesBlock {
    /** Uma folha a cair em cada trezentas batidas de desenho. */
    public static final float LEAF_CHANCE = 1.0f / 300.0f;

    public WitchwoodLeavesBlock(Properties properties) {
        super(LEAF_CHANCE, TCParticles.WITCHWOOD_LEAF, Optional.empty(), properties);
    }
}
