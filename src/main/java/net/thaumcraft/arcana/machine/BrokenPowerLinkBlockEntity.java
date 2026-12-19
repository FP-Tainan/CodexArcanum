package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;

/**
 * O {@code TileEntityBrokenPowerLink}: não guarda nada (o texto de destaque do original nunca foi escrito por
 * ninguém) e existe só para o Elo Partido ter quem o desenhe para quem usa os Óculos Magitécnicos.
 */
public class BrokenPowerLinkBlockEntity extends BlockEntity {
    public BrokenPowerLinkBlockEntity(BlockPos onde, BlockState feitio) {
        super(ArcanaBlocks.BROKEN_POWER_LINK_ENTITY, onde, feitio);
    }
}
