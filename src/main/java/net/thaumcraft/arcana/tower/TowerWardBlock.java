package net.thaumcraft.arcana.tower;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A <b>Barreira Mágica</b> da torre. Não se quebra com nada: só ataque de magia a enfraquece, e o Coração é quem conta. */
public class TowerWardBlock extends TransparentBlock {
    public TowerWardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        Towers.projectile(projectile, hit);
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (level instanceof ServerLevel) {
            player.sendOverlayMessage(Component.translatable("message.thaumcraft.tower.only_magic"));
        }
    }
}
