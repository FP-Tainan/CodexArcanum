package net.thaumcraft.arcana.client.flicker;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * O {@code ModelFlicker} do Ars Magica 2: corpo de três, cabeça de cinco por quatro, dois bracinhos, uma
 * perna só e dois chifres, numa folha de 64 por 32, desenhado pela metade, um palmo acima do chão.
 */
public class FlickerModel extends EntityModel<FlickerRenderer.State> {
    private final ModelPart all;

    public FlickerModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        // o glTranslatef(-0.05, 1.3, -0.05) do original, em dezesseis avos
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(),
                PartPose.offset(-0.8f, 20.8f, -0.8f));
        all.addOrReplaceChild("body", CubeListBuilder.create().mirror()
                .texOffs(0, 16).addBox(-1.5f, 0.0f, -1.5f, 3, 3, 3), PartPose.offset(1.5f, 0.0f, 1.5f));
        all.addOrReplaceChild("head", CubeListBuilder.create().mirror()
                .texOffs(0, 0).addBox(0.0f, 0.0f, 0.0f, 5, 4, 5), PartPose.offset(-1.0f, -4.0f, -1.0f));
        all.addOrReplaceChild("right_arm", CubeListBuilder.create().mirror()
                .texOffs(0, 10).addBox(-0.5f, 0.0f, -0.5f, 1, 4, 1),
                PartPose.offsetAndRotation(-0.5f, 0.0f, 1.5f, 0.0f, 0.0f, 0.2602503f));
        all.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror()
                .texOffs(5, 10).addBox(-0.5f, 0.0f, -0.5f, 1, 4, 1),
                PartPose.offsetAndRotation(3.5f, 0.0f, 1.5f, 0.0f, 0.0f, -0.2230717f));
        all.addOrReplaceChild("leg", CubeListBuilder.create().mirror()
                .texOffs(21, 0).addBox(-0.5f, 3.0f, -0.5f, 1, 2, 1), PartPose.offset(1.5f, 0.0f, 1.5f));
        all.addOrReplaceChild("left_horn", CubeListBuilder.create().mirror()
                .texOffs(10, 10).addBox(0.0f, 0.0f, 0.0f, 1, 2, 1), PartPose.offset(4.0f, -5.0f, 1.0f));
        all.addOrReplaceChild("right_horn", CubeListBuilder.create().mirror()
                .texOffs(10, 10).addBox(0.0f, 0.0f, 0.0f, 1, 2, 1), PartPose.offset(-2.0f, -5.0f, 1.0f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(FlickerRenderer.State state) {
        super.setupAnim(state);
        this.all.xRot = -state.xRot * Mth.DEG_TO_RAD;
        this.all.xScale = 0.5f;
        this.all.yScale = 0.5f;
        this.all.zScale = 0.5f;
    }
}
