package net.thaumcraft.arcana.client.boss;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.thaumcraft.arcana.boss.GuardianAction;

/**
 * O <b>Guardião do Fim</b> ({@code ModelEnderGuardian}): o esqueleto de costelas e espinha, com a cabeça, os braços
 * longos, a cauda e as duas asas de três peças. A pele tem partes meio transparentes, e o original o desenhava com
 * mistura de cores: aqui é a passada translúcida.
 *
 * <p>As asas batem no passo de cada ação, e o corpo sobe e desce junto, menos quando ele ruge ou se protege. As
 * animações são as do {@code Animator} do original, fase por fase.
 */
public class EnderGuardianModel extends EntityModel<GuardianRenderState> {
    private final Keyframes k = new Keyframes();
    private final ModelPart Body, Head, Collar, Tail, LeftArmUpper, LeftArmLower, RightArmUpper, RightArmLower;
    private final ModelPart LeftWingLower, LeftWingUpper, RightWingLower, RightWingUpper;

    public EnderGuardianModel(ModelPart raiz) {
        super(raiz, net.minecraft.client.renderer.rendertype.RenderTypes::entityTranslucent);
        this.Body = raiz.getChild("Body");
        this.Head = this.Body.getChild("Head");
        this.Collar = this.Body.getChild("Collar");
        this.Tail = this.Body.getChild("Tail");
        this.LeftArmUpper = this.Collar.getChild("LeftArmUpper");
        this.LeftArmLower = this.LeftArmUpper.getChild("LeftArmLower");
        this.RightArmUpper = this.Collar.getChild("RightArmUpper");
        this.RightArmLower = this.RightArmUpper.getChild("RightArmLower");
        this.LeftWingLower = this.Body.getChild("LeftWingLower");
        this.LeftWingUpper = this.LeftWingLower.getChild("LeftWingUpper");
        this.RightWingLower = this.Body.getChild("RightWingLower");
        this.RightWingUpper = this.RightWingLower.getChild("RightWingUpper");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition body = malha.getRoot().addOrReplaceChild("Body",
                CubeListBuilder.create().texOffs(0, 17).addBox(-2.0f, 0.0f, -2.0f, 4, 14, 4), PartPose.offset(0.0f, -18.0f, -2.0f));
        body.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, 0.0f, 0.0f, 8, 8, 8),
                PartPose.offset(-4.0f, -8.0f, -4.0f));
        PartDefinition collar = body.addOrReplaceChild("Collar", CubeListBuilder.create().texOffs(0, 36).addBox(0.0f, 0.0f, 0.0f, 12, 2, 2),
                PartPose.offset(-6.0f, 0.0f, -1.0f));
        PartDefinition leftArm = collar.addOrReplaceChild("LeftArmUpper", CubeListBuilder.create().texOffs(11, 65).addBox(0.0f, 0.0f, 0.0f, 2, 11, 3),
                PartPose.offset(12.0f, 0.0f, -0.5f));
        leftArm.addOrReplaceChild("LeftArmLower", CubeListBuilder.create().texOffs(9, 80).addBox(0.0f, 0.0f, 0.0f, 2, 10, 2),
                PartPose.offset(0.0f, 10.0f, 0.5f));
        PartDefinition rightArm = collar.addOrReplaceChild("RightArmUpper", CubeListBuilder.create().texOffs(0, 65).addBox(0.0f, 0.0f, 0.0f, 2, 11, 3),
                PartPose.offset(-2.0f, 0.0f, -0.5f));
        rightArm.addOrReplaceChild("RightArmLower", CubeListBuilder.create().texOffs(0, 80).addBox(0.0f, 0.0f, 0.0f, 2, 10, 2),
                PartPose.offset(0.0f, 10.0f, 0.5f));
        body.addOrReplaceChild("RibsBottom", CubeListBuilder.create().texOffs(0, 41).addBox(0.0f, 0.0f, 0.0f, 8, 2, 2), PartPose.offset(-4.0f, 9.0f, -1.0f));
        body.addOrReplaceChild("RibsMiddle", CubeListBuilder.create().texOffs(0, 41).addBox(0.0f, 0.0f, 0.0f, 8, 2, 2), PartPose.offset(-4.0f, 6.0f, -1.0f));
        body.addOrReplaceChild("RibsTop", CubeListBuilder.create().texOffs(0, 41).addBox(0.0f, 0.0f, 0.0f, 8, 2, 2), PartPose.offset(-4.0f, 3.0f, -1.0f));
        body.addOrReplaceChild("SpineTop", CubeListBuilder.create().texOffs(0, 93).addBox(0.0f, 0.0f, 0.0f, 2, 2, 1), PartPose.offset(-1.0f, 1.0f, 2.0f));
        body.addOrReplaceChild("SpineMiddleTop", CubeListBuilder.create().texOffs(0, 93).addBox(0.0f, 0.0f, 0.0f, 2, 2, 1), PartPose.offset(-1.0f, 4.0f, 2.0f));
        body.addOrReplaceChild("SpineMiddleBottom", CubeListBuilder.create().texOffs(0, 93).addBox(0.0f, 0.0f, 0.0f, 2, 2, 1), PartPose.offset(-1.0f, 7.0f, 2.0f));
        body.addOrReplaceChild("SpineBottom", CubeListBuilder.create().texOffs(0, 93).addBox(0.0f, 0.0f, 0.0f, 2, 2, 1), PartPose.offset(-1.0f, 10.0f, 2.0f));
        body.addOrReplaceChild("Tail", CubeListBuilder.create().texOffs(0, 46).addBox(0.0f, 0.0f, 0.0f, 2, 16, 2),
                PartPose.offsetAndRotation(-1.0f, 14.0f, 0.0f, 0.5585054f, 0.0f, 0.0f));
        PartDefinition leftLower = body.addOrReplaceChild("LeftWingLower", CubeListBuilder.create().texOffs(0, 97).addBox(-10.0f, 0.0f, 0.0f, 10, 2, 2),
                PartPose.offsetAndRotation(3.0f, 0.0f, 3.0f, 0.7f, -4.14f, 0.0f));
        PartDefinition leftUpper = leftLower.addOrReplaceChild("LeftWingUpper", CubeListBuilder.create().texOffs(0, 102).addBox(-14.0f, 0.0f, 0.0f, 14, 2, 2),
                PartPose.offsetAndRotation(-10.0f, 0.0f, 0.0f, -0.5f, 1.2f, 0.0f));
        leftUpper.addOrReplaceChild("LeftWing", CubeListBuilder.create().texOffs(0, 107).addBox(-15.0f, 0.0f, 0.0f, 15, 20, 0),
                PartPose.offsetAndRotation(-15.0f, 2.0f, 2.0f, 0.0f, 3.1415925f, 0.0f));
        PartDefinition rightLower = body.addOrReplaceChild("RightWingLower", CubeListBuilder.create().texOffs(0, 97).addBox(0.0f, 0.0f, 0.0f, 10, 2, 2),
                PartPose.offsetAndRotation(-3.0f, 0.0f, 3.0f, 0.7f, 4.14f, 0.0f));
        PartDefinition rightUpper = rightLower.addOrReplaceChild("RightWingUpper", CubeListBuilder.create().texOffs(0, 102).addBox(0.0f, 0.0f, 0.0f, 14, 2, 2),
                PartPose.offsetAndRotation(10.0f, 0.0f, 0.0f, -0.5f, -1.2f, 0.0f));
        rightUpper.addOrReplaceChild("RightWing", CubeListBuilder.create().texOffs(0, 107).addBox(0.0f, 0.0f, 0.0f, 15, 20, 0),
                PartPose.offset(-1.0f, 2.0f, 2.0f));
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        this.anima(estado);
        if (estado.asasBatem) {
            float seno = Mth.sin(estado.asas * estado.passoAsas);
            float ângulo = seno / 3.0f * 2.0f;
            float meio = ângulo * 1.5f;
            this.LeftWingLower.xRot += ângulo;
            this.LeftWingLower.yRot -= ângulo;
            this.LeftWingUpper.yRot -= meio;
            this.RightWingLower.xRot += ângulo;
            this.RightWingLower.yRot += ângulo;
            this.RightWingUpper.yRot += meio;
            // o glTranslatef(0, seno / 8, 0): um oitavo de bloco são dois pontos do modelo
            this.Body.y += seno * 2.0f;
        }
    }

    private void anima(GuardianRenderState estado) {
        this.k.update(estado.ação, estado.tempo);
        float a, b;

        k.anim(GuardianAction.CASTING);
        k.phase(10);
        a = (float) (-Math.PI / 9);
        b = (float) (-Math.PI / 2);
        k.rotate(this.Body, -a, 0.0f, 0.0f);
        k.rotate(this.Head, a, 0.0f, 0.0f);
        k.rotate(this.Tail, -a, 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, -a, 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, -a, 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, b, 0.0f, 0.0f);
        k.rotate(this.RightArmLower, b, 0.0f, 0.0f);
        k.end();
        k.phase(50);
        a = -2.5307274f;
        b = (float) (-Math.PI / 4);
        k.rotate(this.Body, 0.0f, 0.0f, 0.0f);
        k.rotate(this.Head, (float) (-Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Tail, 0.0f, 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, b, 0.0f, 0.0f);
        k.rotate(this.RightArmLower, b, 0.0f, 0.0f);
        k.end();
        k.stationary(40);
        k.reset(10);

        k.anim(GuardianAction.STRIKE);
        k.phase(7);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 2), 0.0f, 0.0f);
        k.rotate(this.Collar, 0.0f, (float) (-Math.PI / 12), 0.0f);
        k.rotate(this.Body, 0.0f, (float) (-Math.PI / 12), 0.0f);
        k.rotate(this.Tail, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.end();
        k.phase(7);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 2), 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, 0.0f, 0.0f, 0.0f);
        k.rotate(this.Collar, 0.0f, (float) (Math.PI / 12), 0.0f);
        k.rotate(this.Body, 0.0f, (float) (Math.PI / 12), 0.0f);
        k.rotate(this.Tail, (float) (Math.PI / 12), 0.0f, 0.0f);
        k.end();
        k.stationary(6);
        k.reset(10);

        k.anim(GuardianAction.SMASH);
        k.phase(10);
        a = -2.5307274f;
        b = (float) (-Math.PI / 4);
        k.rotate(this.Body, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.Head, (float) (-Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Tail, (float) (Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, b, 0.0f, 0.0f);
        k.rotate(this.RightArmLower, b, 0.0f, 0.0f);
        k.end();
        k.phase(5);
        a = (float) (-Math.PI * 5.0 / 12.0);
        b = (float) (-Math.PI / 12);
        k.rotate(this.Body, (float) (Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.Head, 0.0f, 0.0f, 0.0f);
        k.rotate(this.Tail, a, 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, b, 0.0f, 0.0f);
        k.rotate(this.RightArmLower, b, 0.0f, 0.0f);
        k.end();
        k.stationary(120);
        k.reset(20);

        k.anim(GuardianAction.SPINNING);
        k.phase(15);
        k.rotate(this.Body, 0.0f, (float) (Math.PI * 2), 0.0f);
        k.rotate(this.LeftArmUpper, -2.5307274f, 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.end();
        k.reset(0);

        k.anim(GuardianAction.LONG_CASTING);
        k.phase(30);
        k.rotate(this.Body, (float) (Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Head, (float) (Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Tail, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 12), (float) (Math.PI / 12), 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, (float) (-Math.PI / 12), (float) (Math.PI / 12), 0.0f);
        k.rotate(this.RightArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.LeftWingLower, 0.0f, (float) (Math.PI / 2), 0.0f);
        k.rotate(this.LeftWingUpper, 0.0f, (float) (Math.PI / 2), 0.0f);
        k.rotate(this.RightWingLower, 0.0f, (float) (-Math.PI / 2), 0.0f);
        k.rotate(this.RightWingUpper, 0.0f, (float) (-Math.PI / 2), 0.0f);
        k.end();
        k.phase(3);
        k.rotate(this.Body, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.Head, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.Tail, (float) (Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 12), (float) (-Math.PI / 6), 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, (float) (-Math.PI / 12), (float) (Math.PI / 6), 0.0f);
        k.rotate(this.RightArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.LeftWingLower, 0.0f, (float) (-Math.PI / 4), 0.0f);
        k.rotate(this.LeftWingUpper, 0.0f, (float) (-Math.PI / 6), 0.0f);
        k.rotate(this.RightWingLower, 0.0f, (float) (Math.PI / 4), 0.0f);
        k.rotate(this.RightWingUpper, 0.0f, (float) (Math.PI / 6), 0.0f);
        k.end();
        k.stationary(20);
        k.reset(10);

        k.anim(GuardianAction.SHIELD_BASH);
        k.phase(5);
        k.rotate(this.Body, (float) (Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Head, (float) (Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Tail, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 12), (float) (Math.PI / 6), 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, (float) (-Math.PI / 12), (float) (-Math.PI / 6), 0.0f);
        k.rotate(this.RightArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.LeftWingLower, 0.0f, (float) (Math.PI / 2), 0.0f);
        k.rotate(this.LeftWingUpper, 0.0f, (float) (Math.PI * 5.0 / 12.0), 0.0f);
        k.rotate(this.RightWingLower, 0.0f, (float) (-Math.PI / 2), 0.0f);
        k.rotate(this.RightWingUpper, 0.0f, (float) (-Math.PI * 5.0 / 12.0), 0.0f);
        k.end();
        k.stationary(20);
        k.reset(10);

        k.anim(GuardianAction.LAUNCHING);
        k.phase(4);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 2), 0.0f, 0.0f);
        k.rotate(this.Collar, 0.0f, (float) (-Math.PI / 12), 0.0f);
        k.rotate(this.Body, 0.0f, (float) (-Math.PI / 12), 0.0f);
        k.rotate(this.Tail, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.end();
        k.phase(4);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 2), 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, 0.0f, 0.0f, 0.0f);
        k.rotate(this.Collar, 0.0f, (float) (Math.PI / 12), 0.0f);
        k.rotate(this.Body, 0.0f, (float) (Math.PI / 12), 0.0f);
        k.rotate(this.Tail, (float) (Math.PI / 12), 0.0f, 0.0f);
        k.end();
        k.stationary(10);
        k.reset(10);

        k.anim(GuardianAction.CHARGE);
        k.phase(15);
        k.rotate(this.Body, (float) (Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Head, (float) (Math.PI / 6), 0.0f, 0.0f);
        k.rotate(this.Tail, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, (float) (-Math.PI / 12), (float) (Math.PI / 6), 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, (float) (-Math.PI / 12), (float) (-Math.PI / 6), 0.0f);
        k.rotate(this.RightArmLower, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.end();
        k.phase(5);
        a = -2.5307274f;
        k.rotate(this.Body, (float) (Math.PI / 2), 0.0f, 0.0f);
        k.rotate(this.Head, 0.0f, 0.0f, 0.0f);
        k.rotate(this.LeftArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.RightArmUpper, a, 0.0f, 0.0f);
        k.rotate(this.LeftArmLower, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.RightArmLower, (float) (-Math.PI / 12), 0.0f, 0.0f);
        k.rotate(this.Tail, (float) (-Math.PI / 4), 0.0f, 0.0f);
        k.end();
        k.phase(10);
        k.rotate(this.Body, 0.0f, (float) (-Math.PI * 2), 0.0f);
        k.end();
        k.phase(1);
        k.rotate(this.Body, 0.0f, 0.0f, 0.0f);
        k.end();
        k.reset(5);
    }
}
