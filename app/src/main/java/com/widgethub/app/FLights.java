package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.Random;

/** String lights: 12 colors x 12 layouts. Keys lt001..lt144, index = layout * 12 + color. */
final class FLights {
    private FLights() {}

    static final String[] CN = {"Warm White", "Cool White", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink", "Multicolor", "Gold"};
    static final String[] VN = {"Single Bulb", "Strand", "Double Strand", "Triple Strand", "Zigzag", "Curtain", "Big Bulbs", "Tiny Dense", "Wreath", "Twinkle", "Icicles", "Glow Orb"};
    static final int[] COL = {0xFFFFD58A, 0xFFCFE6FF, 0xFFFF3B30, 0xFFFF8A1F, 0xFFFFE53B, 0xFF3BE05A, 0xFF2FE6FF, 0xFF3B7BFF, 0xFFA05BFF, 0xFFFF5FB8, 0, 0xFFFFC21A};
    static final int[] RAINBOW = {0xFFFF3B30, 0xFFFF8A1F, 0xFFFFE53B, 0xFF3BE05A, 0xFF2FE6FF, 0xFF3B7BFF, 0xFFA05BFF, 0xFFFF5FB8};

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        if (!key.startsWith("lt") || key.length() != 5) return false;
        int n;
        try { n = Integer.parseInt(key.substring(2)) - 1; } catch (Exception e) { return false; }
        if (n < 0 || n >= 144) return false;
        new Ctx(c, w, h, k, n % 12, n / 12).run();
        return true;
    }

    static final class Ctx {
        final Canvas c; final float w, h; final Cfg k; final int col, v; int bi = 0;
        Random tw;
        Ctx(Canvas c, float w, float h, Cfg k, int col, int v) { this.c = c; this.w = w; this.h = h; this.k = k; this.col = col; this.v = v; }

        int color(int i) { return col == 10 ? RAINBOW[i % RAINBOW.length] : COL[col]; }

        void bulb(float x, float y, float r, int i, float lit, boolean cap) {
            int cc = color(i);
            if (cap) c.drawRect(x - r * 0.45f, y - r * 1.7f, x + r * 0.45f, y - r * 0.7f, Gfx.fill(Gfx.mix(k.dim, k.bg, 0.5f)));
            if (lit > 0.3f) {
                c.drawCircle(x, y, r * 3.6f, Gfx.fill(Gfx.alpha(cc, (int) (16 * lit))));
                c.drawCircle(x, y, r * 2.5f, Gfx.fill(Gfx.alpha(cc, (int) (34 * lit))));
                c.drawCircle(x, y, r * 1.7f, Gfx.fill(Gfx.alpha(cc, (int) (70 * lit))));
            }
            c.drawCircle(x, y, r, Gfx.fill(lit > 0.3f ? Gfx.mix(cc, 0xFFFFFFFF, 0.35f * lit) : Gfx.mix(cc, k.bg, 0.65f)));
            if (lit > 0.3f) c.drawCircle(x - r * 0.25f, y - r * 0.3f, r * 0.35f, Gfx.fill(Gfx.alpha(0xFFFFFFFF, 190)));
        }

        float lit() { if (tw == null) return 1f; float f = tw.nextFloat(); return f < 0.3f ? 0.1f : 0.6f + 0.4f * f; }

        /** Wire as a parabola from (x0,y0) to (x1,y1) sagging by sag; bulbs evenly spaced. */
        void strand(float x0, float y0, float x1, float y1, float sag, int nb, float r, boolean cap, int start) {
            Paint wp = Gfx.line(Gfx.alpha(Gfx.mix(k.dim, k.fg, 0.35f), 200), Math.max(1.3f, r * 0.22f));
            int seg = 40; float px = x0, py = y0;
            for (int s = 1; s <= seg; s++) {
                float t = s / (float) seg, x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t + sag * 4f * t * (1 - t);
                c.drawLine(px, py, x, y, wp); px = x; py = y;
            }
            for (int b = 0; b < nb; b++) {
                float t = (b + 0.5f) / nb, x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t + sag * 4f * t * (1 - t);
                bulb(x, y + (cap ? r * 1.5f : 0f), r, start + b, lit(), cap);
            }
        }

        void run() {
            float r0 = Math.max(2.5f, h * 0.035f);
            if (v == 9) tw = new Random(k.now.get(Calendar.MINUTE) * 31L + k.now.get(Calendar.HOUR_OF_DAY) * 977L + col);
            switch (v) {
                case 0: {
                    float r = Math.min(w, h) * 0.12f;
                    strand(-4f, h * 0.12f, w + 4f, h * 0.12f, h * 0.2f, 0, r, false, 0);
                    float mx = w / 2f, my = h * 0.12f + h * 0.2f;
                    c.drawLine(mx, my, mx, h * 0.58f, Gfx.line(Gfx.alpha(k.dim, 200), 2f));
                    bulb(mx, h * 0.68f, r * 1.4f, 0, 1f, true); return;
                }
                case 1: strand(-4f, h * 0.25f, w + 4f, h * 0.25f, h * 0.45f, 9, r0 * 1.4f, true, 0); return;
                case 2:
                    strand(-4f, h * 0.2f, w + 4f, h * 0.45f, h * 0.35f, 9, r0 * 1.3f, false, 0);
                    strand(-4f, h * 0.55f, w + 4f, h * 0.15f, h * 0.35f, 8, r0 * 1.3f, false, 3); return;
                case 3: case 9:
                    strand(-4f, h * 0.1f, w + 4f, h * 0.22f, h * 0.22f, 10, r0, false, 0);
                    strand(-4f, h * 0.38f, w + 4f, h * 0.3f, h * 0.2f, 9, r0, false, 2);
                    strand(-4f, h * 0.55f, w + 4f, h * 0.7f, h * 0.2f, 9, r0, false, 5); return;
                case 4: {
                    int sg = 4; float px = 0, py = h * 0.15f; int bs = 0;
                    for (int s = 1; s <= sg; s++) {
                        float x = w * s / sg, y = (s % 2 == 1) ? h * 0.78f : h * 0.15f;
                        strand(px, py, x, y, 0f, 4, r0 * 1.2f, false, bs); bs += 4; px = x; py = y;
                    }
                    return;
                }
                case 5: {
                    Paint wp = Gfx.line(Gfx.alpha(Gfx.mix(k.dim, k.fg, 0.35f), 200), 2f);
                    c.drawLine(0, h * 0.06f, w, h * 0.06f, wp);
                    int ns = 7; float r = Math.max(2.5f, Math.min(w / 40f, h * 0.04f));
                    for (int s = 0; s < ns; s++) {
                        float x = (s + 0.5f) * w / ns; int nb = 2 + (s * 5 % 3);
                        c.drawLine(x, h * 0.06f, x, h * 0.06f + (nb + 0.5f) * h * 0.19f, Gfx.line(Gfx.alpha(k.dim, 150), 1.5f));
                        for (int b = 0; b < nb; b++) bulb(x, h * 0.06f + (b + 1f) * h * 0.19f, r, s + b, lit(), false);
                    }
                    return;
                }
                case 6: strand(-4f, h * 0.2f, w + 4f, h * 0.2f, h * 0.25f, 5, h * 0.09f, true, 0); return;
                case 7:
                    strand(-4f, h * 0.2f, w + 4f, h * 0.35f, h * 0.3f, 24, Math.max(2f, h * 0.022f), false, 0);
                    strand(-4f, h * 0.55f, w + 4f, h * 0.45f, h * 0.3f, 22, Math.max(2f, h * 0.022f), false, 2); return;
                case 8: {
                    float r = Math.min(w, h) / 2f - h * 0.08f, cx = w / 2f, cy = h / 2f;
                    c.drawCircle(cx, cy, r, Gfx.line(Gfx.alpha(Gfx.mix(k.dim, k.fg, 0.35f), 200), 2f));
                    for (int b = 0; b < 16; b++) { float a = b * 22.5f; bulb(Gfx.px(cx, r, a), Gfx.py(cy, r, a), Math.max(3f, r * 0.07f), b, lit(), false); }
                    return;
                }
                case 10: {
                    Paint wp = Gfx.line(Gfx.alpha(Gfx.mix(k.dim, k.fg, 0.35f), 200), 2f);
                    c.drawLine(0, h * 0.07f, w, h * 0.07f, wp);
                    int ns = 11; float r = Math.max(2.5f, h * 0.035f);
                    for (int s = 0; s < ns; s++) {
                        float x = (s + 0.5f) * w / ns, len = h * (0.22f + 0.5f * (((s * 7) % 5) / 4f));
                        c.drawLine(x, h * 0.07f, x, h * 0.07f + len, Gfx.line(Gfx.alpha(k.dim, 150), 1.5f));
                        bulb(x, h * 0.07f + len + r, r, s, 1f, false);
                    }
                    return;
                }
                default: {
                    float r = Math.min(w, h) * 0.17f, cx = w / 2f, cy = h / 2f;
                    int cc = color(0);
                    for (int j = 0; j < 12; j++) Gfx.bar(c, cx, cy, j * 30f + 15f, r * 1.6f, r * 3.1f, Math.max(1.5f, r * 0.06f), Gfx.fill(Gfx.alpha(cc, 90)));
                    c.drawCircle(cx, cy, r * 3f, Gfx.fill(Gfx.alpha(cc, 20)));
                    c.drawCircle(cx, cy, r * 2.2f, Gfx.fill(Gfx.alpha(cc, 40)));
                    c.drawCircle(cx, cy, r * 1.5f, Gfx.fill(Gfx.alpha(cc, 80)));
                    c.drawCircle(cx, cy, r, Gfx.fill(Gfx.mix(cc, 0xFFFFFFFF, 0.4f)));
                    c.drawCircle(cx - r * 0.3f, cy - r * 0.3f, r * 0.3f, Gfx.fill(Gfx.alpha(0xFFFFFFFF, 200)));
                }
            }
        }
    }
}
