package net.thaumcraft.arcana.client.boss;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.thaumcraft.arcana.boss.GuardianAction;

/**
 * O {@code Animator} da biblioteca de animação que o Guardião do Raio usava: cada ação é uma fila de fases, e em
 * cada fase as peças vão, numa curva de seno, do giro da fase anterior ao desta. Fora das fases, as peças ficam no
 * descanso; numa fase parada, ficam no último giro.
 */
final class Keyframes {
    private final Map<ModelPart, float[]> antes = new HashMap<>();
    private final Map<ModelPart, float[]> agora = new HashMap<>();
    private GuardianAction ação = GuardianAction.IDLE;
    private int batida;
    private float parcial;
    private boolean certa;
    private int começo, fim;

    /** O {@code update}: a ação e o tempo nela, com a fração da batida. */
    void update(GuardianAction ação, float tempo) {
        this.ação = ação;
        this.batida = (int) tempo;
        this.parcial = tempo - this.batida;
        this.antes.clear();
        this.agora.clear();
        this.certa = false;
    }

    void anim(GuardianAction qual) {
        this.começo = 0;
        this.fim = 0;
        this.certa = qual == this.ação;
    }

    void phase(int duração) {
        this.começo = this.fim;
        this.fim += duração;
    }

    void rotate(ModelPart peça, float x, float y, float z) {
        if (!this.certa) return;
        float[] giro = this.agora.computeIfAbsent(peça, p -> new float[3]);
        giro[0] += x;
        giro[1] += y;
        giro[2] += z;
    }

    void end() {
        this.end(false);
    }

    void end(boolean parada) {
        if (!this.certa) return;
        if (this.batida >= this.começo && this.batida < this.fim) {
            if (parada) {
                this.antes.forEach((peça, giro) -> soma(peça, giro, 1.0f));
            } else {
                float t = (this.batida - this.começo + this.parcial) / (this.fim - this.começo);
                float vai = Mth.sin(t * Mth.HALF_PI);
                this.antes.forEach((peça, giro) -> soma(peça, giro, 1.0f - vai));
                this.agora.forEach((peça, giro) -> soma(peça, giro, vai));
            }
        }
        if (!parada) {
            this.antes.clear();
            this.antes.putAll(this.agora);
            this.agora.clear();
        }
    }

    /** O {@code setStationaryPhase}. */
    void stationary(int duração) {
        this.phase(duração);
        this.end(true);
    }

    /** O {@code resetPhase}: volta ao descanso. */
    void reset(int duração) {
        this.phase(duração);
        this.end();
    }

    private static void soma(ModelPart peça, float[] giro, float quanto) {
        peça.xRot += giro[0] * quanto;
        peça.yRot += giro[1] * quanto;
        peça.zRot += giro[2] * quanto;
    }
}
