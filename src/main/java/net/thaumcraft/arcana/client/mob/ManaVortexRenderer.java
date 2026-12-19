package net.thaumcraft.arcana.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.mob.ManaVortexEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * O {@code RenderManaVortex}: dois quadrados virados para quem vê, girando — o redemoinho azul do Fabricador e o
 * fogo-fátuo por cima, de um terço maior — e, conforme ele envelhece, raios como os da morte do dragão, que vão
 * do azul-claro ao vermelho conforme a mana que ele já roubou.
 */
public class ManaVortexRenderer extends EntityRenderer<ManaVortexEntity, ManaVortexRenderer.State> {
    private static final Identifier REDEMOINHO = Thaumcraft.id("textures/entity/mana_vortex.png");
    private static final Identifier FÁTUO = Thaumcraft.id("textures/entity/mana_vortex_wisp.png");
    private static final float MEIA_RAIZ_DE_3 = 0.866f;

    public static class State extends EntityRenderState {
        float giro;
        float tamanho;
        float idade;
        int vida;
        float roubo;
    }

    public ManaVortexRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ManaVortexEntity vórtice, State estado, float parcial) {
        super.extractRenderState(vórtice, estado, parcial);
        estado.giro = vórtice.giro() + 5.0f * parcial;
        estado.tamanho = vórtice.tamanho();
        estado.idade = vórtice.tickCount + parcial;
        estado.vida = Math.max(1, vórtice.vida());
        estado.roubo = vórtice.dano() / 100.0f;
    }

    @Override
    public void submit(State estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState câmera) {
        if (estado.tamanho > 0.0f) {
            pose.pushPose();
            pose.rotate(câmera.orientation);
            pose.translate(0.0f, 0.25f, 0.0f);
            pose.rotate(Axis.ZP.rotationDegrees(estado.giro));
            pose.pushPose();
            pose.scale(estado.tamanho * 2.0f, estado.tamanho * 2.0f, estado.tamanho * 2.0f);
            quadrado(pose, coletor, REDEMOINHO, ARGB.colorFromFloat(1.0f, 0.2f, 0.5f, 1.0f));
            pose.popPose();
            pose.scale(estado.tamanho * 3.0f, estado.tamanho * 3.0f, estado.tamanho * 3.0f);
            quadrado(pose, coletor, FÁTUO, 0xFFFFFFFF);
            pose.popPose();
        }
        raios(estado, pose, coletor);
        super.submit(estado, pose, coletor, câmera);
    }

    private static void quadrado(PoseStack pose, SubmitNodeCollector coletor, Identifier pele, int cor) {
        coletor.submitCustomGeometry(pose, RenderTypes.entityTranslucent(pele), (m, v) -> {
            canto(m, v, -0.5f, -0.5f, 0.0f, 1.0f, cor);
            canto(m, v, 0.5f, -0.5f, 1.0f, 1.0f, cor);
            canto(m, v, 0.5f, 0.5f, 1.0f, 0.0f, cor);
            canto(m, v, -0.5f, 0.5f, 0.0f, 0.0f, cor);
        });
    }

    private static void canto(PoseStack.Pose m, VertexConsumer v, float x, float y, float u, float w, int cor) {
        v.addVertex(m, x, y, 0.0f).setColor(cor).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                .setNormal(m, 0.0f, 0.0f, 1.0f);
    }

    /** Os raios do original: a mesma conta da morte do dragão, com a semente 432 e a cor do roubo. */
    private static void raios(State estado, PoseStack pose, SubmitNodeCollector coletor) {
        float andou = estado.idade / estado.vida;
        float fim = andou > 0.8f ? (andou - 0.8f) / 0.2f : 0.0f;
        int quantos = (int) ((andou + andou * andou) / 2.0f * 60.0f);
        if (quantos <= 0) return;
        int r = (int) (estado.roubo * 255.0f), gb = 255 - r;
        int miolo = ARGB.color((int) (255.0f * (0.2f - fim * 0.2f)), r, gb, gb);
        int borda = ARGB.color(0, r, gb, gb);
        pose.pushPose();
        pose.translate(0.0f, 0.3f, 0.0f);
        coletor.submitCustomGeometry(pose, RenderTypes.dragonRays(), (m, v) -> {
            RandomSource sorte = RandomSource.createThreadLocalInstance(432L);
            Vector3f origem = new Vector3f(), esquerda = new Vector3f(), direita = new Vector3f(), baixo = new Vector3f();
            Quaternionf giro = new Quaternionf();
            float volta = (float) (Math.PI * 2);
            for (int i = 0; i < quantos; i++) {
                giro.rotationXYZ(sorte.nextFloat() * volta, sorte.nextFloat() * volta, sorte.nextFloat() * volta)
                        .rotateXYZ(sorte.nextFloat() * volta, sorte.nextFloat() * volta,
                                sorte.nextFloat() * volta + andou * (float) (Math.PI / 2));
                m.rotate(giro);
                float comprido = sorte.nextFloat() * 2.0f + 2.0f + fim * 0.5f;
                float largo = sorte.nextFloat() * 2.0f + 1.0f + fim * 2.0f;
                esquerda.set(-MEIA_RAIZ_DE_3 * largo, comprido, -0.5f * largo);
                direita.set(MEIA_RAIZ_DE_3 * largo, comprido, -0.5f * largo);
                baixo.set(0.0f, comprido, largo);
                v.addVertex(m, origem).setColor(miolo);
                v.addVertex(m, esquerda).setColor(borda);
                v.addVertex(m, direita).setColor(borda);
                v.addVertex(m, origem).setColor(miolo);
                v.addVertex(m, direita).setColor(borda);
                v.addVertex(m, baixo).setColor(borda);
                v.addVertex(m, origem).setColor(miolo);
                v.addVertex(m, baixo).setColor(borda);
                v.addVertex(m, esquerda).setColor(borda);
            }
        });
        pose.popPose();
    }
}
