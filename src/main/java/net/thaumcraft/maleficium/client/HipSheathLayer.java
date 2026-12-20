package net.thaumcraft.maleficium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.client.render.FortressBladeRenderer;
import net.thaumcraft.maleficium.FortressBladeItem;

/**
 * A bainha na cintura: o {@code IRenderInventoryItem} do Tainted Magic 8.1.1, que desenha a saya de quem carrega uma
 * lâmina de fortaleza — e a lâmina dentro dela, quando ela não está na mão.
 *
 * <p>Como no original, isto só vale para quem joga: o cliente não conhece o inventário dos outros.
 */
public class HipSheathLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public HipSheathLayer(LivingEntityRenderer<?, AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        Player player = Minecraft.getInstance().player;
        if (player == null || player.getId() != state.id) return;
        // o original não desenha nada em quem está invisível
        if (player.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY)) return;
        ItemStack carried = ItemStack.EMPTY;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof FortressBladeItem) {
                carried = stack;
                break;
            }
        }
        if (carried.isEmpty()) return;
        boolean inHand = player.getMainHandItem() == carried || player.getOffhandItem() == carried;
        pose.pushPose();
        this.getParentModel().body.translateAndRotate(pose);
        // pendurada na cintura, do lado esquerdo: a boca da bainha no quadril, o punho para cima e para a frente, e a
        // ponta para baixo e para trás, um pouco para fora da perna. Antes ela ia presa pelo meio e do tamanho de quem
        // a carrega, e o punho chegava ao ombro do outro lado: parecia atravessada no corpo
        pose.translate(0.24f, 0.68f, -0.04f);
        pose.rotateDegrees(Axis.XP, 35.0f);
        pose.rotateDegrees(Axis.ZP, -8.0f);
        pose.rotateDegrees(Axis.YP, 180.0f);
        pose.scale(0.55f, 0.55f, 0.55f);
        // a guarda, onde a bainha começa, fica a meio bloco do meio do arquivo: é ela que vai no quadril
        pose.translate(0.0f, FortressBladeRenderer.SHEATH_MOUTH, 0.0f);
        FortressBladeRenderer.sheath(pose, collector, carried, light, inHand);
        pose.popPose();
    }
}
