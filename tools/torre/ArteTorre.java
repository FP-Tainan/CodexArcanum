import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Desenha a barreira (véu animado que emenda de bloco em bloco) e o Coração da Torre. Uso: java ArteTorre.java <pasta das texturas> */
public class ArteTorre {
    static double wave(double v) { return 0.5 + 0.5 * Math.sin(v * 2 * Math.PI); }

    public static void main(String[] a) throws Exception {
        int frames = 8;
        BufferedImage ward = new BufferedImage(16, 16 * frames, BufferedImage.TYPE_INT_ARGB);
        for (int f = 0; f < frames; f++) for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            double t = (double) f / frames, u = x / 16.0, v = y / 16.0;
            double w = Math.pow(wave(u + v + t + 0.15 * Math.sin(v * 2 * Math.PI)), 6) + 0.6 * Math.pow(wave(u - v - t), 8);
            int alpha = (int) Math.min(150, 46 + 90 * w);
            int r = (int) Math.min(255, 96 + 110 * w), g = (int) Math.min(255, 130 + 90 * w), b = 255;
            ward.setRGB(x, f * 16 + y, alpha << 24 | r << 16 | g << 8 | b);
        }
        ImageIO.write(ward, "png", new File(a[0], "tower_ward.png"));
        BufferedImage heart = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            double dx = x - 7.5, dy = y - 7.5, far = Math.max(Math.abs(dx), Math.abs(dy)), diamond = Math.abs(dx) + Math.abs(dy);
            int c;
            if (far > 6.6) c = (x + y) % 5 == 0 ? 0xFF8A6A2C : 0xFFB8923E;
            else if (far > 5.6) c = 0xFF5B4318;
            else if (diamond < 2.2) c = 0xFFFFFFFF;
            else if (diamond < 4.2) c = 0xFFB9ECFF;
            else if (diamond < 6.2) c = 0xFF63B7F2;
            else c = (x * 3 + y * 7) % 4 == 0 ? 0xFF3A56B8 : 0xFF2C3F94;
            heart.setRGB(x, y, c);
        }
        ImageIO.write(heart, "png", new File(a[0], "tower_heart.png"));
    }
}
