package net.thaumcraft.arcana.client.boss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.thaumcraft.arcana.boss.GuardianAction;

/**
 * O {@code ModelLightningGuardian}: as caixas do original, encaixadas umas nas outras como lá, numa folha de 256
 * por 256, desenhadas com o dobro do tamanho e dois blocos acima, como o {@code glScalef(2)} do original.
 *
 * <p>O original desenhava o corpo duas vezes: primeiro só a carne, com a pele de raio somando luz e rolando
 * devagar, e depois tudo com a pele da armadura por cima. Aqui são dois modelos iguais: o da armadura, que é o
 * desenho comum, e o do <b>brilho</b>, sem armadura nem pulseiras, que a camada de raio desenha.
 *
 * <p>As animações são as do {@code Animator} do original, fase por fase.
 */
public class LightningGuardianModel extends EntityModel<GuardianRenderState> {
    private final Keyframes k = new Keyframes();
    private final ModelPart ChestUpper, Head, leftshoulder, leftarmupper, leftarmlower, rightshoulder, rightarmupper, rightarmlower;

    /** @param brilho se é o modelo da passada de raio, que esconde a armadura e as pulseiras */
    public LightningGuardianModel(ModelPart raiz, boolean brilho) {
        super(raiz);
        ModelPart meio = raiz.getChild("escala").getChild("ChestMiddle");
        this.ChestUpper = meio.getChild("ChestUpper");
        this.Head = this.ChestUpper.getChild("Head");
        this.leftshoulder = this.ChestUpper.getChild("leftshoulder");
        this.leftarmupper = this.leftshoulder.getChild("leftarmupper");
        this.leftarmlower = this.leftarmupper.getChild("leftarmlower");
        this.rightshoulder = this.ChestUpper.getChild("rightshoulder");
        this.rightarmupper = this.rightshoulder.getChild("rightarmupper");
        this.rightarmlower = this.rightarmupper.getChild("rightarmlower");
        if (brilho) {
            List<ModelPart> armadura = new ArrayList<>();
            for (int i = 1; i <= 9; i++) armadura.add(this.ChestUpper.getChild("ChestArmor" + i));
            for (String lado : new String[]{"left", "right"}) {
                ModelPart baixo = lado.equals("left") ? this.leftarmlower : this.rightarmlower;
                armadura.add(baixo.getChild(lado + "armwristband"));
                for (int i = 1; i <= 6; i++) armadura.add(baixo.getChild(lado + "armwristband" + i));
            }
            for (ModelPart peça : armadura) peça.skipDraw = true;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition escala = malha.getRoot().addOrReplaceChild("escala", CubeListBuilder.create(),
                PartPose.offset(0.0f, -32.0f, 0.0f).withScale(2.0f));
        PartDefinition p_ChestMiddle = escala.addOrReplaceChild("ChestMiddle", CubeListBuilder.create().texOffs(36, 32).addBox(-2.0f, 0.0f, -2.0f, 4, 4, 2), PartPose.offsetAndRotation(0.0f, 11.0f, 1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestLower = p_ChestMiddle.addOrReplaceChild("ChestLower", CubeListBuilder.create().texOffs(49, 32).addBox(-1.0f, 0.0f, -1.5f, 2, 6, 1), PartPose.offsetAndRotation(0.0f, 4.0f, 1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestUpper = p_ChestMiddle.addOrReplaceChild("ChestUpper", CubeListBuilder.create().texOffs(0, 32).addBox(-3.0f, 0.0f, -2.0f, 6, 4, 4), PartPose.offsetAndRotation(0.0f, -4.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_Head = p_ChestUpper.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(21, 32).addBox(-1.5f, 0.0f, -2.0f, 3, 3, 4), PartPose.offsetAndRotation(0.0f, -3.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor1 = p_ChestUpper.addOrReplaceChild("ChestArmor1", CubeListBuilder.create().texOffs(30, 0).addBox(-3.5f, 0.0f, -2.0f, 7, 5, 0), PartPose.offsetAndRotation(0.0f, 0.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor2 = p_ChestUpper.addOrReplaceChild("ChestArmor2", CubeListBuilder.create().texOffs(0, 9).addBox(-3.0f, 0.0f, -2.0f, 0, 3, 5), PartPose.offsetAndRotation(-0.5f, 2.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor3 = p_ChestUpper.addOrReplaceChild("ChestArmor3", CubeListBuilder.create().texOffs(0, 9).addBox(4.0f, 0.0f, -2.0f, 0, 3, 5), PartPose.offsetAndRotation(-0.5f, 2.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor4 = p_ChestUpper.addOrReplaceChild("ChestArmor4", CubeListBuilder.create().texOffs(45, 0).addBox(4.0f, 0.0f, -2.0f, 0, 1, 5), PartPose.offsetAndRotation(-0.5f, -1.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor5 = p_ChestUpper.addOrReplaceChild("ChestArmor5", CubeListBuilder.create().texOffs(56, 0).addBox(-3.0f, 0.0f, -2.0f, 0, 1, 5), PartPose.offsetAndRotation(-0.5f, -1.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor6 = p_ChestUpper.addOrReplaceChild("ChestArmor6", CubeListBuilder.create().texOffs(74, 0).addBox(4.0f, 0.0f, 0.0f, 0, 1, 3), PartPose.offsetAndRotation(-0.5f, -2.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor7 = p_ChestUpper.addOrReplaceChild("ChestArmor7", CubeListBuilder.create().texOffs(67, 0).addBox(-3.0f, 0.0f, 0.0f, 0, 1, 3), PartPose.offsetAndRotation(-0.5f, -2.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor8 = p_ChestUpper.addOrReplaceChild("ChestArmor8", CubeListBuilder.create().texOffs(15, 3).addBox(-3.5f, 0.0f, 3.0f, 7, 7, 0), PartPose.offsetAndRotation(0.0f, -2.0f, -0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_ChestArmor9 = p_ChestUpper.addOrReplaceChild("ChestArmor9", CubeListBuilder.create().texOffs(15, 0).addBox(-2.5f, 0.0f, 2.0f, 5, 2, 0), PartPose.offsetAndRotation(0.0f, -4.0f, 0.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftshoulder = p_ChestUpper.addOrReplaceChild("leftshoulder", CubeListBuilder.create().texOffs(56, 37).addBox(-1.0f, 0.0f, -1.0f, 3, 2, 2), PartPose.offsetAndRotation(4.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmupper = p_leftshoulder.addOrReplaceChild("leftarmupper", CubeListBuilder.create().texOffs(68, 32).addBox(-1.0f, 0.0f, -1.0f, 2, 5, 2), PartPose.offsetAndRotation(1.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmlower = p_leftarmupper.addOrReplaceChild("leftarmlower", CubeListBuilder.create().texOffs(98, 32).addBox(-1.0f, 0.0f, -1.0f, 2, 6, 2), PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband = p_leftarmlower.addOrReplaceChild("leftarmwristband", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, 0.0f, -1.0f, 1, 4, 2), PartPose.offsetAndRotation(2.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband1 = p_leftarmlower.addOrReplaceChild("leftarmwristband1", CubeListBuilder.create().texOffs(44, 16).addBox(-1.0f, 0.0f, -2.0f, 1, 1, 2), PartPose.offsetAndRotation(-1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband2 = p_leftarmlower.addOrReplaceChild("leftarmwristband2", CubeListBuilder.create().texOffs(32, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 4.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband3 = p_leftarmlower.addOrReplaceChild("leftarmwristband3", CubeListBuilder.create().texOffs(80, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 1.0f, 2.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband4 = p_leftarmlower.addOrReplaceChild("leftarmwristband4", CubeListBuilder.create().texOffs(92, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 4.0f, 2.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband5 = p_leftarmlower.addOrReplaceChild("leftarmwristband5", CubeListBuilder.create().texOffs(44, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 1.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_leftarmwristband6 = p_leftarmlower.addOrReplaceChild("leftarmwristband6", CubeListBuilder.create().texOffs(36, 16).addBox(-1.0f, 0.0f, -2.0f, 1, 1, 2), PartPose.offsetAndRotation(-1.0f, 4.0f, 1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightshoulder = p_ChestUpper.addOrReplaceChild("rightshoulder", CubeListBuilder.create().texOffs(56, 32).addBox(-1.0f, 0.0f, -1.0f, 3, 2, 2), PartPose.offsetAndRotation(-5.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmupper = p_rightshoulder.addOrReplaceChild("rightarmupper", CubeListBuilder.create().texOffs(78, 32).addBox(-1.0f, 0.0f, -1.0f, 2, 5, 2), PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmlower = p_rightarmupper.addOrReplaceChild("rightarmlower", CubeListBuilder.create().texOffs(88, 32).addBox(-1.0f, 0.0f, -1.0f, 2, 6, 2), PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband = p_rightarmlower.addOrReplaceChild("rightarmwristband", CubeListBuilder.create().texOffs(7, 0).addBox(-1.0f, 0.0f, -1.0f, 1, 4, 2), PartPose.offsetAndRotation(-1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband1 = p_rightarmlower.addOrReplaceChild("rightarmwristband1", CubeListBuilder.create().texOffs(20, 16).addBox(-1.0f, 0.0f, -1.0f, 1, 1, 2), PartPose.offsetAndRotation(2.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband2 = p_rightarmlower.addOrReplaceChild("rightarmwristband2", CubeListBuilder.create().texOffs(56, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 4.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband3 = p_rightarmlower.addOrReplaceChild("rightarmwristband3", CubeListBuilder.create().texOffs(68, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 1.0f, 2.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband4 = p_rightarmlower.addOrReplaceChild("rightarmwristband4", CubeListBuilder.create().texOffs(104, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 4.0f, 2.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband5 = p_rightarmlower.addOrReplaceChild("rightarmwristband5", CubeListBuilder.create().texOffs(20, 12).addBox(-1.0f, 0.0f, -1.0f, 4, 1, 1), PartPose.offsetAndRotation(-1.0f, 1.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rightarmwristband6 = p_rightarmlower.addOrReplaceChild("rightarmwristband6", CubeListBuilder.create().texOffs(28, 16).addBox(-1.0f, 0.0f, -1.0f, 1, 1, 2), PartPose.offsetAndRotation(2.0f, 4.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(malha, 256, 256);
    }

    @Override
    public void setupAnim(GuardianRenderState estado) {
        super.setupAnim(estado);
        this.k.update(estado.ação, estado.tempo);
        k.anim(GuardianAction.IDLE);
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.ChestUpper, 0.08726646F, 0.0F, 0.0F);
        k.end();
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, 0.08726646F);
        k.end();
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.ChestUpper, 0.08726646F, 0.0F, 0.0F);
        k.end();
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, 0.08726646F);
        k.end();
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.ChestUpper, 0.08726646F, 0.0F, 0.0F);
        k.end();
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, 0.08726646F);
        k.end();
        k.phase(25);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.08726646F);
        k.rotate(this.rightshoulder, 0.0F, 0.0F, -0.08726646F);
        k.rotate(this.ChestUpper, 0.08726646F, 0.0F, 0.0F);
        k.end();
        k.reset(25);
        k.anim(GuardianAction.STRIKE);
        k.phase(4);
        k.rotate(this.ChestUpper, 0.0F, (float) (-Math.PI / 12), 0.0F);
        k.rotate(this.leftshoulder, (float) (Math.PI / 4), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.phase(3);
        k.rotate(this.ChestUpper, 0.0F, (float) (Math.PI / 12), 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI * 5.0 / 12.0), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.end();
        k.stationary(4);
        k.reset(4);
        k.anim(GuardianAction.SPINNING);
        k.phase(5);
        k.rotate(this.leftshoulder, (float) (Math.PI / 4), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (Math.PI / 4), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.ChestUpper, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.phase(10);
        k.rotate(this.rightshoulder, -2.5307274F, 0.0F, 0.0F);
        k.rotate(this.leftshoulder, -2.5307274F, 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.stationary(30);
        k.anim(GuardianAction.SHIELD_BASH);
        k.phase(0);
        k.rotate(this.rightshoulder, -2.5307274F, 0.0F, 0.0F);
        k.rotate(this.leftshoulder, -2.5307274F, 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.stationary(600);
        k.anim(GuardianAction.LAUNCHING);
        k.phase(0);
        k.rotate(this.rightshoulder, -2.5307274F, 0.0F, 0.0F);
        k.rotate(this.leftshoulder, -2.5307274F, 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.reset(10);
        k.anim(GuardianAction.CHARGE);
        k.phase(40);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 6), (float) (Math.PI / 4), 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 6), (float) (-Math.PI / 4), 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.stationary(15);
        k.phase(6);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 4), (float) (-Math.PI / 6), 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 4), (float) (Math.PI / 6), 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI * 5.0 / 12.0), 0.0F, 0.0F);
        k.rotate(this.ChestUpper, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.stationary(5);
        k.phase(6);
        k.rotate(this.rightarmupper, 0.0F, 0.0F, (float) (Math.PI * 5.0 / 12.0));
        k.rotate(this.leftarmupper, 0.0F, 0.0F, (float) (-Math.PI * 5.0 / 12.0));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.rotate(this.ChestUpper, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.end();
        k.stationary(20);
        k.reset(15);
        k.anim(GuardianAction.CASTING);
        k.phase(10);
        k.rotate(this.ChestUpper, 0.0F, (float) (-Math.PI / 12), 0.0F);
        k.rotate(this.rightshoulder, (float) (Math.PI / 4), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.phase(3);
        k.rotate(this.ChestUpper, 0.0F, 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 4), (float) (Math.PI / 12), (float) (Math.PI / 12));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 4), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.0F);
        k.rotate(this.leftarmlower, 0.0F, 0.0F, 0.0F);
        k.end();
        k.phase(3);
        k.rotate(this.ChestUpper, 0.0F, 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI * 5.0 / 12.0), 0.0F, (float) (Math.PI / 12));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 4), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, (float) (Math.PI / 12), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), (float) (Math.PI / 12), 0.0F);
        k.end();
        k.phase(3);
        k.rotate(this.ChestUpper, 0.0F, (float) (Math.PI / 12), 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 4), (float) (-Math.PI / 6), (float) (Math.PI / 12));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 4), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.0F);
        k.rotate(this.leftarmlower, 0.0F, 0.0F, 0.0F);
        k.end();
        k.phase(3);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 6), 0.0F, (float) (Math.PI / 12));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 4), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, 0.0F, 0.0F, 0.0F);
        k.rotate(this.leftarmlower, 0.0F, 0.0F, 0.0F);
        k.end();
        k.reset(5);
        k.anim(GuardianAction.LONG_CASTING);
        k.phase(20);
        k.rotate(this.ChestUpper, 0.0F, (float) (-Math.PI / 12), 0.0F);
        k.rotate(this.leftshoulder, (float) (Math.PI / 4), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.phase(5);
        k.rotate(this.ChestUpper, 0.0F, (float) (Math.PI / 12), 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI * 5.0 / 12.0), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.end();
        k.phase(60);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.end();
        k.phase(20);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (Math.PI / 4), (float) (Math.PI / 12), 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.end();
        k.phase(5);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 2), 0.0F, (float) (Math.PI / 12));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 6), 0.0F, 0.0F);
        k.end();
        k.stationary(40);
        k.phase(5);
        k.rotate(this.ChestUpper, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.Head, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.leftarmlower, (float) (-Math.PI * 5.0 / 12.0), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 2), 0.0F, 0.0F);
        k.rotate(this.rightarmlower, (float) (-Math.PI * 5.0 / 12.0), 0.0F, 0.0F);
        k.end();
        k.phase(3);
        k.rotate(this.ChestUpper, (float) (Math.PI / 6), 0.0F, 0.0F);
        k.rotate(this.Head, (float) (Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.leftshoulder, (float) (-Math.PI / 6), 0.0F, (float) (-Math.PI / 12));
        k.rotate(this.leftarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.rotate(this.rightshoulder, (float) (-Math.PI / 6), 0.0F, (float) (Math.PI / 12));
        k.rotate(this.rightarmlower, (float) (-Math.PI / 12), 0.0F, 0.0F);
        k.end();
        k.reset(15);
        k.anim(GuardianAction.SMASH);
        k.phase(40);
        k.rotate(this.leftshoulder, (float) (-Math.PI * 5.0 / 12.0), 0.0F, (float) (-Math.PI * 5.0 / 12.0));
        k.rotate(this.leftarmupper, (float) (-Math.PI / 2), (float) (Math.PI / 2), (float) (-Math.PI * 5.0 / 12.0));
        k.rotate(this.leftarmlower, 0.0F, 0.0F, (float) (-Math.PI / 2));
        k.rotate(this.rightshoulder, (float) (-Math.PI * 5.0 / 12.0), 0.0F, (float) (Math.PI * 5.0 / 12.0));
        k.rotate(this.rightarmupper, (float) (-Math.PI / 2), (float) (-Math.PI / 2), (float) (Math.PI * 5.0 / 12.0));
        k.rotate(this.rightarmlower, 0.0F, 0.0F, (float) (Math.PI / 2));
        k.rotate(this.ChestUpper, (float) (Math.PI / 6), 0.0F, 0.0F);
        k.end();
        k.stationary(10);
        k.reset(10);
    }
}
