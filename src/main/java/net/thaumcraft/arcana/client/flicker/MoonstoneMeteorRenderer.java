package net.thaumcraft.arcana.client.flicker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.flicker.MoonstoneMeteorEntity;
import org.joml.Vector3f;

/**
 * O meteoro: o {@code ModelThrownRock} do Guardião da Terra, três pedras rodando trinta e seis graus por
 * batida em volta da diagonal, com a pele do guardião.
 */
public class MoonstoneMeteorRenderer extends EntityRenderer<MoonstoneMeteorEntity, EntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Thaumcraft.id("thrown_rock"), "main");
    private static final Identifier PELE = Thaumcraft.id("textures/entity/earth_guardian.png");
    private static final Vector3f DIAGONAL = new Vector3f(1.0f, 1.0f, 1.0f).normalize();

    private final ModelPart rock;

    public MoonstoneMeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.rock = context.bakeLayer(LAYER);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("rock3", CubeListBuilder.create().texOffs(1, 32).addBox(-6.0f, -1.0f, -2.0f, 8, 6, 7), PartPose.ZERO);
        root.addOrReplaceChild("rock1", CubeListBuilder.create().texOffs(0, 31).addBox(-2.0f, 0.0f, -4.0f, 7, 8, 8), PartPose.ZERO);
        root.addOrReplaceChild("rock2", CubeListBuilder.create().texOffs(1, 32).addBox(-10.0f, 0.0f, -4.0f, 8, 6, 7), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmara) {
        pose.pushPose();
        // o RenderLiving do original: de cabeça para baixo, um bloco e meio acima
        pose.translate(0.0f, 1.501f, 0.0f);
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.rotateDegrees(Axis.of(DIAGONAL), (state.ageInTicks * 36.0f) % 360.0f);
        coletor.submitModelPart(this.rock, pose, RenderTypes.entityCutout(PELE), 0xF000F0, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
        super.submit(state, pose, coletor, câmara);
    }
}
