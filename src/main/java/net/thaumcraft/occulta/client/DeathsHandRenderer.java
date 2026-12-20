package net.thaumcraft.occulta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.client.render.BoxMesh;
import net.thaumcraft.client.render.MeshDrawer;
import net.thaumcraft.occulta.death.DeathsHandItem;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * A <b>Mão da Morte</b> na mão de quem a segura: uma mão de névoa, cinza e branca, que se vê através.
 *
 * <p>No Witchery ela era um desenho chapado, a luva branca do inventário. Aqui ela é uma mão de verdade, de caixas
 * feitas para ela — o pulso, a palma, quatro dedos de três falanges dobrados em garra e o polegar —, desenhada com o
 * brilho de energia do jogo (o mesmo da armadura do creeper carregado), que soma luz em vez de tapar: por isso ela
 * parece feita de alma. A névoa ({@code deaths_hand_soul.png}) foi gerada para ela e corre devagar.
 *
 * <p><b>Aberta</b> (a foice armada, {@link DeathsHandItem#aberta}), a mão vira uma <b>foice</b> da mesma névoa: o
 * desenho da Foice da Natureza do Ars Arcana, fileira por fileira, levantado em caixas — o cabo, a cabeça e a
 * lâmina que desce em curva.
 *
 * <p>No inventário ela continua sendo a luva do desenho: o arquivo do item escolhe pelo lugar.
 */
public class DeathsHandRenderer implements SpecialModelRenderer<Boolean> {
    /** A névoa da mão. */
    private static final Identifier ALMA = Thaumcraft.id("textures/models/deaths_hand_soul.png");
    /** O tamanho da folha da névoa. */
    private static final float FOLHA = 64.0f;
    /** A cor da névoa: cinza puxado para o branco, como pediram, e meio transparente. */
    private static final int COR = 0x99E4E4EC;
    /** E a do brilho, fraco: de dia quase não se vê; de noite a mão luz. */
    private static final int BRILHO = 0xFF3A3A44;

    /**
     * Onde a mão segura: o cabo da Foice da Natureza, na fileira 25 do desenho de 32, na coluna 23 e meia. A mão
     * fechada nasce desse mesmo ponto, para as duas formas caberem no mesmo jeito de segurar.
     */
    private static final float PUNHO_X = 11.75f, PUNHO_Y = 3.5f;

    /**
     * As fileiras de pixels da Foice da Natureza ({@code nature_guardian_scythe.png}, 32 por 32): fileira, primeira
     * coluna e coluna depois da última. Tiradas do desenho uma vez; o cabo, que é uma coluna só da fileira 6 à 29,
     * vai numa caixa.
     */
    private static final int[][] FILEIRAS = {
            {2, 18, 27}, {3, 18, 27}, {4, 9, 31}, {5, 8, 31}, {6, 7, 10}, {7, 6, 8}, {8, 4, 7}, {9, 3, 6},
            {10, 3, 5}, {11, 2, 3}, {12, 2, 3}, {13, 1, 3}, {14, 1, 2},
    };

    /** A mão fechada, já em malha: as caixas e o jeito de cada uma. */
    private static final float[][] MÃO = montaMão();
    /** A foice, já em malha. */
    private static final float[] FOICE = montaFoice();

    @Override
    public void submit(@Nullable Boolean aberta, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int tint) {
        // a névoa corre devagar, indo e voltando pela folha, sem passar da borda dela
        float tempo = (System.currentTimeMillis() % 1_000_000L) / 1000.0f;
        float du = vaiEVem(tempo / 9.0f) * 0.35f, dv = vaiEVem(tempo / 13.0f) * 0.35f;
        // a mão em si, translúcida, de cinza a branco; e um brilho fraco por cima, que de noite a faz luzir
        var névoa = RenderTypes.entityTranslucent(ALMA);
        var brilho = RenderTypes.energySwirl(ALMA, dv * 0.5f, du * 0.5f);
        int luz = net.minecraft.util.LightCoordsUtil.FULL_BRIGHT;

        pose.pushPose();
        pose.translate(PUNHO_X / 16.0f, PUNHO_Y / 16.0f, 0.5f);
        pose.scale(1.0f / 16.0f, 1.0f / 16.0f, 1.0f / 16.0f);
        if (Boolean.TRUE.equals(aberta)) {
            pose.scale(1.5f, 1.5f, 1.5f);
            collector.submitCustomGeometry(pose, névoa, (m, v) -> desenha(FOICE, m, v, luz, COR, du, dv));
            collector.submitCustomGeometry(pose, brilho, (m, v) -> desenha(FOICE, m, v, luz, BRILHO, 0, 0));
        } else {
            for (float[] peça : MÃO) {
                // cada peça traz, à frente da malha, o jeito dela: 16 números de matriz
                org.joml.Matrix4f jeito = new org.joml.Matrix4f().set(java.util.Arrays.copyOf(peça, 16));
                float[] malha = java.util.Arrays.copyOfRange(peça, 16, peça.length);
                pose.pushPose();
                pose.mulPose(jeito);
                collector.submitCustomGeometry(pose, névoa, (m, v) -> desenha(malha, m, v, luz, COR, du, dv));
                collector.submitCustomGeometry(pose, brilho, (m, v) -> desenha(malha, m, v, luz, BRILHO, 0, 0));
                pose.popPose();
            }
        }
        pose.popPose();
    }

    /** De 0 a 1 e de volta, devagar: a névoa nunca passa da borda da folha. */
    private static float vaiEVem(float t) {
        float f = t - (float) Math.floor(t);
        return f < 0.5f ? f * 2.0f : 2.0f - f * 2.0f;
    }

    /** O {@link MeshDrawer#draw}, com a folha deslizada. */
    private static void desenha(float[] quads, PoseStack.Pose matrix, com.mojang.blaze3d.vertex.VertexConsumer consumer,
                                int light, int color, float du, float dv) {
        for (int face = 0; face < quads.length; face += 20) {
            float ax = quads[face + 5] - quads[face], ay = quads[face + 6] - quads[face + 1], az = quads[face + 7] - quads[face + 2];
            float bx = quads[face + 15] - quads[face], by = quads[face + 16] - quads[face + 1], bz = quads[face + 17] - quads[face + 2];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            float size = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (size > 1.0e-5f) {
                nx /= size;
                ny /= size;
                nz /= size;
            }
            for (int corner = 0; corner < 4; corner++) {
                int at = face + corner * 5;
                consumer.addVertex(matrix, quads[at], quads[at + 1], quads[at + 2]).setColor(color)
                        .setUv(quads[at + 3] + du, quads[at + 4] + dv).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light).setNormal(matrix, nx, ny, nz);
            }
        }
    }

    @Override
    public void getExtents(Consumer<org.joml.Vector3fc> extents) {
        extents.accept(new org.joml.Vector3f(-1.0f, -1.0f, -1.0f));
        extents.accept(new org.joml.Vector3f(2.0f, 2.0f, 2.0f));
    }

    @Override
    public Boolean extractArgument(ItemStack stack) {
        return DeathsHandItem.aberta(stack);
    }

    // ------------------------------------------------------------------ a mão

    /**
     * A mão fechada em garra, em pixels, com o pulso no ponto de segurar.
     *
     * <p>Os dedos crescem para +Y, a palma olha para −X e as costas da mão para +X; os dedos dobram para o lado da
     * palma. Na mão do jogador, +Y aponta para a frente e +X para cima: é uma garra estendida, de palma para baixo.
     */
    private static float[][] montaMão() {
        java.util.List<float[]> peças = new java.util.ArrayList<>();
        org.joml.Matrix4f base = new org.joml.Matrix4f();
        // o pulso e a palma
        peças.add(peça(base, caixa(-1.5f, -3.0f, -2.0f, 3.0f, 3.0f, 4.0f)));
        peças.add(peça(base, caixa(-1.25f, 0.0f, -3.0f, 2.5f, 6.0f, 6.0f)));

        // os quatro dedos: onde nascem (z), o tamanho de cada falange e o quanto dobram
        float[] onde = {-2.25f, -0.75f, 0.75f, 2.25f};
        float[][] falanges = {{3.0f, 2.5f, 2.2f}, {3.4f, 2.8f, 2.4f}, {3.1f, 2.5f, 2.2f}, {2.4f, 2.0f, 1.8f}};
        float[] dobra = {28.0f, 38.0f, 34.0f};
        for (int d = 0; d < 4; d++) {
            // os de fora abrem um pouco para os lados, como uma garra
            float abre = (onde[d]) * 4.0f;
            org.joml.Matrix4f jeito = new org.joml.Matrix4f().translate(0.0f, 6.0f, onde[d])
                    .rotateX((float) Math.toRadians(abre));
            for (int f = 0; f < 3; f++) {
                jeito.rotateZ((float) Math.toRadians(dobra[f]));
                float grosso = f == 2 ? 0.9f : 1.25f;
                peças.add(peça(jeito, caixa(-grosso / 2, 0.0f, -grosso / 2, grosso, falanges[d][f], grosso)));
                jeito.translate(0.0f, falanges[d][f] - 0.15f, 0.0f);
            }
        }

        // o polegar: sai do lado da palma, para fora e para a frente, e dobra para dentro
        org.joml.Matrix4f polegar = new org.joml.Matrix4f().translate(-0.4f, 1.5f, 2.6f)
                .rotateX((float) Math.toRadians(-55.0f));
        float[] dedão = {2.6f, 2.2f};
        for (int f = 0; f < 2; f++) {
            polegar.rotateZ((float) Math.toRadians(f == 0 ? 15.0f : 35.0f));
            float grosso = f == 1 ? 1.0f : 1.4f;
            peças.add(peça(polegar, caixa(-grosso / 2, 0.0f, -grosso / 2, grosso, dedão[f], grosso)));
            polegar.translate(0.0f, dedão[f] - 0.15f, 0.0f);
        }
        return peças.toArray(new float[0][]);
    }

    /** Uma peça: o jeito dela (dezesseis números) e, depois, a malha. */
    private static float[] peça(org.joml.Matrix4f jeito, float[] malha) {
        float[] tudo = new float[16 + malha.length];
        jeito.get(tudo);
        System.arraycopy(malha, 0, tudo, 16, malha.length);
        return tudo;
    }

    /** Uma caixa de névoa, com a folha espalhada por ela. */
    private static float[] caixa(float x, float y, float z, float dx, float dy, float dz) {
        // cada caixa pega um pedaço diferente da névoa, para nenhuma repetir a outra
        float u = Math.abs(x * 7.0f + z * 5.0f) % 8.0f, v = Math.abs(y * 3.0f) % 8.0f;
        return BoxMesh.box(x, y, z, dx, dy, dz, u, v, FOLHA, FOLHA);
    }

    // ------------------------------------------------------------------ a foice

    /** A foice, com o ponto de segurar no meio. As medidas são as do desenho, em meios pixels de item. */
    private static float[] montaFoice() {
        java.util.List<float[]> caixas = new java.util.ArrayList<>();
        // o cabo: da fileira 6 à 29, mais grosso que no desenho para se ver de lado
        caixas.add(caixaDaFoice(23.0f - 0.5f, 6, 24.0f + 0.5f, 30, 1.0f));
        for (int[] f : FILEIRAS) {
            // a cabeça, em cima, é mais grossa; a lâmina vai afinando para a ponta
            float grosso = f[0] <= 3 ? 1.2f : f[0] <= 5 ? 0.8f : 0.5f;
            caixas.add(caixaDaFoice(f[1], f[0], f[2], f[0] + 1, grosso));
        }
        int total = 0;
        for (float[] c : caixas) total += c.length;
        float[] tudo = new float[total];
        int n = 0;
        for (float[] c : caixas) {
            System.arraycopy(c, 0, tudo, n, c.length);
            n += c.length;
        }
        return tudo;
    }

    /** Uma caixa da foice: de (x0, y0) a (x1, y1) no desenho de 32, com a grossura dada, centrada no punho. */
    private static float[] caixaDaFoice(float x0, float y0, float x1, float y1, float grosso) {
        float x = x0 / 2.0f - PUNHO_X, y = (32.0f - y1) / 2.0f - PUNHO_Y;
        return caixa(x, y, -grosso / 2, (x1 - x0) / 2.0f, (y1 - y0) / 2.0f, grosso);
    }

    // ------------------------------------------------------------------ o arquivo do item

    /** O que o arquivo do item diz: nada; a mão só precisa saber se está aberta. */
    public record Unbaked() implements SpecialModelRenderer.Unbaked<Boolean> {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Boolean> bake(SpecialModelRenderer.BakingContext context) {
            return new DeathsHandRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
