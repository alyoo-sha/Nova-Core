package org.mod.nova_core.nlib.helper;

import net.minecraft.util.Mth;

// Операции с цветом. HSB реализован вручную: java.awt.Color тянет нативный AWT, что опасно в клиенте Minecraft
// Color operations. HSB is implemented by hand: java.awt.Color pulls in native AWT, which is risky in the Minecraft client
public final class NLibColorHelper {
    private NLibColorHelper() {}

    public static int intColor(int r, int g, int b) {
        return (r << 16) | (g << 8) | b;
    }

    // Возвращает {r, g, b} / Returns {r, g, b}
    public static int[] hexToRGB(int hex) {
        return new int[]{(hex >> 16) & 255, (hex >> 8) & 255, hex & 255};
    }

    public static int hexToIntWithAlpha(int hex, int alpha) {
        return (alpha << 24) | (hex & 0x00FFFFFF);
    }

    // Доля прошедшего значения в 0..255 / The elapsed fraction as 0..255
    public static int calcAlpha(double current, double max) {
        return (int) (((max - current) / max) * 255);
    }

    // Интерполяция в HSB; результат всегда непрозрачный (альфа входов игнорируется)
    // Interpolation in HSB; the result is always opaque (input alpha is ignored)
    public static int interpolateColor(int a, int b, float proportion) {
        float[] hsbA = rgbToHSB((a >> 16) & 0xFF, (a >> 8) & 0xFF, a & 0xFF, null);
        float[] hsbB = rgbToHSB((b >> 16) & 0xFF, (b >> 8) & 0xFF, b & 0xFF, null);
        for (int i = 0; i < 3; i++) {
            hsbB[i] = hsbA[i] + (hsbB[i] - hsbA[i]) * proportion;
        }
        return hsbToRGB(hsbB[0], hsbB[1], hsbB[2]);
    }

    public static int saturate(int color, float saturation) {
        float[] hsb = rgbToHSB((color >> 16) & 255, (color >> 8) & 255, color & 255, null);
        hsb[1] *= saturation;
        return hsbToRGB(hsb[0], hsb[1], hsb[2]);
    }

    // Возвращает непрозрачный ARGB / Returns opaque ARGB
    public static int hsbToRGB(float hue, float saturation, float brightness) {
        int r = 0;
        int g = 0;
        int b = 0;

        if (saturation == 0) {
            r = g = b = toByte(brightness);
        } else {
            float h = (hue - Mth.floor(hue)) * 6.0F;
            float f = h - Mth.floor(h);
            float p = brightness * (1.0F - saturation);
            float q = brightness * (1.0F - saturation * f);
            float t = brightness * (1.0F - saturation * (1.0F - f));

            switch ((int) h) {
                case 0 -> { r = toByte(brightness); g = toByte(t); b = toByte(p); }
                case 1 -> { r = toByte(q); g = toByte(brightness); b = toByte(p); }
                case 2 -> { r = toByte(p); g = toByte(brightness); b = toByte(t); }
                case 3 -> { r = toByte(p); g = toByte(q); b = toByte(brightness); }
                case 4 -> { r = toByte(t); g = toByte(p); b = toByte(brightness); }
                case 5 -> { r = toByte(brightness); g = toByte(p); b = toByte(q); }
                default -> { }
            }
        }

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    // hsbVals может быть null / hsbVals may be null
    public static float[] rgbToHSB(int r, int g, int b, float[] hsbVals) {
        float[] result = hsbVals == null ? new float[3] : hsbVals;

        int max = Math.max(Math.max(r, g), b);
        int min = Math.min(Math.min(r, g), b);

        float brightness = max / 255.0F;
        float saturation = max != 0 ? (float) (max - min) / max : 0.0F;
        float hue = 0.0F;

        if (saturation != 0) {
            float redC = (float) (max - r) / (max - min);
            float greenC = (float) (max - g) / (max - min);
            float blueC = (float) (max - b) / (max - min);

            if (r == max) {
                hue = blueC - greenC;
            } else if (g == max) {
                hue = 2.0F + redC - blueC;
            } else {
                hue = 4.0F + greenC - redC;
            }

            hue /= 6.0F;
            if (hue < 0) hue += 1.0F;
        }

        result[0] = hue;
        result[1] = saturation;
        result[2] = brightness;
        return result;
    }

    private static int toByte(float value) {
        return (int) (value * 255.0F + 0.5F);
    }
}