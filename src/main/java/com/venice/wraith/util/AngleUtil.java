package com.venice.wraith.util;

public final class AngleUtil {

    private AngleUtil() {}

    public static float wrap(float a) {
        a %= 360f;
        if (a >= 180f) a -= 360f;
        if (a < -180f) a += 360f;
        return a;
    }

    public static float clamp(float v, float min, float max) { return v < min ? min : (v > max ? max : v); }
    public static double clamp(double v, double min, double max) { return v < min ? min : (v > max ? max : v); }
    public static int clamp(int v, int min, int max) { return v < min ? min : (v > max ? max : v); }

    public static float gcd(float delta, float sensitivity) {
        float f = sensitivity * 0.6f + 0.2f;
        float step = f * f * f * 1.2f;
        if (step <= 0f) return delta;
        return Math.round(delta / step) * step;
    }
}
