package net.thaumcraft.arcana.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thaumcraft.arcana.armor.Imbuements;
import org.jetbrains.annotations.Nullable;

/**
 * O <b>Elo Partido</b>: o {@code BlockBrokenPowerLink} da 1.4.0.009.
 *
 * <p>Quando a rede confere um caminho e encontra um buraco onde devia estar um nó, ela <b>marca o
 * lugar</b>. Este bloco é essa marca: não se toca, não tem forma para o corpo, e quem puser outra coisa por
 * cima dele apaga-o sem dar por isso.
 *
 * <p>Serve a uma coisa só, e é uma coisa boa: ter onde olhar quando a máquina deixou de receber e
 * ninguém sabe porquê. A rede do Ars Magica 2 salta de nó em nó por caminhos que ninguém vê, e tirar um
 * conduto do meio de um corredor parte tudo o que passava por lá sem fazer barulho nenhum.
 *
 * <p><b>Quem o vê</b> são os <b>Óculos Magitécnicos</b> (ou um elmo com eles embutidos), e só eles, como no
 * original: com eles na cabeça o elo aparece, com a textura do {@code BrokenNodeBlock}, e dá para mirar nele;
 * sem eles é invisível e o olhar passa através.
 */
public class BrokenPowerLinkBlock extends BaseEntityBlock {
    public BrokenPowerLinkBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos onde, BlockState feitio) {
        return new BrokenPowerLinkBlockEntity(onde, feitio);
    }

    @Override
    protected RenderShape getRenderShape(BlockState feitio) {
        return RenderShape.INVISIBLE;
    }

    /** Se quem olha enxerga a energia: é o {@code getSelectedBoundingBox} do original. */
    public static boolean seenBy(CollisionContext quem) {
        return quem instanceof EntityCollisionContext dele && dele.getEntity() instanceof Player gente
                && Imbuements.seesPower(gente);
    }

    @Override
    protected VoxelShape getShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext quem) {
        return seenBy(quem) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState feitio, BlockGetter nível, BlockPos onde, CollisionContext quem) {
        return Shapes.empty();
    }

    /** Pôr qualquer coisa por cima apaga a marca: é assim que se conserta uma rede. */
    @Override
    protected boolean canBeReplaced(BlockState feitio, net.minecraft.world.item.context.BlockPlaceContext contexto) {
        return true;
    }
}
