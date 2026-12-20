package net.thaumcraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.maleficium.FortressBladeItem;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * As Lâminas de Fortaleza do Tainted Magic 8.1.1 com a cara das lâminas do SlashBlade 1.20.1 (Flammpfeil).
 *
 * <p>Cada metal veste uma lâmina com nome de lá, com o modelo {@code .obj} e a folha copiados sem mudança:
 * <ul>
 *   <li>Taumio: a <i>Noble -Tukumo- Violet</i> (modelo {@code agito}, folha {@code a_tukumo}), roxa como o
 *   taumio;</li>
 *   <li>Metal do Vazio: a <i>-Haze- SakuraFox</i> (modelo {@code sange}, folha {@code black}), preta;</li>
 *   <li>Metal das Sombras: a <i>-Chizuru- Muramasa</i> (modelo e folha {@code muramasa}), preta e dourada.</li>
 * </ul>
 *
 * <p>Cada parte do modelo vai para um lugar, como no SlashBlade: na casa do inventário vai o
 * ícone dele (o grupo {@code item_blade}, a lâmina embainhada de viés com os enfeites); na mão, no chão e na
 * moldura vai a lâmina nua ({@code blade} e {@code handle}); na cintura, a bainha ({@code sheath}), com a lâmina dentro quando ela não está
 * na mão ({@code HipSheathLayer}). Quando a lâmina tem inscrição, as runas do {@code script.png} do Tainted Magic
 * correm pelas duas faces da lâmina, piscando na cor que o original lhes dá.
 */
public class FortressBladeRenderer {
    /**
     * O tamanho da lâmina na mão e o lugar do punho: os da lâmina de antes, para o jeito de segurar ser o mesmo. No
     * arquivo a lâmina vai da ponta, em x = −292, ao pomo, em x = 42, com o meio do punho no zero.
     */
    private static final float HAND_SCALE = 2.15f / 334.0f, HAND_LIFT = -0.116f;
    /** A mesma conta para a bainha na cintura, com o tamanho da bainha de antes. */
    private static final float SHEATH_SCALE = 2.30f / 334.0f, SHEATH_LIFT = -0.80f;
    /** Onde fica a boca da bainha, na conta da bainha: a guarda, a 42 do meio do punho no arquivo. */
    public static final float SHEATH_MOUTH = -(SHEATH_LIFT + 42.0f * SHEATH_SCALE);
    /** O ícone na casa do inventário: a escala do {@code SlashBladeTEISR}. */
    private static final float ICON_SCALE = 0.008f;

    /** O desenho das runas que correm pela lâmina inscrita. */
    private static final Identifier SCRIPT = Thaumcraft.id("textures/misc/script.png");
    /** Quantas runas há de cada lado, como no {@code drawRune} do original. */
    private static final int RUNES = 14;
    /** De onde a primeira runa sai, perto da guarda, até onde a última chega, antes da ponta (no arquivo). */
    private static final float RUNES_FROM = -62.0f, RUNES_TO = -232.0f;

    /** O ícone de cada modelo sem a placa de fundo: ver {@link #semFundo}. */
    private static final Map<String, float[]> ICON_SEM_FUNDO = new ConcurrentHashMap<>();

    /** Onde cada runa cai em cada modelo: medida uma vez, na primeira vez em que a lâmina é desenhada. */
    private static final Map<String, float[][]> RUNE_SPOTS = new ConcurrentHashMap<>();

    private FortressBladeRenderer() {
    }

    /** Que lâmina do SlashBlade cada metal veste. */
    record Look(String model, Identifier texture) {
    }

    static Look look(String metal) {
        return switch (metal) {
            case "voidmetal" -> new Look("slashblade_sange",
                    Thaumcraft.id("textures/models/slashblade/sakurafox_black.png"));
            case "shadowmetal" -> new Look("slashblade_muramasa",
                    Thaumcraft.id("textures/models/slashblade/muramasa.png"));
            default -> new Look("slashblade_agito", Thaumcraft.id("textures/models/slashblade/tukumo.png"));
        };
    }

    /** De que metal é a lâmina, pelo nome do item. */
    private static String metalOf(ItemStack stack) {
        String nome = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        int corte = nome.indexOf('_');
        return corte < 0 ? "thaumium" : nome.substring(0, corte);
    }

    /**
     * Põe o modelo de pé. No arquivo a lâmina deita ao longo de −X, com as faces largas para ±Z; aqui a ponta sobe
     * e as faces largas olham para ±X, como a lâmina de antes, para as posições na mão continuarem servindo.
     */
    private static void stand(PoseStack pose, float scale) {
        pose.rotateDegrees(Axis.YP, 90.0f);
        pose.rotateDegrees(Axis.ZP, -90.0f);
        pose.scale(scale, scale, scale);
    }

    private static void draw(PoseStack pose, SubmitNodeCollector collector, Look look, String group, int light,
                             int overlay) {
        float[] mesh = ObjModel.part(look.model(), group);
        if (mesh.length == 0) return;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(look.texture()),
                (matrix, consumer) -> ObjMesh.draw(mesh, matrix, consumer, light, overlay, 0xFFFFFFFF));
    }

    /** A lâmina nua: a folha e o punho. */
    private static void naked(PoseStack pose, SubmitNodeCollector collector, Look look, int light, int overlay) {
        draw(pose, collector, look, "blade", light, overlay);
        draw(pose, collector, look, "handle", light, overlay);
    }

    /**
     * A bainha na cintura de quem carrega a lâmina, com a lâmina dentro quando ela não está na mão: o
     * {@code render} do {@code IRenderInventoryItem}. No modelo do SlashBlade a bainha já está em volta da lâmina,
     * então as duas se desenham no mesmo lugar.
     */
    public static void sheath(PoseStack pose, SubmitNodeCollector collector, ItemStack stack, int light,
                              boolean bladeInHand) {
        Look look = look(metalOf(stack));
        pose.pushPose();
        // de lado a bainha é só o fio dela: mostra-se a face larga, como a lâmina
        pose.rotateDegrees(Axis.YP, 90.0f);
        pose.translate(0.0f, SHEATH_LIFT, 0.0f);
        stand(pose, SHEATH_SCALE);
        draw(pose, collector, look, "sheath", light, OverlayTexture.NO_OVERLAY);
        if (!bladeInHand) naked(pose, collector, look, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /**
     * <b>O ícone sem a placa de fundo</b>. O {@code item_blade} dos três modelos do SlashBlade traz, atrás da lâmina
     * embainhada, uma placa quadrada e chata (de −71 a 71, com oito de grossura, no meio do arquivo), que lá serve
     * de moldura. Aqui ela aparecia na casa do inventário como um quadrado colorido por trás da bainha. Tudo o que
     * é a lâmina fica à frente dela (z de 4,3 para cima); a placa é o que cabe inteiro entre −4 e 4.
     */
    static float[] semFundo(float[] mesh) {
        int face = 4 * ObjMesh.STRIDE;
        float[] fica = new float[mesh.length];
        int n = 0;
        for (int at = 0; at + face <= mesh.length; at += face) {
            boolean placa = true;
            for (int i = 0; i < 4 && placa; i++) {
                if (Math.abs(mesh[at + i * ObjMesh.STRIDE + 2]) > 4.01f) placa = false;
            }
            if (placa) continue;
            System.arraycopy(mesh, at, fica, n, face);
            n += face;
        }
        return java.util.Arrays.copyOf(fica, n);
    }

    /** O que o arquivo do item diz: de que metal a lâmina é, e se ali vai o ícone ou a lâmina. */
    public record Unbaked(String metal, boolean icon) implements SpecialModelRenderer.Unbaked<Boolean> {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.fieldOf("metal").forGetter(Unbaked::metal),
                Codec.BOOL.optionalFieldOf("icon", false).forGetter(Unbaked::icon)
        ).apply(instance, Unbaked::new));

        @Override
        public SpecialModelRenderer<Boolean> bake(SpecialModelRenderer.BakingContext context) {
            Look look = look(this.metal);
            return this.icon ? new Icon(look) : new Blade(look);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    /** O ícone do SlashBlade: a lâmina embainhada, de viés, com os enfeites. */
    public record Icon(Look look) implements SpecialModelRenderer<Boolean> {
        @Override
        public void submit(@org.jetbrains.annotations.Nullable Boolean inscribed, PoseStack pose,
                           SubmitNodeCollector collector, int light, int overlay, boolean foil, int tint) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(ICON_SCALE, ICON_SCALE, ICON_SCALE);
            float[] semFundo = ICON_SEM_FUNDO.computeIfAbsent(this.look.model(),
                    modelo -> semFundo(ObjModel.part(modelo, "item_blade")));
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(this.look.texture()),
                    (matrix, consumer) -> ObjMesh.draw(semFundo, matrix, consumer, light, overlay, 0xFFFFFFFF));
            pose.popPose();
        }

        @Override
        public void getExtents(Consumer<org.joml.Vector3fc> extents) {
            extents.accept(new org.joml.Vector3f(-0.4f, -0.4f, 0.0f));
            extents.accept(new org.joml.Vector3f(1.4f, 1.4f, 1.0f));
        }

        @Override
        public Boolean extractArgument(ItemStack stack) {
            return Boolean.FALSE;
        }
    }

    /** A lâmina na mão: o que passa é se ela tem inscrição, que é o que acende as runas. */
    public record Blade(Look look) implements SpecialModelRenderer<Boolean> {
        @Override
        public void submit(@org.jetbrains.annotations.Nullable Boolean inscribed, PoseStack pose,
                           SubmitNodeCollector collector, int light, int overlay, boolean foil, int tint) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            // a mão segura pelo punho, não pelo meio da lâmina
            pose.translate(0.0f, HAND_LIFT, 0.0f);
            stand(pose, HAND_SCALE);
            // o fio do modelo fica do lado +y do arquivo: virada de meia volta no comprimento, a lâmina segura-se
            // com o fio para baixo, e a ponta curva para cima, como uma catana de verdade
            pose.rotateDegrees(Axis.XP, 180.0f);
            naked(pose, collector, this.look, light, overlay);
            if (Boolean.TRUE.equals(inscribed)) runes(pose, collector, this.look, light, overlay);
            pose.popPose();
        }

        /** As vinte e oito runas do {@code drawRune}, catorze em cada face da lâmina. */
        private static void runes(PoseStack pose, SubmitNodeCollector collector, Look look, int light, int overlay) {
            float[][] spots = RUNE_SPOTS.computeIfAbsent(look.model(), FortressBladeRenderer::measureRunes);
            int time = (int) (System.currentTimeMillis() / 50L % 24000L);
            for (int side = 0; side < 2; side++) {
                for (int a = 0; a < spots.length; a++) {
                    float[] spot = spots[a];
                    int rune = side == 0 ? a * 3 % 16 : (a + 3) % 16;
                    float red = Mth.sin((time + rune * 5) / 5.0f) * 0.1f + 0.88f;
                    float green = Mth.sin((time + rune * 5) / 7.0f) * 0.1f + 0.63f;
                    float alpha = Mth.sin((time + rune * 5) / 10.0f) * 0.3f + 0.6f;
                    int colour = (int) (alpha * 255) << 24 | (int) (red * 255) << 16 | (int) (green * 255) << 8 | 51;
                    pose.pushPose();
                    // no meio da largura da lâmina, logo acima da face
                    pose.translate(spot[0], spot[1], side == 0 ? -spot[3] : spot[3]);
                    // a runa fica de pé com a lâmina: o alto dela aponta para a ponta, que no arquivo é −X
                    pose.rotateDegrees(Axis.ZP, 90.0f);
                    pose.scale(spot[2], spot[2], spot[2]);
                    final int rgba = colour;
                    final int quadro = rune;
                    collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(SCRIPT),
                            (matrix, consumer) -> rune(matrix, consumer, quadro, light, overlay, rgba));
                    pose.popPose();
                }
            }
        }

        /** Uma runa: um quadro dos dezesseis da folha, de frente e de costas. */
        private static void rune(PoseStack.Pose matrix, com.mojang.blaze3d.vertex.VertexConsumer consumer, int rune,
                                 int light, int overlay, int colour) {
            float u0 = 0.0625f * rune;
            float u1 = u0 + 0.0625f;
            float[][] corners = {{-0.5f, 0.5f, u1, 0.0f}, {0.5f, 0.5f, u0, 0.0f},
                    {0.5f, -0.5f, u0, 1.0f}, {-0.5f, -0.5f, u1, 1.0f}};
            for (int face = 0; face < 2; face++) {
                for (int i = 0; i < 4; i++) {
                    float[] c = corners[face == 0 ? i : 3 - i];
                    consumer.addVertex(matrix, c[0], c[1], 0.0f).setColor(colour).setUv(c[2], c[3])
                            .setOverlay(overlay).setLight(light)
                            .setNormal(matrix, 0.0f, 0.0f, face == 0 ? -1.0f : 1.0f);
                }
            }
        }

        @Override
        public void getExtents(Consumer<org.joml.Vector3fc> extents) {
            // a caixa tem de caber a lâmina inteira em qualquer jeito de segurar, ou ela sai cortada
            extents.accept(new org.joml.Vector3f(-2.0f, -2.0f, -2.0f));
            extents.accept(new org.joml.Vector3f(3.0f, 3.0f, 3.0f));
        }

        @Override
        public Boolean extractArgument(ItemStack stack) {
            return FortressBladeItem.inscription(stack) >= 0;
        }
    }

    /**
     * Onde cada runa cai: para cada uma, o meio da largura da lâmina naquele ponto, o tamanho que cabe nela e a
     * altura da face. A lâmina do SlashBlade é curva, então isso se mede no próprio modelo: corta-se a folha
     * ({@code blade}) por um plano em cada ponto e vê-se onde as arestas dos triângulos o atravessam.
     *
     * @return por runa, {x, y do meio, tamanho, altura da face}, nas medidas do arquivo
     */
    static float[][] measureRunes(String model) {
        float[] mesh = ObjModel.part(model, "blade");
        float step = (RUNES_TO - RUNES_FROM) / (RUNES - 1);
        float[][] spots = new float[RUNES][];
        for (int a = 0; a < RUNES; a++) {
            float x = RUNES_FROM + a * step;
            float low = Float.MAX_VALUE, high = -Float.MAX_VALUE, face = 0.0f;
            // cada face tem quatro cantos de oito números; o triângulo repete o último
            for (int at = 0; at + 4 * ObjMesh.STRIDE <= mesh.length; at += 4 * ObjMesh.STRIDE) {
                for (int i = 0; i < 4; i++) {
                    int p = at + i * ObjMesh.STRIDE, q = at + (i + 1) % 4 * ObjMesh.STRIDE;
                    float xa = mesh[p], xb = mesh[q];
                    if (xa == xb || (xa - x) * (xb - x) > 0.0f) continue;
                    float t = (x - xa) / (xb - xa);
                    float y = mesh[p + 1] + t * (mesh[q + 1] - mesh[p + 1]);
                    float z = mesh[p + 2] + t * (mesh[q + 2] - mesh[p + 2]);
                    // o que passa de três de grossura já é a guarda, não a folha
                    if (Math.abs(z) > 3.0f) continue;
                    low = Math.min(low, y);
                    high = Math.max(high, y);
                    face = Math.max(face, Math.abs(z));
                }
            }
            if (low > high) {
                low = -4.0f;
                high = 4.0f;
            }
            float size = Math.min((high - low) * 0.6f, Math.abs(step) * 0.95f);
            spots[a] = new float[]{x, (low + high) * 0.5f, size, face + 0.3f};
        }
        return spots;
    }
}
