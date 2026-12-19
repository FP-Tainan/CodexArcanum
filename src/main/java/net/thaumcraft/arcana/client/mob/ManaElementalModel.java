package net.thaumcraft.arcana.client.mob;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * O {@code ModelManaElemental}: um bípede desmontado — chapéu, ombros, um miolo, a bacia, dois punhos e dois pés,
 * cada pedaço solto no ar no lugar onde estaria o osso. Anda e mexe os braços como um bípede.
 */
public class ManaElementalModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart head, body, core, pelvis, rightArm, leftArm, rightLeg, leftLeg;

    public ManaElementalModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.core = root.getChild("core");
        this.pelvis = root.getChild("pelvis");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-4, -4, -4, 8, 4, 8), PartPose.offset(0, -9, 0));
        raiz.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 26).addBox(-6, -1, -2, 12, 2, 4), PartPose.offset(0, -7, 0));
        raiz.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 20).addBox(-1.5f, 3.5f, -1.5f, 3, 3, 3), PartPose.offset(0, -7, 0));
        raiz.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(0, 0).addBox(-5, 9, -2, 10, 2, 4), PartPose.offset(0, -7, 0));
        raiz.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(33, 16).addBox(-1.5f, 9, -1.5f, 3, 2, 3), PartPose.offset(-8, -7, 0));
        raiz.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(33, 22).addBox(-1.5f, 9, -1.5f, 3, 2, 3), PartPose.offset(8, -7, 0));
        // os pés trocados de nome no original: o "esquerdo" fica do lado de x negativo
        raiz.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(47, 22).addBox(-1.5f, 14, -1.5f, 3, 2, 3), PartPose.offset(-4, 7, 0));
        raiz.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(47, 16).addBox(-1.5f, 14, -1.5f, 3, 2, 3), PartPose.offset(4, 7, 0));
        return LayerDefinition.create(malha, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntityRenderState estado) {
        super.setupAnim(estado);
        this.head.xRot = estado.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = estado.yRot * Mth.DEG_TO_RAD;
        float passo = estado.walkAnimationPos, quanto = estado.walkAnimationSpeed;
        this.rightArm.xRot = Mth.cos(passo * 0.6662f + Mth.PI) * 2.0f * quanto * 0.5f;
        this.leftArm.xRot = Mth.cos(passo * 0.6662f) * 2.0f * quanto * 0.5f;
        this.rightLeg.xRot = Mth.cos(passo * 0.6662f) * 1.4f * quanto;
        this.leftLeg.xRot = Mth.cos(passo * 0.6662f + Mth.PI) * 1.4f * quanto;
        AnimationUtils.bobArms(this.rightArm, this.leftArm, estado.ageInTicks);
        this.core.xRot = this.body.xRot;
        this.core.yRot = this.body.yRot;
        this.pelvis.xRot = this.body.xRot;
        this.pelvis.yRot = this.body.yRot;
    }
}
