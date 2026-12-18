package net.thaumcraft.shattered.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.shattered.DimensionalDoorBlock;
import net.thaumcraft.shattered.RiftBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;


import java.util.Random;

/**
 * O vão da Porta Dimensional: o {@code DimensionalPortalRenderer} das Portas Dimensionais.
 *
 * <p>São dezesseis panos da mesma folha, um por cima do outro, cada um com a sua cor, o seu tamanho, o seu giro e
 * o seu correr no tempo — o primeiro por baixo, com a tinta normal, e os outros quinze a somar luz. O desenho de
 * cada pano não sai do pano: sai de onde a casa está <i>diante da câmara</i>, e por isso o fundo do vão se mexe
 * quando quem joga anda, e parece um túnel, e não um papel colado.
 *
 * <p>O original faz isso com o {@code glTexGen} de olho, que dá as coordenadas por pixel. Hoje não há {@code
 * TexGen}: as contas dele estão feitas aqui, canto a canto, com a posição de cada canto no quadro da câmara. Num
 * pano de uma casa por duas a diferença entre contar por pixel e contar por canto é pequena, e o que se vê é o
 * mesmo vem-e-vai.
 */
public class DimensionalPortalRenderer
        implements BlockEntityRenderer<RiftBlockEntity, DimensionalPortalRenderer.State> {
    private static final Identifier WARP = Thaumcraft.id("textures/misc/warp.png");

    /** Quantos panos, como no original. */
    private static final int LAYERS = 16;
    /**
     * As dezesseis cores do {@code getEntranceRenderColor}, com a mesma semente do original.
     *
     * <p>Lá há duas paletas: a do Nether é vermelha e a de todo o resto é desta água-marinha. O porte não tem
     * porta no Nether, então fica só esta.
     */
    private static final float[][] COLOURS = colours();

    private static float[][] colours() {
        Random sorte = new Random(31100L);
        float[][] saida = new float[LAYERS][3];
        for (int i = 0; i < LAYERS; i++) {
            saida[i][0] = sorte.nextFloat() * 0.5f + 0.1f;
            saida[i][1] = sorte.nextFloat() * 0.4f + 0.4f;
            saida[i][2] = sorte.nextFloat() * 0.6f + 0.5f;
        }
        return saida;
    }
    /**
     * Os dois desenhos do vão: o pano de baixo é sólido e escuro, e os outros quinze somam luz por cima dele.
     *
     * <p>É o que o original faz — lá o primeiro pano vai com a tinta normal e os outros com a que soma. Aqui há
     * uma manha a mais: quem manda na ordem do desenho é o tipo dele, e não quem o mandou desenhar, e um pano
     * translúcido acabava por cima de tudo e tapava o resto. Sólido, ele vai na primeira leva, que é o que se
     * quer; e por ser sólido, tapa o que está atrás, que é o que faz o vão ler-se à luz do dia.
     */
    private static final RenderType FUNDO = RenderTypes.entitySolid(WARP);

    /**
     * E as oito folhas da Porta Antiga, que vão de recorte para a racha delas deixar ver o vão.
     *
     * <p>São oito porque quem manda pediu que a racha não fosse sempre a mesma. As portas comuns resolvem isso
     * no arquivo de estados, que lista oito desenhos e deixa o jogo sortear; esta não tem desenho de bloco
     * nenhum, e por isso quem sorteia é este, pela posição dela — a mesma porta escolhe sempre a mesma racha.
     */
    private static final int RACHAS = 8;
    private static final RenderType[] FOLHAS = folhas();

    private static RenderType[] folhas() {
        RenderType[] saída = new RenderType[RACHAS];
        for (int i = 0; i < RACHAS; i++) {
            saída[i] = RenderTypes.entityCutout(Thaumcraft.id("textures/entity/ancient_door_" + i + ".png"));
        }
        return saída;
    }
    private static final RenderType SOMA = RenderTypes.energySwirl(WARP, 0.0f, 0.0f);

    public static class State extends BlockEntityRenderState {
        boolean door;
        /** Em que eixo a folha da porta é fina, que é onde o vão se cola. */
        boolean thinOnZ = true;
        /** A caixa da folha, já em medida de bloco: onde ela começa e acaba nos três eixos. */
        float minA, maxA, minFundo, maxFundo;

        /** E, quando não é porta, o rosto da fenda solta: qual das catorze formas, o giro e o tamanho dela. */
        int curve;
        float yaw = -1.0f;
        float size;
        net.minecraft.core.BlockPos onde = net.minecraft.core.BlockPos.ZERO;

        /** E se esta fenda aparece a quem está olhando: as que nasceram com o mundo pedem os Óculos do Véu. */
        boolean seen = true;

        /** E se é uma Porta Antiga, que não tem desenho de bloco nenhum e é este que a põe de pé. */
        boolean ancient;
        /** Para que lado ela olha, e de que lado a dobradiça está — a folha só se desenha bem sabendo os dois. */
        net.minecraft.core.Direction facing = net.minecraft.core.Direction.NORTH;

        /**
         * E a caixa da folha <b>como ela está agora</b>, aberta ou fechada.
         *
         * <p>A de cima é sempre a da porta fechada, porque é onde o vão mora: ele fica no buraco da porta e não
         * se mexe quando ela abre. A folha da Porta Antiga é outra história — ela <i>é</i> a porta, e tem de
         * girar com ela, senão quem clica não vê nada acontecer.
         */
        boolean leafThinOnZ = true;
        float leafMinA, leafMaxA, leafMinFundo, leafMaxFundo;
    }

    public DimensionalPortalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** O vão sobe um bloco acima da metade de baixo, onde mora a fenda. */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public void extractRenderState(RiftBlockEntity fenda, State state, float partial, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(fenda, state, partial, camera, crumbling);
        var bloco = fenda.getBlockState();
        state.door = bloco.getBlock() instanceof DimensionalDoorBlock
                && bloco.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER;
        state.ancient = bloco.getBlock() instanceof net.thaumcraft.shattered.AncientDoorBlock;
        if (bloco.hasProperty(DoorBlock.FACING)) state.facing = bloco.getValue(DoorBlock.FACING);
        state.curve = fenda.curveId();
        state.yaw = fenda.riftYaw();
        state.size = fenda.size();
        state.onde = fenda.getBlockPos();
        // as fendas que já estavam no mundo só se veem com os Óculos do Véu no rosto
        state.seen = net.thaumcraft.shattered.VeilSight.sees(
                net.minecraft.client.Minecraft.getInstance().player, fenda.natural());
        if (!state.door || fenda.getLevel() == null) return;

        // o vão fica no buraco da porta, e não na folha: é a forma da porta FECHADA que o diz. Assim ele se cola
        // à folha enquanto ela está fechada e fica no lugar quando ela abre, que é o que o original faz — lá o
        // vão é um bloco à parte, e não a porta.
        var fechada = bloco.hasProperty(DoorBlock.OPEN) ? bloco.setValue(DoorBlock.OPEN, false) : bloco;
        var forma = fechada.getShape(fenda.getLevel(), fenda.getBlockPos());
        if (forma.isEmpty()) return;
        var caixa = forma.bounds();
        state.thinOnZ = (caixa.maxZ - caixa.minZ) <= (caixa.maxX - caixa.minX);
        if (state.thinOnZ) {
            state.minA = (float) caixa.minX;
            state.maxA = (float) caixa.maxX;
            state.minFundo = (float) caixa.minZ;
            state.maxFundo = (float) caixa.maxZ;
        } else {
            state.minA = (float) caixa.minZ;
            state.maxA = (float) caixa.maxZ;
            state.minFundo = (float) caixa.minX;
            state.maxFundo = (float) caixa.maxX;
        }

        // e a caixa da folha como ela está agora: é essa que a Porta Antiga desenha, para ela girar ao abrir
        var agora = bloco.getShape(fenda.getLevel(), fenda.getBlockPos());
        var caixaAgora = agora.isEmpty() ? caixa : agora.bounds();
        state.leafThinOnZ = (caixaAgora.maxZ - caixaAgora.minZ) <= (caixaAgora.maxX - caixaAgora.minX);
        if (state.leafThinOnZ) {
            state.leafMinA = (float) caixaAgora.minX;
            state.leafMaxA = (float) caixaAgora.maxX;
            state.leafMinFundo = (float) caixaAgora.minZ;
            state.leafMaxFundo = (float) caixaAgora.maxZ;
        } else {
            state.leafMinA = (float) caixaAgora.minZ;
            state.leafMaxA = (float) caixaAgora.maxZ;
            state.leafMinFundo = (float) caixaAgora.minX;
            state.leafMaxFundo = (float) caixaAgora.maxX;
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        // sem os Óculos do Véu, uma fenda que já estava no mundo é ar
        if (!state.seen) return;
        // a fenda solta não tem vão: o que ela tem é o rasgão preto que treme no ar
        if (!state.door) {
            if (state.yaw >= 0.0f) {
                pose.pushPose();
                // a gavinha nasce do pé da casa e sobe: é assim que ela se vê na foto que quem manda mostrou
                pose.translate(0.5f, 0.0f, 0.5f);
                RiftCrackRenderer.submit(pose, collector, state.curve, state.yaw, state.size, state.onde);
                pose.popPose();
            }
            return;
        }

        // a Porta Antiga não tem desenho de bloco: a folha dela se põe de pé aqui, e só a quem a possa ver
        if (state.ancient) sheet(state, pose, collector);

        float tempo = (float) (System.currentTimeMillis() % 200000L) / 200000.0f;
        for (int pano = 0; pano < LAYERS; pano++) {
            // o original: o pano de baixo é escuro e distante, o segundo é o maior, e os outros vão apertando
            float distancia = LAYERS - pano;
            float medida = 0.2625f;
            float tinta = 1.0f / (distancia + 0.8f);
            if (pano == 0) {
                tinta = 0.1f;
                distancia = 25.0f;
                medida = 0.125f;
            } else if (pano == 1) {
                medida = 0.5f;
            }
            float giro = (float) Math.toRadians((pano * pano * 4321 + pano * 9) * 2.0);
            float cos = Mth.cos(giro), sin = Mth.sin(giro);
            float corre = tempo * distancia;
            float[] cor = COLOURS[pano];
            int argb = argb(1.0f, cor[0] * tinta, cor[1] * tinta, cor[2] * tinta);


            // o pano de baixo fica um fio mais para dentro, para os que somam ficarem à frente dele
            final float medidaF = medida, cosF = cos, sinF = sin, correF = corre;
            collector.submitCustomGeometry(pose, pano == 0 ? FUNDO : SOMA,
                    (m, v) -> quad(m, v, state, medidaF, cosF, sinF, correF, argb));
        }
    }

    /**
     * A folha da Porta Antiga: uma caixa de três dedos de grossura, com a folha de dezesseis por trinta e dois
     * nas duas caras e uma tira dela nas beiras.
     *
     * <p>Vai de recorte, e não de tinta cheia: onde a folha é buraco — a racha — não se desenha nada, e o que se
     * vê por ali é o vão que está por trás. É a mesma conta que faz as rachas das outras portas deixarem ver o
     * outro lado, só que ali quem recorta é o desenho do bloco e aqui é este.
     */
    private static void sheet(State state, PoseStack pose, SubmitNodeCollector collector) {
        // a folha usa a caixa de AGORA, e não a da porta fechada: ela é a porta, e tem de girar quando abre
        float minA = state.leafMinA, maxA = state.leafMaxA;
        float perto = state.leafMinFundo, longe = state.leafMaxFundo;
        boolean thinOnZ = state.leafThinOnZ;
        // a racha desta porta sai da posição dela: é sempre a mesma, e a do lado é outra
        RenderType folha = FOLHAS[Math.floorMod(
                state.onde.getX() * 31 + state.onde.getY() * 17 + state.onde.getZ() * 7, RACHAS)];
        collector.submitCustomGeometry(pose, folha, (m, v) -> {
            if (thinOnZ) {
                // as duas caras, uma vista de cada lado
                face(m, v, minA, 0, perto, maxA, 2, perto, false);
                face(m, v, maxA, 0, longe, minA, 2, longe, false);
                // e as beiras, com uma tira estreita da folha
                edge(m, v, minA, perto, minA, longe);
                edge(m, v, maxA, longe, maxA, perto);
            } else {
                face(m, v, perto, 0, maxA, perto, 2, minA, false);
                face(m, v, longe, 0, minA, longe, 2, maxA, false);
                edge(m, v, perto, minA, longe, minA);
                edge(m, v, longe, maxA, perto, maxA);
            }
        });
    }

    /** Uma cara da folha, do canto de baixo ao de cima, com a folha inteira esticada nela. */
    private static void face(PoseStack.Pose m, VertexConsumer v, float x0, float y0, float z0,
                             float x1, float y1, float z1, boolean avesso) {
        canto(m, v, x0, y0, z0, 0.0f, 1.0f);
        canto(m, v, x1, y0, z1, 1.0f, 1.0f);
        canto(m, v, x1, y1, z1, 1.0f, 0.0f);
        canto(m, v, x0, y1, z0, 0.0f, 0.0f);
    }

    /** Uma beira da folha: três dedos de largura, com uma tira da beira da folha. */
    private static void edge(PoseStack.Pose m, VertexConsumer v, float x0, float z0, float x1, float z1) {
        canto(m, v, x0, 0.0f, z0, 0.0f, 1.0f);
        canto(m, v, x1, 0.0f, z1, 0.1875f, 1.0f);
        canto(m, v, x1, 2.0f, z1, 0.1875f, 0.0f);
        canto(m, v, x0, 2.0f, z0, 0.0f, 0.0f);
    }

    private static void canto(PoseStack.Pose m, VertexConsumer v, float x, float y, float z, float u, float w) {
        v.addVertex(m, x, y, z)
                .setColor(0xFFFFFFFF)
                .setUv(u, w)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0x00F0)
                .setNormal(m, 0.0f, 1.0f, 0.0f);
    }

    /**
     * O pano: a cara da folha da porta, dos dois lados dela, de baixo até o alto das duas metades.
     *
     * <p>Não se corta face nenhuma, e por isso o mesmo pano vai nas duas voltas — visto de um lado e do outro.
     */
    private static void quad(PoseStack.Pose m, VertexConsumer v, State state,
                             float medida, float cosGiro, float sinGiro, float corre, int argb) {
        // de que lado a folha olha, para a conta do desenho sair como no original
        Direction olhar = state.thinOnZ ? Direction.NORTH : Direction.WEST;
        // um pano só, no meio da folha da porta. Eram dois, um em cada cara dela, e de lado se viam os dois —
        // o de trás por detrás do da frente, a três dedos um do outro. Como o pano vai desenhado nas duas
        // voltas, um chega para os dois lados.
        float fundura = (state.minFundo + state.maxFundo) / 2.0f;
        for (boolean avesso : new boolean[]{false, true}) {
            for (int i = 0; i < 4; i++) {
                int qual = avesso ? 3 - i : i;
                float largo = (qual == 1 || qual == 2) ? state.maxA : state.minA;
                float alto = qual >= 2 ? 2.0f : 0.0f;
                if (state.thinOnZ) canto(m, v, largo, alto, fundura, olhar, medida, cosGiro, sinGiro, corre, argb);
                else canto(m, v, fundura, alto, largo, olhar, medida, cosGiro, sinGiro, corre, argb);
            }
        }
    }

    /**
     * Um canto do pano, com o desenho tirado de onde ele está diante da câmara.
     *
     * <p>É a conta do {@code glTexGen} do original: de um lado se tira o alto e o través, do outro a fundura, e o
     * quarto valor — o que o original chama Q — divide os dois primeiros. É essa divisão que faz o fundo parecer
     * ir longe. Depois vem a matriz de textura do original, na ordem dele: meio, giro, meio, medida e o correr.
     */
    private static void canto(PoseStack.Pose m, VertexConsumer v, float x, float y, float z, Direction facing,
                              float medida, float cosGiro, float sinGiro, float corre, int argb) {
        // onde este canto fica diante da câmara, sem pedir memória emprestada a cada canto
        Matrix4f matriz = m.pose();
        float ex = matriz.m00() * x + matriz.m10() * y + matriz.m20() * z + matriz.m30();
        float ey = matriz.m01() * x + matriz.m11() * y + matriz.m21() * z + matriz.m31();
        float ez = matriz.m02() * x + matriz.m12() * y + matriz.m22() * z + matriz.m32();

        float s = ey;
        float t;
        float q;
        switch (facing) {
            case NORTH -> {
                t = ex;
                q = ez + 0.15f;
            }
            case SOUTH -> {
                t = ex;
                q = ez - 0.15f;
            }
            case WEST -> {
                t = ez;
                q = ex + 0.15f;
            }
            default -> {
                t = ez;
                q = ex - 0.15f;
            }
        }
        if (Math.abs(q) < 1.0e-4f) q = q < 0 ? -1.0e-4f : 1.0e-4f;

        // translate(0.5, 0.5, 0.5) — num quadro de textura o deslocamento anda com o Q
        s += 0.5f * q;
        t += 0.5f * q;
        // rotate em Z
        float rs = s * cosGiro - t * sinGiro;
        float rt = s * sinGiro + t * cosGiro;
        s = rs;
        t = rt;
        // translate outra vez, depois a medida e o correr
        s += 0.5f * q;
        t += 0.5f * q;
        s *= medida;
        t *= medida;
        t += corre * q;

        v.addVertex(m, x, y, z)
                .setColor(argb)
                .setUv(s / q, t / q)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(m, 0.0f, 1.0f, 0.0f);
    }

    private static int argb(float a, float r, float g, float b) {
        return ((int) (Math.clamp(a, 0.0f, 1.0f) * 255.0f) << 24)
                | ((int) (Math.clamp(r, 0.0f, 1.0f) * 255.0f) << 16)
                | ((int) (Math.clamp(g, 0.0f, 1.0f) * 255.0f) << 8)
                | (int) (Math.clamp(b, 0.0f, 1.0f) * 255.0f);
    }
}
